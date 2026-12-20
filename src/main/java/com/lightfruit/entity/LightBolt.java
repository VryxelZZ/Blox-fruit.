package com.lightfruit.entity;

import com.lightfruit.ability.LightAbilities;
import com.lightfruit.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A fast, gravity-free ball of light fired by [X] Barrage of Light. */
public class LightBolt extends Entity {
    private UUID ownerId;
    private float damage = 4.5f;
    public int age;

    public LightBolt(EntityType<? extends LightBolt> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public LightBolt(Level level, Entity owner, Vec3 pos, Vec3 velocity, float damage) {
        this(ModEntities.LIGHT_BOLT.get(), level);
        this.setPos(pos);
        this.setDeltaMovement(velocity);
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
        Vec3 start = this.position();
        Vec3 vel = this.getDeltaMovement();
        Vec3 end = start.add(vel);

        if (!level().isClientSide) {
            ServerLevel sl = (ServerLevel) level();
            if (age > 28) {
                this.discard();
                return;
            }
            BlockHitResult block = sl.clip(new ClipContext(start, end,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 limit = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(sl, this, start, limit,
                    this.getBoundingBox().expandTowards(vel).inflate(1.0),
                    e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator()
                            && !e.getUUID().equals(ownerId));
            if (hit != null) {
                impact(sl, hit.getLocation());
                return;
            }
            if (block.getType() != HitResult.Type.MISS) {
                impact(sl, block.getLocation());
                return;
            }
            sl.sendParticles(ParticleTypes.END_ROD, start.x, start.y, start.z, 1, 0.02, 0.02, 0.02, 0.0);
            sl.sendParticles(LightAbilities.GOLD_DUST, start.x, start.y, start.z, 1, 0.05, 0.05, 0.05, 0.0);
        } else {
            level().addParticle(ParticleTypes.END_ROD, start.x, start.y, start.z, 0, 0, 0);
        }
        this.setPos(end);
    }

    private void impact(ServerLevel sl, Vec3 where) {
        Entity owner = ownerId == null ? null : sl.getPlayerByUUID(ownerId);
        LightAbilities.explode(sl, where, owner, 1.8, damage, 0.55, null, false);
        this.discard();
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
