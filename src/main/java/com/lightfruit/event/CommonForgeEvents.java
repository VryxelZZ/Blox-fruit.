package com.lightfruit.event;

import com.lightfruit.LightFruitMod;
import com.lightfruit.data.PlayerData;
import com.lightfruit.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Game-bus (gameplay) events shared by client and server. */
@Mod.EventBusSubscriber(modid = LightFruitMod.MODID)
public final class CommonForgeEvents {
    private CommonForgeEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            PlayerData.applyBonuses(sp);
            ModNetwork.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        PlayerData.copy(e.getOriginal(), e.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            PlayerData.applyBonuses(sp);
            PlayerData.setEnergy(sp, PlayerData.maxEnergy(PlayerData.level(sp)));
            ModNetwork.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            ModNetwork.sync(sp);
        }
    }

    /** Killing mobs gives EXP and Beli. */
    @SubscribeEvent
    public static void onKill(LivingDeathEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim instanceof Player || victim.level().isClientSide) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer sp)) return;

        float maxHp = victim.getMaxHealth();
        int exp = Math.max(4, (int) (maxHp * (victim instanceof Enemy ? 2.5f : 1.0f)));
        long beli = Math.max(5L, (long) (maxHp * 4) + sp.getRandom().nextInt(25));

        PlayerData.addBeli(sp, beli);
        int ups = PlayerData.addExp(sp, exp);
        if (ups > 0) {
            PlayerData.applyBonuses(sp);
            sp.setHealth(sp.getMaxHealth());
            PlayerData.setEnergy(sp, PlayerData.maxEnergy(PlayerData.level(sp)));
            sp.displayClientMessage(Component.translatable("msg.lightfruit.levelup", PlayerData.level(sp)), true);
        }
        ModNetwork.sync(sp);
    }
}
