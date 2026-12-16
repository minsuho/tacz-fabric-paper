package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.Kar98Action;

import java.util.Arrays;

/** Optional visual cues for the currently equipped owner. */
public record Kar98Motion(Clip clip, GlockProtocol.Snapshot snapshot) {
    public static final String CHANNEL = "taczport:kar98_motion";
    public static final int BYTES = 1 + GlockProtocol.STATE_BYTES;

    public enum Clip {
        BOLT("bolt"), CLIP_RELOAD("reload_empty_clip"), INTRO("reload_intro"), LOOP("reload_loop"), END("reload_end");

        public final String animation;

        Clip(String animation) {
            this.animation = animation;
        }
    }

    public byte[] encode() {
        byte[] state = Arrays.copyOf(GlockProtocol.encode(snapshot), BYTES);
        state[BYTES - 1] = (byte) clip.ordinal();
        return state;
    }

    public static Kar98Motion decode(byte[] bytes) {
        if (bytes.length != BYTES || Byte.toUnsignedInt(bytes[BYTES - 1]) >= Clip.values().length) {
            return null;
        }
        var clip = Clip.values()[bytes[BYTES - 1]];
        var state = GlockProtocol.snapshot(Arrays.copyOf(bytes, BYTES - 1), Kar98Action.CAPACITY);
        var effect = clip == Clip.CLIP_RELOAD || clip == Clip.INTRO ? GlockProtocol.Effect.RELOAD : GlockProtocol.Effect.NONE;
        return state != null && state.equipped() && state.reloading() == (clip != Clip.BOLT) && state.effect() == effect
                ? new Kar98Motion(clip, state) : null;
    }
}
