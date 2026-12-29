package com.freira.mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SonsFreira {
    public static final DeferredRegister<SoundEvent> SONS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, FreiraMod.MODID);

    public static final RegistryObject<SoundEvent> SINO = registrar("sino");
    public static final RegistryObject<SoundEvent> GRITO = registrar("grito");
    public static final RegistryObject<SoundEvent> REZA = registrar("reza");
    public static final RegistryObject<SoundEvent> SUSSURRO = registrar("sussurro");

    public static final RegistryObject<SoundEvent> SUSTO = registrar("susto");
    public static final RegistryObject<SoundEvent> CAIXINHA = registrar("caixinha");

    private static RegistryObject<SoundEvent> registrar(String nome) {
        return SONS.register(nome, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(FreiraMod.MODID, nome)));
    }
}
