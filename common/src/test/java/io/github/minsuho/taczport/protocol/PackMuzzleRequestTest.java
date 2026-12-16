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
    void repeatRouteUsesTheSameBytesButRequiresItsOwnAdvertisedChannel() {
        var action = new GlockProtocol.Request(SESSION, 4, 14, GlockProtocol.Action.AUTO_FIRE);
        var repeat = new PackMuzzleRequest(action, "tacz:aug");
        assertNotEquals(PackMuzzleRequest.CHANNEL, PackMuzzleRequest.AUTO_CHANNEL);
        assertArrayEquals(GlockProtocol.encode(action), Arrays.copyOf(repeat.encode(), GlockProtocol.ACTION_BYTES));
        assertEquals(repeat, PackMuzzleRequest.decodeAuto(repeat.encode()));
        assertNull(PackMuzzleRequest.decode(repeat.encode()));
        assertNull(PackMuzzleRequest.decodeAuto(new PackMuzzleRequest(
                new GlockProtocol.Request(SESSION, 4, 15, GlockProtocol.Action.FIRE), "tacz:aug").encode()));
        assertNull(PackMuzzleRequest.decodeAuto(new PackMuzzleRequest(action, "aug").encode()));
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
