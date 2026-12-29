package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Esconderijo: agachado encostado nele, voce some da vista dela. */
public class ArmarioBlock extends Block {
    public ArmarioBlock(BlockBehaviour.Properties propriedades) {
        super(propriedades);
    }

    public static boolean escondido(Player jogador) {
        if (!jogador.isCrouching()) {
            return false;
        }
        BlockPos p = jogador.blockPosition();
        for (BlockPos perto : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 1, 1))) {
            if (jogador.level().getBlockState(perto).getBlock() instanceof ArmarioBlock) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResult use(BlockState estado, Level level, BlockPos pos, Player jogador,
                                 InteractionHand mao, BlockHitResult toque) {
        if (!level.isClientSide) {
            jogador.displayClientMessage(Component.translatable("freira.armario"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
