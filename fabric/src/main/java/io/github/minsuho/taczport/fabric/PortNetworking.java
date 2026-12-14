package io.github.minsuho.taczport.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class PortNetworking implements ModInitializer {
    @Override
    public void onInitialize() {
        var inbound = PayloadTypeRegistry.serverboundPlay();
        inbound.register(PortPayloads.HelloPayload.TYPE, PortPayloads.HelloPayload.CODEC);
        inbound.register(PortPayloads.GlockActionPayload.TYPE, PortPayloads.GlockActionPayload.CODEC);
        var outbound = PayloadTypeRegistry.clientboundPlay();
        outbound.register(PortPayloads.WelcomePayload.TYPE, PortPayloads.WelcomePayload.CODEC);
        outbound.register(PortPayloads.GlockStatePayload.TYPE, PortPayloads.GlockStatePayload.CODEC);
        outbound.register(PortPayloads.GlockEmptyReloadPayload.TYPE, PortPayloads.GlockEmptyReloadPayload.CODEC);
        outbound.register(PortPayloads.GlockCancelReloadPayload.TYPE, PortPayloads.GlockCancelReloadPayload.CODEC);
        outbound.register(PortPayloads.GlockAudioPayload.TYPE, PortPayloads.GlockAudioPayload.CODEC);
        PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) -> {
            outbound.register(channels.state(), PortPayloads.GunPayload.codec(channels.state(), gunType));
            outbound.register(channels.audio(), PortPayloads.GunPayload.codec(channels.audio(), gunType));
        });
        GlockSingleplayer.register();
    }
}
