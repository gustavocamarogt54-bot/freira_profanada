package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/** Agua benta, rosario do padre, caixinha de musica e chaves. */
public class ItensTerror {

    public static class AguaBenta extends Item {
        public AguaBenta(Properties p) {
            super(p);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
            ItemStack item = jogador.getItemInHand(mao);
            if (mundo instanceof ServerLevel servidor) {
                // respinga na direcao em que o jogador olha
                for (int i = 1; i <= 6; i++) {
                    servidor.sendParticles(ParticleTypes.SPLASH,
                            jogador.getX() + jogador.getLookAngle().x * i,
                            jogador.getEyeY() + jogador.getLookAngle().y * i,
                            jogador.getZ() + jogador.getLookAngle().z * i,
                            12, 0.3, 0.3, 0.3, 0.1);
                }
                mundo.playSound(null, jogador.blockPosition(), SoundEvents.SPLASH_POTION_BREAK,
                        SoundSource.PLAYERS, 1.0F, 1.0F);
                for (FreiraEntity freira : servidor.getEntitiesOfClass(FreiraEntity.class,
                        jogador.getBoundingBox().inflate(8.0))) {
                    if (jogador.hasLineOfSight(freira)) {
                        freira.atordoar(120);
                    }
                }
                jogador.getCooldowns().addCooldown(this, 60);
                if (!jogador.getAbilities().instabuild) {
                    item.shrink(1);
                }
            }
            return InteractionResultHolder.sidedSuccess(item, mundo.isClientSide);
        }
    }

    public static class Terco extends Item {
        public Terco(Properties p) {
            super(p);
        }

        // as contas estalam mais rapido quanto mais perto ela estiver
        @Override
        public void inventoryTick(ItemStack item, Level mundo, Entity dono, int espaco, boolean naMao) {
            if (mundo.isClientSide || !(dono instanceof Player jogador) || dono.tickCount % 5 != 0
                    || !(naMao || jogador.getOffhandItem() == item)) {
                return;
            }
            double menor = 40.0;
            for (FreiraEntity freira : mundo.getEntitiesOfClass(FreiraEntity.class,
                    jogador.getBoundingBox().inflate(40.0))) {
                menor = Math.min(menor, jogador.distanceTo(freira));
            }
            if (menor >= 40.0) {
                return;
            }
            int intervalo = menor < 8 ? 5 : menor < 16 ? 10 : menor < 28 ? 25 : 45;
            if (dono.tickCount % intervalo == 0) {
                jogador.playNotifySound(SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.8F,
                        1.9F - (float) menor / 40.0F);
                jogador.displayClientMessage(Component.translatable(
                        menor < 12 ? "freira.terco.perto" : "freira.terco.longe"), true);
            }
        }
    }

    public static class CaixaMusica extends Item {
        public CaixaMusica(Properties p) {
            super(p);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
            ItemStack item = jogador.getItemInHand(mao);
            if (mundo instanceof ServerLevel servidor) {
                // a musica toca no ponto para onde o jogador olha
                HitResult alvo = jogador.pick(24.0, 1.0F, false);
                BlockPos pos = BlockPos.containing(alvo.getLocation());
                mundo.playSound(null, pos, SonsFreira.CAIXINHA.get(), SoundSource.RECORDS, 2.5F, 1.0F);
                servidor.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2,
                        pos.getZ() + 0.5, 12, 0.6, 0.6, 0.6, 1.0);
                for (FreiraEntity freira : servidor.getEntitiesOfClass(FreiraEntity.class,
                        new AABB(pos).inflate(32.0))) {
                    freira.atrair(pos, 200);
                }
                jogador.getCooldowns().addCooldown(this, 600);
            }
            return InteractionResultHolder.sidedSuccess(item, mundo.isClientSide);
        }
    }

    public static class Chaves extends Item {
        public Chaves(Properties p) {
            super(p);
        }

        // abre e fecha portas e alcapoes de ferro
        @Override
        public InteractionResult useOn(UseOnContext contexto) {
            Level mundo = contexto.getLevel();
            BlockPos pos = contexto.getClickedPos();
            BlockState estado = mundo.getBlockState(pos);
            boolean porta = estado.is(Blocks.IRON_DOOR);
            if (!porta && !estado.is(Blocks.IRON_TRAPDOOR)) {
                return InteractionResult.PASS;
            }
            if (!mundo.isClientSide) {
                if (porta) {
                    ((DoorBlock) estado.getBlock()).setOpen(null, mundo, estado, pos,
                            !estado.getValue(DoorBlock.OPEN));
                } else {
                    mundo.setBlock(pos, estado.setValue(TrapDoorBlock.OPEN,
                            !estado.getValue(TrapDoorBlock.OPEN)), 3);
                }
                mundo.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.7F);
            }
            return InteractionResult.sidedSuccess(mundo.isClientSide);
        }
    }
}
