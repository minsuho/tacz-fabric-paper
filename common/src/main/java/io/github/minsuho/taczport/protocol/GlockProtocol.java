package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;

public final class GlockProtocol {
    public static final String ACTION_CHANNEL = PortProtocol.NAMESPACE + ":glock_action";
    public static final String STATE_CHANNEL = PortProtocol.NAMESPACE + ":glock_state";
    public static final String EMPTY_RELOAD_CHANNEL = PortProtocol.NAMESPACE + ":glock_reload_empty";
    public static final String CANCEL_RELOAD_CHANNEL = PortProtocol.NAMESPACE + ":glock_reload_cancel";
    public static final String AUDIO_STATE_CHANNEL = PortProtocol.NAMESPACE + ":glock_audio_state";
    public static final String DEAGLE_STATE_CHANNEL = PortProtocol.NAMESPACE + ":deagle_state";
    public static final String DEAGLE_AUDIO_CHANNEL = PortProtocol.NAMESPACE + ":deagle_audio_state";
    public static final String GLOCK_MUZZLE_SHOT_CHANNEL = PortProtocol.NAMESPACE + ":glock_muzzle_shot";
    public static final String DEAGLE_MUZZLE_SHOT_CHANNEL = PortProtocol.NAMESPACE + ":deagle_muzzle_shot";
    public static final String M4A1_MUZZLE_SHOT_CHANNEL = PortProtocol.NAMESPACE + ":m4a1_muzzle_shot";
    public static final String HK416D_STATE_CHANNEL = PortProtocol.NAMESPACE + ":hk416d_state";
    public static final String B93R_STATE_CHANNEL = PortProtocol.NAMESPACE + ":b93r_state";
    // The existing mode payload describes the currently equipped item by its equipment number.
    public static final String M4A1_MODE_CHANNEL = PortProtocol.NAMESPACE + ":m4a1_mode";
    public static final Map<GunType, GunChannels> GUN_CHANNELS = Map.of(
            GunType.DEAGLE, new GunChannels(DEAGLE_STATE_CHANNEL, DEAGLE_AUDIO_CHANNEL, DEAGLE_MUZZLE_SHOT_CHANNEL),
            GunType.M4A1, new GunChannels(PortProtocol.NAMESPACE + ":m4a1_state",
                    PortProtocol.NAMESPACE + ":m4a1_audio_state", M4A1_MUZZLE_SHOT_CHANNEL),
            GunType.HK416D, new GunChannels(HK416D_STATE_CHANNEL, PortProtocol.NAMESPACE + ":hk416d_audio_state",
                    PortProtocol.NAMESPACE + ":hk416d_muzzle_shot"),
            GunType.B93R, new GunChannels(B93R_STATE_CHANNEL, PortProtocol.NAMESPACE + ":b93r_audio_state",
                    PortProtocol.NAMESPACE + ":b93r_muzzle_shot"));
    public static final int ACTION_BYTES = 33;
    public static final int MODE_BYTES = 25;
    public static final int STATE_BYTES = 35;
    public static final int AUDIO_STATE_BYTES = STATE_BYTES + 1;

    private GlockProtocol() {
    }

    public enum Action { FIRE, AIM, LOWER, RELOAD, CANCEL, SELECT_MODE, AUTO_FIRE }

    public enum Effect { NONE, SHOT, DRY, RELOAD, FED }
    public enum AudioCue { START, EMPTY_RELOAD, CANCEL_RELOAD }

    public record AudioState(Snapshot snapshot, AudioCue cue) {
    }

    public record GunChannels(String state, String audio, String muzzle) {
    }

    public record Request(UUID session, long equipment, long sequence, Action action) {
    }

    public record ModeState(UUID session, long equipment, FireMode mode) {
    }

    public record Snapshot(UUID session, long equipment, int entityId, int magazine, int reserve,
                           boolean chambered, boolean aiming, boolean reloading, Effect effect) {
        public boolean equipped() {
            return equipment != 0;
        }
    }

    public static byte[] encode(Request value) {
        return putSession(ACTION_BYTES, value.session()).putLong(value.equipment()).putLong(value.sequence())
                .put((byte) value.action().ordinal()).array();
    }

    public static Request request(byte[] bytes) {
        if (bytes.length != ACTION_BYTES) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        UUID session = session(buffer);
        long equipment = buffer.getLong();
        long sequence = buffer.getLong();
        int action = Byte.toUnsignedInt(buffer.get());
        if (equipment <= 0 || sequence <= 0 || action >= Action.values().length) {
            return null;
        }
        return new Request(session, equipment, sequence, Action.values()[action]);
    }

    public static byte[] encode(ModeState value) {
        return putSession(MODE_BYTES, value.session()).putLong(value.equipment()).put((byte) value.mode().ordinal()).array();
    }

    public static ModeState modeState(byte[] bytes) {
        if (bytes.length != MODE_BYTES) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        UUID session = session(buffer);
        long equipment = buffer.getLong();
        FireMode mode = FireMode.fromCode(buffer.get());
        return equipment > 0 && mode != null ? new ModeState(session, equipment, mode) : null;
    }

    public static byte[] encode(Snapshot value) {
        int flags = (value.chambered() ? 1 : 0) | (value.aiming() ? 2 : 0) | (value.reloading() ? 4 : 0);
        return putSession(STATE_BYTES, value.session()).putLong(value.equipment()).putInt(value.entityId())
                .put((byte) value.magazine()).putInt(value.reserve()).put((byte) flags)
                .put((byte) value.effect().ordinal()).array();
    }

    public static Snapshot snapshot(byte[] bytes) {
        return snapshot(bytes, GunType.GLOCK_17);
    }

    private static Snapshot snapshot(byte[] bytes, GunType gunType) {
        int limit = switch (gunType.packId) {
            case GunType.GLOCK_17_ID, GunType.B93R_ID, GunType.DEAGLE_ID, GunType.M4A1_ID, GunType.HK416D_ID ->
                    ExtendedMagazine.maxCapacity(gunType.packId);
            default -> gunType.capacity;
        };
        return snapshot(bytes, limit);
    }

    static Snapshot snapshot(byte[] bytes, int capacity) {
        if (bytes.length != STATE_BYTES) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        UUID session = session(buffer);
        long equipment = buffer.getLong();
        int entity = buffer.getInt();
        int magazine = Byte.toUnsignedInt(buffer.get());
        int reserve = buffer.getInt();
        int flags = Byte.toUnsignedInt(buffer.get());
        int effect = Byte.toUnsignedInt(buffer.get());
        if (equipment < 0 || magazine > capacity || reserve < 0 || flags > 7 || effect >= Effect.values().length) {
            return null;
        }
        return new Snapshot(session, equipment, entity, magazine, reserve, (flags & 1) != 0,
                (flags & 2) != 0, (flags & 4) != 0, Effect.values()[effect]);
    }

    public static Snapshot emptyObserverReload(byte[] bytes) {
        Snapshot state = snapshot(bytes);
        if (state == null || !state.equipped() || !state.reloading() || state.effect() != Effect.RELOAD
                || state.magazine() != 0 || state.reserve() != 0 || state.chambered()) {
            return null;
        }
        return state;
    }

    public static Snapshot cancelledReload(byte[] bytes) {
        Snapshot state = snapshot(bytes);
        return state != null && state.equipped() && !state.reloading() && state.effect() == Effect.NONE
                ? state : null;
    }

    public static byte[] encodeAudio(byte[] state, AudioCue cue) {
        return ByteBuffer.allocate(AUDIO_STATE_BYTES).put(state).put((byte) cue.ordinal()).array();
    }

    public static AudioState audioState(byte[] bytes) {
        return audioState(bytes, GunType.GLOCK_17);
    }

    private static AudioState audioState(byte[] bytes, GunType gunType) {
        if (bytes.length != AUDIO_STATE_BYTES) {
            return null;
        }
        Snapshot state = snapshot(java.util.Arrays.copyOf(bytes, STATE_BYTES), gunType);
        int index = Byte.toUnsignedInt(bytes[STATE_BYTES]);
        if (state == null || !state.equipped() || index >= AudioCue.values().length) {
            return null;
        }
        AudioCue cue = AudioCue.values()[index];
        boolean valid = switch (cue) {
            case START -> state.effect() == Effect.SHOT || (state.effect() == Effect.RELOAD && state.reloading());
            case EMPTY_RELOAD -> state.effect() == Effect.RELOAD && state.reloading()
                    && state.magazine() == 0 && !state.chambered();
            case CANCEL_RELOAD -> state.effect() == Effect.NONE && !state.reloading();
        };
        return valid ? new AudioState(state, cue) : null;
    }

    public static byte[] encodeGunState(Snapshot state, AudioCue cue) {
        byte[] snapshot = encode(state);
        return cue == null ? snapshot : encodeAudio(snapshot, cue);
    }

    public static AudioState gunState(byte[] bytes, GunType gunType) {
        if (bytes.length != STATE_BYTES) {
            return audioState(bytes, gunType);
        }
        Snapshot state = snapshot(bytes, gunType);
        return state == null ? null : new AudioState(state, null);
    }

    private static ByteBuffer putSession(int length, UUID session) {
        return ByteBuffer.allocate(length).putLong(session.getMostSignificantBits()).putLong(session.getLeastSignificantBits());
    }

    private static UUID session(ByteBuffer buffer) {
        return new UUID(buffer.getLong(), buffer.getLong());
    }
}
