package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpasSelectorTest {
    @Test
    void completesAtLastTransformKeyInsteadOfDeclaredPadding() {
        var animation = SpasSelector.read(JsonParser.parseString("""
                {"animation_length": 1.5,
                 "bones": {"pump": {"position": {"0": [0, 0, 0], "0.875": [0, 0, 1]}}},
                 "sound_effects": {"0.2083": {"effect": "tacz:selector"}}}
                """).getAsJsonObject());

        assertEquals(.875f, animation.duration());
    }

    @Test
    void includesAuthoredSoundKeysAndRejectsInvalidEnd() {
        var source = JsonParser.parseString("""
                {"animation_length": 1.5, "bones": {"pump": {"position": {"0.5": [0, 0, 0]}}},
                 "sound_effects": {"0.75": {"effect": "tacz:selector"}}}
                """).getAsJsonObject();

        assertEquals(.75f, SpasSelector.read(source).duration());
        source.getAsJsonObject("sound_effects").addProperty("NaN", "tacz:broken");
        assertThrows(IllegalArgumentException.class, () -> SpasSelector.read(source));
    }
}
