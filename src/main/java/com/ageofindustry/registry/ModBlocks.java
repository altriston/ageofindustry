package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.machine.MachineBlock;
import com.ageofindustry.machine.MachineSpec;
import com.ageofindustry.machine.ModMachines;
import com.ageofindustry.mechanical.GearboxBlock;
import com.ageofindustry.mechanical.ShaftBlock;
import com.ageofindustry.mechanical.WaterWheelBlock;
import com.ageofindustry.mechanical.WindmillBlock;
import com.ageofindustry.steam.SteamBoilerBlock;
import com.ageofindustry.steam.SteamEngineBlock;
import com.ageofindustry.steam.SteamPipeBlock;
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
    public static final DeferredBlock<MachineBlock> ALLOY_FURNACE = machine(ModMachines.ALLOY_FURNACE);
    public static final DeferredBlock<MachineBlock> INDUSTRIAL_GRINDER = machine(ModMachines.INDUSTRIAL_GRINDER);
    public static final DeferredBlock<MachineBlock> ASSEMBLER = machine(ModMachines.ASSEMBLER);

    // Mechanical power
    public static final DeferredBlock<ShaftBlock> SHAFT = BLOCKS.register("shaft", () -> new ShaftBlock(
            BlockBehaviour.Properties.of().strength(2.0f, 4.0f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredBlock<GearboxBlock> GEARBOX = BLOCKS.register("gearbox", () -> new GearboxBlock(
            BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<WaterWheelBlock> WATER_WHEEL = BLOCKS.register("water_wheel", () -> new WaterWheelBlock(
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredBlock<WindmillBlock> WINDMILL = BLOCKS.register("windmill", () -> new WindmillBlock(
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion()));

    // Steam
    public static final DeferredBlock<SteamBoilerBlock> STEAM_BOILER = BLOCKS.register("steam_boiler", () -> new SteamBoilerBlock(
            BlockBehaviour.Properties.of().strength(3.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(SteamBoilerBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<SteamPipeBlock> STEAM_PIPE = BLOCKS.register("steam_pipe", () -> new SteamPipeBlock(
            BlockBehaviour.Properties.of().strength(2.0f, 4.0f).sound(SoundType.COPPER).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredBlock<SteamEngineBlock> STEAM_ENGINE = BLOCKS.register("steam_engine", () -> new SteamEngineBlock(
            BlockBehaviour.Properties.of().strength(3.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(SteamEngineBlock.LIT) ? 6 : 0)));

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
        ModItems.ITEMS.registerSimpleBlockItem(SHAFT);
        ModItems.ITEMS.registerSimpleBlockItem(GEARBOX);
        ModItems.ITEMS.registerSimpleBlockItem(WATER_WHEEL);
        ModItems.ITEMS.registerSimpleBlockItem(WINDMILL);
        ModItems.ITEMS.registerSimpleBlockItem(STEAM_BOILER);
        ModItems.ITEMS.registerSimpleBlockItem(STEAM_PIPE);
        ModItems.ITEMS.registerSimpleBlockItem(STEAM_ENGINE);
        for (DeferredBlock<MachineBlock> b : MACHINES) ModItems.ITEMS.registerSimpleBlockItem(b);
    }
}
