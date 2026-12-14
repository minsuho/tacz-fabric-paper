package io.github.minsuho.taczport.paper;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

final class ProbeItems {
    private static final int SCHEMA_VERSION = 1;
    private static final NamespacedKey PROBE_KEY = field("verification_probe");

    record Probe(String id, int revision) {
    }

    ItemStack create(Probe probe) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer root = meta.getPersistentDataContainer();
        PersistentDataContainer data = root.getAdapterContext().newPersistentDataContainer();
        data.set(field("schema"), PersistentDataType.INTEGER, SCHEMA_VERSION);
        data.set(field("id"), PersistentDataType.STRING, probe.id());
        data.set(field("revision"), PersistentDataType.INTEGER, probe.revision());
        root.set(PROBE_KEY, PersistentDataType.TAG_CONTAINER, data);
        item.setItemMeta(meta);
        return item;
    }

    Optional<Probe> read(ItemStack item) {
        PersistentDataContainer data = item.getPersistentDataContainer()
                .get(PROBE_KEY, PersistentDataType.TAG_CONTAINER);
        if (data == null || data.getOrDefault(field("schema"), PersistentDataType.INTEGER, 0) != SCHEMA_VERSION) {
            return Optional.empty();
        }

        String id = data.get(field("id"), PersistentDataType.STRING);
        Integer revision = data.get(field("revision"), PersistentDataType.INTEGER);
        if (id == null || revision == null) {
            return Optional.empty();
        }
        return Optional.of(new Probe(id, revision));
    }

    Probe newProbe() {
        return new Probe(UUID.randomUUID().toString(), 7);
    }

    private static NamespacedKey field(String name) {
        // Preserve the namespace of items saved before the plugin was renamed.
        return Objects.requireNonNull(NamespacedKey.fromString("taczport:" + name));
    }
}
