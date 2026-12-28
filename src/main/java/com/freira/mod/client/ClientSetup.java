package com.freira.mod.client;

import com.freira.mod.FreiraMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FreiraMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registrarModelo(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FreiraModel.CAMADA, FreiraModel::criarModelo);
    }

    @SubscribeEvent
    public static void registrarVisual(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FreiraMod.FREIRA.get(), FreiraRenderer::new);
    }
}
