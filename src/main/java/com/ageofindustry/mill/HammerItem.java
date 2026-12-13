package com.ageofindustry.mill;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Smith's hammer: stays in the crafting grid and loses 1 durability per craft. */
public class HammerItem extends Item {
    public HammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        copy.setDamageValue(stack.getDamageValue() + 1);
        return copy.getDamageValue() >= copy.getMaxDamage() ? ItemStack.EMPTY : copy;
    }
}
