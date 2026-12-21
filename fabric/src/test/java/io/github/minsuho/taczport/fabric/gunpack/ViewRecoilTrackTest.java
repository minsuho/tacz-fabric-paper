package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ViewRecoilTrackTest {
    private static ViewRecoilTrack.Profile profile() {
        return ViewRecoilTrack.Profile.read(JsonParser.parseString("""
                {"recoil":{
                  "pitch":[{"time":0.1,"value":[0,0]},{"time":0,"value":[2,2]}],
                  "yaw":[{"time":0,"value":[-2,2]},{"time":0.05,"value":[0,0]}]
                }}
                """).getAsJsonObject(), null);
    }

    @Test
    void appliesDeltasAndLeavesManualRotationAtRecovery() {
        var shot = profile().start(100, 0f, 1f, false, () -> .75);
        assertTrue(shot.advance(130));
        float pitch = 18f + shot.pitchDelta();
        float yaw = 28f + shot.yawDelta();
        assertEquals(16f, pitch);
        assertEquals(27f, yaw);
        assertTrue(shot.advance(130));
        assertEquals(0f, shot.pitchDelta());
        assertEquals(0f, shot.yawDelta());
        pitch += 3f; // Manual input between samples.
        assertTrue(shot.advance(180));
        yaw += shot.yawDelta();
        pitch += shot.pitchDelta();
        assertTrue(shot.advance(230));
        pitch += shot.pitchDelta();
        assertEquals(21f, pitch, 1e-5f);
        assertEquals(28f, yaw, 1e-5f);
        assertFalse(shot.advance(231));
    }

    @Test
    void aNewShotKeepsAccumulatedRotationAndSamplesItsOwnScale() {
        var first = profile().start(0, 0f, 1f, false, () -> .25);
        assertTrue(first.advance(30));
        float pitch = first.pitchDelta();
        float yaw = first.yawDelta();
        var second = profile().start(30, 1f, 10f, true, () -> .75);
        assertTrue(second.advance(60));
        assertEquals(-2f - 2f / 3f, pitch + second.pitchDelta(), 1e-5f);
        assertEquals(1f - 1f / 3f, yaw + second.yawDelta(), 1e-5f);
        assertTrue(second.advance(160));
        assertFalse(second.advance(161));
    }

    @Test
    void skipsExpiredCurvesAndRejectsMalformedAxes() {
        var shot = profile().start(100, 0f, 1f, false, () -> 0);
        assertTrue(shot.advance(130));
        assertFalse(shot.advance(240));
        assertEquals(0f, shot.pitchDelta());
        assertEquals(0f, shot.yawDelta());
        var malformed = JsonParser.parseString("""
                {"recoil":{"pitch":[{"time":0,"value":[0,0]},{"time":0,"value":[0,0]}]}}
                """).getAsJsonObject();
        assertThrows(IllegalArgumentException.class, () -> ViewRecoilTrack.Profile.read(malformed, null));
        assertNull(ViewRecoilTrack.Profile.read(JsonParser.parseString("{}").getAsJsonObject(), null));
    }
}
