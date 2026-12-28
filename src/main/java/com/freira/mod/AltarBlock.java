package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Com quatro velas acesas em volta, um clique invoca a Madre Profana. */
public class AltarBlock extends Block {
    public AltarBlock(BlockBehaviour.Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResult use(BlockState estado, Level level, BlockPos pos, Player jogador,
                                 InteractionHand mao, BlockHitResult toque) {
        // deixa o jogador colocar velas e usar o isqueiro no altar
        if (!jogador.getItemInHand(mao).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel mundo)) {
            return InteractionResult.SUCCESS;
        }
        if (Mundo.dados(mundo.getServer()).liberta) {
            jogador.displayClientMessage(Component.translatable("freira.altar.silencio"), true);
            return InteractionResult.CONSUME;
        }
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            BlockState vela = mundo.getBlockState(pos.relative(lado));
            if (!(vela.getBlock() instanceof CandleBlock) || !vela.getValue(CandleBlock.LIT)) {
                jogador.displayClientMessage(Component.translatable("freira.altar.velas"), true);
                return InteractionResult.CONSUME;
            }
        }
        if (mundo.getDifficulty() == Difficulty.PEACEFUL
                || !mundo.getEntitiesOfClass(MadreEntity.class, new AABB(pos).inflate(48.0)).isEmpty()) {
            return InteractionResult.CONSUME;
        }
        FreiraEntity madre = FreiraMod.MADRE.get().create(mundo);
        if (madre == null) {
            return InteractionResult.CONSUME;
        }
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            BlockPos p = pos.relative(lado);
            mundo.setBlock(p, mundo.getBlockState(p).setValue(CandleBlock.LIT, false), 3);
        }
        madre.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5, 180.0F, 0.0F);
        madre.setPersistenceRequired();
        mundo.addFreshEntity(madre);

        LightningBolt raio = EntityType.LIGHTNING_BOLT.create(mundo);
        if (raio != null) {
            raio.moveTo(madre.getX(), madre.getY(), madre.getZ());
            raio.setVisualOnly(true);
            mundo.addFreshEntity(raio);
        }
        mundo.playSound(null, pos, SonsFreira.SINO.get(), SoundSource.HOSTILE, 3.0F, 0.6F);
        if (jogador instanceof net.minecraft.server.level.ServerPlayer sp) {
            Conquistas.dar(sp, "capela");
            Conquistas.dar(sp, "madre");
        }
        if (!jogador.isCreative()) {
            madre.perseguir(jogador);
        }
        return InteractionResult.CONSUME;
    }
}
