package com.ageofindustry.steam;

import com.ageofindustry.registry.ModBlockEntities;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Steam boiler. Slot 0: fuel, slot 1: water bucket (input), slot 2: empty bucket (output).
 * While burning it turns water into steam (2 mB water -> 20 steam per tick). Engines pull steam through pipes,
 * at most OUTPUT_PER_TICK per tick (this is the pipe throughput limit).
 */
public class SteamBoilerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int WATER_CAPACITY = 8000;
    public static final int STEAM_CAPACITY = 4000;
    public static final int STEAM_PER_TICK = 20;
    public static final int WATER_PER_TICK = 2;
    public static final int OUTPUT_PER_TICK = 60;

    private final FluidTank tank = new FluidTank(WATER_CAPACITY, fs -> fs.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() { setChanged(); }
    };

    private final ItemStackHandler items = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) { setChanged(); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case 0 -> stack.getBurnTime(RecipeType.SMELTING) > 0;
                case 1 -> stack.is(Items.WATER_BUCKET);
                default -> false;
            };
        }
    };

    private final IItemHandler io = new IItemHandler() {
        @Override public int getSlots() { return 3; }
        @Override public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < 2 ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 2 ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot < 2 && items.isItemValid(slot, stack); }
    };

    private int steam;
    private int burn;
    private int burnTotal;
    private long budgetTick = -1;
    private int budget;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> steam;
                case 1 -> tank.getFluidAmount();
                case 2 -> burn;
                default -> burnTotal;
            };
        }

        @Override
        public void set(int i, int v) {
            switch (i) {
                case 0 -> steam = v;
                case 2 -> burn = v;
                case 3 -> burnTotal = v;
                default -> { }
            }
        }

        @Override
        public int getCount() { return 4; }
    };

    public SteamBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_BOILER.get(), pos, state);
    }

    public FluidTank tank() { return tank; }

    public ItemStackHandler items() { return items; }

    public IItemHandler io() { return io; }

    /** Right-click with a water bucket. */
    public boolean fillFromBucket() {
        if (tank.getSpace() < 1000) return false;
        tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    /** Called by engines. Limited per tick to model pipe throughput. */
    public boolean extractSteam(long gameTime, int amount) {
        if (gameTime != budgetTick) {
            budgetTick = gameTime;
            budget = OUTPUT_PER_TICK;
        }
        if (steam < amount || budget < amount) return false;
        steam -= amount;
        budget -= amount;
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SteamBoilerBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        // bucket slot -> tank
        ItemStack in = items.getStackInSlot(1);
        if (in.is(Items.WATER_BUCKET) && items.getStackInSlot(2).isEmpty() && tank.getSpace() >= 1000) {
            tank.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
            items.setStackInSlot(1, ItemStack.EMPTY);
            items.setStackInSlot(2, new ItemStack(Items.BUCKET));
        }

        boolean producing = false;
        boolean canProduce = tank.getFluidAmount() >= WATER_PER_TICK && steam + STEAM_PER_TICK <= STEAM_CAPACITY;
        if (canProduce) {
            if (burn <= 0) {
                ItemStack fuel = items.getStackInSlot(0);
                int time = fuel.isEmpty() ? 0 : fuel.getBurnTime(RecipeType.SMELTING);
                if (time > 0) {
                    burn = time;
                    burnTotal = time;
                    ItemStack remainder = fuel.getCraftingRemainingItem();
                    if (fuel.getCount() == 1) {
                        items.setStackInSlot(0, remainder);
                    } else {
                        items.extractItem(0, 1, false);
                    }
                }
            }
            if (burn > 0) {
                burn--;
                steam += STEAM_PER_TICK;
                tank.drain(WATER_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
                producing = true;
                setChanged();
            }
        }

        if (state.getValue(com.ageofindustry.steam.SteamBoilerBlock.LIT) != producing) {
            level.setBlock(pos, state.setValue(com.ageofindustry.steam.SteamBoilerBlock.LIT, producing), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("steam", steam);
        tag.putInt("burn", burn);
        tag.putInt("burnTotal", burnTotal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        tank.readFromNBT(registries, tag.getCompound("tank"));
        steam = tag.getInt("steam");
        burn = tag.getInt("burn");
        burnTotal = tag.getInt("burnTotal");
    }

    public Container asContainer() {
        SimpleContainer c = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) c.setItem(i, items.getStackInSlot(i).copy());
        return c;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new SteamBoilerMenu(id, inv, this, data);
    }
}
