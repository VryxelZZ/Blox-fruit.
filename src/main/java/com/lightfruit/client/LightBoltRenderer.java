package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.entity.LightBolt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Glowing camera-facing sprite for the light bolt. */
public class LightBoltRenderer extends EntityRenderer<LightBolt> {
    private static final ResourceLocation TEXTURE = LightFruitMod.id("textures/entity/light_bolt.png");
    private static final RenderType TYPE = RenderType.eyes(TEXTURE);

    public LightBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(LightBolt entity, float yaw, float partialTick, PoseStack ps,
                       MultiBufferSource buffer, int light) {
        float pulse = 1.35f + 0.2f * (float) Math.sin((entity.age + partialTick) * 1.4f);
        ps.pushPose();
        ps.scale(pulse, pulse, pulse);
        ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
        ps.mulPose(Axis.YP.rotationDegrees(180.0f));
        PoseStack.Pose pose = ps.last();
        VertexConsumer vc = buffer.getBuffer(TYPE);
        vertex(vc, pose, -0.5f, -0.5f, 0f, 1f);
        vertex(vc, pose, 0.5f, -0.5f, 1f, 1f);
        vertex(vc, pose, 0.5f, 0.5f, 1f, 0f);
        vertex(vc, pose, -0.5f, 0.5f, 0f, 0f);
        ps.popPose();
        super.render(entity, yaw, partialTick, ps, buffer, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float u, float v) {
        vc.addVertex(pose, x, y, 0f)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0f, 1f, 0f);
    }

    @Override
    public ResourceLocation getTextureLocation(LightBolt entity) {
        return TEXTURE;
    }
}
