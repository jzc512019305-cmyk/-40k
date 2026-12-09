package com.example.game.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.OrkGreen
import com.example.ui.theme.Parchment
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
    FLAME_OATH("烈焰誓约", "2/3名同阵营：开局初始能量 +35 / +65", FlameOrange),
    IMPERIAL_GUARD("凡人星防军", "2/3名同阵营：全队生命 +18% / +38%", Parchment),
    ROGUE_TRADERS("浪商私军", "2/3名同阵营：全队暴击 +15% / +30%", BrassBright)
}

enum class HeroRarity(
    val label: String,
    val shortLabel: String,
    val color: Color,
    val initialStar: Int,
    val synthShards: Int,
    val dupShards: Int,
    val smeltEssence: Int,
    val universalCost: Int?
) {
    GREEN("常见·绿卡", "绿", Color(0xFF4ADE80), 1, 5, 5, 2, null),
    BLUE("稀有·蓝卡", "蓝", Color(0xFF38BDF8), 2, 10, 10, 6, 15),
    PURPLE("史诗·紫卡", "紫", VoidPurple, 3, 20, 15, 20, 50),
    GOLD("传说·金卡", "金", BrassGold, 3, 30, 25, 60, 180),
    RED("超凡·红卡", "红", CrimsonBright, 4, 50, 40, 120, 500)
}

enum class HeroRole(val label: String) {
    TANK("前排壁垒"),
    FIGHTER("破阵先锋"),
    ASSASSIN("突袭斩杀"),
    RANGED("火力射手"),
    SUPPORT("圣焰治愈"),
    TECH("机魂辅助")
}

enum class CabinType(
    val displayName: String,
    val subtitle: String,
    val resourceLabel: String,
    val baseScrapCost: Long,
    val baseCeramiteCost: Long
) {
    TRACTOR_ARRAY("牵引钩阵列", "提升手动与机仆打捞速率", "废铁/秒 +打捞收益", 120, 0),
    STARCH_BAY("合成淀粉舱", "产出合成淀粉，提升兵力上限与恢复", "淀粉/秒 +兵力上限", 160, 20),
    MACHINE_FORGE("机魂熔炉", "精炼回收废铁为军规陶钢", "陶钢/秒", 240, 35),
    PROMETHIUM_REFINERY("普罗米精炼厂", "提纯星舰高能燃料驱动远征", "燃料/秒", 320, 50),
    GEAR_FOUNDRY("装备锻造炉", "消耗废铁与陶钢锻造8槽7品级军械", "8槽装备 & 强化石", 450, 90),
    BRIDGE_SANCTUM("舰桥圣坛", "主城核心等级，解锁舱室与兵力上限", "全局上限 & 兵力", 600, 120)
}

// --- Modular Pixel Unit Visual Configuration ---

enum class PixelBodyTemplate {
    HUMAN,
    ARMORED,
    DAEMON_SMALL,
    ORK,
    BUG,
    BOSS_GIANT
}

enum class PixelWeaponType {
    CHAINSWORD,
    BOLTER,
    FLAMER,
    STAFF,
    HOOK_CHAIN,
    GREAT_AXE,
    SCYTHE,
    THUNDER_HAMMER,
    LASER_CANNON,
    SHIELD_BLADE,
    CLAWS
}

data class PixelUnitConfig(
    val id: String,
    val body: PixelBodyTemplate,
    val weapon: PixelWeaponType,
    val primaryHex: String,
    val secondaryHex: String,
    val trimHex: String,
    val glowHex: String,
    val weaponHex: String,
    val hasBossAura: Boolean = false,
    val hasWings: Boolean = false,
    val hasHeavyCannon: Boolean = false
)

enum class HeroCombatArchetype {
    STANDARD_MELEE,
    STANDARD_RANGED,
    HOOK_TANK,       // 戈尔：开局铁链拖拽后排
    HEAL_ALL,        // 薇拉/塞拉菲娜/洛琳：群奶
    HEAL_SINGLE,     // 米娅/萨拉：单奶
    BURN_AOE,        // 焦炭/皮特/塞拉菲娜：火橙灼烧
    ENERGY_BOOST,    // 迪克/欧米茄：回能/光环
    EXECUTION_ASSASSIN, // 幽影/夜刃/瓦尔多：切后排/真伤斩杀
    LIFESTEAL_CARRY, // 蓝波：攻速吸血主C
    PERCENT_MELTA,   // 雷克斯：百分比破甲专杀大魔
    FROST_NUKE,      // 卡修斯：冰霜清屏
    ORBITAL_BEAM     // 考尔顿/欧米茄/特斯拉：激光/连锁电弧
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
    val pixelConfig: PixelUnitConfig,
    val visual: HeroVisualSpec,
    val combatArchetype: HeroCombatArchetype = HeroCombatArchetype.STANDARD_MELEE,
    @DrawableRes val portraitDrawableRes: Int? = null
)

data class HeroInstance(
    val id: String,
    val owned: Boolean = false,
    val star: Int = 1,
    val shards: Int = 0,
    val weaponLevel: Int = 0,
    val customPortraitUri: String? = null
) {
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

// --- 30 Enemies (6 Factions x 5 Tiers) ---

enum class EnemyFaction(
    val displayName: String,
    val shortName: String,
    val themeColor: Color,
    val traitSummary: String
) {
    BLOOD_FURY("猩红血怒", "血怒", Color(0xFFE03A44), "高攻吸血 / 狂暴斩杀"),
    PLAGUE_ROT("腐朽瘟疫", "瘟疫", Color(0xFF84CC16), "高血剧毒 / 减攻回血"),
    TZEENTCH_TRICK("万变诡计", "万变", Color(0xFF38BDF8), "护盾法伤 / 控场射线"),
    ECSTASY_NOISE("极乐靡音", "靡音", Color(0xFFE879F9), "极速闪避 / 暴击连击"),
    ORK_SCRAP("绿皮废铁帮", "绿皮", OrkGreen, "人海溅射 / 半血狂暴"),
    STAR_SWARM("噬星蝗潮", "虫潮", VoidPurple, "高攻突袭 / 腐蚀破甲")
}

enum class EnemyTier(val label: String, val powerMult: Float, val isBoss: Boolean = false) {
    MORTAL("凡人/炮灰", 0.78f),
    LESSER("次级/步兵", 1.00f),
    FALLEN_GUARD("堕落铁卫/精锐", 1.32f),
    GREATER("高阶/重型", 1.75f),
    BOSS_DAEMON("大魔/首领BOSS", 2.65f, isBoss = true)
}

data class EnemyTemplate(
    val id: String,
    val name: String,
    val faction: EnemyFaction,
    val tier: EnemyTier,
    val traitDesc: String,
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpeed: Float,
    val pixelConfig: PixelUnitConfig
)

// --- 8 Expedition Planets ---

enum class PlanetDropSpecialty(val label: String) {
    FORGE_MATS("装备锻造材料额外掉落"),
    STARCH_HP("船员淀粉 & 生命晶石加成"),
    ESSENCE_TICKET("商敕精粹 & 抽卡券碎片"),
    CRYSTAL_FUEL("虚空晶 & 高阶普罗米燃料"),
    DOUBLE_SCRAP_CERAMITE("2倍舰船废铁 & 陶钢掉落"),
    HERO_EXP_GENE("高额基因样本 & 英雄碎片"),
    DOUBLE_ESSENCE_CHAOS("双倍商敕精粹 & 四神大魔秘宝"),
    ALL_RESOURCES_MAX("全资源丰收 & 最高虚空晶奖池")
}

data class PlanetConfig(
    val id: String,
    val name: String,
    val subtitle: String,
    val factions: List<EnemyFaction>,
    val isMixedWarzone: Boolean,
    val specialty: PlanetDropSpecialty,
    val primaryHex: String,
    val secondaryHex: String,
    val ringHex: String,
    val difficultyMult: Float
)

// --- Bestiary 4-Tier Achievements ---

enum class BestiarySealTier(
    val killsRequired: Int,
    val label: String,
    val crystalReward: Long,
    val statBonusDesc: String
) {
    BRONZE(10, "铜牌", 60L, "全队攻击 +0.6%"),
    SILVER(50, "银牌", 140L, "全队生命 +0.8%"),
    GOLD(200, "金牌", 320L, "拾荒收益 +1.2%"),
    PRISMATIC(500, "炫彩圣印", 680L, "全队暴击 +0.5% & 全属性 +1.5%")
}

data class BestiaryGlobalBonus(
    val atkPct: Double,
    val hpPct: Double,
    val salvagePct: Double,
    val critPct: Double,
    val totalClaimedSeals: Int,
    val totalPossibleSeals: Int
)

data class CabinState(
    val type: CabinType,
    val level: Int = 1,
    val assignedHeroId: String? = null
)

// --- Inventory Chests & Planet 50/100/150/200 Milestones ---

enum class ChestType(
    val displayName: String,
    val shortName: String,
    val desc: String,
    val accentColor: Color,
    val targetEquipRarity: EquipRarity?
) {
    BLUE_EQUIP("蓝色装备箱", "蓝装箱", "开启必得 1 件【蓝·稀有】8槽装备 + 星铸强化石", Color(0xFF3B82F6), EquipRarity.BLUE),
    PURPLE_SET("紫色套装箱", "紫装箱", "开启必得 1 件【紫·史诗套装】装备 + 星铸强化石", Color(0xFFA855F7), EquipRarity.PURPLE),
    ORANGE_SET("橙色传说套装箱", "橙装箱", "开启必得 1 件【橙·传说套装】装备 + 大量强化石", Color(0xFFF97316), EquipRarity.ORANGE),
    RED_SET("红色超凡套装箱", "红装箱", "开启必得 1 件【红·超凡套装】神装 + 海量强化石", Color(0xFFEF4444), EquipRarity.RED),
    PRISMATIC_EQUIP("炫彩至臻装备箱", "炫彩箱", "开启必得 1 件【炫彩·苍穹至尊】神装（25x倍率）", Color(0xFFFF66E5), EquipRarity.PRISMATIC),
    PRISMATIC_WEAPON_SELECT("炫彩至臻武器自选箱", "炫彩武器箱", "开启必得 1 件满词缀【炫彩·至臻神兵武器】", Color(0xFFFFD700), EquipRarity.PRISMATIC),
    RESOURCE_SELECT("帝国自选资源箱", "资源箱", "开启立得海量废铁、陶钢、合成淀粉与虚空晶", CrtGreen, null)
}

data class ChestOpenResult(
    val chestType: ChestType,
    val countOpened: Int,
    val equipments: List<EquipmentItem>,
    val stonesGained: Long,
    val crystalsGained: Long,
    val scrapGained: Long,
    val ceramiteGained: Long,
    val starchGained: Long
)

enum class PlanetMilestoneTier(
    val stageRequired: Int,
    val headline: String,
    val rewardSummary: String,
    val accentColor: Color,
    val chestReward: ChestType,
    val chestCount: Int = 1,
    val extraChest: ChestType? = null,
    val recruitOrders: Int = 0,
    val crystals: Long = 0L,
    val stones: Long = 0L,
    val universalRarity: HeroRarity? = null,
    val universalCount: Int = 0
) {
    STAGE_10(10, "10关·蓝装启航", "蓝装箱×1 + 征兵令×1 + 100晶", Color(0xFF3B82F6), ChestType.BLUE_EQUIP, 1, null, 1, 100L),
    STAGE_25(25, "25关·史诗紫套", "紫套箱×1 + 紫万能×15 + 300晶", Color(0xFFA855F7), ChestType.PURPLE_SET, 1, null, 0, 300L, 0L, HeroRarity.PURPLE, 15),
    STAGE_50(50, "50关·传说橙套", "橙套箱×1 + 金万能×20 + 800晶 + 征兵令×3", Color(0xFFF97316), ChestType.ORANGE_SET, 1, null, 3, 800L, 0L, HeroRarity.GOLD, 20),
    STAGE_100(100, "100关·超凡红套", "红套箱×1 + 红万能×25 + 2000晶 + 3000强化石", Color(0xFFEF4444), ChestType.RED_SET, 1, null, 0, 2000L, 3000L, HeroRarity.RED, 25),
    STAGE_150(150, "150关·炫彩至臻", "炫彩箱×1 + 红万能×40 + 5000晶", Color(0xFFFF66E5), ChestType.PRISMATIC_EQUIP, 1, null, 0, 5000L, 0L, HeroRarity.RED, 40),
    STAGE_200(200, "200关·至臻神兵", "炫彩武器箱×1 + 炫彩箱×1 + 10000晶", BrassBright, ChestType.PRISMATIC_WEAPON_SELECT, 1, ChestType.PRISMATIC_EQUIP, 0, 10000L)
}

// --- Multi-Sector 5-Faction Dynamic SLG ---

enum class SlgFaction(
    val displayName: String,
    val shortName: String,
    val color: Color,
    val fillHex: String,
    val isPlayer: Boolean = false,
    val isNpc: Boolean = false
) {
    PLAYER_ALLIANCE("苍穹东境商盟", "我盟", Color(0xFF38BDF8), "#133B5C", isPlayer = true),
    RIVAL_GUILD_A("铁血齿轮财团", "铁血", Color(0xFFF97316), "#4A230D"),
    RIVAL_GUILD_B("暗影私掠舰队", "暗影", Color(0xFFA855F7), "#2F154A"),
    NPC_ORKS("绿皮掠夺舰队", "绿皮", Color(0xFF22C55E), "#133B1F", isNpc = true),
    NPC_CHAOS("混沌裂隙远征军", "混沌", Color(0xFFEF4444), "#4D1018", isNpc = true)
}

data class SectorNode(
    val id: String,
    val name: String,
    val sectorId: Int,
    val level: Int,
    val score: Int,
    val maxGarrison: Int,
    val currentGarrison: Int,
    val owner: SlgFaction,
    val isCoreCitadel: Boolean,
    val normX: Float,
    val normY: Float,
    val connectedIds: List<String>,
    val lastAttackedMs: Long = 0L
) {
    val captured: Boolean get() = owner == SlgFaction.PLAYER_ALLIANCE
}

data class SectorBattleLog(
    val id: String,
    val message: String,
    val isPlayerAlert: Boolean,
    val timestampMs: Long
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
    val expiresAtMs: Long,
    val triggerType: TemptationTriggerType = TemptationTriggerType.HERO_STAR_UP,
    val rewardKind: TemptationRewardKind = TemptationRewardKind.HERO_SHARDS_PACK,
    val rebateLabel: String = "限时 800% 返利",
    val stonesReward: Long = 1500L,
    val targetShipOrSkinId: String? = null
)

data class SweepResult(
    val planetName: String,
    val sweptStage: Int,
    val times: Int,
    val scrapGained: Long,
    val ceramiteGained: Long,
    val fuelGained: Long,
    val starchGained: Long,
    val crystalsGained: Long,
    val essenceGained: Long,
    val stonesGained: Long,
    val geneSamplesGained: Long,
    val totalEnemyKills: Int,
    val droppedEquipments: List<EquipmentItem>
)

data class WarpBlitzBanner(
    val active: Boolean = false,
    val currentStage: Int = 1,
    val stagesCleared: Int = 0,
    val stopReason: String? = null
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
    val starch: Long = 420,
    val voidCrystals: Long = 1980,
    val warrantEssence: Long = 80,
    val pullTickets: Int = 10,
    val equipPullTickets: Int = 5,
    val geneSamples: Long = 120,
    val starforgeStones: Long = 1800,
    val equipments: List<EquipmentItem> = emptyList(),
    val equipGachaPity: Int = 0,
    val customTemptressUri: String? = null,
    val customArtPaths: Map<String, String> = emptyMap(),
    // Turn 5: Custom Gemini API Key, Warp Sweep, 6 Ships + 4 Skins
    val customGeminiApiKey: String = "",
    val warpPrivilegeOwned: Boolean = false,
    val sweepTickets: Int = 6,
    val dailyCrystalSweepBought: Int = 0,
    val ownedShipIds: Set<String> = setOf("rust_raider"),
    val activeShipId: String = "rust_raider",
    val ownedSkinIds: Set<String> = emptySet(),
    val activeSkinId: String? = null,
    // Turn 7: Real Flagship Photo Display Preferences
    val shipDisplayPreferSkin: Boolean = true,
    val shipPhotoScale: Float = 1.0f,
    val shipBlackBlendEnabled: Boolean = true,
    // Manpower & Recruitment Loop
    val manpower: Int = 120,
    val permanentManpowerBonus: Int = 0,
    val manpowerRegenAccSec: Int = 0,
    val recruitmentOrders: Int = 2,
    val dailyScrapRecruitCount: Int = 0,
    val dailyCrystalRecruitCount: Int = 0,
    // Inventory Chests & Planet Milestones
    val chests: Map<ChestType, Int> = mapOf(
        ChestType.BLUE_EQUIP to 1,
        ChestType.RESOURCE_SELECT to 1
    ),
    val claimedPlanetMilestones: Set<String> = emptySet(),
    // Forge Auto-Mode (¥68 Monthly Card)
    val autoForgeMonthCardOwned: Boolean = false,
    val autoForgeEnabled: Boolean = false,
    val autoSmeltBelowRarity: EquipRarity = EquipRarity.BLUE,
    val morale: Int = 88,
    val universalShards: Map<HeroRarity, Int> = mapOf(
        HeroRarity.BLUE to 5,
        HeroRarity.PURPLE to 5,
        HeroRarity.GOLD to 0,
        HeroRarity.RED to 0
    ),
    val heroes: Map<String, HeroInstance> = emptyMap(),
    val cabins: Map<CabinType, CabinState> = emptyMap(),
    val squadSlots: List<String?> = listOf("gore", "buck", "vera", "omega", "cole"),
    val campaignStage: Int = 1,
    val selectedPlanetId: String = "p_ork_junk",
    val planetStages: Map<String, Int> = emptyMap(),
    val enemyKills: Map<String, Int> = emptyMap(),
    val claimedBestiaryRewards: Set<String> = emptySet(),
    val fleetDurability: Int = 2000,
    val sectorNodes: List<SectorNode> = emptyList(),
    val unlockedSectorMax: Int = 1,
    val selectedSector: Int = 1,
    val sectorLogs: List<SectorBattleLog> = emptyList(),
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
    val fleetBonuses: com.example.game.data.FleetBonuses
        get() = com.example.game.data.ShipsData.computeBonuses(
            activeShipId = activeShipId,
            ownedSkinIds = if (goldenAquilaSkinOwned) ownedSkinIds + "golden_aquila" else ownedSkinIds,
            activeSkinId = activeSkinId
        )

    val currentPlanetStage: Int
        get() = planetStages[selectedPlanetId] ?: 1

    val maxManpower: Int
        get() {
            val sanctumLvl = cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1
            val starchLvl = cabins[CabinType.STARCH_BAY]?.level ?: 1
            return 120 + (sanctumLvl - 1) * 12 + (starchLvl - 1) * 10 +
                permanentManpowerBonus + fleetBonuses.maxManpowerBonus
        }

    val manpowerRegenIntervalSec: Int
        get() {
            val sanctumLvl = cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1
            val starchLvl = cabins[CabinType.STARCH_BAY]?.level ?: 1
            val reduction = ((sanctumLvl - 1) + (starchLvl - 1)) / 2
            val baseInterval = (20 - reduction).coerceAtLeast(8)
            val speedFactor = 1.0 + fleetBonuses.manpowerRegenBonusPct / 100.0
            return (baseInterval / speedFactor).toInt().coerceAtLeast(4)
        }

    val maxFleetDurability: Int
        get() = 2000 + fleetBonuses.fleetDurabilityBonus

    val nextManpowerInSec: Int
        get() = (manpowerRegenIntervalSec - manpowerRegenAccSec).coerceAtLeast(1)

    val totalUnopenedChests: Int
        get() = chests.values.sum()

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

    val hasWarpPrivilege: Boolean
        get() = warpPrivilegeOwned || vipLevel >= 4

    val isFleetDebuffed: Boolean
        get() = fleetDurability < (maxFleetDurability * 0.75).toInt()
}
