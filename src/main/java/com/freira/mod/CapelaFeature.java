package com.freira.mod;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Capela abandonada: 7 de largura, 11 de comprimento, com a freira no altar. */
public class CapelaFeature extends Feature<NoneFeatureConfiguration> {
    public CapelaFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> contexto) {
        WorldGenLevel mundo = contexto.level();
        BlockPos base = contexto.origin();
        RandomSource sorte = contexto.random();

        if (sorte.nextInt(100) >= Ajustes.CHANCE_CAPELA.get()) {
            return false;
        }

        // só constrói em terreno plano e seco
        for (int x = -3; x <= 3; x += 3) {
            for (int z = -5; z <= 5; z += 5) {
                int altura = mundo.getHeight(Heightmap.Types.WORLD_SURFACE_WG,
                        base.getX() + x, base.getZ() + z);
                if (Math.abs(altura - base.getY()) > 2
                        || !mundo.getFluidState(new BlockPos(base.getX() + x, altura - 1,
                        base.getZ() + z)).isEmpty()) {
                    return false;
                }
            }
        }

        // capelas espalhadas variam: metade sem irmas, poucas com as paginas
        int irmas = sorte.nextBoolean() ? 0 : 1 + sorte.nextInt(3);
        boolean paginas = sorte.nextInt(4) == 0;
        construir(mundo, base, sorte, irmas, paginas);
        return true;
    }

    // a capela do mapa: sempre completa
    public void construir(WorldGenLevel mundo, BlockPos base, RandomSource sorte) {
        construir(mundo, base, sorte, 3, true);
    }

    private void construir(WorldGenLevel mundo, BlockPos base, RandomSource sorte,
                           int irmas, boolean paginas) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -5; z <= 5; z++) {
                // alicerce e piso
                for (int y = -3; y <= -1; y++) {
                    colocar(mundo, base.offset(x, y, z),
                            y == -1 ? Blocks.DEEPSLATE_TILES.defaultBlockState()
                                    : Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                }
                boolean parede = Math.abs(x) == 3 || Math.abs(z) == 5;
                boolean porta = z == -5 && x == 0;
                for (int y = 0; y <= 4; y++) {
                    BlockState bloco = Blocks.AIR.defaultBlockState();
                    boolean janela = Math.abs(x) == 3 && Math.abs(z) % 3 == 0 && (y == 1 || y == 2);
                    if (parede && !janela && !(porta && y <= 2)) {
                        bloco = parede(sorte);
                    }
                    if (janela && sorte.nextInt(3) != 0) { // grades quebradas
                        bloco = Blocks.IRON_BARS.defaultBlockState()
                                .setValue(IronBarsBlock.NORTH, true)
                                .setValue(IronBarsBlock.SOUTH, true);
                    }
                    colocar(mundo, base.offset(x, y, z), bloco);
                }
            }
        }

        telhadoETorre(mundo, base, sorte);

        // cruz invertida na parede do fundo
        for (int y = 1; y <= 4; y++) {
            colocar(mundo, base.offset(0, y, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        }
        colocar(mundo, base.offset(-1, 2, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        colocar(mundo, base.offset(1, 2, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());

        // bancos virados para o altar
        BlockState banco = Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH);
        for (int x : new int[]{-2, -1, 2}) {
            colocar(mundo, base.offset(x, 0, -2), banco);
        }
        cemiterio(mundo, base, sorte);

        // velas e teias
        BlockState velas = Blocks.CANDLE.defaultBlockState()
                .setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 3);
        colocar(mundo, base.offset(-2, 0, 4), velas);
        colocar(mundo, base.offset(2, 0, 4), velas);
        colocar(mundo, base.offset(-2, 4, -4), Blocks.COBWEB.defaultBlockState());
        colocar(mundo, base.offset(2, 4, 4), Blocks.COBWEB.defaultBlockState());

        // esconderijo
        colocar(mundo, base.offset(2, 0, 2), FreiraMod.ARMARIO.get().defaultBlockState());
        colocar(mundo, base.offset(2, 1, 2), FreiraMod.ARMARIO.get().defaultBlockState());

        // baú só com o diário
        BlockPos posBau = base.offset(-2, 0, 2);
        colocar(mundo, posBau, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.EAST));
        if (mundo.getBlockEntity(posBau) instanceof ChestBlockEntity bau) {
            bau.setItem(12, diario());
        }

        colocar(mundo, base, FreiraMod.ALTAR.get().defaultBlockState());

        Convento.construir(mundo, base, sorte, irmas, paginas);
    }

    private ItemStack diario() {
        String[] paginas = {
            "Dia 3\n\nA febre chegou ao convento. J\u00e1 enterramos cinco irm\u00e3s. Rezo todas as noites, e ningu\u00e9m responde.",
            "Dia 19\n\nAlgu\u00e9m respondeu. A voz veio de baixo do altar. Prometeu salvar as que restam, se eu rezar para ela.",
            "Dia 20\n\nAceitei. A febre sumiu. As irm\u00e3s choram de alegria e n\u00e3o sabem o pre\u00e7o.",
            "Dia 41\n\nN\u00e3o consigo parar de rezar. Minha boca se abre sozinha. As velas apagam quando passo.",
            "Dia ??\n\nElas fugiram. N\u00e3o me olhe. N\u00e3o se aproxime. N\u00e3o sou mais eu quem reza.",
            "Se algu\u00e9m ler isto: um crucifixo de ouro ainda pode me libertar. Encoste-o em mim.\n\nPerdoe-me."
        };
        ListTag lista = new ListTag();
        for (String pagina : paginas) {
            lista.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(pagina))));
        }
        ItemStack livro = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag dados = livro.getOrCreateTag();
        dados.putString("title", "Di\u00e1rio da Irm\u00e3");
        dados.putString("author", "Irm\u00e3 sem nome");
        dados.put("pages", lista);
        return livro;
    }

    private void telhadoETorre(WorldGenLevel mundo, BlockPos base, RandomSource sorte) {
        BlockState telha = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState();
        for (int z = -5; z <= 5; z++) {
            boolean ponta = Math.abs(z) == 5;
            for (int nivel = 0; nivel < 3; nivel++) {
                int borda = 3 - nivel;
                for (int x = -borda; x <= borda; x++) {
                    BlockState bloco = Blocks.AIR.defaultBlockState();
                    if (Math.abs(x) == borda) {
                        if (ponta || sorte.nextInt(7) != 0) {
                            bloco = telha.setValue(StairBlock.FACING,
                                    x < 0 ? Direction.EAST : Direction.WEST);
                        }
                    } else if (ponta) {
                        bloco = parede(sorte);
                    }
                    colocar(mundo, base.offset(x, 5 + nivel, z), bloco);
                }
            }
            colocar(mundo, base.offset(0, 8, z), Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
        }
        // torre do sino sobre a entrada
        for (int y = 8; y <= 10; y++) {
            colocar(mundo, base.offset(-1, y, -5), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
            colocar(mundo, base.offset(1, y, -5), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
        }
        for (int x = -1; x <= 1; x++) {
            colocar(mundo, base.offset(x, 11, -5), Blocks.DEEPSLATE_TILES.defaultBlockState());
        }
        colocar(mundo, base.offset(0, 10, -5), Blocks.BELL.defaultBlockState()
                .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
    }

    // Tumulos ao lado da capela, acompanhando o terreno
    private void cemiterio(WorldGenLevel mundo, BlockPos base, RandomSource sorte) {
        for (int x = -8; x <= -6; x += 2) {
            for (int z = -4; z <= 4; z += 3) {
                int px = base.getX() + x;
                int pz = base.getZ() + z;
                int y = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
                BlockPos lapide = new BlockPos(px, y, pz);
                if (Math.abs(y - base.getY()) > 3 || !mundo.getFluidState(lapide.below()).isEmpty()) {
                    continue;
                }
                colocar(mundo, lapide, sorte.nextBoolean()
                        ? Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState()
                        : Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
                colocar(mundo, lapide.below().south(), Blocks.SOUL_SOIL.defaultBlockState());
            }
        }
    }

    private BlockState parede(RandomSource sorte) {
        return sorte.nextInt(3) == 0
                ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
    }

    private void colocar(WorldGenLevel mundo, BlockPos pos, BlockState bloco) {
        mundo.setBlock(pos, bloco, 2);
    }
}
