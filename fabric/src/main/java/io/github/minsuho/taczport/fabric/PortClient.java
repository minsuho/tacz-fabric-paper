package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.PortPayloads.HelloPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.WelcomePayload;
import io.github.minsuho.taczport.fabric.gunpack.WorkbenchPackModels;
import io.github.minsuho.taczport.fabric.gunpack.WorkbenchRenderData;
import io.github.minsuho.taczport.gun.WorkbenchKind;
import io.github.minsuho.taczport.protocol.PortProtocol;
import io.github.minsuho.taczport.protocol.PortProtocol.Hello;
import io.github.minsuho.taczport.protocol.PortProtocol.Welcome;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

public final class PortClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final int RETRY_TICKS = 20;
    private static final int REFRESH_TICKS = 100;
    private static final int EXPIRY_TICKS = 140;

    private final GlockClient glock = new GlockClient();
    private ClientPacketListener connection;
    private long pendingNonce;
    private int tick;
    private int nextHello;
    private int lastWelcome;
    private Welcome server;

    @Override
    public void onInitializeClient() {
        WorkbenchPackModels.register();
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.WorkbenchVisualPayload.TYPE, (payload, context) -> {
            var visual = payload.visual();
            applyWorkbenchVisual(context.client(), visual.x(), visual.y(), visual.z(),
                    visual.gunWorkbench() ? WorkbenchKind.GUN : WorkbenchKind.NONE);
        });
        ClientPlayNetworking.registerGlobalReceiver(PortPayloads.WorkbenchKindVisualPayload.TYPE, (payload, context) -> {
            var visual = payload.visual();
            applyWorkbenchVisual(context.client(), visual.x(), visual.y(), visual.z(), visual.kind());
        });
        ClientPlayNetworking.registerGlobalReceiver(WelcomePayload.TYPE,
                (payload, context) -> onWelcome(context.client().getConnection(), payload.welcome()));
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> reset(listener));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
            if (listener == connection) {
                reset(null);
            }
        });
        glock.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            onTick(client);
            glock.tick(client);
        });
    }

    private static void applyWorkbenchVisual(Minecraft client, int x, int y, int z, WorkbenchKind kind) {
        if (client.level != null && client.level.getBlockEntity(new BlockPos(x, y, z))
                instanceof BarrelBlockEntity barrel) {
            ((WorkbenchRenderData) barrel).taczport$setWorkbenchKind(kind);
        }
    }

    private void reset(ClientPacketListener listener) {
        connection = listener;
        glock.updateSession(null);
        pendingNonce = 0;
        tick = 0;
        nextHello = 0;
        lastWelcome = 0;
        server = null;
    }

    private void onTick(Minecraft client) {
        if (connection == null) {
            return;
        }
        if (connection != client.getConnection()) {
            // A proxy can return to configuration without a Fabric PLAY disconnect event.
            reset(null);
            return;
        }
        tick++;
        if (!ClientPlayNetworking.canSend(HelloPayload.TYPE)) {
            server = null;
            glock.updateSession(null);
            pendingNonce = 0;
            nextHello = tick;
            return;
        }
        if (server != null && tick - lastWelcome >= EXPIRY_TICKS) {
            LOGGER.info("TaCZ port server confirmation expired.");
            glock.updateSession(null);
            server = null;
        }
        if (tick - nextHello < 0) {
            return;
        }

        pendingNonce = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        ClientPlayNetworking.send(new HelloPayload(new Hello(PortProtocol.VERSION, pendingNonce)));
        nextHello = tick + RETRY_TICKS;
    }

    private void onWelcome(ClientPacketListener listener, Welcome reply) {
        if (connection == null || listener != connection || reply == null
                || pendingNonce == 0 || reply.nonce() != pendingNonce) {
            return;
        }
        pendingNonce = 0;
        lastWelcome = tick;
        nextHello = tick + REFRESH_TICKS;

        if (server == null || !server.serverSession().equals(reply.serverSession())
                || server.protocol() != reply.protocol() || !server.gameVersion().equals(reply.gameVersion())
                || server.packsSupported() != reply.packsSupported()) {
            LOGGER.info("TaCZ port welcome nonce={} protocol={} game={} session={} packs={} compatible={}",
                    reply.nonce(), reply.protocol(), reply.gameVersion(), reply.serverSession(),
                    reply.packsSupported(), reply.protocol() == PortProtocol.VERSION);
        }
        server = reply;
        glock.updateSession(reply.protocol() == PortProtocol.VERSION ? reply.serverSession() : null);
    }
}
