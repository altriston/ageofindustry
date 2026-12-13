package com.ageofindustry.modular;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Which vanilla / modular items can hold modules, and at which tier. */
public final class Equipment {
    public enum Kind {
        HELMET(3), CHEST(3), LEGS(3), BOOTS(3), PICKAXE(1), AXE(1);

        public final int slots;

        Kind(int slots) { this.slots = slots; }
    }

    /** tier: 1 = iron, 2 = diamond, 3 = netherite. */
    public record Info(int tier, Kind kind, boolean modular, Item modularItem) {}

    @Nullable
    public static Info info(Item item) {
        for (ModEquipment.Entry e : ModEquipment.ALL) {
            Item modular = e.modular().get();
            if (item == e.vanilla()) return new Info(e.tier(), e.kind(), false, modular);
            if (item == modular) return new Info(e.tier(), e.kind(), true, modular);
        }
        return null;
    }

    public static boolean canUse(ItemStack stack, int tableTier) {
        Info info = info(stack.getItem());
        return info != null && info.tier() <= tableTier;
    }

    private Equipment() {}
}
