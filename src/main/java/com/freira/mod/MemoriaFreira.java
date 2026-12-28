package com.freira.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** O que a freira aprendeu sobre cada jogador. Fica salvo junto com o mundo. */
public class MemoriaFreira extends SavedData {
    public static class Ficha {
        public int encontros;
        public int fugas;
        public final Map<Long, Integer> portas = new HashMap<>();
    }

    private final Map<UUID, Ficha> fichas = new HashMap<>();

    public static MemoriaFreira de(ServerLevel mundo) {
        return mundo.getServer().overworld().getDataStorage()
                .computeIfAbsent(MemoriaFreira::carregar, MemoriaFreira::new, "freira_memoria");
    }

    public Ficha ficha(UUID jogador) {
        return fichas.computeIfAbsent(jogador, id -> new Ficha());
    }

    public void registrarEncontro(UUID jogador) {
        ficha(jogador).encontros++;
        setDirty();
    }

    public void registrarFuga(UUID jogador, BlockPos porta) {
        Ficha f = ficha(jogador);
        f.fugas++;
        if (porta != null) {
            f.portas.merge(porta.asLong(), 1, Integer::sum);
        }
        setDirty();
    }

    // Porta usada em pelo menos duas fugas, perto do lugar informado
    public BlockPos portaFavorita(UUID jogador, BlockPos perto) {
        BlockPos melhor = null;
        int vezes = 1;
        for (Map.Entry<Long, Integer> e : ficha(jogador).portas.entrySet()) {
            BlockPos p = BlockPos.of(e.getKey());
            if (e.getValue() > vezes && p.distSqr(perto) < 32 * 32) {
                melhor = p;
                vezes = e.getValue();
            }
        }
        return melhor;
    }

    private static MemoriaFreira carregar(CompoundTag tag) {
        MemoriaFreira memoria = new MemoriaFreira();
        ListTag lista = tag.getList("jogadores", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            CompoundTag c = lista.getCompound(i);
            Ficha f = memoria.ficha(c.getUUID("id"));
            f.encontros = c.getInt("encontros");
            f.fugas = c.getInt("fugas");
            long[] pos = c.getLongArray("portas");
            int[] vezes = c.getIntArray("vezes");
            for (int k = 0; k < Math.min(pos.length, vezes.length); k++) {
                f.portas.put(pos[k], vezes[k]);
            }
        }
        return memoria;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag lista = new ListTag();
        fichas.forEach((id, f) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", id);
            c.putInt("encontros", f.encontros);
            c.putInt("fugas", f.fugas);
            c.putLongArray("portas", f.portas.keySet().stream().mapToLong(Long::longValue).toArray());
            c.putIntArray("vezes", f.portas.values().stream().mapToInt(Integer::intValue).toArray());
            lista.add(c);
        });
        tag.put("jogadores", lista);
        return tag;
    }
}
