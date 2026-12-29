package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Capela inicial, mapa e aparicoes aleatorias. */
@Mod.EventBusSubscriber(modid = FreiraMod.MODID)
public class Mundo {

    /** Guarda no mundo onde a capela inicial foi construida. */
    public static class Dados extends SavedData {
        BlockPos capela;
        boolean liberta; // final verdadeiro ja aconteceu
        boolean rota;    // estruturas ja construidas
        boolean noite;   // Noite da Profanacao em andamento
        long ultimaNoite;
        BlockPos casa;
        BlockPos sino;

        static Dados carregar(CompoundTag tag) {
            Dados dados = new Dados();
            dados.liberta = tag.getBoolean("liberta");
            dados.rota = tag.getBoolean("rota");
            dados.noite = tag.getBoolean("noite");
            dados.ultimaNoite = tag.getLong("ultimaNoite");
            if (tag.contains("casa")) {
                dados.casa = BlockPos.of(tag.getLong("casa"));
                dados.sino = BlockPos.of(tag.getLong("sino"));
            }
            if (tag.contains("x")) {
                dados.capela = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
            }
            return dados;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("liberta", liberta);
            tag.putBoolean("rota", rota);
            tag.putBoolean("noite", noite);
            tag.putLong("ultimaNoite", ultimaNoite);
            if (casa != null) {
                tag.putLong("casa", casa.asLong());
                tag.putLong("sino", sino.asLong());
            }
            if (capela != null) {
                tag.putInt("x", capela.getX());
                tag.putInt("y", capela.getY());
                tag.putInt("z", capela.getZ());
            }
            return tag;
        }
    }

    public static Dados dados(MinecraftServer servidor) {
        return servidor.overworld().getDataStorage()
                .computeIfAbsent(Dados::carregar, Dados::new, "freira_capela");
    }

    // Final verdadeiro: a maldicao acaba neste mundo
    public static void libertar(MinecraftServer servidor) {
        Dados dados = dados(servidor);
        if (dados.liberta) {
            return;
        }
        dados.liberta = true;
        dados.setDirty();
        for (ServerPlayer jogador : servidor.getPlayerList().getPlayers()) {
            jogador.connection.send(new ClientboundSetTitlesAnimationPacket(30, 120, 50));
            jogador.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.translatable("freira.fim.subtitulo")));
            jogador.connection.send(new ClientboundSetTitleTextPacket(
                    Component.translatable("freira.fim.titulo")));
            for (int i = 1; i <= 3; i++) {
                jogador.sendSystemMessage(Component.translatable("freira.fim." + i));
            }
            jogador.removeEffect(MobEffects.DARKNESS);
            jogador.playNotifySound(SonsFreira.SINO.get(), SoundSource.MASTER, 1.0F, 1.2F);
        }
    }

    @SubscribeEvent
    public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer jogador) || !Ajustes.CAPELA_INICIAL.get()) {
            return;
        }
        ServerLevel mundo = jogador.server.overworld();
        Dados dados = mundo.getDataStorage().computeIfAbsent(Dados::carregar, Dados::new, "freira_capela");
        if (dados.capela == null) {
            dados.capela = escolherLugar(mundo);
            ((CapelaFeature) FreiraMod.CAPELA.get()).construir(mundo, dados.capela, mundo.getRandom());
            dados.setDirty();
        }

        if (!dados.rota) {
            // a rota segue para o lado oposto ao da capela
            BlockPos spawn = mundo.getSharedSpawnPos();
            double angulo = Math.atan2(spawn.getZ() - dados.capela.getZ(), spawn.getX() - dados.capela.getX());
            BlockPos[] pontos = Rota.construir(mundo, angulo);
            dados.casa = pontos[0];
            dados.sino = pontos[1];
            dados.rota = true;
            dados.setDirty();
        }
        if (dados.casa != null) {
            jogador.sendSystemMessage(Component.translatable("freira.casa",
                    dados.casa.getX(), dados.casa.getZ()));
        }

        CompoundTag raiz = jogador.getPersistentData();
        CompoundTag salvo = raiz.getCompound(Player.PERSISTED_NBT_TAG);
        if (!salvo.getBoolean("freira_mapa")) {
            BlockPos c = dados.capela;
            ItemStack mapa = MapItem.create(mundo, c.getX(), c.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(mundo, mapa);
            MapItemSavedData.addTargetDecoration(mapa, c, "capela", MapDecoration.Type.RED_X);
            mapa.setHoverName(Component.translatable("freira.mapa"));
            if (!jogador.getInventory().add(mapa)) {
                jogador.drop(mapa, false);
            }
            salvo.putBoolean("freira_mapa", true);
            raiz.put(Player.PERSISTED_NBT_TAG, salvo);
        }
    }

    // Tocar o sino da torre chama a freira
    @SubscribeEvent
    public static void aoTocarSino(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer jogador)
                || jogador.serverLevel().dimension() != Level.OVERWORLD) {
            return;
        }
        Dados dados = dados(jogador.server);
        if (dados.liberta || !event.getPos().equals(dados.sino)
                || jogador.getCooldowns().isOnCooldown(Items.BELL)) {
            return;
        }
        jogador.getCooldowns().addCooldown(Items.BELL, 600);
        jogador.displayClientMessage(Component.translatable("freira.sino.chamou"), true);
        jogador.getPersistentData().putLong("freira_proxima", jogador.serverLevel().getGameTime() + 60);
    }

    // Procura um lugar plano e seco entre 80 e 180 blocos do nascimento
    private static BlockPos escolherLugar(ServerLevel mundo) {
        BlockPos inicio = mundo.getSharedSpawnPos();
        RandomSource sorte = mundo.getRandom();
        BlockPos reserva = null;
        for (int tentativa = 0; tentativa < 40; tentativa++) {
            double angulo = sorte.nextDouble() * Math.PI * 2;
            int distancia = 80 + sorte.nextInt(101);
            int x = inicio.getX() + (int) (Math.cos(angulo) * distancia);
            int z = inicio.getZ() + (int) (Math.sin(angulo) * distancia);
            int y = altura(mundo, x, z);
            boolean seco = mundo.getFluidState(new BlockPos(x, y - 1, z)).isEmpty();
            if (reserva == null || seco) {
                reserva = new BlockPos(x, y, z);
            }
            boolean plano = seco;
            for (int dx = -3; dx <= 3 && plano; dx += 3) {
                for (int dz = -5; dz <= 5 && plano; dz += 5) {
                    int h = altura(mundo, x + dx, z + dz);
                    plano = Math.abs(h - y) <= 2
                            && mundo.getFluidState(new BlockPos(x + dx, h - 1, z + dz)).isEmpty();
                }
            }
            if (plano) {
                return new BlockPos(x, y, z);
            }
        }
        return reserva;
    }

    private static int altura(ServerLevel mundo, int x, int z) {
        mundo.getChunk(x >> 4, z >> 4); // garante que o terreno existe
        return mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    @SubscribeEvent
    public static void aoPassarTempo(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer jogador)
                || jogador.tickCount % 20 != 0) {
            return;
        }
        ServerLevel mundo = jogador.serverLevel();
        if (mundo.dimension() == Level.OVERWORLD) {
            verificarLugares(mundo, jogador);
        }
        if (mundo.dimension() != Level.OVERWORLD || mundo.getDifficulty() == Difficulty.PEACEFUL
                || jogador.isCreative() || jogador.isSpectator()) {
            return;
        }
        if (dados(jogador.server).liberta) {
            return; // depois do final, sem aparicoes
        }
        RandomSource sorte = jogador.getRandom();
        int fase = fase(jogador);
        double intervalo = Ajustes.INTERVALO_APARICAO.get() * 1200;
        if (Ajustes.TENSAO_CRESCENTE.get()) {
            intervalo *= 1.5 - 0.2 * fase; // fica mais frequente com o progresso
        }
        boolean profanacao = dados(jogador.server).noite;
        if (profanacao) {
            intervalo = Math.min(intervalo, 900); // ela vem o tempo todo
            fase = 4;
        }
        long agora = mundo.getGameTime();
        CompoundTag dados = jogador.getPersistentData();
        long proxima = dados.getLong("freira_proxima");
        if (proxima == 0 || proxima - agora > intervalo * 2) {
            dados.putLong("freira_proxima", agora + (long) (intervalo * (0.5 + sorte.nextDouble())));
            return;
        }
        if (agora < proxima) {
            return;
        }
        boolean jaExiste = !mundo.getEntitiesOfClass(FreiraEntity.class,
                new AABB(jogador.blockPosition()).inflate(64.0),
                f -> !(f instanceof IrmaEntity) && !(f instanceof EstatuaEntity)).isEmpty();
        // de dia ela aparece bem menos
        if (!jaExiste && (!mundo.isDay() || sorte.nextInt(3) == 0) && aparecer(mundo, jogador, fase)) {
            dados.putLong("freira_proxima", agora + (long) (intervalo * (0.5 + sorte.nextDouble())));
        }
    }

    // 0 = nada descoberto; 1 = achou a capela; 2 a 4 = uma a tres paginas
    private static int fase(ServerPlayer jogador) {
        int fase = Conquistas.tem(jogador, "capela") ? 1 : 0;
        for (int i = 1; i <= 3; i++) {
            if (Conquistas.tem(jogador, "pagina_" + i)) {
                fase++;
            }
        }
        return Math.min(fase, 4);
    }

    private static void verificarLugares(ServerLevel mundo, ServerPlayer jogador) {
        Dados dados = mundo.getDataStorage().get(Dados::carregar, "freira_capela");
        if (dados == null || dados.capela == null) {
            return;
        }
        BlockPos c = dados.capela;
        BlockPos p = jogador.blockPosition();
        if (p.distSqr(c) < 100) {
            Conquistas.dar(jogador, "capela");
        }
        if (p.getY() <= c.getY() - 6 && p.getY() >= c.getY() - 10
                && Math.abs(p.getX() - c.getX() + 6) <= 8 && Math.abs(p.getZ() - c.getZ()) <= 8) {
            Conquistas.dar(jogador, "capela");
            Conquistas.dar(jogador, "convento");
        }
    }

    // Coloca a freira a 20-30 blocos, dentro do campo de visao
    private static boolean aparecer(ServerLevel mundo, ServerPlayer jogador, int fase) {
        RandomSource sorte = jogador.getRandom();
        FreiraEntity freira = FreiraMod.FREIRA.get().create(mundo);
        if (freira == null) {
            return false;
        }
        for (int tentativa = 0; tentativa < 16; tentativa++) {
            double angulo = Math.toRadians(jogador.getYRot() + 90 + sorte.nextInt(121) - 60);
            double distancia = 20 + sorte.nextInt(11);
            int x = (int) Math.floor(jogador.getX() + Math.cos(angulo) * distancia);
            int z = (int) Math.floor(jogador.getZ() + Math.sin(angulo) * distancia);
            for (int y = jogador.getBlockY() + 8; y >= jogador.getBlockY() - 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!mundo.hasChunkAt(pos) || !mundo.getBlockState(pos.below()).isSolid()) {
                    continue;
                }
                freira.moveTo(x + 0.5, y, z + 0.5, 0.0F, 0.0F);
                if (mundo.noCollision(freira) && !mundo.containsAnyLiquid(freira.getBoundingBox())
                        && jogador.hasLineOfSight(freira)) {
                    // sem visitar a capela, ela so observa
                    freira.comecarAparicao(Ajustes.TENSAO_CRESCENTE.get() ? fase * 12 : 25);
                    mundo.addFreshEntity(freira);
                    return true;
                }
            }
        }
        return false;
    }
}
