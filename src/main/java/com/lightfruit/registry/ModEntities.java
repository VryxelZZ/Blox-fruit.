package com.lightfruit.registry;

import com.lightfruit.LightFruitMod;
import com.lightfruit.entity.LightBolt;
import com.lightfruit.entity.LightEmitter;
import com.lightfruit.entity.LightPillar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LightFruitMod.MODID);

    public static final RegistryObject<EntityType<LightBolt>> LIGHT_BOLT = ENTITIES.register("light_bolt",
            () -> EntityType.Builder.<LightBolt>of(LightBolt::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .fireImmune()
                    .noSummon()
                    .build("light_bolt"));

    public static final RegistryObject<EntityType<LightPillar>> LIGHT_PILLAR = ENTITIES.register("light_pillar",
            () -> EntityType.Builder.<LightPillar>of(LightPillar::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .fireImmune()
                    .noSummon()
                    .build("light_pillar"));

    public static final RegistryObject<EntityType<LightEmitter>> LIGHT_EMITTER = ENTITIES.register("light_emitter",
            () -> EntityType.Builder.<LightEmitter>of(LightEmitter::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(4)
                    .updateInterval(2)
                    .fireImmune()
                    .noSummon()
                    .build("light_emitter"));

    private ModEntities() {}
}
