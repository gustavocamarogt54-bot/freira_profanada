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
        detalhes(raiz);
        return LayerDefinition.create(malha, 64, 64);
    }

    // Peças em relevo: rosto, mandíbula, espinhos, garras, corcunda e trapos
    private static void detalhes(PartDefinition raiz) {
        PartDefinition cabeca = raiz.getChild("head");
        PartDefinition corpo = raiz.getChild("body");
        PartDefinition bracoD = raiz.getChild("right_arm");
        PartDefinition bracoE = raiz.getChild("left_arm");
        cabeca.addOrReplaceChild("testa", CubeListBuilder.create()
                .texOffs(22, 50).addBox(-4F, -7.2F, -4.8F, 8.0F, 1.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("nariz", CubeListBuilder.create()
                .texOffs(16, 50).addBox(-0.5F, -4.4F, -5.0F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("presa0", CubeListBuilder.create()
                .texOffs(42, 50).addBox(-2.8F, -2.2F, -4.6F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("presa1", CubeListBuilder.create()
                .texOffs(42, 50).addBox(-1.4F, -1.9000000000000001F, -4.6F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("presa2", CubeListBuilder.create()
                .texOffs(42, 50).addBox(0.4F, -2.2F, -4.6F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("presa3", CubeListBuilder.create()
                .texOffs(42, 50).addBox(1.8F, -1.9000000000000001F, -4.6F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        PartDefinition mandibula = cabeca.addOrReplaceChild("mandibula", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-3F, 0F, -4.6F, 6.0F, 2.0F, 1.0F), PartPose.ZERO);
        mandibula.addOrReplaceChild("presa_baixo0", CubeListBuilder.create()
                .texOffs(42, 50).addBox(-2.2F, -0.8F, -4.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        mandibula.addOrReplaceChild("presa_baixo1", CubeListBuilder.create()
                .texOffs(42, 50).addBox(-0.4F, -0.8F, -4.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        mandibula.addOrReplaceChild("presa_baixo2", CubeListBuilder.create()
                .texOffs(42, 50).addBox(1.3F, -0.8F, -4.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho0", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-4F, -11.2F, -3F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho1", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-2F, -10.6F, -4.2F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho2", CubeListBuilder.create()
                .texOffs(0, 56).addBox(0.9F, -11.2F, -4.4F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho3", CubeListBuilder.create()
                .texOffs(0, 56).addBox(3F, -10.399999999999999F, -3F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho4", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-3.6F, -10.799999999999999F, 1F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho5", CubeListBuilder.create()
                .texOffs(0, 56).addBox(2.6F, -11.2F, 1.5F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("espinho6", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-0.5F, -10.5F, 3F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("veu_solto0", CubeListBuilder.create()
                .texOffs(54, 50).addBox(-5.4F, 0F, 0.5F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
        cabeca.addOrReplaceChild("veu_solto1", CubeListBuilder.create()
                .texOffs(54, 50).addBox(3.4F, 0F, 1.5F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
        bracoD.addOrReplaceChild("right_arm_garra0", CubeListBuilder.create()
                .texOffs(48, 50).addBox(-2.9F, 9.6F, -1.4F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        bracoD.addOrReplaceChild("right_arm_garra1", CubeListBuilder.create()
                .texOffs(48, 50).addBox(-1.5F, 9.6F, -1.7F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        bracoD.addOrReplaceChild("right_arm_garra2", CubeListBuilder.create()
                .texOffs(48, 50).addBox(-0.10000000000000009F, 9.6F, -1.4F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        bracoE.addOrReplaceChild("left_arm_garra0", CubeListBuilder.create()
                .texOffs(48, 50).addBox(-0.9F, 9.6F, -1.4F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        bracoE.addOrReplaceChild("left_arm_garra1", CubeListBuilder.create()
                .texOffs(48, 50).addBox(0.4999999999999999F, 9.6F, -1.7F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        bracoE.addOrReplaceChild("left_arm_garra2", CubeListBuilder.create()
                .texOffs(48, 50).addBox(1.9F, 9.6F, -1.4F, 1.0F, 4.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("corcunda", CubeListBuilder.create()
                .texOffs(22, 54).addBox(-3F, 0.5F, 1.8F, 6.0F, 5.0F, 2.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("cruz_v", CubeListBuilder.create()
                .texOffs(6, 56).addBox(-0.5F, 4F, -3.1F, 1.0F, 5.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("cruz_h", CubeListBuilder.create()
                .texOffs(12, 56).addBox(-1.5F, 7F, -3.15F, 3.0F, 1.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("trapo0", CubeListBuilder.create()
                .texOffs(54, 50).addBox(-5.6F, 14F, -1F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("trapo1", CubeListBuilder.create()
                .texOffs(54, 50).addBox(3.6F, 13F, 0F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("trapo2", CubeListBuilder.create()
                .texOffs(54, 50).addBox(-3F, 16F, -3.6F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
        corpo.addOrReplaceChild("trapo3", CubeListBuilder.create()
                .texOffs(54, 50).addBox(1.5F, 15F, 2.8F, 2.0F, 8.0F, 1.0F), PartPose.ZERO);
    }

    private final ModelPart mandibula;

    public FreiraModel(ModelPart raiz) {
        super(raiz);
        this.mandibula = raiz.getChild("head").getChild("mandibula");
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
        // a boca se abre e treme na perseguição
        mandibula.y = freira.estaPerseguindo()
                ? 1.8F + (float) Math.sin(idade * 1.9F) * 0.7F : 0.0F;
        hat.copyFrom(head);
    }
}
