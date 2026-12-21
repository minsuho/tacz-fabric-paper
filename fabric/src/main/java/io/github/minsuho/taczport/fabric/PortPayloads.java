package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.protocol.DryFireConfirmation;
import io.github.minsuho.taczport.protocol.HitFeedback;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import io.github.minsuho.taczport.protocol.InspectDrawHold;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.M4A1Impact;
import io.github.minsuho.taczport.protocol.M1014ReloadState;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import io.github.minsuho.taczport.protocol.PortProtocol;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest;
import io.github.minsuho.taczport.protocol.RefitClick;
import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.protocol.WorkbenchKindVisual;
import io.github.minsuho.taczport.protocol.WorkbenchVisual;
import io.github.minsuho.taczport.protocol.PortProtocol.Hello;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.protocol.PackMuzzleRequest;
import io.github.minsuho.taczport.protocol.PackObserverShot;
import io.github.minsuho.taczport.protocol.PortProtocol.Welcome;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

final class PortPayloads {
    private PortPayloads() {
    }

    record DryFireConfirmationPayload(DryFireConfirmation confirmation) implements CustomPacketPayload {
        static final Type<DryFireConfirmationPayload> TYPE = new Type<>(Identifier.parse(DryFireConfirmation.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, DryFireConfirmationPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.confirmation().encode()),
                buffer -> new DryFireConfirmationPayload(DryFireConfirmation.decode(readBytes(buffer, DryFireConfirmation.BYTES))));

        @Override
        public Type<DryFireConfirmationPayload> type() {
            return TYPE;
        }
    }

    record InspectDrawReadyPayload(InspectDrawReady ready) implements CustomPacketPayload {
        static final Type<InspectDrawReadyPayload> TYPE = new Type<>(Identifier.parse(InspectDrawReady.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, InspectDrawReadyPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.ready().encode()),
                buffer -> new InspectDrawReadyPayload(InspectDrawReady.decode(readBytes(buffer, InspectDrawReady.BYTES))));

        @Override
        public Type<InspectDrawReadyPayload> type() {
            return TYPE;
        }
    }

    record InspectDrawHoldPayload(InspectDrawHold hold) implements CustomPacketPayload {
        static final Type<InspectDrawHoldPayload> TYPE = new Type<>(Identifier.parse(InspectDrawHold.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, InspectDrawHoldPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.hold().encode()),
                buffer -> new InspectDrawHoldPayload(InspectDrawHold.decode(readBytes(buffer, InspectDrawHold.BYTES))));

        @Override
        public Type<InspectDrawHoldPayload> type() {
            return TYPE;
        }
    }

    record HitFeedbackPayload(Type<HitFeedbackPayload> type, HitFeedback feedback) implements CustomPacketPayload {
        static final Type<HitFeedbackPayload> TYPE = new Type<>(Identifier.parse(HitFeedback.CHANNEL));
        static final Type<HitFeedbackPayload> HEADSHOT = new Type<>(Identifier.parse(HitFeedback.HEADSHOT_CHANNEL));

        static StreamCodec<RegistryFriendlyByteBuf, HitFeedbackPayload> codec(Type<HitFeedbackPayload> type) {
            return StreamCodec.of(
                    (buffer, payload) -> buffer.writeBytes(payload.feedback().encode()),
                    buffer -> new HitFeedbackPayload(type, HitFeedback.decode(readBytes(buffer, 1))));
        }
    }

    record PackObserverShotPayload(PackObserverShot shot) implements CustomPacketPayload {
        static final Type<PackObserverShotPayload> TYPE = new Type<>(Identifier.parse(PackObserverShot.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, PackObserverShotPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.shot().encode()),
                buffer -> new PackObserverShotPayload(PackObserverShot.decode(readBytes(buffer, PackObserverShot.MAX_BYTES))));

        @Override
        public Type<PackObserverShotPayload> type() {
            return TYPE;
        }
    }

    record M1014ReloadPayload(M1014ReloadState state) implements CustomPacketPayload {
        static final Type<M1014ReloadPayload> TYPE = new Type<>(Identifier.parse(M1014ReloadState.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M1014ReloadPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new M1014ReloadPayload(M1014ReloadState.decode(readBytes(buffer, M1014ReloadState.BYTES))));

        @Override
        public Type<M1014ReloadPayload> type() {
            return TYPE;
        }
    }

    record Taurus943ReloadPayload(M1014ReloadState state) implements CustomPacketPayload {
        static final Type<Taurus943ReloadPayload> TYPE = new Type<>(Identifier.parse(M1014ReloadState.TAURUS_943_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, Taurus943ReloadPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new Taurus943ReloadPayload(M1014ReloadState.decodeTaurus943(readBytes(buffer, M1014ReloadState.BYTES))));

        @Override
        public Type<Taurus943ReloadPayload> type() {
            return TYPE;
        }
    }

    record M4A1ImpactPayload(M4A1Impact impact) implements CustomPacketPayload {
        static final Type<M4A1ImpactPayload> TYPE = new Type<>(Identifier.parse(M4A1Impact.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M4A1ImpactPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.impact().encode()),
                buffer -> new M4A1ImpactPayload(M4A1Impact.decode(readBytes(buffer, M4A1Impact.BYTES))));

        @Override
        public Type<M4A1ImpactPayload> type() {
            return TYPE;
        }
    }

    record Kar98MotionPayload(Kar98Motion state) implements CustomPacketPayload {
        static final Type<Kar98MotionPayload> TYPE = new Type<>(Identifier.parse(Kar98Motion.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, Kar98MotionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new Kar98MotionPayload(Kar98Motion.decode(readBytes(buffer, Kar98Motion.BYTES))));

        @Override
        public Type<Kar98MotionPayload> type() {
            return TYPE;
        }
    }

    record Spas12MotionPayload(Kar98Motion state) implements CustomPacketPayload {
        static final Type<Spas12MotionPayload> TYPE = new Type<>(Identifier.parse(Kar98Motion.SPAS_12_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, Spas12MotionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new Spas12MotionPayload(Kar98Motion.decodeSpas12(readBytes(buffer, Kar98Motion.BYTES))));

        @Override
        public Type<Spas12MotionPayload> type() {
            return TYPE;
        }
    }

    record M1897MotionPayload(Kar98Motion state) implements CustomPacketPayload {
        static final Type<M1897MotionPayload> TYPE = new Type<>(Identifier.parse(Kar98Motion.M1897_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M1897MotionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new M1897MotionPayload(Kar98Motion.decodeM870(readBytes(buffer, Kar98Motion.BYTES))));

        @Override
        public Type<M1897MotionPayload> type() {
            return TYPE;
        }
    }

    record M1866MotionPayload(Kar98Motion state) implements CustomPacketPayload {
        static final Type<M1866MotionPayload> TYPE = new Type<>(Identifier.parse(Kar98Motion.M1866_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M1866MotionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new M1866MotionPayload(Kar98Motion.decodeM1866(readBytes(buffer, Kar98Motion.BYTES))));

        @Override
        public Type<M1866MotionPayload> type() {
            return TYPE;
        }
    }

    record M870MotionPayload(Kar98Motion state) implements CustomPacketPayload {
        static final Type<M870MotionPayload> TYPE = new Type<>(Identifier.parse(Kar98Motion.M870_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M870MotionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                buffer -> new M870MotionPayload(Kar98Motion.decodeM870(readBytes(buffer, Kar98Motion.BYTES))));

        @Override
        public Type<M870MotionPayload> type() {
            return TYPE;
        }
    }

    record WorkbenchVisualPayload(WorkbenchVisual visual) implements CustomPacketPayload {
        static final Type<WorkbenchVisualPayload> TYPE = new Type<>(Identifier.parse(WorkbenchVisual.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchVisualPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.visual().encode()),
                buffer -> new WorkbenchVisualPayload(WorkbenchVisual.decode(readBytes(buffer, WorkbenchVisual.BYTES))));

        @Override
        public Type<WorkbenchVisualPayload> type() {
            return TYPE;
        }
    }

    record WorkbenchKindVisualPayload(WorkbenchKindVisual visual) implements CustomPacketPayload {
        static final Type<WorkbenchKindVisualPayload> TYPE = new Type<>(Identifier.parse(WorkbenchKindVisual.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchKindVisualPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.visual().encode()),
                buffer -> new WorkbenchKindVisualPayload(WorkbenchKindVisual.decode(
                        readBytes(buffer, WorkbenchKindVisual.BYTES))));

        @Override
        public Type<WorkbenchKindVisualPayload> type() {
            return TYPE;
        }
    }

    record CraftClickPayload(CraftClick request) implements CustomPacketPayload {
        static final Type<CraftClickPayload> TYPE = new Type<>(Identifier.parse(CraftClick.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, CraftClickPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.request().encode()),
                buffer -> new CraftClickPayload(CraftClick.decode(readBytes(buffer, CraftClick.BYTES))));

        @Override
        public Type<CraftClickPayload> type() {
            return TYPE;
        }
    }

    record ScoutZoomPayload(ScoutZoomRequest request) implements CustomPacketPayload {
        static final Type<ScoutZoomPayload> TYPE = new Type<>(Identifier.parse(ScoutZoomRequest.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, ScoutZoomPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.request().encode()),
                buffer -> new ScoutZoomPayload(ScoutZoomRequest.decode(readBytes(buffer, ScoutZoomRequest.BYTES))));

        @Override
        public Type<ScoutZoomPayload> type() {
            return TYPE;
        }
    }

    record RefitClickPayload(RefitClick request) implements CustomPacketPayload {
        static final Type<RefitClickPayload> TYPE = new Type<>(Identifier.parse(RefitClick.CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, RefitClickPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.request().encode()),
                buffer -> new RefitClickPayload(RefitClick.decode(readBytes(buffer, RefitClick.BYTES))));

        @Override
        public Type<RefitClickPayload> type() {
            return TYPE;
        }
    }

    record RefitLaserLayoutPayload() implements CustomPacketPayload {
        static final Type<RefitLaserLayoutPayload> TYPE = new Type<>(Identifier.parse(RefitClick.LASER_LAYOUT_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, RefitLaserLayoutPayload> CODEC =
                StreamCodec.unit(new RefitLaserLayoutPayload());

        @Override
        public Type<RefitLaserLayoutPayload> type() {
            return TYPE;
        }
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

    record GlockActionPayload(GlockProtocol.Request request) implements CustomPacketPayload {
        static final Type<GlockActionPayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.ACTION_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, GlockActionPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encode(payload.request())),
                buffer -> new GlockActionPayload(GlockProtocol.request(readBytes(buffer, GlockProtocol.ACTION_BYTES)))
        );

        @Override
        public Type<GlockActionPayload> type() {
            return TYPE;
        }
    }

    record GlockStatePayload(GlockProtocol.Snapshot snapshot) implements CustomPacketPayload {
        static final Type<GlockStatePayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.STATE_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, GlockStatePayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encode(payload.snapshot())),
                buffer -> new GlockStatePayload(GlockProtocol.snapshot(readBytes(buffer, GlockProtocol.STATE_BYTES)))
        );

        @Override
        public Type<GlockStatePayload> type() {
            return TYPE;
        }
    }

    record GlockEmptyReloadPayload(GlockProtocol.Snapshot snapshot) implements CustomPacketPayload {
        static final Type<GlockEmptyReloadPayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.EMPTY_RELOAD_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, GlockEmptyReloadPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encode(payload.snapshot())),
                buffer -> new GlockEmptyReloadPayload(GlockProtocol.emptyObserverReload(readBytes(buffer, GlockProtocol.STATE_BYTES)))
        );

        @Override
        public Type<GlockEmptyReloadPayload> type() {
            return TYPE;
        }
    }

    record GlockCancelReloadPayload(GlockProtocol.Snapshot snapshot) implements CustomPacketPayload {
        static final Type<GlockCancelReloadPayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.CANCEL_RELOAD_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, GlockCancelReloadPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encode(payload.snapshot())),
                buffer -> new GlockCancelReloadPayload(GlockProtocol.cancelledReload(readBytes(buffer, GlockProtocol.STATE_BYTES)))
        );

        @Override
        public Type<GlockCancelReloadPayload> type() {
            return TYPE;
        }
    }

    record GlockAudioPayload(GlockProtocol.AudioState state) implements CustomPacketPayload {
        static final Type<GlockAudioPayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.AUDIO_STATE_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, GlockAudioPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encodeAudio(
                        GlockProtocol.encode(payload.state().snapshot()), payload.state().cue())),
                buffer -> new GlockAudioPayload(GlockProtocol.audioState(readBytes(buffer, GlockProtocol.AUDIO_STATE_BYTES)))
        );

        @Override
        public Type<GlockAudioPayload> type() {
            return TYPE;
        }
    }

    record M4A1ModePayload(GlockProtocol.ModeState state) implements CustomPacketPayload {
        static final Type<M4A1ModePayload> TYPE = new Type<>(Identifier.parse(GlockProtocol.M4A1_MODE_CHANNEL));
        static final StreamCodec<RegistryFriendlyByteBuf, M4A1ModePayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(GlockProtocol.encode(payload.state())),
                buffer -> new M4A1ModePayload(GlockProtocol.modeState(readBytes(buffer, GlockProtocol.MODE_BYTES)))
        );

        @Override
        public Type<M4A1ModePayload> type() {
            return TYPE;
        }
    }

    record PackMuzzlePayload(Type<PackMuzzlePayload> type, PackMuzzleRequest request) implements CustomPacketPayload {
        static final Type<PackMuzzlePayload> TYPE = new Type<>(Identifier.parse(PackMuzzleRequest.CHANNEL));
        static final Type<PackMuzzlePayload> AUTO = new Type<>(Identifier.parse(PackMuzzleRequest.AUTO_CHANNEL));

        static StreamCodec<RegistryFriendlyByteBuf, PackMuzzlePayload> codec(Type<PackMuzzlePayload> type) {
            return StreamCodec.of(
                    (buffer, payload) -> buffer.writeBytes(payload.request().encode()),
                    buffer -> {
                        byte[] bytes = readBytes(buffer, PackMuzzleRequest.MAX_BYTES);
                        return new PackMuzzlePayload(type, type == AUTO
                                ? PackMuzzleRequest.decodeAuto(bytes) : PackMuzzleRequest.decode(bytes));
                    });
        }
    }

    record PackGunStatePayload(Type<PackGunStatePayload> type, PackGunState state) implements CustomPacketPayload {
        static final Type<PackGunStatePayload> TYPE = new Type<>(Identifier.parse(PackGunState.CHANNEL));
        static final Type<PackGunStatePayload> SCAR_CANCEL = new Type<>(Identifier.parse(PackGunState.SCAR_CANCEL_CHANNEL));
        static final Type<PackGunStatePayload> MUZZLE = new Type<>(Identifier.parse(PackGunState.MUZZLE_CHANNEL));
        static final Type<PackGunStatePayload> BOLT = new Type<>(Identifier.parse(PackGunState.BOLT_CHANNEL));

        static StreamCodec<RegistryFriendlyByteBuf, PackGunStatePayload> codec(Type<PackGunStatePayload> type) {
            return StreamCodec.of(
                    (buffer, payload) -> buffer.writeBytes(payload.state().encode()),
                    buffer -> new PackGunStatePayload(type, PackGunState.decode(readBytes(buffer, PackGunState.MAX_BYTES))));
        }
    }

    record GunPayload(Type<GunPayload> type, GlockProtocol.AudioState state) implements CustomPacketPayload {
        static final Type<GunPayload> GLOCK_MUZZLE = new Type<>(Identifier.parse(GlockProtocol.GLOCK_MUZZLE_SHOT_CHANNEL));
        static final Map<GunType, Channels> CHANNELS;

        static {
            var channels = new HashMap<GunType, Channels>();
            GlockProtocol.GUN_CHANNELS.forEach((gunType, ids) -> channels.put(gunType, new Channels(
                    new Type<>(Identifier.parse(ids.state())), new Type<>(Identifier.parse(ids.audio())),
                    ids.muzzle() == null ? null : new Type<>(Identifier.parse(ids.muzzle())))));
            CHANNELS = Map.copyOf(channels);
        }

        record Channels(Type<GunPayload> state, Type<GunPayload> audio, Type<GunPayload> muzzle) {
        }

        static StreamCodec<RegistryFriendlyByteBuf, GunPayload> codec(Type<GunPayload> type, GunType gunType) {
            return StreamCodec.of(
                    (buffer, payload) -> buffer.writeBytes(GlockProtocol.encodeGunState(
                            payload.state().snapshot(), payload.state().cue())),
                    buffer -> new GunPayload(type, GlockProtocol.gunState(
                            readBytes(buffer, GlockProtocol.AUDIO_STATE_BYTES), gunType)));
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
