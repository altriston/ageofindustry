package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.registry.ModEntities;
import com.ageofindustry.registry.ModMenus;
import com.ageofindustry.robot.CollectorRobotEntity;
import com.ageofindustry.robot.MechanicalHelperEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AgeOfIndustry.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MACHINE.get(), MachineScreen::new);
        event.register(ModMenus.MILL.get(), MillScreen::new);
        event.register(ModMenus.MODULAR_TABLE.get(), ModularTableScreen::new);
    }

    public static final ModelLayerLocation COLLECTOR_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "collector_robot"), "main");
    public static final ModelLayerLocation HELPER_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "mechanical_helper"), "main");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(COLLECTOR_LAYER, CollectorModel::createLayer);
        event.registerLayerDefinition(HELPER_LAYER, HelperModel::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ResourceLocation collectorTex = ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/entity/collector_robot.png");
        ResourceLocation helperTex = ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/entity/mechanical_helper.png");
        event.registerEntityRenderer(ModEntities.COLLECTOR.get(), ctx ->
                new RobotRenderer<CollectorRobotEntity, CollectorModel<CollectorRobotEntity>>(
                        ctx, new CollectorModel<>(ctx.bakeLayer(COLLECTOR_LAYER)), collectorTex, 0.45f));
        event.registerEntityRenderer(ModEntities.HELPER.get(), ctx ->
                new RobotRenderer<MechanicalHelperEntity, HelperModel<MechanicalHelperEntity>>(
                        ctx, new HelperModel<>(ctx.bakeLayer(HELPER_LAYER)), helperTex, 0.35f));
    }
}
