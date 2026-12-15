package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static io.github.minsuho.taczport.protocol.M4A1Impact.Face.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class M4A1ImpactTest {
    @Test
    void roundTripsApprovedFacesAtNegativeWorldCoordinates() {
        var impacts = new M4A1Impact[]{
                M4A1Impact.at(-21, -59, -7, DOWN, -20.75, -59, -6.6),
                M4A1Impact.at(-21, -59, -7, UP, -20.75, -58, -6.6),
                M4A1Impact.at(-21, -59, -7, NORTH, -20.75, -58.5, -7),
                M4A1Impact.at(-21, -59, -7, SOUTH, -20.75, -58.5, -6),
                M4A1Impact.at(-21, -59, -7, WEST, -21, -58.5, -6.6),
                M4A1Impact.at(-21, -59, -7, EAST, -20, -58.5, -6.6)
        };
        for (var impact : impacts) {
            assertNotNull(impact);
            assertEquals(impact, M4A1Impact.decode(impact.encode()));
        }
    }

    @Test
    void rejectsInteriorHitsAndMalformedPayloads() {
        assertNull(M4A1Impact.at(0, 1, 2, UP, 0.5, 1.5, 2.5));
        assertNull(M4A1Impact.at(0, 1, 2, SOUTH, 0.5, 0.9, 3));
        byte[] payload = M4A1Impact.at(0, 1, 2, UP, 0.5, 2, 2.5).encode();
        assertNull(M4A1Impact.decode(new byte[payload.length - 1]));
        ByteBuffer.wrap(payload).putFloat(13, Float.NaN);
        assertNull(M4A1Impact.decode(payload));
        ByteBuffer.wrap(payload).putFloat(13, 0.5f).put(12, (byte) 42);
        assertNull(M4A1Impact.decode(payload));
    }
}
