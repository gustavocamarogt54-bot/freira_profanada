package com.freira.mod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Final verdadeiro: ler a confissao para a freira liberta a irma. */
public class ConfissaoItem extends Item {
    public ConfissaoItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack item, Player jogador,
                                                  LivingEntity alvo, InteractionHand mao) {
        if (!(alvo instanceof FreiraEntity freira) || !freira.isAlive() || freira instanceof IrmaEntity
                || freira instanceof EstatuaEntity) {
            return InteractionResult.PASS;
        }
        if (freira.level() instanceof ServerLevel mundo) {
            mundo.sendParticles(ParticleTypes.END_ROD,
                    freira.getX(), freira.getY() + 1.0, freira.getZ(), 120, 0.4, 1.0, 0.4, 0.08);
            mundo.playSound(null, freira.blockPosition(), SoundEvents.BELL_RESONATE,
                    SoundSource.HOSTILE, 2.0F, 1.4F);
            jogador.displayClientMessage(Component.translatable("freira.final"), false);
            jogador.removeEffect(MobEffects.DARKNESS);
            freira.spawnAtLocation(FreiraMod.ROSARIO.get());
            freira.discard();
            Mundo.libertar(mundo.getServer());
            item.shrink(1);
        }
        return InteractionResult.sidedSuccess(jogador.level().isClientSide);
    }
}
