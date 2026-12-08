package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrassBright
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.VoidPurple

// ==================== Hero Parametric Visual Spec (All 30 Heroes) ====================

enum class HeroSilhouette {
    HEAVY_ARMOR,
    SISTER_ROBE,
    MECH_TENTACLES,
    SNIPER_CLOAK,
    GUARD_INFANTRY,
    PRIMARCH_WINGS
}

enum class HeroHeadgear {
    FULL_HELMET,
    HOOD,
    BIONIC_EYE,
    SILVER_HALO,
    CROWN,
    GAS_MASK,
    OFFICER_CAP
}

enum class HeroPortraitWeapon {
    CHAINSWORD,
    HEAVY_HAMMER,
    DUAL_BLADES,
    BOLTER,
    FLAMER,
    STAFF,
    SNIPER_RIFLE,
    POWER_HALBERD,
    CHAIN_HOOK,
    ORBITAL_CANNON,
    SHIELD_BLADE
}

data class HeroVisualSpec(
    val silhouette: HeroSilhouette,
    val headgear: HeroHeadgear,
    val weapon: HeroPortraitWeapon,
    val primaryColor: String,
    val secondaryColor: String,
    val glowColor: String,
    val poseAngle: Float
)

// ==================== 8-Slot x 7-Rarity x 4-Set Equipment System ====================

enum class EquipSlot(
    val displayName: String,
    val shortName: String,
    val mainStatLabel: String,
    val isLeftColumn: Boolean
) {
    HEAD("头部·战术冠盔", "头部", "生命 / 暴击", true),
    CHEST("胸部·陶钢胸甲", "胸部", "生命 / 护甲", true),
    HANDS("手部·动力臂铠", "手部", "攻击 / 攻速", true),
    LEGS("腿部·磁浮战靴", "腿部", "护甲 / 闪避", true),
    CLOAK("披风·星穹披风", "披风", "全抗 / 生命%", false),
    WEAPON("武器·神圣军械", "武器", "高额攻击 / 破甲", false),
    ARMOR("防具·虚空力场", "防具", "护盾值 / 减伤%", false),
    BANNER("旗帜·战团圣旗", "旗帜", "全队光环攻% / 初能", false)
}

enum class EquipRarity(
    val label: String,
    val shortLabel: String,
    val color: Color,
    val hex: String,
    val maxLevel: Int,
    val affixCount: Int,
    val baseMultiplier: Float,
    val dismantleStones: Long
) {
    WHITE("白·常见", "白", Color(0xFFCBD5E1), "#CBD5E1", 20, 0, 1.0f, 15L),
    GREEN("绿·精良", "绿", Color(0xFF22C55E), "#22C55E", 30, 1, 1.6f, 40L),
    BLUE("蓝·稀有", "蓝", Color(0xFF3B82F6), "#3B82F6", 40, 1, 2.5f, 95L),
    PURPLE("紫·史诗", "紫", Color(0xFFA855F7), "#A855F7", 60, 2, 4.2f, 240L),
    ORANGE("橙·传说", "橙", Color(0xFFF97316), "#F97316", 80, 2, 7.5f, 580L),
    RED("红·超凡", "红", Color(0xFFEF4444), "#EF4444", 100, 3, 13.0f, 1400L),
    PRISMATIC("炫彩·至臻", "炫彩", Color(0xFFFF66E5), "#FF66E5", 120, 4, 25.0f, 4500L)
}

enum class EquipSet(
    val displayName: String,
    val shortName: String,
    val themeColor: Color,
    val accentHex: String,
    val bonus2Desc: String,
    val bonus4Desc: String,
    val bonus6Desc: String,
    val bonus8Desc: String
) {
    IRON_SANCTUARY(
        displayName = "铁卫圣铸套",
        shortName = "铁卫",
        themeColor = FrostCyan,
        accentHex = "#66E3FF",
        bonus2Desc = "2件：生命 +15%",
        bonus4Desc = "4件：护甲 +25%",
        bonus6Desc = "6件：每秒回复 3% 生命",
        bonus8Desc = "8件：开局全队获得 35% 最大生命护盾"
    ),
    BLOOD_CARNAGE(
        displayName = "血刃狂屠套",
        shortName = "血刃",
        themeColor = CrimsonBright,
        accentHex = "#EF4444",
        bonus2Desc = "2件：攻击 +15%",
        bonus4Desc = "4件：暴击 +20%",
        bonus6Desc = "6件：吸血 +18%",
        bonus8Desc = "8件：攻击附带目标最大生命 5% 真实伤害"
    ),
    MACHINE_OVERDRIVE(
        displayName = "机魂超载套",
        shortName = "机魂",
        themeColor = CrtGreen,
        accentHex = "#38FF7A",
        bonus2Desc = "2件：攻速 +15%",
        bonus4Desc = "4件：技能伤害 +35%",
        bonus6Desc = "6件：派驻舱室产速 +50%",
        bonus8Desc = "8件：开局能量 +80% 抢先放大招"
    ),
    CELESTIAL_PRISM(
        displayName = "苍穹至尊·炫彩套",
        shortName = "苍穹",
        themeColor = BrassBright,
        accentHex = "#FF66E5",
        bonus2Desc = "2件：全属性 +25%",
        bonus4Desc = "4件：暴伤 +60%",
        bonus6Desc = "6件：无视 35% 防御",
        bonus8Desc = "8件：全队最终伤害 +50% 且拾荒打捞收益翻倍"
    )
}

enum class AffixStat(val label: String, val isPercent: Boolean) {
    HP_PCT("生命", true),
    ATK_PCT("攻击", true),
    DEF_PCT("护甲", true),
    CRIT_RATE("暴击率", true),
    CRIT_DMG("暴击伤害", true),
    SPEED_PCT("攻速", true),
    ARMOR_PEN("破甲", true),
    DAMAGE_REDUCTION("减伤", true),
    LIFESTEAL("吸血", true),
    INIT_ENERGY("开局能量", false),
    PRISMATIC_FINAL_DMG("至臻终伤", true)
}

data class EquipAffix(
    val stat: AffixStat,
    val value: Float
) {
    fun formatText(): String = if (stat.isPercent) {
        "${stat.label} +${"%.1f".format(value)}%"
    } else {
        "${stat.label} +${value.toInt()}"
    }
}

data class EquipmentItem(
    val uid: String,
    val name: String,
    val slot: EquipSlot,
    val rarity: EquipRarity,
    val set: EquipSet? = null,
    val level: Int = 1,
    val affixes: List<EquipAffix> = emptyList(),
    val specialEffectLabel: String? = null,
    val equippedHeroId: String? = null,
    val locked: Boolean = false
)

data class EquipMainStats(
    val flatHp: Int = 0,
    val flatAtk: Int = 0,
    val flatDef: Int = 0,
    val critRatePct: Float = 0f,
    val speedPct: Float = 0f,
    val dodgePct: Float = 0f,
    val resistPct: Float = 0f,
    val hpPct: Float = 0f,
    val armorPenPct: Float = 0f,
    val shieldValue: Int = 0,
    val dmgReductionPct: Float = 0f,
    val teamAuraAtkPct: Float = 0f,
    val initEnergy: Float = 0f
)

data class HeroEquipBonuses(
    val flatHp: Int = 0,
    val flatAtk: Int = 0,
    val flatDef: Int = 0,
    val hpPct: Float = 0f,
    val atkPct: Float = 0f,
    val defPct: Float = 0f,
    val critRatePct: Float = 0f,
    val critDmgPct: Float = 0f,
    val speedPct: Float = 0f,
    val dodgePct: Float = 0f,
    val armorPenPct: Float = 0f,
    val dmgReductionPct: Float = 0f,
    val lifestealPct: Float = 0f,
    val skillDmgPct: Float = 0f,
    val finalDmgPct: Float = 0f,
    val shieldValue: Int = 0,
    val initEnergy: Float = 0f,
    val teamAuraAtkPct: Float = 0f,
    val regenPerSecPct: Float = 0f,
    val teamStartShieldPct: Float = 0f,
    val trueDmgMaxHpPct: Float = 0f,
    val cabinProdBonusPct: Float = 0f,
    val teamFinalDmgPct: Float = 0f,
    val doubleSalvageActive: Boolean = false,
    val setCounts: Map<EquipSet, Int> = emptyMap(),
    val equipPowerScore: Int = 0
)

data class EquipGachaRevealState(
    val items: List<EquipmentItem>,
    val bestItem: EquipmentItem
)

// ==================== Lilith Temptation Offer Scenario ====================

enum class TemptationTriggerType {
    STAGE_DEFEAT,
    HERO_STAR_UP,
    RESOURCE_SHORTAGE,
    ARMAMENT_PACK,
    GM_PREVIEW
}

enum class TemptationRewardKind {
    HERO_SHARDS_PACK,
    PURPLE_SET_PACK,
    ORANGE_SELECT_PACK,
    PRISMATIC_WEAPON_PACK,
    FORBIDDEN_PRISMATIC_DEAL,
    MANPOWER_PACK_6,
    MANPOWER_PACK_30,
    AUTO_FORGE_MONTHLY_68,
    WARP_PRIVILEGE_30,
    SWEEP_PACK_12,
    SHIP_PURCHASE,
    SKIN_PURCHASE
}
