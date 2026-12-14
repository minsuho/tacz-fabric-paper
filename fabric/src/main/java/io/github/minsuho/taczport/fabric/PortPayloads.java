package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.protocol.PortProtocol;
import io.github.minsuho.taczport.protocol.PortProtocol.Hello;
import io.github.minsuho.taczport.protocol.PortProtocol.Welcome;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

final class PortPayloads {
    private PortPayloads() {
    }

    record HelloPayload(Hello hello) implements CustomPacketPayload {
        static final Type<HelloPayload> TYPE = new Type<>(Identifier.parse(PortProtocol.HELLO_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, HelloPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(PortProtocol.encodeHello(payload.hello())),
                buffer -> new HelloPayload(PortProtocol.decodeHello(readBytes(buffer, PortProtocol.HELLO_BYTES))
                        .orElseThrow(() -> new IllegalArgumentException("Malformed port hello")))
        );

        @Override
        public Type<HelloPayload> type() {
            return TYPE;
        }
    }

    record WelcomePayload(Welcome welcome) implements CustomPacketPayload {
        static final Type<WelcomePayload> TYPE = new Type<>(Identifier.parse(PortProtocol.WELCOME_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, WelcomePayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(PortProtocol.encodeWelcome(payload.welcome())),
                buffer -> new WelcomePayload(PortProtocol.decodeWelcome(readBytes(buffer, PortProtocol.WELCOME_MAX_BYTES))
                        .orElse(null))
        );

        @Override
        public Type<WelcomePayload> type() {
            return TYPE;
        }
    }

    private static byte[] readBytes(RegistryFriendlyByteBuf buffer, int maximum) {
        int length = buffer.readableBytes();
        if (length > maximum) {
            buffer.skipBytes(length);
            return new byte[0];
        }
        byte[] bytes = new byte[length];
        buffer.readBytes(bytes);
        return bytes;
    }
}
