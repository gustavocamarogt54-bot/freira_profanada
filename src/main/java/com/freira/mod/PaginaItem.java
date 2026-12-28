package com.freira.mod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Pagina arrancada: clique com o botao direito para ler. */
public class PaginaItem extends Item {
    private final int numero;

    public PaginaItem(int numero, Properties propriedades) {
        super(propriedades);
        this.numero = numero;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        if (!mundo.isClientSide) {
            jogador.displayClientMessage(Component.translatable("freira.pagina." + numero), false);
        }
        return InteractionResultHolder.sidedSuccess(jogador.getItemInHand(mao), mundo.isClientSide);
    }
}
