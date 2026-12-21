package io.github.minsuho.taczport.gun;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

public final class GunType {
    public static final String GLOCK_17_ID = "tacz:glock_17";
    public static final String DEAGLE_ID = "tacz:deagle";
    public static final String B93R_ID = "tacz:b93r";
    public static final String M4A1_ID = "tacz:m4a1";
    public static final String HK416D_ID = "tacz:hk416d";

    public static final GunType GLOCK_17 = new GunType(Kind.GLOCK_17, 1, "glock17", GLOCK_17_ID, "Glock 17", AmmoType.NINE_MM, 17, 7, 3, 21, 30, 33, 38, 0);
    public static final GunType DEAGLE = new GunType(Kind.DEAGLE, 2, "deagle", DEAGLE_ID, "Desert Eagle", AmmoType.FIFTY_AE, 7, 7, 4, 24, 33, 34, 40, 0);
    public static final GunType M4A1 = new GunType(Kind.M4A1, 3, "m4a1", M4A1_ID, "M4A1", AmmoType.NATO_556, 30, 6, 2, 28, 38, 38, 44, 800);
    public static final GunType HK416D = new GunType(Kind.HK416D, 4, "hk416d", HK416D_ID, "HK416D", AmmoType.NATO_556, 30, 10, 2, 26, 40, 38, 46, 943);
    public static final GunType B93R = new GunType(Kind.B93R, 5, "b93r", B93R_ID, "B93R", AmmoType.NINE_MM, 20, 7, 2, 24, 36, 31, 42, 0);

    public static final String M4A1_OPTIC_ID = "tacz:sight_exp3";
    public static final String M4A1_STOCK_ID = "tacz:stock_m4ss";
    public static final String HK416D_STOCK_ID = "tacz:stock_hk_slim_line";
    public static final String AK12_ID = "tacz:ak12";
    public static final String AK74M_ID = "tacz:ak74m";
    public static final String AK47_ID = "tacz:ak47";
    public static final String G36K_ID = "tacz:g36k";
    public static final String AUG_ID = "tacz:aug";
    public static final String P90_ID = "tacz:p90";
    public static final String QBZ_95_ID = "tacz:qbz_95";
    public static final String QBZ_191_ID = "tacz:qbz_191";
    public static final String RPK_ID = "tacz:rpk";
    public static final String SCAR_H_ID = "tacz:scar_h";
    public static final String SCAR_L_ID = "tacz:scar_l";
    public static final String MP5A5_ID = "tacz:hk_mp5a5";
    public static final String MP7A1_ID = "tacz:hk_mp7a1";
    public static final String TYPE_81_ID = "tacz:type_81";
    public static final String M16A1_ID = "tacz:m16a1";
    public static final String M16A4_ID = "tacz:m16a4";
    public static final String CZ75_ID = "tacz:cz75";
    public static final String AA12_ID = "tacz:aa12";
    public static final int AA12_CAPACITY = 8;
    public static final String DB_LONG_ID = "tacz:db_long";
    public static final String DB_SHORT_ID = "tacz:db_short";
    public static final String SPRINGFIELD1873_ID = "tacz:springfield1873";
    public static final String LONETRAIL_ID = "tacz:lonetrail";
    public static final String M320_ID = "tacz:m320";
    public static final String RPG7_ID = "tacz:rpg7";
    public static final String MINIGUN_ID = "tacz:minigun";
    public static final int DOUBLE_BARREL_CAPACITY = 2;
    public static final String UZI_ID = "tacz:uzi";
    public static final String TEC_9_ID = "tacz:tec_9";
    public static final int OPEN_BOLT_AUTO_CAPACITY = 20;
    public static final String M249_ID = "tacz:m249";
    public static final String PKM_ID = "tacz:pkm";
    public static final String FN_EVOLYS_ID = "tacz:fn_evolys";
    static final int BELT_CAPACITY = 75;
    public static final String GOLDEN_DEAGLE_ID = "tacz:deagle_golden";
    public static final String P320_ID = "tacz:p320";
    public static final String M1911_ID = "tacz:m1911";
    public static final String M9A4_ID = "tacz:m9a4";
    public static final String TIMELESS50_ID = "tacz:timeless50";
    public static final String QR_24_ID = "tacz:qr_24";
    public static final String HCAR_ID = "tacz:hcar";
    public static final String SPR15HB_ID = "tacz:spr15hb";
    public static final String UMP45_ID = "tacz:ump45";
    public static final String VECTOR45_ID = "tacz:vector45";
    public static final String MK14_ID = "tacz:mk14";
    public static final String SKS_TACTICAL_ID = "tacz:sks_tactical";
    public static final String FN_FAL_ID = "tacz:fn_fal";
    public static final String HK_G3_ID = "tacz:hk_g3";
    public static final String MCX_SPEAR_LT_ID = "tacz:mcx_spear_lt";
    public static final String URGI_ID = "tacz:urgi";
    public static final String HK_MK23_ID = "tacz:hk_mk23";
    public static final int HK_MK23_CAPACITY = 12;
    public static final String MK18_ID = "tacz:mk18";
    public static final String MK18_STOCK_ID = "tacz:stock_militech_b5";
    public static final String M870_ID = "tacz:m870";
    public static final String M1897_ID = "tacz:m1897";
    public static final String M1866_ID = "tacz:m1866";
    public static final String SPAS_12_ID = "tacz:spas_12";
    public static final String AI_AWP_ID = "tacz:ai_awp";
    public static final String M700_ID = "tacz:m700";
    public static final String HM50B_ID = "tacz:hm50b";
    public static final String M95_ID = "tacz:m95";
    public static final String MRAD_ID = "tacz:mrad";
    public static final int M870_CAPACITY = 5;
    public static final String RHINO_357_ID = "tacz:rhino357";
    public static final int RHINO_357_CAPACITY = 6;
    public static final int RHINO_357_SHOT_TICKS = 6;
    public static final int RHINO_357_CHARGE_TICKS = 3;
    public static final String TAURUS_500_ID = "tacz:taurus500";
    public static final int TAURUS_500_CAPACITY = 5;
    public static final String TAURUS_943_ID = "tacz:taurus943";
    public static final int TAURUS_943_CAPACITY = 8;

    public enum Kind { GLOCK_17, DEAGLE, M4A1, HK416D, B93R }
    public static final String PACK_MODEL_PREFIX = "taczport:pack_gun/";
    public static final int MAX_PACK_CAPACITY = 64;

    private final Kind kind;
    public final String packRules;
    public final int storageTag;
    public final String name;
    public final String packId;
    public final String displayName;
    public final AmmoType ammoType;
    public final String modelId;
    public final int capacity;
    final int drawTicks;
    final boolean inspectDrawTiming;
    final int shotTicks;
    final int tacticalFeed;
    final int tacticalReady;
    final int emptyFeed;
    final int emptyReady;
    final int repeatRpm;
    final BurstProfile burst;
    final List<FireMode> modes;
    public final M1014Reload.Timing m1014Reload;
    public final Kar98Action.Timing kar98;
    final CycleTiming cycle;

    record CycleTiming(int feed, int end, int fastFeed, int fastEnd, int aimMillis) {
        CycleTiming(int feed, int end) {
            this(feed, end, 0, 0, 0);
        }

        CycleTiming {
            if (feed < 1 || end < feed || (aimMillis == 0 ? fastFeed != 0 || fastEnd != 0
                    : aimMillis < 0 || fastFeed < 1 || fastEnd < fastFeed || fastFeed >= feed || fastEnd >= end)) {
                throw new IllegalArgumentException("Invalid manual cycle timing");
            }
        }
    }

    record BurstProfile(int count, int rpm, int cooldownTicks, boolean continuous, boolean simultaneous) {
        BurstProfile(int count, int rpm, int cooldownTicks, boolean continuous) {
            this(count, rpm, cooldownTicks, continuous, false);
        }

        BurstProfile {
            if (count < (continuous || simultaneous ? 1 : 2) || count > 8 || rpm < 1 || rpm > 1200
                    || cooldownTicks <= (simultaneous ? 0 : ((count - 1) * 1200 + rpm - 1) / rpm)) {
                throw new IllegalArgumentException("Invalid pack burst timing");
            }
        }
    }

    private GunType(Kind kind, int storageTag, String name, String packId, String displayName, AmmoType ammoType, int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady, int repeatRpm) {
        this(kind, storageTag, name, packId, displayName, ammoType, capacity, drawTicks, shotTicks,
                tacticalFeed, tacticalReady, emptyFeed, emptyReady, repeatRpm, null, null, null,
                kind == Kind.B93R ? new BurstProfile(3, 900, 8, false) : null);
    }

    private final ExtendedMagazine.Timing burstReload;

    private GunType(Kind kind, int storageTag, String name, String packId, String displayName, AmmoType ammoType, int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady, int repeatRpm,
           M1014Reload.Timing m1014Reload, Kar98Action.Timing kar98, CycleTiming cycle, BurstProfile burst) {
        this(kind, storageTag, name, packId, displayName, ammoType, capacity, drawTicks, shotTicks,
                tacticalFeed, tacticalReady, emptyFeed, emptyReady, repeatRpm, m1014Reload, kar98, cycle, burst, null);
    }

    private GunType(Kind kind, int storageTag, String name, String packId, String displayName, AmmoType ammoType, int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady, int repeatRpm,
           M1014Reload.Timing m1014Reload, Kar98Action.Timing kar98, CycleTiming cycle, BurstProfile burst,
           ExtendedMagazine.Timing burstReload) {
        this(kind, storageTag, name, packId, displayName, ammoType, capacity, drawTicks, shotTicks,
                tacticalFeed, tacticalReady, emptyFeed, emptyReady, repeatRpm, m1014Reload, kar98, cycle, burst,
                burstReload, true);
    }

    private GunType(Kind kind, int storageTag, String name, String packId, String displayName, AmmoType ammoType, int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady, int repeatRpm,
           M1014Reload.Timing m1014Reload, Kar98Action.Timing kar98, CycleTiming cycle, BurstProfile burst,
           ExtendedMagazine.Timing burstReload, boolean authoredDrawTime) {
        this.kind = kind;
        this.storageTag = storageTag;
        this.modes = kind == null ? packModes(packId) : kind == Kind.B93R
                ? List.of(FireMode.BURST, FireMode.SEMI)
                : repeatRpm > 0 ? List.of(FireMode.AUTO, FireMode.SEMI) : List.of(FireMode.SEMI);
        String ammoRules = ammoType.packId + "/" + ammoType.stackSize + "/" + capacity + "/" + shotTicks;
        var charged = ChargedTrigger.profile(packId);
        this.packRules = kind != null ? null : charged != null
                ? "2/" + packId.substring("tacz:".length()) + "/" + ammoRules + "/" + drawTicks + "/" + tacticalFeed + "/" + tacticalReady
                        + "/" + emptyFeed + "/" + emptyReady + "/" + charged.chargeTicks
                : kar98 != null ? "2/kar98/" + ammoRules + "/" + kar98.storageRules()
                : cycle != null && m1014Reload == null ? "2/manual_magazine/" + ammoRules + "/" + drawTicks
                        + "/" + cycle.feed() + "/" + cycle.end()
                        + "/" + tacticalFeed + "/" + tacticalReady + "/" + emptyFeed + "/" + emptyReady
                : cycle != null ? "2/" + packId.substring("tacz:".length()) + "/"
                        + ammoRules + "/" + drawTicks + "/" + cycle.feed() + "/" + cycle.end()
                        + "/" + m1014Reload.emptyIntro() + "/" + m1014Reload.tacticalIntro()
                        + "/" + m1014Reload.loop() + "/" + m1014Reload.ending()
                        + "/" + m1014Reload.chamberFeed() + "/" + m1014Reload.loopFeed()
                        + (SPAS_12_ID.equals(packId) ? "/" + m1014Reload.burstEmptyIntro() + "/"
                                + m1014Reload.burstChamberFeed() + "/" + shotTicks : "")
                        + (M1866_ID.equals(packId) ? "/" + cycle.fastFeed() + "/" + cycle.fastEnd() + "/"
                                + cycle.aimMillis() + "/" + m1014Reload.emptyEnding() + "/" + m1014Reload.emptyEndingFeed() : "")
                : (hasFireSelector() || repeatRpm > 0) ? "2/" + modes.stream().map(mode -> mode.name().toLowerCase(Locale.ROOT))
                        .collect(Collectors.joining("-")) + "/" + ammoRules + "/" + repeatRpm + "/" + drawTicks
                        + "/" + tacticalFeed + "/" + tacticalReady + "/" + emptyFeed + "/" + emptyReady
                        + (burst == null ? "" : "/" + burst.count() + "/" + burst.rpm() + "/" + burst.cooldownTicks())
                        + (burstReload == null ? "" : "/" + burstReload.emptyFeed() + "/" + burstReload.emptyReady())
                : "1/" + ammoRules;
        this.name = name;
        this.packId = packId;
        this.displayName = displayName;
        this.ammoType = ammoType;
        this.modelId = kind == null ? PACK_MODEL_PREFIX + packId : "taczport:" + name + "_preview";
        this.capacity = capacity;
        this.drawTicks = drawTicks;
        // Charged and inventory-fed profiles have additional inspect locks outside the shared action window.
        this.inspectDrawTiming = authoredDrawTime && charged == null && !inventoryFed(packId);
        this.shotTicks = shotTicks;
        this.tacticalFeed = tacticalFeed;
        this.tacticalReady = tacticalReady;
        this.emptyFeed = emptyFeed;
        this.emptyReady = emptyReady;
        this.repeatRpm = repeatRpm;
        this.burst = burst;
        this.burstReload = burstReload;
        this.m1014Reload = m1014Reload;
        this.kar98 = kar98;
        this.cycle = kar98 == null ? cycle : new CycleTiming(kar98.boltFeed(), kar98.boltEnd());
    }

    static GunType external(String id, AmmoType ammo, int capacity, int rpm) {
        return external(id, ammo, capacity, rpm, null, null);
    }

    static GunType external(String id, AmmoType ammo, int capacity, int rpm, ExtendedMagazine.Timing timing, M1014Reload.Timing m1014Reload) {
        if (timing == null) {
            timing = new ExtendedMagazine.Timing(21, 30, 33, 38);
        }
        int shotTicks = (1200 + rpm - 1) / rpm;
        return new GunType(null, 0, id, id, id, ammo, capacity, 7, shotTicks,
                timing.tacticalFeed(), timing.tacticalReady(), timing.emptyFeed(), timing.emptyReady(), 0,
                m1014Reload, null, null, null, null, false);
    }

    static GunType kar98(AmmoType ammo, int rpm, Kar98Action.Timing timing) {
        String id = Kar98Action.GUN_ID;
        return new GunType(null, 0, id, id, id, ammo, Kar98Action.CAPACITY, timing.draw(), (1200 + rpm - 1) / rpm,
                0, 0, 0, 0, 0, null, timing, null, null);
    }

    static GunType packSelector(String id, AmmoType ammo, int capacity, int semiRpm, int autoRpm, int draw,
                                ExtendedMagazine.Timing timing, BurstProfile burst) {
        return new GunType(null, 0, id, id, id, ammo, capacity, draw, (1200 + semiRpm - 1) / semiRpm,
                timing.tacticalFeed(), timing.tacticalReady(), timing.emptyFeed(), timing.emptyReady(), autoRpm,
                null, null, null, burst);
    }

    static GunType minigun(AmmoType ammo, int rpm, int draw, BurstProfile burst) {
        return new GunType(null, 0, MINIGUN_ID, MINIGUN_ID, MINIGUN_ID, ammo, 0, draw,
                (1200 + rpm - 1) / rpm, 0, 0, 0, 0, rpm, null, null, null, burst);
    }

    static GunType mk23(AmmoType ammo, int rpm, int draw, ExtendedMagazine.Timing semiReload,
                        ExtendedMagazine.Timing burstReload, BurstProfile burst) {
        return new GunType(null, 0, HK_MK23_ID, HK_MK23_ID, HK_MK23_ID, ammo, HK_MK23_CAPACITY, draw,
                (1200 + rpm - 1) / rpm, semiReload.tacticalFeed(), semiReload.tacticalReady(), semiReload.emptyFeed(),
                semiReload.emptyReady(), 0, null, null, null, burst, burstReload);
    }

    ExtendedMagazine.Timing reloadTiming(FireMode mode) {
        return mode == FireMode.BURST ? burstReload : null;
    }

    static GunType chargedSemi(String id, AmmoType ammo, int capacity, int draw, ExtendedMagazine.Timing timing) {
        return new GunType(null, 0, id, id, id, ammo, capacity, draw, ChargedTrigger.profile(id).shotTicks,
                timing.tacticalFeed(), timing.tacticalReady(), timing.emptyFeed(), timing.emptyReady(), 0,
                null, null, null, null);
    }

    static GunType m870(AmmoType ammo, int rpm, int draw, CycleTiming cycle, M1014Reload.Timing reload) {
        return new GunType(null, 0, M870_ID, M870_ID, M870_ID, ammo, M870_CAPACITY, draw, (1200 + rpm - 1) / rpm,
                0, 0, 0, 0, 0, reload, null, cycle, null);
    }

    static GunType m1897(AmmoType ammo, int rpm, int draw, CycleTiming cycle, M1014Reload.Timing reload) {
        return new GunType(null, 0, M1897_ID, M1897_ID, M1897_ID, ammo, M870_CAPACITY, draw, (1200 + rpm - 1) / rpm,
                0, 0, 0, 0, rpm, reload, null, cycle, null);
    }

    static GunType m1866(AmmoType ammo, int rpm, int draw, CycleTiming cycle, M1014Reload.Timing reload) {
        return new GunType(null, 0, M1866_ID, M1866_ID, M1866_ID, ammo, M870_CAPACITY, draw, (1200 + rpm - 1) / rpm,
                0, 0, 0, 0, rpm, reload, null, cycle, null);
    }

    static GunType spas12(AmmoType ammo, int rpm, int draw, CycleTiming cycle, M1014Reload.Timing reload) {
        return new GunType(null, 0, SPAS_12_ID, SPAS_12_ID, SPAS_12_ID, ammo, M870_CAPACITY, draw, (1200 + rpm - 1) / rpm,
                0, 0, 0, 0, 0, reload, null, cycle, null);
    }

    public static boolean usesPreciseTubeReload(String id) {
        return M1897_ID.equals(id) || SPAS_12_ID.equals(id) || M1866_ID.equals(id);
    }

    static GunType manualMagazine(String id, AmmoType ammo, int capacity, int rpm, int draw,
                                  CycleTiming cycle, ExtendedMagazine.Timing reload) {
        return new GunType(null, 0, id, id, id, ammo, capacity, draw, (1200 + rpm - 1) / rpm,
                reload.tacticalFeed(), reload.tacticalReady(), reload.emptyFeed(), reload.emptyReady(),
                0, null, null, cycle, null);
    }

    public static boolean usesManualMagazine(String id) {
        return AI_AWP_ID.equals(id) || M700_ID.equals(id) || HM50B_ID.equals(id) || M95_ID.equals(id)
                || MRAD_ID.equals(id);
    }

    public boolean manualAction() {
        return cycle != null;
    }

    public boolean openBolt() {
        return RHINO_357_ID.equals(packId) || usesOpenBoltMagazine(packId) || inventoryFed(packId);
    }

    public static boolean inventoryFed(String id) {
        return MINIGUN_ID.equals(id);
    }

    public static boolean isDoubleBarrel(String id) {
        return DB_LONG_ID.equals(id) || DB_SHORT_ID.equals(id);
    }

    public static boolean isSingleRoundMagazine(String id) {
        return SPRINGFIELD1873_ID.equals(id) || LONETRAIL_ID.equals(id) || isSingleRoundLauncher(id);
    }

    public static boolean isSingleRoundLauncher(String id) {
        return M320_ID.equals(id) || RPG7_ID.equals(id);
    }

    public static boolean usesOpenBoltMagazine(String id) {
        return openBoltMagazineCapacity(id) > 0;
    }

    public static int openBoltMagazineCapacity(String id) {
        return switch (id) {
            case TAURUS_500_ID -> TAURUS_500_CAPACITY;
            case TAURUS_943_ID -> TAURUS_943_CAPACITY;
            case SPRINGFIELD1873_ID, LONETRAIL_ID, M320_ID, RPG7_ID -> 1;
            case DB_LONG_ID, DB_SHORT_ID -> DOUBLE_BARREL_CAPACITY;
            case AA12_ID -> AA12_CAPACITY;
            case UZI_ID, TEC_9_ID -> OPEN_BOLT_AUTO_CAPACITY;
            case M249_ID, PKM_ID, FN_EVOLYS_ID -> BELT_CAPACITY;
            case null, default -> 0;
        };
    }

    public boolean external() {
        return kind == null;
    }

    public Kind kind() {
        return kind;
    }

    public static GunType[] values() {
        return new GunType[]{GLOCK_17, DEAGLE, M4A1, HK416D, B93R};
    }

    @Override
    public String toString() {
        return external() ? packId : kind.name();
    }

    public static GunType fromStorageTag(int tag) {
        return switch (tag) {
            case 1 -> GLOCK_17;
            case 2 -> DEAGLE;
            case 3 -> M4A1;
            case 4 -> HK416D;
            case 5 -> B93R;
            default -> null;
        };
    }

    public String itemModelId() {
        return usesModelMarker() ? "minecraft:crossbow" : modelId;
    }

    public boolean usesModelMarker() {
        return external() || this == HK416D || this == B93R;
    }

    public boolean hasFireSelector() {
        return modes.size() > 1;
    }

    public boolean publishesFireMode() {
        return hasFireSelector() || hasAutomaticFire();
    }

    int shotTicks(FireMode mode) {
        return mode == FireMode.AUTO ? (1200 + repeatRpm - 1) / repeatRpm : shotTicks;
    }

    public boolean hasAutomaticFire() {
        return repeatRpm > 0;
    }

    public boolean supportsMode(FireMode mode) {
        return mode != null && modes.contains(mode);
    }

    public FireMode defaultMode() {
        return modes.getFirst();
    }

    FireMode nextMode(FireMode current) {
        return modes.get((modes.indexOf(current) + 1) % modes.size());
    }

    public static List<FireMode> packModes(String id) {
        return switch (id) {
            case AK12_ID, AK74M_ID, AK47_ID, G36K_ID, AUG_ID, M16A1_ID, MCX_SPEAR_LT_ID, URGI_ID, MK18_ID,
                    QBZ_191_ID, RPK_ID, MP7A1_ID, TYPE_81_ID ->
                    List.of(FireMode.AUTO, FireMode.SEMI);
            case M16A4_ID, DB_SHORT_ID -> List.of(FireMode.BURST, FireMode.SEMI);
            case SPR15HB_ID, SPAS_12_ID, HK_MK23_ID -> List.of(FireMode.SEMI, FireMode.BURST);
            case MK14_ID, FN_FAL_ID, HK_G3_ID, SCAR_H_ID, AA12_ID -> List.of(FireMode.SEMI, FireMode.AUTO);
            case CZ75_ID, UZI_ID, TEC_9_ID, M249_ID, PKM_ID, FN_EVOLYS_ID, M1897_ID, M1866_ID -> List.of(FireMode.AUTO);
            case P90_ID, UMP45_ID, HCAR_ID, MINIGUN_ID -> List.of(FireMode.AUTO, FireMode.BURST);
            case QBZ_95_ID -> List.of(FireMode.AUTO, FireMode.SEMI, FireMode.BURST);
            case SCAR_L_ID, MP5A5_ID, VECTOR45_ID, QR_24_ID -> List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI);
            case null, default -> List.of(FireMode.SEMI);
        };
    }

    public static boolean packRepeatsBurst(String id) {
        return P90_ID.equals(id) || SCAR_L_ID.equals(id) || QR_24_ID.equals(id)
                || HCAR_ID.equals(id) || SPR15HB_ID.equals(id) || inventoryFed(id);
    }

    public GlockState craftItem() {
        return new GlockState(UUID.randomUUID(), 0, false, this, defaultMode());
    }

    public GlockState newItem() {
        return new GlockState(UUID.randomUUID(), capacity - (openBolt() ? 0 : 1), !openBolt(), this, defaultMode());
    }
}
