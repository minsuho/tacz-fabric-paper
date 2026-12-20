package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.LauncherBallistics;
import io.github.minsuho.taczport.gun.LauncherBallistics.Point;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;

final class LauncherShots {
    private final ArrayDeque<Flight> active = new ArrayDeque<>();

    void launch(ServerPlayer owner, LauncherBallistics profile) {
        var velocity = owner.getLookAngle().scale(profile.speed).add(owner.getDeltaMovement());
        active.addLast(new Flight(owner, owner.level(), profile, owner.getEyePosition(), velocity));
    }

    void cancel(ServerPlayer player) {
        for (var flight : active) {
            if (flight.owner == player) {
                flight.cancelled = true;
            }
        }
    }

    void tick() {
        // Sweep live shots every tick. The loaded-area check precedes collision/particle work.
        for (int remaining = active.size(); remaining > 0; remaining--) {
            var flight = active.removeFirst();
            if (advance(flight)) {
                active.addLast(flight);
            }
        }
    }

    private static boolean advance(Flight flight) {
        var level = flight.level;
        var owner = flight.owner;
        if (flight.cancelled || owner.isRemoved() || !owner.isAlive() || owner.level() != level) {
            return false;
        }

        var start = flight.position;
        var end = start.add(flight.velocity);
        if (level.isOutsideBuildHeight(BlockPos.containing(end)) || !safeArea(level, start, end, 1)) {
            return false;
        }

        var block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        var stop = block.getLocation();
        var bounds = new AABB(start, stop).inflate(1);
        var hit = ProjectileUtil.getEntityHitResult(owner, start, stop, bounds,
                entity -> entity instanceof LivingEntity && entity.isAlive() && entity.isPickable() && canHit(owner, entity),
                start.distanceToSqr(stop));
        if (hit != null) {
            var target = (LivingEntity) hit.getEntity();
            impact(flight, hit.getLocation(), target);
            return false;
        }
        if (block.getType() == HitResult.Type.BLOCK) {
            if (level.mayInteract(owner, block.getBlockPos())) {
                impact(flight, stop, null);
            }
            return false;
        }

        level.sendParticles(flight.profile.breaksBlocks ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE,
                end.x, end.y, end.z, 1, 0, 0, 0, 0);
        flight.position = end;
        var next = flight.profile.nextVelocity(point(flight.velocity), level.getFluidState(BlockPos.containing(end)).is(FluidTags.WATER));
        flight.velocity = vector(next);
        // The airburst timeout of both launcher definitions exceeds their lifetimes.
        return ++flight.age < flight.profile.life - 1;
    }

    private static void impact(Flight flight, Vec3 center, LivingEntity direct) {
        var level = flight.level;
        var owner = flight.owner;
        var profile = flight.profile;
        if (!safeArea(level, center, center, profile.radius * 2 + 2)) {
            return;
        }

        var sources = level.damageSources();
        var directDamage = direct == null ? null
                : GunHits.launcherDirect(level, owner, direct, sources.source(DamageTypes.THROWN, owner), profile.directDamage);
        // 26.4 tracks hurt cooldown separately from Entity invulnerability time.
        int immunity = directDamage != null && directDamage.applied() && direct.isAlive() ? direct.damageCooldownTime : 0;
        if (immunity != 0) {
            direct.damageCooldownTime = 0;
        }

        try {
            var damage = new ExplosionDamageCalculator() {
                private final IdentityHashMap<Entity, Float> amounts = new IdentityHashMap<>();

                @Override
                public boolean shouldDamageEntity(Explosion explosion, Entity target) {
                    return canHit(owner, target) && amounts.computeIfAbsent(target, this::amount) > 0;
                }

                @Override
                public float getEntityDamageAmount(Explosion explosion, Entity target, float exposure) {
                    return amounts.computeIfAbsent(target, this::amount);
                }

                @Override
                public float getKnockbackMultiplier(Entity target) {
                    return canHit(owner, target) && amounts.computeIfAbsent(target, this::amount) > 0
                            ? super.getKnockbackMultiplier(target) : 0;
                }

                @Override
                public boolean shouldBlockExplode(Explosion explosion, BlockGetter blocks, BlockPos position,
                                                  BlockState state, float power) {
                    return level.mayInteract(owner, position) && super.shouldBlockExplode(explosion, blocks, position, state, power);
                }

                private float amount(Entity target) {
                    if (target instanceof LivingEntity) {
                        var box = target.getBoundingBox();
                        return profile.blastAmount(point(center),
                                new Point(box.minX, box.minY, box.minZ), new Point(box.maxX, box.maxY, box.maxZ), profile.radius,
                                p -> level.clip(new ClipContext(center, vector(p), ClipContext.Block.COLLIDER,
                                        ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS);
                    }
                    return (float) Math.max(0, 1 - target.position().distanceTo(center) / profile.radius) * profile.blastDamage;
                }
            };
            boolean destroy = profile.breaksBlocks && level.getGameRules().get(GameRules.MOB_GRIEFING);
            // Pass no direct entity so vanilla includes the shooter in the splash calculation.
            level.explode(null, sources.explosion(null, owner), damage, center, profile.radius, false,
                    destroy ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
        } finally {
            if (immunity != 0 && direct.damageCooldownTime == 0) {
                direct.damageCooldownTime = immunity;
            }
        }
        // Forge resolves the direct target's fate after the explosion. Blast-only targets have no marker.
        if (directDamage != null && directDamage.confirmed()) {
            GunHits.send(level, owner, direct, false);
        }
    }

    private static boolean canHit(ServerPlayer owner, Entity target) {
        return !(target instanceof ServerPlayer other) || owner == other
                || (owner.level().isPvpAllowed() && owner.canHarmPlayer(other) && !other.isSpectator());
    }

    private static boolean safeArea(ServerLevel level, Vec3 first, Vec3 second, double margin) {
        var low = BlockPos.containing(Math.min(first.x, second.x) - margin, first.y, Math.min(first.z, second.z) - margin);
        var high = BlockPos.containing(Math.max(first.x, second.x) + margin, first.y, Math.max(first.z, second.z) + margin);
        if (!level.getWorldBorder().isWithinBounds(low) || !level.getWorldBorder().isWithinBounds(high)) {
            return false;
        }
        var chunks = level.getChunkSource();
        for (int x = low.getX() >> 4; x <= high.getX() >> 4; x++) {
            for (int z = low.getZ() >> 4; z <= high.getZ() >> 4; z++) {
                if (!chunks.hasChunk(x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static Point point(Vec3 p) {
        return new Point(p.x, p.y, p.z);
    }

    private static Vec3 vector(Point p) {
        return new Vec3(p.x(), p.y(), p.z());
    }

    private static final class Flight {
        final ServerPlayer owner;
        final ServerLevel level;
        final LauncherBallistics profile;
        Vec3 position;
        Vec3 velocity;
        int age;
        boolean cancelled;

        Flight(ServerPlayer owner, ServerLevel level, LauncherBallistics profile, Vec3 position, Vec3 velocity) {
            this.owner = owner;
            this.level = level;
            this.profile = profile;
            this.position = position;
            this.velocity = velocity;
        }
    }
}
