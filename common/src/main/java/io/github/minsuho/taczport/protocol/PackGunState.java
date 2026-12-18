package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.GunType;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Owner-only display state. The existing action request still addresses the equipped session. */
public record PackGunState(String id, GlockProtocol.Snapshot snapshot) {
    public static final String CHANNEL = "taczport:pack_gun_state";
    public static final String SCAR_CANCEL_CHANNEL = "taczport:scar_reload_cancel";
    public static final String MUZZLE_CHANNEL = "taczport:pack_muzzle_shot";
    public static final String BOLT_CHANNEL = "taczport:pack_bolt";
    public static final int MAX_BYTES = GlockProtocol.STATE_BYTES + GunPackCatalog.MAX_ID_LENGTH;

    public static boolean supportsReloadCancel(String id) {
        return ExtendedMagazine.usesCapacityMarker(id) || GunType.HCAR_ID.equals(id) || GunType.SPR15HB_ID.equals(id)
                || GunType.HK_MK23_ID.equals(id) || GunType.usesManualMagazine(id) || GunType.usesOpenBoltMagazine(id);
    }

    public byte[] encode() {
        byte[] name = id.getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(GlockProtocol.STATE_BYTES + name.length)
                .put(GlockProtocol.encode(snapshot)).put(name).array();
    }

    public static PackGunState decode(byte[] bytes) {
        if (bytes.length <= GlockProtocol.STATE_BYTES || bytes.length > MAX_BYTES) {
            return null;
        }
        String id = new String(bytes, GlockProtocol.STATE_BYTES, bytes.length - GlockProtocol.STATE_BYTES, StandardCharsets.US_ASCII);
        if (!GunPackCatalog.validId(id)) {
            return null;
        }
        boolean smallOpenBolt = GunType.isDoubleBarrel(id) || GunType.isSingleRoundMagazine(id) || GunType.TAURUS_500_ID.equals(id) || GunType.TAURUS_943_ID.equals(id);
        int capacity = smallOpenBolt ? GunType.openBoltMagazineCapacity(id)
                : switch (id) {
                    case GunType.M1897_ID -> GunType.M870_CAPACITY;
                    case GunType.HK_MK23_ID -> GunType.HK_MK23_CAPACITY;
                    default -> ExtendedMagazine.maxCapacity(id);
                };
        var snapshot = GlockProtocol.snapshot(Arrays.copyOf(bytes, GlockProtocol.STATE_BYTES), capacity);
        return snapshot != null && snapshot.equipped() && (!smallOpenBolt || !snapshot.chambered())
                ? new PackGunState(id, snapshot) : null;
    }
}
