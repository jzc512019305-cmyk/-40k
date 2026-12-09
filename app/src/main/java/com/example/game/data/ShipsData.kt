package com.example.game.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.VoidPurple

enum class ShipClass(
    val label: String,
    val beamCount: Int,
    val widthFraction: Float,
    val visualScaleMultiplier: Float
) {
    FRIGATE("护卫舰", 1, 0.78f, 0.78f),
    CRUISER("巡洋舰", 2, 0.84f, 0.89f),
    BATTLESHIP("黄金战列舰", 3, 0.90f, 1.00f)
}

data class ShipSpec(
    val id: String,
    val name: String,
    val shortName: String,
    val shipClass: ShipClass,
    val subtitle: String,
    val hullColor: Color,
    val trimColor: Color,
    val engineColor: Color,
    val scrapCost: Long? = null,
    val crystalCost: Long? = null,
    val priceRmb: Int? = null,
    val altUnlockDesc: String? = null,
    val requiresSectorScore: Int? = null,
    val requiresSector2: Boolean = false,
    val requiresTotalSpendRmb: Int? = null,
    // Gameplay bonuses (active when equipped as flagship)
    val salvageBonusPct: Double = 0.0,
    val relicRatePct: Double = 0.0,
    val salvageCritPct: Double = 0.0,
    val cabinProdPct: Double = 0.0,
    val offlineBonusPct: Double = 0.0,
    val foundryHighRarityPct: Double = 0.0,
    val salvageBonusStones: Boolean = false,
    val teamAtkPct: Double = 0.0,
    val teamHpDefPct: Double = 0.0,
    val maxManpowerBonus: Int = 0,
    val manpowerRegenBonusPct: Double = 0.0,
    val slgSiegeBonusPct: Double = 0.0,
    val fleetDurabilityBonus: Int = 0,
    val doubleSalvage: Boolean = false,
    val battleBarrageType: ShipBarrageType = ShipBarrageType.NONE,
    val perkSummary: String
)

enum class ShipBarrageType {
    NONE,
    CRUISER_BROADSIDE_10S,
    ORBITAL_MACRO_CANNON_8S
}

data class ShipSkinSpec(
    val id: String,
    val name: String,
    val priceRmb: Int,
    val unlockHint: String,
    val hullTint: Color,
    val trimTint: Color,
    val engineGlow: Color,
    val isPrismatic: Boolean = false,
    // Permanent global bonuses (stack simply by owning!)
    val salvageAndOrderPct: Double = 0.0,
    val foundryEfficiencyPct: Double = 0.0,
    val stoneDropPct: Double = 0.0,
    val teamCritDmgPct: Double = 0.0,
    val essenceYieldPct: Double = 0.0,
    val teamFinalDmgPct: Double = 0.0,
    val perkSummary: String
)

data class FleetBonuses(
    val activeShip: ShipSpec,
    val activeSkin: ShipSkinSpec?,
    val salvageMult: Double,
    val orderIncomeMult: Double,
    val relicRatePct: Double,
    val salvageCritPct: Double,
    val cabinProdPct: Double,
    val offlineBonusPct: Double,
    val foundryHighRarityPct: Double,
    val foundryEfficiencyPct: Double,
    val stoneDropMult: Double,
    val salvageBonusStones: Boolean,
    val teamAtkPct: Double,
    val teamHpDefPct: Double,
    val teamCritDmgPct: Double,
    val teamFinalDmgPct: Double,
    val essenceYieldMult: Double,
    val maxManpowerBonus: Int,
    val manpowerRegenBonusPct: Double,
    val slgSiegeBonusPct: Double,
    val fleetDurabilityBonus: Int,
    val beamCount: Int,
    val barrageType: ShipBarrageType
)

object ShipsData {

    val allShips: List<ShipSpec> = listOf(
        ShipSpec(
            id = "rust_raider",
            name = "锈铁掠夺者级·护卫舰",
            shortName = "锈铁掠夺者",
            shipClass = ShipClass.FRIGATE,
            subtitle = "初始浪商护卫舰 · 单管牵引钩",
            hullColor = Color(0xFF282E3A),
            trimColor = BrassGold,
            engineColor = FrostCyan,
            salvageBonusPct = 15.0,
            perkSummary = "免费初始 · 拾荒打捞 +15% · 1道牵引光束"
        ),
        ShipSpec(
            id = "swift_hound",
            name = "迅捷猎犬级·快攻护卫舰",
            shortName = "迅捷猎犬",
            shipClass = ShipClass.FRIGATE,
            subtitle = "高机动掠夺护卫舰 · 遗物暴击专家",
            hullColor = Color(0xFF1F3242),
            trimColor = FrostCyan,
            engineColor = CrtGreen,
            scrapCost = 50_000L,
            priceRmb = 12,
            altUnlockDesc = "50,000废铁 或 ¥12 直购",
            salvageBonusPct = 20.0,
            relicRatePct = 45.0,
            salvageCritPct = 25.0,
            cabinProdPct = 15.0,
            perkSummary = "遗物掉率 +45% · 拾荒暴击 +25% · 舱室产速 +15%"
        ),
        ShipSpec(
            id = "cog_explorer",
            name = "机魂勘探级·铸造护卫舰",
            shortName = "机魂勘探",
            shipClass = ShipClass.FRIGATE,
            subtitle = "齿轮修会改造舰 · 离线与锻造专精",
            hullColor = Color(0xFF3E1820),
            trimColor = BrassBright,
            engineColor = CrtGreen,
            crystalCost = 1_500L,
            priceRmb = 30,
            altUnlockDesc = "1,500虚空晶 或 ¥30 直购",
            salvageBonusPct = 25.0,
            offlineBonusPct = 40.0,
            foundryHighRarityPct = 15.0,
            salvageBonusStones = true,
            perkSummary = "离线收益 +40% · 锻造高品阶 +15% · 拾荒额外掉强化石"
        ),
        ShipSpec(
            id = "dauntless_cruiser",
            name = "无畏火炮巡洋舰",
            shortName = "无畏火炮",
            shipClass = ShipClass.CRUISER,
            subtitle = "帝国中型教堂巡洋舰 · 双管牵引+10秒主炮齐射",
            hullColor = Color(0xFF202B40),
            trimColor = BrassBright,
            engineColor = Color(0xFFFF9838),
            priceRmb = 68,
            requiresSectorScore = 300,
            altUnlockDesc = "¥68 直购 或 星域积分≥300免费解封",
            salvageBonusPct = 35.0,
            teamAtkPct = 25.0,
            maxManpowerBonus = 80,
            battleBarrageType = ShipBarrageType.CRUISER_BROADSIDE_10S,
            perkSummary = "全队攻击 +25% · 兵力上限 +80 · 2道牵引光束 · 战斗每10秒主炮齐射"
        ),
        ShipSpec(
            id = "templar_cruiser",
            name = "圣殿征募巡洋舰",
            shortName = "圣殿征募",
            shipClass = ShipClass.CRUISER,
            subtitle = "十字远征教堂巡洋舰 · 攻城与兵力永动机",
            hullColor = Color(0xFF2C1D2A),
            trimColor = Color(0xFFFFD875),
            engineColor = CrimsonBright,
            crystalCost = 2_500L,
            priceRmb = 98,
            requiresSector2 = true,
            altUnlockDesc = "¥98 直购 或 解锁第2星区后 2500虚空晶解封",
            salvageBonusPct = 40.0,
            teamHpDefPct = 25.0,
            manpowerRegenBonusPct = 50.0,
            slgSiegeBonusPct = 40.0,
            maxManpowerBonus = 100,
            perkSummary = "兵力恢复 +50% · 星域攻城伤害 +40% · 全队生命护甲 +25% · 2道牵引"
        ),
        ShipSpec(
            id = "celestial_glory",
            name = "苍穹荣光级·黄金战列舰",
            shortName = "苍穹荣光",
            shipClass = ShipClass.BATTLESHIP,
            subtitle = "十二公里帝国大教堂旗舰 · 三管牵引+8秒轨道宏炮轰炸",
            hullColor = Color(0xFF3A2A12),
            trimColor = Color(0xFFFFDF6E),
            engineColor = Color(0xFFFFE57F),
            priceRmb = 328,
            requiresTotalSpendRmb = 328,
            altUnlockDesc = "¥328 莉莉丝重磅特权 或 累充达 ¥328 免费领",
            salvageBonusPct = 60.0,
            teamAtkPct = 50.0,
            teamHpDefPct = 50.0,
            maxManpowerBonus = 200,
            fleetDurabilityBonus = 1500,
            doubleSalvage = true,
            battleBarrageType = ShipBarrageType.ORBITAL_MACRO_CANNON_8S,
            perkSummary = "全属性 +50% · 兵力上限 +200 · 舰队耐久 +1500 · 拾荒翻倍 · 3道光束 · 8秒轨道宏炮"
        )
    )

    val shipsById: Map<String, ShipSpec> = allShips.associateBy { it.id }

    val allSkins: List<ShipSkinSpec> = listOf(
        ShipSkinSpec(
            id = "golden_aquila",
            name = "黄金鹰徽涂装",
            priceRmb = 6,
            unlockHint = "¥6 首充解锁 / 独立购买",
            hullTint = Color(0xFF423116),
            trimTint = Color(0xFFFFE078),
            engineGlow = Color(0xFFFFB84D),
            salvageAndOrderPct = 35.0,
            perkSummary = "永久叠加：拾荒与商敕订单收益 +35%"
        ),
        ShipSkinSpec(
            id = "crimson_cog",
            name = "深红机魂涂装",
            priceRmb = 30,
            unlockHint = "¥30 机械修会涂装契约",
            hullTint = Color(0xFF4D151D),
            trimTint = Color(0xFFD6A954),
            engineGlow = CrtGreen,
            foundryEfficiencyPct = 30.0,
            stoneDropPct = 25.0,
            perkSummary = "永久叠加：装备锻造效率 +30% · 强化石掉落 +25%"
        ),
        ShipSkinSpec(
            id = "velvet_amethyst",
            name = "极乐紫金涂装",
            priceRmb = 68,
            unlockHint = "¥68 莉莉丝秘藏涂装",
            hullTint = Color(0xFF33154B),
            trimTint = Color(0xFFF3B7FF),
            engineGlow = VoidPurple,
            teamCritDmgPct = 25.0,
            essenceYieldPct = 20.0,
            perkSummary = "永久叠加：全队暴伤 +25% · 装备熔炼精粹 +20%"
        ),
        ShipSkinSpec(
            id = "prismatic_sovereign",
            name = "炫彩星穹至尊涂装",
            priceRmb = 198,
            unlockHint = "¥198 炫彩流光至尊船皮",
            hullTint = Color(0xFF281C44),
            trimTint = Color(0xFFFF88F0),
            engineGlow = Color(0xFF66F7FF),
            isPrismatic = true,
            teamFinalDmgPct = 20.0,
            perkSummary = "永久叠加：全队最终伤害 +20% · 激活炫彩星尘引擎与流光护盾"
        )
    )

    val skinsById: Map<String, ShipSkinSpec> = allSkins.associateBy { it.id }

    fun artKeyForShip(shipId: String): String = "ship_$shipId"

    fun artKeyForSkin(skinId: String): String = "skin_$skinId"

    @DrawableRes
    fun bundledDrawableForShip(shipId: String): Int = when (shipId) {
        "celestial_glory" -> R.drawable.img_ship_battleship_1796817819860
        "dauntless_cruiser", "templar_cruiser" -> R.drawable.img_ship_cruiser_1796817820638
        else -> R.drawable.img_ship_frigate_1796817819914
    }

    @DrawableRes
    fun bundledDrawableForSkin(skinId: String): Int = when (skinId) {
        "prismatic_sovereign" -> R.drawable.img_skin_prismatic_sovereign_1796817821600
        "velvet_amethyst" -> R.drawable.img_skin_velvet_amethyst_1796817821203
        "crimson_cog" -> R.drawable.img_ship_cruiser_1796817820638
        else -> R.drawable.img_ship_battleship_1796817819860
    }

    data class ActiveShipVisual(
        val shipSpec: ShipSpec,
        val activeSkin: ShipSkinSpec?,
        val showingSkin: Boolean,
        val activeArtKey: String,
        val customPathOrUrl: String?,
        @DrawableRes val bundledResId: Int,
        val shipCustomPathOrUrl: String?,
        @DrawableRes val shipBundledResId: Int,
        val skinCustomPathOrUrl: String?,
        @DrawableRes val skinBundledResId: Int?,
        val displayTitle: String,
        val accentColor: Color,
        val isPrismaticAura: Boolean
    )

    /**
     * Unified 3-tier flagship visual resolver (IndexedDB/Local files & Custom URL -> Bundled HD Drawable).
     * Mirrors useActiveShipVisual() so Bridge, Thumbnails, and Ship Dock share identical live image priority.
     */
    fun resolveActiveShipVisual(
        activeShipId: String,
        ownedSkinIds: Set<String>,
        activeSkinId: String?,
        customArtPaths: Map<String, String>,
        preferSkin: Boolean
    ): ActiveShipVisual {
        val ship = shipsById[activeShipId] ?: allShips.first()
        val skin = activeSkinId?.takeIf { it in ownedSkinIds }?.let { skinsById[it] }
        val showingSkin = skin != null && preferSkin

        val shipKey = artKeyForShip(ship.id)
        val skinKey = skin?.let { artKeyForSkin(it.id) }
        val shipCustom = customArtPaths[shipKey]?.takeIf { it.isNotBlank() }
        val skinCustom = skinKey?.let { customArtPaths[it]?.takeIf { p -> p.isNotBlank() } }

        val shipRes = bundledDrawableForShip(ship.id)
        val skinRes = skin?.let { bundledDrawableForSkin(it.id) }

        val activeKey = if (showingSkin && skinKey != null) skinKey else shipKey
        val activeCustom = if (showingSkin) skinCustom else shipCustom
        val activeBundled = if (showingSkin && skinRes != null) skinRes else shipRes

        return ActiveShipVisual(
            shipSpec = ship,
            activeSkin = skin,
            showingSkin = showingSkin,
            activeArtKey = activeKey,
            customPathOrUrl = activeCustom,
            bundledResId = activeBundled,
            shipCustomPathOrUrl = shipCustom,
            shipBundledResId = shipRes,
            skinCustomPathOrUrl = skinCustom,
            skinBundledResId = skinRes,
            displayTitle = if (showingSkin && skin != null) "${ship.shortName} · ${skin.name}" else ship.name,
            accentColor = if (showingSkin && skin != null) skin.trimTint else ship.trimColor,
            isPrismaticAura = skin?.isPrismatic == true
        )
    }

    fun computeBonuses(
        activeShipId: String,
        ownedSkinIds: Set<String>,
        activeSkinId: String?
    ): FleetBonuses {
        val ship = shipsById[activeShipId] ?: allShips.first()
        val activeSkin = activeSkinId?.takeIf { it in ownedSkinIds }?.let { skinsById[it] }

        var salvageOrderSkinPct = 0.0
        var foundryEffPct = 0.0
        var stoneDropPct = 0.0
        var critDmgPct = 0.0
        var essencePct = 0.0
        var finalDmgPct = 0.0

        ownedSkinIds.forEach { sid ->
            val sk = skinsById[sid] ?: return@forEach
            salvageOrderSkinPct += sk.salvageAndOrderPct
            foundryEffPct += sk.foundryEfficiencyPct
            stoneDropPct += sk.stoneDropPct
            critDmgPct += sk.teamCritDmgPct
            essencePct += sk.essenceYieldPct
            finalDmgPct += sk.teamFinalDmgPct
        }

        val baseSalvageMult = (1.0 + (ship.salvageBonusPct + salvageOrderSkinPct) / 100.0) *
            if (ship.doubleSalvage) 2.0 else 1.0

        return FleetBonuses(
            activeShip = ship,
            activeSkin = activeSkin,
            salvageMult = baseSalvageMult,
            orderIncomeMult = 1.0 + salvageOrderSkinPct / 100.0,
            relicRatePct = ship.relicRatePct,
            salvageCritPct = ship.salvageCritPct,
            cabinProdPct = ship.cabinProdPct,
            offlineBonusPct = ship.offlineBonusPct,
            foundryHighRarityPct = ship.foundryHighRarityPct,
            foundryEfficiencyPct = foundryEffPct,
            stoneDropMult = 1.0 + stoneDropPct / 100.0,
            salvageBonusStones = ship.salvageBonusStones,
            teamAtkPct = ship.teamAtkPct,
            teamHpDefPct = ship.teamHpDefPct,
            teamCritDmgPct = critDmgPct,
            teamFinalDmgPct = finalDmgPct,
            essenceYieldMult = 1.0 + essencePct / 100.0,
            maxManpowerBonus = ship.maxManpowerBonus,
            manpowerRegenBonusPct = ship.manpowerRegenBonusPct,
            slgSiegeBonusPct = ship.slgSiegeBonusPct,
            fleetDurabilityBonus = ship.fleetDurabilityBonus,
            beamCount = ship.shipClass.beamCount,
            barrageType = ship.battleBarrageType
        )
    }
}
