package com.lightfruit.network;

import com.lightfruit.LightFruitMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class ModNetwork {
    public static SimpleChannel CHANNEL;

    private ModNetwork() {}

    public static void init() {
        CHANNEL = ChannelBuilder
                .named(LightFruitMod.id("main"))
                .networkProtocolVersion(1)
                .simpleChannel();

        CHANNEL.messageBuilder(SyncPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPacket::encode)
                .decoder(SyncPacket::decode)
                .consumerMainThread(SyncPacket::handle)
                .add();

        CHANNEL.messageBuilder(SkillPacket.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SkillPacket::encode)
                .decoder(SkillPacket::decode)
                .consumerMainThread(SkillPacket::handle)
                .add();
    }

    /** Immediately push the player's full stats to their client. */
    public static void sync(ServerPlayer player) {
        CHANNEL.send(SyncPacket.of(player), PacketDistributor.PLAYER.with(player));
    }

    public static void sendSkill(int skill) {
        CHANNEL.send(new SkillPacket(skill), PacketDistributor.SERVER.noArg());
    }
}
