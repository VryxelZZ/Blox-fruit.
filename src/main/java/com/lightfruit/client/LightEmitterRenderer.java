package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.entity.LightEmitter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The emitter is an invisible script entity, but it still gets a real (empty) renderer so the client never sees a null renderer. */
public class LightEmitterRenderer extends EntityRenderer<LightEmitter> {
    private static final ResourceLocation TEXTURE = LightFruitMod.id("textures/entity/light_bolt.png");

    public LightEmitterRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(LightEmitter entity, float yaw, float partialTick, PoseStack ps,
                       MultiBufferSource buffer, int light) {
        // intentionally draws nothing
    }

    @Override
    public ResourceLocation getTextureLocation(LightEmitter entity) {
        return TEXTURE;
    }
}
