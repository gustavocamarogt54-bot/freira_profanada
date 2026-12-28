package com.freira.mod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Clique com o botao direito na freira para bani-la. */
public class CrucifixoItem extends Item {
    public CrucifixoItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack item, Player jogador,
                                                  LivingEntity alvo, InteractionHand mao) {
        if (!(alvo instanceof FreiraEntity freira) || !freira.isAlive()) {
            return InteractionResult.PASS;
        }
        if (freira instanceof MadreEntity) {
            if (!jogador.level().isClientSide) {
                jogador.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("freira.madre.imune"), true);
            }
            return InteractionResult.sidedSuccess(jogador.level().isClientSide);
        }
        if (freira.level() instanceof ServerLevel mundo) {
            mundo.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    freira.getX(), freira.getY() + 1.0, freira.getZ(), 80, 0.4, 0.9, 0.4, 0.05);
            mundo.playSound(null, freira.blockPosition(), SonsFreira.GRITO.get(),
                    SoundSource.HOSTILE, 2.0F, 0.6F);
            mundo.playSound(null, freira.blockPosition(), SoundEvents.BELL_RESONATE,
                    SoundSource.HOSTILE, 2.0F, 1.0F);
            freira.discard();
            if (jogador instanceof net.minecraft.server.level.ServerPlayer sp) {
                Conquistas.dar(sp, "banir");
            }
            item.shrink(1);
        }
        return InteractionResult.sidedSuccess(jogador.level().isClientSide);
    }
}
