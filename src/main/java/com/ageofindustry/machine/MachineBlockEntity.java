package com.ageofindustry.machine;

import com.ageofindustry.mechanical.MechanicalNetwork;
import com.ageofindustry.recipe.MachineRecipe;
import com.ageofindustry.recipe.MachineRecipeInput;
import com.ageofindustry.registry.ModBlockEntities;
import com.ageofindustry.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generic recipe machine. Slots: [0, inputs) inputs, [inputs, inputs+outputs) outputs and, for fuel machines,
 * one fuel slot at the end. Machines run either on mechanical power (spec.fuel == false) or on burning fuel.
 * The recipe lookup is cached and re-done only when the inventory changes.
 */
public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public final MachineSpec spec;
    private final ItemStackHandler items;
    private final IItemHandler io;

    private int progress;
    private int maxProgress = 1;
    private RecipeHolder<MachineRecipe> cached;
    private boolean recheck = true;

    // mechanical power state (not saved, recomputed every 10 ticks)
    private boolean powered;
    private boolean powerKnown;
    private boolean wantsPower;
    private int supply;
    private int demandTotal;

    // fuel state (saved)
    private int burn;
    private int burnTotal;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> supply;
                case 3 -> demandTotal;
                case 4 -> burn;
                default -> burnTotal;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 2 -> supply = value;
                case 3 -> demandTotal = value;
                case 4 -> burn = value;
                default -> burnTotal = value;
            }
        }

        @Override
        public int getCount() { return 6; }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE.get(), pos, state);
        this.spec = ((MachineBlock) state.getBlock()).spec();
        this.items = new ItemStackHandler(spec.inputs() + spec.outputs() + (spec.fuel() ? 1 : 0)) {
            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (spec.fuel() && slot == fuelSlot()) return stack.getBurnTime(RecipeType.SMELTING) > 0;
                return slot < spec.inputs();
            }
        };
        this.io = new IOHandler();
    }

    public int fuelSlot() { return spec.inputs() + spec.outputs(); }

    public ItemStackHandler items() { return items; }

    public IItemHandler io() { return io; }

    /** Mechanical power this machine asks from its network right now (0 when idle or fuel-fired). */
    public int currentDemand() { return wantsPower && !spec.fuel() ? spec.power() : 0; }

    private void updatePower(Level level) {
        MechanicalNetwork.Result r = MechanicalNetwork.scan(level, worldPosition, currentDemand());
        supply = r.supply();
        demandTotal = r.demand();
        powered = supply > 0 && supply >= demandTotal;
        powerKnown = true;
    }

    // ---------------------------------------------------------------- ticking
    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        if (recheck) {
            recheck = false;
            Optional<RecipeHolder<MachineRecipe>> found = ModRecipes.find(level, spec.kind(), makeInput());
            cached = found.orElse(null);
            if (cached == null && progress != 0) {
                progress = 0;
                setChanged();
            }
        }

        wantsPower = cached != null && canOutput(cached.value());

        boolean canRun;
        if (spec.fuel()) {
            if (wantsPower && burn <= 0) consumeFuel();
            canRun = wantsPower && burn > 0;
            if (canRun) burn--;
        } else {
            if (!powerKnown || Math.floorMod(level.getGameTime() + worldPosition.asLong(), 10L) == 0) {
                updatePower(level);
            }
            canRun = wantsPower && powered;
        }

        boolean working = false;
        if (wantsPower) {
            if (canRun) {
                MachineRecipe r = cached.value();
                maxProgress = r.time();
                progress++;
                working = true;
                if (progress >= maxProgress) {
                    craft(r);
                    progress = 0;
                }
                setChanged();
            }
            // without power or fuel the progress is simply held
        } else if (progress != 0) {
            progress = Math.max(0, progress - 2); // cools down slowly when there is nothing to do
            setChanged();
        }

        boolean lit = working || (spec.fuel() && burn > 0 && wantsPower);
        if (state.getValue(MachineBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), 3);
        }
    }

    private void consumeFuel() {
        ItemStack fuel = items.getStackInSlot(fuelSlot());
        int time = fuel.isEmpty() ? 0 : fuel.getBurnTime(RecipeType.SMELTING);
        if (time <= 0) return;
        burn = time;
        burnTotal = time;
        ItemStack remainder = fuel.getCraftingRemainingItem();
        if (fuel.getCount() == 1) {
            items.setStackInSlot(fuelSlot(), remainder);
        } else {
            items.extractItem(fuelSlot(), 1, false);
        }
        setChanged();
    }

    private MachineRecipeInput makeInput() {
        List<ItemStack> list = new ArrayList<>(spec.inputs());
        for (int i = 0; i < spec.inputs(); i++) list.add(items.getStackInSlot(i));
        return new MachineRecipeInput(list);
    }

    private boolean canOutput(MachineRecipe r) {
        return insertIntoOutputs(r.result().copy(), true).isEmpty();
    }

    private void craft(MachineRecipe r) {
        MachineRecipeInput input = makeInput();
        int[] slots = r.findSlots(input);
        if (slots == null) return;
        for (int i = 0; i < slots.length; i++) {
            items.extractItem(slots[i], r.inputs().get(i).count(), false);
        }
        insertIntoOutputs(r.assemble(input, null), false);
    }

    private ItemStack insertIntoOutputs(ItemStack stack, boolean simulate) {
        for (int s = spec.inputs(); s < spec.inputs() + spec.outputs() && !stack.isEmpty(); s++) {
            stack = items.insertItem(s, stack, simulate);
        }
        return stack;
    }

    // ---------------------------------------------------------------- persistence
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", items.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("burn", burn);
        tag.putInt("burnTotal", burnTotal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        burn = tag.getInt("burn");
        burnTotal = tag.getInt("burnTotal");
        recheck = true;
    }

    public Container asContainer() {
        SimpleContainer c = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) c.setItem(i, items.getStackInSlot(i).copy());
        return c;
    }

    // ---------------------------------------------------------------- menu
    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new MachineMenu(id, inv, this, data);
    }

    /** What hoppers and pipes see: insert into inputs (and fuel), extract from outputs only. */
    private class IOHandler implements IItemHandler {
        private boolean isOutput(int slot) { return slot >= spec.inputs() && slot < spec.inputs() + spec.outputs(); }

        @Override public int getSlots() { return items.getSlots(); }

        @Override public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isOutput(slot) ? stack : items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return isOutput(slot) ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !isOutput(slot) && items.isItemValid(slot, stack);
        }
    }
}
