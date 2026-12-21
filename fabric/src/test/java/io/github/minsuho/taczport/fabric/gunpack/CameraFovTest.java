package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CameraFovTest {
    @TempDir
    Path root;

    @Test
    void resolvesThePresetChannelsIndependentlyAndPrefersAnInlineProfile() throws Exception {
        var presets = Files.createDirectories(root.resolve("assets/example/ads_presets"));
        Files.writeString(presets.resolve("aim.json"), """
                {"ads_fov":{"world":{"ease":"ease_in_out_cubic"},
                            "model":{"start":0.2,"ease":"ease_in_out_cubic","smooth":false}}}
                """);
        var profile = load("{\"ads_preset\":\"example:aim\"}");
        assertEquals(.0625f, profile.world().progress(.25f));
        assertEquals(0f, profile.model().progress(.2f));
        assertTrue(profile.world().smooth());
        assertFalse(profile.model().smooth());

        var inline = load("""
                {"ads_preset":"example:aim","ads_fov":{"world":{"ease":"linear"}}}
                """);
        assertEquals(.25f, inline.world().progress(.25f));
        assertEquals(.03125f, inline.model().progress(.5f));
    }

    @Test
    void missingOrMalformedPresetUsesLegacyCurveWithoutDisablingTheOtherChannel() throws Exception {
        var legacy = Files.createDirectories(root.resolve("assets/tacz/ads_presets"));
        Files.writeString(legacy.resolve("legacy.json"), """
                {"ads_fov":{"world":{"ease":"ease_in_expo"},"model":{"ease":"ease_in_expo"}}}
                """);
        Files.writeString(legacy.resolve("corrupt.json"), "{");
        for (String id : new String[]{"tacz:missing", "tacz:corrupt"}) {
            var profile = load("{\"ads_preset\":\"" + id + "\"}");
            assertEquals(.03125f, profile.world().progress(.5f));
            assertEquals(.03125f, profile.model().progress(.5f));
        }
        var partial = load("""
                {"ads_fov":{"world":{"ease":"ease_in_out_cubic"},"model":{"end":0}}}
                """);
        assertEquals(.0625f, partial.world().progress(.25f));
        assertEquals(.03125f, partial.model().progress(.5f));
    }

    @Test
    void duplicateQueriesDoNotAdvanceTheWorkerAndNewTargetsRemainContinuous() {
        var fov = new AimSmoothing(.5f);
        assertEquals(70f, fov.sample(0, 70f, 20f, true));
        float first = fov.sample(6_000_000, 70f, 20f, true);
        assertEquals(65.28761f, first, .0001f);
        assertEquals(first, fov.sample(6_000_000, 70f, 50f, true));
        assertEquals(first, fov.sample(6_000_000, 70f, 50f, true));
        float later = fov.sample(1_500_000_000, 70f, 50f, true);
        assertEquals(50f, later, .0005f);
        fov.clear();
        assertEquals(90f, fov.sample(2_000_000_000, 90f, 30f, true));
        assertEquals(30f, fov.sample(2_000_000_000, 90f, 30f, false));
    }

    private CameraFovProfile load(String json) {
        var display = JsonParser.parseString(json).getAsJsonObject();
        return CameraFovProfile.read(display, CameraFovProfile.preset(root, display));
    }
}
