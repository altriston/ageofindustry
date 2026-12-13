package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.robot.CollectorRobotEntity;
import com.ageofindustry.robot.MechanicalHelperEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, AgeOfIndustry.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<CollectorRobotEntity>> COLLECTOR = TYPES.register("collector_robot",
            () -> EntityType.Builder.of(CollectorRobotEntity::new, MobCategory.MISC)
                    .sized(0.9f, 0.9f).clientTrackingRange(10).build("collector_robot"));

    public static final DeferredHolder<EntityType<?>, EntityType<MechanicalHelperEntity>> HELPER = TYPES.register("mechanical_helper",
            () -> EntityType.Builder.of(MechanicalHelperEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.5f).clientTrackingRange(10).build("mechanical_helper"));
}
