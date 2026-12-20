package com.lightfruit.data;

import net.minecraft.util.Mth;

/** Mirror of the server stats on the client. Updated by SyncPacket. Plain statics: safe to load on any side. */
public final class ClientData {
    public static boolean has = false;
    public static int level = 1;
    public static int exp = 0;
    public static long beli = 0;
    public static float energy = 100f;
    public static float maxEnergy = 100f;
    private static long syncNanos = System.nanoTime();

    private ClientData() {}

    public static void update(boolean has, int level, int exp, long beli, float energy, float maxEnergy) {
        ClientData.has = has;
        ClientData.level = level;
        ClientData.exp = exp;
        ClientData.beli = beli;
        ClientData.energy = energy;
        ClientData.maxEnergy = maxEnergy;
        syncNanos = System.nanoTime();
    }

    /** Energy including the regeneration since the last sync (same rate as the server). */
    public static float energyNow() {
        float ticks = (System.nanoTime() - syncNanos) / 50_000_000f;
        return Mth.clamp(energy + ticks * PlayerData.REGEN_PER_TICK, 0f, maxEnergy);
    }

    public static int expNeeded() { return PlayerData.expNeeded(level); }
}
