package com.ageofindustry.machine;

import com.ageofindustry.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.SlotItemHandler;

public class MachineMenu extends AbstractContainerMenu {
    public final MachineBlockEntity be;
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final int machineSlots;

    /** Client constructor: reads the block position sent by the server. */
    public MachineMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (MachineBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(6));
    }

    public MachineMenu(int id, Inventory inv, MachineBlockEntity be, ContainerData data) {
        super(ModMenus.MACHINE.get(), id);
        this.be = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        MachineSpec spec = be.spec;
        this.machineSlots = spec.inputs() + spec.outputs() + (spec.fuel() ? 1 : 0);

        for (int i = 0; i < spec.inputs(); i++) {
            addSlot(new SlotItemHandler(be.items(), i, 62 - (spec.inputs() - 1 - i) * 18, 35));
        }
        for (int j = 0; j < spec.outputs(); j++) {
            addSlot(new SlotItemHandler(be.items(), spec.inputs() + j, 120 + j * 18, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) { return false; }
            });
        }
        if (spec.fuel()) {
            addSlot(new SlotItemHandler(be.items(), be.fuelSlot(), 62, 59) {
                @Override
                public boolean mayPlace(ItemStack stack) { return stack.getBurnTime(RecipeType.SMELTING) > 0; }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));

        addDataSlots(data);
    }

    public int progress() { return data.get(0); }

    public int maxProgress() { return Math.max(1, data.get(1)); }

    public int supply() { return data.get(2); }

    public int demand() { return data.get(3); }

    public int burn() { return data.get(4); }

    public int burnTotal() { return Math.max(1, data.get(5)); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int invEnd = machineSlots + 36;

        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, invEnd, true)) return ItemStack.EMPTY;
        } else if (!(be.spec.fuel() && stack.getBurnTime(RecipeType.SMELTING) > 0
                && moveItemStackTo(stack, machineSlots - 1, machineSlots, false))
                && !moveItemStackTo(stack, 0, be.spec.inputs(), false)) {
            if (index < machineSlots + 27) {
                if (!moveItemStackTo(stack, machineSlots + 27, invEnd, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, machineSlots, machineSlots + 27, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, be.getBlockState().getBlock());
    }
}
