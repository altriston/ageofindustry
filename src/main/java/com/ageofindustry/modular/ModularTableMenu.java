package com.ageofindustry.modular;

import com.ageofindustry.registry.ModComponents;
import com.ageofindustry.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Slot 0: equipment, slot 1: module to install, slot 2: module returned by "remove".
 * Button 0 installs the module from slot 1, buttons 1..3 remove the installed module with that number.
 */
public class ModularTableMenu extends AbstractContainerMenu {
    public static final int BUTTON_INSTALL = 0;
    public static final int TABLE_SLOTS = 3;

    private final Container container = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            ModularTableMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    public final int tier;

    public ModularTableMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, ContainerLevelAccess.NULL, buf.readInt());
    }

    public ModularTableMenu(int id, Inventory inv, ContainerLevelAccess access, int tier) {
        super(ModMenus.MODULAR_TABLE.get(), id);
        this.access = access;
        this.tier = tier;

        addSlot(new Slot(container, 0, 14, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) { return Equipment.canUse(stack, ModularTableMenu.this.tier); }

            @Override
            public int getMaxStackSize() { return 1; }
        });
        addSlot(new Slot(container, 1, 14, 60) {
            @Override
            public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof ModuleItem; }
        });
        addSlot(new Slot(container, 2, 148, 60) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack equip = container.getItem(0);
        if (equip.isEmpty()) return false;
        Equipment.Info info = Equipment.info(equip.getItem());
        if (info == null) return false;

        if (id == BUTTON_INSTALL) {
            install(player, equip, info);
            return true;
        }
        if (id >= 1 && id <= 3) {
            remove(player, equip, id - 1);
            return true;
        }
        return false;
    }

    private void install(Player player, ItemStack equip, Equipment.Info info) {
        ItemStack moduleStack = container.getItem(1);
        if (moduleStack.isEmpty() || !(moduleStack.getItem() instanceof ModuleItem item)) return;
        String moduleId = item.moduleId();
        Modules.Type type = Modules.TYPES.get(moduleId);
        if (type == null) return;

        if (info.tier() > tier) { say(player, "tier"); return; }
        if (!type.kinds().contains(info.kind())) { say(player, "not_fit"); return; }
        List<String> current = Modules.get(equip);
        if (current.size() >= info.kind().slots) { say(player, "full"); return; }
        if (current.contains(moduleId)) { say(player, "duplicate"); return; }

        ItemStack target = equip;
        if (!info.modular()) {
            // upgrade: the vanilla item turns into its modular version, keeping damage, enchantments and name
            target = new ItemStack(info.modularItem());
            target.applyComponents(equip.getComponentsPatch());
        }
        List<String> next = new ArrayList<>(current);
        next.add(moduleId);
        target.set(ModComponents.MODULES.get(), List.copyOf(next));

        moduleStack.shrink(1);
        container.setItem(1, moduleStack.isEmpty() ? ItemStack.EMPTY : moduleStack);
        container.setItem(0, target);
    }

    private void remove(Player player, ItemStack equip, int index) {
        List<String> current = Modules.get(equip);
        if (index >= current.size()) return;
        if (!container.getItem(2).isEmpty()) { say(player, "output_busy"); return; }

        String moduleId = current.get(index);
        Item moduleItem = null;
        for (var entry : com.ageofindustry.registry.ModItems.MODULES.entrySet()) {
            if (entry.getKey().equals(moduleId)) moduleItem = entry.getValue().get();
        }
        if (moduleItem == null) return;

        List<String> next = new ArrayList<>(current);
        next.remove(index);
        equip.set(ModComponents.MODULES.get(), List.copyOf(next));
        container.setItem(2, new ItemStack(moduleItem));
        container.setItem(0, equip);
    }

    private static void say(Player player, String key) {
        if (player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.ageofindustry.table." + key), true);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int invEnd = TABLE_SLOTS + 36;

        if (index < TABLE_SLOTS) {
            if (!moveItemStackTo(stack, TABLE_SLOTS, invEnd, true)) return ItemStack.EMPTY;
        } else if (Equipment.canUse(stack, tier)) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof ModuleItem) {
            if (!moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, container));
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> {
            Block b = level.getBlockState(pos).getBlock();
            return b instanceof ModularTableBlock && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
        }, true);
    }
}
