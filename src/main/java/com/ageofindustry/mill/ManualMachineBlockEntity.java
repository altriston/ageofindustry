package com.ageofindustry.mill;

import com.ageofindustry.recipe.MachineKind;
import com.ageofindustry.recipe.MachineRecipe;
import com.ageofindustry.recipe.MachineRecipeInput;
import com.ageofindustry.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Base for machines that are driven by the player: slot 0 input, slot 1 output, and a button in the screen
 * ("turn the crank") that does one step. Every step costs a little hunger.
 */
public abstract class ManualMachineBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) { setChanged(); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return slot == 0; }
    };

    private int turns;
    private int needed = 1;
    private Item working = Items.AIR;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) { return i == 0 ? turns : needed; }

        @Override
        public void set(int i, int v) {
            if (i == 0) turns = v; else needed = v;
        }

        @Override
        public int getCount() { return 2; }
    };

    protected ManualMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract MachineKind kind();

    protected abstract SoundEvent turnSound();

    /** How many turns a recipe needs. */
    protected int turnsFor(MachineRecipe recipe) { return recipe.time(); }

    protected float exhaustion() { return 0.2f; }

    public ItemStackHandler items() { return items; }

    /** One step of the machine (server side). */
    public void turn(ServerPlayer player) {
        Level level = getLevel();
        if (level == null) return;
        ItemStack in = items.getStackInSlot(0);
        if (in.isEmpty()) return;

        MachineRecipeInput input = new MachineRecipeInput(List.of(in));
        Optional<RecipeHolder<MachineRecipe>> found = ModRecipes.find(level, kind(), input);
        if (found.isEmpty()) return;
        MachineRecipe recipe = found.get().value();
        if (!items.insertItem(1, recipe.result().copy(), true).isEmpty()) return; // output is full

        if (in.getItem() != working) {
            working = in.getItem();
            turns = 0;
        }
        needed = turnsFor(recipe);
        turns++;
        player.causeFoodExhaustion(exhaustion());
        level.playSound(null, worldPosition, turnSound(), SoundSource.BLOCKS,
                0.4f, 0.9f + level.random.nextFloat() * 0.2f);

        if (turns >= needed) {
            int[] slots = recipe.findSlots(input);
            if (slots != null) {
                items.extractItem(slots[0], recipe.inputs().get(0).count(), false);
                items.insertItem(1, recipe.result().copy(), false);
            }
            turns = 0;
        }
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", items.serializeNBT(registries));
        tag.putInt("turns", turns);
        tag.putInt("needed", needed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("inventory"));
        turns = tag.getInt("turns");
        needed = Math.max(1, tag.getInt("needed"));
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
        return new MillMenu(id, inv, this, data);
    }
}
