package com.lightfruit.network;

import com.lightfruit.data.ClientData;
import com.lightfruit.data.PlayerData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Server -> Client: full stat snapshot. */
public class SyncPacket {
    private final boolean has;
    private final int level;
    private final int exp;
    private final long beli;
    private final float energy;
    private final float maxEnergy;

    public SyncPacket(boolean has, int level, int exp, long beli, float energy, float maxEnergy) {
        this.has = has;
        this.level = level;
        this.exp = exp;
        this.beli = beli;
        this.energy = energy;
        this.maxEnergy = maxEnergy;
    }

    public static SyncPacket of(ServerPlayer p) {
        int lv = PlayerData.level(p);
        return new SyncPacket(PlayerData.hasFruit(p), lv, PlayerData.exp(p), PlayerData.beli(p),
                PlayerData.energy(p), PlayerData.maxEnergy(lv));
    }

    public static void encode(SyncPacket m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.has);
        buf.writeInt(m.level);
        buf.writeInt(m.exp);
        buf.writeLong(m.beli);
        buf.writeFloat(m.energy);
        buf.writeFloat(m.maxEnergy);
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        return new SyncPacket(buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readLong(),
                buf.readFloat(), buf.readFloat());
    }

    public static void handle(SyncPacket m, CustomPayloadEvent.Context ctx) {
        ClientData.update(m.has, m.level, m.exp, m.beli, m.energy, m.maxEnergy);
    }
}
