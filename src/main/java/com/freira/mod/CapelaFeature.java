package com.freira.mod;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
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
                    colocar(mundo, base.offset(x, y, z), bloco);
                }
                // teto quebrado
                if (sorte.nextInt(6) != 0) {
                    colocar(mundo, base.offset(x, 5, z), parede(sorte));
                }
            }
        }

        // cruz invertida na parede do fundo
        for (int y = 1; y <= 4; y++) {
            colocar(mundo, base.offset(0, y, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        }
        colocar(mundo, base.offset(-1, 2, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        colocar(mundo, base.offset(1, 2, 5), Blocks.GILDED_BLACKSTONE.defaultBlockState());

        // velas e teias
        BlockState velas = Blocks.CANDLE.defaultBlockState()
                .setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 3);
        colocar(mundo, base.offset(-2, 0, 4), velas);
        colocar(mundo, base.offset(2, 0, 4), velas);
        colocar(mundo, base.offset(-2, 4, -4), Blocks.COBWEB.defaultBlockState());
        colocar(mundo, base.offset(2, 4, 4), Blocks.COBWEB.defaultBlockState());

        // a dona da capela, rezando de frente para a cruz
        FreiraEntity freira = FreiraMod.FREIRA.get().create(mundo.getLevel());
        if (freira != null) {
            freira.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 3.5, 0.0F, 0.0F);
            freira.setPersistenceRequired();
            mundo.addFreshEntity(freira);
        }
        return true;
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
