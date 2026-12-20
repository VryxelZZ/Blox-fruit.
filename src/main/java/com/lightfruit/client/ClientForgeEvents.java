package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Game-bus client events: skill keys + HUD. */
@Mod.EventBusSubscriber(modid = LightFruitMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || event.getAction() != GLFW.GLFW_PRESS) return;
        for (int i = 0; i < ClientKeys.SKILLS.length; i++) {
            if (ClientKeys.SKILLS[i].matches(event.getKey(), event.getScanCode())) {
                ModNetwork.sendSkill(i);
                return;
            }
        }
    }

    /** Draw the HUD after the vanilla GUI has been rendered. */
    @SubscribeEvent
    public static void drawHud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        FruitHudOverlay.render(event.getGuiGraphics(),
                mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }
}
