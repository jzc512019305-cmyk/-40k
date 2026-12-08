package com.example.game.data

import com.example.game.model.EnemyFaction
import com.example.game.model.EnemyTemplate
import com.example.game.model.EnemyTier
import com.example.game.model.PlanetConfig
import com.example.game.model.PlanetDropSpecialty

/**
 * 8 Expedition Planets: 6 Pure-Faction Worlds + 2 High-Risk Mixed Warzones.
 */
object PlanetsData {

    val allPlanets: List<PlanetConfig> = listOf(
        // 6 Pure Faction Planets
        PlanetConfig(
            id = "p_blood_slaughter",
            name = "赤颅屠宰星",
            subtitle = "猩红血怒主导 · 血雾竞技世界",
            factions = listOf(EnemyFaction.BLOOD_FURY),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.FORGE_MATS,
            primaryHex = "#9E1B24",
            secondaryHex = "#4A0D12",
            ringHex = "#E0B85A",
            difficultyMult = 1.05f
        ),
        PlanetConfig(
            id = "p_plague_bog",
            name = "绿瘴腐沼星",
            subtitle = "腐朽瘟疫主导 · 毒沼疫病温床",
            factions = listOf(EnemyFaction.PLAGUE_ROT),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.STARCH_HP,
            primaryHex = "#5D822A",
            secondaryHex = "#273814",
            ringHex = "#A3E635",
            difficultyMult = 1.05f
        ),
        PlanetConfig(
            id = "p_crystal_maze",
            name = "裂晶迷宫星",
            subtitle = "万变诡计主导 · 折射棱镜星界",
            factions = listOf(EnemyFaction.TZEENTCH_TRICK),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.ESSENCE_TICKET,
            primaryHex = "#2563EB",
            secondaryHex = "#1E1B4B",
            ringHex = "#66E3FF",
            difficultyMult = 1.12f
        ),
        PlanetConfig(
            id = "p_ecstasy_song",
            name = "紫魅欢歌星",
            subtitle = "极乐靡音主导 · 迷幻音波回廊",
            factions = listOf(EnemyFaction.ECSTASY_NOISE),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.CRYSTAL_FUEL,
            primaryHex = "#A21CAF",
            secondaryHex = "#3B0764",
            ringHex = "#F472B6",
            difficultyMult = 1.12f
        ),
        PlanetConfig(
            id = "p_ork_junk",
            name = "废铁垃圾星",
            subtitle = "绿皮废铁帮主导 · 巨型废船坟场",
            factions = listOf(EnemyFaction.ORK_SCRAP),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.DOUBLE_SCRAP_CERAMITE,
            primaryHex = "#5A7D32",
            secondaryHex = "#4A3A2C",
            ringHex = "#C8A258",
            difficultyMult = 0.95f
        ),
        PlanetConfig(
            id = "p_swarm_spore",
            name = "孢子吞噬星",
            subtitle = "噬星蝗潮主导 · 生物质孵化巢",
            factions = listOf(EnemyFaction.STAR_SWARM),
            isMixedWarzone = false,
            specialty = PlanetDropSpecialty.HERO_EXP_GENE,
            primaryHex = "#6D28D9",
            secondaryHex = "#23123D",
            ringHex = "#38FF7A",
            difficultyMult = 1.08f
        ),
        // 2 Mixed Warzones (High Risk, High Reward)
        PlanetConfig(
            id = "p_chaos_confluence",
            name = "混沌裂隙·四神汇流",
            subtitle = "混合战区 · 四大混沌阵营混编 + 随机四大魔BOSS",
            factions = listOf(
                EnemyFaction.BLOOD_FURY,
                EnemyFaction.PLAGUE_ROT,
                EnemyFaction.TZEENTCH_TRICK,
                EnemyFaction.ECSTASY_NOISE
            ),
            isMixedWarzone = true,
            specialty = PlanetDropSpecialty.DOUBLE_ESSENCE_CHAOS,
            primaryHex = "#7C1D42",
            secondaryHex = "#1A1033",
            ringHex = "#FF4D6D",
            difficultyMult = 1.25f
        ),
        PlanetConfig(
            id = "p_iron_frontier",
            name = "铁壁边疆废墟",
            subtitle = "终极混合战区 · 混沌 + 绿皮 + 虫潮全阵营跨界大混战",
            factions = EnemyFaction.entries,
            isMixedWarzone = true,
            specialty = PlanetDropSpecialty.ALL_RESOURCES_MAX,
            primaryHex = "#C8A258",
            secondaryHex = "#1E222B",
            ringHex = "#38FF7A",
            difficultyMult = 1.35f
        )
    )

    val byId: Map<String, PlanetConfig> = allPlanets.associateBy { it.id }

    fun defaultPlanetStages(): Map<String, Int> = allPlanets.associate { it.id to 1 }

    /**
     * Generates a 5-enemy wave for a given planet and stage.
     * Every 5th stage guarantees the planet's Tier 5 Boss Daemon/Warlord!
     */
    fun generateWaveForStage(planet: PlanetConfig, stage: Int): List<EnemyTemplate> {
        val isBossStage = stage % 5 == 0
        val pool = planet.factions.flatMap { EnemiesData.byFaction(it) }
        val bosses = pool.filter { it.tier == EnemyTier.BOSS_DAEMON }
        val nonBosses = pool.filter { it.tier != EnemyTier.BOSS_DAEMON }

        val allowedMaxTierOrdinal = when {
            stage >= 6 -> EnemyTier.GREATER.ordinal
            stage >= 3 -> EnemyTier.FALLEN_GUARD.ordinal
            stage >= 2 -> EnemyTier.LESSER.ordinal
            else -> EnemyTier.LESSER.ordinal
        }
        val stageCandidates = nonBosses.filter { it.tier.ordinal <= allowedMaxTierOrdinal }
            .ifEmpty { nonBosses }

        val result = mutableListOf<EnemyTemplate>()
        for (slot in 0 until 5) {
            if (isBossStage && slot == 3 && bosses.isNotEmpty()) {
                // Slot 3 (center back/command) gets the giant 24x24 Boss Daemon/Warlord!
                result.add(bosses[(stage / 5 + slot) % bosses.size])
            } else {
                // Deterministic-yet-varied pick per planet/stage/slot
                val pick = stageCandidates[(stage * 3 + slot * 7 + planet.id.hashCode().and(0xFF)) % stageCandidates.size]
                result.add(pick)
            }
        }
        return result
    }

    /**
     * Computes recommended squad power for a given planet and stage.
     * Used by Warp Skip / 5-Stage Blitz power check (>= 95% recommended power).
     */
    fun recommendedPowerForStage(planet: PlanetConfig, stage: Int): Int {
        val s = stage.coerceAtLeast(1)
        val bossMult = if (s % 5 == 0) 1.25 else 1.0
        val base = 1500.0 + s * 390.0 + s * s * 16.0
        return (base * planet.difficultyMult * bossMult).toInt()
    }
}
