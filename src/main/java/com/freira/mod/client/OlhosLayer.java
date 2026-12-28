package com.freira.mod.client;

import com.freira.mod.FreiraEntity;
import com.freira.mod.FreiraMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** Olhos que brilham no escuro. */
public class OlhosLayer extends EyesLayer<FreiraEntity, HumanoidModel<FreiraEntity>> {
    private static final RenderType OLHOS = RenderType.eyes(
            new ResourceLocation(FreiraMod.MODID, "textures/entity/freira_olhos.png"));

    public OlhosLayer(RenderLayerParent<FreiraEntity, HumanoidModel<FreiraEntity>> dono) {
        super(dono);
    }

    @Override
    public RenderType renderType() {
        return OLHOS;
    }
}
