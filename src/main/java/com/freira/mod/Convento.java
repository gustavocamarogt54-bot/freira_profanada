package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Labirinto embaixo da capela, com as tres paginas em becos sem saida. */
public class Convento {
    private static final int TAMANHO = 17;
    private static final int[][] LADOS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public static void construir(WorldGenLevel mundo, BlockPos capela, RandomSource sorte,
                                 int quantasIrmas, boolean comPaginas) {
        // canto do labirinto; a escada fica na celula (15, 5)
        BlockPos canto = capela.offset(-14, -10, -8);
        int[][] distancia = new int[TAMANHO][TAMANHO];
        boolean[][] livre = cavar(distancia, sorte);

        for (int x = 0; x < TAMANHO; x++) {
            for (int z = 0; z < TAMANHO; z++) {
                colocar(mundo, canto.offset(x, 0, z), Blocks.DEEPSLATE_TILES.defaultBlockState());
                for (int y = 1; y <= 3; y++) {
                    colocar(mundo, canto.offset(x, y, z), livre[x][z]
                            ? Blocks.AIR.defaultBlockState() : parede(sorte));
                }
                colocar(mundo, canto.offset(x, 4, z), parede(sorte));
                if (livre[x][z] && sorte.nextInt(14) == 0) {
                    colocar(mundo, canto.offset(x, 3, z), Blocks.COBWEB.defaultBlockState());
                }
            }
        }

        // becos sem saida, do mais distante para o mais proximo
        List<int[]> becos = new ArrayList<>();
        for (int x = 1; x < TAMANHO; x += 2) {
            for (int z = 1; z < TAMANHO; z += 2) {
                int saidas = 0;
                for (int[] l : LADOS) {
                    if (livre[x + l[0]][z + l[1]]) {
                        saidas++;
                    }
                }
                if (saidas == 1 && !(x == 15 && z == 5)) {
                    becos.add(new int[]{x, z});
                }
            }
        }
        becos.sort((a, b) -> distancia[b[0]][b[1]] - distancia[a[0]][a[1]]);

        ItemStack[] paginas = {
                new ItemStack(FreiraMod.PAGINA_1.get()),
                new ItemStack(FreiraMod.PAGINA_2.get()),
                new ItemStack(FreiraMod.PAGINA_3.get())
        };
        for (int i = 0; comPaginas && i < paginas.length; i++) {
            // se faltarem becos, usa outra celula do labirinto
            int[] c = i < becos.size() ? becos.get(i) : new int[]{1 + i * 4, 1};
            BlockPos pos = canto.offset(c[0], 1, c[1]);
            Direction frente = Direction.NORTH;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (livre[c[0] + d.getStepX()][c[1] + d.getStepZ()]) {
                    frente = d;
                }
            }
            colocar(mundo, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, frente));
            if (mundo.getBlockEntity(pos) instanceof ChestBlockEntity bau) {
                bau.setItem(13, paginas[i]);
            }
        }

        // irmas possuidas rezando no labirinto (de 0 a 3)
        int[][] celulas = {{1, 13}, {7, 7}, {3, 3}};
        for (int n = 0; n < quantasIrmas && n < celulas.length; n++) {
            int[] c = celulas[n];
            FreiraEntity irma = FreiraMod.IRMA.get().create(mundo.getLevel());
            if (irma != null) {
                BlockPos pos = canto.offset(c[0], 1, c[1]);
                irma.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                irma.setPersistenceRequired();
                mundo.addFreshEntity(irma);
            }
        }

        // poco com escada e alcapao dentro da capela
        for (int y = 1; y <= 9; y++) {
            BlockPos pos = canto.offset(15, y, 5);
            colocar(mundo, pos.east(), parede(sorte));
            if (y >= 4) {
                colocar(mundo, pos.west(), parede(sorte));
                colocar(mundo, pos.north(), parede(sorte));
                colocar(mundo, pos.south(), parede(sorte));
            }
            if (y < 9) {
                colocar(mundo, pos, Blocks.LADDER.defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.WEST));
            } else {
                colocar(mundo, pos, Blocks.OAK_TRAPDOOR.defaultBlockState()
                        .setValue(TrapDoorBlock.FACING, Direction.WEST)
                        .setValue(TrapDoorBlock.HALF, Half.TOP));
            }
        }
    }

    // Labirinto por busca em profundidade, comecando na escada
    private static boolean[][] cavar(int[][] distancia, RandomSource sorte) {
        boolean[][] livre = new boolean[TAMANHO][TAMANHO];
        Deque<int[]> pilha = new ArrayDeque<>();
        pilha.push(new int[]{15, 5});
        livre[15][5] = true;
        while (!pilha.isEmpty()) {
            int[] c = pilha.peek();
            List<int[]> opcoes = new ArrayList<>();
            for (int[] l : LADOS) {
                int x = c[0] + l[0] * 2;
                int z = c[1] + l[1] * 2;
                if (x > 0 && z > 0 && x < TAMANHO - 1 && z < TAMANHO - 1 && !livre[x][z]) {
                    opcoes.add(l);
                }
            }
            if (opcoes.isEmpty()) {
                pilha.pop();
                continue;
            }
            int[] l = opcoes.get(sorte.nextInt(opcoes.size()));
            int x = c[0] + l[0] * 2;
            int z = c[1] + l[1] * 2;
            livre[c[0] + l[0]][c[1] + l[1]] = true;
            livre[x][z] = true;
            distancia[x][z] = distancia[c[0]][c[1]] + 1;
            pilha.push(new int[]{x, z});
        }
        return livre;
    }

    private static BlockState parede(RandomSource sorte) {
        return sorte.nextInt(3) == 0
                ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
    }

    private static void colocar(WorldGenLevel mundo, BlockPos pos, BlockState bloco) {
        mundo.setBlock(pos, bloco, 2);
    }
}
