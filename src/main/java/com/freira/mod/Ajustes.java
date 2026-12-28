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
    public static final ForgeConfigSpec.IntValue CHANCE_CAPELA;

    public static final ForgeConfigSpec.BooleanValue SUSTO_NA_TELA;

    public static final ForgeConfigSpec.BooleanValue CAPELA_INICIAL;
    public static final ForgeConfigSpec.DoubleValue INTERVALO_APARICAO;

    public static final ForgeConfigSpec.BooleanValue TENSAO_CRESCENTE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DANO = b.comment("Dano do ataque (2 = um coracao)").defineInRange("dano", 8.0, 1.0, 100.0);
        VIDA = b.comment("Vida da freira").defineInRange("vida", 50.0, 1.0, 1000.0);
        VELOCIDADE = b.comment("Velocidade").defineInRange("velocidade", 0.35, 0.1, 1.0);
        APAGAR_TOCHAS = b.comment("Ela apaga tochas?").define("apagarTochas", true);
        ESCURECER_TELA = b.comment("A tela escurece perto dela?").define("escurecerTela", true);
        CHANCE_CAPELA = b.comment("Chance das capelas, em %").defineInRange("chanceCapela", 100, 0, 100);
        SUSTO_NA_TELA = b.comment("Mostrar o rosto na tela quando ela ataca?").define("sustoNaTela", true);
        CAPELA_INICIAL = b.comment("Criar capela perto do nascimento e dar o mapa?").define("capelaInicial", true);
        INTERVALO_APARICAO = b.comment("Minutos, em media, entre aparicoes").defineInRange("intervaloAparicao", 4.0, 0.2, 120.0);
        TENSAO_CRESCENTE = b.comment("As aparicoes ficam mais perigosas com o progresso?").define("tensaoCrescente", true);
        SPEC = b.build();
    }
}
