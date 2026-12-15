package com.maniac.client;

import com.maniac.ManiacMod;
import com.maniac.client.model.NunModel;
import com.maniac.client.model.PennywiseModel;
import com.maniac.client.renderer.NunRenderer;
import com.maniac.client.renderer.PennywiseRenderer;
import com.maniac.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NunModel.LAYER_LOCATION, NunModel::createBodyLayer);
        event.registerLayerDefinition(PennywiseModel.LAYER_LOCATION, PennywiseModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NUN.get(), NunRenderer::new);
        event.registerEntityRenderer(ModEntities.PENNYWISE.get(), PennywiseRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(ClientInputEvents.OPEN_LOBBY);
        event.register(ClientInputEvents.OPEN_CHAT);
        event.register(ClientInputEvents.ABILITY_TRAP);
        event.register(ClientInputEvents.ABILITY_INVIS);
        event.register(ClientInputEvents.ABILITY_GRAB);
        event.register(ClientInputEvents.ABILITY_FAKE);
    }

    private ClientModEvents() {}
}
