package com.example.game.data

import com.example.game.model.BestiaryGlobalBonus
import com.example.game.model.BestiarySealTier
import com.example.game.model.CabinState
import com.example.game.model.CabinType
import com.example.game.model.GameState
import com.example.game.model.HeroEquipBonuses
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate
import com.example.game.model.SectorNode

object HeroCatalog {

    val heroes: List<HeroTemplate> get() = HeroesData.allHeroes
    val heroById: Map<String, HeroTemplate> get() = HeroesData.byId

    val starShardCost: Map<Int, Int> = mapOf(
        1 to 30,
        2 to 180,
        3 to 240,
        4 to 340,
        5 to 460,
        6 to 580,
        7 to 720,
        8 to 880,
        9 to 1150
    )

    fun shardsNeededForNextStar(currentStar: Int): Int? =
        if (currentStar >= 10) null else starShardCost[currentStar]

    fun computeBestiaryGlobalBonus(state: GameState): BestiaryGlobalBonus {
        var atk = 0.0
        var hp = 0.0
        var salvage = 0.0
        var crit = 0.0
        var claimedCount = 0
        val totalPossible = EnemiesData.allEnemies.size * BestiarySealTier.entries.size

        state.claimedBestiaryRewards.forEach { key ->
            val kills = key.substringAfter(":", "").toIntOrNull() ?: return@forEach
            claimedCount++
            when (kills) {
                BestiarySealTier.BRONZE.killsRequired -> atk += 0.6
                BestiarySealTier.SILVER.killsRequired -> hp += 0.8
                BestiarySealTier.GOLD.killsRequired -> salvage += 1.2
                BestiarySealTier.PRISMATIC.killsRequired -> {
                    crit += 0.5
                    atk += 1.5
                    hp += 1.5
                }
            }
        }
        return BestiaryGlobalBonus(atk, hp, salvage, crit, claimedCount, totalPossible)
    }

    fun computeHeroPower(
        template: HeroTemplate,
        instance: HeroInstance,
        bestiaryBonus: BestiaryGlobalBonus? = null,
        equipBonuses: HeroEquipBonuses? = null
    ): Int {
        if (!instance.owned) return 0
        val starMult = 1.0 + (instance.star - 1) * 0.34 +
            (if (instance.star >= 3) 0.25 else 0.0) +
            (if (instance.star >= 6) 0.38 else 0.0) +
            (if (instance.star >= 8) 0.45 else 0.0)
        val rarityMult = when (template.rarity) {
            HeroRarity.GREEN -> 0.85
            HeroRarity.BLUE -> 1.0
            HeroRarity.PURPLE -> 1.22
            HeroRarity.GOLD -> 1.48
            HeroRarity.RED -> 1.85
        }
        val weaponBonus = instance.weaponLevel * 180 + (if (instance.weaponUnlocked) 650 else 0)
        val legacyGearBonus = instance.equippedOrangeGear * 420
        val equipPctMult = if (equipBonuses != null) {
            1.0 + (equipBonuses.atkPct + equipBonuses.hpPct + equipBonuses.defPct + equipBonuses.critRatePct + equipBonuses.finalDmgPct) / 220.0
        } else 1.0
        val equipFlatScore = equipBonuses?.equipPowerScore ?: 0
        val bestiaryMult = if (bestiaryBonus != null) {
            1.0 + (bestiaryBonus.atkPct + bestiaryBonus.hpPct + bestiaryBonus.critPct) / 160.0
        } else 1.0
        val baseScore = template.baseAtk * 4 + template.baseHp / 4 + template.baseDef * 5
        return (((baseScore * starMult * rarityMult * equipPctMult) + weaponBonus + legacyGearBonus + equipFlatScore) * bestiaryMult).toInt()
    }

    fun initialSectorNodes(): List<SectorNode> = listOf(
        SectorNode("n_ork_w", "废铁绿皮前哨·西", 1, 20, 400, 0, true, false, 0.18f, 0.78f, listOf("n_port_w", "n_ork_e")),
        SectorNode("n_ork_e", "废铁绿皮前哨·东", 2, 25, 480, 160, false, false, 0.82f, 0.78f, listOf("n_ork_w", "n_port_e")),
        SectorNode("n_port_w", "3级星港·灰烬锚地", 3, 45, 760, 320, false, false, 0.24f, 0.54f, listOf("n_ork_w", "n_rift_w", "n_citadel")),
        SectorNode("n_port_e", "3级星港·黄铜干船坞", 3, 45, 760, 580, false, false, 0.76f, 0.54f, listOf("n_ork_e", "n_rift_e", "n_citadel")),
        SectorNode("n_rift_w", "7级裂隙中继站·霜穹", 7, 80, 1200, 1200, false, false, 0.28f, 0.28f, listOf("n_port_w", "n_citadel")),
        SectorNode("n_rift_e", "7级裂隙中继站·赤炉", 7, 80, 1200, 1200, false, false, 0.72f, 0.28f, listOf("n_port_e", "n_citadel")),
        SectorNode("n_citadel", "15级·圣山星堡", 15, 200, 2400, 2400, false, true, 0.50f, 0.16f, listOf("n_port_w", "n_port_e", "n_rift_w", "n_rift_e"))
    )

    fun createDefaultState(): GameState {
        val now = System.currentTimeMillis()
        val initialHeroes = HeroesData.allHeroes.associate { t ->
            val inst = when (t.id) {
                "gore" -> HeroInstance("gore", owned = true, star = 3, shards = 60, weaponLevel = 1, equippedOrangeGear = 1)
                "vera" -> HeroInstance("vera", owned = true, star = 3, shards = 20, weaponLevel = 0, equippedOrangeGear = 0)
                "omega" -> HeroInstance("omega", owned = true, star = 3, shards = 20, weaponLevel = 0, equippedOrangeGear = 0)
                "buck" -> HeroInstance("buck", owned = true, star = 2, shards = 185, weaponLevel = 0, equippedOrangeGear = 0)
                "lane" -> HeroInstance("lane", owned = true, star = 1, shards = 35, weaponLevel = 0, equippedOrangeGear = 0)
                "dazhuang" -> HeroInstance("dazhuang", owned = true, star = 1, shards = 25, weaponLevel = 0, equippedOrangeGear = 0)
                "cole" -> HeroInstance("cole", owned = true, star = 2, shards = 15, weaponLevel = 0, equippedOrangeGear = 0)
                "lanbo" -> HeroInstance("lanbo", owned = false, star = t.rarity.initialStar, shards = 10)
                else -> HeroInstance(t.id, owned = false, star = t.rarity.initialStar, shards = 0)
            }
            t.id to inst
        }

        val initialCabins = mapOf(
            CabinType.TRACTOR_ARRAY to CabinState(CabinType.TRACTOR_ARRAY, level = 2, assignedHeroId = "gore"),
            CabinType.STARCH_BAY to CabinState(CabinType.STARCH_BAY, level = 1, assignedHeroId = "vera"),
            CabinType.MACHINE_FORGE to CabinState(CabinType.MACHINE_FORGE, level = 1, assignedHeroId = null),
            CabinType.PROMETHIUM_REFINERY to CabinState(CabinType.PROMETHIUM_REFINERY, level = 1, assignedHeroId = null),
            CabinType.GEAR_FOUNDRY to CabinState(CabinType.GEAR_FOUNDRY, level = 1, assignedHeroId = "omega"),
            CabinType.BRIDGE_SANCTUM to CabinState(CabinType.BRIDGE_SANCTUM, level = 2, assignedHeroId = null)
        )

        val initialKills = mapOf(
            "e_ork_1" to 14,
            "e_ork_2" to 8,
            "e_blood_1" to 6
        )

        return GameState(
            heroes = initialHeroes,
            cabins = initialCabins,
            squadSlots = listOf("gore", "buck", "vera", "omega", "cole"),
            equipments = EquipmentData.createStarterEquipments(),
            starforgeStones = 1800,
            selectedPlanetId = "p_ork_junk",
            planetStages = PlanetsData.defaultPlanetStages(),
            enemyKills = initialKills,
            sectorNodes = initialSectorNodes(),
            lastSavedMs = now,
            nowMs = now
        )
    }
}
