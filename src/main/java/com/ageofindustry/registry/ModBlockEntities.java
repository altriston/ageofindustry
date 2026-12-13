package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.machine.MachineBlockEntity;
import com.ageofindustry.mill.HandPressBlockEntity;
import com.ageofindustry.mill.MillBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AgeOfIndustry.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> MACHINE = TYPES.register("machine",
            () -> BlockEntityType.Builder.of(MachineBlockEntity::new,
                    ModBlocks.MACHINES.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));



    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillBlockEntity>> MILL = TYPES.register("mill",
            () -> BlockEntityType.Builder.of(MillBlockEntity::new, ModBlocks.MILL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HandPressBlockEntity>> HAND_PRESS = TYPES.register("hand_press",
            () -> BlockEntityType.Builder.of(HandPressBlockEntity::new, ModBlocks.HAND_PRESS.get()).build(null));
}
