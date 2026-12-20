package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.protocol.HitFeedback;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

final class GunHits implements Listener {
    private final JavaPlugin plugin;
    private Attempt active;

    GunHits(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, HitFeedback.CHANNEL);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    void damage(Player shooter, LivingEntity target, double amount, DamageSource source) {
        if (!shooter.getListeningPluginChannels().contains(HitFeedback.CHANNEL) || target.isDead()) {
            apply(shooter, target, amount, source);
            return;
        }
        var attempt = new Attempt(target, source == null ? shooter : source.getDirectEntity());
        var previous = active;
        active = attempt;
        double health = target.getHealth();
        double absorption = target.getAbsorptionAmount();
        try {
            apply(shooter, target, amount, source);
        } finally {
            active = previous;
        }
        if (attempt.event != null && !attempt.ambiguous && !attempt.event.isCancelled()
                && (target.getHealth() < health || target.getAbsorptionAmount() < absorption)
                && shooter.isOnline() && shooter.getWorld().equals(target.getWorld())) {
            var feedback = target.getHealth() <= 0 ? HitFeedback.KILL : HitFeedback.HIT;
            shooter.sendPluginMessage(plugin, HitFeedback.CHANNEL, feedback.encode());
        }
    }

    private static void apply(Player shooter, LivingEntity target, double amount, DamageSource source) {
        if (source == null) {
            target.damage(amount, shooter);
        } else {
            target.damage(amount, source);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void capture(EntityDamageByEntityEvent event) {
        var attempt = active;
        if (attempt != null && attempt.target.equals(event.getEntity())
                && attempt.direct.equals(event.getDamageSource().getDirectEntity())) {
            attempt.ambiguous = attempt.event != null;
            attempt.event = event;
        }
    }

    private static final class Attempt {
        final LivingEntity target;
        final Entity direct;
        EntityDamageByEntityEvent event;
        boolean ambiguous;

        Attempt(LivingEntity target, Entity direct) {
            this.target = target;
            this.direct = direct;
        }
    }
}
