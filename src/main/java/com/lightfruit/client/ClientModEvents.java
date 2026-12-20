package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mod-bus client setup: EVERY custom entity gets an EntityRenderer here. */
@Mod.EventBusSubscriber(modid = LightFruitMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LIGHT_BOLT.get(), LightBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHT_PILLAR.get(), LightPillarRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHT_EMITTER.get(), LightEmitterRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping key : ClientKeys.SKILLS) {
            event.register(key);
        }
    }
}
