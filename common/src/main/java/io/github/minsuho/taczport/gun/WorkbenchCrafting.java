package io.github.minsuho.taczport.gun;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static io.github.minsuho.taczport.gun.WorkbenchCrafting.Material.*;

public enum WorkbenchCrafting {
    EXP3("attachment_workbench", "Attachment Workbench", "부착물 제작대", "EXP3 HCOG", 1,
            List.of(new Requirement(IRON, 14), new Requirement(GOLD, 5),
                    new Requirement(REDSTONE, 8), new Requirement(GLASS, 4))),
    M4A1_STOCK(EXP3.recipeId, EXP3.benchFallback, EXP3.title, RifleStock.M4SS.itemName, 1,
            List.of(new Requirement(IRON, 8), new Requirement(LEATHER, 5))),
    HK416D_STOCK(EXP3.recipeId, EXP3.benchFallback, EXP3.title, RifleStock.HK_SLIM_LINE.itemName, 1,
            List.of(new Requirement(IRON, 16), new Requirement(LEATHER, 5))),
    EXTENDED_MAG_1(EXP3, ExtendedMagazine.Part.LEVEL_1),
    EXTENDED_MAG_2(EXP3, ExtendedMagazine.Part.LEVEL_2),
    EXTENDED_MAG_3(EXP3, ExtendedMagazine.Part.LEVEL_3),
    AMMO_556(AmmoType.NATO_556, "5.56×45 예비탄", 45,
            List.of(new Requirement(COPPER, 15), new Requirement(GUNPOWDER, 3))),
    AMMO_9MM(AmmoType.NINE_MM, "9mm 예비탄", 50,
            List.of(new Requirement(COPPER, 10), new Requirement(GUNPOWDER, 2))),
    AMMO_50AE(AmmoType.FIFTY_AE, ".50 AE 예비탄", 36,
            List.of(new Requirement(COPPER, 30), new Requirement(GUNPOWDER, 7), new Requirement(LAPIS, 5))),
    M4A1(GunType.M4A1, List.of(new Requirement(IRON, 38), new Requirement(LAPIS, 6), new Requirement(LOG, 8))),
    GLOCK_17(GunType.GLOCK_17, List.of(new Requirement(IRON, 16))),
    DEAGLE(GunType.DEAGLE, List.of(new Requirement(DIAMOND, 2), new Requirement(GOLD, 6),
            new Requirement(IRON, 42), new Requirement(BLAZE_ROD, 1))),
    HK416D(GunType.HK416D, List.of(new Requirement(GOLD, 16), new Requirement(IRON, 64), new Requirement(QUARTZ, 8))),
    B93R(GunType.B93R, List.of(new Requirement(IRON, 21), new Requirement(LOG, 5), new Requirement(LAPIS, 2))),
    KAR98_SCOPE(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Mauser 4x Scope", 1, List.of()),
    LIGHT_EXTENDED_MAG_1(EXP3, ExtendedMagazine.Part.LIGHT_LEVEL_1),
    LIGHT_EXTENDED_MAG_2(EXP3, ExtendedMagazine.Part.LIGHT_LEVEL_2),
    LIGHT_EXTENDED_MAG_3(EXP3, ExtendedMagazine.Part.LIGHT_LEVEL_3),
    MILITECH_B5(EXP3.recipeId, EXP3.benchFallback, EXP3.title, RifleStock.MILITECH_B5.itemName, 1, List.of()),
    SNIPER_EXTENDED_MAG_1(EXP3, ExtendedMagazine.Part.SNIPER_LEVEL_1),
    SNIPER_EXTENDED_MAG_2(EXP3, ExtendedMagazine.Part.SNIPER_LEVEL_2),
    SNIPER_EXTENDED_MAG_3(EXP3, ExtendedMagazine.Part.SNIPER_LEVEL_3),
    SHOTGUN_EXTENDED_MAG_1(EXP3, ExtendedMagazine.Part.SHOTGUN_LEVEL_1),
    SHOTGUN_EXTENDED_MAG_2(EXP3, ExtendedMagazine.Part.SHOTGUN_LEVEL_2),
    SHOTGUN_EXTENDED_MAG_3(EXP3, ExtendedMagazine.Part.SHOTGUN_LEVEL_3),
    CONTENDER_SCOPE(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Contender", 1, List.of()),
    SIGHT_552(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "552", 1, List.of()),
    SIGHT_T2(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "T2", 1, List.of()),
    SIGHT_1P87(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "1P87", 1, List.of()),
    SIGHT_COYOTE(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Coyote", 1, List.of()),
    SIGHT_OKP7(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "OKP-7", 1, List.of()),
    SIGHT_SRS_02(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "SRS-02", 1, List.of()),
    SIGHT_APM4S(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "APM4s", 1, List.of()),
    SIGHT_UH1(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "UH-1", 1, List.of()),
    ACOG_TA31(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "ACOG TA31", 1, List.of()),
    C79(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "C79", 1, List.of()),
    QMK152(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "QMK152", 1, List.of()),
    MK4ERT(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "MK4ERT", 1, List.of()),
    RETRO_2X(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Retro 2X", 1, List.of()),
    M1866_SCOPE(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Vintage Winchester Sharpshooter Scope", 1, List.of()),
    SPRINGFIELD_SCOPE(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Vintage Springfield Scope", 1, List.of()),
    SIGHT_RMR(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "RMR Mini Red Dot", 1, List.of()),
    SIGHT_SRO(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "SRO Mini Red Dot", 1, List.of()),
    SIGHT_ACRO_PISTOL(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "ACRO P-1 Pistol Sight", 1, List.of()),
    SIGHT_DELTAPOINT_PISTOL(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "DeltaPoint Pistol Sight", 1, List.of()),
    SIGHT_FASTFIRE_PISTOL(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "FastFire Pistol Sight", 1, List.of()),
    SIGHT_PK06_PISTOL(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "PK-06 Pistol Sight", 1, List.of()),
    SIGHT_INFITAC_FMP13(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "InfiTac FMP13", 1, List.of()),
    SIGHT_T1(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "T1 Red Dot", 1, List.of()),
    SCOUT(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Scout Scope", 1, List.of()),
    MK5HD(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "MK5HD", 1, List.of()),
    XL50(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "XL50", 1, List.of()),
    ELCAN(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "ELCAN", 1, List.of()),
    HAMR(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "HAMR", 1, List.of()),
    LPVO(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "LPVO", 1, List.of()),
    VUDU(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Vudu", 1, List.of()),
    AMG_10(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "Vortex AMG 10 Scope", 1, List.of()),
    XM157(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "XM157 4-8x Fire Control Optic", 1, List.of()),
    REAP_IR(EXP3.recipeId, EXP3.benchFallback, EXP3.title, "REAP-IR 2-4x Thermal Scope", 1, List.of()),
    HEAVY_CTR(EXP3.recipeId, EXP3.benchFallback, EXP3.title, RifleStock.HEAVY_CTR.itemName, 1, List.of()),
    AK12_STOCK(EXP3, RifleStock.AK12_STOCK),
    CARBON_BONE_C5(EXP3, RifleStock.CARBON_BONE_C5),
    MOE(EXP3, RifleStock.MOE),
    RIPSTOCK(EXP3, RifleStock.RIPSTOCK),
    SBA3(EXP3, RifleStock.SBA3),
    TACTICAL_AR(EXP3, RifleStock.TACTICAL_AR),
    HEAVY_SPAS_12(EXP3, RifleStock.HEAVY_SPAS_12),
    TACTICAL_SPAS_12(EXP3, RifleStock.TACTICAL_SPAS_12),
    GRIP_MILITARY(EXP3, Foregrip.MILITARY),
    GRIP_RANGER(EXP3, Foregrip.RANGER),
    GRIP_TALON(EXP3, Foregrip.TALON),
    GRIP_OSOVETS_BLACK(EXP3, Foregrip.OSOVETS_BLACK),
    GRIP_RK0(EXP3, Foregrip.RK0),
    GRIP_RK1_B25U(EXP3, Foregrip.RK1_B25U),
    GRIP_RK6(EXP3, Foregrip.RK6),
    GRIP_TD(EXP3, Foregrip.TD),
    GRIP_COBRA(EXP3, Foregrip.COBRA),
    GRIP_MAGPUL_AFG(EXP3, Foregrip.MAGPUL_AFG),
    GRIP_MAGPUL_AFG_2(EXP3, Foregrip.MAGPUL_AFG_2),
    GRIP_SE_5(EXP3, Foregrip.SE_5),
    GRIP_TROY(EXP3, Foregrip.TROY),
    SHOTGUN_MASTIFF(EXP3, MuzzleAttachment.MASTIFF),
    SHOTGUN_CHOKE(EXP3, MuzzleAttachment.CHOKE),
    SHOTGUN_SILENCER(EXP3, MuzzleAttachment.SILENCER),
    MIRAGE(EXP3, MuzzleAttachment.MIRAGE),
    PTILOPSIS(EXP3, MuzzleAttachment.PTILOPSIS),
    WRAITH(EXP3, MuzzleAttachment.WRAITH),
    PIONEER(EXP3, MuzzleAttachment.PIONEER),
    CTHULHU(EXP3, MuzzleAttachment.CTHULHU),
    CYCLONE_D2(EXP3, MuzzleAttachment.CYCLONE_D2),
    T_REX(EXP3, MuzzleAttachment.T_REX),
    TRIDENT(EXP3, MuzzleAttachment.TRIDENT),
    PHANTOM_S1(EXP3, MuzzleAttachment.PHANTOM_S1),
    URSUS(EXP3, MuzzleAttachment.URSUS),
    KNIGHT_QD(EXP3, MuzzleAttachment.KNIGHT_QD),
    SOCOM_RC1(EXP3, MuzzleAttachment.SOCOM_RC1),
    VULTURE(EXP3, MuzzleAttachment.VULTURE),
    TIMELESS50_BRAKE(EXP3, MuzzleAttachment.TIMELESS50_BRAKE),
    BAYONET_6H3(EXP3, MuzzleAttachment.BAYONET_6H3),
    BAYONET_M9(EXP3, MuzzleAttachment.BAYONET_M9),
    GOLDEN_LONG_BARREL(EXP3, MuzzleAttachment.GOLDEN_LONG_BARREL),
    LASER_COMPACT(EXP3, LaserAttachment.COMPACT),
    LASER_NIGHTSTICK(EXP3, LaserAttachment.NIGHTSTICK),
    LASER_LOPRO(EXP3, LaserAttachment.LOPRO),
    LASER_NGAL(EXP3, LaserAttachment.NGAL),
    LASER_PEQ6(EXP3, LaserAttachment.PEQ6),
    AMMO_MOD_FMJ(EXP3, AmmoModifier.FMJ),
    AMMO_MOD_HP(EXP3, AmmoModifier.HP),
    AMMO_MOD_I(EXP3, AmmoModifier.I),
    AMMO_MOD_HE(EXP3, AmmoModifier.HE),
    AMMO_MOD_SLUG(EXP3, AmmoModifier.SLUG),
    AMMO_MOD_OVERPRESSURE_RECOIL(EXP3, AmmoModifier.OVERPRESSURE_RECOIL);

    private static final Map<String, WorkbenchCrafting> PACK_STOCK_RECIPES = Arrays.stream(values())
            .filter(recipe -> recipe.stockPart() != null && recipe.requiresPackRecipe())
            .collect(Collectors.toUnmodifiableMap(recipe -> recipe.stockPart().id, recipe -> recipe));

    private static final Map<String, WorkbenchCrafting> PACK_PHYSICAL_RECIPES = Arrays.stream(values())
            .filter(recipe -> recipe.physicalPartId() != null)
            .collect(Collectors.toUnmodifiableMap(WorkbenchCrafting::physicalPartId, recipe -> recipe));

    public static final int RESULT_SLOT = 4;
    static final int STORAGE_SLOTS = 36;
    public static final double MAX_DISTANCE_SQUARED = 64;

    public final String recipeId;
    public final String benchName;
    public final String benchFallback;
    public final String title;
    public final String resultName;
    public final int resultCount;
    public final List<Requirement> materials;
    public final GunType gunType;
    public final AmmoType ammoType;
    private final Recipe defaultRecipe;

    WorkbenchCrafting(String recipeId, String benchFallback, String title, String resultName, int resultCount,
                      List<Requirement> materials) {
        this(recipeId, benchFallback, title, resultName, resultCount, materials, null, null);
    }

    WorkbenchCrafting(WorkbenchCrafting bench, RifleStock stock) {
        this(bench.recipeId, bench.benchFallback, bench.title, stock.itemName, 1, List.of());
    }

    WorkbenchCrafting(WorkbenchCrafting bench, AmmoModifier modifier) {
        this(bench.recipeId, bench.benchFallback, bench.title, modifier.itemName, 1, List.of());
    }

    WorkbenchCrafting(WorkbenchCrafting bench, LaserAttachment laser) {
        this(bench.recipeId, bench.benchFallback, bench.title, laser.itemName, 1, List.of());
    }

    WorkbenchCrafting(WorkbenchCrafting bench, Foregrip grip) {
        this(bench.recipeId, bench.benchFallback, bench.title, grip.itemName, 1, List.of());
    }

    WorkbenchCrafting(WorkbenchCrafting bench, MuzzleAttachment muzzle) {
        this(bench.recipeId, bench.benchFallback, bench.title, muzzle.itemName, 1, List.of());
    }

    WorkbenchCrafting(WorkbenchCrafting bench, ExtendedMagazine.Part part) {
        this(bench.recipeId, bench.benchFallback, bench.title, part.displayName, 1, List.of());
    }

    WorkbenchCrafting(GunType gunType, List<Requirement> materials) {
        this("gun_smith_table", "Gun Workbench", "총기 제작대", gunType.displayName, 1, materials, gunType, null);
    }

    WorkbenchCrafting(AmmoType ammoType, String resultName, int resultCount, List<Requirement> materials) {
        this("ammo_workbench", "Ammo Workbench", "탄약 제작대", resultName, resultCount, materials, null, ammoType);
    }

    WorkbenchCrafting(String recipeId, String benchFallback, String title, String resultName, int resultCount,
                      List<Requirement> materials, GunType gunType, AmmoType ammoType) {
        this.recipeId = recipeId;
        this.benchName = "block.taczport." + recipeId;
        this.benchFallback = benchFallback;
        this.title = title;
        this.resultName = resultName;
        this.resultCount = resultCount;
        this.materials = materials;
        this.gunType = gunType;
        this.ammoType = ammoType;
        this.defaultRecipe = new Recipe(materials, resultCount, ammoType == null ? 1 : ammoType.stackSize);
    }

    public static WorkbenchCrafting forBench(String key) {
        return switch (key) {
            case "block.taczport.attachment_workbench" -> EXP3;
            case "block.taczport.ammo_workbench" -> AMMO_556;
            case "block.taczport.gun_smith_table" -> M4A1;
            default -> null;
        };
    }

    public GlockState craftGun() {
        return gunType.craftItem();
    }

    static WorkbenchCrafting forPackResult(String kind, String id) {
        var stock = kind.equals("attachment") ? PACK_STOCK_RECIPES.get(id) : null;
        if (stock != null) {
            return stock;
        }
        if (kind.equals("attachment") && PACK_PHYSICAL_RECIPES.containsKey(id)) {
            return PACK_PHYSICAL_RECIPES.get(id);
        }
        if (kind.equals("attachment") && GunPackCatalog.KAR98_SCOPE_ID.equals(id)) {
            return KAR98_SCOPE;
        }
        if (kind.equals("attachment") && GunPackCatalog.CONTENDER_ID.equals(id)) {
            return CONTENDER_SCOPE;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_552_ID.equals(id)) {
            return SIGHT_552;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_T1_ID.equals(id)) {
            return SIGHT_T1;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_T2_ID.equals(id)) {
            return SIGHT_T2;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_1P87_ID.equals(id)) {
            return SIGHT_1P87;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_COYOTE_ID.equals(id)) {
            return SIGHT_COYOTE;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_OKP7_ID.equals(id)) {
            return SIGHT_OKP7;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_SRS_02_ID.equals(id)) {
            return SIGHT_SRS_02;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_APM4S_ID.equals(id)) {
            return SIGHT_APM4S;
        }
        if (kind.equals("attachment") && GunPackCatalog.SIGHT_UH1_ID.equals(id)) {
            return SIGHT_UH1;
        }
        if (kind.equals("attachment") && GunPackCatalog.ACOG_TA31_ID.equals(id)) {
            return ACOG_TA31;
        }
        if (kind.equals("attachment") && GunPackCatalog.ELCAN_ID.equals(id)) {
            return ELCAN;
        }
        if (kind.equals("attachment") && GunPackCatalog.HAMR_ID.equals(id)) {
            return HAMR;
        }
        if (kind.equals("attachment") && GunPackCatalog.LPVO_ID.equals(id)) {
            return LPVO;
        }
        if (kind.equals("attachment") && GunPackCatalog.VUDU_ID.equals(id)) {
            return VUDU;
        }
        if (kind.equals("attachment") && GunPackCatalog.AMG_10_ID.equals(id)) {
            return AMG_10;
        }
        if (kind.equals("attachment") && GunPackCatalog.XM157_ID.equals(id)) {
            return XM157;
        }
        if (kind.equals("attachment") && GunPackCatalog.REAP_IR_ID.equals(id)) {
            return REAP_IR;
        }
        if (kind.equals("attachment") && GunPackCatalog.C79_ID.equals(id)) {
            return C79;
        }
        if (kind.equals("attachment") && GunPackCatalog.QMK152_ID.equals(id)) {
            return QMK152;
        }
        if (kind.equals("attachment") && GunPackCatalog.SCOUT_ID.equals(id)) {
            return SCOUT;
        }
        if (kind.equals("attachment") && GunPackCatalog.MK5HD_ID.equals(id)) {
            return MK5HD;
        }
        if (kind.equals("attachment") && GunPackCatalog.XL50_ID.equals(id)) {
            return XL50;
        }
        if (kind.equals("attachment") && GunPackCatalog.MK4ERT_ID.equals(id)) {
            return MK4ERT;
        }
        if (kind.equals("attachment") && GunPackCatalog.RETRO_2X_ID.equals(id)) {
            return RETRO_2X;
        }
        if (kind.equals("attachment") && GunPackCatalog.M1866_SCOPE_ID.equals(id)) {
            return M1866_SCOPE;
        }
        if (kind.equals("attachment") && GunPackCatalog.SPRINGFIELD_SCOPE_ID.equals(id)) {
            return SPRINGFIELD_SCOPE;
        }
        for (var entry : values()) {
            if (kind.equals("attachment") && GunPackCatalog.isPistolSight(id) && id.equals(entry.packScopeId())) {
                return entry;
            }
            if (kind.equals("attachment") && entry.magazinePart() != null && entry.magazinePart().id.equals(id)) {
                return entry;
            }
            if (kind.equals("gun") && entry.gunType != null && entry.gunType.packId.equals(id)
                    || kind.equals("ammo") && entry.ammoType != null && entry.ammoType.packId.equals(id)) {
                return entry;
            }
        }
        return null;
    }

    public ExtendedMagazine.Part magazinePart() {
        return switch (this) {
            case EXTENDED_MAG_1 -> ExtendedMagazine.Part.LEVEL_1;
            case EXTENDED_MAG_2 -> ExtendedMagazine.Part.LEVEL_2;
            case EXTENDED_MAG_3 -> ExtendedMagazine.Part.LEVEL_3;
            case LIGHT_EXTENDED_MAG_1 -> ExtendedMagazine.Part.LIGHT_LEVEL_1;
            case LIGHT_EXTENDED_MAG_2 -> ExtendedMagazine.Part.LIGHT_LEVEL_2;
            case LIGHT_EXTENDED_MAG_3 -> ExtendedMagazine.Part.LIGHT_LEVEL_3;
            case SNIPER_EXTENDED_MAG_1 -> ExtendedMagazine.Part.SNIPER_LEVEL_1;
            case SNIPER_EXTENDED_MAG_2 -> ExtendedMagazine.Part.SNIPER_LEVEL_2;
            case SNIPER_EXTENDED_MAG_3 -> ExtendedMagazine.Part.SNIPER_LEVEL_3;
            case SHOTGUN_EXTENDED_MAG_1 -> ExtendedMagazine.Part.SHOTGUN_LEVEL_1;
            case SHOTGUN_EXTENDED_MAG_2 -> ExtendedMagazine.Part.SHOTGUN_LEVEL_2;
            case SHOTGUN_EXTENDED_MAG_3 -> ExtendedMagazine.Part.SHOTGUN_LEVEL_3;
            default -> null;
        };
    }

    public Recipe defaultRecipe() {
        return defaultRecipe;
    }

    public String packScopeId() {
        return switch (this) {
            case KAR98_SCOPE -> GunPackCatalog.KAR98_SCOPE_ID;
            case CONTENDER_SCOPE -> GunPackCatalog.CONTENDER_ID;
            case SIGHT_552 -> GunPackCatalog.SIGHT_552_ID;
            case SIGHT_T1 -> GunPackCatalog.SIGHT_T1_ID;
            case SIGHT_T2 -> GunPackCatalog.SIGHT_T2_ID;
            case SIGHT_1P87 -> GunPackCatalog.SIGHT_1P87_ID;
            case SIGHT_COYOTE -> GunPackCatalog.SIGHT_COYOTE_ID;
            case SIGHT_OKP7 -> GunPackCatalog.SIGHT_OKP7_ID;
            case SIGHT_SRS_02 -> GunPackCatalog.SIGHT_SRS_02_ID;
            case SIGHT_APM4S -> GunPackCatalog.SIGHT_APM4S_ID;
            case SIGHT_UH1 -> GunPackCatalog.SIGHT_UH1_ID;
            case ACOG_TA31 -> GunPackCatalog.ACOG_TA31_ID;
            case ELCAN -> GunPackCatalog.ELCAN_ID;
            case HAMR -> GunPackCatalog.HAMR_ID;
            case LPVO -> GunPackCatalog.LPVO_ID;
            case VUDU -> GunPackCatalog.VUDU_ID;
            case AMG_10 -> GunPackCatalog.AMG_10_ID;
            case XM157 -> GunPackCatalog.XM157_ID;
            case REAP_IR -> GunPackCatalog.REAP_IR_ID;
            case C79 -> GunPackCatalog.C79_ID;
            case QMK152 -> GunPackCatalog.QMK152_ID;
            case MK4ERT -> GunPackCatalog.MK4ERT_ID;
            case MK5HD -> GunPackCatalog.MK5HD_ID;
            case XL50 -> GunPackCatalog.XL50_ID;
            case SCOUT -> GunPackCatalog.SCOUT_ID;
            case RETRO_2X -> GunPackCatalog.RETRO_2X_ID;
            case M1866_SCOPE -> GunPackCatalog.M1866_SCOPE_ID;
            case SPRINGFIELD_SCOPE -> GunPackCatalog.SPRINGFIELD_SCOPE_ID;
            case SIGHT_RMR -> GunPackCatalog.SIGHT_RMR_ID;
            case SIGHT_SRO -> GunPackCatalog.SIGHT_SRO_ID;
            case SIGHT_ACRO_PISTOL -> GunPackCatalog.SIGHT_ACRO_PISTOL_ID;
            case SIGHT_DELTAPOINT_PISTOL -> GunPackCatalog.SIGHT_DELTAPOINT_PISTOL_ID;
            case SIGHT_FASTFIRE_PISTOL -> GunPackCatalog.SIGHT_FASTFIRE_PISTOL_ID;
            case SIGHT_PK06_PISTOL -> GunPackCatalog.SIGHT_PK06_PISTOL_ID;
            case SIGHT_INFITAC_FMP13 -> GunPackCatalog.SIGHT_INFITAC_FMP13_ID;
            default -> null;
        };
    }

    public RifleStock stockPart() {
        return switch (this) {
            case M4A1_STOCK -> RifleStock.M4SS;
            case HK416D_STOCK -> RifleStock.HK_SLIM_LINE;
            case MILITECH_B5 -> RifleStock.MILITECH_B5;
            case HEAVY_CTR -> RifleStock.HEAVY_CTR;
            case AK12_STOCK -> RifleStock.AK12_STOCK;
            case CARBON_BONE_C5 -> RifleStock.CARBON_BONE_C5;
            case MOE -> RifleStock.MOE;
            case RIPSTOCK -> RifleStock.RIPSTOCK;
            case SBA3 -> RifleStock.SBA3;
            case TACTICAL_AR -> RifleStock.TACTICAL_AR;
            case HEAVY_SPAS_12 -> RifleStock.HEAVY_SPAS_12;
            case TACTICAL_SPAS_12 -> RifleStock.TACTICAL_SPAS_12;
            default -> null;
        };
    }

    public Foregrip gripPart() {
        return switch (this) {
            case GRIP_MILITARY -> Foregrip.MILITARY;
            case GRIP_RANGER -> Foregrip.RANGER;
            case GRIP_TALON -> Foregrip.TALON;
            case GRIP_OSOVETS_BLACK -> Foregrip.OSOVETS_BLACK;
            case GRIP_RK0 -> Foregrip.RK0;
            case GRIP_RK1_B25U -> Foregrip.RK1_B25U;
            case GRIP_RK6 -> Foregrip.RK6;
            case GRIP_TD -> Foregrip.TD;
            case GRIP_COBRA -> Foregrip.COBRA;
            case GRIP_MAGPUL_AFG -> Foregrip.MAGPUL_AFG;
            case GRIP_MAGPUL_AFG_2 -> Foregrip.MAGPUL_AFG_2;
            case GRIP_SE_5 -> Foregrip.SE_5;
            case GRIP_TROY -> Foregrip.TROY;
            default -> null;
        };
    }

    public MuzzleAttachment muzzlePart() {
        return switch (this) {
            case SHOTGUN_MASTIFF -> MuzzleAttachment.MASTIFF;
            case SHOTGUN_CHOKE -> MuzzleAttachment.CHOKE;
            case SHOTGUN_SILENCER -> MuzzleAttachment.SILENCER;
            case MIRAGE -> MuzzleAttachment.MIRAGE;
            case PTILOPSIS -> MuzzleAttachment.PTILOPSIS;
            case WRAITH -> MuzzleAttachment.WRAITH;
            case PIONEER -> MuzzleAttachment.PIONEER;
            case CTHULHU -> MuzzleAttachment.CTHULHU;
            case CYCLONE_D2 -> MuzzleAttachment.CYCLONE_D2;
            case T_REX -> MuzzleAttachment.T_REX;
            case TRIDENT -> MuzzleAttachment.TRIDENT;
            case PHANTOM_S1 -> MuzzleAttachment.PHANTOM_S1;
            case URSUS -> MuzzleAttachment.URSUS;
            case KNIGHT_QD -> MuzzleAttachment.KNIGHT_QD;
            case SOCOM_RC1 -> MuzzleAttachment.SOCOM_RC1;
            case VULTURE -> MuzzleAttachment.VULTURE;
            case TIMELESS50_BRAKE -> MuzzleAttachment.TIMELESS50_BRAKE;
            case BAYONET_6H3 -> MuzzleAttachment.BAYONET_6H3;
            case BAYONET_M9 -> MuzzleAttachment.BAYONET_M9;
            case GOLDEN_LONG_BARREL -> MuzzleAttachment.GOLDEN_LONG_BARREL;
            default -> null;
        };
    }

    public LaserAttachment laserPart() {
        return switch (this) {
            case LASER_COMPACT -> LaserAttachment.COMPACT;
            case LASER_NIGHTSTICK -> LaserAttachment.NIGHTSTICK;
            case LASER_LOPRO -> LaserAttachment.LOPRO;
            case LASER_NGAL -> LaserAttachment.NGAL;
            case LASER_PEQ6 -> LaserAttachment.PEQ6;
            default -> null;
        };
    }

    public AmmoModifier ammoModifier() {
        return switch (this) {
            case AMMO_MOD_FMJ -> AmmoModifier.FMJ;
            case AMMO_MOD_HP -> AmmoModifier.HP;
            case AMMO_MOD_I -> AmmoModifier.I;
            case AMMO_MOD_HE -> AmmoModifier.HE;
            case AMMO_MOD_SLUG -> AmmoModifier.SLUG;
            case AMMO_MOD_OVERPRESSURE_RECOIL -> AmmoModifier.OVERPRESSURE_RECOIL;
            default -> null;
        };
    }

    String physicalPartId() {
        var modifier = ammoModifier();
        if (modifier != null) {
            return modifier.id;
        }
        var laser = laserPart();
        if (laser != null) {
            return laser.id;
        }
        var grip = gripPart();
        if (grip != null) {
            return grip.id;
        }
        var muzzle = muzzlePart();
        return muzzle == null ? null : muzzle.id;
    }

    boolean requiresPackRecipe() {
        return magazinePart() != null || packScopeId() != null || physicalPartId() != null
                || (stockPart() != null && this != M4A1_STOCK && this != HK416D_STOCK);
    }

    WorkbenchCrafting nextRecipe(Predicate<GunType> available) {
        return switch (this) {
            case M4A1 -> GLOCK_17;
            case GLOCK_17 -> DEAGLE;
            case DEAGLE -> available.test(GunType.HK416D) ? HK416D : HK416D.nextRecipe(available);
            case HK416D -> available.test(GunType.B93R) ? B93R : M4A1;
            case B93R -> M4A1;
            case AMMO_556 -> AMMO_9MM;
            case AMMO_9MM -> AMMO_50AE;
            case AMMO_50AE -> AMMO_556;
            case EXP3 -> M4A1_STOCK;
            case M4A1_STOCK -> HK416D_STOCK;
            case HK416D_STOCK -> EXP3;
            case EXTENDED_MAG_1, EXTENDED_MAG_2, EXTENDED_MAG_3,
                    LIGHT_EXTENDED_MAG_1, LIGHT_EXTENDED_MAG_2, LIGHT_EXTENDED_MAG_3,
                    SNIPER_EXTENDED_MAG_1, SNIPER_EXTENDED_MAG_2, SNIPER_EXTENDED_MAG_3,
                    SHOTGUN_EXTENDED_MAG_1, SHOTGUN_EXTENDED_MAG_2, SHOTGUN_EXTENDED_MAG_3,
                    KAR98_SCOPE, CONTENDER_SCOPE, SIGHT_552, SIGHT_T2, SCOUT, SIGHT_1P87, SIGHT_COYOTE,
                    SIGHT_OKP7, SIGHT_SRS_02, SIGHT_APM4S, SIGHT_UH1, ACOG_TA31, ELCAN, HAMR, LPVO, VUDU, AMG_10, XM157, REAP_IR, C79, QMK152, MK4ERT, MK5HD, XL50, RETRO_2X,
                    M1866_SCOPE, SPRINGFIELD_SCOPE, SIGHT_RMR, SIGHT_SRO, SIGHT_ACRO_PISTOL, SIGHT_DELTAPOINT_PISTOL,
                    SIGHT_FASTFIRE_PISTOL, SIGHT_PK06_PISTOL, SIGHT_INFITAC_FMP13, SIGHT_T1, MILITECH_B5, HEAVY_CTR,
                    AK12_STOCK, CARBON_BONE_C5, MOE, RIPSTOCK, SBA3, TACTICAL_AR, HEAVY_SPAS_12, TACTICAL_SPAS_12,
                    GRIP_MILITARY, GRIP_RANGER, GRIP_TALON,
                    GRIP_OSOVETS_BLACK, GRIP_RK0, GRIP_RK1_B25U, GRIP_RK6, GRIP_TD,
                    GRIP_COBRA, GRIP_MAGPUL_AFG, GRIP_MAGPUL_AFG_2, GRIP_SE_5, GRIP_TROY,
                    SHOTGUN_MASTIFF, SHOTGUN_CHOKE, SHOTGUN_SILENCER, MIRAGE, PTILOPSIS, WRAITH,
                    PIONEER, CTHULHU, CYCLONE_D2, T_REX, TRIDENT, PHANTOM_S1, URSUS, KNIGHT_QD, SOCOM_RC1,
                    VULTURE, TIMELESS50_BRAKE, BAYONET_6H3, BAYONET_M9, GOLDEN_LONG_BARREL,
                    LASER_COMPACT, LASER_NIGHTSTICK, LASER_LOPRO, LASER_NGAL, LASER_PEQ6,
                    AMMO_MOD_FMJ, AMMO_MOD_HP, AMMO_MOD_I, AMMO_MOD_HE, AMMO_MOD_SLUG, AMMO_MOD_OVERPRESSURE_RECOIL -> EXP3;
        };
    }

    public String feedback(Status status) {
        return feedback(status, resultCount);
    }

    public String feedback(Status status, int count) {
        return feedback(status, resultName, count);
    }

    public static String feedback(Status status, String resultName, int count) {
        return switch (status) {
            case READY -> resultName + " ×" + count + " 제작 완료";
            case MISSING_MATERIALS -> "제작에 필요한 재료가 부족합니다.";
            case NO_SPACE -> "제작 결과를 받을 인벤토리 공간이 부족합니다.";
        };
    }

    public enum Material {
        IRON("minecraft:iron_ingot"),
        LEATHER("minecraft:leather"),
        GOLD("minecraft:gold_ingot"),
        REDSTONE("minecraft:redstone"),
        GLASS("minecraft:glass"),
        COPPER("minecraft:copper_ingot"),
        GUNPOWDER("minecraft:gunpowder"),
        LAPIS("minecraft:lapis_lazuli"),
        LOG("minecraft:oak_log"),
        PLANK("minecraft:oak_planks"),
        STICK("minecraft:stick"),
        DIAMOND("minecraft:diamond"),
        BLAZE_ROD("minecraft:blaze_rod"),
        QUARTZ("minecraft:quartz"),
        NETHERITE("minecraft:netherite_ingot"),
        IRON_NUGGET("minecraft:iron_nugget"),
        AMETHYST("minecraft:amethyst_shard"),
        OBSERVER("minecraft:observer"),
        ENDER_EYE("minecraft:ender_eye"),
        GLOWSTONE_DUST("minecraft:glowstone_dust"),
        SHROOMLIGHT("minecraft:shroomlight"),
        WOOL("minecraft:white_wool"),
        CRYING_OBSIDIAN("minecraft:crying_obsidian"),
        FIRE_CHARGE("minecraft:fire_charge"),
        END_CRYSTAL("minecraft:end_crystal"),
        COPPER_BLOCK("minecraft:copper_block"),
        BLAZE_POWDER("minecraft:blaze_powder");

        private final String item;

        Material(String item) {
            this.item = item;
        }

        public String item() {
            return item;
        }

        public static Material of(String item) {
            return switch (item) {
                case "minecraft:iron_ingot" -> IRON;
                case "minecraft:iron_nugget" -> IRON_NUGGET;
                case "minecraft:amethyst_shard" -> AMETHYST;
                case "minecraft:observer" -> OBSERVER;
                case "minecraft:ender_eye" -> ENDER_EYE;
                case "minecraft:leather" -> LEATHER;
                case "minecraft:gold_ingot" -> GOLD;
                case "minecraft:netherite_ingot" -> NETHERITE;
                case "minecraft:redstone" -> REDSTONE;
                case "minecraft:glowstone_dust" -> GLOWSTONE_DUST;
                case "minecraft:shroomlight" -> SHROOMLIGHT;
                case "minecraft:crying_obsidian" -> CRYING_OBSIDIAN;
                case "minecraft:fire_charge" -> FIRE_CHARGE;
                case "minecraft:end_crystal" -> END_CRYSTAL;
                case "minecraft:copper_block" -> COPPER_BLOCK;
                case "minecraft:blaze_powder" -> BLAZE_POWDER;
                case "minecraft:copper_ingot" -> COPPER;
                case "minecraft:gunpowder" -> GUNPOWDER;
                case "minecraft:lapis_lazuli" -> LAPIS;
                case "minecraft:diamond" -> DIAMOND;
                case "minecraft:stick" -> STICK;
                case "minecraft:blaze_rod" -> BLAZE_ROD;
                case "minecraft:quartz" -> QUARTZ;
                case "minecraft:glass", "minecraft:tinted_glass" -> GLASS;
                default -> item.startsWith("minecraft:") && item.endsWith("_stained_glass") ? GLASS : null;
            };
        }
    }

    public record Requirement(Material material, int count) {
    }

    public record Stack(Material material, int count, boolean matchesOutput) {
    }

    public enum Status { READY, MISSING_MATERIALS, NO_SPACE }

    public record Plan(Status status, int[] take, int[] put, int[] available) {
        public int available(Material material) {
            return available[material.ordinal()];
        }
    }

    public Plan plan(List<Stack> storage) {
        return defaultRecipe.plan(storage);
    }

    public record Recipe(List<Requirement> materials, int resultCount, int resultStackLimit, String defaultScope,
                         String defaultStock) {
        public Recipe(List<Requirement> materials, int resultCount, int resultStackLimit) {
            this(materials, resultCount, resultStackLimit, null, null);
        }

        public Recipe {
            materials = List.copyOf(materials);
        }

        public Plan plan(List<Stack> storage) {
            return WorkbenchCrafting.plan(storage, materials, resultCount, resultStackLimit);
        }

        public int previewCount() {
            return Math.min(resultCount, resultStackLimit);
        }

        public List<Requirement> extraMaterials() {
            return materials.subList(Math.min(RESULT_SLOT, materials.size()), materials.size());
        }
    }

    private static Plan plan(List<Stack> storage, List<Requirement> materials, int resultCount, int resultStackLimit) {
        int[] remaining = new int[Material.values().length];
        int[] available = new int[remaining.length];
        for (Requirement requirement : materials) {
            remaining[requirement.material().ordinal()] = requirement.count();
        }
        int[] take = new int[storage.size()];
        for (int slot = 0; slot < storage.size(); slot++) {
            Stack stack = storage.get(slot);
            if (stack.material() != null) {
                int kind = stack.material().ordinal();
                available[kind] += stack.count();
                take[slot] = Math.min(remaining[kind], stack.count());
                remaining[kind] -= take[slot];
            }
        }
        for (int count : remaining) {
            if (count > 0) {
                return failed(Status.MISSING_MATERIALS, storage.size(), available);
            }
        }
        int[] put = new int[storage.size()];
        int unplaced = resultCount;
        for (int slot = 0; slot < storage.size() && unplaced > 0; slot++) {
            Stack stack = storage.get(slot);
            int count = stack.count() - take[slot];
            if (stack.matchesOutput() && count > 0) {
                put[slot] = Math.min(Math.max(0, resultStackLimit - count), unplaced);
                unplaced -= put[slot];
            }
        }
        for (int slot = 0; slot < storage.size() && unplaced > 0; slot++) {
            if (storage.get(slot).count() == take[slot]) {
                put[slot] = Math.min(resultStackLimit, unplaced);
                unplaced -= put[slot];
            }
        }
        return unplaced == 0 ? new Plan(Status.READY, take, put, available)
                : failed(Status.NO_SPACE, storage.size(), available);
    }

    private static Plan failed(Status status, int size, int[] available) {
        return new Plan(status, new int[size], new int[size], available);
    }
}
