package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public final class PortProtocol {
    public static final String NAMESPACE = "taczport";
    public static final String HELLO_CHANNEL = NAMESPACE + ":hello";
    public static final String WELCOME_CHANNEL = NAMESPACE + ":welcome";
    public static final int VERSION = 1;

    public static final int HELLO_BYTES = Integer.BYTES + Long.BYTES;
    private static final int WELCOME_HEADER_BYTES = HELLO_BYTES + 2 * Long.BYTES + 2;
    private static final int GAME_VERSION_MAX_BYTES = 64;
    public static final int WELCOME_MAX_BYTES = WELCOME_HEADER_BYTES + GAME_VERSION_MAX_BYTES;

    private PortProtocol() {
    }

    public record Hello(int protocol, long nonce) {
    }

    public record Welcome(int protocol, long nonce, UUID serverSession, String gameVersion, boolean packsSupported) {
    }

    public static byte[] encodeHello(Hello hello) {
        return ByteBuffer.allocate(HELLO_BYTES).putInt(hello.protocol()).putLong(hello.nonce()).array();
    }

    public static Optional<Hello> decodeHello(byte[] bytes) {
        if (bytes.length != HELLO_BYTES) {
            return Optional.empty();
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        return Optional.of(new Hello(buffer.getInt(), buffer.getLong()));
    }

    public static byte[] encodeWelcome(Welcome welcome) {
        byte[] gameVersion = welcome.gameVersion().getBytes(StandardCharsets.UTF_8);
        if (gameVersion.length == 0 || gameVersion.length > GAME_VERSION_MAX_BYTES) {
            throw new IllegalArgumentException("Game version must occupy 1 to 64 UTF-8 bytes");
        }

        return ByteBuffer.allocate(WELCOME_HEADER_BYTES + gameVersion.length)
                .putInt(welcome.protocol())
                .putLong(welcome.nonce())
                .putLong(welcome.serverSession().getMostSignificantBits())
                .putLong(welcome.serverSession().getLeastSignificantBits())
                .put((byte) (welcome.packsSupported() ? 1 : 0))
                .put((byte) gameVersion.length)
                .put(gameVersion)
                .array();
    }

    public static Optional<Welcome> decodeWelcome(byte[] bytes) {
        if (bytes.length <= WELCOME_HEADER_BYTES || bytes.length > WELCOME_MAX_BYTES) {
            return Optional.empty();
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        int protocol = buffer.getInt();
        long nonce = buffer.getLong();
        UUID serverSession = new UUID(buffer.getLong(), buffer.getLong());
        byte packsSupported = buffer.get();
        int versionLength = Byte.toUnsignedInt(buffer.get());
        if ((packsSupported != 0 && packsSupported != 1) || versionLength != buffer.remaining()) {
            return Optional.empty();
        }

        byte[] gameVersion = new byte[versionLength];
        buffer.get(gameVersion);
        return Optional.of(new Welcome(protocol, nonce, serverSession,
                new String(gameVersion, StandardCharsets.UTF_8), packsSupported == 1));
    }
}
