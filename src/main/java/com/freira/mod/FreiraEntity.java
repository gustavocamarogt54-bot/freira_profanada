package com.freira.mod;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FreiraEntity extends Monster {
    // Ajuste aqui para deixar mais fácil ou mais difícil
    private static final double DISTANCIA_DESPERTAR = 6.0;
    private static final double DISTANCIA_OLHAR = 32.0;
    private static final int TICKS_OLHANDO = 40; // 20 ticks = 1 segundo
    private static final double DISTANCIA_DESISTIR = 40.0;

    private static final EntityDataAccessor<Boolean> PERSEGUINDO =
            SynchedEntityData.defineId(FreiraEntity.class, EntityDataSerializers.BOOLEAN);

    private int tempoSendoOlhada = 0;

    public FreiraEntity(EntityType<? extends Monster> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder criarAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PERSEGUINDO, false);
    }

    public boolean estaPerseguindo() {
        return this.entityData.get(PERSEGUINDO);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (estaPerseguindo()) {
            if (!(getTarget() instanceof Player alvo) || !alvo.isAlive()
                    || alvo.isCreative() || alvo.isSpectator()
                    || distanceTo(alvo) > DISTANCIA_DESISTIR) {
                voltarARezar();
            }
            return;
        }

        getNavigation().stop();
        Player jogador = level().getNearestPlayer(getX(), getY(), getZ(),
                DISTANCIA_OLHAR, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (jogador == null) {
            tempoSendoOlhada = 0;
            return;
        }

        tempoSendoOlhada = estaOlhando(jogador) ? tempoSendoOlhada + 1 : 0;

        boolean perto = distanceTo(jogador) < DISTANCIA_DESPERTAR && hasLineOfSight(jogador);
        if (perto || tempoSendoOlhada >= TICKS_OLHANDO) {
            perseguir(jogador);
        }
    }

    private boolean estaOlhando(Player jogador) {
        Vec3 visao = jogador.getViewVector(1.0F).normalize();
        Vec3 ate = new Vec3(getX() - jogador.getX(),
                getEyeY() - jogador.getEyeY(),
                getZ() - jogador.getZ());
        double distancia = ate.length();
        return visao.dot(ate.normalize()) > 1.0 - 0.05 / distancia
                && jogador.hasLineOfSight(this);
    }

    private void perseguir(Player jogador) {
        this.entityData.set(PERSEGUINDO, true);
        setTarget(jogador);
        tempoSendoOlhada = 0;
        playSound(SoundEvents.GHAST_SCREAM, 1.5F, 0.6F);
        playSound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
    }

    private void voltarARezar() {
        this.entityData.set(PERSEGUINDO, false);
        setTarget(null);
        getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean levouDano = super.hurt(fonte, dano);
        if (levouDano && !level().isClientSide && !estaPerseguindo()
                && fonte.getEntity() instanceof Player jogador
                && !jogador.isCreative()) {
            perseguir(jogador);
        }
        return levouDano;
    }
}
