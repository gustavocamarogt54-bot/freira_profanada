package com.freira.mod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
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

    public FreiraMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Ajustes.SPEC);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTIDADES.register(bus);
        ITENS.register(bus);
        SonsFreira.SONS.register(bus);
        ESTRUTURAS.register(bus);
        bus.addListener(this::atributos);
        bus.addListener(this::nascimento);
        bus.addListener(this::abaCriativa);
    }

    private void atributos(EntityAttributeCreationEvent event) {
        event.put(FREIRA.get(), FreiraEntity.criarAtributos().build());
    }

    private void nascimento(SpawnPlacementRegisterEvent event) {
        event.register(FREIRA.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (tipo, mundo, motivo, pos, sorte) ->
                        (motivo != MobSpawnType.NATURAL
                                || sorte.nextInt(100) < Ajustes.CHANCE_NASCER.get())
                        && Monster.checkMonsterSpawnRules(tipo, mundo, motivo, pos, sorte),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void abaCriativa(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(OVO.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CRUCIFIXO.get());
            event.accept(PAGINA_1.get());
            event.accept(PAGINA_2.get());
            event.accept(PAGINA_3.get());
            event.accept(CONFISSAO.get());
            event.accept(ROSARIO.get());
        }
    }
}
