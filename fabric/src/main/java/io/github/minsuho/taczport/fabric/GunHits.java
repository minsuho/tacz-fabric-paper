package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.Headshot;
import io.github.minsuho.taczport.protocol.HitFeedback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

final class GunHits {
    private GunHits() {
    }

    static void damage(ServerLevel level, ServerPlayer shooter, Entity target, DamageSource source, float amount,
                          Vec3 start, Vec3 hit) {
        if (!(target instanceof LivingEntity living) || !living.isAlive()
                || !ServerPlayNetworking.canSend(shooter, PortPayloads.HitFeedbackPayload.TYPE)) {
            target.hurtServer(level, source, amount);
            return;
        }
        boolean headshot = hit != null && ServerPlayNetworking.canSend(shooter, PortPayloads.HitFeedbackPayload.HEADSHOT)
                && isHeadshot(living, start, hit);
        float health = living.getHealth();
        float absorption = living.getAbsorptionAmount();
        boolean applied = living.hurtServer(level, source, amount);
        if (applied && (living.getHealth() < health || living.getAbsorptionAmount() < absorption)) {
            send(level, shooter, living, headshot);
        }
    }

    static DirectDamage launcherDirect(ServerLevel level, ServerPlayer shooter, LivingEntity target, DamageSource source, float amount) {
        boolean track = target.isAlive() && ServerPlayNetworking.canSend(shooter, PortPayloads.HitFeedbackPayload.TYPE);
        float health = target.getHealth();
        float absorption = target.getAbsorptionAmount();
        boolean applied = target.hurtServer(level, source, amount);
        return new DirectDamage(applied, track && applied
                && (target.getHealth() < health || target.getAbsorptionAmount() < absorption));
    }

    static void send(ServerLevel level, ServerPlayer shooter, LivingEntity target, boolean headshot) {
        if (shooter.level() == level && !shooter.isRemoved()) {
            var feedback = target.getHealth() <= 0 ? HitFeedback.KILL : HitFeedback.HIT;
            var type = headshot ? PortPayloads.HitFeedbackPayload.HEADSHOT : PortPayloads.HitFeedbackPayload.TYPE;
            ServerPlayNetworking.send(shooter, new PortPayloads.HitFeedbackPayload(type, feedback));
        }
    }

    record DirectDamage(boolean applied, boolean confirmed) {
    }

    private static boolean isHeadshot(LivingEntity target, Vec3 start, Vec3 hit) {
        var type = target.getType();
        return (type == EntityTypes.ZOMBIE || type == EntityTypes.HUSK || type == EntityTypes.SKELETON)
                && target.getPose() == Pose.STANDING && !target.isBaby()
                && target.getPickRadius() == 0 && !target.getBoundingBox().contains(start)
                && Headshot.withinEyeBand(hit.y - target.getY(), target.getEyeHeight());
    }
}
