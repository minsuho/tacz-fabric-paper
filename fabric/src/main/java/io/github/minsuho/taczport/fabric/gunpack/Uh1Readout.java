package io.github.minsuho.taczport.fabric.gunpack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

final class Uh1Readout {
    private ClientLevel level;
    private long equipment;
    private int rounds = -1;
    private int waitTicks;
    private Uh1Display display;
    private String rangeText;
    private Uh1Display.Label ammo;
    private Uh1Display.Label range;

    void clear() {
        level = null;
        equipment = 0;
        rounds = -1;
        waitTicks = 0;
        display = null;
        rangeText = null;
        ammo = null;
        range = null;
    }

    void tick(Minecraft client, LocalPlayer player, long currentEquipment, int loadedRounds,
              float aim, Uh1Display display) {
        if (level != client.level || equipment != currentEquipment || this.display != display) {
            clear();
            level = client.level;
            equipment = currentEquipment;
            this.display = display;
        }
        if (!display.rangeOnly() && rounds != loadedRounds) {
            rounds = loadedRounds;
            ammo = Uh1Display.Label.of(client.font, Integer.toString(rounds));
        }
        // Sample only the local active scope, at the pack's two-tick cadence, outside the render path.
        if (aim < .9f) {
            waitTicks = 0;
            setRange(client, display.rangeOnly() ? "---m" : "--- m");
        } else if (waitTicks == 0 || --waitTicks == 0) {
            waitTicks = display.refreshTicks();
            String value = formatDistance(distance(level, player, display.maxDistance(), display.rangeOnly()), display.maxDistance());
            setRange(client, display.rangeOnly() ? value.replace(" ", "") : value);
        }
    }

    boolean matches(Level currentLevel, long currentEquipment, Uh1Display display) {
        return range != null && level == currentLevel && equipment == currentEquipment && this.display == display;
    }

    Uh1Display.Label ammo() {
        return ammo;
    }

    Uh1Display.Label range() {
        return range;
    }

    private void setRange(Minecraft client, String value) {
        if (!value.equals(rangeText)) {
            rangeText = value;
            range = Uh1Display.Label.of(client.font, value);
        }
    }

    static String formatDistance(double distance, int maxDistance) {
        if (!Double.isFinite(distance) || distance < 0 || distance > maxDistance) {
            return "--- m";
        }
        String value = Long.toString(Math.round(distance));
        return "0".repeat(Integer.toString(maxDistance).length() - value.length()) + value + " m";
    }

    private static double distance(ClientLevel level, LocalPlayer player, int maxDistance, boolean exactHitbox) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1f).scale(maxDistance));
        var context = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        Stop stop = stopAtBlockOrUnloaded(level, level::hasChunkAt, context);
        end = stop.point();
        double nearest = stop.hitBlock() ? start.distanceToSqr(end) : Double.POSITIVE_INFINITY;
        // Original TaCZ uses expanded entity boxes and chooses the closest eligible hit before the block.
        for (var target : level.getEntities(player, new AABB(start, end).inflate(.25, 8, .25),
                entity -> entity.isPickable() && !entity.isSpectator() && entity.isAlive()
                        && !entity.isPassengerOfSameVehicle(player) && level.hasChunkAt(entity.blockPosition()))) {
            var bounds = target.getBoundingBox();
            var hit = (exactHitbox ? bounds : bounds.inflate(.25, 8, .25)).clip(start, end).orElse(null);
            if (hit != null) {
                nearest = Math.min(nearest, start.distanceToSqr(hit));
            }
        }
        return Math.sqrt(nearest);
    }

    static Stop stopAtBlockOrUnloaded(BlockGetter blocks, Predicate<BlockPos> loaded, ClipContext context) {
        Vec3 start = context.getFrom();
        Vec3 end = context.getTo();
        return BlockGetter.traverseBlocks(start, end, context, (clip, pos) -> {
            if (!loaded.test(pos)) {
                return new Stop(new AABB(pos).clip(start, end).orElse(start), false);
            }
            var state = blocks.getBlockState(pos);
            var shape = clip.getBlockShape(state, blocks, pos);
            var hit = blocks.clipWithInteractionOverride(start, end, pos, shape, state);
            return hit == null ? null : new Stop(hit.getLocation(), true);
        }, clip -> new Stop(end, false));
    }

    record Stop(Vec3 point, boolean hitBlock) {}
}
