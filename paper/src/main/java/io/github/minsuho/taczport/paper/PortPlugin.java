package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.protocol.PortProtocol;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.protocol.RefitClick;
import io.github.minsuho.taczport.protocol.PortProtocol.Hello;
import io.github.minsuho.taczport.protocol.PortProtocol.Welcome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CompletableFuture;

public final class PortPlugin extends JavaPlugin implements Listener {
    private static final long HELLO_INTERVAL = TimeUnit.MILLISECONDS.toNanos(250);
    private final Map<UUID, Long> lastHello = new HashMap<>();
    private UUID serverSession;
    private ProbeItems items;
    private GlockService glock;
    private PaperRefit refit;
    private PaperWorkbench workbench;
    private CompletableFuture<GunPackCatalog> packs;

    @Override
    public void onEnable() {
        serverSession = UUID.randomUUID();
        items = new ProbeItems();
        packs = GunPackCatalog.loadAsync(getDataFolder().toPath().resolve("server-packs"),
                getLogger()::info, getLogger()::warning);
        glock = new GlockService(this, serverSession, packs);
        refit = new PaperRefit(this, new GlockItems(), packs, glock);
        getServer().getPluginManager().registerEvents(refit, this);
        workbench = new PaperWorkbench(this, packs);
        workbench.register();
        getServer().getPluginManager().registerEvents(workbench, this);
        getServer().getPluginManager().registerEvents(new PaperIronAmmoBox(new GlockItems(), packs), this);
        getServer().getMessenger().registerIncomingPluginChannel(this, CraftClick.CHANNEL,
                (channel, player, data) -> workbench.craft(player, CraftClick.decode(data)));
        getServer().getMessenger().registerIncomingPluginChannel(this, RefitClick.CHANNEL,
                (channel, player, data) -> refit.exchange(player, RefitClick.decode(data)));
        getServer().getMessenger().registerIncomingPluginChannel(this, PortProtocol.HELLO_CHANNEL,
                (channel, player, data) -> onHello(player, data));
        getServer().getMessenger().registerOutgoingPluginChannel(this, PortProtocol.WELCOME_CHANNEL);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info(status());
    }

    private void onHello(Player player, byte[] data) {
        Hello hello = PortProtocol.decodeHello(data).orElse(null);
        if (hello == null || !player.getListeningPluginChannels().contains(PortProtocol.WELCOME_CHANNEL)) {
            return;
        }

        long now = System.nanoTime();
        Long previous = lastHello.get(player.getUniqueId());
        if (previous != null && now - previous < HELLO_INTERVAL) {
            return;
        }

        Welcome welcome = new Welcome(PortProtocol.VERSION, hello.nonce(), serverSession,
                getServer().getMinecraftVersion(), false);
        player.sendPluginMessage(this, PortProtocol.WELCOME_CHANNEL, PortProtocol.encodeWelcome(welcome));
        lastHello.put(player.getUniqueId(), now);
        if (hello.protocol() == PortProtocol.VERSION) {
            glock.ready(player);
        }
        if (previous == null) {
            getLogger().info(() -> "Hello " + player.getName() + " nonce=" + hello.nonce()
                    + " clientProtocol=" + hello.protocol() + " " + status());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastHello.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void onDisable() {
        if (workbench != null) {
            workbench.unregister();
        }
        lastHello.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals(RefitSession.COMMAND)) {
            if (args.length != 0) {
                return false;
            }
            if (sender instanceof Player player) {
                refit.open(player);
            } else {
                sender.sendMessage("플레이어가 게임 안에서 사용하는 명령입니다.");
            }
            return true;
        }
        if (args.length == 3 && (args[0].equals("give-creative-ammo-box") || args[0].equals("set-creative-ammo-box"))) {
            return creativeBox(sender, args[1], args[2], args[0].equals("set-creative-ammo-box"));
        }
        if (args.length == 2) {
            GunType gunType = switch (args[0]) {
                case "give" -> GunType.GLOCK_17;
                case "give-deagle" -> GunType.DEAGLE;
                case "give-m4a1" -> GunType.M4A1;
                case "give-hk416d" -> GunType.HK416D;
                case "give-b93r" -> GunType.B93R;
                default -> null;
            };
            boolean opticCommand = args[0].equals("attach-exp3") || args[0].equals("detach-exp3");
            boolean giveOptic = args[0].equals("give-exp3");
            if (gunType == null && !opticCommand && !giveOptic && !args[0].equals("glock-status")) {
                return false;
            }
            Player target = getServer().getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("접속 중인 플레이어를 찾을 수 없습니다.");
            } else if (gunType != null) {
                glock.give(sender, target, gunType);
            } else if (opticCommand) {
                glock.setOptic(sender, target, args[0].equals("attach-exp3"));
            } else if (giveOptic) {
                glock.giveOptic(sender, target);
            } else {
                glock.inspect(sender, target);
            }
            return true;
        }
        if (args.length != 1) {
            return false;
        }

        switch (args[0]) {
            case "status" -> sender.sendMessage(status());
            case "verify" -> verifyItem(sender);
            case "verify-glock" -> glock.verify(sender);
            case "probe" -> giveProbe(sender);
            case "inspect" -> inspectProbe(sender);
            default -> {
                return false;
            }
        }
        return true;
    }

    private boolean creativeBox(CommandSender sender, String name, String input, boolean update) {
        Player target = getServer().getPlayerExact(name);
        String selection = CreativeAmmoBox.selection(input, packs.getNow(null));
        if (target == null || selection == null || update && CreativeAmmoBox.UNIVERSAL.equals(selection)) {
            sender.sendMessage("Unknown player, caliber, or invalid creative ammo box variant.");
            return true;
        }
        var inventory = target.getInventory();
        if (update) {
            var held = inventory.getItemInMainHand();
            String current = PaperCreativeAmmoBox.read(held);
            if (!CreativeAmmoBox.valid(current) || CreativeAmmoBox.UNIVERSAL.equals(current)) {
                sender.sendMessage("The target must hold a caliber-bound Creative Ammo Box.");
                return true;
            }
            inventory.setItemInMainHand(PaperCreativeAmmoBox.write(held, selection));
        } else {
            int slot = inventory.firstEmpty();
            if (slot < 0) {
                sender.sendMessage("The creative ammo box needs an empty inventory slot.");
                return true;
            }
            inventory.setItem(slot, PaperCreativeAmmoBox.create(selection));
        }
        sender.sendMessage("Creative ammo box: " + name + " " + input);
        return true;
    }

    private String status() {
        return "protocol=" + PortProtocol.VERSION + " game=" + getServer().getMinecraftVersion()
                + " session=" + serverSession + " packs=false";
    }

    private void verifyItem(CommandSender sender) {
        ProbeItems.Probe expected = items.newProbe();
        byte[] bytes = items.create(expected).serializeAsBytes();
        boolean verified = items.read(ItemStack.deserializeBytes(bytes)).filter(expected::equals).isPresent();
        sender.sendMessage("PDC item round trip " + (verified ? "PASS " + expected : "FAIL"));
    }

    private void giveProbe(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command requires a player.");
            return;
        }

        ProbeItems.Probe probe = items.newProbe();
        if (player.getInventory().addItem(items.create(probe)).isEmpty()) {
            sender.sendMessage("PDC probe created " + probe);
        } else {
            sender.sendMessage("Make room in your inventory for the PDC probe.");
        }
    }

    private void inspectProbe(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command requires a player.");
            return;
        }

        items.read(player.getInventory().getItemInMainHand()).ifPresentOrElse(
                probe -> sender.sendMessage("PDC probe " + probe),
                () -> sender.sendMessage("No readable PDC probe in main hand."));
    }
}
