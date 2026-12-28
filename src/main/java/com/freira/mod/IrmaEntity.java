package com.freira.mod;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Irma possuida: fraca, mas chama as outras quando ve alguem. */
public class IrmaEntity extends FreiraEntity {
    public IrmaEntity(EntityType<? extends Monster> tipo, Level level) {
        super(tipo, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(16.0);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3);
        setHealth(getMaxHealth());
    }

    @Override
    protected boolean ehPrincipal() {
        return false;
    }

    @Override
    public float escala() {
        return 0.82F;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!estaPerseguindo()) {
            Player jogador = level().getNearestPlayer(getX(), getY(), getZ(),
                    9.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            if (jogador != null && hasLineOfSight(jogador)) {
                perseguir(jogador);
            }
        }
    }

    @Override
    protected void perseguir(Player jogador) {
        super.perseguir(jogador);
        for (FreiraEntity outra : level().getEntitiesOfClass(FreiraEntity.class,
                getBoundingBox().inflate(20.0))) {
            if (outra != this && !outra.estaPerseguindo()) {
                outra.perseguir(jogador);
            }
        }
    }
}
