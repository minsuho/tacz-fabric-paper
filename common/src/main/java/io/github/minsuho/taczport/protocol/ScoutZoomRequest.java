package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.GunPackCatalog;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

public record ScoutZoomRequest(UUID session, long equipment, int slot, UUID revision, int selection) {
    public static final String CHANNEL = "taczport:scout_zoom";
    public static final String ITEM_KEY = "scout_zoom";
    public static final int BYTES = 42;
    private static final String PREFIX = CHANNEL + "/";

    public byte[] encode() {
        var buffer = ByteBuffer.allocate(BYTES);
        putUuid(buffer, session);
        buffer.putLong(equipment).put((byte) slot);
        putUuid(buffer, revision);
        return buffer.put((byte) selection).array();
    }

    public static ScoutZoomRequest decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var buffer = ByteBuffer.wrap(bytes);
        var request = new ScoutZoomRequest(getUuid(buffer), buffer.getLong(), buffer.get(), getUuid(buffer), buffer.get());
        return request.slot >= 0 && request.slot <= 8 && request.selection >= 0 && request.selection <= 2 ? request : null;
    }

    public boolean changes(Marker current, int savedSelection) {
        return changes(current, savedSelection, GunPackCatalog.SCOUT_ID);
    }

    public boolean changes(Marker current, int savedSelection, String optic) {
        return current != null && revision.equals(current.revision) && current.selection == savedSelection
                && selection >= 0 && selection < viewCount(optic) && selection != savedSelection;
    }

    public static int viewCount(String optic) {
        if (GunPackCatalog.SCOUT_ID.equals(optic) || GunPackCatalog.XL50_ID.equals(optic)
                || GunPackCatalog.ELCAN_ID.equals(optic) || GunPackCatalog.HAMR_ID.equals(optic)
                || GunPackCatalog.VUDU_ID.equals(optic) || GunPackCatalog.XM157_ID.equals(optic)
                || GunPackCatalog.REAP_IR_ID.equals(optic)) {
            return 2;
        }
        return GunPackCatalog.MK5HD_ID.equals(optic) || GunPackCatalog.LPVO_ID.equals(optic)
                || GunPackCatalog.AMG_10_ID.equals(optic) ? 3 : 0;
    }

    public static int savedSelection(int value) {
        return savedSelection(GunPackCatalog.SCOUT_ID, value);
    }

    public static int savedSelection(String optic, int value) {
        return value >= 0 && value < viewCount(optic) ? value : 0;
    }

    private static void putUuid(ByteBuffer buffer, UUID uuid) {
        buffer.putLong(uuid.getMostSignificantBits()).putLong(uuid.getLeastSignificantBits());
    }

    private static UUID getUuid(ByteBuffer buffer) {
        return new UUID(buffer.getLong(), buffer.getLong());
    }

    // A derived inventory-sync marker on the host. The attachment item owns the saved selection.
    public record Marker(UUID revision, int selection) {
        public static Marker create(int selection) {
            return new Marker(UUID.randomUUID(), selection);
        }

        public String value() {
            return PREFIX + revision + "/" + selection;
        }

        public static void replace(List<String> strings, Marker marker) {
            strings.removeIf(value -> value.startsWith(PREFIX));
            if (marker != null) {
                strings.add(marker.value());
            }
        }

        public static Marker read(List<String> strings) {
            String value = find(strings);
            if (value == null) {
                return null;
            }
            char selection = value.charAt(value.length() - 1);
            if (selection < '0' || selection > '2') {
                return null;
            }
            try {
                return new Marker(UUID.fromString(value.substring(PREFIX.length(), PREFIX.length() + 36)),
                        selection - '0');
            } catch (IllegalArgumentException malformed) {
                return null;
            }
        }

        public static boolean alternate(List<String> strings) {
            return selection(strings) == 1;
        }

        public static int selection(List<String> strings) {
            String value = find(strings);
            return value == null ? 0 : value.charAt(value.length() - 1) - '0';
        }

        private static String find(List<String> strings) {
            for (int i = 0; i < strings.size(); i++) {
                String value = strings.get(i);
                if (value.length() == PREFIX.length() + 38 && value.startsWith(PREFIX)
                        && value.charAt(PREFIX.length() + 36) == '/') {
                    return value;
                }
            }
            return null;
        }
    }
}
