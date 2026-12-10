package com.ageofindustry;

import com.ageofindustry.network.QuestSyncPayload;
import com.ageofindustry.registry.ModBlockEntities;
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
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.STEAM_BOILER.get(),
                (be, side) -> be.io());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.STEAM_BOILER.get(),
                (be, side) -> be.tank());
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(QuestSyncPayload.TYPE, QuestSyncPayload.STREAM_CODEC, QuestSyncPayload::handle);
    }
}
