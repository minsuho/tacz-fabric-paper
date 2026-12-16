package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PackMuzzleRequestTest {
    private static final UUID SESSION = UUID.fromString("e2397dbf-b191-487a-ba38-0f6594338696");

    @Test
    void fullPackIdentityAndFireAuthorizationRoundTrip() {
        var fire = new GlockProtocol.Request(SESSION, 4, 12, GlockProtocol.Action.FIRE);
        var north = new PackMuzzleRequest(fire, "north:trainer");
        var south = new PackMuzzleRequest(fire, "south:trainer");
        assertArrayEquals(GlockProtocol.encode(fire), Arrays.copyOf(north.encode(), GlockProtocol.ACTION_BYTES));
        assertEquals(north, PackMuzzleRequest.decode(north.encode()));
        assertEquals(south, PackMuzzleRequest.decode(south.encode()));
        assertFalse(Arrays.equals(north.encode(), south.encode()));
    }

    @Test
    void optionalFireRouteRejectsOtherActionsAndMalformedIdentities() {
        var reload = new GlockProtocol.Request(SESSION, 4, 12, GlockProtocol.Action.RELOAD);
        assertNull(PackMuzzleRequest.decode(new PackMuzzleRequest(reload, "tacz:scar_mk20").encode()));
        var fire = new GlockProtocol.Request(SESSION, 4, 12, GlockProtocol.Action.FIRE);
        assertNull(PackMuzzleRequest.decode(GlockProtocol.encode(fire)));
        assertNull(PackMuzzleRequest.decode(new PackMuzzleRequest(fire, "trainer").encode()));
        assertNull(PackMuzzleRequest.decode(new PackMuzzleRequest(fire, "north:" + "a".repeat(PackMuzzleRequest.MAX_BYTES)).encode()));
    }
}
