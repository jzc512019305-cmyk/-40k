package com.example.game.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.VoidPurple

enum class GameTab(val title: String, val code: String) {
    BRIDGE("舰桥拾荒", "BRIDGE"),
    EXPEDITION("远征战团", "SQUAD"),
    SECTOR("星域争霸", "SECTOR"),
    SUPPLY("商敕补给", "SUPPLY")
}

enum class Faction(
    val displayName: String,
    val auraDesc: String,
    val badgeColor: Color
) {
    ASTAR_GUARD("艾斯塔铁卫", "2/3名同阵营：全队护甲 +22% / +45%", FrostCyan),
    COG_CONCLAVE("齿轮修会", "2/3名同阵营：全队攻速 +18% / +35%", CrtGreen),
    FLAME_OATH("烈焰誓约", "2/3名同阵营：开局初始能量 +35 / +65", FlameOrange)
}

enum class HeroRarity(val label: String, val color: Color) {
    SR("精锐·紫卡", VoidPurple),
    SSR("传奇·金卡", BrassGold),
    UR("神话·红卡", CrimsonBright)
}

enum class HeroRole(val label: String) {
    TANK("重装壁垒"),
    FIGHTER("破阵先锋"),
    ASSASSIN("裂隙主C"),
    SUPPORT("圣焰治愈"),
    TECH("机魂技师")
}

enum class CabinType(
    val displayName: String,
    val subtitle: String,
    val resourceLabel: String,
    val baseScrapCost: Long,
    val baseCeramiteCost: Long
) {
    TRACTOR_ARRAY("牵引钩阵列", "提升手动与机仆打捞速率", "废铁/秒 +打捞收益", 120, 0),
    STARCH_BAY("合成淀粉舱", "维系下层甲板船员士气与人口", "士气上限 +全舱效率", 160, 20),
    MACHINE_FORGE("机魂熔炉", "精炼回收废铁为军规陶钢", "陶钢/秒", 240, 35),
    PROMETHIUM_REFINERY("普罗米精炼厂", "提纯星舰高能燃料驱动远征", "燃料/秒", 320, 50),
    GEAR_FOUNDRY("装备锻造炉", "消耗材料锻造远征军橙装", "可锻造橙装", 450, 90),
    BRIDGE_SANCTUM("舰桥圣坛", "主城核心等级，解锁舱室上限", "全局上限 & 战力", 600, 120)
}

enum class VectorPortraitStyle {
    VERA_SISTER,
    OMEGA_SAGE
}

data class HeroSkill(
    val slot: Int,
    val name: String,
    val description: String,
    val unlockStar: Int = 1
)

data class HeroTemplate(
    val id: String,
    val name: String,
    val title: String,
    val faction: Faction,
    val rarity: HeroRarity,
    val role: HeroRole,
    val quote: String,
    val baseAtk: Int,
    val baseHp: Int,
    val baseDef: Int,
    val baseSpeed: Float,
    val preferredCabin: CabinType,
    val cabinBonusPerStarPct: Int,
    val weaponName: String,
    val skills: List<HeroSkill>,
    @DrawableRes val portraitDrawableRes: Int? = null,
    val vectorPortraitStyle: VectorPortraitStyle? = null,
    val hasHookMechanic: Boolean = false
)

data class HeroInstance(
    val id: String,
    val owned: Boolean = false,
    val star: Int = 1,
    val shards: Int = 0,
    val weaponLevel: Int = 0,
    val equippedOrangeGear: Int = 0,
    val customPortraitUri: String? = null
) {
    val maxGearSlots: Int
        get() = when {
            star >= 8 -> 4
            star >= 5 -> 3
            star >= 3 -> 2
            else -> 1
        }

    val weaponUnlocked: Boolean get() = star >= 6
    val fourthSkillUnlocked: Boolean get() = star >= 3
    val chipSlotsUnlocked: Int
        get() = when {
            star >= 8 -> 4
            star >= 6 -> 3
            star >= 3 -> 2
            else -> 1
        }
}

data class CabinState(
    val type: CabinType,
    val level: Int = 1,
    val assignedHeroId: String? = null
)

data class SectorNode(
    val id: String,
    val name: String,
    val level: Int,
    val score: Int,
    val maxGarrison: Int,
    val currentGarrison: Int,
    val captured: Boolean,
    val isCoreCitadel: Boolean,
    val normX: Float,
    val normY: Float,
    val connectedIds: List<String>
)

data class FlashOfferPopup(
    val id: String,
    val title: String,
    val subtitle: String,
    val triggerReason: String,
    val heroId: String,
    val shardsReward: Int,
    val crystalsReward: Int,
    val priceRmb: Int,
    val expiresAtMs: Long
)

data class GachaPullItem(
    val heroId: String,
    val rarity: HeroRarity,
    val isNew: Boolean,
    val shardsGranted: Int
)

data class GachaRevealState(
    val items: List<GachaPullItem>,
    val featuredHeroId: String,
    val hasMythicOrLegend: Boolean
)

data class OfflineReport(
    val elapsedSeconds: Long,
    val scrapEarned: Long,
    val ceramiteEarned: Long,
    val fuelEarned: Long
)

data class GameState(
    val scrap: Long = 650,
    val ceramite: Long = 140,
    val fuel: Long = 90,
    val voidCrystals: Long = 1980,
    val forgedOrangeGear: Int = 2,
    val morale: Int = 88,
    val heroes: Map<String, HeroInstance> = emptyMap(),
    val cabins: Map<CabinType, CabinState> = emptyMap(),
    val squadSlots: List<String?> = listOf("gore", "vera", "omega", null, null),
    val campaignStage: Int = 1,
    val fleetDurability: Int = 2000,
    val sectorNodes: List<SectorNode> = emptyList(),
    val allianceAidClaimed: Boolean = false,
    val allianceLootCount: Int = 3,
    val primeTimeSiegeActive: Boolean = true,
    val autoServitorOwned: Boolean = false,
    val autoServitorRentUntilMs: Long = 0L,
    val firstChargeBought: Boolean = false,
    val goldenAquilaSkinOwned: Boolean = false,
    val totalSimulatedSpendRmb: Int = 0,
    val gachaPityCount: Int = 0,
    val serverDay: Int = 1,
    val battlePassClaimedStages: Set<Int> = emptySet(),
    val firstStarUpTriggered: Boolean = false,
    val activePopup: FlashOfferPopup? = null,
    val purchasedOfferIds: Set<String> = emptySet(),
    val lastSavedMs: Long = System.currentTimeMillis(),
    val nowMs: Long = System.currentTimeMillis()
) {
    val isAutoServitorActive: Boolean
        get() = autoServitorOwned || autoServitorRentUntilMs > nowMs

    val servitorRentRemainingSec: Long
        get() = ((autoServitorRentUntilMs - nowMs).coerceAtLeast(0L)) / 1000L

    val vipLevel: Int
        get() = when {
            totalSimulatedSpendRmb >= 1000 -> 6
            totalSimulatedSpendRmb >= 500 -> 5
            totalSimulatedSpendRmb >= 200 -> 4
            totalSimulatedSpendRmb >= 98 -> 3
            totalSimulatedSpendRmb >= 18 -> 2
            totalSimulatedSpendRmb >= 6 -> 1
            else -> 0
        }

    val isFleetDebuffed: Boolean
        get() = fleetDurability < 1500
}
