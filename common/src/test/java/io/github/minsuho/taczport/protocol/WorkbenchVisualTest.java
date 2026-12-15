package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkbenchVisualTest {
    @Test
    void roundTripsPlacementAndRemovalAtWorldCoordinates() {
        for (boolean installed : new boolean[]{true, false}) {
            var visual = new WorkbenchVisual(-29_999_984, -64, 29_999_984, installed);
            assertEquals(visual, WorkbenchVisual.decode(visual.encode()));
        }
    }

    @Test
    void rejectsInvalidMarkerLengthsAndValues() {
        assertThrows(IllegalArgumentException.class, () -> WorkbenchVisual.decode(new byte[WorkbenchVisual.BYTES - 1]));
        assertThrows(IllegalArgumentException.class, () -> WorkbenchVisual.decode(new byte[WorkbenchVisual.BYTES + 1]));
        byte[] invalidFlag = new byte[WorkbenchVisual.BYTES];
        invalidFlag[invalidFlag.length - 1] = 2;
        assertThrows(IllegalArgumentException.class, () -> WorkbenchVisual.decode(invalidFlag));
    }
}
