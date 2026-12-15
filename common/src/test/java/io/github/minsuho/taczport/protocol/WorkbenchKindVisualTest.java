package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.WorkbenchKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkbenchKindVisualTest {
    @Test
    void roundTripsEachKindAndRemoval() {
        for (var kind : WorkbenchKind.values()) {
            var visual = new WorkbenchKindVisual(-29_999_984, -64, 29_999_984, kind);
            assertEquals(visual, WorkbenchKindVisual.decode(visual.encode()));
        }
    }

    @Test
    void oldChannelStillRejectsNewKinds() {
        assertNotEquals(WorkbenchVisual.CHANNEL, WorkbenchKindVisual.CHANNEL);
        for (var kind : new WorkbenchKind[]{WorkbenchKind.AMMO, WorkbenchKind.ATTACHMENT}) {
            var visual = new WorkbenchKindVisual(1, 2, 3, kind);
            assertThrows(IllegalArgumentException.class, () -> WorkbenchVisual.decode(visual.encode()));
        }
    }

    @Test
    void rejectsMalformedTypedPayloads() {
        assertThrows(IllegalArgumentException.class, () -> WorkbenchKindVisual.decode(new byte[12]));
        assertThrows(IllegalArgumentException.class, () -> WorkbenchKindVisual.decode(new byte[14]));
        byte[] invalidKind = new byte[WorkbenchKindVisual.BYTES];
        invalidKind[invalidKind.length - 1] = 4;
        assertThrows(IllegalArgumentException.class, () -> WorkbenchKindVisual.decode(invalidKind));
    }

    @Test
    void derivesKindsFromExistingServerBenchKeys() {
        assertEquals(WorkbenchKind.GUN, kindAt("block.taczport.gun_smith_table"));
        assertEquals(WorkbenchKind.AMMO, kindAt("block.taczport.ammo_workbench"));
        assertEquals(WorkbenchKind.ATTACHMENT, kindAt("block.taczport.attachment_workbench"));
        assertEquals(WorkbenchKind.NONE, kindAt("Ammo Workbench"));
        assertEquals(WorkbenchKind.NONE, kindAt("container.barrel"));
    }

    private static WorkbenchKind kindAt(String key) {
        return WorkbenchKind.forBench(WorkbenchCrafting.forBench(key));
    }
}
