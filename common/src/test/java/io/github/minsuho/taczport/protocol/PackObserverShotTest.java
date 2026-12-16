package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PackObserverShotTest {
    @Test
    void roundTripsOnlyVisualDataAndKeepsNamespacesSeparate() {
        var north = new PackObserverShot(17, "north:trainer", -12.75, 64.5, 31.125);
        var south = new PackObserverShot(17, "south:trainer", -12.75, 64.5, 31.125);
        assertEquals(north, PackObserverShot.decode(north.encode()));
        assertEquals(south, PackObserverShot.decode(south.encode()));
        assertEquals(Integer.BYTES + 3 * Double.BYTES + north.id().length(), north.encode().length);
        assertFalse(Arrays.equals(north.encode(), south.encode()));
    }

    @Test
    void rejectsMalformedVisualsAndCoordinates() {
        assertNull(PackObserverShot.decode(new byte[Integer.BYTES + 3 * Double.BYTES]));
        assertNull(PackObserverShot.decode(new byte[PackObserverShot.MAX_BYTES + 1]));
        assertNull(PackObserverShot.decode(new PackObserverShot(1, "trainer", 0, 0, 0).encode()));
        assertNull(PackObserverShot.decode(new PackObserverShot(1, "north:trainer", 0, Double.NaN, 0).encode()));
        assertNull(PackObserverShot.decode(new PackObserverShot(0, "north:trainer", 0, 0, 0).encode()));
    }
}
