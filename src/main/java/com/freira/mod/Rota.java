package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Estruturas criadas junto com o mundo, numa rota que sai do nascimento:
 * casa do padre, vila, poco, torre, cemiterio, arvore, convento e catacumbas.
 */
public class Rota {

    /** Devolve onde ficou a casa do padre (0) e o sino da torre (1). */
    public static BlockPos[] construir(ServerLevel mundo, double angulo) {
        RandomSource sorte = mundo.getRandom();
        BlockPos casa = lugar(mundo, angulo, 32, 0, 4);
        BlockPos vila = lugar(mundo, angulo, 95, -10, 11);
        BlockPos torre = lugar(mundo, angulo, 110, 45, 4);
        BlockPos cemiterio = lugar(mundo, angulo, 165, 10, 9);
        BlockPos arvore = lugar(mundo, angulo, 175, -38, 4);
        BlockPos convento = lugar(mundo, angulo, 240, 0, 11);

        vila(mundo, vila, sorte);
        BlockPos sino = torre(mundo, torre, sorte);
        cemiterio(mundo, cemiterio, sorte);
        arvore(mundo, arvore);
        convento(mundo, convento, sorte);
        casaDoPadre(mundo, casa, vila, torre, cemiterio, convento);
        esconderijo(mundo, casa.offset(-2, 0, -1));
        esconderijo(mundo, convento.offset(-6, 0, -8));
        esconderijo(mundo, convento.offset(6, 0, -8));
        esconderijo(mundo, convento.offset(-3, -8, -14));
        estatua(mundo, cemiterio.offset(-6, 0, 3));
        estatua(mundo, cemiterio.offset(6, 0, 3));
        estatua(mundo, convento.offset(0, 0, 8));
        estatua(mundo, convento.offset(3, -8, -13));
        return new BlockPos[]{casa, sino};
    }

    // ---------- terreno ----------

    private static int chao(ServerLevel mundo, int x, int z) {
        mundo.getChunk(x >> 4, z >> 4);
        BlockPos p = new BlockPos(x, mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        while (p.getY() > mundo.getMinBuildHeight() + 20) {
            BlockState baixo = mundo.getBlockState(p.below());
            if (!baixo.isAir() && !baixo.is(BlockTags.LOGS) && !baixo.is(BlockTags.LEAVES)) {
                break;
            }
            p = p.below();
        }
        return p.getY();
    }

    // Procura, perto do ponto desejado, o lugar mais plano e seco
    private static BlockPos lugar(ServerLevel mundo, double angulo, int distancia, int lado, int raio) {
        BlockPos inicio = mundo.getSharedSpawnPos();
        int cx = inicio.getX() + (int) (Math.cos(angulo) * distancia - Math.sin(angulo) * lado);
        int cz = inicio.getZ() + (int) (Math.sin(angulo) * distancia + Math.cos(angulo) * lado);
        BlockPos melhor = null;
        int menorNota = Integer.MAX_VALUE;
        for (int tentativa = 0; tentativa < 9; tentativa++) {
            int x = cx + (tentativa % 3 - 1) * 10;
            int z = cz + (tentativa / 3 - 1) * 10;
            int y = chao(mundo, x, z);
            int nota = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int h = chao(mundo, x + dx * raio, z + dz * raio);
                    nota += Math.abs(h - y);
                    if (!mundo.getFluidState(new BlockPos(x + dx * raio, h - 1, z + dz * raio)).isEmpty()) {
                        nota += 100;
                    }
                }
            }
            if (nota < menorNota) {
                menorNota = nota;
                melhor = new BlockPos(x, y, z);
            }
        }
        return melhor;
    }

    // Alicerce embaixo e ar em cima
    private static void terreno(ServerLevel m, BlockPos c, int rx, int rz, BlockState piso) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                for (int y = -4; y <= -2; y++) {
                    por(m, c.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState());
                }
                por(m, c.offset(x, -1, z), piso);
                for (int y = 0; y <= 9; y++) {
                    por(m, c.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    // ---------- casa do padre ----------

    private static void casaDoPadre(ServerLevel m, BlockPos c, BlockPos vila, BlockPos torre,
                                    BlockPos cemiterio, BlockPos convento) {
        terreno(m, c, 4, 4, Blocks.SPRUCE_PLANKS.defaultBlockState());
        paredes(m, c, 3, 3, 3, Blocks.SPRUCE_PLANKS.defaultBlockState(),
                Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        teto(m, c, 3, 3, 4, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        porta(m, c.offset(0, 0, -3), Blocks.SPRUCE_DOOR.defaultBlockState(), Direction.SOUTH);
        por(m, c.offset(-3, 1, 0), Blocks.GLASS_PANE.defaultBlockState());
        por(m, c.offset(3, 1, 0), Blocks.GLASS_PANE.defaultBlockState());
        lampada(m, c.offset(0, 3, 0));
        por(m, c.offset(-2, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState());
        por(m, c.offset(-1, 0, 2), Blocks.BOOKSHELF.defaultBlockState());

        String[] paginas = {
                "Se voce chegou, eu ja nao estou.\n\nClara nao e mais a irma que conhecemos.",
                "A vila:\n" + xz(vila) + "\n\nA torre do sino:\n" + xz(torre)
                        + "\n(nao toque o sino)",
                "O cemiterio:\n" + xz(cemiterio) + "\n\nAs chaves do convento estao no mausoleu.",
                "O convento:\n" + xz(convento) + "\n\nA porta de ferro so abre com as chaves. O altar fica embaixo.",
                "Leve o rosario. Quando as contas estalarem, ela esta perto."
        };
        bau(m, c.offset(2, 0, 2), Direction.WEST,
                livro("Diario do Padre", "Padre Anselmo", paginas),
                new ItemStack(FreiraMod.TERCO.get()),
                new ItemStack(Items.BREAD, 12),
                new ItemStack(Items.TORCH, 24),
                new ItemStack(Items.STONE_SWORD));
    }

    private static String xz(BlockPos p) {
        return "X " + p.getX() + "  Z " + p.getZ();
    }

    // ---------- vila abandonada com poco ----------

    private static void vila(ServerLevel m, BlockPos c, RandomSource sorte) {
        int[][] casas = {{-10, -9}, {10, -8}, {-11, 8}, {9, 10}, {0, -14}};
        String[] bilhetes = {
                "Os sinos tocaram de madrugada. Ninguem na igreja puxou a corda.",
                "Minha filha diz que uma irma fica parada na janela. Nos moramos no alto.",
                "Se ela olhar para voce, nao olhe de volta.",
                "A caixinha de musica a distrai. Funcionou uma vez.",
                "Vamos embora ao amanhecer. Se amanhecer."
        };
        for (int i = 0; i < casas.length; i++) {
            BlockPos b = c.offset(casas[i][0], 0, casas[i][1]);
            b = new BlockPos(b.getX(), chao(m, b.getX(), b.getZ()), b.getZ());
            terreno(m, b, 2, 2, Blocks.OAK_PLANKS.defaultBlockState());
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    for (int y = 0; y < 3; y++) {
                        boolean parede = Math.abs(x) == 2 || Math.abs(z) == 2;
                        boolean vao = x == 0 && z == 2 && y < 2;
                        boolean quina = Math.abs(x) == 2 && Math.abs(z) == 2;
                        if (parede && !vao && (quina || sorte.nextInt(6) != 0)) {
                            por(m, b.offset(x, y, z), quina ? Blocks.OAK_LOG.defaultBlockState()
                                    : Blocks.OAK_PLANKS.defaultBlockState());
                        }
                    }
                    if (sorte.nextInt(5) != 0) { // telhado furado
                        por(m, b.offset(x, 3, z), Blocks.DARK_OAK_SLAB.defaultBlockState());
                    }
                }
            }
            por(m, b.offset(-1, 2, -1), Blocks.COBWEB.defaultBlockState());
            ItemStack extra = i == 3 ? new ItemStack(FreiraMod.CAIXA_MUSICA.get())
                    : new ItemStack(Items.TORCH, 3 + sorte.nextInt(5));
            esconderijo(m, b.offset(-1, 0, -1));
            bau(m, b.offset(1, 0, -1), Direction.SOUTH,
                    livro("Bilhete", "Morador", bilhetes[i]), extra);
        }
        poco(m, c);
    }

    private static void poco(ServerLevel m, BlockPos c) {
        terreno(m, c, 2, 2, Blocks.COARSE_DIRT.defaultBlockState());
        for (int y = -5; y <= 0; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    boolean meio = x == 0 && z == 0;
                    por(m, c.offset(x, y, z), meio && y > -5 ? Blocks.AIR.defaultBlockState()
                            : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                }
            }
        }
        // camara no fundo com a agua benta
        por(m, c.offset(0, -4, 1), Blocks.AIR.defaultBlockState());
        por(m, c.offset(0, -5, 1), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        por(m, c.offset(0, -4, 2), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        for (int y = -4; y <= 0; y++) {
            por(m, c.offset(0, y, 0), Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.EAST));
        }
        por(m, c.offset(0, -3, 1), Blocks.AIR.defaultBlockState()); // para o bau abrir
        por(m, c.offset(0, -3, 2), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        bau(m, c.offset(0, -4, 1), Direction.NORTH, new ItemStack(FreiraMod.AGUA_BENTA.get(), 4));
    }

    // ---------- torre do sino ----------

    private static BlockPos torre(ServerLevel m, BlockPos c, RandomSource sorte) {
        terreno(m, c, 3, 3, Blocks.STONE_BRICKS.defaultBlockState());
        for (int y = 0; y <= 9; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    boolean parede = Math.abs(x) == 2 || Math.abs(z) == 2;
                    boolean vao = x == 0 && z == -2 && y < 2;
                    boolean arco = y >= 7 && y <= 8 && (x == 0 || z == 0);
                    if (parede && !vao && !arco) {
                        por(m, c.offset(x, y, z), pedra(sorte));
                    }
                }
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                por(m, c.offset(x, 6, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
                por(m, c.offset(x, 9, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
        }
        for (int y = 0; y <= 6; y++) {
            por(m, c.offset(0, y, 1), Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.NORTH));
        }
        BlockPos sino = c.offset(0, 8, 0);
        por(m, sino, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        return sino;
    }

    // ---------- cemiterio e mausoleu ----------

    private static void cemiterio(ServerLevel m, BlockPos c, RandomSource sorte) {
        terreno(m, c, 9, 9, Blocks.PODZOL.defaultBlockState());
        for (int i = -9; i <= 9; i++) {
            if (Math.abs(i) > 1) {
                por(m, c.offset(i, 0, -9), Blocks.COBBLESTONE_WALL.defaultBlockState());
            }
            por(m, c.offset(i, 0, 9), Blocks.COBBLESTONE_WALL.defaultBlockState());
            por(m, c.offset(-9, 0, i), Blocks.COBBLESTONE_WALL.defaultBlockState());
            por(m, c.offset(9, 0, i), Blocks.COBBLESTONE_WALL.defaultBlockState());
        }
        for (int x = -7; x <= 7; x += 3) {
            for (int z = -6; z <= 0; z += 3) {
                por(m, c.offset(x, 0, z), sorte.nextBoolean()
                        ? Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState()
                        : Blocks.STONE_BRICK_WALL.defaultBlockState());
                if (sorte.nextInt(4) == 0) { // cova aberta
                    por(m, c.offset(x, -1, z + 1), Blocks.AIR.defaultBlockState());
                    por(m, c.offset(x, -2, z + 1), Blocks.SOUL_SOIL.defaultBlockState());
                } else {
                    por(m, c.offset(x, -1, z + 1), Blocks.COARSE_DIRT.defaultBlockState());
                }
            }
        }
        BlockPos mau = c.offset(0, 0, 5);
        paredes(m, mau, 2, 2, 3, Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        teto(m, mau, 2, 2, 3, Blocks.DEEPSLATE_TILES.defaultBlockState());
        por(m, mau.offset(0, 0, -2), Blocks.AIR.defaultBlockState());
        por(m, mau.offset(0, 1, -2), Blocks.AIR.defaultBlockState());
        por(m, mau.offset(-1, 0, 1), Blocks.SKELETON_SKULL.defaultBlockState());
        bau(m, mau.offset(0, 0, 1), Direction.NORTH,
                new ItemStack(FreiraMod.CHAVES.get()),
                new ItemStack(FreiraMod.AGUA_BENTA.get(), 2));
    }

    // ---------- arvore seca ----------

    private static void arvore(ServerLevel m, BlockPos c) {
        BlockState tronco = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState();
        for (int y = -1; y <= 7; y++) {
            por(m, c.offset(0, y, 0), tronco);
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int y = 4 + d.get2DDataValue() % 3;
            for (int i = 1; i <= 3; i++) {
                por(m, c.offset(d.getStepX() * i, y, d.getStepZ() * i), tronco);
            }
            BlockPos ponta = c.offset(d.getStepX() * 3, y, d.getStepZ() * 3);
            por(m, ponta.below(), Blocks.CHAIN.defaultBlockState());
            por(m, ponta.below(2), Blocks.CHAIN.defaultBlockState());
            BlockPos base = c.offset(d.getStepX() * 2, 0, d.getStepZ() * 2);
            if (!m.getBlockState(base.below()).isAir()) {
                por(m, base, Blocks.BLACK_CANDLE.defaultBlockState()
                        .setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 2));
            }
        }
    }

    // ---------- convento e catacumbas ----------

    private static void convento(ServerLevel m, BlockPos c, RandomSource sorte) {
        terreno(m, c, 8, 11, Blocks.DEEPSLATE_TILES.defaultBlockState());
        for (int x = -7; x <= 7; x++) {
            for (int z = -10; z <= 10; z++) {
                for (int y = 0; y <= 4; y++) {
                    boolean fora = Math.abs(x) == 7 || Math.abs(z) == 10;
                    boolean divisoria = Math.abs(x) == 2 && z > -6;
                    boolean vao = (Math.abs(x) == 2 && (z == -3 || z == 5) && y < 2)
                            || (x == 0 && z == -10 && y < 2);
                    boolean janela = fora && (y == 1 || y == 2) && (x + z) % 4 == 0;
                    if (vao) {
                        continue;
                    }
                    if (janela) {
                        por(m, c.offset(x, y, z), Blocks.IRON_BARS.defaultBlockState());
                    } else if (fora || divisoria) {
                        por(m, c.offset(x, y, z), pedra(sorte));
                    }
                }
                por(m, c.offset(x, 5, z), Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
        }
        porta(m, c.offset(0, 0, -10), Blocks.IRON_DOOR.defaultBlockState(), Direction.SOUTH);
        for (int z = -7; z <= 8; z += 5) {
            lampada(m, c.offset(0, 4, z));
        }
        // dormitorio: camas de pedra com cobertas
        for (int z = -4; z <= 8; z += 3) {
            por(m, c.offset(-6, 0, z), Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
            por(m, c.offset(-5, 0, z), Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
            por(m, c.offset(-6, 1, z), Blocks.BLACK_CARPET.defaultBlockState());
        }
        // refeitorio
        for (int z = -2; z <= 6; z++) {
            por(m, c.offset(5, 0, z), Blocks.DARK_OAK_FENCE.defaultBlockState());
            por(m, c.offset(5, 1, z), Blocks.DARK_OAK_PRESSURE_PLATE.defaultBlockState());
        }
        bau(m, c.offset(6, 0, 9), Direction.WEST,
                new ItemStack(Items.CANDLE, 4), new ItemStack(Items.FLINT_AND_STEEL),
                new ItemStack(FreiraMod.AGUA_BENTA.get(), 2));

        catacumbas(m, c, sorte);

        int[][] irmas = {{-4, 7}, {4, 8}, {4, -3}};
        for (int[] p : irmas) {
            FreiraEntity irma = FreiraMod.IRMA.get().create(m);
            if (irma != null) {
                irma.moveTo(c.getX() + p[0] + 0.5, c.getY(), c.getZ() + p[1] + 0.5, 0.0F, 0.0F);
                irma.setPersistenceRequired();
                m.addFreshEntity(irma);
            }
        }
    }

    private static void catacumbas(ServerLevel m, BlockPos c, RandomSource sorte) {
        // chao das catacumbas 8 blocos abaixo do convento
        BlockPos b = c.offset(0, -8, 0);
        for (int x = -6; x <= 6; x++) {
            for (int z = -16; z <= 9; z++) {
                boolean corredor = Math.abs(x) <= 1 && z >= -2 && z <= 8;
                boolean sala = Math.abs(x) <= 5 && z >= -15 && z <= -3;
                for (int y = -1; y <= 4; y++) {
                    boolean oco = (corredor && y >= 0 && y <= 2) || (sala && y >= 0 && y <= 3);
                    por(m, b.offset(x, y, z), oco ? Blocks.AIR.defaultBlockState()
                            : sorte.nextInt(6) == 0 ? Blocks.BONE_BLOCK.defaultBlockState() : pedra(sorte));
                }
            }
        }
        for (int z = 0; z <= 6; z += 3) {
            por(m, b.offset(-1, 0, z), Blocks.SKELETON_SKULL.defaultBlockState());
            por(m, b.offset(1, 2, z + 1), Blocks.COBWEB.defaultBlockState());
        }
        por(m, b.offset(0, 0, -9), FreiraMod.ALTAR.get().defaultBlockState());
        por(m, b.offset(-4, 0, -14), Blocks.SOUL_LANTERN.defaultBlockState());
        por(m, b.offset(4, 0, -14), Blocks.SOUL_LANTERN.defaultBlockState());
        por(m, b.offset(-4, 0, -4), Blocks.SOUL_LANTERN.defaultBlockState());
        por(m, b.offset(4, 0, -4), Blocks.SOUL_LANTERN.defaultBlockState());

        // poco com escada, no fim do corredor, fechado por um alcapao de ferro
        for (int y = 0; y <= 6; y++) {
            por(m, b.offset(0, y, 9), pedra(sorte));
            if (y >= 3) {
                por(m, b.offset(-1, y, 8), pedra(sorte));
                por(m, b.offset(1, y, 8), pedra(sorte));
                por(m, b.offset(0, y, 7), pedra(sorte));
            }
            por(m, b.offset(0, y, 8), Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.NORTH));
        }
        por(m, b.offset(0, 7, 8), Blocks.IRON_TRAPDOOR.defaultBlockState()
                .setValue(TrapDoorBlock.FACING, Direction.NORTH)
                .setValue(TrapDoorBlock.HALF, Half.TOP));
    }

    // ---------- pecas ----------

    private static void esconderijo(ServerLevel m, BlockPos pos) {
        por(m, pos, FreiraMod.ARMARIO.get().defaultBlockState());
        por(m, pos.above(), FreiraMod.ARMARIO.get().defaultBlockState());
    }

    private static void estatua(ServerLevel m, BlockPos pos) {
        FreiraEntity estatua = FreiraMod.ESTATUA.get().create(m);
        if (estatua != null) {
            estatua.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 180.0F, 0.0F);
            estatua.setPersistenceRequired();
            m.addFreshEntity(estatua);
        }
    }

    private static void paredes(ServerLevel m, BlockPos c, int rx, int rz, int altura,
                                BlockState parede, BlockState quina) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                if (Math.abs(x) != rx && Math.abs(z) != rz) {
                    continue;
                }
                for (int y = 0; y < altura; y++) {
                    por(m, c.offset(x, y, z), Math.abs(x) == rx && Math.abs(z) == rz ? quina : parede);
                }
            }
        }
    }

    private static void teto(ServerLevel m, BlockPos c, int rx, int rz, int y, BlockState bloco) {
        // fecha do topo das paredes ate o forro
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                por(m, c.offset(x, y, z), bloco);
                if (y == 4 && (Math.abs(x) == rx || Math.abs(z) == rz)) {
                    por(m, c.offset(x, 3, z), bloco);
                }
            }
        }
    }

    private static void porta(ServerLevel m, BlockPos pos, BlockState porta, Direction frente) {
        BlockState base = porta.setValue(DoorBlock.FACING, frente);
        por(m, pos, base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        por(m, pos.above(), base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private static void lampada(ServerLevel m, BlockPos pos) {
        por(m, pos, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    private static void bau(ServerLevel m, BlockPos pos, Direction frente, ItemStack... itens) {
        por(m, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, frente));
        if (m.getBlockEntity(pos) instanceof ChestBlockEntity bau) {
            for (int i = 0; i < itens.length; i++) {
                bau.setItem(11 + i, itens[i]);
            }
        }
    }

    private static ItemStack livro(String titulo, String autor, String... paginas) {
        ListTag lista = new ListTag();
        for (String pagina : paginas) {
            lista.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(pagina))));
        }
        ItemStack livro = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag dados = livro.getOrCreateTag();
        dados.putString("title", titulo);
        dados.putString("author", autor);
        dados.put("pages", lista);
        return livro;
    }

    private static BlockState pedra(RandomSource sorte) {
        return sorte.nextInt(3) == 0
                ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                : Blocks.STONE_BRICKS.defaultBlockState();
    }

    private static void por(ServerLevel m, BlockPos pos, BlockState bloco) {
        m.setBlock(pos, bloco, 2);
    }
}
