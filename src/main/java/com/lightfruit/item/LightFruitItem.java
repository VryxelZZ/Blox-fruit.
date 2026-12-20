package com.lightfruit.item;

import com.lightfruit.data.ClientData;
import com.lightfruit.data.PlayerData;
import com.lightfruit.network.ModNetwork;
import com.lightfruit.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LightFruitItem extends Item {
    public LightFruitItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        boolean already = level.isClientSide ? ClientData.has : PlayerData.hasFruit(player);
        if (already) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("msg.lightfruit.already"), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer sp) {
            PlayerData.setHasFruit(sp, true);
            PlayerData.setEnergy(sp, PlayerData.maxEnergy(PlayerData.level(sp)));
            PlayerData.applyBonuses(sp);

            ServerLevel sl = (ServerLevel) level;
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), ModSounds.AWAKEN.get(),
                    SoundSource.PLAYERS, 1.0f, 1.0f);
            sl.sendParticles(ParticleTypes.FLASH, sp.getX(), sp.getY() + 1.0, sp.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 60, 0.6, 0.9, 0.6, 0.12);
            sp.displayClientMessage(Component.translatable("msg.lightfruit.awakened"), true);

            // Server -> Client immediately: unlocks skills + HUD state
            ModNetwork.sync(sp);
        }
        return result;
    }
}
