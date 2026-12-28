package com.freira.mod.client;

import com.freira.mod.FreiraEntity;
import net.minecraft.client.model.HumanoidModel;
import com.freira.mod.FreiraMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class FreiraModel extends HumanoidModel<FreiraEntity> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(
            new ResourceLocation(FreiraMod.MODID, "freira"), "main");

    // Corpo humano mais a saia longa e a cauda do véu
    public static LayerDefinition criarModelo() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition raiz = malha.getRoot();
        raiz.getChild("body").addOrReplaceChild("saia", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-5.0F, 11.0F, -3.0F, 10.0F, 12.0F, 6.0F), PartPose.ZERO);
        raiz.getChild("head").addOrReplaceChild("veu", CubeListBuilder.create()
                .texOffs(32, 32).addBox(-4.5F, -6.0F, 3.5F, 9.0F, 11.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(malha, 64, 64);
    }

    public FreiraModel(ModelPart raiz) {
        super(raiz);
    }

    @Override
    public void setupAnim(FreiraEntity freira, float balanco, float forca,
                          float idade, float giroCabeca, float inclinacaoCabeca) {
        super.setupAnim(freira, balanco, forca, idade, giroCabeca, inclinacaoCabeca);

        if (freira.estaPerseguindo()) {
            // braços esticados para agarrar
            rightArm.xRot = -1.5F;
            leftArm.xRot = -1.5F;
            // cabeça torta, tremendo sem parar
            head.zRot = 0.45F + (float) Math.sin(idade * 2.7F) * 0.2F;
        } else {
            // mãos juntas, cabeça baixa
            rightArm.xRot = -1.0F;
            rightArm.yRot = -0.6F;
            leftArm.xRot = -1.0F;
            leftArm.yRot = 0.6F;
            head.xRot = 0.5F;
            head.yRot = 0.0F;
            // de vez em quando o pescoço estala para o lado
            head.zRot = (idade + freira.getId() * 17) % 90 < 5 ? 0.7F : 0.0F;
        }
        // movimentos quebrados: um ombro estala de repente
        if ((idade + freira.getId() * 31) % 70 < 3) {
            leftArm.zRot -= 0.6F;
        }
        hat.copyFrom(head);
    }
}
