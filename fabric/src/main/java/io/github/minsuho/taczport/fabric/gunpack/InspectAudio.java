package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.minsuho.taczport.gun.ChargedTrigger;
import io.github.minsuho.taczport.gun.GunType;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class InspectAudio {
    private static final int MAX_SOUND_BYTES = 256 * 1024;
    private static final int MAX_BANK_BYTES = 2 * 1024 * 1024;
    private static final int MAX_SIMULTANEOUS_KEYS_PER_SOUND = 4;
    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final List<SoundInstance> PLAYING_KEYS = new ArrayList<>();
    private static Standalone standalone;

    private InspectAudio() {
    }

    record Bank(boolean openBolt, Sound normal, Sound empty, Sound dryFire, Map<String, List<Key>> keys,
                MinigunOverheat.Audio minigun) {
        private static final Bank EMPTY = new Bank(false, null, null, null, Map.of(), null);

        Sound standalone(int ammo, boolean chambered) {
            return (openBolt ? ammo <= 0 : !chambered) ? empty : normal;
        }

        Track track(String clip, long started, float duration) {
            var selected = keys.get(clip);
            return selected == null ? null : new Track(selected, started, Math.round(duration * (double) NANOS_PER_SECOND));
        }
    }

    record Sound(Identifier id, byte[] encoded, float volume, float pitch, float volumeRange, float pitchRange) {
        SoundInstance play(SoundManager manager, LivingEntity player) {
            return play(manager, player, 1f);
        }

        void playDryFire(SoundManager manager, LivingEntity player) {
            play(manager, player, .9f + player.getRandom().nextFloat() * .125f);
        }

        private SoundInstance play(SoundManager manager, LivingEntity player, float pitchScale) {
            var random = player.getRandom();
            float gain = volumeRange > 0 ? Math.max(0, volume + (random.nextFloat() * 2 - 1) * volumeRange) : volume;
            float tone = pitchRange > 0 ? Math.max(.0001f, pitch + (random.nextFloat() * 2 - 1) * pitchRange) : pitch;
            return GlockPackAudio.playInspect(manager, player, id, encoded, gain, tone * pitchScale);
        }
    }

    record Key(long nanos, Sound sound) {
    }

    private record Standalone(long equipment, int slot, boolean stopOnShot, SoundInstance instance) {
    }

    static final class Track {
        private final List<Key> keys;
        private final long started;
        private final long duration;
        private int next;

        Track(List<Key> keys, long started, long duration) {
            this.keys = keys;
            this.started = started;
            this.duration = duration;
        }

        void advance(SoundManager manager, LivingEntity player, long now) {
            advance(manager, player, now, PLAYING_KEYS);
        }

        void advance(SoundManager manager, LivingEntity player, long now, List<SoundInstance> playing) {
            long elapsed = Math.min(duration, now - started);
            while (next < keys.size() && keys.get(next).nanos <= elapsed) {
                Sound sound = keys.get(next++).sound;
                playing.removeIf(instance -> !manager.isActive(instance));
                int same = 0;
                int oldest = -1;
                for (int i = 0; i < playing.size(); i++) {
                    if (playing.get(i).getIdentifier().equals(sound.id)) {
                        if (oldest < 0) {
                            oldest = i;
                        }
                        same++;
                    }
                }
                if (same >= MAX_SIMULTANEOUS_KEYS_PER_SOUND) {
                    manager.stop(playing.remove(oldest));
                }
                SoundInstance played = sound.play(manager, player);
                if (played != null) {
                    playing.add(played);
                }
            }
        }
    }

    static boolean hasStandalone() {
        return standalone != null;
    }

    static void startStandalone(SoundManager manager, LivingEntity player, long equipment, int slot,
                                Bank bank, int ammo, boolean chambered) {
        stopStandalone(manager);
        Sound sound = bank.standalone(ammo, chambered);
        if (sound != null) {
            SoundInstance played = sound.play(manager, player);
            if (played != null) {
                standalone = new Standalone(equipment, slot, bank.normal != null && sound.id.equals(bank.normal.id), played);
            }
        }
    }

    static void endIfSwitched(SoundManager manager, long equipment, int slot) {
        if (standalone != null && (standalone.equipment != equipment || standalone.slot != slot)) {
            stopStandalone(manager);
        }
    }

    static void stopOnShot(SoundManager manager) {
        // Forge's shot path stops the configured normal inspect ID, not the empty ID.
        if (standalone != null && standalone.stopOnShot) {
            stopStandalone(manager);
        }
    }

    static void stopStandalone(SoundManager manager) {
        if (standalone != null) {
            manager.stop(standalone.instance);
            standalone = null;
        }
    }

    static void clear(SoundManager manager) {
        stopStandalone(manager);
        PLAYING_KEYS.forEach(manager::stop);
        PLAYING_KEYS.clear();
    }

    static Bank read(Path root, String id, JsonObject definition, JsonObject display,
                     JsonObject animations, Map<String, PackAnimation> clips) {
        if (!id.startsWith("tacz:")) {
            return Bank.EMPTY;
        }
        var reader = new Sounds(root);
        var standalone = object(display.get("sounds"));
        Sound normal = standalone == null ? null : reader.read(standalone.get("inspect"));
        Sound empty = standalone == null ? null : reader.read(standalone.get("inspect_empty"));
        var tracks = new HashMap<String, List<Key>>();
        for (var entry : clips.entrySet()) {
            String name = entry.getKey();
            if (!name.equals("inspect") && !name.startsWith("inspect_")
                    && !(GunType.SPAS_12_ID.equals(id) && SpasSelector.CLIPS.contains(name))) {
                continue;
            }
            var clip = object(animations.get(name));
            var keys = readKeys(reader, clip, entry.getValue().duration());
            if (!keys.isEmpty()) {
                tracks.put(name, keys);
            }
        }
        boolean openBolt = definition != null && definition.get("bolt") != null
                && definition.get("bolt").isJsonPrimitive() && "open_bolt".equals(definition.get("bolt").getAsString());
        Sound dry = ChargedTrigger.profile(id) == null ? null : reader.readDryFire(display);
        var minigun = GunType.MINIGUN_ID.equals(id) ? readMinigun(reader, display, definition, animations) : null;
        return new Bank(openBolt, normal, empty, dry, Map.copyOf(tracks), minigun);
    }

    private static MinigunOverheat.Audio readMinigun(Sounds reader, JsonObject display,
                                                     JsonObject definition, JsonObject animations) {
        var machine = display.get("state_machine");
        if (machine == null || !machine.isJsonPrimitive()
                || !"tacz:minigun_state_machine".equals(machine.getAsString())) {
            return null;
        }
        var spin = object(animations.get("spin"));
        var overheat = object(animations.get("over_heat"));
        float spinSeconds = Sounds.number(spin, "animation_length", 0f, 0f);
        float overheatSeconds = Sounds.number(overheat, "animation_length", 0f, 0f);
        int rpm = (int) Sounds.number(definition, "rpm", 0f, 0f);
        if (spinSeconds <= 0f || overheatSeconds <= 0f || rpm <= 0) {
            return null;
        }
        var heat = object(definition.get("heat"));
        return new MinigunOverheat.Audio((long) (spinSeconds * 1e9), (long) (overheatSeconds * 1e9), rpm,
                Sounds.number(heat, "min_rpm_mod", 1f, 0f), Sounds.number(heat, "max_rpm_mod", 1f, 0f),
                readKeys(reader, overheat, overheatSeconds));
    }

    private static List<Key> readKeys(Sounds reader, JsonObject clip, float duration) {
        var effects = clip == null ? null : object(clip.get("sound_effects"));
        if (effects == null || effects.size() > 64) {
            return List.of();
        }
        var keys = new TreeMap<Long, Key>();
        for (var effect : effects.entrySet()) {
            var value = object(effect.getValue());
            if (value == null) {
                continue;
            }
            try {
                double time = Double.parseDouble(effect.getKey());
                if (!Double.isFinite(time) || time < 0 || time > duration) {
                    continue;
                }
                Sound sound = reader.read(value.get("effect"));
                if (sound != null) {
                    long nanos = Math.round(time * NANOS_PER_SECOND);
                    keys.put(nanos, new Key(nanos, sound));
                }
            } catch (NumberFormatException malformedTime) {
                // An invalid key time does not disable the rest of the track.
            }
        }
        return List.copyOf(keys.values());
    }

    private static JsonObject object(JsonElement value) {
        return value instanceof JsonObject object ? object : null;
    }

    static final class Sounds {
        private final Path root;
        private final Map<Identifier, byte[]> cached = new HashMap<>();
        private int budget = MAX_BANK_BYTES;

        Sounds(Path root) {
            this.root = root;
        }

        Sound readDryFire(JsonObject display) {
            var sounds = object(display.get("sounds"));
            var configured = sounds == null ? null : sounds.get("dry_fire");
            return read(configured == null ? new JsonPrimitive("tacz:dry_fire") : configured);
        }

        private Sound read(JsonElement value) {
            JsonObject options = object(value);
            JsonElement name = options == null ? value : options.get("id");
            if (name == null || !name.isJsonPrimitive() || !name.getAsJsonPrimitive().isString()) {
                return null;
            }
            Identifier id = Identifier.tryParse(name.getAsString());
            if (id == null || id.getPath().isEmpty()) {
                return null;
            }
            if (!cached.containsKey(id)) {
                cached.put(id, encoded(id));
            }
            return new Sound(id, cached.get(id), number(options, "volume", 1f, 0f),
                    number(options, "pitch", 1f, .0001f), number(options, "volume_random_range", 0f, 0f),
                    number(options, "pitch_random_range", 0f, 0f));
        }

        private byte[] encoded(Identifier id) {
            try {
                Path file = GunPackModel.resource(root, "assets", id.toString(), "tacz_sounds/", ".ogg");
                int limit = Math.min(budget, MAX_SOUND_BYTES);
                long size = Files.size(file);
                if (size < 4 || size > limit) {
                    return null;
                }
                try (var input = file.getFileSystem().equals(FileSystems.getDefault())
                        ? Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS) : Files.newInputStream(file)) {
                    byte[] bytes = input.readNBytes((int) size + 1);
                    if (bytes.length != size || bytes[0] != 'O' || bytes[1] != 'g' || bytes[2] != 'g' || bytes[3] != 'S') {
                        return null;
                    }
                    budget -= bytes.length;
                    return bytes;
                }
            } catch (IOException | IllegalArgumentException invalid) {
                // As with Forge, a missing local source can still name a registered Minecraft sound event.
                return null;
            }
        }

        private static float number(JsonObject options, String key, float fallback, float minimum) {
            if (options != null && options.get(key) != null && options.get(key).isJsonPrimitive()
                    && options.get(key).getAsJsonPrimitive().isNumber()) {
                float value = options.get(key).getAsFloat();
                if (Float.isFinite(value) && value >= minimum) {
                    return value;
                }
            }
            return fallback;
        }
    }
}
