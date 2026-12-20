package com.lightfruit.entity;

import com.lightfruit.ability.LightAbilities;
import com.lightfruit.registry.ModEntities;
import com.lightfruit.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Invisible server-driven "script" entity. It lets timed skills run without any tick events:
 * mode 0 = Barrage of Light, mode 1 = Sky Beam Barrage, mode 2 = Light Flight.
 */
public class LightEmitter extends Entity {
    public static final int MODE_BARRAGE = 0;
    public static final int MODE_SKY = 1;
    public static final int MODE_FLIGHT = 2;

    private int mode;
    private UUID ownerId;
    private Vec3 target = Vec3.ZERO;
    private int age;
    private int counter;
    private final Set<Integer> hitIds = new HashSet<>();

    public LightEmitter(EntityType<? extends LightEmitter> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public LightEmitter(Level level, Player owner, int mode, Vec3 target) {
        this(ModEntities.LIGHT_EMITTER.get(), level);
        this.mode = mode;
        this.ownerId = owner.getUUID();
        this.target = target;
        this.setPos(owner.position());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (level().isClientSide) return;

        ServerLevel sl = (ServerLevel) level();
        Player owner = ownerId == null ? null : sl.getPlayerByUUID(ownerId);
        if (owner == null || !owner.isAlive()) {
            this.discard();
            return;
        }
        switch (mode) {
            case MODE_BARRAGE -> barrage(sl, owner);
            case MODE_SKY -> sky(sl, owner);
            default -> flight(sl, owner);
        }
    }

    private void barrage(ServerLevel sl, Player owner) {
        this.setPos(owner.position());
        if (age % 2 != 0) return;
        counter++;
        RandomSource r = sl.random;
        Vec3 look = owner.getLookAngle();
        Vec3 dir = look.add((r.nextDouble() - 0.5) * 0.16, (r.nextDouble() - 0.5) * 0.16,
                (r.nextDouble() - 0.5) * 0.16).normalize();
        Vec3 pos = owner.getEyePosition().add(look.scale(0.9)).add(
                (r.nextDouble() - 0.5) * 0.9, (r.nextDouble() - 0.5) * 0.6 - 0.25, (r.nextDouble() - 0.5) * 0.9);
        sl.addFreshEntity(new LightBolt(sl, owner, pos, dir.scale(2.0), 4.5f));
        sl.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 3, 0.1, 0.1, 0.1, 0.03);
        if (counter % 2 == 1) {
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(), ModSounds.BARRAGE.get(),
                    SoundSource.PLAYERS, 0.8f, 0.9f + r.nextFloat() * 0.4f);
        }
        if (counter % 4 == 1) {
            owner.swing(InteractionHand.MAIN_HAND, true);
        }
        if (counter >= 18) this.discard();
    }

    private void sky(ServerLevel sl, Player owner) {
        if (age == 1) {
            sl.playSound(null, target.x, target.y, target.z, ModSounds.SKY_CHARGE.get(),
                    SoundSource.PLAYERS, 1.4f, 1.0f);
            sl.sendParticles(ParticleTypes.FLASH, target.x, target.y + 1.0, target.z, 1, 0, 0, 0, 0);
        }
        if (age % 3 == 1 && counter < 22) {
            counter++;
            RandomSource r = sl.random;
            double x = target.x;
            double z = target.z;
            if (counter > 1) {
                x += (r.nextDouble() - 0.5) * 14.0;
                z += (r.nextDouble() - 0.5) * 14.0;
            }
            double y = LightAbilities.groundY(sl, x, z, target.y);
            sl.addFreshEntity(new LightPillar(sl, owner, x, y, z, 8f));
        }
        if (counter >= 22) this.discard();
    }

    private void flight(ServerLevel sl, Player owner) {
        if (age == 1) {
            sl.playSound(null, owner.getX(), owner.getY(), owner.getZ(), ModSounds.FLIGHT.get(),
                    SoundSource.PLAYERS, 1.2f, 1.0f);
        }
        if (age > 38 || (age > 4 && owner.horizontalCollision) || owner.isInWater()) {
            owner.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
            owner.fallDistance = 0;
            this.discard();
            return;
        }
        Vec3 look = owner.getLookAngle();
        owner.setDeltaMovement(look.scale(1.3));
        owner.hurtMarked = true;
        owner.fallDistance = 0;
        this.setPos(owner.position());

        sl.sendParticles(ParticleTypes.END_ROD, owner.getX(), owner.getY() + 1.0, owner.getZ(), 8, 0.3, 0.5, 0.3, 0.03);
        sl.sendParticles(LightAbilities.GOLD_DUST, owner.getX(), owner.getY() + 1.0, owner.getZ(), 6, 0.35, 0.55, 0.35, 0.0);
        sl.sendParticles(LightAbilities.WHITE_DUST, owner.getX(), owner.getY() + 0.5, owner.getZ(), 4, 0.25, 0.3, 0.25, 0.0);

        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(1.4),
                t -> t != owner && t.isAlive() && !hitIds.contains(t.getId()))) {
            hitIds.add(e.getId());
            LightAbilities.hurtLight(sl, owner, e, 6f);
            LightAbilities.push(e, owner.position(), 0.9);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // Skill scripts are short lived; never resume after a reload.
        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
