package com.lightfruit.registry;

import com.lightfruit.LightFruitMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, LightFruitMod.MODID);

    public static final RegistryObject<SoundEvent> BEAM = reg("beam");
    public static final RegistryObject<SoundEvent> BARRAGE = reg("barrage");
    public static final RegistryObject<SoundEvent> DASH = reg("dash");
    public static final RegistryObject<SoundEvent> SKY_CHARGE = reg("sky_charge");
    public static final RegistryObject<SoundEvent> SKY_STRIKE = reg("sky_strike");
    public static final RegistryObject<SoundEvent> FLIGHT = reg("flight");
    public static final RegistryObject<SoundEvent> IMPACT = reg("impact");
    public static final RegistryObject<SoundEvent> AWAKEN = reg("awaken");

    private ModSounds() {}

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(LightFruitMod.id(name)));
    }
}
