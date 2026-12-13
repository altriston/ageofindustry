package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.guide.GuideBookItem;
import com.ageofindustry.mill.HammerItem;
import com.ageofindustry.modular.ModuleItem;
import com.ageofindustry.modular.Modules;
import com.ageofindustry.robot.RobotItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AgeOfIndustry.MODID);

    // Guide book (quests + guides)
    public static final DeferredItem<GuideBookItem> GUIDE_BOOK = ITEMS.registerItem("guide_book", GuideBookItem::new, new Item.Properties().stacksTo(1));
    // Robots
    public static final DeferredItem<RobotItem> COLLECTOR_ROBOT = ITEMS.registerItem("collector_robot",
            p -> new RobotItem(p, ModEntities.COLLECTOR), new Item.Properties().stacksTo(1));
    public static final DeferredItem<RobotItem> MECHANICAL_HELPER = ITEMS.registerItem("mechanical_helper",
            p -> new RobotItem(p, ModEntities.HELPER), new Item.Properties().stacksTo(1));

    // Modules
    public static final DeferredItem<Item> MODULE_CORE = ITEMS.registerSimpleItem("module_core");
    public static final Map<String, DeferredItem<ModuleItem>> MODULES = new LinkedHashMap<>();

    static {
        for (String id : Modules.TYPES.keySet()) {
            MODULES.put(id, ITEMS.registerItem("module_" + id, p -> new ModuleItem(p, id), new Item.Properties().stacksTo(16)));
        }
    }

    // Tools
    public static final DeferredItem<HammerItem> HAMMER = ITEMS.registerItem("hammer", HammerItem::new, new Item.Properties().durability(96));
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
    // Robotics
    public static final DeferredItem<Item> ROBOT_PART = ITEMS.registerSimpleItem("robot_part");
    // Alloys
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");

    static {
        ModBlocks.registerBlockItems();
    }
}
