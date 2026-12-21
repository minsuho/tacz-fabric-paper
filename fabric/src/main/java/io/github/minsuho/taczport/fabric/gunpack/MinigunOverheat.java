package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.fabric.GlockClient;
import io.github.minsuho.taczport.fabric.GunModels;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.MinigunHeat;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class MinigunOverheat {
    record Audio(long spinDuration, long overheatDuration, int rpm, float minRpmScale, float maxRpmScale,
                 List<InspectAudio.Key> cues) {
        long shotInterval(MinigunHeat heat) {
            float ratio = heat.amount() / (float) MinigunHeat.MAX;
            int adjusted = (int) (rpm * (minRpmScale + ratio * (maxRpmScale - minRpmScale)));
            return 60_000L / Math.max(1, adjusted);
        }
    }

    private final LocalPlayer owner;
    private final UUID item;
    private final Snapshot equipment;
    private final int slot;
    private final Audio audio;
    private final MinigunSpin spin;
    private final List<SoundInstance> playing = new ArrayList<>();
    private InspectAudio.Track track;
    private long trackStarted;
    private boolean detached;
    private long pausedAt = MinigunSpin.INACTIVE;
    private long pausedNanos;

    private MinigunOverheat(LocalPlayer owner, UUID item, Snapshot equipment, int slot, Audio audio, long now) {
        this.owner = owner;
        this.item = item;
        this.equipment = equipment;
        this.slot = slot;
        this.audio = audio;
        spin = new MinigunSpin(now, audio.spinDuration(), audio.overheatDuration());
    }

    static MinigunOverheat accept(MinigunOverheat current, LocalPlayer player, Snapshot snapshot, Audio audio, long now) {
        var held = player.getMainHandItem();
        var item = snapshot.equipped() && GunModels.matchesPack(held, GunType.MINIGUN_ID)
                ? GunPackIcons.gunItemId(held) : null;
        int slot = player.getInventory().getSelectedSlot();
        boolean sameSession = current != null && current.owner == player
                && current.equipment.session().equals(snapshot.session());
        if (sameSession && snapshot.equipment() < current.equipment.equipment()) {
            return current;
        }
        var client = Minecraft.getInstance();
        boolean sameEquipment = sameSession && snapshot.equipment() == current.equipment.equipment();
        if (sameEquipment && (current.detached || current.slot != slot || !current.item.equals(item))) {
            current.detach(client.getSoundManager());
            return current;
        }
        if (item == null || player.isSpectator() || !player.isAlive()) {
            if (current != null) {
                current.detach(client.getSoundManager());
            }
            return current;
        }
        if (audio == null) {
            if (current != null) {
                current.stop(client.getSoundManager());
            }
            return current;
        }
        if (!sameEquipment || current.audio != audio) {
            if (current != null) {
                current.stop(client.getSoundManager());
            }
            current = new MinigunOverheat(player, item, snapshot, slot, audio, now);
        }
        if (snapshot.effect() == Effect.SHOT) {
            current.spin.shot(current.clock(now));
        }
        return current;
    }

    void inspectStarted() {
        spin.inspect();
    }

    void frame(Minecraft client, long now, boolean inspecting, Audio currentAudio) {
        if (detached) {
            return;
        }
        var held = owner.getMainHandItem();
        var manager = client.getSoundManager();
        if (client.player != owner || client.level == null || !owner.isAlive() || owner.isSpectator()
                || owner.getInventory().getSelectedSlot() != slot || !GunModels.matchesPack(held, GunType.MINIGUN_ID)
                || !GunPackIcons.matchesInspectItem(held, item)) {
            detach(manager);
            return;
        }
        if (audio != currentAudio) {
            stop(manager);
            return;
        }
        var heat = GlockClient.minigunHeat(held);
        if (client.isPaused()) {
            if (pausedAt == MinigunSpin.INACTIVE) {
                pausedAt = now;
            }
            return;
        }
        if (pausedAt != MinigunSpin.INACTIVE) {
            pausedNanos += now - pausedAt;
            pausedAt = MinigunSpin.INACTIVE;
        }
        if (heat == null) {
            return;
        }
        long time = clock(now);
        long started = spin.frame(time, heat.locked(), inspecting,
                !client.options.getCameraType().isFirstPerson(), audio.shotInterval(heat));
        if (started != MinigunSpin.INACTIVE && !audio.cues().isEmpty()) {
            trackStarted = started;
            track = new InspectAudio.Track(audio.cues(), started, audio.overheatDuration());
        }
        if (track != null && time > trackStarted) {
            track.advance(manager, owner, time, playing);
            if (time - trackStarted > audio.overheatDuration()) {
                track = null;
            }
        }
    }

    private long clock(long now) {
        return (pausedAt == MinigunSpin.INACTIVE ? now : pausedAt) - pausedNanos;
    }

    private void detach(SoundManager manager) {
        detached = true;
        stop(manager);
    }

    void stop(SoundManager manager) {
        track = null;
        playing.forEach(manager::stop);
        playing.clear();
    }
}
