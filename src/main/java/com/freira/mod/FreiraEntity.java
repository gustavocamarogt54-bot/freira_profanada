package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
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
    private int esperaSumir = 0;
    private int aparicao = 0;
    private int chanceAtaque = 0;
    private boolean nasceuAparicao = false;
    private final CerebroFreira cerebro = new CerebroFreira(this);

    public FreiraEntity(EntityType<? extends Monster> tipo, Level level) {
        super(tipo, level);
        boolean extremo = Ajustes.MODO_EXTREMO.get();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(extremo ? 100.0 : Ajustes.VIDA.get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(extremo ? 12.0 : Ajustes.DANO.get());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(extremo ? 0.38 : Ajustes.VELOCIDADE.get());
        setHealth(getMaxHealth());
    }

    public static AttributeSupplier.Builder criarAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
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
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        this.goalSelector.addGoal(0, new OpenDoorGoal(this, false));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 40 == 0 && isPersistenceRequired() && level() instanceof ServerLevel mundo
                && Mundo.dados(mundo.getServer()).liberta) {
            discard();
            return;
        }
        if (ehPrincipal()) {
            criarClima();
        }

        if (atordoada > 0) {
            atordoada--;
            getNavigation().stop();
            return;
        }
        if (distraida > 0) {
            distraida--;
            if (isca != null && tickCount % 10 == 0) {
                getNavigation().moveTo(isca.getX() + 0.5, isca.getY(), isca.getZ() + 0.5, 0.9);
            }
            return;
        }

        if (aparicao > 0) {
            observar();
            return;
        }

        if (esperaSumir > 0) {
            esperaSumir--;
        }

        if (!estaPerseguindo() && cerebro.ocupada()) {
            cerebro.tick();
            return;
        }

        if (estaPerseguindo()) {
            if (!(getTarget() instanceof Player alvo) || !alvo.isAlive()
                    || alvo.isCreative() || alvo.isSpectator()
                    ) {
                voltarARezar();
                cerebro.esquecer();
            } else if (distanceTo(alvo) > 3.0F && ArmarioBlock.escondido(alvo)) {
                voltarARezar(); // escondeu a tempo: ela desiste na hora
                if (ehPrincipal()) {
                    cerebro.despistar();
                }
            } else if (ehPrincipal() && !cerebro.acompanhar(alvo)) {
                voltarARezar(); // perdeu de vista: o cerebro continua a cacada
            } else if (ehPrincipal() && getHealth() <= getMaxHealth() * 0.25F) {
                cerebro.talvezRecuar(alvo);
            } else if (esperaSumir == 0 && distanceTo(alvo) > 10.0 && !estaOlhando(alvo)
                    && !ArmarioBlock.escondido(alvo)) {
                aparecerAtras(alvo);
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

        boolean olhando = estaOlhando(jogador);
        if (!olhando && tempoSendoOlhada > 5 && esperaSumir == 0 && random.nextBoolean()) {
            aparecerAtras(jogador);
        }
        tempoSendoOlhada = olhando && !ArmarioBlock.escondido(jogador) ? tempoSendoOlhada + 1 : 0;

        boolean perto = distanceTo(jogador) < DISTANCIA_DESPERTAR && hasLineOfSight(jogador);
        if (perto || tempoSendoOlhada >= TICKS_OLHANDO) {
            perseguir(jogador);
        }
    }

    // Teleporta para alguns blocos atrás do jogador, se houver espaço
    private void aparecerAtras(Player jogador) {
        if (!ehPrincipal()) {
            return;
        }
        Vec3 frente = Vec3.directionFromRotation(0.0F, jogador.getYRot());
        double x = jogador.getX() - frente.x * 6.0;
        double z = jogador.getZ() - frente.z * 6.0;
        if (randomTeleport(x, jogador.getY() + 2.0, z, false)) {
            getNavigation().stop();
            playSound(SonsFreira.SUSSURRO.get(), 1.0F, 0.8F);
            esperaSumir = 200; // 10 segundos até poder sumir de novo
        } else {
            esperaSumir = 40;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return estaPerseguindo() ? null : SonsFreira.REZA.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260; // rezas mais raras
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SonsFreira.SUSSURRO.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SonsFreira.GRITO.get();
    }

    // Sinais de que a freira está por perto
    private void criarClima() {
        Player jogador = level().getNearestPlayer(getX(), getY(), getZ(),
                32.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (jogador == null) {
            return;
        }
        double distancia = distanceTo(jogador);

        // tela escurecendo
        if (Ajustes.ESCURECER_TELA.get() && distancia < 16.0 && tickCount % 60 == 0) {
            jogador.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false), this);
        }
        // sino ao longe
        if (!estaPerseguindo() && tickCount % 600 == 0) {
            jogador.playNotifySound(SonsFreira.SINO.get(), SoundSource.HOSTILE, 0.35F, 0.85F);
        }
        // sussurros
        if (distancia < 20.0 && tickCount % 220 == 0) {
            jogador.playNotifySound(SonsFreira.SUSSURRO.get(), SoundSource.HOSTILE, 0.55F, 0.9F + random.nextFloat() * 0.2F);
        }
        // coração batendo, mais rápido na perseguição
        if (distancia < 12.0 && tickCount % (estaPerseguindo() ? 15 : 35) == 0) {
            jogador.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F, 1.0F);
        }
        if (Ajustes.APAGAR_TOCHAS.get() && tickCount % 30 == 0) {
            apagarTocha();
        }
    }

    // Apaga uma tocha por vez. A tocha cai como item, nada se perde.
    private void apagarTocha() {
        if (!ForgeEventFactory.getMobGriefingEvent(level(), this)) {
            return;
        }
        BlockPos centro = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-8, -3, -8), centro.offset(8, 4, 8))) {
            BlockState bloco = level().getBlockState(pos);
            if (bloco.is(Blocks.TORCH) || bloco.is(Blocks.WALL_TORCH)
                    || bloco.is(Blocks.SOUL_TORCH) || bloco.is(Blocks.SOUL_WALL_TORCH)) {
                level().destroyBlock(pos, true, this);
                playSound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.8F);
                return;
            }
        }
    }

    public boolean veioDeAparicao() {
        return nasceuAparicao;
    }

    public void pararPerseguicao() {
        voltarARezar();
    }

    public void ouvir(BlockPos origem, Player autor) {
        if (!ehPrincipal() || estaPerseguindo()) {
            return;
        }
        if (aparicao > 0) {
            if (chanceAtaque == 0) {
                return; // antes da capela ela so observa
            }
            aparicao = 0;
        }
        cerebro.ouvir(origem, autor);
    }

    // Aparicao: observa de longe e some. As vezes, ataca.
    public void comecarAparicao(int chance) {
        chanceAtaque = chance;
        nasceuAparicao = true;
        aparicao = 800;
    }

    private void observar() {
        getNavigation().stop();
        Player jogador = level().getNearestPlayer(getX(), getY(), getZ(),
                64.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        aparicao--;
        if (jogador == null || aparicao <= 0) {
            desaparecer();
            return;
        }
        getLookControl().setLookAt(jogador, 30.0F, 30.0F);
        setYRot((float) (Math.atan2(jogador.getZ() - getZ(), jogador.getX() - getX()) * 180.0 / Math.PI) - 90.0F);
        setYBodyRot(getYRot());

        tempoSendoOlhada = estaOlhando(jogador) ? tempoSendoOlhada + 1 : 0;
        if (tempoSendoOlhada >= 30 || distanceTo(jogador) < 12.0) {
            if (random.nextInt(100) < chanceAtaque) {
                perseguir(jogador);
            } else {
                desaparecer();
            }
        }
    }

    public void desaparecer() {
        if (level() instanceof ServerLevel mundo) {
            mundo.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0, getZ(),
                    40, 0.3, 0.8, 0.3, 0.02);
        }
        playSound(SonsFreira.SUSSURRO.get(), 1.5F, 0.7F);
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag dados) {
        super.addAdditionalSaveData(dados);
        dados.putInt("Aparicao", aparicao);
        dados.putBoolean("NasceuAparicao", nasceuAparicao);
        dados.putInt("ChanceAtaque", chanceAtaque);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag dados) {
        super.readAdditionalSaveData(dados);
        aparicao = dados.getInt("Aparicao");
        nasceuAparicao = dados.getBoolean("NasceuAparicao");
        chanceAtaque = dados.getInt("ChanceAtaque");
    }

    // Irmãs não criam clima, não teleportam e não dão susto
    protected boolean ehPrincipal() {
        return true;
    }

    public float escala() {
        return 1.0F;
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        if (atordoada > 0 || distraida > 0
                || (alvo instanceof Player p && distanceTo(p) > 1.2F && ArmarioBlock.escondido(p))) {
            return false;
        }
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && ehPrincipal() && Ajustes.SUSTO_NA_TELA.get()
                && alvo instanceof ServerPlayer jogador) {
            Rede.susto(jogador);
        }
        return acertou;
    }

    // escondido no armario ela nao enxerga, a nao ser colada no jogador
    @Override
    public boolean hasLineOfSight(Entity alvo) {
        if (alvo instanceof Player jogador && distanceTo(jogador) > 1.2F
                && ArmarioBlock.escondido(jogador)) {
            return false;
        }
        return super.hasLineOfSight(alvo);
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

    private int ultimoGrito = -1000;
    private int atordoada = 0;   // agua benta
    private int distraida = 0;   // caixinha de musica
    private BlockPos isca;

    public void atordoar(int ticks) {
        atordoada = ticks;
        getNavigation().stop();
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6));
        playSound(SonsFreira.GRITO.get(), 1.0F, 1.4F);
    }

    public void atrair(BlockPos pos, int ticks) {
        if (estaPerseguindo()) {
            voltarARezar();
        }
        cerebro.esquecer();
        aparicao = 0;
        isca = pos;
        distraida = ticks;
    }

    protected void perseguir(Player jogador) {
        aparicao = 0;
        distraida = 0;
        if (ehPrincipal()) {
            cerebro.iniciarPerseguicao(jogador);
        }
        this.entityData.set(PERSEGUINDO, true);
        setTarget(jogador);
        tempoSendoOlhada = 0;
        // evita repetir o grito toda vez que ela volta a perseguir
        if (tickCount - ultimoGrito > 400) {
            ultimoGrito = tickCount;
            playSound(SonsFreira.GRITO.get(), 1.3F, 0.95F + random.nextFloat() * 0.1F);
            playSound(SonsFreira.SINO.get(), 1.2F, 1.0F);
        }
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
