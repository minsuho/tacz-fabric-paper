package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonParser;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HandAimPathTest {
    @Test
    void interpolatesViewSpaceTranslationOnEachAxisAndRotationSeparately() {
        var preset = JsonParser.parseString("""
                {"ads_path":{"x":{"ease":"ease_out_cubic"},"y":{"end":0.85,"ease":"smoothstep"},
                             "z":{"start":0.2,"ease":"ease_in_out_cubic"},"rotation":{"ease":"ease_out_sine"}}}
                """).getAsJsonObject();
        var path = HandAimPath.read(JsonParser.parseString("{}").getAsJsonObject(), preset);
        var hip = new Matrix4f().translation(10, 20, 30).rotateZ(.2f);
        var ads = new Matrix4f().translation(18, 26, 35).rotateZ(.6f);
        var during = path.interpolate(new Matrix4f(hip), ads, .5f);
        assertEquals(17f, during.m30(), 1e-6f);
        assertEquals(23.785874f, during.m31(), 1e-5f);
        assertEquals(31.054688f, during.m32(), 1e-5f);
        assertEquals(.2f + .4f * (float)Math.sqrt(.5), during.getNormalizedRotation(new Quaternionf()).angle(), 1e-6f);
        assertEquals(hip.m32(), path.interpolate(new Matrix4f(hip), ads, 0f).m32());
        assertEquals(ads.m32(), path.interpolate(new Matrix4f(hip), ads, 1f).m32());
    }

    @Test
    void invalidInlinePathKeepsLegacyPlacement() {
        var display = JsonParser.parseString("{\"ads_path\":{\"rotation\":{\"end\":0}}}").getAsJsonObject();
        assertNull(HandAimPath.read(display, null));
    }
}
