package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.protocol.ScoutZoomRequest.Marker;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ScoutZoomRequestTest {
    private static final UUID SESSION = UUID.fromString("e2397dbf-b191-487a-ba38-0f6594338696");

    @Test
    void codecValidatesSelectionAndHotbarSlotWithoutChangingExistingPackets() {
        var revision = Marker.create(0).revision();
        var request = new ScoutZoomRequest(SESSION, 15, 8, revision, 1);
        assertEquals(request, ScoutZoomRequest.decode(request.encode()));
        assertNull(ScoutZoomRequest.decode(Arrays.copyOf(request.encode(), ScoutZoomRequest.BYTES - 1)));
        assertNull(ScoutZoomRequest.decode(Arrays.copyOf(request.encode(), ScoutZoomRequest.BYTES + 1)));
        assertNull(ScoutZoomRequest.decode(new ScoutZoomRequest(SESSION, 15, 9, revision, 1).encode()));
        assertNull(ScoutZoomRequest.decode(new ScoutZoomRequest(SESSION, 15, 0, revision, -1).encode()));
        var thirdView = new ScoutZoomRequest(SESSION, 15, 0, revision, 2);
        assertEquals(thirdView, ScoutZoomRequest.decode(thirdView.encode()));
        assertNull(ScoutZoomRequest.decode(new ScoutZoomRequest(SESSION, 15, 0, revision, 3).encode()));
    }

    @Test
    void thirdViewRequiresTheMatchingAttachmentAndThreeViewDefinition() {
        var alternate = Marker.create(1);
        var request = new ScoutZoomRequest(SESSION, 15, 0, alternate.revision(), 2);
        assertTrue(request.changes(alternate, 1, GunPackCatalog.MK5HD_ID));
        assertTrue(request.changes(alternate, 1, GunPackCatalog.LPVO_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.SCOUT_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.ELCAN_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.HAMR_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.VUDU_ID));
        assertTrue(request.changes(alternate, 1, GunPackCatalog.AMG_10_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.XM157_ID));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.REAP_IR_ID));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.VUDU_ID, 2));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.XL50_ID));
        assertEquals(1, ScoutZoomRequest.savedSelection(GunPackCatalog.HAMR_ID, 1));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.HAMR_ID, 2));
        assertEquals(1, ScoutZoomRequest.savedSelection(GunPackCatalog.ELCAN_ID, 1));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.ELCAN_ID, 2));
        assertFalse(request.changes(alternate, 1, GunPackCatalog.MK4ERT_ID));
        assertFalse(request.changes(Marker.create(1), 1, GunPackCatalog.MK5HD_ID));
        assertFalse(request.changes(Marker.create(1), 1, GunPackCatalog.LPVO_ID));
        var third = Marker.create(2);
        assertEquals(third, Marker.read(List.of(third.value())));
        assertEquals(2, Marker.selection(List.of(third.value())));
        assertEquals(2, ScoutZoomRequest.savedSelection(GunPackCatalog.MK5HD_ID, 2));
        assertEquals(2, ScoutZoomRequest.savedSelection(GunPackCatalog.LPVO_ID, 2));
        assertEquals(2, ScoutZoomRequest.savedSelection(GunPackCatalog.AMG_10_ID, 2));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.AMG_10_ID, 3));
        assertEquals(1, ScoutZoomRequest.savedSelection(GunPackCatalog.XM157_ID, 1));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.XM157_ID, 2));
        assertEquals(1, ScoutZoomRequest.savedSelection(GunPackCatalog.REAP_IR_ID, 1));
        assertEquals(0, ScoutZoomRequest.savedSelection(GunPackCatalog.REAP_IR_ID, 2));
    }

    @Test
    void onlyTheCurrentAttachmentRevisionCanChangeTheStoredSelection() {
        var original = Marker.create(0);
        var request = new ScoutZoomRequest(SESSION, 15, 0, original.revision(), 1);
        assertTrue(request.changes(original, 0));
        assertFalse(request.changes(original, 1));
        assertFalse(request.changes(null, 0));
        assertFalse(request.changes(Marker.create(0), 0));
        var updated = Marker.create(1);
        assertFalse(request.changes(updated, 1));
        var returnToDefault = new ScoutZoomRequest(SESSION, 15, 0, updated.revision(), 0);
        assertTrue(returnToDefault.changes(updated, 1));
        assertFalse(request.changes(Marker.create(0), 0));
    }

    @Test
    void inventoryMarkerCanBeReplacedAndRemovedWithoutChangingOtherModelData() {
        var original = Marker.create(0);
        var markers = new ArrayList<>(List.of("tacz:fn_fal", "tacz:scope_standard_8x", original.value()));
        assertEquals(original, Marker.read(markers));
        assertFalse(Marker.alternate(markers));
        var updated = Marker.create(1);
        Marker.replace(markers, updated);
        assertEquals(updated, Marker.read(markers));
        assertTrue(Marker.alternate(markers));
        Marker.replace(markers, null);
        assertEquals(List.of("tacz:fn_fal", "tacz:scope_standard_8x"), markers);
        assertNull(Marker.read(markers));
        assertEquals(0, ScoutZoomRequest.savedSelection(-1));
        assertEquals(0, ScoutZoomRequest.savedSelection(2));
    }
}
