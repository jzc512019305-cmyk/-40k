package com.example.game.data

import com.example.game.model.AffixStat
import com.example.game.model.EquipAffix
import com.example.game.model.EquipMainStats
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.game.model.HeroEquipBonuses
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Data & math engine for the 8-Slot x 7-Rarity x 4-Set Equipment System.
 */
object EquipmentData {

    private val slotBaseNames: Map<EquipSlot, List<String>> = mapOf(
        EquipSlot.HEAD to listOf("铁卫战术冠盔", "虚空瞄准目镜", "圣印尖顶铁盔", "星穹黄金王冠"),
        EquipSlot.CHEST to listOf("陶钢重型胸甲", "圣骨铭文护胸", "机魂散热胸铠", "苍穹神圣战甲"),
        EquipSlot.HANDS to listOf("动力液压臂铠", "血刃锯齿护手", "伺服精密手套", "至臻碎星拳套"),
        EquipSlot.LEGS to listOf("磁浮推进战靴", "铁卫重装护胫", "暗影疾行长靴", "苍穹踏星战靴"),
        EquipSlot.CLOAK to listOf("防火石棉斗篷", "赤红荣誉披风", "相位光学隐篷", "星海流光圣袍"),
        EquipSlot.WEAPON to listOf("链锯动力重剑", "热熔爆弹军械", "超频轨道权杖", "苍穹裁决神兵"),
        EquipSlot.ARMOR to listOf("轻型偏转护盾", "虚空力场发生器", "铁环圣盾矩阵", "苍穹不灭穹壁"),
        EquipSlot.BANNER to listOf("星防连队战旗", "血誓颅骨战幡", "齿轮圣典旗帜", "苍穹至尊金座旗")
    )

    private val prismaticSpecialAffixes = listOf(
        "【炫彩词缀】暴击时引爆星穹余波（+28%范围真伤）",
        "【炫彩词缀】生命低于50%触发3秒圣光霸体与双倍吸血",
        "【炫彩词缀】每次释放必杀技永久叠加 +8% 最终伤害",
        "【炫彩词缀】开局额外偷取敌方前排 25% 护甲转化为己用",
        "【炫彩词缀】全队暴击伤害额外增幅 +22% 且免伤 +10%"
    )

    fun buildEquipName(slot: EquipSlot, rarity: EquipRarity, set: EquipSet?): String {
        val baseList = slotBaseNames[slot] ?: listOf(slot.shortName)
        val tierIdx = when {
            rarity == EquipRarity.PRISMATIC -> 3
            rarity == EquipRarity.RED -> 3
            rarity == EquipRarity.ORANGE -> 2
            rarity == EquipRarity.PURPLE -> 1
            else -> 0
        }.coerceIn(0, baseList.lastIndex)
        val prefix = when {
            set != null -> "${set.shortName}·"
            rarity == EquipRarity.BLUE -> "精铸·"
            rarity == EquipRarity.GREEN -> "军规·"
            else -> "制式·"
        }
        return "$prefix${baseList[tierIdx]}"
    }

    fun generateEquipment(
        slot: EquipSlot = EquipSlot.entries.random(),
        rarity: EquipRarity,
        forcedSet: EquipSet? = null,
        level: Int = 1,
        equippedHeroId: String? = null
    ): EquipmentItem {
        val set: EquipSet? = when {
            forcedSet != null -> forcedSet
            rarity == EquipRarity.PRISMATIC -> EquipSet.CELESTIAL_PRISM
            rarity == EquipRarity.RED -> if (Random.nextFloat() < 0.45f) EquipSet.CELESTIAL_PRISM else listOf(
                EquipSet.IRON_SANCTUARY,
                EquipSet.BLOOD_CARNAGE,
                EquipSet.MACHINE_OVERDRIVE
            ).random()
            rarity.ordinal >= EquipRarity.PURPLE.ordinal -> listOf(
                EquipSet.IRON_SANCTUARY,
                EquipSet.BLOOD_CARNAGE,
                EquipSet.MACHINE_OVERDRIVE
            ).random()
            else -> null
        }

        val affixPool = when (rarity) {
            EquipRarity.PRISMATIC -> listOf(
                AffixStat.ATK_PCT,
                AffixStat.HP_PCT,
                AffixStat.CRIT_RATE,
                AffixStat.CRIT_DMG,
                AffixStat.ARMOR_PEN,
                AffixStat.LIFESTEAL,
                AffixStat.PRISMATIC_FINAL_DMG
            )
            EquipRarity.RED, EquipRarity.ORANGE -> listOf(
                AffixStat.ATK_PCT,
                AffixStat.HP_PCT,
                AffixStat.DEF_PCT,
                AffixStat.CRIT_RATE,
                AffixStat.CRIT_DMG,
                AffixStat.SPEED_PCT,
                AffixStat.ARMOR_PEN,
                AffixStat.DAMAGE_REDUCTION,
                AffixStat.LIFESTEAL
            )
            else -> listOf(
                AffixStat.HP_PCT,
                AffixStat.ATK_PCT,
                AffixStat.DEF_PCT,
                AffixStat.CRIT_RATE,
                AffixStat.SPEED_PCT,
                AffixStat.INIT_ENERGY
            )
        }

        val selectedStats = affixPool.shuffled().take(rarity.affixCount)
        val affixes = selectedStats.map { stat ->
            val scale = when (rarity) {
                EquipRarity.WHITE -> 1.0f
                EquipRarity.GREEN -> 1.4f
                EquipRarity.BLUE -> 2.1f
                EquipRarity.PURPLE -> 3.4f
                EquipRarity.ORANGE -> 5.5f
                EquipRarity.RED -> 8.5f
                EquipRarity.PRISMATIC -> 14.0f
            }
            val rawVal = when (stat) {
                AffixStat.INIT_ENERGY -> (4f * scale).roundToInt().toFloat()
                AffixStat.CRIT_DMG -> (2.2f * scale)
                AffixStat.PRISMATIC_FINAL_DMG -> (1.6f * scale)
                else -> (1.35f * scale) * (0.85f + Random.nextFloat() * 0.30f)
            }
            EquipAffix(stat, (rawVal * 10f).roundToInt() / 10f)
        }

        val special = if (rarity == EquipRarity.PRISMATIC) {
            prismaticSpecialAffixes.random()
        } else null

        return EquipmentItem(
            uid = "eq_${UUID.randomUUID().toString().take(8)}",
            name = buildEquipName(slot, rarity, set),
            slot = slot,
            rarity = rarity,
            set = set,
            level = level.coerceIn(1, rarity.maxLevel),
            affixes = affixes,
            specialEffectLabel = special,
            equippedHeroId = equippedHeroId
        )
    }

    /**
     * Computes steep level-scaled main stats for any piece of equipment.
     */
    fun computeMainStats(item: EquipmentItem): EquipMainStats {
        val m = item.rarity.baseMultiplier
        val lvScale = 1f + (item.level - 1) * 0.145f
        val mult = m * lvScale

        return when (item.slot) {
            EquipSlot.HEAD -> EquipMainStats(
                flatHp = (260 * mult).roundToInt(),
                critRatePct = ((1.2f + item.rarity.ordinal * 1.1f) * (1f + (item.level - 1) * 0.025f)).coerceAtMost(45f)
            )
            EquipSlot.CHEST -> EquipMainStats(
                flatHp = (340 * mult).roundToInt(),
                flatDef = (24 * mult).roundToInt()
            )
            EquipSlot.HANDS -> EquipMainStats(
                flatAtk = (36 * mult).roundToInt(),
                speedPct = ((1.5f + item.rarity.ordinal * 1.2f) * (1f + (item.level - 1) * 0.02f)).coerceAtMost(42f)
            )
            EquipSlot.LEGS -> EquipMainStats(
                flatDef = (28 * mult).roundToInt(),
                dodgePct = ((1.1f + item.rarity.ordinal * 0.9f) * (1f + (item.level - 1) * 0.018f)).coerceAtMost(32f)
            )
            EquipSlot.CLOAK -> EquipMainStats(
                resistPct = ((1.6f + item.rarity.ordinal * 1.2f) * (1f + (item.level - 1) * 0.02f)).coerceAtMost(38f),
                hpPct = ((2.0f + item.rarity.ordinal * 1.6f) * (1f + (item.level - 1) * 0.022f)).coerceAtMost(55f)
            )
            EquipSlot.WEAPON -> EquipMainStats(
                flatAtk = (62 * mult).roundToInt(),
                armorPenPct = ((1.8f + item.rarity.ordinal * 1.5f) * (1f + (item.level - 1) * 0.022f)).coerceAtMost(50f)
            )
            EquipSlot.ARMOR -> EquipMainStats(
                shieldValue = (320 * mult).roundToInt(),
                dmgReductionPct = ((1.4f + item.rarity.ordinal * 1.3f) * (1f + (item.level - 1) * 0.018f)).coerceAtMost(42f)
            )
            EquipSlot.BANNER -> EquipMainStats(
                teamAuraAtkPct = ((1.4f + item.rarity.ordinal * 1.3f) * (1f + (item.level - 1) * 0.02f)).coerceAtMost(40f),
                initEnergy = ((4f + item.rarity.ordinal * 4.5f) * (1f + (item.level - 1) * 0.015f)).coerceAtMost(75f)
            )
        }
    }

    fun formatMainStats(item: EquipmentItem): String {
        val s = computeMainStats(item)
        return when (item.slot) {
            EquipSlot.HEAD -> "生命 +${s.flatHp} · 暴击 +${"%.1f".format(s.critRatePct)}%"
            EquipSlot.CHEST -> "生命 +${s.flatHp} · 护甲 +${s.flatDef}"
            EquipSlot.HANDS -> "攻击 +${s.flatAtk} · 攻速 +${"%.1f".format(s.speedPct)}%"
            EquipSlot.LEGS -> "护甲 +${s.flatDef} · 闪避 +${"%.1f".format(s.dodgePct)}%"
            EquipSlot.CLOAK -> "全抗 +${"%.1f".format(s.resistPct)}% · 生命 +${"%.1f".format(s.hpPct)}%"
            EquipSlot.WEAPON -> "攻击 +${s.flatAtk} · 破甲 +${"%.1f".format(s.armorPenPct)}%"
            EquipSlot.ARMOR -> "护盾 +${s.shieldValue} · 减伤 +${"%.1f".format(s.dmgReductionPct)}%"
            EquipSlot.BANNER -> "全队攻 +${"%.1f".format(s.teamAuraAtkPct)}% · 初能 +${s.initEnergy.toInt()}"
        }
    }

    fun upgradeCostStones(rarity: EquipRarity, currentLevel: Int): Long {
        val rarityBase = when (rarity) {
            EquipRarity.WHITE -> 12.0
            EquipRarity.GREEN -> 20.0
            EquipRarity.BLUE -> 34.0
            EquipRarity.PURPLE -> 58.0
            EquipRarity.ORANGE -> 95.0
            EquipRarity.RED -> 160.0
            EquipRarity.PRISMATIC -> 260.0
        }
        return (rarityBase * (1.065.pow(currentLevel - 1))).toLong().coerceAtLeast(10L)
    }

    fun itemPowerScore(item: EquipmentItem): Int {
        val ms = computeMainStats(item)
        val mainScore = ms.flatHp / 3 + ms.flatAtk * 4 + ms.flatDef * 5 + ms.shieldValue / 2 +
            ((ms.critRatePct + ms.speedPct + ms.dodgePct + ms.resistPct + ms.hpPct + ms.armorPenPct + ms.dmgReductionPct + ms.teamAuraAtkPct) * 38f).toInt() +
            (ms.initEnergy * 18f).toInt()
        val affixScore = item.affixes.sumOf { (it.value * 26f).toInt() }
        val rarityFlat = when (item.rarity) {
            EquipRarity.WHITE -> 80
            EquipRarity.GREEN -> 180
            EquipRarity.BLUE -> 380
            EquipRarity.PURPLE -> 820
            EquipRarity.ORANGE -> 1650
            EquipRarity.RED -> 3200
            EquipRarity.PRISMATIC -> 6800
        }
        return mainScore + affixScore + rarityFlat
    }

    /**
     * Aggregates all 8 equipped slots + 2/4/6/8 piece set bonuses for a single hero.
     */
    fun computeHeroEquipBonuses(heroId: String, allEquipments: List<EquipmentItem>): HeroEquipBonuses {
        val worn = allEquipments.filter { it.equippedHeroId == heroId }
        if (worn.isEmpty()) return HeroEquipBonuses()

        var flatHp = 0
        var flatAtk = 0
        var flatDef = 0
        var hpPct = 0f
        var atkPct = 0f
        var defPct = 0f
        var critRatePct = 0f
        var critDmgPct = 0f
        var speedPct = 0f
        var dodgePct = 0f
        var armorPenPct = 0f
        var dmgReductionPct = 0f
        var lifestealPct = 0f
        var skillDmgPct = 0f
        var finalDmgPct = 0f
        var shieldValue = 0
        var initEnergy = 0f
        var teamAuraAtkPct = 0f
        var regenPerSecPct = 0f
        var teamStartShieldPct = 0f
        var trueDmgMaxHpPct = 0f
        var cabinProdBonusPct = 0f
        var teamFinalDmgPct = 0f
        var doubleSalvage = false
        var totalScore = 0

        val setCounts = mutableMapOf<EquipSet, Int>()

        worn.forEach { item ->
            totalScore += itemPowerScore(item)
            val ms = computeMainStats(item)
            flatHp += ms.flatHp
            flatAtk += ms.flatAtk
            flatDef += ms.flatDef
            critRatePct += ms.critRatePct
            speedPct += ms.speedPct
            dodgePct += ms.dodgePct
            dmgReductionPct += ms.dmgReductionPct + ms.resistPct * 0.45f
            hpPct += ms.hpPct
            armorPenPct += ms.armorPenPct
            shieldValue += ms.shieldValue
            teamAuraAtkPct += ms.teamAuraAtkPct
            initEnergy += ms.initEnergy

            item.affixes.forEach { af ->
                val lvMult = 1f + (item.level - 1) * 0.015f
                val v = af.value * lvMult
                when (af.stat) {
                    AffixStat.HP_PCT -> hpPct += v
                    AffixStat.ATK_PCT -> atkPct += v
                    AffixStat.DEF_PCT -> defPct += v
                    AffixStat.CRIT_RATE -> critRatePct += v
                    AffixStat.CRIT_DMG -> critDmgPct += v
                    AffixStat.SPEED_PCT -> speedPct += v
                    AffixStat.ARMOR_PEN -> armorPenPct += v
                    AffixStat.DAMAGE_REDUCTION -> dmgReductionPct += v
                    AffixStat.LIFESTEAL -> lifestealPct += v
                    AffixStat.INIT_ENERGY -> initEnergy += v
                    AffixStat.PRISMATIC_FINAL_DMG -> finalDmgPct += v
                }
            }

            item.set?.let { s ->
                setCounts[s] = (setCounts[s] ?: 0) + 1
            }
        }

        // Apply 2 / 4 / 6 / 8 piece set bonuses!
        val iron = setCounts[EquipSet.IRON_SANCTUARY] ?: 0
        if (iron >= 2) { hpPct += 15f; totalScore += 1200 }
        if (iron >= 4) { defPct += 25f; totalScore += 2200 }
        if (iron >= 6) { regenPerSecPct += 3f; totalScore += 3600 }
        if (iron >= 8) { teamStartShieldPct += 35f; totalScore += 6500 }

        val blood = setCounts[EquipSet.BLOOD_CARNAGE] ?: 0
        if (blood >= 2) { atkPct += 15f; totalScore += 1200 }
        if (blood >= 4) { critRatePct += 20f; totalScore += 2400 }
        if (blood >= 6) { lifestealPct += 18f; totalScore += 3800 }
        if (blood >= 8) { trueDmgMaxHpPct += 5f; totalScore += 7200 }

        val machine = setCounts[EquipSet.MACHINE_OVERDRIVE] ?: 0
        if (machine >= 2) { speedPct += 15f; totalScore += 1200 }
        if (machine >= 4) { skillDmgPct += 35f; totalScore += 2400 }
        if (machine >= 6) { cabinProdBonusPct += 50f; totalScore += 3600 }
        if (machine >= 8) { initEnergy += 80f; totalScore += 6800 }

        val prism = setCounts[EquipSet.CELESTIAL_PRISM] ?: 0
        if (prism >= 2) { hpPct += 25f; atkPct += 25f; defPct += 25f; totalScore += 4500 }
        if (prism >= 4) { critDmgPct += 60f; totalScore += 7800 }
        if (prism >= 6) { armorPenPct += 35f; totalScore += 11500 }
        if (prism >= 8) { teamFinalDmgPct += 50f; doubleSalvage = true; totalScore += 22000 }

        return HeroEquipBonuses(
            flatHp = flatHp,
            flatAtk = flatAtk,
            flatDef = flatDef,
            hpPct = hpPct,
            atkPct = atkPct,
            defPct = defPct,
            critRatePct = critRatePct,
            critDmgPct = critDmgPct,
            speedPct = speedPct,
            dodgePct = dodgePct.coerceAtMost(55f),
            armorPenPct = armorPenPct.coerceAtMost(85f),
            dmgReductionPct = dmgReductionPct.coerceAtMost(72f),
            lifestealPct = lifestealPct,
            skillDmgPct = skillDmgPct,
            finalDmgPct = finalDmgPct,
            shieldValue = shieldValue,
            initEnergy = initEnergy,
            teamAuraAtkPct = teamAuraAtkPct,
            regenPerSecPct = regenPerSecPct,
            teamStartShieldPct = teamStartShieldPct,
            trueDmgMaxHpPct = trueDmgMaxHpPct,
            cabinProdBonusPct = cabinProdBonusPct,
            teamFinalDmgPct = teamFinalDmgPct,
            doubleSalvageActive = doubleSalvage,
            setCounts = setCounts,
            equipPowerScore = totalScore
        )
    }

    fun hasAnyCelestial8Set(allEquipments: List<EquipmentItem>): Boolean {
        val byHero = allEquipments.filter { it.equippedHeroId != null && it.set == EquipSet.CELESTIAL_PRISM }
            .groupBy { it.equippedHeroId }
        return byHero.values.any { it.size >= 8 }
    }

    fun createStarterEquipments(): List<EquipmentItem> = listOf(
        generateEquipment(EquipSlot.WEAPON, EquipRarity.PURPLE, EquipSet.BLOOD_CARNAGE, level = 5, equippedHeroId = "gore"),
        generateEquipment(EquipSlot.CHEST, EquipRarity.PURPLE, EquipSet.IRON_SANCTUARY, level = 4, equippedHeroId = "gore"),
        generateEquipment(EquipSlot.HEAD, EquipRarity.BLUE, null, level = 3, equippedHeroId = "buck"),
        generateEquipment(EquipSlot.ARMOR, EquipRarity.BLUE, null, level = 3, equippedHeroId = "vera"),
        generateEquipment(EquipSlot.HANDS, EquipRarity.GREEN, null, level = 2, equippedHeroId = null),
        generateEquipment(EquipSlot.CLOAK, EquipRarity.PURPLE, EquipSet.MACHINE_OVERDRIVE, level = 3, equippedHeroId = "omega")
    )

    /**
     * Forge probability distribution based on GEAR_FOUNDRY level:
     * - Lv 1~5: White/Green/Blue dominant, tiny Purple chance
     * - Lv 6~15: Unlocks Orange legendary set drops
     * - Lv 16~25: Unlocks Red mythic set drops
     * - Lv 26+: Unlocks Prismatic supreme equipment drops!
     */
    fun forgeOddsForLevel(foundryLevel: Int): Map<EquipRarity, Float> {
        return when {
            foundryLevel <= 5 -> {
                val purple = (2f + (foundryLevel - 1) * 1.5f).coerceAtMost(8f)
                val blue = (18f + (foundryLevel - 1) * 3f).coerceAtMost(30f)
                val green = 34f
                val white = (100f - purple - blue - green).coerceAtLeast(10f)
                linkedMapOf(
                    EquipRarity.WHITE to white,
                    EquipRarity.GREEN to green,
                    EquipRarity.BLUE to blue,
                    EquipRarity.PURPLE to purple,
                    EquipRarity.ORANGE to 0f,
                    EquipRarity.RED to 0f,
                    EquipRarity.PRISMATIC to 0f
                )
            }
            foundryLevel <= 15 -> {
                val step = foundryLevel - 5
                val orange = (3f + step * 0.9f).coerceAtMost(12f)
                val purple = (14f + step * 0.9f).coerceAtMost(23f)
                val blue = 28f
                val green = (27f - step * 0.8f).coerceAtLeast(18f)
                val white = (100f - orange - purple - blue - green).coerceAtLeast(5f)
                linkedMapOf(
                    EquipRarity.WHITE to white,
                    EquipRarity.GREEN to green,
                    EquipRarity.BLUE to blue,
                    EquipRarity.PURPLE to purple,
                    EquipRarity.ORANGE to orange,
                    EquipRarity.RED to 0f,
                    EquipRarity.PRISMATIC to 0f
                )
            }
            foundryLevel <= 25 -> {
                val step = foundryLevel - 15
                val red = (2.0f + step * 0.45f).coerceAtMost(6.5f)
                val orange = (13f + step * 0.5f).coerceAtMost(18f)
                val purple = 26f
                val blue = 25f
                val green = (18f - step * 0.5f).coerceAtLeast(12f)
                val white = (100f - red - orange - purple - blue - green).coerceAtLeast(3f)
                linkedMapOf(
                    EquipRarity.WHITE to white,
                    EquipRarity.GREEN to green,
                    EquipRarity.BLUE to blue,
                    EquipRarity.PURPLE to purple,
                    EquipRarity.ORANGE to orange,
                    EquipRarity.RED to red,
                    EquipRarity.PRISMATIC to 0f
                )
            }
            else -> {
                val extra = (foundryLevel - 25).coerceAtMost(20)
                val prism = (1.2f + extra * 0.15f).coerceAtMost(4.2f)
                val red = (7.5f + extra * 0.25f).coerceAtMost(12.5f)
                val orange = 20f
                val purple = 27f
                val blue = 22f
                val green = (14f - extra * 0.2f).coerceAtLeast(8f)
                val white = (100f - prism - red - orange - purple - blue - green).coerceAtLeast(2f)
                linkedMapOf(
                    EquipRarity.WHITE to white,
                    EquipRarity.GREEN to green,
                    EquipRarity.BLUE to blue,
                    EquipRarity.PURPLE to purple,
                    EquipRarity.ORANGE to orange,
                    EquipRarity.RED to red,
                    EquipRarity.PRISMATIC to prism
                )
            }
        }
    }

    fun rollForgeRarity(foundryLevel: Int): EquipRarity {
        val odds = forgeOddsForLevel(foundryLevel)
        var roll = Random.nextFloat() * 100f
        for ((rarity, pct) in odds) {
            if (pct <= 0f) continue
            if (roll <= pct) return rarity
            roll -= pct
        }
        return EquipRarity.BLUE
    }
}

