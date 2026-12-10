package com.ageofindustry.steam;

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
import net.neoforged.neoforge.items.SlotItemHandler;

public class SteamBoilerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 3;

    public final SteamBoilerBlockEntity be;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public SteamBoilerMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (SteamBoilerBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(4));
    }

    public SteamBoilerMenu(int id, Inventory inv, SteamBoilerBlockEntity be, ContainerData data) {
        super(ModMenus.BOILER.get(), id);
        this.be = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        addSlot(new SlotItemHandler(be.items(), 0, 80, 50));   // fuel
        addSlot(new SlotItemHandler(be.items(), 1, 20, 22));   // water bucket in
        addSlot(new SlotItemHandler(be.items(), 2, 20, 48) {   // empty bucket out
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
        addDataSlots(data);
    }

    public int steam() { return data.get(0); }
    public int water() { return data.get(1); }
    public int burn() { return data.get(2); }
    public int burnTotal() { return Math.max(1, data.get(3)); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int invEnd = MACHINE_SLOTS + 36;

        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, invEnd, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 2, false)) {
            if (index < MACHINE_SLOTS + 27) {
                if (!moveItemStackTo(stack, MACHINE_SLOTS + 27, invEnd, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + 27, false)) {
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
