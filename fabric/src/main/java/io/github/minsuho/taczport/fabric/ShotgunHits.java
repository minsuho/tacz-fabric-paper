package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.ShotgunPellets;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

final class ShotgunHits {
    private ShotgunHits() {
    }

    static void fire(ServerPlayer shooter, ShotgunPellets profile, FireMode mode, boolean aiming, Vec3 eye, Vec3 look) {
        var level = shooter.level();
        DoubleSupplier random = ThreadLocalRandom.current()::nextDouble;
        var spread = profile.spread(mode, aiming, shooter.getPose() == Pose.SWIMMING && !shooter.isInWater(),
                shooter.isCrouching(), shooter.getDeltaMovement().horizontalDistanceSqr() > .05 * .05);
        var border = level.getWorldBorder();
        var chunks = level.getChunkSource();
        var source = level.damageSources().source(DamageTypes.THROWN, shooter);

        // One synchronous pass for an approved shell. Nothing is queued or carried into another session.
        for (int i = 0; i < profile.count && shooter.isAlive() && shooter.level() == level; i++) {
            var direction = look.add(ShotgunPellets.jitter(spread, random),
                    ShotgunPellets.jitter(spread, random), ShotgunPellets.jitter(spread, random)).normalize();
            double limit = ShotgunPellets.traceLimit(eye.x, eye.z, direction.x, direction.z,
                    border.getMinX(), border.getMinZ(), border.getMaxX(), border.getMaxZ(), chunks::hasChunk);
            if (limit <= 0) {
                continue;
            }

            var block = level.clip(new ClipContext(eye, eye.add(direction.scale(limit)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
            var stop = block.getLocation();
            var entity = ProjectileUtil.getEntityHitResult(shooter, eye, stop, new AABB(eye, stop).inflate(1),
                    target -> target instanceof LivingEntity && !(target instanceof Player)
                            && target.isAlive() && target.isPickable(), eye.distanceToSqr(stop));
            if (entity != null) {
                var target = (LivingEntity) entity.getEntity();
                stop = entity.getLocation();
                // Cooldown is separate from invulnerability time in 26.4. A denied hit must retain it.
                int cooldown = target.damageCooldownTime;
                target.damageCooldownTime = 0;
                try {
                    GunHits.damage(level, shooter, target, source, profile.damagePerPellet(eye.distanceTo(stop), mode), eye, stop);
                } finally {
                    if (target.damageCooldownTime == 0) {
                        target.damageCooldownTime = cooldown;
                    }
                }
            } else if (block.getType() == HitResult.Type.MISS) {
                continue;
            }
            level.sendParticles(ParticleTypes.CRIT, stop.x, stop.y, stop.z, 1, .035, .035, .035, .01);
        }
    }
}
