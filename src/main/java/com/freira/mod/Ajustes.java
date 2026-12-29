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

    public static final ForgeConfigSpec.BooleanValue MODO_EXTREMO;
    public static final ForgeConfigSpec.IntValue DISTANCIA_VISAO;
    public static final ForgeConfigSpec.IntValue DISTANCIA_AUDICAO;
    public static final ForgeConfigSpec.IntValue MEMORIA_SEGUNDOS;
    public static final ForgeConfigSpec.IntValue TEMPO_INVESTIGACAO;

    public static final ForgeConfigSpec.BooleanValue PORTAS_BATEM;
    public static final ForgeConfigSpec.IntValue CHANCE_NOITE;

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
        MODO_EXTREMO = b.comment("Vida 100, dano 12, velocidade 0.38").define("modoExtremo", false);
        DISTANCIA_VISAO = b.comment("Alcance da visao, em blocos").defineInRange("distanciaVisao", 24, 4, 64);
        DISTANCIA_AUDICAO = b.comment("Alcance da audicao, em blocos").defineInRange("distanciaAudicao", 20, 0, 64);
        MEMORIA_SEGUNDOS = b.comment("Por quanto tempo ela lembra onde te viu").defineInRange("memoriaSegundos", 30, 5, 300);
        TEMPO_INVESTIGACAO = b.comment("Segundos investigando e procurando").defineInRange("tempoInvestigacao", 15, 5, 120);
        PORTAS_BATEM = b.comment("Portas de madeira batem sozinhas?").define("portasBatem", true);
        CHANCE_NOITE = b.comment("Chance da Noite da Profanacao a cada noite, em %").defineInRange("chanceNoite", 20, 0, 100);
        SPEC = b.build();
    }
}
