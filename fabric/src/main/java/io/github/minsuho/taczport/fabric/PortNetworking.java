package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class PortNetworking implements ModInitializer {
    @Override
    public void onInitialize() {
        var inbound = PayloadTypeRegistry.serverboundPlay();
        inbound.register(PortPayloads.HelloPayload.TYPE, PortPayloads.HelloPayload.CODEC);
        inbound.register(PortPayloads.GlockActionPayload.TYPE, PortPayloads.GlockActionPayload.CODEC);
        inbound.register(PortPayloads.DryFireConfirmationPayload.TYPE, PortPayloads.DryFireConfirmationPayload.CODEC);
        inbound.register(PortPayloads.PackMuzzlePayload.TYPE, PortPayloads.PackMuzzlePayload.codec(PortPayloads.PackMuzzlePayload.TYPE));
        inbound.register(PortPayloads.PackMuzzlePayload.AUTO, PortPayloads.PackMuzzlePayload.codec(PortPayloads.PackMuzzlePayload.AUTO));
        inbound.register(PortPayloads.ScoutZoomPayload.TYPE, PortPayloads.ScoutZoomPayload.CODEC);
        inbound.register(PortPayloads.RefitClickPayload.TYPE, PortPayloads.RefitClickPayload.CODEC);
        inbound.register(PortPayloads.CraftClickPayload.TYPE, PortPayloads.CraftClickPayload.CODEC);
        var outbound = PayloadTypeRegistry.clientboundPlay();
        outbound.register(PortPayloads.DryFireConfirmationPayload.TYPE, PortPayloads.DryFireConfirmationPayload.CODEC);
        outbound.register(PortPayloads.InspectDrawReadyPayload.TYPE, PortPayloads.InspectDrawReadyPayload.CODEC);
        outbound.register(PortPayloads.InspectDrawHoldPayload.TYPE, PortPayloads.InspectDrawHoldPayload.CODEC);
        outbound.register(PortPayloads.HitFeedbackPayload.TYPE, PortPayloads.HitFeedbackPayload.codec(PortPayloads.HitFeedbackPayload.TYPE));
        outbound.register(PortPayloads.HitFeedbackPayload.HEADSHOT, PortPayloads.HitFeedbackPayload.codec(PortPayloads.HitFeedbackPayload.HEADSHOT));
        outbound.register(PortPayloads.RefitLaserLayoutPayload.TYPE, PortPayloads.RefitLaserLayoutPayload.CODEC);
        outbound.register(PortPayloads.PackGunStatePayload.TYPE, PortPayloads.PackGunStatePayload.codec(PortPayloads.PackGunStatePayload.TYPE));
        outbound.register(PortPayloads.PackGunStatePayload.SCAR_CANCEL, PortPayloads.PackGunStatePayload.codec(PortPayloads.PackGunStatePayload.SCAR_CANCEL));
        outbound.register(PortPayloads.PackGunStatePayload.MUZZLE, PortPayloads.PackGunStatePayload.codec(PortPayloads.PackGunStatePayload.MUZZLE));
        outbound.register(PortPayloads.PackGunStatePayload.BOLT, PortPayloads.PackGunStatePayload.codec(PortPayloads.PackGunStatePayload.BOLT));
        outbound.register(PortPayloads.M1014ReloadPayload.TYPE, PortPayloads.M1014ReloadPayload.CODEC);
        outbound.register(PortPayloads.Taurus943ReloadPayload.TYPE, PortPayloads.Taurus943ReloadPayload.CODEC);
        outbound.register(PortPayloads.Kar98MotionPayload.TYPE, PortPayloads.Kar98MotionPayload.CODEC);
        outbound.register(PortPayloads.M870MotionPayload.TYPE, PortPayloads.M870MotionPayload.CODEC);
        outbound.register(PortPayloads.M1897MotionPayload.TYPE, PortPayloads.M1897MotionPayload.CODEC);
        outbound.register(PortPayloads.M1866MotionPayload.TYPE, PortPayloads.M1866MotionPayload.CODEC);
        outbound.register(PortPayloads.Spas12MotionPayload.TYPE, PortPayloads.Spas12MotionPayload.CODEC);
        outbound.register(PortPayloads.PackObserverShotPayload.TYPE, PortPayloads.PackObserverShotPayload.CODEC);
        outbound.register(PortPayloads.M4A1ImpactPayload.TYPE, PortPayloads.M4A1ImpactPayload.CODEC);
        outbound.register(PortPayloads.WorkbenchVisualPayload.TYPE, PortPayloads.WorkbenchVisualPayload.CODEC);
        outbound.register(PortPayloads.WorkbenchKindVisualPayload.TYPE, PortPayloads.WorkbenchKindVisualPayload.CODEC);
        outbound.register(PortPayloads.WelcomePayload.TYPE, PortPayloads.WelcomePayload.CODEC);
        outbound.register(PortPayloads.GlockStatePayload.TYPE, PortPayloads.GlockStatePayload.CODEC);
        outbound.register(PortPayloads.GlockEmptyReloadPayload.TYPE, PortPayloads.GlockEmptyReloadPayload.CODEC);
        outbound.register(PortPayloads.GlockCancelReloadPayload.TYPE, PortPayloads.GlockCancelReloadPayload.CODEC);
        outbound.register(PortPayloads.GlockAudioPayload.TYPE, PortPayloads.GlockAudioPayload.CODEC);
        outbound.register(PortPayloads.M4A1ModePayload.TYPE, PortPayloads.M4A1ModePayload.CODEC);
        var glockMuzzle = PortPayloads.GunPayload.GLOCK_MUZZLE;
        outbound.register(glockMuzzle, PortPayloads.GunPayload.codec(glockMuzzle, GunType.GLOCK_17));
        PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) -> {
            outbound.register(channels.state(), PortPayloads.GunPayload.codec(channels.state(), gunType));
            outbound.register(channels.audio(), PortPayloads.GunPayload.codec(channels.audio(), gunType));
            if (channels.muzzle() != null) {
                outbound.register(channels.muzzle(), PortPayloads.GunPayload.codec(channels.muzzle(), gunType));
            }
        });
        GlockSingleplayer.register();
        FabricWorkbench.register();
    }
}
