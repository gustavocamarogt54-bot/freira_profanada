package com.freira.mod.client;

import com.freira.mod.FreiraMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/** Mostra o rosto na tela por um instante, no maximo a cada 15 segundos. */
public class Susto {
    private static final ResourceLocation ROSTO =
            new ResourceLocation(FreiraMod.MODID, "textures/gui/susto.png");
    private static long inicio = 0;

    public static void mostrar() {
        long agora = System.currentTimeMillis();
        if (agora - inicio > 15000) {
            inicio = agora;
        }
    }

    public static void desenhar(ForgeGui gui, GuiGraphics tela, float parcial, int largura, int altura) {
        if (System.currentTimeMillis() - inicio > 600) {
            return;
        }
        int lado = altura;
        tela.fill(0, 0, largura, altura, 0xCC000000);
        tela.blit(ROSTO, (largura - lado) / 2, 0, lado, lado, 0.0F, 0.0F, 240, 240, 240, 240);
    }
}
