package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.fabric.PortPayloads.GlockActionPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.GlockAudioPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.GlockCancelReloadPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.GlockStatePayload;
import io.github.minsuho.taczport.fabric.PortPayloads.GunPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.M4A1ModePayload;
import io.github.minsuho.taczport.fabric.PortPayloads.HelloPayload;
import io.github.minsuho.taczport.fabric.PortPayloads.WelcomePayload;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.GlockActionWindow;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.HotMinigunSlots;
import io.github.minsuho.taczport.gun.LauncherBallistics;
import io.github.minsuho.taczport.gun.ShotgunPellets;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.LoadedAmmo;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.M1014Reload;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import io.github.minsuho.taczport.protocol.Kar98Motion.Clip;
import io.github.minsuho.taczport.gun.Taurus943Reload;
import io.github.minsuho.taczport.protocol.M1014ReloadState;
import io.github.minsuho.taczport.protocol.M1014ReloadState.Motion;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import io.github.minsuho.taczport.gun.ConfirmedDryFire;
import io.github.minsuho.taczport.protocol.DryFireConfirmation;
import io.github.minsuho.taczport.protocol.InspectDrawHold;
import io.github.minsuho.taczport.protocol.PackObserverShot;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.ModeState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Request;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import io.github.minsuho.taczport.protocol.M4A1Impact;
import io.github.minsuho.taczport.protocol.PortProtocol;
import io.github.minsuho.taczport.protocol.PortProtocol.Hello;
import io.github.minsuho.taczport.protocol.PortProtocol.Welcome;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class GlockSingleplayer {
    private static GlockSingleplayer active;

    private final MinecraftServer server;
    private final LauncherShots launcherShots = new LauncherShots();
    private final UUID session = UUID.randomUUID();
    private final Set<UUID> b93rObservers = new HashSet<>();
    private final HotMinigunSlots<UUID> hotMiniguns = new HotMinigunSlots<>();
    private UUID owner;
    private long tick;
    private long lastEquipment;
    private Equipped equipped;
    private boolean reloading;
    private boolean invalidItem;

    private GlockSingleplayer(MinecraftServer server) {
        this.server = server;
    }

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(PortPayloads.RefitClickPayload.TYPE,
                (payload, context) -> FabricRefitMenu.receive(context.player(), payload.request()));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            if (!server.isDedicatedServer()) {
                active = new GlockSingleplayer(server);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (active != null && active.server == server) {
                active = null;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (active != null && active.server == server) {
                active.tick();
            }
        });
        ServerPlayConnectionEvents.INIT.register((handler, server) -> {
            GlockSingleplayer world = active;
            if (world != null && world.server == server) {
                ServerPlayNetworking.registerReceiver(handler, HelloPayload.TYPE,
                        (payload, context) -> world.hello(context.player(), payload.hello()));
                if (server.isSingleplayerOwner(handler.player.nameAndId())) {
                    // Advertise support to the owner. The existing FIRE channel carries the request.
                    ServerPlayNetworking.registerReceiver(handler, PortPayloads.DryFireConfirmationPayload.TYPE,
                            (payload, context) -> {});
                    ServerPlayNetworking.registerReceiver(handler, PortPayloads.ScoutZoomPayload.TYPE,
                            (payload, context) -> world.handleScoutZoom(context.player(), payload.request()));
                    ServerPlayNetworking.registerReceiver(handler, GlockActionPayload.TYPE,
                            (payload, context) -> world.handle(context.player(), payload.request(), null));
                    ServerPlayNetworking.registerReceiver(handler, PortPayloads.PackMuzzlePayload.TYPE, (payload, context) -> {
                        var request = payload.request();
                        if (request != null) {
                            world.handle(context.player(), request.action(), request.id());
                        }
                    });
                    ServerPlayNetworking.registerReceiver(handler, PortPayloads.PackMuzzlePayload.AUTO, (payload, context) -> {
                        var request = payload.request();
                        if (request != null) {
                            world.handle(context.player(), request.action(), GunType.AUG_ID.equals(request.id()) ? request.id() : null);
                        }
                    });
                }
            }
        });
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            if (active != null && active.server == destination.getServer()) {
                active.launcherShots.cancel(player);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (active != null && active.server == server) {
                var id = handler.player.getUUID();
                active.b93rObservers.remove(id);
                active.hotMiniguns.forget(id);
                active.launcherShots.cancel(handler.player);
                if (id.equals(active.owner)) {
                    active.clearB93RObservers(handler.player);
                    active.owner = null;
                    active.equipped = null;
                    active.reloading = false;
                    active.invalidItem = false;
                }
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (active != null && active.server == server) {
                var player = handler.player;
                for (int slot = 0; slot < ReloadAmmo.SLOT_COUNT; slot++) {
                    observeMinigunSlot(player, slot, player.getInventory().getItem(slot));
                }
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> {
            if (environment == Commands.CommandSelection.INTEGRATED) {
                dispatcher.register(Commands.literal(RefitSession.COMMAND).executes(context ->
                        context.getSource().getEntity() instanceof ServerPlayer player && FabricRefitMenu.open(player) ? 1 : 0));
                dispatcher.register(Commands.literal("taczport")
                        .requires(PermissionPredicates.custom(context ->
                                context.get(PermissionContext.ENTITY) instanceof ServerPlayer player
                                        && player.level().getServer().isSingleplayerOwner(player.nameAndId()), true))
                        .then(Commands.literal("give").executes(context -> give(context.getSource(), GunType.GLOCK_17)))
                        .then(Commands.literal("give-deagle").executes(context -> give(context.getSource(), GunType.DEAGLE)))
                        .then(Commands.literal("give-m4a1").executes(context -> give(context.getSource(), GunType.M4A1)))
                        .then(Commands.literal("give-hk416d").executes(context -> give(context.getSource(), GunType.HK416D)))
                        .then(Commands.literal("give-b93r").executes(context -> give(context.getSource(), GunType.B93R)))
                        .then(Commands.literal("give-exp3").executes(context -> giveOptic(context.getSource())))
                        .then(Commands.literal("give-creative-ammo-box")
                                .then(Commands.argument("caliber", StringArgument.greedyString()).executes(context ->
                                        creativeBox(context.getSource(), StringArgument.getString(context, "caliber"), false))))
                        .then(Commands.literal("set-creative-ammo-box")
                                .then(Commands.argument("caliber", StringArgument.greedyString()).executes(context ->
                                        creativeBox(context.getSource(), StringArgument.getString(context, "caliber"), true))))
                        .then(Commands.literal("attach-exp3").executes(context -> setOptic(context.getSource(), true)))
                        .then(Commands.literal("detach-exp3").executes(context -> setOptic(context.getSource(), false)))
                        .then(Commands.literal("glock-status").executes(context -> inspect(context.getSource()))));
            }
        });
    }

    private void hello(ServerPlayer player, Hello hello) {
        if (hello == null || !ServerPlayNetworking.canSend(player, WelcomePayload.TYPE)) {
            return;
        }
        boolean isOwner = server.isSingleplayerOwner(player.nameAndId());
        if (!isOwner && !ServerPlayNetworking.canSend(player, GunPayload.CHANNELS.get(GunType.B93R).state())) {
            return;
        }
        ServerPlayNetworking.send(player, new WelcomePayload(new Welcome(PortProtocol.VERSION, hello.nonce(),
                session, server.getServerVersion(), false)));
        if (hello.protocol() == PortProtocol.VERSION && ServerPlayNetworking.canSend(player, GlockStatePayload.TYPE)) {
            if (isOwner) {
                owner = player.getUUID();
            } else {
                b93rObservers.add(player.getUUID());
            }
        }
    }

    private void tick() {
        tick++;
        launcherShots.tick();
        if (!hotMiniguns.isEmpty()) {
            var catalog = FabricWorkbench.catalog(server);
            if (catalog != null && catalog.externalGun(GunType.MINIGUN_ID) != null) {
                // Advance recorded warm inventory items so a slot move sees the current heat.
                hotMiniguns.cool((id, slot) -> coolStowedMinigun(server.getPlayerList().getPlayer(id), slot, catalog));
            }
        }
        ServerPlayer player = owner == null ? null : server.getPlayerList().getPlayer(owner);
        if (player == null) {
            return;
        }
        // Check the held item before the feed tick so a slot change cancels the pending reload.
        GlockState gun = refresh(player);
        if (gun == null) {
            return;
        }
        publishInspectDrawReady(player);
        if (gun.heat() != null) {
            var window = equipped.window();
            var cooled = window.coolHeld(tick, gun);
            if (cooled != gun) {
                writeHeldHeat(player, cooled);
            }
            if (window.takeBurstShot(tick, cooled)) {
                fire(player, cooled, false);
            } else if (tick % 10 == 0) {
                publish(player, cooled, Effect.NONE, null);
            }
            return;
        }
        var kar98Step = equipped.window().takeManualStep(tick, gun,
                () -> GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
        if (kar98Step != null) {
            stepKar98(player, gun, kar98Step);
            return;
        }
        if (equipped.window().startAutomaticCycle(tick, gun)) {
            publishKar98(player, gun, Effect.NONE, equipped.window().fastCycle(tick) ? Clip.BOLT_FAST : Clip.BOLT);
            return;
        }
        var taurus = equipped.window().takeTaurus943Step(tick, gun,
                () -> GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
        if (taurus != Taurus943Reload.Step.NONE) {
            switch (taurus) {
                case NONE -> { }
                case RETURN -> {
                    if (gun.magazine() != 0) {
                        if (GlockSingleplayerItems.returnReloadAmmo(player, gun)) {
                            publish(player, gun.emptyMagazine(), Effect.NONE, null);
                        } else {
                            equipped.window().finishTaurus943Reload(tick);
                            publish(player, gun, Effect.NONE, null, false, Motion.END);
                        }
                    }
                }
                case LOOP -> publish(player, gun, Effect.NONE, null, false, Motion.LOOP);
                case INSERT -> feed(player, gun, M1014Reload.Step.INSERT);
                case END -> publish(player, gun, Effect.NONE, null, false, Motion.END);
            }
            return;
        }
        var step = equipped.window().takeM1014Step(tick, gun,
                () -> GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
        if (step != M1014Reload.Step.NONE) {
            switch (step) {
                case NONE -> { }
                case CHAMBER, INSERT -> {
                    if (!feed(player, gun, step)) {
                        equipped.window().finishM1014Reload(tick);
                        publish(player, gun, Effect.NONE, null, false, Motion.END);
                    }
                }
                case END_CHAMBER -> {
                    var cycled = gun.cycleManual();
                    if (cycled != gun) {
                        writeHeld(player, cycled);
                        publish(player, cycled, Effect.FED, null);
                    }
                }
                case LOOP -> publish(player, gun, Effect.NONE, null, false, Motion.LOOP);
                case END -> publish(player, gun, Effect.NONE, null, false, Motion.END);
            }
            return;
        }
        if (equipped.window().takeFeed(tick) && feed(player, gun, M1014Reload.Step.NONE)) {
            return;
        }
        if (equipped.window().takeBurstShot(tick, gun)) {
            fire(player, gun, false);
            return;
        }
        // Periodic snapshots refresh the client's expiring view and reflect reserve changes.
        if (reloading != equipped.window().reloading(tick) || tick % 10 == 0) {
            publish(player, gun, Effect.NONE, null);
        }
    }

    private void publishInspectDrawReady(ServerPlayer player) {
        if (equipped.window().takeInspectDrawReady(tick)
                && ServerPlayNetworking.canSend(player, PortPayloads.InspectDrawReadyPayload.TYPE)) {
            var ready = new InspectDrawReady(session, equipped.number(), player.getId(), equipped.slot(), equipped.item());
            ServerPlayNetworking.send(player, new PortPayloads.InspectDrawReadyPayload(ready));
        }
    }

    private void publishInspectDrawHold(ServerPlayer player) {
        int remaining = equipped.window().inspectDrawRemaining(tick);
        if (remaining > 0 && ServerPlayNetworking.canSend(player, PortPayloads.InspectDrawHoldPayload.TYPE)) {
            var equipment = new InspectDrawReady(session, equipped.number(), player.getId(), equipped.slot(), equipped.item());
            ServerPlayNetworking.send(player, new PortPayloads.InspectDrawHoldPayload(new InspectDrawHold(equipment, remaining)));
        }
    }

    private boolean feed(ServerPlayer player, GlockState gun, M1014Reload.Step step) {
        var supply = GlockSingleplayerItems.feed(player.getInventory(), gun.gunType().ammoType, gun.roundsToFeed(step));
        int used = supply.rounds();
        if (used == 0) {
            return false;
        }
        GlockState loaded = gun.feed(used, step);
        writeFed(player, gun, loaded, supply, step == M1014Reload.Step.CHAMBER);
        publish(player, loaded, Effect.FED, null);
        return true;
    }

    private GlockState refresh(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        boolean canEquip = player.isAlive() && !player.isSpectator();
        var catalog = FabricWorkbench.catalog(server);
        GlockState gun = canEquip ? GlockSingleplayerItems.read(held, catalog == null ? GunPackCatalog.empty() : catalog) : null;
        boolean outdated = gun != null && gun.gunType().external()
                && !ServerPlayNetworking.canSend(player, PortPayloads.PackGunStatePayload.TYPE);
        var channels = gun == null ? null : GunPayload.CHANNELS.get(gun.gunType());
        if (outdated || channels != null && !ServerPlayNetworking.canSend(player, channels.state())) {
            gun = null;
        }
        if (gun == null) {
            if (equipped != null) {
                clearB93RObservers(player);
                equipped = null;
                publish(player, null, Effect.NONE, AudioCue.CANCEL_RELOAD);
            }
            boolean marked = canEquip && GlockSingleplayerItems.marked(held);
            String id = marked ? GlockSingleplayerItems.packGunId(held) : null;
            if (marked && !invalidItem && (id == null || catalog != null)) {
                player.sendSystemMessage(id == null ? Component.translatable("message.taczport.glock_invalid")
                        : Component.literal(outdated ? id + "을 사용하려면 새 TaCZ Fabric 클라이언트가 필요합니다."
                        : id + " 장비를 사용할 수 없습니다. 월드 건팩 정의가 없거나 저장된 규칙과 다릅니다."));
                invalidItem = true;
            } else if (!marked) {
                invalidItem = false;
            }
            return null;
        }
        invalidItem = false;
        int slot = player.getInventory().getSelectedSlot();
        if (equipped == null || equipped.player() != player || equipped.level() != player.level()
                || equipped.slot() != slot || !equipped.item().equals(gun.id()) || equipped.gunType() != gun.gunType()) {
            clearB93RObservers(player);
            equipped = new Equipped(player, player.level(), slot, gun.id(), gun.gunType(), ++lastEquipment,
                    new GlockActionWindow(tick, gun.gunType()));
            if (catalog != null) {
                GlockSingleplayerItems.prepareScoutZoom(player, held, gun.gunType(), catalog);
            }
            publish(player, gun, Effect.NONE, null);
            publishInspectDrawHold(player);
            if (supportsMode(player, gun)) {
                sendMode(player, gun);
            }
        }
        return gun;
    }

    static boolean magazineExchangeBlocked(ServerPlayer player, UUID item) {
        return active != null && active.equipped != null && active.equipped.player() == player
                && item.equals(active.equipped.item()) && active.equipped.window().blocksMagazineExchange(active.tick);
    }

    public static void heldSlotChanged(ServerPlayer player) {
        if (active != null && active.equipped != null && active.equipped.player() == player
                && (active.equipped.gunType() == GunType.B93R || active.equipped.gunType().m1014Reload != null
                        || active.equipped.gunType().manualAction() || active.equipped.gunType().openBolt()
                        || active.equipped.gunType().external() && active.equipped.gunType().publishesFireMode())
                && active.equipped.slot() != player.getInventory().getSelectedSlot()) {
            active.clearB93RObservers(player);
            active.equipped = null;
            active.publish(player, null, Effect.NONE, AudioCue.CANCEL_RELOAD);
        }
    }

    private void handleScoutZoom(ServerPlayer player, ScoutZoomRequest request) {
        if (request == null || !player.getUUID().equals(owner) || !session.equals(request.session())) {
            return;
        }
        var gun = refresh(player);
        var catalog = FabricWorkbench.catalog(server);
        if (gun != null && catalog != null && equipped.number() == request.equipment() && equipped.slot() == request.slot()
                && equipped.window().aiming()) {
            GlockSingleplayerItems.selectScoutZoom(player, gun.gunType(), catalog, request);
        }
    }

    private void handle(ServerPlayer player, Request request, String muzzleId) {
        if (request == null || !player.getUUID().equals(owner) || !session.equals(request.session())) {
            return;
        }
        GlockState gun = refresh(player);
        if (gun == null || request.equipment() != equipped.number() || !equipped.window().accept(request.sequence())) {
            return;
        }
        GlockActionWindow window = equipped.window();
        switch (request.action()) {
            case FIRE, AUTO_FIRE -> {
                boolean repeat = request.action() == Action.AUTO_FIRE;
                if (!repeat && window.startManualCycle(tick, gun)) {
                    publishKar98(player, gun, Effect.NONE, window.fastCycle(tick) ? Clip.BOLT_FAST : Clip.BOLT);
                    return;
                }
                if ((repeat || gun.fireMode() == FireMode.BURST) && !supportsMode(player, gun)) {
                    return;
                }
                var heat = gun.heat();
                // A repeat needs ammo only when the Minigun is unlocked and ready.
                boolean hasInventoryAmmo = heat != null && (!repeat || (!heat.locked() && window.ready(tick)))
                        && GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) > 0;
                if (window.tryShot(tick, gun, repeat, hasInventoryAmmo)) {
                    boolean localMuzzle = muzzleId != null && gun.gunType().external() && muzzleId.equals(gun.gunType().packId);
                    GlockState next = fire(player, gun, localMuzzle, repeat ? 0 : request.sequence());
                    if (gun.immediateShots() > 1) {
                        fire(player, next, localMuzzle);
                    }
                } else if (!repeat && window.canConfirmLockedEmptyMinigun(tick, gun, hasInventoryAmmo)) {
                    confirmDryFire(player, gun, request.sequence());
                }
            }
            case SELECT_MODE -> {
                if (gun.gunType().hasFireSelector() && supportsMode(player, gun) && window.canSelectMode(tick)) {
                    if (gun.heat() == null) {
                        window.cancelBurst();
                    }
                    GlockState selected = gun.selectFireMode();
                    writeHeld(player, selected);
                    sendMode(player, selected);
                }
            }
            case AIM -> {
                if (window.canAim(tick)) {
                    window.aim(true, tick);
                }
                publish(player, gun, Effect.NONE, null);
            }
            case LOWER -> {
                window.aim(false, tick);
                publish(player, gun, Effect.NONE, null);
            }
            case RELOAD -> {
                if (window.canReload(tick) && gun.needsReload()
                        && GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) > 0) {
                    boolean singleShell = gun.gunType().m1014Reload != null;
                    boolean empty = singleShell ? !gun.chambered() : gun.total() == 0;
                    boolean scoped = gun.gunType().kar98 != null
                            && GunPackCatalog.KAR98_SCOPE_ID.equals(GlockSingleplayerItems.packScope(player.getMainHandItem()));
                    window.beginReload(tick, gun, scoped);
                    if (gun.gunType().kar98 != null) {
                        publishKar98(player, gun, Effect.RELOAD, empty && !scoped ? Clip.CLIP_RELOAD : Clip.INTRO);
                    } else {
                        publish(player, gun, Effect.RELOAD, empty ? AudioCue.EMPTY_RELOAD : AudioCue.START,
                                false, singleShell || GunType.TAURUS_943_ID.equals(gun.gunType().packId) ? Motion.INTRO : null);
                    }
                }
            }
            case CANCEL -> {
                if (GunType.TAURUS_943_ID.equals(gun.gunType().packId)) {
                    if (window.finishTaurus943Reload(tick)) {
                        publish(player, gun, Effect.NONE, null, false, Motion.END);
                    }
                } else if (gun.gunType().kar98 != null) {
                    if (window.cancelKar98Reload(tick)) {
                        publishKar98(player, gun, Effect.NONE, Clip.END);
                    }
                } else if (gun.gunType().m1014Reload != null) {
                    if (window.finishM1014Reload(tick)) {
                        publish(player, gun, Effect.NONE, null, false, Motion.END);
                    }
                } else if (window.reloading(tick)) {
                    window.cancelReload();
                    publish(player, gun, Effect.NONE, AudioCue.CANCEL_RELOAD);
                }
            }
        }
    }

    private static boolean supportsMode(ServerPlayer player, GlockState gun) {
        return gun.gunType().publishesFireMode() && ServerPlayNetworking.canSend(player, M4A1ModePayload.TYPE);
    }

    private void sendMode(ServerPlayer player, GlockState gun) {
        ServerPlayNetworking.send(player, new M4A1ModePayload(new ModeState(session, equipped.number(), gun.fireMode())));
    }

    private static void writeHeld(ServerPlayer player, GlockState state) {
        GlockSingleplayerItems.write(player.getMainHandItem(), state);
        player.getInventory().setChanged();
    }

    private static void writeFed(ServerPlayer player, GlockState previous, GlockState state, ReloadAmmo.Feed supply,
                                 boolean intoChamber) {
        var item = player.getMainHandItem();
        var virtual = LoadedAmmo.feed(GlockSingleplayerItems.virtualRounds(item, previous), previous.total(), supply, intoChamber);
        GlockSingleplayerItems.write(item, state, virtual);
        player.getInventory().setChanged();
    }

    public static void observeMinigunSlot(ServerPlayer player, int slot, ItemStack stack) {
        var world = active;
        if (world == null || world.server != player.level().getServer() || slot < 0 || slot >= ReloadAmmo.SLOT_COUNT) {
            return;
        }
        var id = player.getUUID();
        boolean warm = GlockSingleplayerItems.warmMinigun(stack);
        world.hotMiniguns.observe(id, slot, warm);
    }

    public static ContainerListener minigunSlotListener(ServerPlayer player) {
        return new ContainerListener() {
            @Override
            public void slotChanged(AbstractContainerMenu menu, int index, ItemStack stack) {
                var slot = menu.getSlot(index);
                if (slot.container == player.getInventory()) {
                    var world = active;
                    boolean wasWarm = world != null && world.hotMiniguns.tracks(player.getUUID(), slot.getContainerSlot());
                    observeMinigunSlot(player, slot.getContainerSlot(), stack);
                    if (world != null && (wasWarm || GlockSingleplayerItems.warmMinigun(stack)
                            || world.hotMiniguns.tracks(player.getUUID(), Inventory.SLOT_OFFHAND))) {
                        observeMinigunSlot(player, Inventory.SLOT_OFFHAND, player.getOffhandItem());
                    }
                }
            }

            @Override
            public void dataChanged(AbstractContainerMenu menu, int index, int value) {
            }
        };
    }

    private static boolean coolStowedMinigun(ServerPlayer player, int slot, GunPackCatalog catalog) {
        if (player == null) {
            return false;
        }
        var inventory = player.getInventory();
        var stack = inventory.getItem(slot);
        if (!GlockSingleplayerItems.warmMinigun(stack)) {
            return false;
        }
        if (slot == inventory.getSelectedSlot()) {
            return true;
        }
        GlockState gun = GlockSingleplayerItems.read(stack, catalog);
        if (gun == null || gun.heat() == null) {
            return false;
        }
        var heat = gun.heat().coolStowed();
        GlockSingleplayerItems.writeHeat(stack, heat);
        inventory.setChanged();
        return heat.amount() > 0;
    }

    private void writeHeldHeat(ServerPlayer player, GlockState gun) {
        var inventory = player.getInventory();
        GlockSingleplayerItems.writeHeat(player.getMainHandItem(), gun.heat());
        inventory.setChanged();
        hotMiniguns.observe(player.getUUID(), inventory.getSelectedSlot(), gun.heat().amount() > 0);
    }

    private void confirmDryFire(ServerPlayer player, GlockState gun, long drySequence) {
        if (drySequence > 0 && ConfirmedDryFire.supports(gun.gunType().packId)
                && ServerPlayNetworking.canSend(player, PortPayloads.DryFireConfirmationPayload.TYPE)) {
            var confirmation = new DryFireConfirmation(session, equipped.number(), drySequence,
                    player.getId(), equipped.slot(), equipped.item());
            ServerPlayNetworking.send(player, new PortPayloads.DryFireConfirmationPayload(confirmation));
        }
    }

    private GlockState fire(ServerPlayer player, GlockState gun, boolean packMuzzle) {
        return fire(player, gun, packMuzzle, 0);
    }

    private GlockState fire(ServerPlayer player, GlockState gun, boolean packMuzzle, long drySequence) {
        GlockState next = null;
        if (gun.heat() != null) {
            if (GlockSingleplayerItems.consume(player.getInventory(), gun.gunType().ammoType, 1) == 1) {
                next = gun.withHeat(gun.heat().afterShot());
            } else {
                equipped.window().cancelBurst();
            }
        } else if (gun.total() > 0) {
            next = gun.fire();
        }
        if (next == null) {
            publish(player, gun, Effect.DRY, null);
            confirmDryFire(player, gun, drySequence);
            return gun;
        }
        if (next.heat() != null) {
            writeHeldHeat(player, next);
        } else {
            var held = player.getMainHandItem();
            var virtual = LoadedAmmo.fire(GlockSingleplayerItems.virtualRounds(held, gun), gun.total(), next.total());
            GlockSingleplayerItems.write(held, next, virtual);
            player.getInventory().setChanged();
        }
        ServerLevel level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        var launcher = LauncherBallistics.forGun(gun.gunType().packId);
        var pellets = ShotgunPellets.forGun(gun.gunType());
        if (launcher != null) {
            launcherShots.launch(player, launcher);
        } else if (pellets != null) {
            ShotgunHits.fire(player, pellets, gun.fireMode(), equipped.window().aiming(), eye, direction);
        } else {
            Vec3 limit = eye.add(direction.scale(32));
            var blockHit = level.clip(new ClipContext(eye, limit, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 end = blockHit.getLocation();
            var entityHit = ProjectileUtil.getEntityHitResult(player, eye, end,
                    player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                    entity -> entity instanceof LivingEntity && !(entity instanceof Player)
                            && entity.isAlive() && entity.isPickable(),
                    eye.distanceToSqr(end));
            if (entityHit != null) {
                GunHits.damage(level, player, entityHit.getEntity(), player.damageSources().playerAttack(player), 4f,
                        eye, entityHit.getLocation());
            }
            if (entityHit != null || blockHit.getType() != HitResult.Type.MISS) {
                Vec3 impact = entityHit == null ? end : entityHit.getLocation();
                level.sendParticles(ParticleTypes.CRIT, impact.x, impact.y, impact.z, 6, .12, .12, .12, .08);
                if (entityHit == null && gun.gunType() == GunType.M4A1 && !blockHit.isInside()) {
                    sendBlockImpact(level, blockHit);
                }
            }
        }
        Vec3 flash = eye.add(direction.scale(.65)).add(0, -.22, 0);
        var channels = GunPayload.CHANNELS.get(gun.gunType());
        var muzzle = gun.gunType().external() ? null : channels == null ? GunPayload.GLOCK_MUZZLE : channels.muzzle();
        boolean localPackMuzzle = packMuzzle && canUseMuzzle(player, PortPayloads.PackGunStatePayload.MUZZLE);
        if (gun.gunType().external()) {
            sendPackMuzzle(player, gun.gunType().packId, flash, localPackMuzzle);
        } else if (canUseMuzzle(player, muzzle)) {
            for (ServerPlayer other : level.players()) {
                if (other != player) {
                    level.sendParticles(other, ParticleTypes.FLAME, false, false,
                            flash.x, flash.y, flash.z, 3, .04, .04, .04, .01);
                }
            }
        } else {
            level.sendParticles(ParticleTypes.FLAME, flash.x, flash.y, flash.z, 3, .04, .04, .04, .01);
        }
        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        publish(player, next, Effect.SHOT, AudioCue.START, localPackMuzzle);
        return next;
    }

    private static void sendPackMuzzle(ServerPlayer player, String id, Vec3 flash, boolean localMuzzle) {
        var level = player.level();
        var type = PortPayloads.PackObserverShotPayload.TYPE;
        var payload = new PortPayloads.PackObserverShotPayload(
                new PackObserverShot(player.getId(), id, flash.x, flash.y, flash.z));
        var tracked = PlayerLookup.tracking(player);
        boolean pose = player.getOffhandItem().isEmpty() && !player.isFallFlying() && !player.isSwimming() && !player.isSleeping();
        for (ServerPlayer viewer : level.players()) {
            if (viewer == player && localMuzzle) {
                continue;
            }
            if (pose && viewer != player && tracked.contains(viewer) && !player.isInvisibleTo(viewer)
                    && viewer.distanceToSqr(flash) <= PackObserverShot.RANGE * PackObserverShot.RANGE
                    && ServerPlayNetworking.canSend(viewer, type)) {
                ServerPlayNetworking.send(viewer, payload);
            } else {
                level.sendParticles(viewer, ParticleTypes.FLAME, false, false,
                        flash.x, flash.y, flash.z, 3, .04, .04, .04, .01);
            }
        }
    }

    private static void sendBlockImpact(ServerLevel level, BlockHitResult hit) {
        var pos = hit.getBlockPos();
        if (!level.getBlockState(pos).canOcclude()) {
            return;
        }
        Vec3 point = hit.getLocation();
        var face = M4A1Impact.Face.valueOf(hit.getDirection().name());
        var impact = M4A1Impact.at(pos.getX(), pos.getY(), pos.getZ(), face, point.x, point.y, point.z);
        if (impact == null) {
            return;
        }
        var payload = new PortPayloads.M4A1ImpactPayload(impact);
        for (ServerPlayer viewer : PlayerLookup.tracking(level, pos)) {
            if (viewer.distanceToSqr(point) <= M4A1Impact.RANGE * M4A1Impact.RANGE
                    && ServerPlayNetworking.canSend(viewer, PortPayloads.M4A1ImpactPayload.TYPE)) {
                ServerPlayNetworking.send(viewer, payload);
            }
        }
    }

    private static boolean canUseMuzzle(ServerPlayer player, CustomPacketPayload.Type<?> muzzle) {
        return muzzle != null
                && player.getOffhandItem().isEmpty() && !player.isFallFlying() && !player.isSwimming() && !player.isSleeping()
                && ServerPlayNetworking.canSend(player, muzzle);
    }

    private void stepKar98(ServerPlayer player, GlockState gun, Kar98Action.Step step) {
        switch (step) {
            case BOLT_FEED -> {
                var cycled = gun.cycleManual();
                writeHeld(player, cycled);
                publish(player, cycled, Effect.FED, null);
            }
            case CLIP_FEED, INSERT -> {
                int amount = step == Kar98Action.Step.INSERT ? 1 : gun.capacity() + 1 - gun.total();
                var supply = GlockSingleplayerItems.feed(player.getInventory(), gun.gunType().ammoType, amount);
                int used = supply.rounds();
                if (used > 0) {
                    var loaded = gun.loadKar98(used);
                    writeFed(player, gun, loaded, supply, false);
                    publish(player, loaded, Effect.FED, null);
                }
            }
            case LOOP -> publishKar98(player, gun, Effect.NONE, Clip.LOOP);
            case END -> publishKar98(player, gun, Effect.NONE, Clip.END);
        }
    }

    private void publishKar98(ServerPlayer player, GlockState gun, Effect effect, Clip clip) {
        publish(player, gun, effect, null, false, null, clip);
    }

    private void publish(ServerPlayer player, GlockState gun, Effect effect, AudioCue cue) {
        publish(player, gun, effect, cue, false);
    }

    private void publish(ServerPlayer player, GlockState gun, Effect effect, AudioCue cue, boolean localPackMuzzle) {
        publish(player, gun, effect, cue, localPackMuzzle, null);
    }

    private void publish(ServerPlayer player, GlockState gun, Effect effect, AudioCue cue, boolean localPackMuzzle, Motion motion) {
        publish(player, gun, effect, cue, localPackMuzzle, motion, null);
    }

    private void publish(ServerPlayer player, GlockState gun, Effect effect, AudioCue cue, boolean localPackMuzzle, Motion motion,
                         Clip kar98) {
        boolean hasGun = gun != null;
        reloading = hasGun && equipped.window().reloading(tick);
        Snapshot snapshot = new Snapshot(session, hasGun ? equipped.number() : 0, player.getId(),
                hasGun ? gun.magazine() : 0,
                hasGun ? GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType) : 0,
                hasGun && gun.chambered(), hasGun && equipped.window().aiming(), reloading, effect);
        var channels = hasGun ? GunPayload.CHANNELS.get(gun.gunType()) : null;
        boolean b93r = hasGun && gun.gunType() == GunType.B93R;
        boolean ownerPlaysAudio = false;
        boolean spas = hasGun && GunType.SPAS_12_ID.equals(gun.gunType().packId);
        boolean m1866 = hasGun && GunType.M1866_ID.equals(gun.gunType().packId);
        boolean m1897 = hasGun && GunType.M1897_ID.equals(gun.gunType().packId);
        boolean m870 = hasGun && GunType.M870_ID.equals(gun.gunType().packId);
        boolean tactical = snapshot.chambered() || (m1897 || spas) && snapshot.magazine() > 0;
        Clip ownerClip = (m870 || m1897 || spas || m1866) && motion != null ? Kar98Motion.fromSingleShell(motion, tactical) : kar98;
        if (m1866) {
            if (motion == Motion.INTRO) {
                ownerClip = Clip.INTRO;
            } else if (motion == Motion.END && equipped.window().emptySingleShellEnding()) {
                ownerClip = Clip.EMPTY_END;
            }
        }
        if (m1866 && ownerClip != null && ServerPlayNetworking.canSend(player, PortPayloads.M1866MotionPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.M1866MotionPayload(new Kar98Motion(ownerClip, snapshot)));
        } else if (spas && ownerClip != null && ServerPlayNetworking.canSend(player, PortPayloads.Spas12MotionPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.Spas12MotionPayload(new Kar98Motion(ownerClip, snapshot)));
        } else if (m1897 && ownerClip != null && ServerPlayNetworking.canSend(player, PortPayloads.M1897MotionPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.M1897MotionPayload(new Kar98Motion(ownerClip, snapshot)));
        } else if (m870 && ownerClip != null && ServerPlayNetworking.canSend(player, PortPayloads.M870MotionPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.M870MotionPayload(new Kar98Motion(ownerClip, snapshot)));
        } else if (kar98 != null && Kar98Action.GUN_ID.equals(gun.gunType().packId)
                && ServerPlayNetworking.canSend(player, PortPayloads.Kar98MotionPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.Kar98MotionPayload(new Kar98Motion(kar98, snapshot)));
        } else if (hasGun && GunType.TAURUS_943_ID.equals(gun.gunType().packId) && motion != null
                && ServerPlayNetworking.canSend(player, PortPayloads.Taurus943ReloadPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.Taurus943ReloadPayload(new M1014ReloadState(motion, snapshot)));
        } else if (hasGun && M1014Reload.GUN_ID.equals(gun.gunType().packId) && motion != null
                && ServerPlayNetworking.canSend(player, PortPayloads.M1014ReloadPayload.TYPE)) {
            ServerPlayNetworking.send(player, new PortPayloads.M1014ReloadPayload(new M1014ReloadState(motion, snapshot)));
        } else if (hasGun && gun.gunType().external()) {
            String id = gun.gunType().packId;
            boolean cancel = cue == AudioCue.CANCEL_RELOAD && PackGunState.supportsReloadCancel(id)
                    && ServerPlayNetworking.canSend(player, PortPayloads.PackGunStatePayload.SCAR_CANCEL);
            var type = localPackMuzzle ? PortPayloads.PackGunStatePayload.MUZZLE
                    : cancel ? PortPayloads.PackGunStatePayload.SCAR_CANCEL : PortPayloads.PackGunStatePayload.TYPE;
            if (GunType.usesManualMagazine(id) && ownerClip == Clip.BOLT
                    && ServerPlayNetworking.canSend(player, PortPayloads.PackGunStatePayload.BOLT)) {
                type = PortPayloads.PackGunStatePayload.BOLT;
            }
            var state = new PackGunState(id, snapshot);
            // Older receivers only accept SCAR on the optional cancel channel.
            if (cancel && !ExtendedMagazine.GUN_ID.equals(id)) {
                ServerPlayNetworking.send(player, new PortPayloads.PackGunStatePayload(PortPayloads.PackGunStatePayload.TYPE, state));
            }
            ServerPlayNetworking.send(player, new PortPayloads.PackGunStatePayload(type, state));
        } else if (channels != null) {
            if (!ServerPlayNetworking.canSend(player, channels.state())) {
                return;
            }
            boolean audio = cue != null && ServerPlayNetworking.canSend(player, channels.audio());
            boolean muzzle = effect == Effect.SHOT && canUseMuzzle(player, channels.muzzle());
            var channel = muzzle ? channels.muzzle() : audio ? channels.audio() : channels.state();
            ServerPlayNetworking.send(player, new GunPayload(channel, new AudioState(snapshot, muzzle && !audio ? null : cue)));
            if (b93r) {
                sendB93RObservers(player, snapshot.equipment(), snapshot.aiming(), snapshot.reloading(), effect, cue);
            }
            if (audio && !b93r) {
                return;
            }
            ownerPlaysAudio = audio;
        } else if (hasGun && effect == Effect.SHOT && canUseMuzzle(player, GunPayload.GLOCK_MUZZLE)) {
            ownerPlaysAudio = cue != null && ServerPlayNetworking.canSend(player, GlockAudioPayload.TYPE);
            ServerPlayNetworking.send(player,
                    new GunPayload(GunPayload.GLOCK_MUZZLE, new AudioState(snapshot, ownerPlaysAudio ? cue : null)));
            if (ownerPlaysAudio) {
                return;
            }
        } else if (hasGun && cue != null && ServerPlayNetworking.canSend(player, GlockAudioPayload.TYPE)) {
            ServerPlayNetworking.send(player, new GlockAudioPayload(new AudioState(snapshot, cue)));
            return;
        } else if (hasGun && cue == AudioCue.CANCEL_RELOAD
                && ServerPlayNetworking.canSend(player, GlockCancelReloadPayload.TYPE)) {
            ServerPlayNetworking.send(player, new GlockCancelReloadPayload(snapshot));
        } else if (ServerPlayNetworking.canSend(player, GlockStatePayload.TYPE)) {
            ServerPlayNetworking.send(player, new GlockStatePayload(snapshot));
        }
        if (effect == Effect.SHOT || effect == Effect.RELOAD) {
            boolean shot = effect == Effect.SHOT;
            Vec3 position = player.getEyePosition();
            player.level().playSound(ownerPlaysAudio ? player : null, position.x, position.y, position.z,
                    shot ? SoundEvents.FIREWORK_ROCKET_BLAST : SoundEvents.CROSSBOW_LOADING_START.value(),
                    SoundSource.PLAYERS, .55f, shot ? 1.45f : 1f);
        }
    }

    private void clearB93RObservers(ServerPlayer player) {
        if (equipped != null && equipped.gunType() == GunType.B93R) {
            sendB93RObservers(player, 0, false, false, Effect.NONE, null);
        }
    }

    private void sendB93RObservers(ServerPlayer player, long number, boolean aiming, boolean reloading,
                                  Effect effect, AudioCue cue) {
        if (b93rObservers.isEmpty()) {
            return;
        }
        var channel = GunPayload.CHANNELS.get(GunType.B93R).state();
        var snapshot = new Snapshot(session, number, player.getId(), 0, 0, false, aiming, reloading,
                effect == Effect.DRY ? Effect.NONE : effect);
        for (ServerPlayer viewer : PlayerLookup.tracking(player)) {
            if (b93rObservers.contains(viewer.getUUID()) && ServerPlayNetworking.canSend(viewer, channel)) {
                ServerPlayNetworking.send(viewer, new GunPayload(channel, new AudioState(snapshot, cue)));
            }
        }
    }

    private static int give(CommandSourceStack source, GunType gunType) {
        var inventory = source.getPlayer().getInventory();
        if (inventory.getNonEquipmentItems().stream().filter(ItemStack::isEmpty).limit(2).count() < 2) {
            source.sendFailure(Component.translatable("message.taczport.glock_no_space"));
            return 0;
        }
        inventory.add(GlockSingleplayerItems.create(gunType));
        inventory.add(GlockSingleplayerItems.ammo(gunType.ammoType, gunType.capacity * 2));
        source.sendSuccess(() -> Component.translatable("message.taczport.pistol_given", gunType.displayName), false);
        return 1;
    }

    private static int inspect(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        var catalog = FabricWorkbench.catalog(player.level().getServer());
        GlockState gun = GlockSingleplayerItems.read(player.getMainHandItem(), catalog == null ? GunPackCatalog.empty() : catalog);
        if (gun == null) {
            source.sendFailure(Component.translatable("message.taczport.glock_not_held"));
            return 0;
        }
        String packScope = gun.gunType() == GunType.M4A1 ? GlockSingleplayerItems.packScope(player.getMainHandItem()) : null;
        source.sendSuccess(() -> Component.literal(gun.gunType().name + " id=" + gun.id() + " magazine=" + gun.magazine()
                + " chamber=" + gun.chambered()
                + " reserve=" + GlockSingleplayerItems.reserve(player.getInventory(), gun.gunType().ammoType)
                        + " mode=" + gun.fireMode() + " optic=" + (gun.optic() ? GunType.M4A1_OPTIC_ID : packScope == null ? "none" : packScope)),
                false);
        return 1;
    }

    private static int setOptic(CommandSourceStack source, boolean installed) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        GlockState gun = GlockSingleplayerItems.read(player.getMainHandItem());
        if (gun == null || gun.gunType() != GunType.M4A1) {
            source.sendFailure(Component.literal("주 손에 M4A1이 있어야 합니다."));
            return 0;
        }
        if (GlockSingleplayerItems.packScope(player.getMainHandItem()) != null) {
            source.sendFailure(Component.literal("조준경을 먼저 해제하세요."));
            return 0;
        }
        if (gun.optic() != installed) {
            if (!installed && GlockSingleplayerItems.hasSavedOptic(player.getMainHandItem())) {
                String error = GlockSingleplayerItems.removeOptic(player, gun);
                if (error != null) {
                    source.sendFailure(Component.literal(error));
                    return 0;
                }
            } else {
                writeHeld(player, gun.withOptic(installed));
            }
        }
        source.sendSuccess(() -> Component.literal("M4A1 optic=" + (installed ? GunType.M4A1_OPTIC_ID : "none")), false);
        return 1;
    }

    private static int creativeBox(CommandSourceStack source, String input, boolean update) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        String selection = CreativeAmmoBox.selection(input, FabricWorkbench.catalog(player.level().getServer()));
        if (selection == null || update && CreativeAmmoBox.UNIVERSAL.equals(selection)) {
            source.sendFailure(Component.literal("Unknown caliber or invalid creative ammo box variant."));
            return 0;
        }
        var inventory = player.getInventory();
        if (update) {
            var held = player.getMainHandItem();
            String current = FabricCreativeAmmoBox.read(held);
            if (!CreativeAmmoBox.valid(current) || CreativeAmmoBox.UNIVERSAL.equals(current)) {
                source.sendFailure(Component.literal("Hold a caliber-bound Creative Ammo Box."));
                return 0;
            }
            FabricCreativeAmmoBox.write(held, selection);
        } else {
            int slot = inventory.getFreeSlot();
            if (slot < 0) {
                source.sendFailure(Component.literal("The creative ammo box needs an empty inventory slot."));
                return 0;
            }
            inventory.setItem(slot, FabricCreativeAmmoBox.create(selection));
        }
        inventory.setChanged();
        source.sendSuccess(() -> Component.literal("Creative ammo box: " + input), false);
        return 1;
    }

    private static int giveOptic(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        var inventory = player.getInventory();
        int slot = inventory.getFreeSlot();
        if (slot < 0) {
            source.sendFailure(Component.literal("EXP3를 지급할 빈 인벤토리 칸이 필요합니다."));
            return 0;
        }
        inventory.setItem(slot, GlockSingleplayerItems.optic());
        inventory.setChanged();
        source.sendSuccess(() -> Component.literal("개발용 EXP3를 지급했습니다."), false);
        return 1;
    }

    private record Equipped(ServerPlayer player, ServerLevel level, int slot, UUID item, GunType gunType, long number,
                            GlockActionWindow window) {
    }
}
