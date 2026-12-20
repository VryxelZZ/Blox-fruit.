package com.lightfruit.ability;

import com.lightfruit.data.PlayerData;
import com.lightfruit.entity.LightEmitter;
import com.lightfruit.network.ModNetwork;
import com.lightfruit.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** All server-side logic of the five Light Fruit skills. Skill ids: 0=Z 1=X 2=C 3=V 4=F. */
public final class LightAbilities {
    public static final DustParticleOptions GOLD_DUST = new DustParticleOptions(new Vector3f(1.0f, 0.88f, 0.30f), 1.5f);
    public static final DustParticleOptions WHITE_DUST = new DustParticleOptions(new Vector3f(1.0f, 1.0f, 0.92f), 1.2f);

    public static final float[] COST = {15f, 30f, 20f, 50f, 25f};
    public static final int[] COOLDOWN = {40, 100, 80, 200, 120};

    private LightAbilities() {}

    // ------------------------------------------------------------------ dispatch
    public static void cast(ServerPlayer p, int skill) {
        if (skill < 0 || skill > 4 || !p.isAlive() || p.isSpectator()) return;
        if (!PlayerData.hasFruit(p)) {
            msg(p, Component.translatable("msg.lightfruit.no_fruit"));
            return;
        }
        long now = p.level().getGameTime();
        long end = PlayerData.cooldownEnd(p, skill);
        if (now < end) {
            msg(p, Component.translatable("msg.lightfruit.cooldown",
                    String.format(Locale.US, "%.1f", (end - now) / 20f)));
            return;
        }
        float energy = PlayerData.energy(p);
        if (energy < COST[skill]) {
            msg(p, Component.translatable("msg.lightfruit.no_energy", String.valueOf((int) COST[skill])));
            return;
        }
        PlayerData.setEnergy(p, energy - COST[skill]);
        PlayerData.setCooldownEnd(p, skill, now + COOLDOWN[skill]);

        ServerLevel sl = (ServerLevel) p.level();
        switch (skill) {
            case 0 -> lightBeam(sl, p);
            case 1 -> barrage(sl, p);
            case 2 -> reflectionKick(sl, p);
            case 3 -> skyBeamBarrage(sl, p);
            default -> lightFlight(sl, p);
        }
        p.swing(InteractionHand.MAIN_HAND, true);
        ModNetwork.sync(p);
    }

    private static void msg(ServerPlayer p, Component c) {
        p.displayClientMessage(c, true);
    }

    // ------------------------------------------------------------------ [Z] Light Beam
    private static void lightBeam(ServerLevel sl, ServerPlayer p) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        double range = 42;
        BlockHitResult block = sl.clip(new ClipContext(eye, eye.add(look.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double len = block.getType() == HitResult.Type.MISS ? range : eye.distanceTo(block.getLocation());
        Vec3 origin = eye.add(look.scale(0.8)).add(0, -0.2, 0);
        Vec3 end = eye.add(look.scale(len));

        sound(sl, p.position(), ModSounds.BEAM.get(), 1.2f, 1.0f);
        sl.sendParticles(ParticleTypes.FLASH, origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);

        Set<LivingEntity> hit = new HashSet<>();
        int i = 0;
        for (double d = 0; d <= len; d += 0.35, i++) {
            Vec3 pt = origin.add(look.scale(d));
            sl.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 1, 0.02, 0.02, 0.02, 0.0);
            sl.sendParticles(GOLD_DUST, pt.x, pt.y, pt.z, 2, 0.10, 0.10, 0.10, 0.0);
            if (i % 3 == 0) {
                sl.sendParticles(WHITE_DUST, pt.x, pt.y, pt.z, 1, 0.04, 0.04, 0.04, 0.0);
            }
            if (i % 2 == 0) {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(pt, pt).inflate(0.7),
                        t -> t != p && t.isAlive())) {
                    hit.add(e);
                }
            }
        }
        for (LivingEntity e : hit) {
            hurtLight(sl, p, e, 9f);
            push(e, p.position(), 0.7);
        }
        explode(sl, end, p, 3.2, 6f, 1.0, new HashSet<Entity>(hit), true);
    }

    // ------------------------------------------------------------------ [X] Barrage of Light
    private static void barrage(ServerLevel sl, ServerPlayer p) {
        sl.addFreshEntity(new LightEmitter(sl, p, LightEmitter.MODE_BARRAGE, Vec3.ZERO));
        sl.sendParticles(ParticleTypes.FLASH, p.getX(), p.getEyeY(), p.getZ(), 1, 0, 0, 0, 0);
    }

    // ------------------------------------------------------------------ [C] Light Ray / Reflection Kick
    private static void reflectionKick(ServerLevel sl, ServerPlayer p) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        double range = 30;
        Vec3 farEnd = eye.add(look.scale(range));
        BlockHitResult block = sl.clip(new ClipContext(eye, farEnd,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 limit = block.getType() == HitResult.Type.MISS ? farEnd : block.getLocation();
        EntityHitResult found = ProjectileUtil.getEntityHitResult(sl, p, eye, limit,
                p.getBoundingBox().expandTowards(look.scale(range)).inflate(2.0),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != p);
        LivingEntity target = found != null && found.getEntity() instanceof LivingEntity le ? le : null;

        Vec3 from = p.position();
        Vec3 dir;
        double maxDist;
        if (target != null) {
            Vec3 toTarget = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eye);
            dir = toTarget.normalize();
            maxDist = Math.max(0, toTarget.length() - 1.6);
        } else {
            dir = look;
            maxDist = Math.min(14.0, eye.distanceTo(limit) - 1.0);
        }
        double dist = Math.max(0, maxDist);
        Vec3 dest = from;
        for (; dist > 0.9; dist -= 1.0) {
            Vec3 cand = from.add(dir.scale(dist));
            if (sl.noCollision(p, p.getBoundingBox().move(cand.subtract(from)))) {
                dest = cand;
                break;
            }
        }

        sound(sl, from, ModSounds.DASH.get(), 1.2f, 1.0f);
        int i = 0;
        double total = from.distanceTo(dest);
        for (double d = 0; d <= total; d += 0.4, i++) {
            Vec3 pt = from.add(dir.scale(d)).add(0, 1.0, 0);
            sl.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 2, 0.12, 0.35, 0.12, 0.01);
            sl.sendParticles(GOLD_DUST, pt.x, pt.y, pt.z, 3, 0.2, 0.4, 0.2, 0.0);
        }
        p.connection.teleport(dest.x, dest.y, dest.z, p.getYRot(), p.getXRot());
        p.fallDistance = 0;
        sl.sendParticles(ParticleTypes.FLASH, dest.x, dest.y + 1.0, dest.z, 1, 0, 0, 0, 0);

        if (target != null) {
            hurtLight(sl, p, target, 11f);
            Vec3 kick = target.position().subtract(dest);
            kick = new Vec3(kick.x, 0, kick.z);
            kick = kick.lengthSqr() < 1.0E-4 ? new Vec3(dir.x, 0, dir.z) : kick;
            kick = kick.normalize().scale(1.9);
            target.setDeltaMovement(target.getDeltaMovement().add(kick.x, 0.5, kick.z));
            target.hurtMarked = true;
            explode(sl, target.position().add(0, target.getBbHeight() * 0.5, 0), p, 2.2, 4f, 0.6,
                    Set.<Entity>of(target), true);
        }
    }

    // ------------------------------------------------------------------ [V] Sky Beam Barrage
    private static void skyBeamBarrage(ServerLevel sl, ServerPlayer p) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        double range = 34;
        BlockHitResult block = sl.clip(new ClipContext(eye, eye.add(look.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 target = block.getType() == HitResult.Type.MISS ? eye.add(look.scale(range)) : block.getLocation();
        double y = groundY(sl, target.x, target.z, target.y);
        sl.addFreshEntity(new LightEmitter(sl, p, LightEmitter.MODE_SKY, new Vec3(target.x, y, target.z)));
    }

    // ------------------------------------------------------------------ [F] Light Flight
    private static void lightFlight(ServerLevel sl, ServerPlayer p) {
        sl.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0, 0, 0, 0);
        sl.addFreshEntity(new LightEmitter(sl, p, LightEmitter.MODE_FLIGHT, Vec3.ZERO));
    }

    // ------------------------------------------------------------------ helpers
    public static void sound(Level level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Burst of light with area damage and knockback. */
    public static void explode(ServerLevel sl, Vec3 pos, Entity owner, double radius, float damage,
                               double knock, Set<Entity> exclude, boolean loud) {
        sl.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        sl.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, (int) (14 + radius * 8), radius * 0.25,
                radius * 0.25, radius * 0.25, 0.12);
        sl.sendParticles(GOLD_DUST, pos.x, pos.y, pos.z, (int) (10 + radius * 6), radius * 0.35,
                radius * 0.35, radius * 0.35, 0.0);
        sl.sendParticles(WHITE_DUST, pos.x, pos.y, pos.z, (int) (6 + radius * 4), radius * 0.3,
                radius * 0.3, radius * 0.3, 0.0);
        if (loud) {
            sound(sl, pos, ModSounds.IMPACT.get(), 1.0f, 0.95f + sl.random.nextFloat() * 0.2f);
        }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(radius),
                t -> t != owner && t.isAlive() && (exclude == null || !exclude.contains(t)))) {
            hurtLight(sl, owner, e, damage);
            push(e, pos, knock);
        }
    }

    public static void hurtLight(ServerLevel sl, Entity owner, LivingEntity target, float damage) {
        float dmg = target.getType().is(EntityTypeTags.UNDEAD) ? damage * 1.5f : damage;
        target.hurt(sl.damageSources().indirectMagic(owner, owner), dmg);
    }

    public static void push(LivingEntity target, Vec3 from, double strength) {
        Vec3 d = target.position().subtract(from);
        d = new Vec3(d.x, 0, d.z);
        if (d.lengthSqr() < 1.0E-4) d = new Vec3(0.0, 0.0, 0.1);
        d = d.normalize().scale(strength);
        target.setDeltaMovement(target.getDeltaMovement().add(d.x, 0.35, d.z));
        target.hurtMarked = true;
    }

    /** Finds the walkable ground Y near a point (searches down from a few blocks above). */
    public static double groundY(ServerLevel sl, double x, double z, double y) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos((int) Math.floor(x), (int) Math.floor(y) + 4,
                (int) Math.floor(z));
        for (int i = 0; i < 14; i++) {
            if (sl.getBlockState(m).isAir() && !sl.getBlockState(m.below()).isAir()) {
                return m.getY();
            }
            m.move(0, -1, 0);
        }
        return y;
    }
}
