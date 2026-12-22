package io.github.minsuho.taczport.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackAudio;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import io.github.minsuho.taczport.fabric.gunpack.GunPackIcons;
import io.github.minsuho.taczport.fabric.mixin.CustomDataAccessor;
import io.github.minsuho.taczport.gun.ChargedTrigger;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.MinigunHeat;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.ModeState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Request;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import io.github.minsuho.taczport.protocol.HitFeedback;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import io.github.minsuho.taczport.gun.ConfirmedDryFire;
import io.github.minsuho.taczport.protocol.DryFireConfirmation;
import io.github.minsuho.taczport.protocol.InspectDrawHold;
import io.github.minsuho.taczport.gun.GlockActionWindow;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.protocol.PackMuzzleRequest;
import io.github.minsuho.taczport.gun.M1014Reload;
import io.github.minsuho.taczport.protocol.M1014ReloadState.Motion;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.EntityHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public final class GlockClient {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final int MAX_DISPLAY_AMMO = 9999;
    private static final DecimalFormat AMMO_PERCENT = new DecimalFormat("000%", DecimalFormatSymbols.getInstance(Locale.ROOT));
    // GunType's version 1 pack rules end with ammo stack size, base capacity and shot ticks.
    private static final Pattern BASIC_PACK_RULES = Pattern.compile("1/[a-z0-9_.-]+:[a-z0-9_./-]+/[0-9]+/([0-9]{1,2})/[0-9]+");
    private static final OwnerViewRecoil VIEW_RECOIL = new OwnerViewRecoil();
    private static LocalPlayer viewRecoilPlayer;
    private static GunType ownGunType;
    private static String ownPackGun;
    private static boolean controlsActive;
    private static boolean aiming;

    private final Map<Integer, Observed> observers = new HashMap<>();
    private KeyMapping reload;
    private KeyMapping selectMode;
    private KeyMapping refit;
    private KeyMapping scopeZoom;
    private KeyMapping inspect;
    private UUID session;
    private Snapshot own;
    private InspectDrawReady inspectDrawReady;
    private InspectDrawReady inspectDrawHeld;
    private long inspectFirstStateAt;
    private long inspectDrawDeadline;
    private boolean inspectDrawAnswered;
    private long sequence;
    private int ticks;
    private int nextAim;
    private boolean desiredAim;
    private FireMode fireMode;
    private FireMode fixedHudMode;
    private long triggerEquipment;
    private int triggerSlot;
    private boolean dryFirePending;
    private DryAttack confirmedDryPending;
    private DryAttack minigunHeatAttack;
    private boolean minigunHeatSoundPlayed;
    private int minigunBurstSoundReady;
    private int nextTriggerTick;
    private MinigunHeat hudHeat;
    private final OwnerHudLine ownerHudLine = new OwnerHudLine();
    private final ChargedTrigger chargedTrigger = new ChargedTrigger();

    void register() {
        GlockPackRender.register();
        RefitClient.register();
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.InspectDrawReadyPayload.TYPE,
                (payload, context) -> onInspectDrawReady(context.client().player, payload.ready()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.DryFireConfirmationPayload.TYPE,
                (payload, context) -> onDryFireConfirmation(context.client(), payload.confirmation()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.InspectDrawHoldPayload.TYPE,
                (payload, context) -> onInspectDrawHold(context.client().player, payload.hold()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.HitFeedbackPayload.TYPE, (payload, context) -> onHit(payload, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.HitFeedbackPayload.HEADSHOT, (payload, context) -> onHit(payload, true));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.PackGunStatePayload.TYPE,
                (payload, context) -> onPackState(context.client(), payload.state(), null, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.PackGunStatePayload.SCAR_CANCEL,
                (payload, context) -> onPackState(context.client(), payload.state(), AudioCue.CANCEL_RELOAD, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.PackGunStatePayload.MUZZLE,
                (payload, context) -> onPackState(context.client(), payload.state(), null, true));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.PackGunStatePayload.BOLT,
                (payload, context) -> onPackBolt(context.client(), payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M1014ReloadPayload.TYPE, (payload, context) -> {
            var state = payload.state();
            if (state != null) {
                onPackState(context.client(), new PackGunState(M1014Reload.GUN_ID, state.snapshot()), null, false, state.motion());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.Taurus943ReloadPayload.TYPE, (payload, context) -> {
            var state = payload.state();
            if (state != null) {
                onPackState(context.client(), new PackGunState(GunType.TAURUS_943_ID, state.snapshot()), null, false, state.motion());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.Kar98MotionPayload.TYPE,
                (payload, context) -> onManualMotion(context.client(), Kar98Action.GUN_ID, payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M870MotionPayload.TYPE,
                (payload, context) -> onManualMotion(context.client(), GunType.M870_ID, payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M1897MotionPayload.TYPE,
                (payload, context) -> onManualMotion(context.client(), GunType.M1897_ID, payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M1866MotionPayload.TYPE,
                (payload, context) -> onManualMotion(context.client(), GunType.M1866_ID, payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.Spas12MotionPayload.TYPE,
                (payload, context) -> onManualMotion(context.client(), GunType.SPAS_12_ID, payload.state()));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.PackObserverShotPayload.TYPE, (payload, context) -> {
            var client = context.client();
            var shot = payload.shot();
            if (session != null && shot != null && client.player != null && client.player.getId() != shot.entityId()) {
                GlockPackRender.acceptObserverShot(client, shot);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockStatePayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), null, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockEmptyReloadPayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), AudioCue.EMPTY_RELOAD, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockCancelReloadPayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), AudioCue.CANCEL_RELOAD, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M4A1ModePayload.TYPE, (payload, context) -> onMode(payload.state()));
        PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) ->
                ClientPlayNetworking.registerGlobalReceiver(channels.state(),
                        (payload, context) -> onGunState(context.client(), gunType, payload.state(), false)));
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (GlockPackRender.hasMuzzle(GunType.M4A1)) {
                ClientPlayNetworking.registerGlobalReceiver(PortPayloads.M4A1ImpactPayload.TYPE,
                        (payload, context) -> M4A1ImpactParticle.show(context.client(), payload.impact()));
            }
            if (GlockPackRender.hasMuzzle(GunType.GLOCK_17)) {
                ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GunPayload.GLOCK_MUZZLE,
                        (payload, context) -> onMuzzleShot(context.client(), GunType.GLOCK_17, payload.state()));
            }
            PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) -> {
                if (channels.muzzle() != null && GlockPackRender.hasMuzzle(gunType)) {
                    ClientPlayNetworking.registerGlobalReceiver(channels.muzzle(),
                            (payload, context) -> onMuzzleShot(context.client(), gunType, payload.state()));
                }
                if (GlockPackAudio.isReady(gunType)) {
                    ClientPlayNetworking.registerGlobalReceiver(channels.audio(),
                            (payload, context) -> onGunState(context.client(), gunType, payload.state(), true));
                }
            });
            if (GlockPackAudio.isReady(GunType.GLOCK_17)) {
                ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockAudioPayload.TYPE,
                        (payload, context) -> onGunState(context.client(), GunType.GLOCK_17, payload.state(), true));
            }
        });
        reload = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.taczport.reload",
                InputConstants.KEY_R, KeyMapping.Category.MISC));
        selectMode = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.taczport.fire_mode",
                InputConstants.KEY_G, KeyMapping.Category.MISC));
        refit = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.taczport.refit",
                InputConstants.KEY_Z, KeyMapping.Category.MISC));
        scopeZoom = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.taczport.scope_zoom",
                InputConstants.KEY_V, KeyMapping.Category.MISC));
        inspect = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.taczport.inspect",
                InputConstants.KEY_H, KeyMapping.Category.MISC));
        ClientPreAttackCallback.EVENT.register((client, player, presses) -> {
            if (!controlsActive || !hasModel(client)) {
                return false;
            }
            if (presses > 0 && client.gui.screen() == null && client.isWindowActive()) {
                minigunHeatAttack = null;
                minigunHeatSoundPlayed = false;
                var gunId = ownPackGun != null ? ownPackGun : ownGunType.packId;
                boolean supportedEmpty = ConfirmedDryFire.supports(gunId) && ConfirmedDryFire.empty(gunId, own);
                if (ChargedTrigger.profile(ownPackGun) != null) {
                    if (!own.reloading()) {
                        dryFirePending = own.magazine() == 0;
                        if (dryFirePending) {
                            chargedTrigger.cancel();
                        } else {
                            chargedTrigger.press();
                        }
                        triggerEquipment = own.equipment();
                        triggerSlot = player.getInventory().getSelectedSlot();
                    } else if (GunType.TAURUS_943_ID.equals(ownPackGun)) {
                        send(Action.CANCEL);
                    }
                } else {
                    var request = new Request(session, own.equipment(), ++sequence, Action.FIRE);
                    confirmedDryPending = null;
                    if (supportedEmpty) {
                        triggerEquipment = 0;
                        triggerSlot = player.getInventory().getSelectedSlot();
                        var item = GunPackIcons.gunItemId(player.getMainHandItem());
                        if (item != null && !own.reloading()) {
                            long confirmationSequence = ClientPlayNetworking.canSend(PortPayloads.DryFireConfirmationPayload.TYPE)
                                    ? request.sequence() : 0;
                            confirmedDryPending = new DryAttack(own.equipment(), triggerSlot, item, confirmationSequence);
                        }
                    }
                    sendRequest(request);
                }
                if (repeatsWhileHeld() && !own.reloading() && !supportedEmpty) {
                    triggerEquipment = own.equipment();
                    triggerSlot = player.getInventory().getSelectedSlot();
                    nextTriggerTick = ticks + (GunType.inventoryFed(ownPackGun) ? 1 : 2);
                    if (GunType.MINIGUN_ID.equals(ownPackGun)) {
                        var item = GunPackIcons.gunItemId(player.getMainHandItem());
                        if (item != null) {
                            long confirmationSequence = ClientPlayNetworking.canSend(PortPayloads.DryFireConfirmationPayload.TYPE)
                                    ? sequence : 0;
                            minigunHeatAttack = new DryAttack(triggerEquipment, triggerSlot, item, confirmationSequence);
                        }
                    }
                }
            }
            return true;
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.parse("taczport:glock"),
                this::drawHud);
    }

    private void onHit(PortPayloads.HitFeedbackPayload payload, boolean headshot) {
        if (session == null || payload.feedback() == null) {
            return;
        }
        long now = System.nanoTime();
        if (payload.feedback() == HitFeedback.KILL) {
            ownerHudLine.markKill(KillHudClock.nowMillis());
        }
        if (headshot) {
            GlockPackRender.markHeadshot(payload.feedback(), now);
        } else {
            GlockPackRender.markHit(payload.feedback(), now);
        }
    }

    void updateSession(UUID value) {
        if (java.util.Objects.equals(session, value)) {
            return;
        }
        session = value;
        observers.clear();
        ownerHudLine.clearKillAmount();
        KillHudClock.reset();
        VIEW_RECOIL.clear();
        viewRecoilPlayer = null;
        GlockPackRender.clear();
        GlockPackAudio.clear(Minecraft.getInstance());
        own = null;
        inspectDrawReady = null;
        inspectDrawHeld = null;
        inspectDrawAnswered = false;
        ownGunType = null;
        ownPackGun = null;
        sequence = 0;
        controlsActive = false;
        aiming = false;
        desiredAim = false;
        fireMode = null;
        fixedHudMode = null;
        triggerEquipment = 0;
        dryFirePending = false;
        confirmedDryPending = null;
        minigunHeatAttack = null;
        minigunBurstSoundReady = ticks;
        chargedTrigger.reset(ticks, null);
        nextAim = ticks;
    }

    public static MinigunHeat minigunHeat(ItemStack item) {
        return MinigunHeat.decode(GlockSingleplayerItems.minigunHeatValue(item));
    }

    void tick(Minecraft client) {
        ticks++;
        checkViewRecoilPlayer(client.player);
        if (client.player != null && VIEW_RECOIL.bound()) {
            VIEW_RECOIL.matches(client.player.getInventory().getSelectedSlot(),
                    GunPackIcons.gunItemId(client.player.getMainHandItem()));
        }
        GlockPackRender.expire();
        GlockPackAudio.tick(client);
        observers.values().removeIf(value -> ticks - value.updated() > 24);
        controlsActive = session != null && own != null && own.equipped() && hasModel(client)
                && ClientPlayNetworking.canSend(PortPayloads.GlockActionPayload.TYPE);
        aiming = controlsActive && own.aiming() && client.gui.screen() == null;
        hudHeat = controlsActive && GunType.inventoryFed(ownPackGun)
                ? minigunHeat(client.player.getMainHandItem()) : null;
        boolean reloadPressed = false;
        while (reload.consumeClick()) {
            reloadPressed = true;
        }
        boolean modePressed = false;
        while (selectMode.consumeClick()) {
            modePressed = true;
        }
        boolean refitPressed = false;
        while (refit.consumeClick()) {
            refitPressed = true;
        }
        boolean zoomPressed = false;
        while (scopeZoom.consumeClick()) {
            zoomPressed = true;
        }
        var zoomRequest = GlockPackRender.tickScoutZoom(client, zoomPressed && controlsActive,
                controlsActive && ClientPlayNetworking.canSend(PortPayloads.ScoutZoomPayload.TYPE));
        if (zoomRequest != null) {
            ClientPlayNetworking.send(new PortPayloads.ScoutZoomPayload(zoomRequest));
        }
        boolean inspectPressed = false;
        while (inspect.consumeClick()) {
            inspectPressed = true;
        }
        boolean inGame = controlsActive && client.gui.screen() == null && client.isWindowActive();
        if (inspectDrawReady != null && (client.player == null
                || !inspectDrawReady.matches(own, client.player.getInventory().getSelectedSlot()))) {
            inspectDrawReady = null;
        }
        if (inspectDrawHeld != null && (client.player == null
                || !inspectDrawHeld.matches(own, client.player.getInventory().getSelectedSlot())
                || System.nanoTime() - inspectDrawDeadline >= 0)) {
            inspectDrawHeld = null;
        }
        boolean inspectHeld = inspectPressed && inspectDrawHeld != null
                && GunPackIcons.matchesInspectItem(client.player.getMainHandItem(), inspectDrawHeld.item());
        boolean startInspect = inspectPressed && !inspectHeld && inGame && !reloadPressed && !refitPressed;
        var chargeProfile = inGame ? ChargedTrigger.profile(ownPackGun) : null;
        boolean inspectAfterCharge = chargeProfile != null && !refitPressed;
        if (!inspectAfterCharge) {
            GlockPackRender.tickInspect(client, startInspect, !controlsActive || chargedTrigger.charging(),
                    hudHeat != null && hudHeat.locked(), inspectDrawReady);
        }
        if (!controlsActive) {
            desiredAim = false;
            triggerEquipment = 0;
            cancelCharge(client.player);
            return;
        }
        if (inGame && refitPressed && (ownGunType == GunType.M4A1 || ownGunType == GunType.HK416D || ownPackGun != null)
                && RefitClient.available()) {
            triggerEquipment = 0;
            cancelCharge(client.player);
            client.getConnection().sendCommand(RefitSession.COMMAND);
            return;
        }
        if (reloadPressed || modePressed || !inGame || own.reloading()
                || triggerSlot != client.player.getInventory().getSelectedSlot()) {
            triggerEquipment = 0;
            cancelCharge(client.player);
        } else if (!client.options.keyAttack.isDown()) {
            triggerEquipment = 0;
            confirmedDryPending = null;
        } else if (confirmedDryPending != null && !confirmedDryPending.matches(client.player, own)) {
            confirmedDryPending = null;
        }
        if (minigunHeatAttack != null && (!client.options.keyAttack.isDown() || !client.player.isAlive()
                || client.player.isSpectator() || !minigunHeatAttack.matches(client.player, own))) {
            minigunHeatAttack = null;
        }
        if (inGame) {
            if (modePressed && fireMode != null && (ownGunType != null
                    ? ownGunType.hasFireSelector() : GunType.packModes(ownPackGun).size() > 1)) {
                send(Action.SELECT_MODE);
            }
            if (reloadPressed) {
                send(own.reloading() ? Action.CANCEL : Action.RELOAD);
            }
            if (chargeProfile != null) {
                boolean shot = tickCharge(client, chargeProfile);
                if (inspectAfterCharge) {
                    GlockPackRender.tickInspect(client, startInspect, chargedTrigger.charging() || shot, false, inspectDrawReady);
                }
            } else if (triggerEquipment == own.equipment() && repeatsWhileHeld() && ticks - nextTriggerTick >= 0
                    && (GunType.inventoryFed(ownPackGun) ? own.reserve() > 0 : own.magazine() > 0 || own.chambered())) {
                if (minigunHeatAttack != null && !minigunHeatSoundPlayed && hudHeat != null && hudHeat.locked()
                        && (fireMode != FireMode.BURST || ticks - minigunBurstSoundReady >= 0)) {
                    // The synchronized item confirms the lock; an exact dry reply can still stop repeat.
                    minigunHeatSoundPlayed = true;
                    GlockPackRender.confirmedDryFire(client, GunType.MINIGUN_ID);
                }
                // An AUTO request can authorize at most one shot.
                send(Action.AUTO_FIRE);
            }
        }
        boolean held = client.gui.screen() == null && client.options.keyUse.isDown();
        if (held != desiredAim || (held != own.aiming() && ticks - nextAim >= 0)) {
            desiredAim = held;
            nextAim = ticks + 4;
            send(held ? Action.AIM : Action.LOWER);
        }
    }

    private boolean tickCharge(Minecraft client, ChargedTrigger.Profile profile) {
        if (dryFirePending) {
            if (triggerEquipment != own.equipment() || own.magazine() != 0
                    || (chargedTrigger.ready(ticks) && GlockPackRender.chargedDryFire(client, own.equipment(), System.nanoTime()))) {
                dryFirePending = false;
                triggerEquipment = 0;
            }
            return false;
        }
        boolean wasCharging = chargedTrigger.charging();
        boolean shot = chargedTrigger.tick(ticks, profile, client.options.keyAttack.isDown(),
                triggerEquipment == own.equipment() && own.magazine() > 0);
        if (wasCharging != chargedTrigger.charging()) {
            GlockPackRender.chargePose(client.player, own.equipment(), chargedTrigger.charging(), shot, System.nanoTime());
        }
        if (shot) {
            triggerEquipment = 0;
            send(Action.FIRE);
        }
        return shot;
    }

    private void cancelCharge(LocalPlayer player) {
        dryFirePending = false;
        confirmedDryPending = null;
        minigunHeatAttack = null;
        if (chargedTrigger.charging() && own != null && ChargedTrigger.profile(ownPackGun) != null) {
            GlockPackRender.chargePose(player, own.equipment(), false, true, System.nanoTime());
        }
        chargedTrigger.cancel();
    }

    private void onManualMotion(Minecraft client, String gun, Kar98Motion state) {
        if (state != null && own != null && state.snapshot().equipment() == own.equipment() && client.player != null
                && GunModels.matchesPack(client.player.getMainHandItem(), gun)) {
            onPackState(client, new PackGunState(gun, state.snapshot()), null, false, null, state.clip().animation);
        }
    }

    private void onPackBolt(Minecraft client, PackGunState state) {
        if (state != null && GunType.usesManualMagazine(state.id()) && own != null
                && state.snapshot().equipment() == own.equipment() && !state.snapshot().reloading()
                && state.snapshot().effect() == Effect.NONE && client.player != null
                && GunModels.matchesPack(client.player.getMainHandItem(), state.id())) {
            onPackState(client, state, null, false, null, Kar98Motion.Clip.BOLT.animation);
        }
    }

    private void onMuzzleShot(Minecraft client, GunType gunType, AudioState packet) {
        if (packet == null || !packet.snapshot().equipped() || packet.snapshot().effect() != Effect.SHOT) {
            return;
        }
        Snapshot snapshot = packet.snapshot();
        boolean showMuzzle = true;
        if (!gunType.hasFireSelector()) {
            var player = client.player;
            if (player == null || client.level == null || player.getId() != snapshot.entityId()
                    || !snapshot.session().equals(session)) {
                return;
            }
            showMuzzle = client.options.getCameraType().isFirstPerson() && client.getCameraEntity() == player
                    && GunModels.matches(player.getMainHandItem(), gunType);
            if (!showMuzzle) {
                vanillaMuzzle(client, player);
            }
        }
        onState(client, gunType, snapshot, packet.cue(), packet.cue() != null, showMuzzle);
    }

    private void onGunState(Minecraft client, GunType gunType, AudioState audio, boolean playSound) {
        if (audio != null) {
            onState(client, gunType, audio.snapshot(), audio.cue(), playSound);
        }
    }

    private void onState(Minecraft client, GunType gunType, Snapshot value, AudioCue cue, boolean playSound) {
        onState(client, gunType, value, cue, playSound, false);
    }

    private void onState(Minecraft client, GunType gunType, Snapshot value, AudioCue cue, boolean playSound, boolean showMuzzle) {
        if (value == null || !value.session().equals(session) || client.player == null) {
            return;
        }
        boolean ownPlayer = client.player.getId() == value.entityId();
        boolean emptyReload = cue == AudioCue.EMPTY_RELOAD;
        if (ownPlayer && !acceptDryConfirmation(client, gunType.packId, value)) {
            return;
        }
        if (gunType == GunType.GLOCK_17 && ownPlayer && emptyReload && !playSound) {
            return;
        }
        long now = System.nanoTime();
        GlockPackRender.accept(gunType, value, ownPlayer, cue, showMuzzle, now);
        boolean present = !ownPlayer || GlockPackRender.hasReturnedHandAuthority(client.player, gunType, value);
        GlockPackAudio.accept(client, gunType, value, ownPlayer, playSound && present ? cue : null, now);
        if (ownPlayer) {
            if (present) {
                acceptViewRecoil(client, value, gunType, null, now);
            }
            updateOwn(value, gunType, null);
        } else if (value.equipped()) {
            Observed previous = observers.get(value.entityId());
            int shot = value.effect() == Effect.SHOT ? ticks + 5 : previous == null ? ticks : previous.shotUntil();
            observers.put(value.entityId(), new Observed(gunType, value, ticks, shot));
            if (value.effect() != Effect.NONE) {
                LOGGER.info("{} observer {} entity={}", gunType.displayName, emptyReload ? "RELOAD_EMPTY" : value.effect(), value.entityId());
            }
        } else {
            observers.remove(value.entityId());
        }
    }

    private static void vanillaMuzzle(Minecraft client, LocalPlayer player) {
        if (client.level == null) {
            return;
        }
        var flash = player.getEyePosition().add(player.getLookAngle().scale(.65)).add(0, -.22, 0);
        var random = player.getRandom();
        for (int i = 0; i < 3; i++) {
            client.level.addParticle(ParticleTypes.FLAME,
                    flash.x + random.nextGaussian() * .04, flash.y + random.nextGaussian() * .04,
                    flash.z + random.nextGaussian() * .04, random.nextGaussian() * .01,
                    random.nextGaussian() * .01, random.nextGaussian() * .01);
        }
    }

    private void onPackState(Minecraft client, PackGunState state, AudioCue cue, boolean muzzleRoute) {
        onPackState(client, state, cue, muzzleRoute, null);
    }

    private void onPackState(Minecraft client, PackGunState state, AudioCue cue, boolean muzzleRoute, Motion motion) {
        onPackState(client, state, cue, muzzleRoute, motion, null);
    }

    private void onPackState(Minecraft client, PackGunState state, AudioCue cue, boolean muzzleRoute, Motion motion,
                             String clip) {
        var player = client.player;
        if (state == null || player == null || !state.snapshot().session().equals(session)
                || state.snapshot().entityId() != player.getId()) {
            return;
        }
        var snapshot = state.snapshot();
        if (cue == AudioCue.CANCEL_RELOAD && (!PackGunState.supportsReloadCancel(state.id())
                || snapshot.reloading() || snapshot.effect() != Effect.NONE)) {
            return;
        }
        if ((muzzleRoute && snapshot.effect() != Effect.SHOT) || !acceptDryConfirmation(client, state.id(), snapshot)) {
            return;
        }
        boolean showMuzzle = muzzleRoute && GlockPackRender.canRenderPackMuzzle(client, player, state.id());
        if (muzzleRoute && !showMuzzle) {
            // The server excluded this receiver, but its local model or camera can change in flight.
            vanillaMuzzle(client, player);
        }
        if (clip == null && GunType.DB_SHORT_ID.equals(state.id()) && snapshot.effect() == Effect.SHOT
                && own != null && own.equipment() == snapshot.equipment() && fireMode == FireMode.BURST) {
            clip = "shoot_burst";
        }
        long now = System.nanoTime();
        if (GlockPackRender.showsModePose(state.id())) {
            boolean burst = own != null && own.equipment() == snapshot.equipment() && fireMode == FireMode.BURST;
            if (GunType.HK_MK23_ID.equals(state.id()) && snapshot.effect() == Effect.RELOAD) {
                clip = GlockPackRender.mk23Reload(burst, snapshot.magazine() == 0 && !snapshot.chambered());
            }
            GlockPackRender.acceptPackClip(state.id(), snapshot, player, cue, showMuzzle, now, clip, burst);
        } else if (clip == null) {
            GlockPackRender.acceptPack(state.id(), snapshot, player, cue, showMuzzle, now, motion);
        } else {
            GlockPackRender.acceptPackClip(state.id(), snapshot, player, cue, showMuzzle, now, clip);
        }
        acceptViewRecoil(client, snapshot, null, state.id(), now);
        updateOwn(snapshot, null, state.id());
    }

    private static void acceptViewRecoil(Minecraft client, Snapshot state, GunType gunType, String packGun, long now) {
        var player = client.player;
        if (!checkViewRecoilPlayer(player)) {
            return;
        }
        var stack = player.getMainHandItem();
        boolean matching = packGun == null ? GunModels.matches(stack, gunType) : GunModels.matchesPack(stack, packGun);
        UUID item = matching ? GunPackIcons.gunItemId(stack) : null;
        if (VIEW_RECOIL.accept(state, player.getInventory().getSelectedSlot(), item)) {
            String id = packGun == null ? gunType.packId : packGun;
            VIEW_RECOIL.track = GlockPackRender.startViewRecoil(player, id,
                    KillHudClock.eventMillis(now, client.isPaused()));
        }
    }

    public static void tickLocalAim(LocalPlayer player) {
        var client = Minecraft.getInstance();
        if (client.player == player && !client.isPaused()) {
            GlockPackRender.tickLocalAim(player, KillHudClock.eventMillis(System.nanoTime(), false));
        }
    }

    private static boolean checkViewRecoilPlayer(LocalPlayer player) {
        if (player != viewRecoilPlayer || player == null || !player.isAlive() || player.isSpectator()) {
            VIEW_RECOIL.clear();
            viewRecoilPlayer = player;
        }
        return player != null && player.isAlive() && !player.isSpectator();
    }

    public static void applyViewRecoil(Minecraft client) {
        var player = client.player;
        if (VIEW_RECOIL.track == null || !checkViewRecoilPlayer(player)) {
            return;
        }
        if (client.getCameraEntity() != player || !VIEW_RECOIL.matches(player.getInventory().getSelectedSlot(),
                GunPackIcons.gunItemId(player.getMainHandItem()))) {
            VIEW_RECOIL.track = null;
            return;
        }
        var track = VIEW_RECOIL.track;
        if (!track.advance(KillHudClock.eventMillis(System.nanoTime(), client.isPaused()))) {
            VIEW_RECOIL.track = null;
            return;
        }
        player.setXRot(player.getXRot() + track.pitchDelta());
        player.setYRot(player.getYRot() + track.yawDelta());
    }

    private boolean acceptDryConfirmation(Minecraft client, String id, Snapshot value) {
        if (value.effect() != Effect.DRY || !ConfirmedDryFire.supports(id)) {
            return true;
        }
        String currentId = ownPackGun != null ? ownPackGun : ownGunType != null ? ownGunType.packId : null;
        if (!id.equals(currentId) || own == null || !own.equipped() || own.equipment() != value.equipment()
                || own.reloading() || value.reloading() || !ConfirmedDryFire.empty(id, own)
                || !ConfirmedDryFire.empty(id, value) || !hasModel(client)) {
            return false;
        }
        var attack = confirmedDryPending;
        if (attack != null && attack.sequence() == 0
                && !ClientPlayNetworking.canSend(PortPayloads.DryFireConfirmationPayload.TYPE)) {
            finishDryAttack(client, id, attack);
        }
        return true;
    }

    private void onDryFireConfirmation(Minecraft client, DryFireConfirmation confirmation) {
        var attack = confirmedDryPending != null ? confirmedDryPending : minigunHeatAttack;
        var player = client.player;
        if (confirmation == null || attack == null || attack.sequence() == 0 || player == null
                || player.getId() != confirmation.entityId()
                || !confirmation.matches(own, attack.sequence(), attack.slot(), attack.item())
                || !attack.matches(player, own) || own.reloading() || !hasModel(client)) {
            return;
        }
        String id = ownPackGun != null ? ownPackGun : ownGunType.packId;
        if (attack == minigunHeatAttack) {
            // The server found no usable ammo even though this press saw a positive reserve.
            minigunHeatAttack = null;
            triggerEquipment = 0;
            if (!minigunHeatSoundPlayed) {
                finishDryAttack(client, id, attack);
            }
        } else if (ConfirmedDryFire.supports(id) && ConfirmedDryFire.empty(id, own)) {
            finishDryAttack(client, id, attack);
        }
    }

    private void finishDryAttack(Minecraft client, String id, DryAttack attack) {
        confirmedDryPending = null;
        if (attack.matches(client.player, own) && client.options.keyAttack.isDown()
                && client.player.isAlive() && !client.player.isSpectator()
                && client.gui.screen() == null && client.isWindowActive()) {
            GlockPackRender.confirmedDryFire(client, id);
        }
    }

    private void onInspectDrawReady(LocalPlayer player, InspectDrawReady ready) {
        if (!matchesInspectDraw(player, ready)) {
            return;
        }
        if (GlockActionWindow.reportsInspectDrawHold(ownPackGun)) {
            if (!GunPackIcons.matchesInspectItem(player.getMainHandItem(), ready.item())) {
                return;
            }
            inspectDrawHeld = null;
            inspectDrawAnswered = true;
        }
        inspectDrawReady = ready;
        if (GlockPackRender.identifyHandReceipt(player, ready) && checkViewRecoilPlayer(player)) {
            VIEW_RECOIL.bindConfirmed(own, ready.slot(), ready.item());
        }
    }

    private void onInspectDrawHold(LocalPlayer player, InspectDrawHold hold) {
        if (inspectDrawAnswered || hold == null || !GlockActionWindow.reportsInspectDrawHold(ownPackGun)
                || !matchesInspectDraw(player, hold.equipment())
                || !GunPackIcons.matchesInspectItem(player.getMainHandItem(), hold.equipment().item())) {
            return;
        }
        // Anchor the bounded wait to the first equipment state; delayed or repeated notices cannot restart it.
        inspectDrawAnswered = true;
        inspectDrawDeadline = hold.deadline(inspectFirstStateAt);
        if (System.nanoTime() - inspectDrawDeadline < 0) {
            inspectDrawHeld = hold.equipment();
        }
    }

    private boolean matchesInspectDraw(LocalPlayer player, InspectDrawReady evidence) {
        return player != null && !player.isSpectator() && evidence != null && evidence.session().equals(session)
                && evidence.entityId() == player.getId() && evidence.matches(own, player.getInventory().getSelectedSlot());
    }

    private void updateOwn(Snapshot value, GunType gunType, String packGun) {
        var chargeProfile = ChargedTrigger.profile(packGun);
        String id = packGun != null ? packGun : gunType != null ? gunType.packId : null;
        if (own == null || own.equipment() != value.equipment() || !java.util.Objects.equals(ownPackGun, packGun)) {
            inspectDrawReady = null;
            inspectDrawHeld = null;
            inspectDrawAnswered = false;
            if (GlockActionWindow.reportsInspectDrawHold(packGun)) {
                inspectFirstStateAt = System.nanoTime();
            }
            sequence = 0;
            desiredAim = false;
            fireMode = null;
            hudHeat = null;
            if (gunType != null) {
                fixedHudMode = gunType.hasFireSelector() ? null : gunType.defaultMode();
            } else {
                var modes = GunType.packModes(packGun);
                fixedHudMode = modes.size() == 1 ? modes.getFirst() : null;
            }
            triggerEquipment = 0;
            dryFirePending = false;
            confirmedDryPending = null;
            minigunHeatAttack = null;
            minigunBurstSoundReady = ticks;
            chargedTrigger.reset(ticks, chargeProfile);
        } else if (chargeProfile != null && (value.magazine() == 0) != (own.magazine() == 0)) {
            // A press made while empty may not fire a round delivered by a later snapshot.
            triggerEquipment = 0;
            cancelCharge(Minecraft.getInstance().player);
        }
        if (ConfirmedDryFire.supports(id) && ConfirmedDryFire.empty(id, value)) {
            triggerEquipment = 0;
        }
        if (value.reloading() || value.effect() == Effect.RELOAD || value.effect() == Effect.FED
                || value.effect() == Effect.SHOT || (ConfirmedDryFire.supports(id) && !ConfirmedDryFire.empty(id, value))) {
            confirmedDryPending = null;
        }
        if (value.reloading()) {
            triggerEquipment = 0;
            dryFirePending = false;
            chargedTrigger.cancel();
        }
        if (GunType.MINIGUN_ID.equals(id) && value.effect() == Effect.SHOT) {
            // The fixed pack's burst interval is 0.5 s. Use the last confirmed shot rather than guessing the burst start.
            minigunBurstSoundReady = ticks + 10;
        }
        if (chargeProfile != null && value.effect() == Effect.SHOT) {
            chargedTrigger.acknowledgeShot(ticks, chargeProfile);
        }
        own = value;
        ownGunType = value.equipped() ? gunType : null;
        ownPackGun = packGun;
        if (value.effect() != Effect.NONE) {
            LOGGER.info("{} local {} magazine={} chamber={} reserve={}",
                    packGun == null ? gunType.displayName : packGun,
                    value.effect(), value.magazine(), value.chambered(), value.reserve());
        }
    }

    private void onMode(ModeState value) {
        if (value == null || !value.session().equals(session) || own == null || own.equipment() != value.equipment()) {
            return;
        }
        var packModes = GunType.packModes(ownPackGun);
        boolean supportsMode = ownGunType != null ? ownGunType.hasFireSelector() && ownGunType.supportsMode(value.mode())
                : !packModes.equals(List.of(FireMode.SEMI)) && packModes.contains(value.mode());
        if (!supportsMode) {
            return;
        }
        boolean changed = fireMode != null && fireMode != value.mode();
        if (changed) {
            GlockPackRender.inspectModeChanged(own.entityId(), own.equipment());
        }
        fireMode = value.mode();
        if (GlockPackRender.showsModePose(ownPackGun)) {
            GlockPackRender.updateModePose(own.entityId(), own.equipment(), fireMode == FireMode.BURST, changed);
        }
        triggerEquipment = 0;
        confirmedDryPending = null;
        minigunHeatAttack = null;
        LOGGER.info("{} fire mode {} equipment={}", ownGunType == null ? ownPackGun : ownGunType.displayName,
                fireMode, value.equipment());
    }

    private boolean repeatsWhileHeld() {
        return fireMode == FireMode.AUTO || fireMode == FireMode.BURST && GunType.packRepeatsBurst(ownPackGun);
    }

    private void send(Action action) {
        if (controlsActive) {
            sendRequest(new Request(session, own.equipment(), ++sequence, action));
        }
    }

    private void sendRequest(Request request) {
        var client = Minecraft.getInstance();
        var route = switch (request.action()) {
            case FIRE -> PortPayloads.PackMuzzlePayload.TYPE;
            case AUTO_FIRE -> GunType.AUG_ID.equals(ownPackGun) ? PortPayloads.PackMuzzlePayload.AUTO : null;
            default -> null;
        };
        if (route != null && ClientPlayNetworking.canSend(route)
                && GlockPackRender.canRenderPackMuzzle(client, client.player, ownPackGun)) {
            ClientPlayNetworking.send(new PortPayloads.PackMuzzlePayload(route, new PackMuzzleRequest(request, ownPackGun)));
        } else {
            ClientPlayNetworking.send(new PortPayloads.GlockActionPayload(request));
        }
    }

    static String roundsLabel(String id, Snapshot snapshot, String limit) {
        if (GunType.inventoryFed(id)) {
            return Component.translatable("hud.taczport.inventory_rounds", reserveLabel(snapshot.reserve())).getString();
        }
        if (GunType.RHINO_357_ID.equals(id)) {
            return snapshot.magazine() + "/" + GunType.RHINO_357_CAPACITY;
        }
        if (GunType.usesPreciseTubeReload(id) && limit.isEmpty()) {
            limit = "/" + GunType.M870_CAPACITY;
        }
        if (GunType.HK_MK23_ID.equals(id) && limit.isEmpty()) {
            limit = "/" + GunType.HK_MK23_CAPACITY;
        }
        int openBoltCapacity = GunType.openBoltMagazineCapacity(id);
        if (openBoltCapacity > 0) {
            return snapshot.magazine() + (limit.isEmpty() ? "/" + openBoltCapacity : limit);
        }
        return loadedRounds(id, snapshot) + limit;
    }

    private static int loadedRounds(String id, Snapshot snapshot) {
        boolean separateChamber = !GunType.usesOpenBoltMagazine(id) && !GunType.RHINO_357_ID.equals(id);
        return snapshot.magazine() + (separateChamber && snapshot.chambered() ? 1 : 0);
    }

    private static int percentCapacity(ItemStack held, String id, GunType gun, String limit) {
        if (!limit.isEmpty()) {
            try {
                int capacity = Integer.parseInt(limit, 1, limit.length(), 10);
                return capacity > 0 && capacity <= ExtendedMagazine.maxCapacity(id) ? capacity : 0;
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        // A missing marker may be an older item or a pending inventory sync for an extended magazine.
        if (ExtendedMagazine.usesCapacityMarker(id)) {
            return 0;
        }
        if (gun != null) {
            return gun.capacity;
        }
        int openBoltCapacity = GunType.openBoltMagazineCapacity(id);
        if (openBoltCapacity > 0) {
            return openBoltCapacity;
        }
        var custom = held.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return 0;
        }
        var tag = ((CustomDataAccessor) (Object) custom).taczport$tag();
        var saved = tag.getCompoundOrEmpty("taczport_glock");
        String rules = id.equals(saved.getStringOr("pack_id", "")) ? saved.getStringOr("pack_rules", "") : "";
        if (rules.isEmpty()) {
            var paper = tag.getCompoundOrEmpty("PublicBukkitValues");
            if (id.equals(paper.getStringOr("taczport:pack_gun", ""))) {
                rules = paper.getStringOr("taczport:pack_rules", "");
            }
        }
        var basic = BASIC_PACK_RULES.matcher(rules);
        if (!basic.matches()) {
            return 0;
        }
        int capacity = Integer.parseInt(rules, basic.start(1), basic.end(1), 10);
        return capacity <= GunType.MAX_PACK_CAPACITY ? capacity : 0;
    }

    private static String reserveLabel(int reserve) {
        return reserve == ReloadAmmo.UNLIMITED ? "∞" : Integer.toString(Math.min(reserve, MAX_DISPLAY_AMMO));
    }

    private void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (controlsActive && own != null && own.equipped() && hasModel(client) && !client.player.isSpectator()) {
            String status = Component.translatable(own.reloading() ? "hud.taczport.reloading"
                    : own.aiming() && client.gui.screen() == null ? "hud.taczport.aiming" : "hud.taczport.equipped").getString();
            var held = client.player.getMainHandItem();
            String name = held.getHoverName().getString();
            if (ownGunType != null && (!held.has(DataComponents.CUSTOM_NAME)
                    || Component.literal(ownGunType.displayName + " (개발용 임시 모델)").equals(held.get(DataComponents.CUSTOM_NAME)))) {
                name = ownGunType.displayName;
            }
            if (ownPackGun != null) {
                String packName = GlockPackRender.ownerHudGunName(ownPackGun, held.get(DataComponents.CUSTOM_NAME),
                        client.getLanguageManager().getSelected());
                if (packName != null) {
                    name = packName;
                }
            }
            String limit = "";
            String hudGunId = ownGunType == null ? ownPackGun : ownGunType.packId;
            if (ExtendedMagazine.usesCapacityMarker(hudGunId)) {
                var model = held.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
                for (String marker : model.strings()) {
                    if (marker.startsWith(ExtendedMagazine.CAPACITY_MARKER)) {
                        limit = "/" + marker.substring(ExtendedMagazine.CAPACITY_MARKER.length());
                        break;
                    }
                }
            }
            boolean inventoryFed = GunType.inventoryFed(hudGunId);
            int capacity = !inventoryFed && GunPackIcons.ownerHudUsesPercent(hudGunId)
                    ? percentCapacity(held, hudGunId, ownGunType, limit) : 0;
            String details = capacity > 0 && own.magazine() <= capacity
                    ? AMMO_PERCENT.format((float) Math.min(loadedRounds(hudGunId, own), MAX_DISPLAY_AMMO) / capacity)
                    : roundsLabel(hudGunId, own, limit);
            if (!inventoryFed) {
                details += "  |  " + Component.translatable("hud.taczport.reserve", reserveLabel(own.reserve())).getString();
            }
            details += "  |  " + status;
            var heat = inventoryFed ? hudHeat : null;
            if (heat != null) {
                details += "  |  " + (heat.locked() ? Component.translatable("hud.taczport.overheated")
                        : Component.translatable("hud.taczport.heat", heat.amount() * 100 / MinigunHeat.MAX)).getString();
            }
            FireMode shownMode = fireMode == null ? fixedHudMode : fireMode;
            if (shownMode != null) {
                details += "  |  " + Component.translatable(switch (shownMode) {
                    case AUTO -> "message.taczport.mode_auto";
                    case BURST -> "message.taczport.mode_burst";
                    case SEMI -> "message.taczport.mode_semi";
                }).getString();
            }
            boolean empty = inventoryFed ? own.reserve() == 0
                    : own.magazine() == 0 && (!own.chambered() || GunType.usesOpenBoltMagazine(hudGunId)
                            || GunType.RHINO_357_ID.equals(hudGunId));
            var icons = GunPackIcons.ownerHud(hudGunId, shownMode, empty || (heat != null && heat.locked()));
            ownerHudLine.draw(graphics, client.font, name, details, icons);
            if (heat != null) {
                ownerHudLine.drawHeat(graphics, client.font, GunPackIcons.heatBase(), heat, client.gui.hud.getGuiTicks());
            }
            if (!client.gui.hud.isHidden() && client.getCameraEntity() == client.player) {
                ownerHudLine.drawKillAmount(graphics, client.font, KillHudClock.nowMillis());
            }
        }
        if (client.hitResult instanceof EntityHitResult hit) {
            Observed observed = observers.get(hit.getEntity().getId());
            if (observed != null) {
                String status = ticks - observed.shotUntil() < 0 ? "사격" : observed.state().reloading() ? "장전"
                        : observed.state().aiming() ? "조준" : "장착";
                String label = observed.gunType().displayName + "  " + status;
                graphics.text(client.font, label, (graphics.guiWidth() - client.font.width(label)) / 2,
                        graphics.guiHeight() / 2 + 13, 0xFFF0FAFF);
            }
        }
    }

    public static boolean controlsUse(Minecraft client) {
        return controlsActive && hasModel(client);
    }

    public static boolean aiming() {
        return aiming;
    }

    private static boolean hasModel(Minecraft client) {
        return client.player != null && (ownPackGun != null
                ? GunModels.matchesPack(client.player.getMainHandItem(), ownPackGun) : legacyModel(client));
    }

    private static boolean legacyModel(Minecraft client) {
        return GunModels.matches(client.player.getMainHandItem(), ownGunType);
    }

    private record DryAttack(long equipment, int slot, UUID item, long sequence) {
        boolean matches(LocalPlayer player, Snapshot state) {
            return state.equipment() == equipment && player.getInventory().getSelectedSlot() == slot
                    && GunPackIcons.matchesInspectItem(player.getMainHandItem(), item);
        }
    }

    private record Observed(GunType gunType, Snapshot state, int updated, int shotUntil) {
    }
}
