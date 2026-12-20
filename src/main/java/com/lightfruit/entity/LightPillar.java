package com.lightfruit.entity;

import com.lightfruit.ability.LightAbilities;
import com.lightfruit.registry.ModEntities;
import com.lightfruit.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** A column of light from the sky: thin warning glow, then a bright strike. Used by [V] Sky Beam Barrage. */
public class LightPillar extends Entity {
    public static final int WARM = 12;
    public static final int LIFE = 26;
    public static final float HEIGHT = 48f;

    private UUID ownerId;
    private float damage = 8f;
    public int age;

    public LightPillar(EntityType<? extends LightPillar> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public LightPillar(Level level, Entity owner, double x, double y, double z, float damage) {
        this(ModEntities.LIGHT_PILLAR.get(), level);
        this.setPos(x, y, z);
        this.ownerId = owner.getUUID();
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (level().isClientSide) {
            if (age < WARM && age % 2 == 0) {
                double a = random.nextDouble() * Math.PI * 2;
                double r = 2.3 - 1.8 * ((double) age / WARM);
                level().addParticle(ParticleTypes.END_ROD, getX() + Math.cos(a) * r, getY() + 0.1,
                        getZ() + Math.sin(a) * r, 0, 0.08, 0);
            } else if (age == WARM) {
                for (int i = 0; i < 14; i++) {
                    level().addParticle(ParticleTypes.END_ROD, getX(), getY() + 0.2, getZ(),
                            (random.nextDouble() - 0.5) * 0.5, random.nextDouble() * 0.4,
                            (random.nextDouble() - 0.5) * 0.5);
                }
            }
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        if (age == WARM) {
            Entity owner = ownerId == null ? null : sl.getPlayerByUUID(ownerId);
            sl.playSound(null, getX(), getY(), getZ(), ModSounds.SKY_STRIKE.get(), SoundSource.PLAYERS, 1.1f,
                    0.9f + random.nextFloat() * 0.3f);
            LightAbilities.explode(sl, position().add(0, 0.5, 0), owner, 2.7, damage, 1.1, null, true);
            for (double y = 1; y < 40; y += 1.5) {
                sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + y, getZ(), 2, 0.35, 0.2, 0.35, 0.0);
            }
        }
        if (age > LIFE) {
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) ownerId = tag.getUUID("Owner");
        damage = tag.getFloat("Damage");
        age = tag.getInt("Age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId != null) tag.putUUID("Owner", ownerId);
        tag.putFloat("Damage", damage);
        tag.putInt("Age", age);
    }
}
