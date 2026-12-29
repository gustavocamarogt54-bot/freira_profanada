package com.freira.mod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FreiraMod.MODID)
public class FreiraMod {
    public static final String MODID = "freira";

    public static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITENS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final DeferredRegister<Feature<?>> ESTRUTURAS =
            DeferredRegister.create(ForgeRegistries.FEATURES, MODID);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> CAPELA =
            ESTRUTURAS.register("capela", () -> new CapelaFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<EntityType<FreiraEntity>> FREIRA =
            ENTIDADES.register("freira_profanada", () -> EntityType.Builder
                    .of(FreiraEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("freira_profanada"));

    public static final RegistryObject<Item> OVO =
            ITENS.register("freira_spawn_egg", () -> new ForgeSpawnEggItem(
                    FREIRA, 0x0B0B0E, 0x8A0F14, new Item.Properties()));

    public static final RegistryObject<Item> CRUCIFIXO =
            ITENS.register("crucifixo", () -> new CrucifixoItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PAGINA_1 =
            ITENS.register("pagina_1", () -> new PaginaItem(1, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PAGINA_2 =
            ITENS.register("pagina_2", () -> new PaginaItem(2, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PAGINA_3 =
            ITENS.register("pagina_3", () -> new PaginaItem(3, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONFISSAO =
            ITENS.register("confissao", () -> new ConfissaoItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROSARIO =
            ITENS.register("rosario", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> AGUA_BENTA =
            ITENS.register("agua_benta", () -> new ItensTerror.AguaBenta(new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> TERCO =
            ITENS.register("terco", () -> new ItensTerror.Terco(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CAIXA_MUSICA =
            ITENS.register("caixa_musica", () -> new ItensTerror.CaixaMusica(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CHAVES =
            ITENS.register("chaves", () -> new ItensTerror.Chaves(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<EntityType<FreiraEntity>> IRMA =
            ENTIDADES.register("irma_possuida", () -> EntityType.Builder
                    .<FreiraEntity>of(IrmaEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.6F)
                    .clientTrackingRange(8)
                    .build("irma_possuida"));

    public static final RegistryObject<EntityType<FreiraEntity>> MADRE =
            ENTIDADES.register("madre_profana", () -> EntityType.Builder
                    .<FreiraEntity>of(MadreEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.6F)
                    .clientTrackingRange(8)
                    .build("madre_profana"));

    public static final DeferredRegister<Block> BLOCOS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final RegistryObject<Block> ALTAR =
            BLOCOS.register("altar_profano", () -> new AltarBlock(
                    BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Item> ALTAR_ITEM =
            ITENS.register("altar_profano", () -> new BlockItem(ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> OVO_IRMA =
            ITENS.register("irma_spawn_egg", () -> new ForgeSpawnEggItem(
                    IRMA, 0x1A1820, 0xC4BEB2, new Item.Properties()));

    public static final RegistryObject<EntityType<FreiraEntity>> ESTATUA =
            ENTIDADES.register("estatua", () -> EntityType.Builder
                    .<FreiraEntity>of(EstatuaEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.85F)
                    .clientTrackingRange(8)
                    .build("estatua"));
    public static final RegistryObject<Item> OVO_ESTATUA =
            ITENS.register("estatua_spawn_egg", () -> new ForgeSpawnEggItem(
                    ESTATUA, 0x8A8A86, 0x3C3C3A, new Item.Properties()));
    public static final RegistryObject<Block> ARMARIO =
            BLOCOS.register("armario", () -> new ArmarioBlock(
                    BlockBehaviour.Properties.copy(Blocks.DARK_OAK_PLANKS)));
    public static final RegistryObject<Item> ARMARIO_ITEM =
            ITENS.register("armario", () -> new BlockItem(ARMARIO.get(), new Item.Properties()));

    public FreiraMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Ajustes.SPEC);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTIDADES.register(bus);
        BLOCOS.register(bus);
        Rede.registrar();
        ITENS.register(bus);
        SonsFreira.SONS.register(bus);
        ESTRUTURAS.register(bus);
        bus.addListener(this::atributos);
        bus.addListener(this::nascimento);
        bus.addListener(this::abaCriativa);
    }

    private void atributos(EntityAttributeCreationEvent event) {
        event.put(FREIRA.get(), FreiraEntity.criarAtributos().build());
        event.put(IRMA.get(), FreiraEntity.criarAtributos().build());
        event.put(MADRE.get(), FreiraEntity.criarAtributos().build());
        event.put(ESTATUA.get(), FreiraEntity.criarAtributos().build());
    }

    private void nascimento(SpawnPlacementRegisterEvent event) {
        event.register(FREIRA.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void abaCriativa(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(OVO.get());
            event.accept(OVO_IRMA.get());
            event.accept(OVO_ESTATUA.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CRUCIFIXO.get());
            event.accept(ALTAR_ITEM.get());
            event.accept(PAGINA_1.get());
            event.accept(PAGINA_2.get());
            event.accept(PAGINA_3.get());
            event.accept(CONFISSAO.get());
            event.accept(ROSARIO.get());
            event.accept(AGUA_BENTA.get());
            event.accept(TERCO.get());
            event.accept(CAIXA_MUSICA.get());
            event.accept(CHAVES.get());
            event.accept(ARMARIO_ITEM.get());
        }
    }
}
