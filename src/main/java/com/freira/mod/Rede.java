package com.freira.mod;

import com.freira.mod.client.Susto;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/** Avisa o computador do jogador para mostrar o susto. */
public class Rede {
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FreiraMod.MODID, "rede"), () -> "1", "1"::equals, "1"::equals);

    public static class MensagemSusto {
    }

    public static void registrar() {
        CANAL.registerMessage(0, MensagemSusto.class,
                (mensagem, buffer) -> { },
                buffer -> new MensagemSusto(),
                (mensagem, contexto) -> {
                    contexto.get().enqueueWork(() ->
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Susto.mostrar()));
                    contexto.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void susto(ServerPlayer jogador) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), new MensagemSusto());
    }
}
