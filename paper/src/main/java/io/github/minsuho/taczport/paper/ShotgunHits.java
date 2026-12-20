package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.ShotgunPellets;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Particle;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

final class ShotgunHits {
    private ShotgunHits() {
    }

    static void fire(Player shooter, ShotgunPellets profile, FireMode mode, boolean aiming, GunHits gunHits) {
        var eye = shooter.getEyeLocation();
        var world = eye.getWorld();
        var look = eye.getDirection();
        var origin = eye.toVector();
        DoubleSupplier random = ThreadLocalRandom.current()::nextDouble;
        var movement = shooter.getVelocity();
        var spread = profile.spread(mode, aiming, shooter.isSwimming() && !shooter.isInWater(),
                shooter.isSneaking(), movement.getX() * movement.getX() + movement.getZ() * movement.getZ() > .05 * .05);
        var border = world.getWorldBorder();
        var center = border.getCenter();
        double half = border.getSize() / 2;
        Snowball projectile = null;
        DamageSource source = null;

        // One synchronous pass for an approved shell. Nothing is queued or carried into another session.
        try {
            for (int i = 0; i < profile.count && shooter.isOnline() && !shooter.isDead() && shooter.getWorld() == world; i++) {
                var direction = new Vector(look.getX() + ShotgunPellets.jitter(spread, random),
                        look.getY() + ShotgunPellets.jitter(spread, random),
                        look.getZ() + ShotgunPellets.jitter(spread, random)).normalize();
                double limit = ShotgunPellets.traceLimit(eye.getX(), eye.getZ(), direction.getX(), direction.getZ(),
                        center.getX() - half, center.getZ() - half, center.getX() + half, center.getZ() + half, world::isChunkLoaded);
                if (limit <= 0) {
                    continue;
                }

                var hit = world.rayTrace(eye, direction, limit, FluidCollisionMode.NEVER, true, 0,
                        entity -> entity instanceof LivingEntity living && !living.isDead() && !shooter.equals(living)
                                && (!(living instanceof Player player) || (world.getPVP() && shooter.canSee(player))));
                if (hit == null) {
                    continue;
                }
                var at = hit.getHitPosition();
                if (hit.getHitEntity() instanceof LivingEntity target) {
                    if (projectile == null) {
                        // Bukkit's native damage dispatch identifies projectiles from the direct entity.
                        projectile = world.spawn(eye, Snowball.class, marker -> {
                            marker.setShooter(shooter);
                            marker.setPersistent(false);
                        });
                        if (!projectile.isValid() || !shooter.isOnline() || shooter.getWorld() != world) {
                            return;
                        }
                        source = DamageSource.builder(DamageType.THROWN).withCausingEntity(shooter)
                                .withDirectEntity(projectile).build();
                    }
                    // Forge lets each pellet enter the ordinary damage pipeline. A denied hit keeps the previous cooldown.
                    int cooldown = target.getNoDamageTicks();
                    target.setNoDamageTicks(0);
                    try {
                        gunHits.damage(shooter, target, profile.damagePerPellet(at.distance(origin), mode), source, eye, at);
                    } finally {
                        if (target.getNoDamageTicks() == 0) {
                            target.setNoDamageTicks(cooldown);
                        }
                    }
                }
                world.spawnParticle(Particle.CRIT, at.toLocation(world), 1, .035, .035, .035, .01);
            }
        } finally {
            if (projectile != null) {
                projectile.remove();
            }
        }
    }
}
