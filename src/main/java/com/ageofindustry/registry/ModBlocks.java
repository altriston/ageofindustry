package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.machine.MachineBlock;
import com.ageofindustry.machine.MachineSpec;
import com.ageofindustry.machine.ModMachines;
import com.ageofindustry.mill.HandPressBlock;
import com.ageofindustry.mill.MillBlock;
import com.ageofindustry.modular.ModularTableBlock;
import com.ageofindustry.mechanical.GearboxBlock;
import com.ageofindustry.mechanical.ShaftBlock;
import com.ageofindustry.mechanical.WaterWheelBlock;
import com.ageofindustry.mechanical.WindmillBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AgeOfIndustry.MODID);

    /** All recipe machines, used for block entity type and block items. */
    public static final List<DeferredBlock<MachineBlock>> MACHINES = new ArrayList<>();

    public static final DeferredBlock<Block> MACHINE_CASING = BLOCKS.registerSimpleBlock("machine_casing",
            BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final DeferredBlock<MachineBlock> CRUSHER = machine(ModMachines.CRUSHER);
    public static final DeferredBlock<MachineBlock> MECHANICAL_PRESS = machine(ModMachines.MECHANICAL_PRESS);
    public static final DeferredBlock<MachineBlock> FORGE = machine(ModMachines.FORGE);

    // Primitive age
    public static final DeferredBlock<MillBlock> MILL = BLOCKS.register("mill", () -> new MillBlock(
            BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredBlock<HandPressBlock> HAND_PRESS = BLOCKS.register("hand_press", () -> new HandPressBlock(
            BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.WOOD).noOcclusion()));

    // Modular tables (tier 1 iron, 2 diamond, 3 netherite)
    public static final DeferredBlock<ModularTableBlock> MODULAR_TABLE = BLOCKS.register("modular_table", () -> new ModularTableBlock(1,
            BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<ModularTableBlock> MODULAR_TABLE_MK2 = BLOCKS.register("modular_table_mk2", () -> new ModularTableBlock(2,
            BlockBehaviour.Properties.of().strength(3.5f, 8.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<ModularTableBlock> MODULAR_TABLE_MK3 = BLOCKS.register("modular_table_mk3", () -> new ModularTableBlock(3,
            BlockBehaviour.Properties.of().strength(4.0f, 10.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // Mechanical power
    public static final DeferredBlock<ShaftBlock> SHAFT = BLOCKS.register("shaft", () -> new ShaftBlock(
            BlockBehaviour.Properties.of().strength(2.0f, 4.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredBlock<GearboxBlock> GEARBOX = BLOCKS.register("gearbox", () -> new GearboxBlock(
            BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<WaterWheelBlock> WATER_WHEEL = BLOCKS.register("water_wheel", () -> new WaterWheelBlock(
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredBlock<WindmillBlock> WINDMILL = BLOCKS.register("windmill", () -> new WindmillBlock(
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion()));

    private static DeferredBlock<MachineBlock> machine(MachineSpec spec) {
        DeferredBlock<MachineBlock> block = BLOCKS.register(spec.id(), () -> new MachineBlock(spec,
                BlockBehaviour.Properties.of().strength(3.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()
                        .lightLevel(state -> state.getValue(MachineBlock.LIT) ? 8 : 0)));
        MACHINES.add(block);
        return block;
    }

    /** Registers BlockItems (called from ModItems so ordering in the creative tab is predictable). */
    public static void registerBlockItems() {
        ModItems.ITEMS.registerSimpleBlockItem(MACHINE_CASING);
        ModItems.ITEMS.registerSimpleBlockItem(MILL);
        ModItems.ITEMS.registerSimpleBlockItem(HAND_PRESS);
        ModItems.ITEMS.registerSimpleBlockItem(MODULAR_TABLE);
        ModItems.ITEMS.registerSimpleBlockItem(MODULAR_TABLE_MK2);
        ModItems.ITEMS.registerSimpleBlockItem(MODULAR_TABLE_MK3);
        ModItems.ITEMS.registerSimpleBlockItem(SHAFT);
        ModItems.ITEMS.registerSimpleBlockItem(GEARBOX);
        ModItems.ITEMS.registerSimpleBlockItem(WATER_WHEEL);
        ModItems.ITEMS.registerSimpleBlockItem(WINDMILL);
        for (DeferredBlock<MachineBlock> b : MACHINES) ModItems.ITEMS.registerSimpleBlockItem(b);
    }
}
