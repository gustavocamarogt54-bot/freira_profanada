package com.freira.mod.client;

import com.freira.mod.FreiraEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

public class FreiraModel extends HumanoidModel<FreiraEntity> {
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
        hat.copyFrom(head);
    }
}
