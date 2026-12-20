package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.protocol.HitFeedback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

final class GunHits {
    private GunHits() {
    }

    static boolean damage(ServerLevel level, ServerPlayer shooter, Entity target, DamageSource source, float amount) {
        if (!(target instanceof LivingEntity living) || !living.isAlive()
                || !ServerPlayNetworking.canSend(shooter, PortPayloads.HitFeedbackPayload.TYPE)) {
            return target.hurtServer(level, source, amount);
        }
        float health = living.getHealth();
        float absorption = living.getAbsorptionAmount();
        boolean applied = living.hurtServer(level, source, amount);
        if (applied && (living.getHealth() < health || living.getAbsorptionAmount() < absorption)
                && shooter.level() == level && !shooter.isRemoved()) {
            var feedback = living.getHealth() <= 0 ? HitFeedback.KILL : HitFeedback.HIT;
            ServerPlayNetworking.send(shooter, new PortPayloads.HitFeedbackPayload(feedback));
        }
        return applied;
    }
}
