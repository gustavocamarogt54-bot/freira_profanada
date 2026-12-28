package com.freira.mod.client;

import com.freira.mod.FreiraMod;
import com.freira.mod.SonsFreira;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/** Rosto que avanca e treme na tela, no maximo a cada 15 segundos. */
public class Susto {
    private static final ResourceLocation ROSTO =
            new ResourceLocation(FreiraMod.MODID, "textures/gui/susto.png");
    private static final long DURACAO = 1100;
    private static long inicio = 0;

    public static void mostrar() {
        long agora = System.currentTimeMillis();
        if (agora - inicio > 15000) {
            inicio = agora;
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SonsFreira.SUSTO.get(), 1.0F, 1.0F));
        }
    }

    public static void desenhar(ForgeGui gui, GuiGraphics tela, float parcial, int largura, int altura) {
        long passou = System.currentTimeMillis() - inicio;
        if (passou > DURACAO) {
            return;
        }
        float p = passou / (float) DURACAO;
        // avanca rapido no comeco e some suavemente no fim
        float zoom = 0.8F + 0.9F * (1.0F - (float) Math.pow(1.0F - Math.min(1.0F, p * 3.0F), 3)) + 0.2F * p;
        float alfa = p < 0.7F ? 1.0F : (1.0F - p) / 0.3F;
        int tremor = (int) ((1.0F - p) * 12);
        int dx = (int) (Math.sin(passou * 0.09) * tremor);
        int dy = (int) (Math.cos(passou * 0.13) * tremor);
        int lado = (int) (altura * zoom);

        RenderSystem.enableBlend();
        tela.fill(0, 0, largura, altura, ((int) (alfa * 235) << 24) | 0x080002);
        tela.setColor(1.0F, 1.0F, 1.0F, alfa);
        tela.blit(ROSTO, (largura - lado) / 2 + dx, (altura - lado) / 2 + dy,
                lado, lado, 0.0F, 0.0F, 512, 512, 512, 512);
        tela.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
