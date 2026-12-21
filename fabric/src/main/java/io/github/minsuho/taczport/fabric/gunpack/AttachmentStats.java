package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.minsuho.taczport.fabric.mixin.CustomDataAccessor;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RefitPartSlot;
import io.github.minsuho.taczport.gun.RifleStock;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** The numeric part of Forge's attachment property cache, evaluated on the accepted equipped item. */
final class AttachmentStats {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final Axis NEUTRAL = new Axis(0, 0, 1);
    private static final Axis BASE = new Axis(0, 1, 1);
    private static final Modifier UNCHANGED = new Modifier(NEUTRAL, NEUTRAL, NEUTRAL);
    private static final Slot[] SLOTS = Slot.values();

    private AttachmentStats() {}

    enum Slot {
        SCOPE, MUZZLE, STOCK, GRIP, LASER, EXTENDED_MAG;

        static Slot read(String id) {
            return switch (id) {
                case "scope" -> SCOPE;
                case "muzzle" -> MUZZLE;
                case "stock" -> STOCK;
                case "grip" -> GRIP;
                case "laser" -> LASER;
                case "extended_mag" -> EXTENDED_MAG;
                default -> null;
            };
        }
    }

    record Definition(Slot slot, Modifier modifier) {}

    record Rules(Set<Slot> slots, Map<String, Modifier> overrides) {
        static final Rules EMPTY = new Rules(Set.of(), Map.of());

        static Rules read(JsonObject gun, String gunId) {
            var slots = EnumSet.noneOf(Slot.class);
            if (gun.get("allow_attachment_types") instanceof JsonArray allowed) {
                for (JsonElement value : allowed) {
                    if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                        Slot slot = Slot.read(value.getAsString());
                        if (slot != null) {
                            slots.add(slot);
                        }
                    }
                }
            }
            var overrides = new HashMap<String, Modifier>();
            if (gun.get("exclusive_attachments") instanceof JsonObject exclusive) {
                for (var entry : exclusive.entrySet()) {
                    if (GunPackCatalog.validId(entry.getKey())) {
                        // An exclusive definition replaces the complete common definition, including absent properties.
                        var modifier = entry.getValue() instanceof JsonObject data ? Modifier.read(data, gunId + "/" + entry.getKey()) : UNCHANGED;
                        overrides.put(entry.getKey(), modifier);
                    }
                }
            }
            return new Rules(Set.copyOf(slots), Map.copyOf(overrides));
        }

        Scale apply(String gun, CustomData custom, Map<String, Definition> definitions) {
            return custom == null || slots.isEmpty() ? Scale.NEUTRAL
                    : apply(gun, ((CustomDataAccessor) (Object) custom).taczport$tag(), definitions);
        }

        Scale apply(String gun, CompoundTag root, Map<String, Definition> definitions) {
            boolean paper = !root.contains("taczport_glock");
            var saved = new Equipped(gun, paper ? root.getCompoundOrEmpty("PublicBukkitValues") : root, paper);
            var pitch = BASE;
            var yaw = BASE;
            var ads = BASE;
            for (Slot slot : SLOTS) {
                if (!slots.contains(slot)) {
                    continue;
                }
                String id = saved.part(slot);
                if (id == null) {
                    continue;
                }
                var modifier = overrides.get(id);
                if (modifier == null) {
                    var definition = definitions.get(id);
                    if (definition == null || definition.slot != slot) {
                        continue;
                    }
                    modifier = definition.modifier;
                }
                pitch = pitch.stack(modifier.pitch);
                yaw = yaw.stack(modifier.yaw);
                ads = ads.stack(modifier.ads);
            }
            return new Scale(pitch, yaw, ads);
        }
    }

    record Scale(Axis pitch, Axis yaw, Axis ads) {
        static final Scale NEUTRAL = new Scale(BASE, BASE, BASE);

        float aimSeconds(float base) {
            return Math.max(0f, ads.apply(base));
        }
    }

    private record Equipped(String gun, CompoundTag data, boolean paper) {
        private String key(String name) {
            return (paper ? "taczport:" : "taczport_") + name;
        }

        private String id(String name) {
            return data.getStringOr(key(name), "");
        }

        private boolean physical(String name) {
            var payload = data.get(key(name + "_item"));
            return paper ? payload instanceof ByteArrayTag bytes && !bytes.isEmpty()
                    : payload instanceof CompoundTag tag && !tag.isEmpty();
        }

        private String physicalId(String name) {
            return physical(name) ? id(name) : null;
        }

        String part(Slot slot) {
            return switch (slot) {
                case SCOPE -> scope();
                case MUZZLE -> physicalPart("pack_muzzle", RefitPartSlot.MUZZLE);
                case GRIP -> physicalPart("pack_grip", RefitPartSlot.GRIP);
                case LASER -> physicalPart("pack_laser", RefitPartSlot.LASER);
                case STOCK -> stock();
                case EXTENDED_MAG -> magazine();
            };
        }

        private String physicalPart(String name, RefitPartSlot slot) {
            String id = physicalId(name);
            return id != null && RefitPartSlot.fromId(id) == slot ? id : null;
        }

        private String scope() {
            if (GunType.M4A1_ID.equals(gun) && data.contains(key("m4a1_optic"))) {
                return GunType.M4A1_OPTIC_ID.equals(id("m4a1_optic")) ? GunType.M4A1_OPTIC_ID : null;
            }
            String id = id("pack_scope");
            // The crafting path records bundled Contender by ID without a separate returned item.
            return GunPackCatalog.supportedScope(id) && (physical("pack_scope")
                    || GunPackCatalog.CONTENDER_ID.equals(id) && !data.contains(key("pack_scope_item"))) ? id : null;
        }

        private String stock() {
            String name = switch (gun) {
                case GunType.M4A1_ID -> "m4a1_stock";
                case GunType.HK416D_ID -> "hk416d_stock";
                default -> "pack_stock";
            };
            var stock = RifleStock.fromId(id(name));
            // The M4A1 refit screen can explicitly store the OEM choice. A visual fallback has no saved ID.
            if (stock == RifleStock.OEM && GunType.M4A1_ID.equals(gun) && !data.contains(key(name + "_item"))) {
                return stock.id;
            }
            if (stock == null || !stock.physical() || !stock.supportsHost(gun)) {
                return null;
            }
            var bundled = switch (gun) {
                case GunType.M4A1_ID -> RifleStock.M4SS;
                case GunType.HK416D_ID -> RifleStock.HK_SLIM_LINE;
                case GunType.MK18_ID -> RifleStock.MILITECH_B5;
                default -> null;
            };
            return physical(name) || stock == bundled && !data.contains(key(name + "_item")) ? stock.id : null;
        }

        private String magazine() {
            boolean ammo = data.contains(key("ammo_modifier")) || data.contains(key("ammo_modifier_item"));
            boolean magazine = data.contains(key("extended_magazine_id")) || data.contains(key("extended_magazine_item"))
                    || data.contains(key("extended_magazine_capacity"));
            if (ammo && magazine) {
                return null;
            }
            if (ammo) {
                String id = physicalId("ammo_modifier");
                var modifier = AmmoModifier.fromId(id);
                return modifier != null && (modifier != AmmoModifier.OVERPRESSURE_RECOIL || GunType.DB_SHORT_ID.equals(gun))
                        ? id : null;
            }
            String id = id("extended_magazine_id");
            return physical("extended_magazine") && ExtendedMagazine.Part.fromId(id) != null ? id : null;
        }
    }

    record Modifier(Axis pitch, Axis yaw, Axis ads) {
        static Modifier read(JsonObject data, String source) {
            var ads = data.get("ads");
            Axis adsTime = Axis.read(ads == null || ads.isJsonNull() ? data.get("ads_addend") : ads,
                    ads == null || ads.isJsonNull(), true, source);
            JsonElement modern = data.get("recoil");
            boolean legacy = modern == null || modern.isJsonNull();
            JsonElement value = legacy ? data.get("recoil_modifier") : modern;
            if (value == null || value.isJsonNull()) {
                return new Modifier(NEUTRAL, NEUTRAL, adsTime);
            }
            if (!(value instanceof JsonObject axes)) {
                LOGGER.debug("Ignoring invalid TaCZ recoil modifier for {}", source);
                return new Modifier(NEUTRAL, NEUTRAL, adsTime);
            }
            return new Modifier(Axis.read(axes.get("pitch"), legacy, false, source),
                    Axis.read(axes.get("yaw"), legacy, false, source), adsTime);
        }
    }

    record Axis(double addend, double percent, double multiplier) {
        static Axis read(JsonElement value, boolean legacy, boolean ads, String source) {
            if (value == null || value.isJsonNull()) {
                return NEUTRAL;
            }
            try {
                if (legacy) {
                    // Legacy Forge fields are floats.
                    float amount = (float) number(value);
                    if (!Float.isFinite(amount)) {
                        throw new IllegalArgumentException("Nonfinite legacy number");
                    }
                    return ads ? new Axis(amount, 0, 1) : new Axis(0, amount, 1);
                }
                var axis = value.getAsJsonObject();
                var function = axis.get("function");
                if (function != null && !function.isJsonNull()) {
                    if (!function.isJsonPrimitive() || !function.getAsJsonPrimitive().isString()) {
                        throw new IllegalArgumentException("Expected a function string");
                    }
                    if (!function.getAsString().isBlank()) {
                        LOGGER.debug("Ignoring scripted TaCZ attachment property for {}", source);
                        return NEUTRAL;
                    }
                }
                return new Axis(number(axis, "addend", 0), number(axis, "percent", 0), number(axis, "multiplier", 1));
            } catch (IllegalArgumentException | IllegalStateException failure) {
                LOGGER.debug("Ignoring invalid TaCZ attachment property for {}: {}", source, failure.toString());
                return NEUTRAL;
            }
        }

        private static double number(JsonObject data, String key, double fallback) {
            var value = data.get(key);
            return value == null || value.isJsonNull() ? fallback : number(value);
        }

        private static double number(JsonElement value) {
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("Expected a number");
            }
            double number = value.getAsDouble();
            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException("Nonfinite number");
            }
            return number;
        }

        Axis stack(Axis next) {
            return new Axis(addend + next.addend, percent + next.percent, multiplier * Math.max(next.multiplier, 0));
        }

        float apply(float base) {
            float result = (float) ((base + addend) * Math.max(percent, 0) * multiplier);
            return Float.isFinite(result) ? result : base;
        }
    }
}
