package com.freira.mod;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class Conquistas {
    private static Advancement buscar(ServerPlayer jogador, String nome) {
        return jogador.server.getAdvancements()
                .getAdvancement(new ResourceLocation(FreiraMod.MODID, nome));
    }

    public static boolean tem(ServerPlayer jogador, String nome) {
        Advancement a = buscar(jogador, nome);
        return a != null && jogador.getAdvancements().getOrStartProgress(a).isDone();
    }

    public static void dar(ServerPlayer jogador, String nome) {
        Advancement a = buscar(jogador, nome);
        if (a == null) {
            return;
        }
        AdvancementProgress progresso = jogador.getAdvancements().getOrStartProgress(a);
        List<String> faltam = new ArrayList<>();
        progresso.getRemainingCriteria().forEach(faltam::add);
        for (String criterio : faltam) {
            jogador.getAdvancements().award(a, criterio);
        }
    }
}
