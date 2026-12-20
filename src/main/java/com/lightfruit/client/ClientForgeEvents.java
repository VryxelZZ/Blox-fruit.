package com.lightfruit.client;

import com.lightfruit.LightFruitMod;
import com.lightfruit.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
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

    /** Hide the vanilla hearts and armor so only the custom Health bar is shown. */
    @SubscribeEvent
    public static void hideVanilla(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()
                || event.getOverlay() == VanillaGuiOverlay.ARMOR_LEVEL.type()) {
            event.setCanceled(true);
        }
    }

    /** Draw the HUD right after the hotbar so it is part of the normal GUI pass. */
    @SubscribeEvent
    public static void drawHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() == VanillaGuiOverlay.HOTBAR.type()) {
            FruitHudOverlay.render(event.getGuiGraphics(),
                    event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight());
        }
    }
}
