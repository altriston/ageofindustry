package com.ageofindustry.modular;

import com.ageofindustry.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;

/** The modular versions of iron, diamond and netherite armor, pickaxes and axes. */
public final class ModEquipment {
    public record Entry(int tier, Equipment.Kind kind, Item vanilla, DeferredItem<? extends Item> modular) {}

    public static final List<Entry> ALL = new ArrayList<>();

    private static DeferredItem<? extends Item> armor(String name, Holder<ArmorMaterial> material, ArmorItem.Type type, int mult, boolean fire) {
        Item.Properties props = new Item.Properties().durability(type.getDurability(mult));
        if (fire) props = props.fireResistant();
        return ModItems.ITEMS.registerItem(name, p -> new ModularArmorItem(material, type, p), props);
    }

    private static DeferredItem<? extends Item> pickaxe(String name, Tier tier, boolean fire) {
        Item.Properties props = new Item.Properties().attributes(DiggerItem.createAttributes(tier, 1.0f, -2.8f));
        if (fire) props = props.fireResistant();
        return ModItems.ITEMS.registerItem(name, p -> new ModularPickaxeItem(tier, p), props);
    }

    private static DeferredItem<? extends Item> axe(String name, Tier tier, float damage, float speed, boolean fire) {
        Item.Properties props = new Item.Properties().attributes(DiggerItem.createAttributes(tier, damage, speed));
        if (fire) props = props.fireResistant();
        return ModItems.ITEMS.registerItem(name, p -> new ModularAxeItem(tier, p), props);
    }

    private static void set(int tier, String name, Holder<ArmorMaterial> material, int mult, Tier toolTier, boolean fire,
                            float axeDamage, float axeSpeed,
                            Item helmet, Item chest, Item legs, Item boots, Item pickaxe, Item axe) {
        String p = "modular_" + name + "_";
        ALL.add(new Entry(tier, Equipment.Kind.HELMET, helmet, armor(p + "helmet", material, ArmorItem.Type.HELMET, mult, fire)));
        ALL.add(new Entry(tier, Equipment.Kind.CHEST, chest, armor(p + "chestplate", material, ArmorItem.Type.CHESTPLATE, mult, fire)));
        ALL.add(new Entry(tier, Equipment.Kind.LEGS, legs, armor(p + "leggings", material, ArmorItem.Type.LEGGINGS, mult, fire)));
        ALL.add(new Entry(tier, Equipment.Kind.BOOTS, boots, armor(p + "boots", material, ArmorItem.Type.BOOTS, mult, fire)));
        ALL.add(new Entry(tier, Equipment.Kind.PICKAXE, pickaxe, pickaxe(p + "pickaxe", toolTier, fire)));
        ALL.add(new Entry(tier, Equipment.Kind.AXE, axe, axe(p + "axe", toolTier, axeDamage, axeSpeed, fire)));
    }

    static {
        set(1, "iron", ArmorMaterials.IRON, 15, Tiers.IRON, false, 6.0f, -3.1f,
                Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_PICKAXE, Items.IRON_AXE);
        set(2, "diamond", ArmorMaterials.DIAMOND, 33, Tiers.DIAMOND, false, 5.0f, -3.0f,
                Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE);
        set(3, "netherite", ArmorMaterials.NETHERITE, 37, Tiers.NETHERITE, true, 5.0f, -3.0f,
                Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE);
    }

    /** Forces the class to load so that the items get registered. */
    public static void init() {}

    private ModEquipment() {}
}
