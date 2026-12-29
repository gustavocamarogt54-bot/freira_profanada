package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Portas que batem sozinhas e a Noite da Profanacao. */
@Mod.EventBusSubscriber(modid = FreiraMod.MODID)
public class Terror {

    @SubscribeEvent
    public static void portas(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer jogador)
                || jogador.tickCount % 20 != 0 || !Ajustes.PORTAS_BATEM.get()
                || jogador.isCreative() || jogador.isSpectator()) {
            return;
        }
        ServerLevel mundo = jogador.serverLevel();
        if (mundo.dimension() != Level.OVERWORLD || mundo.getDifficulty() == Difficulty.PEACEFUL
                || Mundo.dados(jogador.server).liberta) {
            return;
        }
        int chance = Mundo.dados(jogador.server).noite ? 10 : mundo.isDay() ? 150 : 45;
        if (jogador.getRandom().nextInt(chance) != 0) {
            return;
        }
        BlockPos p = jogador.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(p.offset(-8, -2, -8), p.offset(8, 3, 8))) {
            BlockState estado = mundo.getBlockState(pos);
            if (!estado.is(BlockTags.WOODEN_DOORS)
                    || estado.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER
                    || pos.distSqr(p) < 9) {
                continue;
            }
            boolean aberta = estado.getValue(DoorBlock.OPEN);
            ((DoorBlock) estado.getBlock()).setOpen(null, mundo, estado, pos, !aberta);
            mundo.playSound(null, pos, aberta ? SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR
                    : SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 1.0F, 0.6F);
            return;
        }
    }

    @SubscribeEvent
    public static void noite(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel mundo)
                || mundo.dimension() != Level.OVERWORLD || mundo.getGameTime() % 40 != 0) {
            return;
        }
        Mundo.Dados dados = Mundo.dados(mundo.getServer());
        long hora = mundo.getDayTime() % 24000;
        long dia = mundo.getDayTime() / 24000;
        boolean escuro = hora >= 13000 && hora < 23000;

        if (!escuro || dados.liberta || mundo.getDifficulty() == Difficulty.PEACEFUL) {
            if (dados.noite) {
                dados.noite = false;
                dados.setDirty();
                mundo.setWeatherParameters(12000, 0, false, false);
                for (ServerPlayer jogador : mundo.players()) {
                    jogador.sendSystemMessage(Component.translatable("freira.noite.fim"));
                }
            }
            return;
        }
        if (dados.ultimaNoite == dia + 1) {
            return; // esta noite ja foi sorteada
        }
        dados.ultimaNoite = dia + 1;
        dados.setDirty();
        if (dia < 1 || mundo.getRandom().nextInt(100) >= Ajustes.CHANCE_NOITE.get()) {
            return;
        }
        dados.noite = true;
        mundo.setWeatherParameters(0, 12000, true, true);
        for (ServerPlayer jogador : mundo.players()) {
            jogador.connection.send(new ClientboundSetTitlesAnimationPacket(20, 80, 30));
            jogador.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.translatable("freira.noite.subtitulo")));
            jogador.connection.send(new ClientboundSetTitleTextPacket(
                    Component.translatable("freira.noite.titulo")));
            jogador.playNotifySound(SonsFreira.SINO.get(), SoundSource.MASTER, 1.5F, 0.6F);
            jogador.getPersistentData().putLong("freira_proxima", mundo.getGameTime() + 600);
        }
    }

    @SubscribeEvent
    public static void dormir(PlayerSleepInBedEvent event) {
        if (event.getEntity() instanceof ServerPlayer jogador && Mundo.dados(jogador.server).noite) {
            event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
            jogador.displayClientMessage(Component.translatable("freira.noite.cama"), true);
        }
    }
}
