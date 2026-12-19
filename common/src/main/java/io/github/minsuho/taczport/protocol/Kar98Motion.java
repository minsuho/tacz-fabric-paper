package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.gun.GunType;

import java.util.Arrays;

/** Optional visual cues for the currently equipped owner. */
public record Kar98Motion(Clip clip, GlockProtocol.Snapshot snapshot) {
    public static final String CHANNEL = "taczport:kar98_motion";
    public static final String M870_CHANNEL = "taczport:m870_motion";
    public static final String M1897_CHANNEL = "taczport:m1897_motion";
    public static final String M1866_CHANNEL = "taczport:m1866_motion";
    public static final String SPAS_12_CHANNEL = "taczport:spas_12_motion";
    public static final int BYTES = 1 + GlockProtocol.STATE_BYTES;

    public enum Clip {
        BOLT("bolt"), CLIP_RELOAD("reload_empty_clip"), INTRO("reload_intro"), LOOP("reload_loop"), END("reload_end"), EMPTY_INTRO("reload_intro_empty"),
        BOLT_FAST("bolt_fast"), EMPTY_END("reload_end_empty");

        public final String animation;

        Clip(String animation) {
            this.animation = animation;
        }
    }

    public static Clip fromSingleShell(M1014ReloadState.Motion motion, boolean chambered) {
        return switch (motion) {
            case INTRO -> chambered ? Clip.INTRO : Clip.EMPTY_INTRO;
            case LOOP -> Clip.LOOP;
            case END -> Clip.END;
        };
    }

    public byte[] encode() {
        byte[] state = Arrays.copyOf(GlockProtocol.encode(snapshot), BYTES);
        state[BYTES - 1] = (byte) clip.ordinal();
        return state;
    }

    public static Kar98Motion decode(byte[] bytes) {
        return decode(bytes, false, Kar98Action.CAPACITY, false);
    }

    public static Kar98Motion decodeM870(byte[] bytes) {
        return decode(bytes, true, ExtendedMagazine.maxCapacity(GunType.M870_ID), false);
    }

    public static Kar98Motion decodeSpas12(byte[] bytes) {
        return decode(bytes, true, ExtendedMagazine.maxCapacity(GunType.SPAS_12_ID), false);
    }

    public static Kar98Motion decodeM1866(byte[] bytes) {
        return decode(bytes, true, ExtendedMagazine.maxCapacity(GunType.M1866_ID), true);
    }

    private static Kar98Motion decode(byte[] bytes, boolean singleShell, int capacity, boolean m1866) {
        if (bytes.length != BYTES || Byte.toUnsignedInt(bytes[BYTES - 1]) >= Clip.values().length) {
            return null;
        }
        var clip = Clip.values()[bytes[BYTES - 1]];
        if ((singleShell ? clip == Clip.CLIP_RELOAD : clip == Clip.EMPTY_INTRO)
                || (!m1866 && (clip == Clip.BOLT_FAST || clip == Clip.EMPTY_END)) || (m1866 && clip == Clip.EMPTY_INTRO)) {
            return null;
        }
        var state = GlockProtocol.snapshot(Arrays.copyOf(bytes, BYTES - 1), capacity);
        var effect = clip == Clip.CLIP_RELOAD || clip == Clip.INTRO || clip == Clip.EMPTY_INTRO
                ? GlockProtocol.Effect.RELOAD : GlockProtocol.Effect.NONE;
        return state != null && state.equipped() && state.reloading() == (clip != Clip.BOLT && clip != Clip.BOLT_FAST) && state.effect() == effect
                ? new Kar98Motion(clip, state) : null;
    }
}
