package com.freira.mod.client;

import com.freira.mod.FreiraEntity;
import com.freira.mod.FreiraMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FreiraRenderer extends HumanoidMobRenderer<FreiraEntity, HumanoidModel<FreiraEntity>> {
    private static final ResourceLocation TEXTURA =
            new ResourceLocation(FreiraMod.MODID, "textures/entity/freira.png");

    public FreiraRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new FreiraModel(contexto.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    // Deixa a freira mais alta que o jogador
    @Override
    protected void scale(FreiraEntity freira, PoseStack pose, float parcial) {
        pose.scale(1.1F, 1.2F, 1.1F);
    }

    @Override
    public ResourceLocation getTextureLocation(FreiraEntity freira) {
        return TEXTURA;
    }
}
