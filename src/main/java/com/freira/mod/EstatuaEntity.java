package com.freira.mod;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Estatua: so anda quando ninguem esta olhando. */
public class EstatuaEntity extends FreiraEntity {
    private int espera = 0;

    public EstatuaEntity(EntityType<? extends Monster> tipo, Level level) {
        super(tipo, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.0);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.36);
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        setHealth(getMaxHealth());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected boolean ehPrincipal() {
        return false;
    }

    @Override
    public float escala() {
        return 0.95F;
    }

    @Override
    protected void perseguir(Player jogador) {
        // a estatua nao grita nem persegue como as outras
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource fonte) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }

    private boolean vistaPor(Player jogador) {
        Vec3 visao = jogador.getViewVector(1.0F).normalize();
        Vec3 ate = position().add(0, 1.0, 0).subtract(jogador.getEyePosition()).normalize();
        return visao.dot(ate) > 0.4 && jogador.hasLineOfSight(this);
    }

    @Override
    protected void customServerAiStep() {
        if (espera > 0) {
            espera--;
        }
        if (tickCount % 40 == 0 && level() instanceof net.minecraft.server.level.ServerLevel mundo
                && Mundo.dados(mundo.getServer()).liberta) {
            discard();
            return;
        }
        boolean parada = false;
        for (Player outro : level().players()) {
            if (!outro.isSpectator() && distanceTo(outro) < 48.0F && vistaPor(outro)) {
                parada = true;
                break;
            }
        }
        Player jogador = level().getNearestPlayer(getX(), getY(), getZ(),
                20.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (parada || jogador == null || ArmarioBlock.escondido(jogador)) {
            getNavigation().stop();
            getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0.0);
            setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            return;
        }
        if (tickCount % 5 == 0) {
            getNavigation().moveTo(jogador, 1.1);
            if (tickCount % 15 == 0) {
                playSound(SoundEvents.STONE_STEP, 1.0F, 0.6F);
            }
        }
        if (espera == 0 && distanceTo(jogador) < 1.6F) {
            doHurtTarget(jogador);
            espera = 30;
        }
    }
}
