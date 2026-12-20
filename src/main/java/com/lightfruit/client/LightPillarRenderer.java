package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.entity.LightPillar;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Tall column of light made of two crossed vertical quads. Thin glow while charging, thick beam on impact. */
public class LightPillarRenderer extends EntityRenderer<LightPillar> {
    private static final ResourceLocation TEXTURE = LightFruitMod.id("textures/entity/light_pillar.png");
    private static final RenderType TYPE = RenderType.eyes(TEXTURE);

    public LightPillarRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public boolean shouldRender(LightPillar entity, Frustum frustum, double x, double y, double z) {
        return true; // the column is far taller than the entity's own bounding box
    }

    @Override
    public void render(LightPillar entity, float yaw, float partialTick, PoseStack ps,
                       MultiBufferSource buffer, int light) {
        float t = entity.age + partialTick;
        float halfWidth;
        int alpha;
        if (t < LightPillar.WARM) {
            float k = t / LightPillar.WARM;
            halfWidth = 0.10f + 0.12f * k;
            alpha = (int) (90 + 100 * k);
        } else {
            float k = Mth.clamp((t - LightPillar.WARM) / (LightPillar.LIFE - LightPillar.WARM), 0f, 1f);
            halfWidth = 1.7f * (1f - k * k) + 0.15f;
            alpha = (int) (255 * (1f - k * k));
        }
        float h = LightPillar.HEIGHT;

        ps.pushPose();
        PoseStack.Pose pose = ps.last();
        VertexConsumer vc = buffer.getBuffer(TYPE);
        // plane along X
        quad(vc, pose, -halfWidth, 0f, 0f, halfWidth, h, 0f, alpha);
        // plane along Z
        quad(vc, pose, 0f, 0f, -halfWidth, 0f, h, halfWidth, alpha);
        ps.popPose();
        super.render(entity, yaw, partialTick, ps, buffer, light);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, float x1, float y1, float z1,
                             float x2, float y2, float z2, int a) {
        v(vc, pose, x1, y1, z1, 0f, 1f, a);
        v(vc, pose, x2, y1, z2, 1f, 1f, a);
        v(vc, pose, x2, y2, z2, 1f, 0f, a);
        v(vc, pose, x1, y2, z1, 0f, 0f, a);
    }

    private static void v(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z,
                          float u, float vv, int a) {
        vc.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, a)
                .setUv(u, vv)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0f, 1f, 0f);
    }

    @Override
    public ResourceLocation getTextureLocation(LightPillar entity) {
        return TEXTURE;
    }
}
