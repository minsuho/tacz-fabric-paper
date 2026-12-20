package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.LauncherBallistics;
import io.github.minsuho.taczport.gun.LauncherBallistics.Point;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;

final class LauncherShots implements Listener {
    private final ArrayDeque<Flight> active = new ArrayDeque<>();
    private final GunHits gunHits;
    private Blast blast;

    LauncherShots(JavaPlugin plugin, GunHits gunHits) {
        this.gunHits = gunHits;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    void launch(Player owner, LauncherBallistics profile) {
        var eye = owner.getEyeLocation();
        var speed = eye.getDirection().multiply(profile.speed).add(owner.getVelocity());
        active.addLast(new Flight(owner, eye.getWorld(), profile, point(eye), point(speed)));
    }

    void cancel(Player player) {
        for (var flight : active) {
            if (flight.owner == player) {
                flight.cancelled = true;
            }
        }
    }

    void tick() {
        // Only live projectiles move and raycast, including the blocks between tick positions.
        for (int remaining = active.size(); remaining > 0; remaining--) {
            var flight = active.removeFirst();
            if (advance(flight)) {
                active.addLast(flight);
            }
        }
    }

    private boolean advance(Flight flight) {
        var world = flight.world;
        var owner = flight.owner;
        if (flight.cancelled || !owner.isOnline() || owner.isDead() || owner.getWorld() != world) {
            return false;
        }
        var end = flight.position.add(flight.velocity);
        if (end.y() < world.getMinHeight() || end.y() >= world.getMaxHeight()
                || !safeArea(world, flight.position, end, 1)) {
            return false;
        }
        var start = location(world, flight.position);
        double length = vector(flight.velocity).length();
        var hit = length > 0.00001 ? world.rayTrace(start, vector(flight.velocity), length,
                FluidCollisionMode.NEVER, true, 0,
                target -> target instanceof LivingEntity && target != owner && canHit(owner, target)) : null;
        if (hit != null) {
            impact(flight, hit);
            return false;
        }

        var pos = location(world, end);
        world.spawnParticle(flight.profile.breaksBlocks ? Particle.CAMPFIRE_COSY_SMOKE : Particle.SMOKE,
                pos, 1, 0, 0, 0, 0);
        flight.position = end;
        flight.velocity = flight.profile.nextVelocity(flight.velocity, pos.getBlock().getType() == Material.WATER);
        // Both fixed profiles expire before their airburst timer.
        return ++flight.age < flight.profile.life - 1;
    }

    private void impact(Flight flight, RayTraceResult hit) {
        var world = flight.world;
        var at = hit.getHitPosition().toLocation(world);
        var center = point(at);
        if (!safeArea(world, center, center, flight.profile.radius * 2 + 2)) {
            return;
        }

        // An impact-only projectile supplies Bukkit events/attribution. It is never ticked or saved.
        Snowball source = world.spawn(at, Snowball.class, projectile -> {
            projectile.setShooter(flight.owner);
            projectile.setPersistent(false);
        });
        LivingEntity direct = hit.getHitEntity() instanceof LivingEntity living ? living : null;
        boolean confirmed = false;
        try {
            if (!source.isValid() || !sameWorld(flight)) {
                return;
            }
            var event = new ProjectileHitEvent(source, hit.getHitEntity(), hit.getHitBlock(), hit.getHitBlockFace());
            flight.owner.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled() || !sameWorld(flight)) {
                return;
            }
            boolean hitApplied = false;
            if (direct != null && canHit(flight.owner, direct)) {
                double health = direct.getHealth() + direct.getAbsorptionAmount();
                confirmed = gunHits.damageConfirmed(flight.owner, direct, flight.profile.directDamage,
                        DamageSource.builder(DamageType.THROWN).withDirectEntity(source).withCausingEntity(flight.owner).build());
                hitApplied = direct.getHealth() + direct.getAbsorptionAmount() < health;
            }

            var prime = new ExplosionPrimeEvent(source, flight.profile.radius, false);
            flight.owner.getServer().getPluginManager().callEvent(prime);
            float radius = Math.min(flight.profile.radius, prime.getRadius());
            if (prime.isCancelled() || !Float.isFinite(radius) || radius <= 0 || !sameWorld(flight)) {
                return;
            }

            int immunity = hitApplied && !direct.isDead() ? direct.getNoDamageTicks() : 0;
            if (immunity != 0) {
                direct.setNoDamageTicks(0);
            }
            var previous = blast;
            blast = new Blast(source, flight.owner, flight.profile, at, radius);
            try {
                world.createExplosion(source, at, radius, false,
                        flight.profile.breaksBlocks && Boolean.TRUE.equals(world.getGameRuleValue(GameRule.MOB_GRIEFING)));
            } finally {
                blast = previous;
                if (immunity != 0 && direct.getNoDamageTicks() == 0) {
                    direct.setNoDamageTicks(immunity);
                }
            }
        } finally {
            source.remove();
            // Forge resolves the direct target's fate after the explosion. Blast-only targets have no marker.
            if (confirmed) {
                gunHits.send(flight.owner, direct, false);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void applyBlastDamage(EntityDamageByEntityEvent event) {
        var current = blast;
        if (current == null || !current.source.equals(event.getDamageSource().getDirectEntity())
                || event.getCause() != org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            return;
        }
        var target = event.getEntity();
        if (!canHit(current.owner, target)) {
            event.setCancelled(true);
            return;
        }

        var origin = point(current.center);
        float damage;
        if (target instanceof LivingEntity) {
            var box = target.getBoundingBox();
            damage = current.profile.blastAmount(origin, point(box.getMin()), point(box.getMax()), current.radius,
                    p -> clear(current.center, p));
        } else {
            damage = (float) Math.max(0, 1 - Math.sqrt(origin.distanceSquared(point(target.getLocation()))) / current.radius)
                    * current.profile.blastDamage;
        }
        if (damage > 0) {
            event.setDamage(damage);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void protectSpawn(EntityExplodeEvent event) {
        var current = blast;
        if (current == null || !event.getEntity().equals(current.source) || current.owner.isOp()) {
            return;
        }
        var server = current.owner.getServer();
        int protection = server.getSpawnRadius();
        var world = event.getLocation().getWorld();
        if (protection > 0 && world.equals(server.getWorlds().getFirst()) && !server.getOperators().isEmpty()) {
            var spawn = world.getSpawnLocation();
            event.blockList().removeIf(block -> Math.abs(block.getX() - spawn.getBlockX()) <= protection
                    && Math.abs(block.getZ() - spawn.getBlockZ()) <= protection);
        }
    }

    private static boolean clear(Location from, Point to) {
        var delta = vector(to).subtract(from.toVector());
        double length = delta.length();
        return length < 0.00001 || from.getWorld().rayTraceBlocks(from, delta, length, FluidCollisionMode.NEVER, true) == null;
    }

    private static boolean canHit(Player owner, Entity target) {
        return !(target instanceof Player viewer) || viewer == owner
                || (owner.getWorld().getPVP() && owner.canSee(viewer));
    }

    private static boolean sameWorld(Flight flight) {
        return flight.owner.isOnline() && !flight.owner.isDead() && flight.owner.getWorld() == flight.world;
    }

    private static boolean safeArea(World world, Point first, Point second, double margin) {
        var low = new Location(world, Math.min(first.x(), second.x()) - margin, first.y(), Math.min(first.z(), second.z()) - margin);
        var high = new Location(world, Math.max(first.x(), second.x()) + margin, first.y(), Math.max(first.z(), second.z()) + margin);
        if (!world.getWorldBorder().isInside(low) || !world.getWorldBorder().isInside(high)) {
            return false;
        }
        for (int x = low.getBlockX() >> 4; x <= high.getBlockX() >> 4; x++) {
            for (int z = low.getBlockZ() >> 4; z <= high.getBlockZ() >> 4; z++) {
                if (!world.isChunkLoaded(x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static Point point(Vector v) {
        return new Point(v.getX(), v.getY(), v.getZ());
    }

    private static Point point(Location v) {
        return new Point(v.getX(), v.getY(), v.getZ());
    }

    private static Vector vector(Point p) {
        return new Vector(p.x(), p.y(), p.z());
    }

    private static Location location(World world, Point p) {
        return new Location(world, p.x(), p.y(), p.z());
    }

    private static final class Flight {
        final Player owner;
        final World world;
        final LauncherBallistics profile;
        Point position;
        Point velocity;
        int age;
        boolean cancelled;

        Flight(Player owner, World world, LauncherBallistics profile, Point position, Point velocity) {
            this.owner = owner;
            this.world = world;
            this.profile = profile;
            this.position = position;
            this.velocity = velocity;
        }
    }

    private record Blast(Snowball source, Player owner, LauncherBallistics profile, Location center, float radius) {
    }
}
