package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.GlockActionWindow;
import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.HotMinigunSlots;
import io.github.minsuho.taczport.gun.LauncherBallistics;
import io.github.minsuho.taczport.gun.ShotgunPellets;
import io.github.minsuho.taczport.gun.ReloadAmmo;
import io.github.minsuho.taczport.gun.LoadedAmmo;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import io.github.minsuho.taczport.gun.ConfirmedDryFire;
import io.github.minsuho.taczport.protocol.DryFireConfirmation;
import io.github.minsuho.taczport.protocol.InspectDrawHold;
import io.github.minsuho.taczport.protocol.PackMuzzleRequest;
import io.github.minsuho.taczport.protocol.PackObserverShot;
import io.github.minsuho.taczport.gun.M1014Reload;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import io.github.minsuho.taczport.protocol.Kar98Motion.Clip;
import io.github.minsuho.taczport.gun.Taurus943Reload;
import io.github.minsuho.taczport.protocol.M1014ReloadState;
import io.github.minsuho.taczport.protocol.M1014ReloadState.Motion;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.GlockProtocol.Action;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.ModeState;
import io.github.minsuho.taczport.protocol.GlockProtocol.Request;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import io.github.minsuho.taczport.protocol.M4A1Impact;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

final class GlockService implements Listener {
    private final JavaPlugin plugin;
    private final UUID serverSession;
    private final LauncherShots launcherShots;
    private final GunHits gunHits;
    private final GlockItems items = new GlockItems();
    private final CompletableFuture<GunPackCatalog> packs;
    private final Map<UUID, PlayerState> players = new HashMap<>();
    private final HotMinigunSlots<Player> hotMiniguns = new HotMinigunSlots<>();
    private long tick;
    private long equipmentNumber;
    private Player shotSource;

    GlockService(JavaPlugin plugin, UUID serverSession, CompletableFuture<GunPackCatalog> packs) {
        this.packs = packs;
        this.plugin = plugin;
        gunHits = new GunHits(plugin);
        launcherShots = new LauncherShots(plugin, gunHits);
        this.serverSession = serverSession;
        var messenger = plugin.getServer().getMessenger();
        messenger.registerIncomingPluginChannel(plugin, GlockProtocol.ACTION_CHANNEL,
                (channel, player, data) -> handle(player, GlockProtocol.request(data), null));
        // This registration advertises support. The existing FIRE channel carries the request.
        messenger.registerIncomingPluginChannel(plugin, DryFireConfirmation.CHANNEL, (channel, player, data) -> {});
        messenger.registerOutgoingPluginChannel(plugin, DryFireConfirmation.CHANNEL);
        messenger.registerIncomingPluginChannel(plugin, PackMuzzleRequest.CHANNEL, (channel, player, data) -> {
            var request = PackMuzzleRequest.decode(data);
            if (request != null) {
                handle(player, request.action(), request.id());
            }
        });
        messenger.registerIncomingPluginChannel(plugin, PackMuzzleRequest.AUTO_CHANNEL, (channel, player, data) -> {
            var request = PackMuzzleRequest.decodeAuto(data);
            if (request != null) {
                handle(player, request.action(), GunType.AUG_ID.equals(request.id()) ? request.id() : null);
            }
        });
        messenger.registerIncomingPluginChannel(plugin, ScoutZoomRequest.CHANNEL,
                (channel, player, data) -> handleScoutZoom(player, ScoutZoomRequest.decode(data)));
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.STATE_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, InspectDrawReady.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, InspectDrawHold.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, PackGunState.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, PackGunState.SCAR_CANCEL_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, PackGunState.BOLT_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, PackGunState.MUZZLE_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, PackObserverShot.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, M1014ReloadState.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, M1014ReloadState.TAURUS_943_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, Kar98Motion.CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, Kar98Motion.M870_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, Kar98Motion.M1897_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, Kar98Motion.M1866_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, Kar98Motion.SPAS_12_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.EMPTY_RELOAD_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.AUDIO_STATE_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.GLOCK_MUZZLE_SHOT_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.CANCEL_RELOAD_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, GlockProtocol.M4A1_MODE_CHANNEL);
        messenger.registerOutgoingPluginChannel(plugin, M4A1Impact.CHANNEL);
        for (var channels : GlockProtocol.GUN_CHANNELS.values()) {
            messenger.registerOutgoingPluginChannel(plugin, channels.state());
            messenger.registerOutgoingPluginChannel(plugin, channels.audio());
            if (channels.muzzle() != null) {
                messenger.registerOutgoingPluginChannel(plugin, channels.muzzle());
            }
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getOnlinePlayers().forEach(this::indexWarmSlots);
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    void ready(Player player) {
        if (listens(player)) {
            players.computeIfAbsent(player.getUniqueId(), ignored -> new PlayerState());
        }
    }

    private void tick() {
        tick++;
        launcherShots.tick();
        if (!hotMiniguns.isEmpty()) {
            var catalog = packs.getNow(null);
            if (catalog != null && catalog.externalGun(GunType.MINIGUN_ID) != null) {
                // Heat can be observed again after any slot move. Only indexed warm slots advance.
                hotMiniguns.cool((player, slot) -> coolStowedMinigun(player, slot, catalog));
            }
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerState state = players.get(player.getUniqueId());
            if (state == null) {
                continue;
            }
            if (!listens(player)) {
                players.remove(player.getUniqueId());
                continue;
            }
            GlockState gun = refresh(player, state);
            if (gun == null) {
                continue;
            }
            if (state.window.takeInspectDrawReady(tick)
                    && player.getListeningPluginChannels().contains(InspectDrawReady.CHANNEL)) {
                var ready = new InspectDrawReady(serverSession, state.equipment, player.getEntityId(), state.slot, state.itemId);
                player.sendPluginMessage(plugin, InspectDrawReady.CHANNEL, ready.encode());
            }
            if (gun.heat() != null) {
                var cooled = state.window.coolHeld(tick, gun);
                if (cooled != gun) {
                    writeHeldHeat(player, cooled);
                }
                if (state.window.takeBurstShot(tick, cooled)) {
                    fire(player, state, cooled, false);
                } else if (tick % 10 == 0) {
                    publish(player, state, cooled, Effect.NONE);
                }
                continue;
            }
            var kar98Step = state.window.takeManualStep(tick, gun,
                    () -> items.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
            if (kar98Step != null) {
                stepKar98(player, state, gun, kar98Step);
                continue;
            }
            if (state.window.startAutomaticCycle(tick, gun)) {
                publishKar98(player, state, gun, Effect.NONE, state.window.fastCycle(tick) ? Clip.BOLT_FAST : Clip.BOLT);
                continue;
            }
            var taurus = state.window.takeTaurus943Step(tick, gun,
                    () -> items.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
            if (taurus != Taurus943Reload.Step.NONE) {
                switch (taurus) {
                    case NONE -> { }
                    case RETURN -> {
                        if (gun.magazine() != 0) {
                            if (items.returnReloadAmmo(player, gun)) {
                                publish(player, state, gun.emptyMagazine(), Effect.NONE, null);
                            } else {
                                state.window.finishTaurus943Reload(tick);
                                publish(player, state, gun, Effect.NONE, null, false, Motion.END);
                            }
                        }
                    }
                    case LOOP -> publish(player, state, gun, Effect.NONE, null, false, Motion.LOOP);
                    case INSERT -> feed(player, state, gun, M1014Reload.Step.INSERT);
                    case END -> publish(player, state, gun, Effect.NONE, null, false, Motion.END);
                }
                continue;
            }
            var step = state.window.takeM1014Step(tick, gun,
                    () -> items.reserve(player.getInventory(), gun.gunType().ammoType) > 0);
            if (step != M1014Reload.Step.NONE) {
                switch (step) {
                    case NONE -> { }
                    case CHAMBER, INSERT -> feed(player, state, gun, step);
                    case END_CHAMBER -> {
                        var cycled = gun.cycleManual();
                        if (cycled != gun) {
                            writeHeld(player, cycled);
                            publish(player, state, cycled, Effect.FED);
                        }
                    }
                    case LOOP -> publish(player, state, gun, Effect.NONE, null, false, Motion.LOOP);
                    case END -> publish(player, state, gun, Effect.NONE, null, false, Motion.END);
                }
            } else if (state.window.takeFeed(tick)) {
                feed(player, state, gun, M1014Reload.Step.NONE);
            } else if (state.window.takeBurstShot(tick, gun)) {
                fire(player, state, gun, false);
            } else if (state.wasReloading != state.window.reloading(tick) || tick % 10 == 0) {
                publish(player, state, gun, Effect.NONE);
            }
        }
    }

    private GlockState refresh(Player player, PlayerState state) {
        ItemStack held = player.getInventory().getItemInMainHand();
        boolean canEquip = !player.isDead() && player.getGameMode() != GameMode.SPECTATOR;
        var catalog = packs.getNow(null);
        GlockState current = canEquip ? items.read(held, catalog == null ? GunPackCatalog.empty() : catalog) : null;
        int slot = player.getInventory().getHeldItemSlot();
        var channels = current == null ? null : GlockProtocol.GUN_CHANNELS.get(current.gunType());
        boolean unsupportedClient = current != null && (current.gunType().external()
                ? !player.getListeningPluginChannels().contains(PackGunState.CHANNEL)
                : channels != null && !player.getListeningPluginChannels().contains(channels.state()));
        GunType unsupported = unsupportedClient ? current.gunType() : null;
        if (unsupported != null && unsupported != state.unsupported) {
            player.sendMessage(unsupported.displayName + "을 사용하려면 새 TaCZ Fabric 클라이언트가 필요합니다.");
        }
        state.unsupported = unsupported;
        if (unsupported != null) {
            clear(player, state);
            return null;
        }
        if (current == null) {
            clear(player, state);
            boolean marked = canEquip && items.marked(held);
            String id = marked ? items.packGunId(held) : null;
            if (marked && !state.invalidItem && (id == null || catalog != null)) {
                player.sendMessage(id == null ? "호환되지 않는 TaCZ 장비 데이터입니다."
                        : id + " 장비를 사용할 수 없습니다. 서버 건팩 정의가 없거나 저장된 규칙과 다릅니다.");
                state.invalidItem = true;
            } else if (!marked) {
                state.invalidItem = false;
            }
        } else if (!current.id().equals(state.itemId) || state.slot != slot || state.gunType != current.gunType()) {
            state.invalidItem = false;
            state.equipment = ++equipmentNumber;
            state.itemId = current.id();
            state.slot = slot;
            state.gunType = current.gunType();
            state.window = new GlockActionWindow(tick, current.gunType());
            if (catalog != null) {
                items.prepareScoutZoom(player.getInventory(), held, current.gunType(), catalog);
            }
            publish(player, state, current, Effect.NONE);
            int remaining = state.window.inspectDrawRemaining(tick);
            if (remaining > 0 && player.getListeningPluginChannels().contains(InspectDrawHold.CHANNEL)) {
                var equipment = new InspectDrawReady(serverSession, state.equipment, player.getEntityId(), state.slot, state.itemId);
                player.sendPluginMessage(plugin, InspectDrawHold.CHANNEL, new InspectDrawHold(equipment, remaining).encode());
            }
            if (supportsMode(player, current)) {
                sendMode(player, state, current);
            }
        }
        return current;
    }

    private void handleScoutZoom(Player player, ScoutZoomRequest request) {
        var state = players.get(player.getUniqueId());
        if (state == null || request == null || !serverSession.equals(request.session())) {
            return;
        }
        var gun = refresh(player, state);
        var catalog = packs.getNow(null);
        if (gun != null && catalog != null && state.equipment == request.equipment() && state.slot == request.slot()
                && state.window.aiming()) {
            items.selectScoutZoom(player.getInventory(), gun.gunType(), catalog, request);
        }
    }

    private void handle(Player player, Request request, String muzzleId) {
        PlayerState state = players.get(player.getUniqueId());
        if (state == null || request == null || !serverSession.equals(request.session())) {
            return;
        }
        GlockState gun = refresh(player, state);
        if (gun == null || state.equipment != request.equipment() || !state.window.accept(request.sequence())) {
            return;
        }
        GlockActionWindow window = state.window;
        switch (request.action()) {
            case FIRE, AUTO_FIRE -> {
                boolean repeat = request.action() == Action.AUTO_FIRE;
                if (!repeat && window.startManualCycle(tick, gun)) {
                    publishKar98(player, state, gun, Effect.NONE, window.fastCycle(tick) ? Clip.BOLT_FAST : Clip.BOLT);
                    return;
                }
                if ((repeat || gun.fireMode() == FireMode.BURST) && !supportsMode(player, gun)) {
                    return;
                }
                var heat = gun.heat();
                // A repeat needs ammo only when the Minigun is unlocked and ready.
                boolean hasInventoryAmmo = heat != null && (!repeat || (!heat.locked() && window.ready(tick)))
                        && items.reserve(player.getInventory(), gun.gunType().ammoType) > 0;
                if (window.tryShot(tick, gun, repeat, hasInventoryAmmo)) {
                    boolean localMuzzle = muzzleId != null && gun.gunType().external() && muzzleId.equals(gun.gunType().packId);
                    GlockState next = fire(player, state, gun, localMuzzle, repeat ? 0 : request.sequence());
                    if (gun.immediateShots() > 1) {
                        fire(player, state, next, localMuzzle);
                    }
                } else if (!repeat && window.canConfirmLockedEmptyMinigun(tick, gun, hasInventoryAmmo)) {
                    confirmDryFire(player, state, gun, request.sequence());
                }
            }
            case SELECT_MODE -> {
                if (gun.gunType().hasFireSelector() && supportsMode(player, gun) && window.canSelectMode(tick)) {
                    if (gun.heat() == null) {
                        window.cancelBurst();
                    }
                    GlockState selected = gun.selectFireMode();
                    writeHeld(player, selected);
                    sendMode(player, state, selected);
                }
            }
            case AIM -> {
                if (window.canAim(tick)) {
                    window.aim(true, tick);
                }
                publish(player, state, gun, Effect.NONE);
            }
            case LOWER -> {
                window.aim(false, tick);
                publish(player, state, gun, Effect.NONE);
            }
            case RELOAD -> {
                if (window.canReload(tick) && gun.needsReload()
                        && items.reserve(player.getInventory(), gun.gunType().ammoType) > 0) {
                    boolean scoped = gun.gunType().kar98 != null
                            && GunPackCatalog.KAR98_SCOPE_ID.equals(items.packScope(player.getInventory().getItemInMainHand()));
                    window.beginReload(tick, gun, scoped);
                    if (gun.gunType().kar98 != null) {
                        publishKar98(player, state, gun, Effect.RELOAD, gun.total() == 0 && !scoped ? Clip.CLIP_RELOAD : Clip.INTRO);
                    } else if (GunType.TAURUS_943_ID.equals(gun.gunType().packId)) {
                        publish(player, state, gun, Effect.RELOAD,
                                gun.magazine() == 0 ? AudioCue.EMPTY_RELOAD : AudioCue.START, false, Motion.INTRO);
                    } else if (gun.gunType().m1014Reload != null) {
                        publish(player, state, gun, Effect.RELOAD,
                                gun.chambered() ? AudioCue.START : AudioCue.EMPTY_RELOAD, false, Motion.INTRO);
                    } else {
                        publish(player, state, gun, Effect.RELOAD);
                    }
                }
            }
            case CANCEL -> {
                if (GunType.TAURUS_943_ID.equals(gun.gunType().packId)) {
                    if (window.finishTaurus943Reload(tick)) {
                        publish(player, state, gun, Effect.NONE, null, false, Motion.END);
                    }
                } else if (gun.gunType().kar98 != null) {
                    if (window.cancelKar98Reload(tick)) {
                        publishKar98(player, state, gun, Effect.NONE, Clip.END);
                    }
                } else if (gun.gunType().m1014Reload != null) {
                    if (window.finishM1014Reload(tick)) {
                        publish(player, state, gun, Effect.NONE, null, false, Motion.END);
                    }
                } else if (window.reloading(tick)) {
                    window.cancelReload();
                    publish(player, state, gun, Effect.NONE, AudioCue.CANCEL_RELOAD);
                }
            }
        }
    }

    private static boolean supportsMode(Player player, GlockState gun) {
        return gun.gunType().publishesFireMode()
                && player.getListeningPluginChannels().contains(GlockProtocol.M4A1_MODE_CHANNEL);
    }

    private void sendMode(Player player, PlayerState state, GlockState gun) {
        player.sendPluginMessage(plugin, GlockProtocol.M4A1_MODE_CHANNEL,
                GlockProtocol.encode(new ModeState(serverSession, state.equipment, gun.fireMode())));
    }

    private void writeHeld(Player player, GlockState gun) {
        PlayerInventory inventory = player.getInventory();
        ItemStack item = inventory.getItemInMainHand();
        items.write(item, gun);
        inventory.setItemInMainHand(item);
    }

    private void writeHeldHeat(Player player, GlockState gun) {
        PlayerInventory inventory = player.getInventory();
        ItemStack held = inventory.getItemInMainHand();
        items.writeHeat(held, gun.heat());
        inventory.setItem(inventory.getHeldItemSlot(), held);
        hotMiniguns.observe(player, inventory.getHeldItemSlot(), gun.heat().amount() > 0);
    }

    private boolean coolStowedMinigun(Player player, int slot, GunPackCatalog catalog) {
        var inventory = player.getInventory();
        ItemStack stack = inventory.getItem(slot);
        if (!items.warmMinigun(stack)) {
            return false;
        }
        if (slot == inventory.getHeldItemSlot()) {
            return true;
        }
        GlockState gun = items.read(stack, catalog);
        if (gun == null || gun.heat() == null) {
            return false;
        }
        var heat = gun.heat().coolStowed();
        items.writeHeat(stack, heat);
        inventory.setItem(slot, stack);
        return heat.amount() > 0;
    }

    private void confirmDryFire(Player player, PlayerState state, GlockState gun, long drySequence) {
        if (drySequence > 0 && ConfirmedDryFire.supports(gun.gunType().packId)
                && player.getListeningPluginChannels().contains(DryFireConfirmation.CHANNEL)) {
            var confirmation = new DryFireConfirmation(serverSession, state.equipment, drySequence,
                    player.getEntityId(), state.slot, state.itemId);
            player.sendPluginMessage(plugin, DryFireConfirmation.CHANNEL, confirmation.encode());
        }
    }

    private GlockState fire(Player player, PlayerState state, GlockState gun, boolean packMuzzle) {
        return fire(player, state, gun, packMuzzle, 0);
    }

    private GlockState fire(Player player, PlayerState state, GlockState gun, boolean packMuzzle, long drySequence) {
        GlockState next = null;
        if (gun.heat() != null) {
            PlayerInventory inventory = player.getInventory();
            if (items.consumeRound(inventory, gun.gunType().ammoType)) {
                next = gun.withHeat(gun.heat().afterShot());
                writeHeldHeat(player, next);
            } else {
                state.window.cancelBurst();
            }
        } else if (gun.total() > 0) {
            next = gun.fire();
            var inventory = player.getInventory();
            var held = inventory.getItemInMainHand();
            items.write(held, next, LoadedAmmo.fire(items.virtualRounds(held, gun), gun.total(), next.total()));
            inventory.setItemInMainHand(held);
        }
        if (next == null) {
            publish(player, state, gun, Effect.DRY);
            confirmDryFire(player, state, gun, drySequence);
            return gun;
        }

        var launcher = LauncherBallistics.forGun(gun.gunType().packId);
        var pellets = ShotgunPellets.forGun(gun.gunType());
        if (launcher != null) {
            launcherShots.launch(player, launcher);
        } else if (pellets != null) {
            ShotgunHits.fire(player, pellets, gun.fireMode(), state.window.aiming(), gunHits);
        } else {
            traceShot(player, gun.gunType());
        }
        player.swingMainHand();
        publish(player, state, next, Effect.SHOT, AudioCue.START, packMuzzle);
        return next;
    }

    private void traceShot(Player player, GunType gunType) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        var world = player.getWorld();
        RayTraceResult hit = world.rayTrace(eye, direction, 32, FluidCollisionMode.NEVER, true, 0,
                entity -> entity instanceof LivingEntity && !entity.equals(player)
                        && (!(entity instanceof Player other) || (world.getPVP() && player.canSee(other))));
        if (hit != null && hit.getHitEntity() instanceof LivingEntity target) {
            Player previous = shotSource;
            shotSource = player;
            try {
                gunHits.damage(player, target, 4.0, null, eye, hit.getHitPosition());
            } finally {
                shotSource = previous;
            }
        }
        if (hit != null) {
            Location point = hit.getHitPosition().toLocation(world);
            world.spawnParticle(Particle.CRIT, point, 6, .12, .12, .12, .08);
            if (gunType == GunType.M4A1 && hit.getHitEntity() == null) {
                sendBlockImpact(hit, point);
            }
        }
    }

    private void sendBlockImpact(RayTraceResult hit, Location point) {
        var block = hit.getHitBlock();
        var normal = hit.getHitBlockFace();
        if (block == null || normal == null || !normal.isCartesian() || !block.getType().isOccluding()) {
            return;
        }
        var face = M4A1Impact.Face.valueOf(normal.name());
        var impact = M4A1Impact.at(block.getX(), block.getY(), block.getZ(), face,
                point.getX(), point.getY(), point.getZ());
        if (impact == null) {
            return;
        }
        byte[] bytes = impact.encode();
        for (Player viewer : block.getWorld().getPlayersSeeingChunk(block.getX() >> 4, block.getZ() >> 4)) {
            if (viewer.getListeningPluginChannels().contains(M4A1Impact.CHANNEL)
                    && viewer.getLocation().distanceSquared(point) <= M4A1Impact.RANGE * M4A1Impact.RANGE) {
                viewer.sendPluginMessage(plugin, M4A1Impact.CHANNEL, bytes);
            }
        }
    }

    private void feed(Player player, PlayerState state, GlockState gun, M1014Reload.Step step) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        var supply = items.feed(contents, gun.gunType().ammoType, gun.roundsToFeed(step));
        int used = supply.rounds();
        if (used == 0) {
            var motion = state.window.finishM1014Reload(tick) ? Motion.END : null;
            publish(player, state, gun, Effect.NONE, null, false, motion);
            return;
        }

        GlockState loaded = gun.feed(used, step);
        ItemStack held = contents[state.slot].clone();
        items.write(held, loaded, LoadedAmmo.feed(items.virtualRounds(held, gun), gun.total(), supply,
                step == M1014Reload.Step.CHAMBER));
        contents[state.slot] = held;
        inventory.setContents(contents);
        publish(player, state, loaded, Effect.FED);
    }

    private void stepKar98(Player player, PlayerState state, GlockState gun, Kar98Action.Step step) {
        switch (step) {
            case BOLT_FEED -> {
                var cycled = gun.cycleManual();
                writeHeld(player, cycled);
                publish(player, state, cycled, Effect.FED);
            }
            case CLIP_FEED, INSERT -> {
                var inventory = player.getInventory();
                var contents = inventory.getContents();
                int amount = step == Kar98Action.Step.INSERT ? 1 : gun.capacity() + 1 - gun.total();
                var supply = items.feed(contents, gun.gunType().ammoType, amount);
                int used = supply.rounds();
                if (used > 0) {
                    var loaded = gun.loadKar98(used);
                    var held = contents[state.slot].clone();
                    items.write(held, loaded, LoadedAmmo.feed(items.virtualRounds(held, gun), gun.total(), supply, false));
                    contents[state.slot] = held;
                    inventory.setContents(contents);
                    publish(player, state, loaded, Effect.FED);
                }
            }
            case LOOP -> publishKar98(player, state, gun, Effect.NONE, Clip.LOOP);
            case END -> publishKar98(player, state, gun, Effect.NONE, Clip.END);
        }
    }

    private void publishKar98(Player player, PlayerState state, GlockState gun, Effect effect, Clip clip) {
        publish(player, state, gun, effect, null, false, null, clip);
    }

    private void publish(Player player, PlayerState state, GlockState gun, Effect effect) {
        AudioCue cue = switch (effect) {
            case SHOT -> AudioCue.START;
            case RELOAD -> gun.total() == 0 ? AudioCue.EMPTY_RELOAD : AudioCue.START;
            default -> null;
        };
        publish(player, state, gun, effect, cue);
    }

    private void publish(Player player, PlayerState state, GlockState gun, Effect effect, AudioCue cue) {
        publish(player, state, gun, effect, cue, false);
    }

    private void publish(Player player, PlayerState state, GlockState gun, Effect effect, AudioCue cue, boolean packMuzzle) {
        publish(player, state, gun, effect, cue, packMuzzle, null);
    }

    private void publish(Player player, PlayerState state, GlockState gun, Effect effect, AudioCue cue, boolean packMuzzle,
                         Motion motion) {
        publish(player, state, gun, effect, cue, packMuzzle, motion, null);
    }

    private void publish(Player player, PlayerState state, GlockState gun, Effect effect, AudioCue cue, boolean packMuzzle,
                         Motion motion, Clip kar98) {
        boolean equipped = gun != null;
        boolean aiming = equipped && state.window.aiming();
        boolean reloading = equipped && state.window.reloading(tick);
        state.wasReloading = reloading;
        Snapshot own = new Snapshot(serverSession, state.equipment, player.getEntityId(),
                equipped ? gun.magazine() : 0, equipped ? items.reserve(player.getInventory(), gun.gunType().ammoType) : 0,
                equipped && gun.chambered(), aiming, reloading, effect);
        boolean audibleStart = effect == Effect.SHOT || effect == Effect.RELOAD;
        Set<Player> localAudio = audibleStart ? new HashSet<>() : null;
        GunType gunType = equipped ? gun.gunType() : GunType.GLOCK_17;
        boolean shot = effect == Effect.SHOT;
        // The observer uses the vanilla pose in these cases and cannot draw a gun-attached effect.
        Set<Player> localMuzzle = shot && player.getInventory().getItemInOffHand().isEmpty()
                && !player.isGliding() && !player.isSwimming() && !player.isSleeping() ? new HashSet<>() : null;
        boolean preciseTube = GunType.usesPreciseTubeReload(gunType.packId);
        boolean manualTube = preciseTube || GunType.M870_ID.equals(gunType.packId);
        boolean manualMagazine = GunType.usesManualMagazine(gunType.packId);
        String cycleChannel = switch (gunType.packId) {
            case GunType.M1897_ID -> Kar98Motion.M1897_CHANNEL;
            case GunType.M1866_ID -> Kar98Motion.M1866_CHANNEL;
            case GunType.SPAS_12_ID -> Kar98Motion.SPAS_12_CHANNEL;
            case GunType.M870_ID -> Kar98Motion.M870_CHANNEL;
            default -> Kar98Motion.CHANNEL;
        };
        boolean tactical = own.chambered() || preciseTube && own.magazine() > 0;
        Clip ownerClip = manualTube && motion != null ? Kar98Motion.fromSingleShell(motion, tactical) : kar98;
        if (GunType.M1866_ID.equals(gunType.packId)) {
            if (motion == Motion.INTRO) {
                ownerClip = Clip.INTRO;
            } else if (motion == Motion.END && state.window.emptySingleShellEnding()) {
                ownerClip = Clip.EMPTY_END;
            }
        }
        if (!manualMagazine && ownerClip != null && player.getListeningPluginChannels().contains(cycleChannel)) {
            player.sendPluginMessage(plugin, cycleChannel, new Kar98Motion(ownerClip, own).encode());
        } else if (GunType.TAURUS_943_ID.equals(gunType.packId) && motion != null
                && player.getListeningPluginChannels().contains(M1014ReloadState.TAURUS_943_CHANNEL)) {
            player.sendPluginMessage(plugin, M1014ReloadState.TAURUS_943_CHANNEL, new M1014ReloadState(motion, own).encode());
        } else if (M1014Reload.GUN_ID.equals(gunType.packId) && motion != null && player.getListeningPluginChannels().contains(M1014ReloadState.CHANNEL)) {
            player.sendPluginMessage(plugin, M1014ReloadState.CHANNEL, new M1014ReloadState(motion, own).encode());
        } else if (gunType.external()) {
            boolean cancel = cue == AudioCue.CANCEL_RELOAD && PackGunState.supportsReloadCancel(gunType.packId)
                    && player.getListeningPluginChannels().contains(PackGunState.SCAR_CANCEL_CHANNEL);
            String channel = cancel ? PackGunState.SCAR_CANCEL_CHANNEL : PackGunState.CHANNEL;
            if (manualMagazine && ownerClip == Clip.BOLT
                    && player.getListeningPluginChannels().contains(PackGunState.BOLT_CHANNEL)) {
                channel = PackGunState.BOLT_CHANNEL;
            }
            if (packMuzzle && localMuzzle != null && player.getListeningPluginChannels().contains(PackGunState.MUZZLE_CHANNEL)) {
                channel = PackGunState.MUZZLE_CHANNEL;
                localMuzzle.add(player);
            }
            byte[] payload = new PackGunState(gunType.packId, own).encode();
            // Older receivers only accept SCAR on the optional cancel channel.
            if (cancel && !ExtendedMagazine.GUN_ID.equals(gunType.packId)) {
                player.sendPluginMessage(plugin, PackGunState.CHANNEL, payload);
            }
            player.sendPluginMessage(plugin, channel, payload);
        } else {
            sendState(player, own, gunType, false, cue, localAudio, localMuzzle);
        }
        Snapshot observer = new Snapshot(serverSession, state.equipment, player.getEntityId(),
                0, 0, false, aiming, reloading, effect == Effect.DRY ? Effect.NONE : effect);
        for (Player viewer : player.getTrackedBy()) {
            if (!gunType.external() && !viewer.equals(player) && viewer.canSee(player) && players.containsKey(viewer.getUniqueId())) {
                sendState(viewer, observer, gunType, cue == AudioCue.EMPTY_RELOAD, cue, localAudio,
                        gunType.hasFireSelector() ? localMuzzle : null);
            }
        }
        if (shot) {
            Location flash = player.getEyeLocation();
            flash.add(flash.getDirection().multiply(.65)).subtract(0, .22, 0);
            var world = flash.getWorld();
            if (gunType.external() && localMuzzle != null) {
                var visual = new PackObserverShot(player.getEntityId(), gunType.packId, flash.getX(), flash.getY(), flash.getZ());
                byte[] payload = visual.encode();
                for (Player viewer : player.getTrackedBy()) {
                    if (!viewer.equals(player) && viewer.getWorld() == world && viewer.canSee(player)
                            && viewer.getLocation().distanceSquared(flash) <= PackObserverShot.RANGE * PackObserverShot.RANGE
                            && viewer.getListeningPluginChannels().contains(PackObserverShot.CHANNEL)) {
                        viewer.sendPluginMessage(plugin, PackObserverShot.CHANNEL, payload);
                        localMuzzle.add(viewer);
                    }
                }
            }
            if (localMuzzle == null || localMuzzle.isEmpty()) {
                world.spawnParticle(Particle.FLAME, flash, 3, .04, .04, .04, .01);
            } else {
                var fallback = world.getNearbyPlayers(flash, 32, viewer -> !localMuzzle.contains(viewer));
                if (!fallback.isEmpty()) {
                    Particle.FLAME.builder().location(flash).count(3).offset(.04, .04, .04).extra(.01)
                            .receivers(fallback).spawn();
                }
            }
        }
        if (audibleStart) {
            playFallback(player, effect, localAudio);
        }
    }

    private static void playFallback(Player source, Effect effect, Set<Player> localAudio) {
        boolean shot = effect == Effect.SHOT;
        Location position = source.getEyeLocation();
        if (shot) {
            position.add(position.getDirection().multiply(.65)).subtract(0, .22, 0);
        }
        Sound sound = shot ? Sound.ENTITY_FIREWORK_ROCKET_BLAST : Sound.ITEM_CROSSBOW_LOADING_START;
        for (Player viewer : source.getWorld().getNearbyPlayers(position, 16)) {
            if (!localAudio.contains(viewer) && viewer.getLocation().distanceSquared(position) <= 256) {
                viewer.playSound(position, sound, .55f, shot ? 1.45f : 1f);
            }
        }
    }

    private boolean listens(Player player) {
        return player.getListeningPluginChannels().contains(GlockProtocol.STATE_CHANNEL);
    }

    private void sendState(Player player, Snapshot snapshot, GunType gunType, boolean emptyObserverReload, AudioCue cue,
                           Set<Player> localAudio, Set<Player> localMuzzle) {
        var channels = player.getListeningPluginChannels();
        if (!channels.contains(GlockProtocol.STATE_CHANNEL)) {
            return;
        }
        var gunChannels = GlockProtocol.GUN_CHANNELS.get(gunType);
        if (gunChannels != null) {
            if (channels.contains(gunChannels.state())) {
                boolean audio = cue != null && channels.contains(gunChannels.audio());
                if (localMuzzle != null && gunChannels.muzzle() != null && channels.contains(gunChannels.muzzle())) {
                    player.sendPluginMessage(plugin, gunChannels.muzzle(),
                            GlockProtocol.encodeGunState(snapshot, audio ? cue : null));
                    localMuzzle.add(player);
                } else {
                    player.sendPluginMessage(plugin, audio ? gunChannels.audio() : gunChannels.state(),
                            GlockProtocol.encodeGunState(snapshot, cue));
                }
                if (audio && localAudio != null) {
                    localAudio.add(player);
                }
            }
            return;
        }
        if (localMuzzle != null && channels.contains(GlockProtocol.GLOCK_MUZZLE_SHOT_CHANNEL)) {
            boolean audio = cue != null && channels.contains(GlockProtocol.AUDIO_STATE_CHANNEL);
            player.sendPluginMessage(plugin, GlockProtocol.GLOCK_MUZZLE_SHOT_CHANNEL,
                    GlockProtocol.encodeGunState(snapshot, audio ? cue : null));
            localMuzzle.add(player);
            if (audio && localAudio != null) {
                localAudio.add(player);
            }
            return;
        }
        byte[] bytes = GlockProtocol.encode(snapshot);
        if (cue != null && channels.contains(GlockProtocol.AUDIO_STATE_CHANNEL)) {
            player.sendPluginMessage(plugin, GlockProtocol.AUDIO_STATE_CHANNEL, GlockProtocol.encodeAudio(bytes, cue));
            if (localAudio != null) {
                localAudio.add(player);
            }
        } else if (cue == AudioCue.CANCEL_RELOAD && channels.contains(GlockProtocol.CANCEL_RELOAD_CHANNEL)) {
            player.sendPluginMessage(plugin, GlockProtocol.CANCEL_RELOAD_CHANNEL, bytes);
        } else {
            String channel = emptyObserverReload && channels.contains(GlockProtocol.EMPTY_RELOAD_CHANNEL)
                    ? GlockProtocol.EMPTY_RELOAD_CHANNEL : GlockProtocol.STATE_CHANNEL;
            player.sendPluginMessage(plugin, channel, bytes);
        }
    }

    private void clear(Player player, PlayerState state) {
        if (state.equipment != 0) {
            state.equipment = 0;
            state.itemId = null;
            state.window = null;
            publish(player, state, null, Effect.NONE);
        }
    }

    private void invalidate(Player player) {
        PlayerState state = players.get(player.getUniqueId());
        if (state != null) {
            clear(player, state);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void switchSlot(PlayerItemHeldEvent event) {
        invalidate(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void swapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        hotMiniguns.observe(player, player.getInventory().getHeldItemSlot(), items.warmMinigun(event.getMainHandItem()));
        hotMiniguns.observe(player, ReloadAmmo.SLOT_COUNT - 1, items.warmMinigun(event.getOffHandItem()));
        invalidate(player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void swapInventoryOffhand(InventoryClickEvent event) {
        if (event.getClick() == ClickType.SWAP_OFFHAND && event.getWhoClicked() instanceof Player player
                && (items.warmMinigun(event.getCurrentItem()) || hotMiniguns.tracks(player, ReloadAmmo.SLOT_COUNT - 1))) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    hotMiniguns.observe(player, ReloadAmmo.SLOT_COUNT - 1, items.warmMinigun(player.getInventory().getItemInOffHand()));
                }
            });
        }
    }

    @EventHandler
    public void trackSlotChange(PlayerInventorySlotChangeEvent event) {
        hotMiniguns.observe(event.getPlayer(), event.getSlot(), items.warmMinigun(event.getNewItemStack()));
    }

    @EventHandler
    public void join(PlayerJoinEvent event) {
        indexWarmSlots(event.getPlayer());
    }

    private void indexWarmSlots(Player player) {
        for (int slot = 0; slot < ReloadAmmo.SLOT_COUNT; slot++) {
            hotMiniguns.observe(player, slot, items.warmMinigun(player.getInventory().getItem(slot)));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void drop(PlayerDropItemEvent event) {
        if (items.marked(event.getItemDrop().getItemStack())) {
            invalidate(event.getPlayer());
        }
    }

    @EventHandler
    public void changeWorld(PlayerChangedWorldEvent event) {
        launcherShots.cancel(event.getPlayer());
        invalidate(event.getPlayer());
    }

    @EventHandler
    public void quit(PlayerQuitEvent event) {
        launcherShots.cancel(event.getPlayer());
        invalidate(event.getPlayer());
        players.remove(event.getPlayer().getUniqueId());
        hotMiniguns.forget(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void preventMining(BlockBreakEvent event) {
        if (items.marked(event.getPlayer().getInventory().getItemInMainHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void preventVanillaMelee(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && player != shotSource && event.getCause()
                == org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && items.marked(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
        }
    }

    void give(CommandSender sender, Player target, GunType gunType) {
        PlayerInventory inventory = target.getInventory();
        int free = 0;
        for (ItemStack item : inventory.getStorageContents()) {
            if (item == null || item.isEmpty()) {
                free++;
            }
        }
        if (free < 2) {
            sender.sendMessage("장비와 예비탄을 지급하려면 빈 슬롯이 두 개 필요합니다.");
            return;
        }
        inventory.addItem(items.create(gunType.newItem()), items.ammo(gunType.ammoType, gunType.capacity * 2));
        sender.sendMessage(gunType.displayName + "과 개발용 예비탄을 지급했습니다.");
    }

    void inspect(CommandSender sender, Player target) {
        ItemStack held = target.getInventory().getItemInMainHand();
        GlockState gun = items.read(held, packs.getNow(GunPackCatalog.empty()));
        if (gun == null) {
            String id = items.packGunId(held);
            sender.sendMessage(id == null ? "주 손에 확인할 수 있는 TaCZ 장비가 없습니다."
                    : id + " 장비를 사용할 수 없습니다. 서버 건팩 정의가 없거나 저장된 규칙과 다릅니다.");
            return;
        }
        String packScope = gun.gunType() == GunType.M4A1 ? items.packScope(target.getInventory().getItemInMainHand()) : null;
        sender.sendMessage(gun.gunType().name + " id=" + gun.id() + " magazine=" + gun.magazine()
                + " chamber=" + gun.chambered() + " reserve=" + items.reserve(target.getInventory(), gun.gunType().ammoType)
                + " mode=" + gun.fireMode() + " optic=" + (gun.optic() ? GunType.M4A1_OPTIC_ID : packScope == null ? "none" : packScope));
    }

    void setOptic(CommandSender sender, Player target, boolean installed) {
        GlockState gun = items.read(target.getInventory().getItemInMainHand());
        if (gun == null || gun.gunType() != GunType.M4A1) {
            sender.sendMessage("주 손에 M4A1이 있어야 합니다.");
            return;
        }
        if (items.packScope(target.getInventory().getItemInMainHand()) != null) {
            sender.sendMessage("조준경을 먼저 해제하세요.");
            return;
        }
        if (gun.optic() != installed) {
            if (!installed && items.hasSavedOptic(target.getInventory().getItemInMainHand())) {
                String error = items.removeOptic(target.getInventory(), gun);
                if (error != null) {
                    sender.sendMessage(error);
                    return;
                }
            } else {
                writeHeld(target, gun.withOptic(installed));
            }
        }
        sender.sendMessage("M4A1 optic=" + (installed ? GunType.M4A1_OPTIC_ID : "none"));
    }

    void giveOptic(CommandSender sender, Player target) {
        var inventory = target.getInventory();
        int slot = inventory.firstEmpty();
        if (slot < 0) {
            sender.sendMessage("EXP3를 지급할 빈 인벤토리 칸이 필요합니다.");
            return;
        }
        inventory.setItem(slot, items.optic());
        sender.sendMessage("개발용 EXP3를 지급했습니다.");
    }

    void verify(CommandSender sender) {
        for (GunType gunType : GunType.values()) {
            GlockState expected = gunType.newItem().fire();
            ItemStack restored = ItemStack.deserializeBytes(items.create(expected).serializeAsBytes());
            sender.sendMessage(gunType.displayName + " item round trip "
                    + (expected.equals(items.read(restored)) ? "PASS " + expected : "FAIL"));
        }
        GlockState scoped = GunType.M4A1.newItem().fire().selectFireMode().withOptic(true);
        ItemStack restored = ItemStack.deserializeBytes(items.create(scoped).serializeAsBytes());
        boolean present = scoped.equals(items.read(restored))
                && restored.getItemMeta().getCustomModelDataComponent().getStrings().contains(GunType.M4A1_OPTIC_ID);
        items.write(restored, scoped.withOptic(false));
        ItemStack detached = ItemStack.deserializeBytes(restored.serializeAsBytes());
        boolean removed = scoped.withOptic(false).equals(items.read(detached))
                && !detached.getItemMeta().getCustomModelDataComponent().getStrings().contains(GunType.M4A1_OPTIC_ID);
        sender.sendMessage("M4A1 optic item round trip " + (present && removed ? "PASS " + scoped : "FAIL"));
        GlockState bare = scoped.withOptic(false);
        ItemStack optic = items.optic();
        var meta = optic.getItemMeta();
        meta.displayName(net.kyori.adventure.text.Component.text("EXP3 PDC round trip"));
        optic.setItemMeta(meta);
        ItemStack mounted = items.withStoredOptic(items.create(bare), bare, optic);
        ItemStack persisted = ItemStack.deserializeBytes(mounted.serializeAsBytes());
        boolean itemPreserved = scoped.equals(items.read(persisted)) && optic.equals(items.installedOptic(persisted));
        sender.sendMessage("M4A1 stored EXP3 round trip " + (itemPreserved ? "PASS" : "FAIL"));
    }

    boolean magazineExchangeBlocked(Player player, UUID item) {
        var state = players.get(player.getUniqueId());
        return state != null && item.equals(state.itemId) && state.window.blocksMagazineExchange(tick);
    }

    private static final class PlayerState {
        private long equipment;
        private UUID itemId;
        private int slot;
        private GlockActionWindow window;
        private boolean invalidItem;
        private GunType unsupported;
        private GunType gunType;
        private boolean wasReloading;
    }
}
