package com.lightfruit.client;

import com.lightfruit.ability.LightAbilities;
import com.lightfruit.data.ClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

import java.util.Locale;

/**
 * Bottom-left HUD: Beli, Level, EXP bar, Health bar, Energy bar and the skill key strip.
 * Everything is drawn with GuiGraphics on a fixed grid, one row per element, so nothing overlaps.
 */
public final class FruitHudOverlay {
    private static final int OUTLINE = 0xFF000000;

    private FruitHudOverlay() {}

    public static void render(GuiGraphics g, int screenW, int screenH) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator()) return;
        Font font = mc.font;

        int x = 6;
        int barW = Mth.clamp(screenW / 2 - 91 - 36 - x, 84, 140);

        // rows, from the bottom up
        int energyY = screenH - 20;   // h 13
        int healthY = screenH - 40;   // h 15
        int expY = screenH - 54;      // h 8
        int levelY = screenH - 67;    // text
        int beliY = screenH - 79;     // text
        int skillY = screenH - 98;    // h 14

        // ---- Energy
        float energy = ClientData.energyNow();
        float maxEnergy = Math.max(1f, ClientData.maxEnergy);
        bar(g, font, x, energyY, barW, 13, energy / maxEnergy, 0xFF55D0FF, 0xFF1479D6,
                String.format(Locale.US, "Energy %d/%d", (int) energy, (int) maxEnergy));

        // ---- Health (vanilla health x5 so a normal player shows 100/100)
        float hp = p.getHealth() * 5f;
        float maxHp = Math.max(1f, p.getMaxHealth() * 5f);
        bar(g, font, x, healthY, barW, 15, hp / maxHp, 0xFF59E04A, 0xFF1F8F26,
                String.format(Locale.US, "Health %d/%d", Math.round(hp), Math.round(maxHp)));

        // ---- EXP (thin, purple)
        int expMax = ClientData.expNeeded();
        float expFrac = expMax <= 0 ? 0f : Mth.clamp((float) ClientData.exp / expMax, 0f, 1f);
        bar(g, font, x, expY, barW, 8, expFrac, 0xFFB46CFF, 0xFF6A25C9,
                ClientData.exp + " / " + expMax, 0.7f);

        // ---- Level
        outlinedText(g, font, "Lv. " + ClientData.level, x, levelY, 0xFFFFFFFF, 1.0f);

        // ---- Beli
        outlinedText(g, font, String.format(Locale.US, "$%,d", ClientData.beli), x, beliY, 0xFF5CFF5C, 1.0f);

        // ---- Skill strip (only after eating the fruit)
        if (ClientData.has) {
            int gap = 3;
            int cell = (barW - gap * 4) / 5;
            for (int i = 0; i < 5; i++) {
                int cx = x + i * (cell + gap);
                boolean ready = energy >= LightAbilities.COST[i];
                int border = ready ? 0xFFFFD84A : 0xFF555555;
                g.fill(cx - 1, skillY - 1, cx + cell + 1, skillY + 15, OUTLINE);
                g.fill(cx, skillY, cx + cell, skillY + 14, 0xFF1B1B1B);
                g.fill(cx, skillY, cx + cell, skillY + 1, border);
                g.fill(cx, skillY + 13, cx + cell, skillY + 14, border);
                String key = ClientKeys.SKILLS[i].getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
                int tw = font.width(key);
                g.drawString(font, key, cx + (cell - tw) / 2, skillY + 3, ready ? 0xFFFFF2A8 : 0xFF888888, false);
            }
        }
    }

    // ------------------------------------------------------------------ drawing helpers
    private static void bar(GuiGraphics g, Font font, int x, int y, int w, int h, float frac,
                            int top, int bottom, String label) {
        bar(g, font, x, y, w, h, frac, top, bottom, label, 1.0f);
    }

    private static void bar(GuiGraphics g, Font font, int x, int y, int w, int h, float frac,
                            int top, int bottom, String label, float textScale) {
        frac = Mth.clamp(frac, 0f, 1f);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, OUTLINE);
        g.fill(x, y, x + w, y + h, 0xFF202020);
        int filled = Math.round(w * frac);
        if (filled > 0) {
            g.fillGradient(x, y, x + filled, y + h, top, bottom);
            g.fill(x, y, x + filled, y + 1, 0x66FFFFFF); // soft gloss line
        }
        float tw = font.width(label) * textScale;
        float th = 8f * textScale;
        float tx = x + (w - tw) / 2f;
        float ty = y + (h - th) / 2f + (textScale < 1f ? 0.5f : 1f);
        outlinedTextF(g, font, label, tx, ty, 0xFFFFFFFF, textScale);
    }

    private static void outlinedText(GuiGraphics g, Font font, String s, int x, int y, int color, float scale) {
        outlinedTextF(g, font, s, x, y, color, scale);
    }

    private static void outlinedTextF(GuiGraphics g, Font font, String s, float x, float y, int color, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, -1, 0, OUTLINE, false);
        g.drawString(font, s, 1, 0, OUTLINE, false);
        g.drawString(font, s, 0, -1, OUTLINE, false);
        g.drawString(font, s, 0, 1, OUTLINE, false);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }
}
