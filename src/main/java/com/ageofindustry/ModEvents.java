package com.ageofindustry;

import com.ageofindustry.network.QuestSyncPayload;
import com.ageofindustry.registry.ModBlockEntities;
import com.ageofindustry.registry.ModEntities;
import com.ageofindustry.robot.RobotEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Mod-bus events (common side). */
@EventBusSubscriber(modid = AgeOfIndustry.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MACHINE.get(),
                (be, side) -> be.io());
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(QuestSyncPayload.TYPE, QuestSyncPayload.STREAM_CODEC, QuestSyncPayload::handle);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.COLLECTOR.get(), RobotEntity.createRobotAttributes().build());
        event.put(ModEntities.HELPER.get(), RobotEntity.createRobotAttributes().build());
    }
}
