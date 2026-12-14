package io.github.minsuho.taczport.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackAudio;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Request;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.EntityHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GlockClient {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final Identifier MODEL = Identifier.parse(GlockProtocol.MODEL);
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
        PayloadTypeRegistry.serverboundPlay().register(PortPayloads.GlockActionPayload.TYPE,
                PortPayloads.GlockActionPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PortPayloads.GlockStatePayload.TYPE,
                PortPayloads.GlockStatePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PortPayloads.GlockEmptyReloadPayload.TYPE,
                PortPayloads.GlockEmptyReloadPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockStatePayload.TYPE,
                (payload, context) -> onState(context.client(), payload.snapshot(), false, null));
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockEmptyReloadPayload.TYPE,
                (payload, context) -> onState(context.client(), payload.snapshot(), true, null));
        PayloadTypeRegistry.clientboundPlay().register(PortPayloads.GlockAudioPayload.TYPE,
                PortPayloads.GlockAudioPayload.CODEC);
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (GlockPackAudio.isReady()) {
                ClientPlayNetworking.registerGlobalReceiver(PortPayloads.GlockAudioPayload.TYPE, (payload, context) -> {
                    var audio = payload.state();
                    if (audio != null) {
                        onState(context.client(), audio.snapshot(), audio.cue() == AudioCue.EMPTY_RELOAD, audio.cue());
                    }
                });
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

    private void onState(Minecraft client, Snapshot value, boolean emptyReload, AudioCue audio) {
        if (value == null || !value.session().equals(session) || client.player == null) {
            return;
        }
        boolean ownPlayer = client.player.getId() == value.entityId();
        if (ownPlayer && emptyReload && audio == null) {
            return;
        }
        long now = System.nanoTime();
        GlockPackRender.accept(value, ownPlayer, emptyReload, now);
        GlockPackAudio.accept(client, value, ownPlayer, audio, now);
        if (ownPlayer) {
            if (own == null || own.equipment() != value.equipment()) {
                sequence = 0;
                desiredAim = false;
            }
            own = value;
            if (value.effect() != Effect.NONE) {
                LOGGER.info("Glock 17 local {} magazine={} chamber={} reserve={}",
                        value.effect(), value.magazine(), value.chambered(), value.reserve());
            }
        } else if (value.equipped()) {
            Observed previous = observers.get(value.entityId());
            int shot = value.effect() == Effect.SHOT ? ticks + 5 : previous == null ? ticks : previous.shotUntil();
            observers.put(value.entityId(), new Observed(value, ticks, shot));
            if (value.effect() != Effect.NONE) {
                LOGGER.info("Glock 17 observer {} entity={}", emptyReload ? "RELOAD_EMPTY" : value.effect(), value.entityId());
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
            String label = "Glock 17  " + own.magazine() + " + " + (own.chambered() ? 1 : 0)
                    + "  |  예비 " + own.reserve() + "  |  " + status;
            graphics.text(client.font, label, 8, graphics.guiHeight() - 56, 0xFFFFFFFF);
        }
        if (client.hitResult instanceof EntityHitResult hit) {
            Observed observed = observers.get(hit.getEntity().getId());
            if (observed != null) {
                String status = ticks - observed.shotUntil() < 0 ? "사격" : observed.state().reloading() ? "장전"
                        : observed.state().aiming() ? "조준" : "장착";
                String label = "Glock 17  " + status;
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
        return client.player != null && MODEL.equals(client.player.getMainHandItem().get(DataComponents.ITEM_MODEL));
    }

    private record Observed(Snapshot state, int updated, int shotUntil) {
    }
}
