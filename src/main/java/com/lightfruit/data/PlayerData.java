package com.lightfruit.data;

import com.lightfruit.LightFruitMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/** Server-side player stats, stored in the player's persistent (Forge) data so they survive restarts and death. */
public final class PlayerData {
    public static final String KEY = "LightFruitData";
    public static final float REGEN_PER_TICK = 0.1f; // 2 energy / second
    public static final int MAX_LEVEL = 300;

    private PlayerData() {}

    private static CompoundTag tag(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY, Tag.TAG_COMPOUND)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    public static boolean hasFruit(Player p) { return tag(p).getBoolean("has"); }
    public static void setHasFruit(Player p, boolean v) { tag(p).putBoolean("has", v); }

    public static int level(Player p) { return Math.max(1, tag(p).getInt("lv")); }
    public static int exp(Player p) { return tag(p).getInt("exp"); }
    public static long beli(Player p) { return tag(p).getLong("beli"); }
    public static void addBeli(Player p, long amount) {
        tag(p).putLong("beli", Math.max(0L, beli(p) + amount));
    }

    public static int expNeeded(int level) { return 100 + 50 * (Math.max(1, level) - 1); }
    public static float maxEnergy(int level) { return 100f + 4f * (level - 1); }

    /** @return number of levels gained */
    public static int addExp(Player p, int amount) {
        CompoundTag t = tag(p);
        int lv = level(p);
        int exp = t.getInt("exp") + amount;
        int ups = 0;
        while (lv < MAX_LEVEL && exp >= expNeeded(lv)) {
            exp -= expNeeded(lv);
            lv++;
            ups++;
        }
        if (lv >= MAX_LEVEL) exp = Math.min(exp, expNeeded(lv) - 1);
        t.putInt("lv", lv);
        t.putInt("exp", exp);
        return ups;
    }

    // ---- energy (regenerates lazily from a timestamp, no tick event needed) ----
    public static float energy(Player p) {
        CompoundTag t = tag(p);
        float max = maxEnergy(level(p));
        if (!t.contains("en")) return max;
        long now = p.level().getGameTime();
        float e = t.getFloat("en") + Math.max(0L, now - t.getLong("enT")) * REGEN_PER_TICK;
        return Mth.clamp(e, 0f, max);
    }

    public static void setEnergy(Player p, float value) {
        CompoundTag t = tag(p);
        t.putFloat("en", Mth.clamp(value, 0f, maxEnergy(level(p))));
        t.putLong("enT", p.level().getGameTime());
    }

    // ---- cooldowns ----
    public static long cooldownEnd(Player p, int skill) { return tag(p).getLong("cd" + skill); }
    public static void setCooldownEnd(Player p, int skill, long gameTime) { tag(p).putLong("cd" + skill, gameTime); }

    public static void copy(Player from, Player to) {
        CompoundTag old = from.getPersistentData();
        if (old.contains(KEY, Tag.TAG_COMPOUND)) {
            to.getPersistentData().put(KEY, old.getCompound(KEY).copy());
        }
    }

    /** Extra max HP per level (+1 vanilla HP = +5 shown HP per level, capped). */
    public static void applyBonuses(ServerPlayer p) {
        AttributeInstance attr = p.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        ResourceLocation id = LightFruitMod.id("level_health");
        attr.removeModifier(id);
        double bonus = Math.min(80, level(p) - 1);
        if (bonus > 0) {
            attr.addTransientModifier(new AttributeModifier(id, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
