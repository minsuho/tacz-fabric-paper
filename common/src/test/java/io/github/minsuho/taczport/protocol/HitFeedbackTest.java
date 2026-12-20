package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class HitFeedbackTest {
    @Test
    void encodesOnlyConfirmedHitAndKill() {
        assertArrayEquals(new byte[]{0}, HitFeedback.HIT.encode());
        assertArrayEquals(new byte[]{1}, HitFeedback.KILL.encode());
        assertSame(HitFeedback.HIT, HitFeedback.decode(new byte[]{0}));
        assertSame(HitFeedback.KILL, HitFeedback.decode(new byte[]{1}));
        assertNull(HitFeedback.decode(new byte[]{2}));
        assertNull(HitFeedback.decode(new byte[]{-1}));
        assertNull(HitFeedback.decode(new byte[]{0, 1}));
        assertNull(HitFeedback.decode(new byte[0]));
        assertNull(HitFeedback.decode(null));
    }
}
