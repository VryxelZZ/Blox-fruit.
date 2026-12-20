package com.lightfruit.network;

import com.lightfruit.ability.LightAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Client -> Server: the player pressed a skill key (0=Z 1=X 2=C 3=V 4=F). */
public class SkillPacket {
    private final int skill;

    public SkillPacket(int skill) { this.skill = skill; }

    public static void encode(SkillPacket m, FriendlyByteBuf buf) { buf.writeByte(m.skill); }

    public static SkillPacket decode(FriendlyByteBuf buf) { return new SkillPacket(buf.readByte()); }

    public static void handle(SkillPacket m, CustomPayloadEvent.Context ctx) {
        ServerPlayer sender = ctx.getSender();
        if (sender != null) {
            LightAbilities.cast(sender, m.skill);
        }
    }
}
