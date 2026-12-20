package io.github.minsuho.taczport.fabric.gunpack;

import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;

enum HudCrosshair {
    EMPTY, DOT_1,
    CIRCLE_1, CIRCLE_2, CIRCLE_3,
    CROSS_1, CROSS_2, CROSS_3, CROSS_4, CROSS_5, CROSS_6,
    LINE_1, LINE_2, LINE_3,
    SQUARE_1, SQUARE_2, SQUARE_3, SQUARE_4, SQUARE_5, SQUARE_6,
    TRIDENT_1, TRIDENT_2;

    String textureId() {
        return "tacz:crosshair/normal/" + name().toLowerCase(Locale.ROOT);
    }

    static HudCrosshair read(Path config) {
        // Import only the existing Forge preference. Fresh Fabric installs need no file.
        try (var reader = Files.newBufferedReader(config)) {
            Object choice = new TomlParser().parse(reader).get("render.CrosshairType");
            if (choice instanceof String name) {
                return valueOf(name.toUpperCase(Locale.ROOT));
            }
        } catch (NoSuchFileException absent) {
            return DOT_1;
        } catch (IOException | ParsingException | IllegalArgumentException failure) {
            LoggerFactory.getLogger("taczport").warn("Ignoring TaCZ crosshair preference: {}", failure.toString());
        }
        return DOT_1;
    }
}
