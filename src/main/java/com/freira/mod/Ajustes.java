package com.freira.mod;

import net.minecraftforge.common.ForgeConfigSpec;

/** Gera o arquivo config/freira-common.toml */
public class Ajustes {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue DANO;
    public static final ForgeConfigSpec.DoubleValue VIDA;
    public static final ForgeConfigSpec.DoubleValue VELOCIDADE;
    public static final ForgeConfigSpec.BooleanValue APAGAR_TOCHAS;
    public static final ForgeConfigSpec.BooleanValue ESCURECER_TELA;
    public static final ForgeConfigSpec.IntValue CHANCE_NASCER;
    public static final ForgeConfigSpec.IntValue CHANCE_CAPELA;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DANO = b.comment("Dano do ataque (2 = um coracao)").defineInRange("dano", 8.0, 1.0, 100.0);
        VIDA = b.comment("Vida da freira").defineInRange("vida", 50.0, 1.0, 1000.0);
        VELOCIDADE = b.comment("Velocidade").defineInRange("velocidade", 0.35, 0.1, 1.0);
        APAGAR_TOCHAS = b.comment("Ela apaga tochas?").define("apagarTochas", true);
        ESCURECER_TELA = b.comment("A tela escurece perto dela?").define("escurecerTela", true);
        CHANCE_NASCER = b.comment("Chance de nascimento natural, em %").defineInRange("chanceNascer", 100, 0, 100);
        CHANCE_CAPELA = b.comment("Chance das capelas, em %").defineInRange("chanceCapela", 100, 0, 100);
        SPEC = b.build();
    }
}
