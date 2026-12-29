package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Decide o que a freira faz quando nao esta apenas rezando. */
public class CerebroFreira {
    public enum Estado {
        DORMENTE, ESPREITANDO, INVESTIGANDO, CACANDO, PERSEGUINDO,
        PROCURANDO, EMBOSCADA, RECUANDO, ENFURECIDA
    }

    private static final UUID BONUS_VELOCIDADE = UUID.fromString("6f1c2d8a-52b4-4c0e-9a3f-1d7e5b2a9c11");
    private static final UUID BONUS_DANO = UUID.fromString("9b7e4a10-0c6d-4f2b-8e51-3a2d6c9f7b22");

    private final FreiraEntity freira;
    private Estado estado = Estado.DORMENTE;
    private BlockPos ultimaPosicao;
    private UUID presa;
    private int relogio;   // ticks que faltam no estado atual
    private int semVer;    // ticks sem ver o alvo
    private boolean recuou;

    public CerebroFreira(FreiraEntity freira) {
        this.freira = freira;
    }

    public Estado estado() {
        return estado;
    }

    public boolean ocupada() {
        return estado == Estado.INVESTIGANDO || estado == Estado.CACANDO
                || estado == Estado.PROCURANDO || estado == Estado.EMBOSCADA;
    }

    // Comeca uma perseguicao: conta UM encontro
    public void iniciarPerseguicao(Player jogador) {
        if (!(freira.level() instanceof ServerLevel mundo)) {
            return;
        }
        MemoriaFreira memoria = MemoriaFreira.de(mundo);
        if (estado == Estado.DORMENTE || estado == Estado.ESPREITANDO) {
            memoria.registrarEncontro(jogador.getUUID());
        }
        presa = jogador.getUUID();
        ultimaPosicao = jogador.blockPosition();
        semVer = 0;
        MemoriaFreira.Ficha ficha = memoria.ficha(presa);
        boolean furiosa = ficha.fugas >= 3;
        estado = furiosa ? Estado.ENFURECIDA : Estado.PERSEGUINDO;

        // cada encontro a deixa um pouco mais perigosa, com limite
        bonus(Attributes.MOVEMENT_SPEED, BONUS_VELOCIDADE,
                Math.min(0.15, ficha.encontros * 0.01) + (furiosa ? 0.08 : 0.0),
                AttributeModifier.Operation.MULTIPLY_BASE);
        bonus(Attributes.ATTACK_DAMAGE, BONUS_DANO, Math.min(3.0, ficha.fugas * 0.5),
                AttributeModifier.Operation.ADDITION);
    }

    private void bonus(net.minecraft.world.entity.ai.attributes.Attribute atributo, UUID id,
                       double valor, AttributeModifier.Operation operacao) {
        AttributeInstance a = freira.getAttribute(atributo);
        if (a == null) {
            return;
        }
        a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id, "freira_aprendizado", valor, operacao));
    }

    // Chamado a cada tick da perseguicao. Devolve false quando perde o alvo.
    public boolean acompanhar(Player alvo) {
        if (freira.hasLineOfSight(alvo)) {
            ultimaPosicao = alvo.blockPosition();
            semVer = 0;
        } else {
            semVer++;
        }
        if (semVer < 60 && freira.distanceTo(alvo) <= 40.0F) {
            return true;
        }
        estado = Estado.CACANDO; // vai ate o ultimo lugar onde viu
        relogio = Ajustes.MEMORIA_SEGUNDOS.get() * 20;
        return false;
    }

    public void ouvir(BlockPos origem, Player autor) {
        if (estado == Estado.PERSEGUINDO || estado == Estado.ENFURECIDA || estado == Estado.EMBOSCADA) {
            return;
        }
        presa = autor.getUUID();
        ultimaPosicao = origem;
        estado = Estado.INVESTIGANDO;
        relogio = Ajustes.TEMPO_INVESTIGACAO.get() * 20;
    }

    // o jogador se escondeu: procura em volta de onde ela esta
    public void despistar() {
        ultimaPosicao = freira.blockPosition();
        estado = Estado.PROCURANDO;
        relogio = 100;
    }

    public void esquecer() {
        estado = Estado.DORMENTE;
        ultimaPosicao = null;
        freira.getNavigation().stop();
    }

    // Recua uma vez quando esta muito ferida
    public void talvezRecuar(Player alvo) {
        if (recuou || freira.getHealth() > freira.getMaxHealth() * 0.25F) {
            return;
        }
        recuou = true;
        Vec3 fuga = freira.position().subtract(alvo.position()).normalize().scale(16.0);
        if (freira.randomTeleport(freira.getX() + fuga.x, freira.getY() + 2.0,
                freira.getZ() + fuga.z, false)) {
            estado = Estado.RECUANDO;
            freira.heal(freira.getMaxHealth() * 0.3F);
            freira.pararPerseguicao();
            estado = Estado.PROCURANDO;
            relogio = 200;
        }
    }

    public void tick() {
        relogio--;
        Player visto = procurarComOsOlhos();
        if (visto != null) {
            freira.perseguir(visto);
            return;
        }
        if (estado == Estado.EMBOSCADA) {
            freira.getNavigation().stop();
            if (relogio <= 0) {
                terminarBusca();
            }
            return;
        }
        if (ultimaPosicao == null) {
            esquecer();
            return;
        }
        double velocidade = estado == Estado.CACANDO ? 1.0 : 0.8;
        if (estado == Estado.PROCURANDO) {
            if (freira.getNavigation().isDone() && freira.tickCount % 20 == 0) {
                BlockPos p = ultimaPosicao.offset(freira.getRandom().nextInt(17) - 8, 0,
                        freira.getRandom().nextInt(17) - 8);
                freira.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), velocidade);
            }
            if (relogio <= 0) {
                terminarBusca();
            }
            return;
        }
        // INVESTIGANDO ou CACANDO
        if (freira.tickCount % 10 == 0) {
            freira.getNavigation().moveTo(ultimaPosicao.getX(), ultimaPosicao.getY(),
                    ultimaPosicao.getZ(), velocidade);
        }
        if (relogio <= 0 || freira.blockPosition().distSqr(ultimaPosicao) < 4) {
            estado = Estado.PROCURANDO;
            relogio = Ajustes.TEMPO_INVESTIGACAO.get() * 20;
        }
    }

    private void terminarBusca() {
        if (!(freira.level() instanceof ServerLevel mundo) || presa == null) {
            esquecer();
            return;
        }
        Player jogador = mundo.getPlayerByUUID(presa);
        if (estado == Estado.PROCURANDO && jogador != null) {
            MemoriaFreira memoria = MemoriaFreira.de(mundo);
            memoria.registrarFuga(presa, Audicao.ultimaPorta(jogador));
            BlockPos porta = memoria.portaFavorita(presa, jogador.blockPosition());
            if (porta != null && emboscar(mundo, porta, jogador)) {
                return;
            }
        }
        esquecer();
        if (freira.veioDeAparicao()) {
            freira.desaparecer();
        }
    }

    // Espera do outro lado de uma porta que o jogador costuma usar
    private boolean emboscar(ServerLevel mundo, BlockPos porta, Player jogador) {
        BlockState bloco = mundo.getBlockState(porta);
        if (!bloco.hasProperty(DoorBlock.FACING)) {
            return false;
        }
        Direction lado = bloco.getValue(DoorBlock.FACING);
        BlockPos a = porta.relative(lado, 2);
        BlockPos b = porta.relative(lado.getOpposite(), 2);
        BlockPos destino = a.distSqr(jogador.blockPosition()) > b.distSqr(jogador.blockPosition()) ? a : b;
        if (destino.distSqr(jogador.blockPosition()) < 36
                || !freira.randomTeleport(destino.getX() + 0.5, destino.getY(), destino.getZ() + 0.5, false)) {
            return false;
        }
        estado = Estado.EMBOSCADA;
        relogio = 600;
        return true;
    }

    private Player procurarComOsOlhos() {
        double alcance = estado == Estado.EMBOSCADA ? 6.0 : Ajustes.DISTANCIA_VISAO.get();
        Player p = freira.level().getNearestPlayer(freira.getX(), freira.getY(), freira.getZ(),
                alcance, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (p == null || !freira.hasLineOfSight(p)) {
            return null;
        }
        if (p.isCrouching() && freira.distanceTo(p) > alcance / 2) {
            return null; // agachado e longe: passa despercebido
        }
        Vec3 ate = p.position().subtract(freira.position()).normalize();
        boolean naFrente = freira.getViewVector(1.0F).dot(ate) > 0.3;
        return naFrente || freira.distanceTo(p) < 4.0F || estado == Estado.EMBOSCADA ? p : null;
    }
}
