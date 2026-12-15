package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunType;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackAudio;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Request;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.EntityHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GlockClient {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static GunType ownGunType;
    private static boolean controlsActive;
    private static boolean aiming;

    private final Map<Integer, Observed> observers = new HashMap<>();
    private KeyMapping reload;
    private UUID session;
    private Snapshot own;
    private long sequence;
    private int ticks;
    private int nextAim;
    private boolean desiredAim;

    void register() {
        GlockPackRender.register();
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockStatePayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), null, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockEmptyReloadPayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), AudioCue.EMPTY_RELOAD, false));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockCancelReloadPayload.TYPE,
                (payload, context) -> onState(context.client(), GunType.GLOCK_17, payload.snapshot(), AudioCue.CANCEL_RELOAD, false));
        PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) ->
                ClientPlayNetworking.registerGlobalReceiver(channels.state(),
                        (payload, context) -> onGunState(context.client(), gunType, payload.state(), false)));
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (GlockPackRender.hasM4A1Muzzle()) {
                ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GunPayload.M4A1_MUZZLE_SHOT, (payload, context) -> {
                    var packet = payload.state();
                    if (packet != null && packet.snapshot().equipped() && packet.snapshot().effect() == Effect.SHOT) {
                        onState(context.client(), GunType.M4A1, packet.snapshot(), packet.cue(), packet.cue() != null, true);
                    }
                });
            }
            PortPayloads.GunPayload.CHANNELS.forEach((gunType, channels) -> {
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
        ClientPreAttackCallback.EVENT.register((client, player, presses) -> {
            if (!controlsActive || !hasModel(client)) {
                return false;
            }
            if (presses > 0) {
                send(Action.FIRE);
            }
            return true;
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.parse("taczport:glock"),
                this::drawHud);
    }

    void updateSession(UUID value) {
        if (java.util.Objects.equals(session, value)) {
            return;
        }
        session = value;
        observers.clear();
        GlockPackRender.clear();
        GlockPackAudio.clear(Minecraft.getInstance());
        own = null;
        ownGunType = null;
        sequence = 0;
        controlsActive = false;
        aiming = false;
        desiredAim = false;
        nextAim = ticks;
    }

    void tick(Minecraft client) {
        ticks++;
        GlockPackRender.expire();
        GlockPackAudio.tick(client);
        observers.values().removeIf(value -> ticks - value.updated() > 24);
        controlsActive = session != null && own != null && own.equipped() && hasModel(client)
                && ClientPlayNetworking.canSend(PortPayloads.GlockActionPayload.TYPE);
        aiming = controlsActive && own.aiming() && client.gui.screen() == null;
        boolean reloadPressed = false;
        while (reload.consumeClick()) {
            reloadPressed = true;
        }
        if (!controlsActive) {
            desiredAim = false;
            return;
        }
        if (reloadPressed && client.gui.screen() == null) {
            send(own.reloading() ? Action.CANCEL : Action.RELOAD);
        }
        boolean held = client.gui.screen() == null && client.options.keyUse.isDown();
        if (held != desiredAim || (held != own.aiming() && ticks - nextAim >= 0)) {
            desiredAim = held;
            nextAim = ticks + 4;
            send(held ? Action.AIM : Action.LOWER);
        }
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
        if (gunType == GunType.GLOCK_17 && ownPlayer && emptyReload && !playSound) {
            return;
        }
        long now = System.nanoTime();
        GlockPackRender.accept(gunType, value, ownPlayer, cue, showMuzzle, now);
        GlockPackAudio.accept(client, gunType, value, ownPlayer, playSound ? cue : null, now);
        if (ownPlayer) {
            if (own == null || own.equipment() != value.equipment()) {
                sequence = 0;
                desiredAim = false;
            }
            own = value;
            ownGunType = value.equipped() ? gunType : null;
            if (value.effect() != Effect.NONE) {
                LOGGER.info("{} local {} magazine={} chamber={} reserve={}",
                        gunType.displayName, value.effect(), value.magazine(), value.chambered(), value.reserve());
            }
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

    private void send(Action action) {
        if (controlsActive) {
            ClientPlayNetworking.send(new PortPayloads.GlockActionPayload(
                    new Request(session, own.equipment(), ++sequence, action)));
        }
    }

    private void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (controlsActive && own != null && hasModel(client)) {
            String status = own.reloading() ? "장전 중" : own.aiming() ? "조준" : "단발";
            String label = ownGunType.displayName + "  " + own.magazine() + " + " + (own.chambered() ? 1 : 0)
                    + "  |  예비 " + own.reserve() + "  |  " + status;
            graphics.text(client.font, label, 8, graphics.guiHeight() - 56, 0xFFFFFFFF);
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
        return client.player != null && GunModels.matches(client.player.getMainHandItem(), ownGunType);
    }

    private record Observed(GunType gunType, Snapshot state, int updated, int shotUntil) {
    }
}
