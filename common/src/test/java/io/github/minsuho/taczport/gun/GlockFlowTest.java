package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.PortProtocol;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GlockFlowTest {
    private final UUID id = UUID.randomUUID();

    @Test
    void deagleKeepsItsOwnCapacityAndReloadWindow() {
        GlockState initial = new GlockState(id, 6, true, GunType.DEAGLE);
        assertEquals(new GlockState(id, 7, true, GunType.DEAGLE), initial.fire().load(2));
        assertThrows(IllegalArgumentException.class, () -> initial.load(2));
        assertEquals(new GlockState(id, 6, true, GunType.DEAGLE),
                new GlockState(id, 0, false, GunType.DEAGLE).load(7));
        var window = new GlockActionWindow(0, GunType.DEAGLE);
        window.beginReload(10, false);
        assertFalse(window.takeFeed(33));
        assertTrue(window.takeFeed(34));
        assertFalse(window.takeFeed(35));
        assertFalse(window.ready(42));
        assertTrue(window.ready(43));
    }

    @Test
    void deagleUsesAnOptInStateChannelWithItsOwnMagazineLimit() {
        var reload = new GlockProtocol.Snapshot(id, 5, 7, 0, 14, false, false, true, Effect.RELOAD);
        var cue = GlockProtocol.AudioCue.EMPTY_RELOAD;
        assertEquals(new GlockProtocol.AudioState(reload, cue),
                GlockProtocol.gunState(GlockProtocol.encodeGunState(reload, cue), GunType.DEAGLE));
        var glock = new GlockProtocol.Snapshot(id, 4, 7, 16, 34, true, false, false, Effect.NONE);
        assertEquals(glock, GlockProtocol.snapshot(GlockProtocol.encode(glock)));
        assertNull(GlockProtocol.gunState(GlockProtocol.encode(glock), GunType.DEAGLE));
        assertEquals(new GlockProtocol.AudioState(reload, null),
                GlockProtocol.gunState(GlockProtocol.encodeGunState(reload, null), GunType.DEAGLE));
    }

    @Test
    void m4a1UsesItsOwnMagazineAndReloadTiming() {
        GunType rifle = GunType.M4A1;
        assertSame(rifle, GunType.fromStorageTag(3));
        assertEquals(AmmoType.NATO_556, rifle.ammoType);
        var loaded = new GlockState(id, 29, true, rifle);
        assertEquals(new GlockState(id, 28, true, rifle), loaded.fire());
        assertEquals(new GlockState(id, 30, true, rifle), loaded.fire().load(2));
        assertEquals(loaded, new GlockState(id, 0, false, rifle).load(30));
        var window = new GlockActionWindow(0, rifle);
        assertFalse(window.ready(5));
        assertTrue(window.ready(6));
        window.beginReload(20, true);
        assertFalse(window.takeFeed(57));
        assertTrue(window.takeFeed(58));
        assertFalse(window.takeFeed(59));
        assertFalse(window.ready(63));
        assertTrue(window.ready(64));
    }

    @Test
    void stateChannelsKeepTheirMagazineBounds() {
        var shot = new GlockProtocol.Snapshot(id, 5, 7, 28, 60, true, false, false, Effect.SHOT);
        var cue = GlockProtocol.AudioCue.START;
        byte[] wire = GlockProtocol.encodeGunState(shot, cue);
        assertEquals(new GlockProtocol.AudioState(shot, cue), GlockProtocol.gunState(wire, GunType.M4A1));
        assertEquals(new GlockProtocol.AudioState(shot, cue), GlockProtocol.audioState(wire));
        assertNull(GlockProtocol.gunState(wire, GunType.DEAGLE));
        assertEquals(new GlockProtocol.AudioState(shot, null),
                GlockProtocol.gunState(GlockProtocol.encodeGunState(shot, null), GunType.M4A1));
        assertEquals(shot, GlockProtocol.snapshot(GlockProtocol.encode(shot)));
    }

    @Test
    void m4a1ModeAppliesOnlyToTheRifleAndSurvivesFireAndFeed() {
        var old = new GlockState(id, 29, true, GunType.M4A1);
        assertEquals(FireMode.SEMI, old.fireMode());
        assertEquals(FireMode.AUTO, GunType.M4A1.newItem().fireMode());
        var auto = old.selectFireMode();
        assertEquals(new GlockState(id, 30, true, GunType.M4A1, FireMode.AUTO), auto.fire().load(2));
        assertEquals(old, auto.selectFireMode());
        for (var type : new GunType[]{GunType.GLOCK_17, GunType.DEAGLE}) {
            var pistol = type.newItem();
            assertSame(pistol, pistol.selectFireMode());
            assertEquals(FireMode.SEMI, pistol.fireMode());
            assertThrows(IllegalArgumentException.class, () -> new GlockState(id, 2, true, type, FireMode.AUTO));
        }
    }

    @Test
    void m4a1RepeatRequiresAmmoAndAutoAndNeverQueuesAnUnsentShot() {
        var auto = new GlockState(id, 29, true, GunType.M4A1, FireMode.AUTO);
        var window = new GlockActionWindow(0, GunType.M4A1);
        assertFalse(window.tryShot(6, auto.selectFireMode(), true));
        assertFalse(window.tryShot(6, new GlockState(id, 0, false, GunType.M4A1, FireMode.AUTO), true));
        assertTrue(window.tryShot(6, auto, true));
        assertFalse(window.tryShot(6, auto, true));
        assertFalse(window.tryShot(7, auto, true));
        assertTrue(window.tryShot(8, auto, true));
        assertTrue(window.tryShot(9, auto, true));
        assertTrue(window.canReload(10));
        window.beginReload(10, false);
        assertFalse(window.tryShot(47, auto, true));
        assertTrue(window.tryShot(48, auto, true));
        assertTrue(window.tryShot(80, auto, true));
        assertFalse(window.tryShot(81, auto, true));
    }

    @Test
    void m4a1ModeChannelKeepsTheExistingRequestAndShotFormats() {
        var mode = new GlockProtocol.ModeState(id, 41, FireMode.AUTO);
        byte[] bytes = GlockProtocol.encode(mode);
        assertEquals(mode, GlockProtocol.modeState(bytes));
        assertNull(GlockProtocol.snapshot(bytes));
        bytes[bytes.length - 1] = (byte) 3;
        assertNull(GlockProtocol.modeState(bytes));
        assertNull(GlockProtocol.modeState(GlockProtocol.encode(new GlockProtocol.ModeState(id, 0, FireMode.SEMI))));
        assertEquals(0, Action.FIRE.ordinal());
        assertEquals(4, Action.CANCEL.ordinal());
        var repeat = new GlockProtocol.Request(id, 41, 7, Action.AUTO_FIRE);
        assertEquals(33, GlockProtocol.encode(repeat).length);
        assertEquals(repeat, GlockProtocol.request(GlockProtocol.encode(repeat)));
    }

    @Test
    void singleShotDrainsExactlyOneRoundIncludingTheLastChamberedRound() {
        GlockState state = new GlockState(id, 16, true);
        for (int count = 17; count > 0; count--) {
            assertEquals(count, state.total());
            assertTrue(state.chambered());
            state = state.fire();
            assertEquals(id, state.id());
        }
        assertEquals(new GlockState(id, 0, false), state);
        assertSame(state, state.fire());
        assertEquals(new GlockState(id, 0, true), new GlockState(id, 2, false).fire());
    }

    @Test
    void reloadPreservesAChamberedRoundOrFeedsFromTheFreshMagazine() {
        GlockState tactical = new GlockState(id, 15, true);
        assertEquals(new GlockState(id, 17, true), tactical.load(2));
        GlockState empty = new GlockState(id, 0, false);
        assertEquals(new GlockState(id, 16, true), empty.load(17));
        assertEquals(new GlockState(id, 0, true), empty.load(1));
        assertEquals(empty, empty.load(0));
        assertThrows(IllegalArgumentException.class, () -> tactical.load(3));
    }

    @Test
    void equipmentWindowRejectsDuplicatesAndAppliesDrawAndShotCooldowns() {
        GlockActionWindow actions = new GlockActionWindow(100);
        assertTrue(actions.accept(1));
        assertFalse(actions.accept(1));
        assertTrue(actions.accept(3));
        assertFalse(actions.accept(2));
        assertFalse(actions.ready(106));
        assertTrue(actions.ready(107));
        actions.shot(107);
        assertFalse(actions.ready(109));
        assertTrue(actions.ready(110));
    }

    @Test
    void reloadFeedIsSingleUseAndCanBeCancelledBeforeOrAfterSettlement() {
        GlockActionWindow actions = new GlockActionWindow(0);
        actions.beginReload(10, false);
        assertFalse(actions.takeFeed(30));
        actions.cancelReload();
        assertFalse(actions.takeFeed(31));
        assertTrue(actions.ready(31));

        actions.beginReload(40, false);
        assertTrue(actions.takeFeed(61));
        assertFalse(actions.takeFeed(62));
        assertFalse(actions.ready(69));
        actions.cancelReload();
        assertFalse(actions.takeFeed(70));
        assertTrue(actions.ready(70));

        actions.beginReload(80, true);
        assertFalse(actions.takeFeed(112));
        assertTrue(actions.takeFeed(113));
        assertFalse(actions.ready(117));
        assertTrue(actions.ready(118));
    }

    @Test
    void wireCodecPreservesSessionEquipmentAndRejectsPartialOrUnknownActions() {
        var request = new GlockProtocol.Request(id, 41, 5, Action.FIRE);
        byte[] bytes = GlockProtocol.encode(request);
        assertEquals(request, GlockProtocol.request(bytes));
        assertNull(GlockProtocol.request(Arrays.copyOf(bytes, bytes.length - 1)));
        bytes[bytes.length - 1] = (byte) 255;
        assertNull(GlockProtocol.request(bytes));
        var state = new GlockProtocol.Snapshot(id, 41, 7, 15, 34, true, false, true, Effect.FED);
        assertEquals(state, GlockProtocol.snapshot(GlockProtocol.encode(state)));
        assertNull(GlockProtocol.snapshot(new byte[GlockProtocol.STATE_BYTES - 1]));
    }

    @Test
    void emptyObserverReloadSharesTheLegacyWireFormatWithNoAmmoData() {
        var observer = new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, true, Effect.RELOAD);
        byte[] bytes = GlockProtocol.encode(observer);
        assertEquals(35, bytes.length);
        assertEquals(3, bytes[bytes.length - 1]); // Legacy RELOAD ordinal.
        assertEquals(observer, GlockProtocol.snapshot(bytes));
        assertEquals(observer, GlockProtocol.emptyObserverReload(bytes));
        assertNull(GlockProtocol.emptyObserverReload(Arrays.copyOf(bytes, bytes.length + 1)));
        for (var other : new GlockProtocol.Snapshot[]{
                new GlockProtocol.Snapshot(id, 41, 7, 1, 0, false, false, true, Effect.RELOAD),
                new GlockProtocol.Snapshot(id, 41, 7, 0, 1, false, false, true, Effect.RELOAD),
                new GlockProtocol.Snapshot(id, 41, 7, 0, 0, true, false, true, Effect.RELOAD),
                new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, false, Effect.RELOAD),
                new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, true, Effect.FED),
                new GlockProtocol.Snapshot(id, 0, 7, 0, 0, false, false, true, Effect.RELOAD)}) {
            assertNull(GlockProtocol.emptyObserverReload(GlockProtocol.encode(other)));
        }
    }

    @Test
    void audioChannelCarriesOnlyApprovedAudioEdgesAndPreservesState() {
        var shot = new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, false, Effect.SHOT);
        var empty = new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, true, Effect.RELOAD);
        var cancel = new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, false, Effect.NONE);
        for (var packet : new GlockProtocol.AudioState[]{
                new GlockProtocol.AudioState(shot, GlockProtocol.AudioCue.START),
                new GlockProtocol.AudioState(empty, GlockProtocol.AudioCue.EMPTY_RELOAD),
                new GlockProtocol.AudioState(cancel, GlockProtocol.AudioCue.CANCEL_RELOAD)}) {
            byte[] legacy = GlockProtocol.encode(packet.snapshot());
            byte[] wire = GlockProtocol.encodeAudio(legacy, packet.cue());
            assertEquals(36, wire.length);
            assertArrayEquals(legacy, Arrays.copyOf(wire, GlockProtocol.STATE_BYTES));
            assertEquals(packet, GlockProtocol.audioState(wire));
            assertNull(GlockProtocol.snapshot(wire));
            wire[wire.length - 1] = (byte) 255;
            assertNull(GlockProtocol.audioState(wire));
        }
        assertNull(GlockProtocol.audioState(GlockProtocol.encodeAudio(GlockProtocol.encode(shot),
                GlockProtocol.AudioCue.EMPTY_RELOAD)));
        assertNull(GlockProtocol.audioState(GlockProtocol.encodeAudio(GlockProtocol.encode(empty),
                GlockProtocol.AudioCue.CANCEL_RELOAD)));
    }

    @Test
    void reloadCancellationChannelReusesTheLegacyStateWithoutChangingItsCodec() {
        var owner = new GlockProtocol.Snapshot(id, 41, 7, 16, 17, true, false, false, Effect.NONE);
        var observer = new GlockProtocol.Snapshot(id, 41, 7, 0, 0, false, false, false, Effect.NONE);
        for (var state : new GlockProtocol.Snapshot[]{owner, observer}) {
            byte[] wire = GlockProtocol.encode(state);
            assertEquals(35, wire.length);
            assertEquals(state, GlockProtocol.snapshot(wire));
            assertEquals(state, GlockProtocol.cancelledReload(wire));
            assertNull(GlockProtocol.cancelledReload(Arrays.copyOf(wire, wire.length - 1)));
        }
        for (var other : new GlockProtocol.Snapshot[]{
                new GlockProtocol.Snapshot(id, 0, 7, 0, 0, false, false, false, Effect.NONE),
                new GlockProtocol.Snapshot(id, 41, 7, 16, 17, true, false, true, Effect.NONE),
                new GlockProtocol.Snapshot(id, 41, 7, 16, 17, true, false, true, Effect.FED)}) {
            assertNull(GlockProtocol.cancelledReload(GlockProtocol.encode(other)));
        }
    }

    @Test
    void m4a1OpticSurvivesShotReloadAndModeChangesWithoutChangingOtherFields() {
        var base = new GlockState(id, 23, true, GunType.M4A1, FireMode.AUTO);
        var scoped = base.withOptic(true);
        assertTrue(scoped.fire().load(4).selectFireMode().optic());
        assertEquals(base.fire().load(4).selectFireMode(), scoped.fire().load(4).selectFireMode().withOptic(false));
        assertSame(scoped, scoped.withOptic(true));
        assertFalse(GunType.M4A1.newItem().optic());
        assertThrows(IllegalArgumentException.class, () -> GunType.GLOCK_17.newItem().withOptic(true));
        assertThrows(IllegalArgumentException.class, () -> GunType.DEAGLE.newItem().withOptic(true));
    }

    @Test
    void refitAcceptsOnlyOneExchangeForTheIdentifiedRifleAndSlot() {
        var rifle = new GlockState(id, 11, true, GunType.M4A1, FireMode.SEMI);
        var session = new RefitSession(4, rifle, RifleStock.M4SS);
        assertTrue(session.accepts(4, rifle, RifleStock.M4SS));
        assertFalse(session.accepts(4, rifle, RifleStock.EMPTY));
        assertFalse(session.accepts(4, rifle, RifleStock.OEM));
        assertFalse(session.accepts(3, rifle, RifleStock.M4SS));
        assertFalse(session.accepts(4, GunType.M4A1.newItem(), RifleStock.M4SS));
        assertFalse(session.accepts(4, rifle.withOptic(true), RifleStock.M4SS));
        session.used();
        assertFalse(session.accepts(4, rifle, RifleStock.M4SS));
        assertFalse(session.accepts(4, rifle.withOptic(true), RifleStock.M4SS));
        assertTrue(session.sameGun(4, rifle.withOptic(true)));
        session.invalidate();
        assertFalse(session.sameGun(4, rifle.withOptic(true)));
    }

    @Test
    void hk416dStockRecoversLegacyIdAndRejectsForeignOrOrphanedData() {
        assertEquals(RifleStock.HK_SLIM_LINE, RifleStock.readState(GunType.HK416D, GunType.HK416D_STOCK_ID, false));
        assertEquals(RifleStock.HK_SLIM_LINE, RifleStock.readState(GunType.HK416D, GunType.HK416D_STOCK_ID, true));
        assertEquals(RifleStock.EMPTY, RifleStock.readState(GunType.HK416D, null, false));
        assertNull(RifleStock.readState(GunType.HK416D, null, true));
        assertNull(RifleStock.readState(GunType.HK416D, GunType.M4A1_STOCK_ID, false));
        assertNull(RifleStock.readState(GunType.HK416D, RifleStock.OEM.id, false));
        assertEquals(RifleStock.OEM, RifleStock.readState(GunType.M4A1, null, false));
        assertEquals(RifleStock.EMPTY, RifleStock.readState(GunType.M4A1, RifleStock.EMPTY.id, false));
        assertEquals(RifleStock.M4SS, RifleStock.readState(GunType.M4A1, GunType.M4A1_STOCK_ID, true));
        assertNull(RifleStock.readState(GunType.M4A1, GunType.HK416D_STOCK_ID, false));
    }

    @Test
    void refitSessionKeepsHk416dGunTypeAndSelectedSlot() {
        var hk = new GlockState(id, 11, true, GunType.HK416D, FireMode.SEMI);
        var m4 = new GlockState(id, 11, true, GunType.M4A1, FireMode.SEMI);
        var session = new RefitSession(4, hk, RifleStock.HK_SLIM_LINE);
        assertTrue(session.accepts(4, hk, RifleStock.HK_SLIM_LINE));
        assertFalse(session.accepts(4, hk, RifleStock.EMPTY));
        assertFalse(session.sameGun(4, m4));
        assertFalse(session.sameGun(3, hk));
        session.used();
        assertFalse(session.accepts(4, hk, RifleStock.HK_SLIM_LINE));
    }

    @Test
    void refitTokenRejectsThePreviousPackScopeState() {
        var type = GunType.external("north:trainer", AmmoType.NINE_MM, 5, 300);
        var gun = type.newItem();
        var session = new RefitSession(4, gun, null, GunPackCatalog.CONTENDER_ID);
        assertTrue(session.accepts(4, gun, null, GunPackCatalog.CONTENDER_ID));
        assertFalse(session.accepts(4, gun, null, null));
        assertFalse(session.accepts(4, gun, null, GunType.M4A1_OPTIC_ID));
        assertFalse(session.accepts(5, gun, null, GunPackCatalog.CONTENDER_ID));
        session.used();
        assertFalse(session.accepts(4, gun, null, GunPackCatalog.CONTENDER_ID));
    }

    @Test
    void refitClickRoundTripsWithoutAllowingExtraPayloadOrAnInvalidSlot() {
        var click = new io.github.minsuho.taczport.protocol.RefitClick(id, 40);
        assertEquals(click, io.github.minsuho.taczport.protocol.RefitClick.decode(click.encode()));
        assertNull(io.github.minsuho.taczport.protocol.RefitClick.decode(Arrays.copyOf(click.encode(), 18)));
        byte[] badSlot = click.encode();
        badSlot[badSlot.length - 1] = 44;
        assertEquals(44, io.github.minsuho.taczport.protocol.RefitClick.decode(badSlot).slot());
        badSlot[badSlot.length - 1] = 45;
        assertNull(io.github.minsuho.taczport.protocol.RefitClick.decode(badSlot));
    }

    @Test
    void legacyHelloAndWelcomeStillRoundTrip() {
        var hello = new PortProtocol.Hello(1, 17);
        var welcome = new PortProtocol.Welcome(1, 17, id, "26.4", false);
        assertEquals(12, PortProtocol.encodeHello(hello).length);
        assertEquals(hello, PortProtocol.decodeHello(PortProtocol.encodeHello(hello)).orElseThrow());
        assertEquals(welcome, PortProtocol.decodeWelcome(PortProtocol.encodeWelcome(welcome)).orElseThrow());
    }

    @Test
    void refitTokenTracksMuzzleAndGripIndependently() {
        GlockState rifle = GunType.M4A1.craftItem();
        var grip = Foregrip.MILITARY.id;
        var muzzle = MuzzleAttachment.CHOKE.id;
        var session = new RefitSession(4, rifle, RifleStock.M4SS, null, grip, muzzle);

        assertTrue(session.accepts(4, rifle, RifleStock.M4SS, null, grip, muzzle));
        assertFalse(session.accepts(4, rifle, RifleStock.M4SS, null, grip, MuzzleAttachment.MASTIFF.id));
        assertFalse(session.accepts(4, rifle, RifleStock.M4SS, null, Foregrip.RANGER.id, muzzle));
        assertFalse(session.accepts(5, rifle, RifleStock.M4SS, null, grip, muzzle));
        session.used();
        assertFalse(session.accepts(4, rifle, RifleStock.M4SS, null, grip, muzzle));
    }

}
