package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.guide.GuideBookItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AgeOfIndustry.MODID);

    // Guide book (quests + guides)
    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.registerItem("guide_book", GuideBookItem::new, new Item.Properties().stacksTo(1));
    // Plates
    public static final DeferredItem<Item> IRON_PLATE = ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> COPPER_PLATE = ITEMS.registerSimpleItem("copper_plate");
    // Dusts (crusher / grinder output)
    public static final DeferredItem<Item> IRON_DUST = ITEMS.registerSimpleItem("iron_dust");
    public static final DeferredItem<Item> COPPER_DUST = ITEMS.registerSimpleItem("copper_dust");
    public static final DeferredItem<Item> GOLD_DUST = ITEMS.registerSimpleItem("gold_dust");
    public static final DeferredItem<Item> COAL_DUST = ITEMS.registerSimpleItem("coal_dust");
    // Mechanical
    public static final DeferredItem<Item> GEAR = ITEMS.registerSimpleItem("gear");
    public static final DeferredItem<Item> MECHANICAL_PART = ITEMS.registerSimpleItem("mechanical_part");
    // Electrical
    public static final DeferredItem<Item> ELECTRICAL_COMPONENT = ITEMS.registerSimpleItem("electrical_component");
    public static final DeferredItem<Item> COPPER_WIRE = ITEMS.registerSimpleItem("copper_wire");
    // Robotics / mount
    public static final DeferredItem<Item> ROBOT_PART = ITEMS.registerSimpleItem("robot_part");
    public static final DeferredItem<Item> MOUNT_PART = ITEMS.registerSimpleItem("mount_part");
    // Alloys
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");

    static {
        ModBlocks.registerBlockItems();
    }
}
