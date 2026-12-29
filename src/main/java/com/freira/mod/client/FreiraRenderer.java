package com.freira.mod.client;

import com.freira.mod.FreiraEntity;
import com.freira.mod.FreiraMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FreiraRenderer extends HumanoidMobRenderer<FreiraEntity, HumanoidModel<FreiraEntity>> {
    private static final ResourceLocation TEXTURA =
            new ResourceLocation(FreiraMod.MODID, "textures/entity/freira.png");

    private static final ResourceLocation PEDRA =
            new ResourceLocation(FreiraMod.MODID, "textures/entity/estatua.png");

    public FreiraRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new FreiraModel(contexto.bakeLayer(FreiraModel.CAMADA)), 0.5F);
        addLayer(new OlhosLayer(this));
    }

    // Deixa a freira mais alta que o jogador
    @Override
    protected void scale(FreiraEntity freira, PoseStack pose, float parcial) {
        float e = freira.escala();
        pose.scale(1.1F * e, 1.2F * e, 1.1F * e);
    }

    @Override
    public ResourceLocation getTextureLocation(FreiraEntity freira) {
        return freira instanceof com.freira.mod.EstatuaEntity ? PEDRA : TEXTURA;
    }
}
