package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import io.github.minsuho.taczport.fabric.GunModels;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class GlockPackAudio {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final int SHOT_RANGE = 64;
    private static final int RELOAD_RANGE = 16;
    private static final int MAX_CLIP_SECONDS = 8;
    // Keep streaming channels available for new shots and other sounds during a burst.
    private static final int MAX_RIFLE_SHOT_TAILS = 5;
    private static final Map<Integer, Timeline> ACTIVE = new HashMap<>();
    private static final Map<GunType, Bank> BANKS = new HashMap<>();
    private static final ArrayDeque<PackSound> RIFLE_SHOTS = new ArrayDeque<>();

    private GlockPackAudio() {
    }

    static void load(Path directory, GunType gunType) {
        try {
            Path root = directory.toRealPath();
            JsonObject index = GunPackModel.json(GunPackModel.resource(root, "data", gunType.packId,
                    "index/guns/", ".json"));
            JsonObject display = GunPackModel.json(GunPackModel.resource(root, "assets",
                    index.get("display").getAsString(), "display/guns/", ".json"));
            JsonObject animations = GunPackModel.json(GunPackModel.resource(root, "assets",
                    display.get("animation").getAsString(), "animations/", ".animation.json"))
                    .getAsJsonObject("animations");
            JsonObject sounds = display.getAsJsonObject("sounds");
            var clips = new HashMap<String, Clip>();
            Bank bank = new Bank(clip(root, clips, sounds.get("shoot").getAsString()),
                    clip(root, clips, sounds.get("shoot_3p").getAsString()),
                    cues(root, clips, animations.getAsJsonObject("reload_tactical")),
                    cues(root, clips, animations.getAsJsonObject("reload_empty")));
            BANKS.put(gunType, bank);
            LOGGER.info("Loaded {} local {} sound clips", clips.size(), gunType.displayName);
        } catch (IOException | RuntimeException error) {
            LOGGER.info("External {} audio unavailable. Using server effects: {}", gunType.displayName, error.toString());
        }
    }

    public static boolean isReady(GunType gunType) {
        return BANKS.containsKey(gunType);
    }

    private static List<Cue> cues(Path root, Map<String, Clip> clips, JsonObject animation) throws IOException {
        JsonObject effects = animation.getAsJsonObject("sound_effects");
        float duration = GunPackModel.number(animation.get("animation_length"));
        if (effects == null || effects.isEmpty() || effects.size() > 32) {
            throw new IllegalArgumentException("Invalid gunType reload sound cues");
        }
        var cues = new ArrayList<Cue>();
        for (var entry : effects.entrySet()) {
            float time = Float.parseFloat(entry.getKey());
            if (!Float.isFinite(time) || time < 0f || time > duration) {
                throw new IllegalArgumentException("Invalid gunType reload sound cue time");
            }
            String name = entry.getValue().getAsJsonObject().get("effect").getAsString();
            cues.add(new Cue(time, clip(root, clips, name)));
        }
        cues.sort(Comparator.comparingDouble(Cue::seconds));
        return List.copyOf(cues);
    }

    private static Clip clip(Path root, Map<String, Clip> clips, String name) throws IOException {
        Clip cached = clips.get(name);
        if (cached != null) {
            return cached;
        }
        Path file = GunPackModel.resource(root, "assets", name, "tacz_sounds/", ".ogg");
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS);
             var stream = new JOrbisAudioStream(input)) {
            AudioFormat format = stream.getFormat();
            int channels = format.getChannels();
            float rate = format.getSampleRate();
            if (!Float.isFinite(rate) || rate < 1 || rate > 192_000 || channels < 1 || channels > 2
                    || format.getSampleSizeInBits() != 16) {
                throw new IOException("Invalid gunType sound format: " + name);
            }
            int limit = (int) rate * MAX_CLIP_SECONDS * format.getFrameSize();
            ByteBuffer pcm = stream.read(limit).order(format.isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
            if (!pcm.hasRemaining() || pcm.remaining() >= limit || pcm.remaining() % format.getFrameSize() != 0) {
                throw new IOException("Invalid gunType sound length: " + name);
            }
            Samples original = new Samples(format, pcm);
            Identifier id = Identifier.parse("taczport:glock_audio/" + Identifier.parse(name).getPath());
            Clip result = new Clip(id, original, channels == 1 ? original : mono(original));
            clips.put(name, result);
            return result;
        }
    }

    private static Samples mono(Samples source) {
        ByteBuffer stereo = source.pcm.duplicate().order(source.pcm.order());
        ByteBuffer mono = ByteBuffer.allocateDirect(stereo.remaining() / 2).order(stereo.order());
        while (stereo.hasRemaining()) {
            mono.putShort((short) ((stereo.getShort() + stereo.getShort()) / 2));
        }
        AudioFormat format = new AudioFormat(source.format.getSampleRate(), 16, 1, true, source.format.isBigEndian());
        return new Samples(format, mono.flip());
    }

    public static void accept(Minecraft client, GunType gunType, Snapshot state, boolean own, AudioCue audio, long now) {
        if (client.level == null) {
            return;
        }
        int entityId = state.entityId();
        var manager = client.getSoundManager();
        Timeline current = ACTIVE.get(entityId);
        if (current != null) {
            if (current.equipment != state.equipment() || current.gunType != gunType || audio == AudioCue.CANCEL_RELOAD
                    || (!state.reloading() && !current.fed && state.effect() != Effect.FED)) {
                current.stop(manager);
                ACTIVE.remove(entityId);
            } else if (state.effect() == Effect.FED) {
                current.fed = true;
            }
        }
        Bank bank = BANKS.get(gunType);
        if (bank == null || audio == null || audio == AudioCue.CANCEL_RELOAD
                || !(client.level.getEntity(entityId) instanceof LivingEntity source)) {
            return;
        }
        if (state.effect() == Effect.SHOT) {
            Clip clip = own ? bank.shot : bank.observerShot;
            if (gunType.hasFireSelector()) {
                RIFLE_SHOTS.removeIf(shot -> !manager.isActive(shot));
                if (RIFLE_SHOTS.size() == MAX_RIFLE_SHOT_TAILS) {
                    manager.stop(RIFLE_SHOTS.removeFirst());
                }
                RIFLE_SHOTS.addLast(play(manager, source, clip, own, true));
            } else {
                play(manager, source, clip, own, true);
            }
        } else if (state.effect() == Effect.RELOAD) {
            List<Cue> cues = audio == AudioCue.EMPTY_RELOAD ? bank.empty : bank.tactical;
            Timeline next = new Timeline(gunType, state.equipment(), now, own, cues);
            Timeline previous = ACTIVE.put(entityId, next);
            if (previous != null) {
                previous.stop(manager);
            }
            next.advance(manager, source, now);
        }
    }

    public static void tick(Minecraft client) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        if (client.level == null) {
            clear(client);
            return;
        }
        long now = System.nanoTime();
        SoundManager manager = client.getSoundManager();
        ACTIVE.entrySet().removeIf(entry -> {
            Timeline track = entry.getValue();
            if (!(client.level.getEntity(entry.getKey()) instanceof LivingEntity entity)
                    || !GunModels.matches(entity.getMainHandItem(), track.gunType)) {
                track.stop(manager);
                return true;
            }
            track.advance(manager, entity, now);
            return track.next == track.cues.size() && track.playing.stream().noneMatch(manager::isActive);
        });
    }

    public static void clear(Minecraft client) {
        var manager = client.getSoundManager();
        InspectAudio.clear(manager);
        ACTIVE.values().forEach(track -> track.stop(manager));
        ACTIVE.clear();
        RIFLE_SHOTS.forEach(manager::stop);
        RIFLE_SHOTS.clear();
    }

    static SoundInstance playInspect(SoundManager manager, LivingEntity source,
                                     Identifier id, byte[] encoded, float volume, float pitch) {
        SoundInstance instance;
        if (encoded != null) {
            instance = new PackSound(id, source, true, RELOAD_RANGE, volume, pitch, null, encoded);
        } else if (manager.getSoundEvent(id) != null) {
            instance = new SimpleSoundInstance(id, SoundSource.PLAYERS, volume, pitch, source.getRandom(),
                    false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        } else {
            return null;
        }
        var result = manager.play(instance);
        LOGGER.debug("Local inspect audio {} entity={} result={}", id, source.getId(), result);
        return instance;
    }

    private static PackSound play(SoundManager manager, LivingEntity source, Clip clip, boolean own, boolean shot) {
        int range = shot ? SHOT_RANGE : RELOAD_RANGE;
        var instance = new PackSound(clip, source, own, range, shot ? .8f : 1f);
        var result = manager.play(instance);
        LOGGER.debug("Local gun pack audio {} {} entity={} result={}",
                own ? "owner" : "observer", clip.id.getPath(), source.getId(), result);
        return instance;
    }

    private record Bank(Clip shot, Clip observerShot, List<Cue> tactical, List<Cue> empty) {
    }

    private record Cue(float seconds, Clip clip) {
    }

    private record Clip(Identifier id, Samples original, Samples spatial) {
    }

    private record Samples(AudioFormat format, ByteBuffer pcm) {
    }

    private static final class Timeline {
        private final GunType gunType;
        private final long equipment;
        private final long started;
        private final boolean own;
        private final List<Cue> cues;
        private final List<PackSound> playing = new ArrayList<>();
        private int next;
        private boolean fed;

        private Timeline(GunType gunType, long equipment, long started, boolean own, List<Cue> cues) {
            this.gunType = gunType;
            this.equipment = equipment;
            this.started = started;
            this.own = own;
            this.cues = cues;
        }

        private void advance(SoundManager manager, LivingEntity entity, long now) {
            float seconds = (now - started) / 1_000_000_000f;
            while (next < cues.size() && cues.get(next).seconds <= seconds) {
                playing.add(play(manager, entity, cues.get(next++).clip, own, false));
            }
        }

        private void stop(SoundManager manager) {
            playing.forEach(manager::stop);
        }
    }

    private static final class PackSound extends AbstractSoundInstance {
        private final Samples samples;
        private final byte[] encoded;

        private PackSound(Clip clip, LivingEntity source, boolean own, int range, float gain) {
            this(clip.id, source, own, range, gain, 1f, own ? clip.original : clip.spatial, null);
        }

        private PackSound(Identifier id, LivingEntity source, boolean own, int range, float gain, float tone,
                          Samples samples, byte[] encoded) {
            super(id, SoundSource.PLAYERS, source.getRandom());
            this.samples = samples;
            this.encoded = encoded;
            sound = new Sound(id, ConstantFloat.of(1f), ConstantFloat.of(1f), 1, Sound.Type.FILE, true, false, range);
            soundEvent = new WeighedSoundEvents(null);
            soundEvent.addSound(sound);
            volume = gain;
            pitch = tone;
            relative = own;
            attenuation = own ? Attenuation.NONE : Attenuation.LINEAR;
            if (!own) {
                x = source.getX();
                y = source.getEyeY();
                z = source.getZ();
            }
        }

        @Override
        public boolean resolveAndSelectSound(SoundManager manager) {
            return true;
        }

        @Override
        public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary library, Identifier id, boolean loop) {
            if (encoded != null) {
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        return new JOrbisAudioStream(new ByteArrayInputStream(encoded));
                    } catch (IOException failure) {
                        throw new UncheckedIOException(failure);
                    }
                }, Util.nonCriticalIoPool());
            }
            return CompletableFuture.completedFuture(new AudioStream() {
                private final ByteBuffer data = samples.pcm.duplicate();

                @Override
                public AudioFormat getFormat() {
                    return samples.format;
                }

                @Override
                public ByteBuffer read(int bytes) {
                    int count = Math.min(bytes, data.remaining());
                    ByteBuffer slice = data.slice(data.position(), count);
                    data.position(data.position() + count);
                    return slice;
                }

                @Override
                public void close() {
                }
            });
        }
    }
}
