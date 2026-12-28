package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Barulhos que a freira consegue ouvir. */
@Mod.EventBusSubscriber(modid = FreiraMod.MODID)
public class Audicao {
    private record Porta(BlockPos pos, long quando) {
    }

    private static final Map<UUID, Porta> PORTAS = new HashMap<>();

    public static BlockPos ultimaPorta(Player jogador) {
        Porta p = PORTAS.get(jogador.getUUID());
        return p != null && jogador.level().getGameTime() - p.quando() < 1200 ? p.pos() : null;
    }

    // forca: 1.0 = alcance total configurado
    private static void barulho(Player jogador, BlockPos origem, double forca) {
        if (jogador.level().isClientSide || jogador.isCreative() || jogador.isSpectator()) {
            return;
        }
        double alcance = Ajustes.DISTANCIA_AUDICAO.get() * forca;
        for (FreiraEntity freira : jogador.level().getEntitiesOfClass(FreiraEntity.class,
                new AABB(origem).inflate(alcance))) {
            freira.ouvir(origem, jogador);
        }
    }

    @SubscribeEvent
    public static void correndo(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer jogador
                && jogador.tickCount % 20 == 0 && jogador.isSprinting()) {
            barulho(jogador, jogador.blockPosition(), 0.8);
        }
    }

    @SubscribeEvent
    public static void pulo(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer jogador && !jogador.isCrouching()) {
            barulho(jogador, jogador.blockPosition(), 0.4);
        }
    }

    @SubscribeEvent
    public static void quebrou(BlockEvent.BreakEvent event) {
        barulho(event.getPlayer(), event.getPos(), 1.0);
    }

    @SubscribeEvent
    public static void colocou(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player jogador) {
            barulho(jogador, event.getPos(), 0.6);
        }
    }

    @SubscribeEvent
    public static void abriu(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        BlockState bloco = event.getLevel().getBlockState(event.getPos());
        boolean porta = bloco.getBlock() instanceof DoorBlock;
        if (porta) {
            PORTAS.put(event.getEntity().getUUID(),
                    new Porta(event.getPos().immutable(), event.getLevel().getGameTime()));
        }
        if (porta || bloco.getBlock() instanceof TrapDoorBlock || bloco.getBlock() instanceof ChestBlock) {
            barulho(event.getEntity(), event.getPos(), 0.7);
        }
    }
}
