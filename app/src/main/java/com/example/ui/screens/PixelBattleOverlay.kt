package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.game.data.EquipmentData
import com.example.game.data.HeroCatalog
import com.example.game.data.PlanetsData
import com.example.game.model.EnemyFaction
import com.example.game.model.Faction
import com.example.game.model.GameState
import com.example.game.model.HeroCombatArchetype
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate
import com.example.game.model.PixelUnitConfig
import com.example.game.pixel.PixelUnitRenderer.drawPixelUnit
import com.example.game.viewmodel.ActiveFactionAura
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.ProceduralGothicHeroPortrait
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.OrkGreen
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.VoidPurple
import com.example.ui.theme.WaxCrimson
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class BattleUnit(
    val uid: String,
    val name: String,
    val isAlly: Boolean,
    val heroId: String?,
    val enemyId: String?,
    val enemyFaction: EnemyFaction?,
    val isBoss: Boolean,
    val pixelConfig: PixelUnitConfig,
    val archetype: HeroCombatArchetype,
    val slotIndex: Int,
    var x: Float,
    var y: Float,
    val maxHp: Int,
    var hp: Int,
    val atk: Int,
    val def: Int,
    val speed: Float,
    var energy: Float,
    var atkCooldown: Float,
    var shield: Int = 0,
    val critRate: Float = 0.18f,
    val critDmgMult: Float = 1.6f,
    val dodgeChance: Float = 0f,
    val armorPen: Float = 0f,
    val dmgReduction: Float = 0f,
    val lifesteal: Float = 0f,
    val skillDmgMult: Float = 1f,
    val finalDmgMult: Float = 1f,
    val regenPerSecPct: Float = 0f,
    val trueDmgMaxHpPct: Float = 0f,
    var regenAccumSec: Float = 0f,
    var hitFlashSec: Float = 0f,
    var lungeSec: Float = 0f,
    var hookedMark: Boolean = false
)

private data class BattleVfxBeam(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val color: Color,
    val isChainHook: Boolean = false,
    val isSlash: Boolean = false,
    var life: Float = 0.35f
)

private data class BattleDamageNum(
    val text: String,
    var x: Float,
    var y: Float,
    val colorInt: Int,
    var life: Float = 0.85f
)

private data class UltimateCutInBanner(
    val heroTemplate: HeroTemplate,
    val customPortraitUri: String?,
    val skillName: String,
    var remainingSec: Float = 1.45f
)

@Composable
fun PixelBattleOverlay(
    state: GameState,
    activeAuras: List<ActiveFactionAura>,
    onFinish: (victory: Boolean, killedEnemyIds: List<String>) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val planet = remember(state.selectedPlanetId) {
        PlanetsData.byId[state.selectedPlanetId] ?: PlanetsData.allPlanets.first()
    }
    val stage = state.currentPlanetStage
    val isBossStage = stage % 5 == 0

    var speedMult by remember { mutableIntStateOf(1) }
    var battleStatus by remember { mutableStateOf("RUNNING") }
    var calloutBanner by remember {
        mutableStateOf(
            if (isBossStage) "⚠ 警告：【${planet.name} 第${stage}关】高危大魔/首领BOSS降临！"
            else "战团跃迁【${planet.name} 第${stage}关】 · 准备交火！"
        )
    }
    var elapsedBattleSec by remember { mutableFloatStateOf(0f) }
    var screenShakeSec by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var activeCutIn by remember { mutableStateOf<UltimateCutInBanner?>(null) }

    val units = remember { mutableStateListOf<BattleUnit>() }
    val vfxList = remember { mutableStateListOf<BattleVfxBeam>() }
    val dmgNums = remember { mutableStateListOf<BattleDamageNum>() }
    val killedEnemyIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        units.clear()
        vfxList.clear()
        dmgNums.clear()
        killedEnemyIds.clear()

        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(state)
        val armorBonus = activeAuras.find { it.faction == Faction.ASTAR_GUARD }?.let { if (it.tier >= 2) 0.45f else 0.22f } ?: 0f
        val speedBonus = activeAuras.find { it.faction == Faction.COG_CONCLAVE }?.let { if (it.tier >= 2) 0.35f else 0.18f } ?: 0f
        val initEnergy = activeAuras.find { it.faction == Faction.FLAME_OATH }?.let { if (it.tier >= 2) 65f else 35f } ?: 0f
        val hpBonus = (activeAuras.find { it.faction == Faction.IMPERIAL_GUARD }?.let { if (it.tier >= 2) 0.38f else 0.18f } ?: 0f) +
            (bestiary.hpPct / 100.0).toFloat()
        val critBonus = (activeAuras.find { it.faction == Faction.ROGUE_TRADERS }?.let { if (it.tier >= 2) 0.30f else 0.15f } ?: 0f) +
            (bestiary.critPct / 100.0).toFloat()
        val bestiaryAtkMult = 1f + (bestiary.atkPct / 100.0).toFloat()

        // Pre-aggregate Team-wide Equipment Set & Banner Auras from active squad!
        val squadHeroBonuses = state.squadSlots.filterNotNull().associateWith { hid ->
            EquipmentData.computeHeroEquipBonuses(hid, state.equipments)
        }
        val teamBannerAtkPct = squadHeroBonuses.values.sumOf { it.teamAuraAtkPct.toDouble() }.toFloat()
        val teamStartShieldPct = squadHeroBonuses.values.maxOfOrNull { it.teamStartShieldPct } ?: 0f
        val teamFinalDmgBonus = squadHeroBonuses.values.maxOfOrNull { it.teamFinalDmgPct } ?: 0f

        // Allies: slots 0,1 front; 2,3,4 back
        val allyCoords = listOf(0.34f to 0.36f, 0.34f to 0.64f, 0.15f to 0.25f, 0.15f to 0.50f, 0.15f to 0.75f)
        state.squadSlots.forEachIndexed { idx, heroId ->
            if (heroId != null) {
                val t = HeroCatalog.heroById[heroId] ?: return@forEachIndexed
                val inst = state.heroes[heroId] ?: return@forEachIndexed
                val eq = squadHeroBonuses[heroId] ?: EquipmentData.computeHeroEquipBonuses(heroId, state.equipments)

                val powerFactor = 1f + (inst.star - 1) * 0.32f + inst.weaponLevel * 0.08f + inst.equippedOrangeGear * 0.16f
                val maxHp = ((t.baseHp * powerFactor + eq.flatHp) * (1f + hpBonus + eq.hpPct / 100f)).toInt()
                val atk = ((t.baseAtk * powerFactor + eq.flatAtk) * bestiaryAtkMult * (1f + (eq.atkPct + teamBannerAtkPct) / 100f)).toInt()
                val def = ((t.baseDef * powerFactor + eq.flatDef) * (1f + armorBonus + eq.defPct / 100f)).toInt()
                val startShield = eq.shieldValue + (maxHp * (teamStartShieldPct / 100f)).toInt()

                units.add(
                    BattleUnit(
                        uid = "ally_$idx",
                        name = t.name,
                        isAlly = true,
                        heroId = heroId,
                        enemyId = null,
                        enemyFaction = null,
                        isBoss = false,
                        pixelConfig = t.pixelConfig,
                        archetype = t.combatArchetype,
                        slotIndex = idx,
                        x = allyCoords[idx].first,
                        y = allyCoords[idx].second,
                        maxHp = maxHp,
                        hp = maxHp,
                        atk = atk,
                        def = def,
                        speed = t.baseSpeed * (1f + speedBonus + eq.speedPct / 100f),
                        energy = (initEnergy + eq.initEnergy).coerceAtMost(100f),
                        atkCooldown = 0.45f + idx * 0.10f,
                        shield = startShield,
                        critRate = (0.18f + critBonus + eq.critRatePct / 100f).coerceAtMost(0.95f),
                        critDmgMult = 1.6f + eq.critDmgPct / 100f,
                        dodgeChance = (eq.dodgePct / 100f).coerceAtMost(0.55f),
                        armorPen = (eq.armorPenPct / 100f).coerceAtMost(0.85f),
                        dmgReduction = (eq.dmgReductionPct / 100f).coerceAtMost(0.72f),
                        lifesteal = eq.lifestealPct / 100f,
                        skillDmgMult = 1f + eq.skillDmgPct / 100f,
                        finalDmgMult = 1f + (eq.finalDmgPct + teamFinalDmgBonus) / 100f,
                        regenPerSecPct = eq.regenPerSecPct,
                        trueDmgMaxHpPct = eq.trueDmgMaxHpPct
                    )
                )
            }
        }

        // Enemies from Planet Stage Wave Generator (30-enemy roster, Boss every 5th stage!)
        val enemyWave = PlanetsData.generateWaveForStage(planet, stage)
        val enemyCoords = listOf(0.66f to 0.36f, 0.66f to 0.64f, 0.85f to 0.25f, 0.85f to 0.50f, 0.85f to 0.75f)
        val stageScale = (0.78f + (stage - 1) * 0.24f) * planet.difficultyMult
        enemyWave.forEachIndexed { idx, e ->
            val hp = (e.baseHp * stageScale).toInt()
            val atk = (e.baseAtk * stageScale).toInt()
            val def = (e.baseDef * stageScale).toInt()
            units.add(
                BattleUnit(
                    uid = "enemy_$idx",
                    name = e.name,
                    isAlly = false,
                    heroId = null,
                    enemyId = e.id,
                    enemyFaction = e.faction,
                    isBoss = e.tier.isBoss,
                    pixelConfig = e.pixelConfig,
                    archetype = HeroCombatArchetype.STANDARD_MELEE,
                    slotIndex = idx,
                    x = enemyCoords[idx].first,
                    y = enemyCoords[idx].second,
                    maxHp = hp,
                    hp = hp,
                    atk = atk,
                    def = def,
                    speed = e.baseSpeed,
                    energy = 10f,
                    atkCooldown = 0.72f + idx * 0.14f
                )
            )
        }

        // 60 FPS Combat Simulation Loop
        var lastNs = 0L
        var goreHookFired = false
        var hookDragProgress = 0f
        var hookedEnemy: BattleUnit? = null
        var hookStartX = 0f
        var hookStartY = 0f

        while (battleStatus == "RUNNING") {
            withFrameNanos { nowNs ->
                if (lastNs == 0L) lastNs = nowNs
                val rawDt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = nowNs
                frameTick = nowNs
                val dt = rawDt * speedMult
                elapsedBattleSec += dt
                if (screenShakeSec > 0f) screenShakeSec = (screenShakeSec - rawDt).coerceAtLeast(0f)

                activeCutIn?.let { banner ->
                    banner.remainingSec -= rawDt
                    if (banner.remainingSec <= 0f) activeCutIn = null
                }

                // Signature Mechanic: Gore's Physical Chain Hook Drag!
                if (!goreHookFired && elapsedBattleSec >= 0.65f) {
                    val gore = units.find { it.isAlly && it.heroId == "gore" && it.hp > 0 }
                    val squishy = units.filter { !it.isAlly && it.hp > 0 && it.slotIndex >= 2 }.lastOrNull()
                    if (gore != null && squishy != null) {
                        goreHookFired = true
                        hookedEnemy = squishy
                        hookStartX = squishy.x
                        hookStartY = squishy.y
                        squishy.hookedMark = true
                        screenShakeSec = 0.22f
                        calloutBanner = "⚡ 【链锯屠夫·戈尔】发射实体铁链！强拉【${squishy.name}】至前排集火秒杀！"
                        vfxList.add(
                            BattleVfxBeam(gore.x, gore.y, squishy.x, squishy.y, CrimsonBright, isChainHook = true, life = 0.85f)
                        )
                        dmgNums.add(
                            BattleDamageNum("铁链钩杀!", squishy.x, squishy.y - 0.08f, android.graphics.Color.parseColor("#FF3B4D"), 1.25f)
                        )
                    } else {
                        goreHookFired = true
                    }
                }

                hookedEnemy?.let { target ->
                    val gore = units.find { it.isAlly && it.heroId == "gore" }
                    if (gore != null && hookDragProgress < 1f) {
                        hookDragProgress = (hookDragProgress + dt * 2.4f).coerceAtMost(1f)
                        val destX = gore.x + 0.13f
                        val destY = gore.y
                        target.x = hookStartX + (destX - hookStartX) * hookDragProgress
                        target.y = hookStartY + (destY - hookStartY) * hookDragProgress
                    }
                }

                val aliveAllies = units.filter { it.isAlly && it.hp > 0 }
                val aliveEnemies = units.filter { !it.isAlly && it.hp > 0 }

                if (aliveEnemies.isEmpty()) {
                    battleStatus = "VICTORY"
                    calloutBanner = "远征大捷！【${planet.name} 第${stage}关】敌阵全灭！"
                    return@withFrameNanos
                }
                if (aliveAllies.isEmpty()) {
                    battleStatus = "DEFEAT"
                    calloutBanner = "战团力竭撤退 · 强化星级或更换星球阵营克制！"
                    return@withFrameNanos
                }

                units.forEach { u ->
                    if (u.hp <= 0) return@forEach
                    if (u.hitFlashSec > 0f) u.hitFlashSec = (u.hitFlashSec - dt).coerceAtLeast(0f)
                    if (u.lungeSec > 0f) u.lungeSec = (u.lungeSec - dt).coerceAtLeast(0f)

                    // Iron Sanctuary 6-pc Set: 3% MaxHP/sec Regeneration!
                    if (u.regenPerSecPct > 0f && u.hp < u.maxHp) {
                        u.regenAccumSec += dt
                        if (u.regenAccumSec >= 1.0f) {
                            u.regenAccumSec -= 1.0f
                            val regen = (u.maxHp * (u.regenPerSecPct / 100f)).toInt().coerceAtLeast(15)
                            u.hp = (u.hp + regen).coerceAtMost(u.maxHp)
                            dmgNums.add(BattleDamageNum("圣铸+$regen", u.x, u.y - 0.07f, android.graphics.Color.parseColor("#38FF7A"), 0.65f))
                        }
                    }

                    u.atkCooldown -= dt * u.speed
                    if (u.atkCooldown <= 0f) {
                        u.atkCooldown = 1.12f
                        u.lungeSec = 0.20f
                        u.energy = (u.energy + 30f).coerceAtMost(100f)
                        val isUlt = u.energy >= 100f
                        if (isUlt) u.energy = 0f

                        // Trigger Dark Brass Diagonal Cut-in Banner for GOLD & RED Heroes!
                        if (isUlt && u.isAlly && u.heroId != null) {
                            val tpl = HeroCatalog.heroById[u.heroId]
                            if (tpl != null && (tpl.rarity == HeroRarity.GOLD || tpl.rarity == HeroRarity.RED)) {
                                activeCutIn = UltimateCutInBanner(
                                    heroTemplate = tpl,
                                    customPortraitUri = state.heroes[tpl.id]?.customPortraitUri,
                                    skillName = tpl.skills.firstOrNull()?.name ?: "星穹裁决"
                                )
                                screenShakeSec = 0.30f
                            }
                        }

                        // Support Healers
                        if (u.isAlly && isUlt && (u.archetype == HeroCombatArchetype.HEAL_ALL || u.archetype == HeroCombatArchetype.HEAL_SINGLE)) {
                            val healTargets = if (u.archetype == HeroCombatArchetype.HEAL_ALL) aliveAllies
                            else listOfNotNull(aliveAllies.minByOrNull { it.hp.toFloat() / it.maxHp })
                            val healAmt = (u.atk * 2.2f).toInt()
                            healTargets.forEach { ally ->
                                ally.hp = (ally.hp + healAmt).coerceAtMost(ally.maxHp)
                                dmgNums.add(
                                    BattleDamageNum("+$healAmt", ally.x, ally.y - 0.06f, android.graphics.Color.parseColor("#38FF7A"))
                                )
                            }
                            calloutBanner = "✦ 【${u.name}】施放圣焰急救，回复 +$healAmt！"
                            // Seraphina also deals holy fire AOE!
                            if (u.heroId == "seraphina") {
                                aliveEnemies.forEach { enemy ->
                                    val fd = (u.atk * 1.8f).toInt()
                                    enemy.hp = (enemy.hp - fd).coerceAtLeast(0)
                                    enemy.hitFlashSec = 0.16f
                                    if (enemy.hp == 0 && enemy.enemyId != null) killedEnemyIds.add(enemy.enemyId)
                                    dmgNums.add(BattleDamageNum("圣火 -$fd", enemy.x, enemy.y - 0.05f, android.graphics.Color.parseColor("#FF7A2F")))
                                }
                            }
                            return@forEach
                        }

                        // Offensive Combat Resolution
                        val targets = if (u.isAlly) aliveEnemies else aliveAllies
                        val primaryTarget = if (u.isAlly) {
                            when (u.archetype) {
                                HeroCombatArchetype.EXECUTION_ASSASSIN -> targets.minByOrNull { it.hp }
                                HeroCombatArchetype.PERCENT_MELTA -> targets.maxByOrNull { it.maxHp }
                                else -> targets.find { it.hookedMark } ?: targets.minByOrNull { abs(it.x - u.x) }
                            }
                        } else {
                            targets.minByOrNull { it.slotIndex }
                        } ?: return@forEach

                        val isAoeUlt = isUlt && u.isAlly && u.archetype in listOf(
                            HeroCombatArchetype.FROST_NUKE,
                            HeroCombatArchetype.ORBITAL_BEAM,
                            HeroCombatArchetype.BURN_AOE
                        )
                        val affected = if (isAoeUlt) targets.take(3) else listOf(primaryTarget)

                        affected.forEach { target ->
                            // Dodge check from Legs equipment
                            if (target.dodgeChance > 0f && Random.nextFloat() < target.dodgeChance) {
                                dmgNums.add(BattleDamageNum("闪避!", target.x, target.y - 0.06f, android.graphics.Color.parseColor("#66E3FF"), 0.7f))
                                return@forEach
                            }
                            val isTrueDmg = u.heroId == "valdor"
                            val meltaBonus = if (u.archetype == HeroCombatArchetype.PERCENT_MELTA) (target.maxHp * 0.11f) else 0f
                            val bloodSetTrueDmg = if (u.trueDmgMaxHpPct > 0f) (target.maxHp * (u.trueDmgMaxHpPct / 100f)) else 0f
                            val mult = (if (isUlt) 2.35f * u.skillDmgMult else 1.0f) * (if (target.hookedMark) 1.38f else 1.0f)
                            val crit = Random.nextFloat() < (if (u.isAlly) u.critRate else 0.14f)
                            val effectiveDef = if (isTrueDmg) 0f else target.def * (1f - u.armorPen) * 0.34f
                            val baseAfterDef = (u.atk * mult - effectiveDef).coerceAtLeast(u.atk * 0.30f)
                            val scaled = ((baseAfterDef + meltaBonus) * (if (crit) u.critDmgMult else 1f) * u.finalDmgMult)
                            val mitigated = scaled * (1f - target.dmgReduction)
                            var rawDmg = (mitigated + bloodSetTrueDmg).toInt().coerceAtLeast(1)

                            // Void Force-Field Shield & Iron Sanctuary 8pc Team Shield Absorption
                            if (target.shield > 0) {
                                val absorbed = minOf(target.shield, rawDmg)
                                target.shield -= absorbed
                                rawDmg -= absorbed
                            }

                            target.hp = (target.hp - rawDmg).coerceAtLeast(0)
                            target.hitFlashSec = 0.16f
                            if (crit) screenShakeSec = maxOf(screenShakeSec, 0.14f)

                            // Record slain enemy immediately for Bestiary
                            if (!target.isAlly && target.hp == 0 && target.enemyId != null) {
                                killedEnemyIds.add(target.enemyId)
                            }

                            // Lifesteal from Blood Carnage Set / Affixes / Lanbo / Blood Fury
                            val totalVampRate = u.lifesteal +
                                (if (u.archetype == HeroCombatArchetype.LIFESTEAL_CARRY || u.enemyFaction == EnemyFaction.BLOOD_FURY) 0.25f else 0f)
                            if (totalVampRate > 0f && rawDmg > 0) {
                                val vamp = (rawDmg * totalVampRate).toInt().coerceAtLeast(15)
                                u.hp = (u.hp + vamp).coerceAtMost(u.maxHp)
                                dmgNums.add(BattleDamageNum("+$vamp", u.x, u.y - 0.08f, android.graphics.Color.parseColor("#38FF7A"), 0.65f))
                            }

                            // Damage popup color coding: White / Gold Crit / Toxic Green / Fire Orange
                            val (labelText, numColor) = when {
                                u.enemyFaction == EnemyFaction.PLAGUE_ROT || u.enemyFaction == EnemyFaction.STAR_SWARM ->
                                    "剧毒 -$rawDmg" to android.graphics.Color.parseColor("#84CC16")
                                u.archetype == HeroCombatArchetype.BURN_AOE ->
                                    "灼烧 -$rawDmg" to android.graphics.Color.parseColor("#FF7A2F")
                                isTrueDmg && isUlt ->
                                    "真伤 -$rawDmg!" to android.graphics.Color.parseColor("#FFE680")
                                crit ->
                                    "暴击 -$rawDmg!" to android.graphics.Color.parseColor("#FFD25A")
                                else ->
                                    "-$rawDmg" to android.graphics.Color.WHITE
                            }
                            dmgNums.add(
                                BattleDamageNum(
                                    text = labelText,
                                    x = target.x + (Random.nextFloat() - 0.5f) * 0.05f,
                                    y = target.y - 0.05f,
                                    colorInt = numColor
                                )
                            )

                            val beamColor = when {
                                !u.isAlly -> u.enemyFaction?.themeColor ?: CrimsonBright
                                u.archetype == HeroCombatArchetype.FROST_NUKE -> FrostCyan
                                u.archetype == HeroCombatArchetype.ORBITAL_BEAM -> CrtGreen
                                u.archetype == HeroCombatArchetype.BURN_AOE -> FlameOrange
                                else -> BrassBright
                            }
                            vfxList.add(
                                BattleVfxBeam(
                                    startX = u.x,
                                    startY = u.y,
                                    endX = target.x,
                                    endY = target.y,
                                    color = beamColor,
                                    isSlash = u.archetype in listOf(
                                        HeroCombatArchetype.STANDARD_MELEE,
                                        HeroCombatArchetype.LIFESTEAL_CARRY,
                                        HeroCombatArchetype.HOOK_TANK,
                                        HeroCombatArchetype.EXECUTION_ASSASSIN
                                    ),
                                    life = if (isUlt) 0.42f else 0.24f
                                )
                            )
                        }

                        if (isUlt && u.isAlly) {
                            calloutBanner = "✦ 【${u.name}】释放核心必杀技，重创敌阵！"
                        }
                    }
                }

                val vIter = vfxList.iterator()
                while (vIter.hasNext()) {
                    val v = vIter.next()
                    v.life -= dt
                    if (v.life <= 0f) vIter.remove()
                }
                val nIter = dmgNums.iterator()
                while (nIter.hasNext()) {
                    val n = nIter.next()
                    n.y -= dt * 0.11f
                    n.life -= dt
                    if (n.life <= 0f) nIter.remove()
                }
            }
        }
    }

    val pixelPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = false
            textSize = 25f
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(2f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }

    // Micro screen shake offset on crit / ult
    val shakeX = if (screenShakeSec > 0f) (sin(elapsedBattleSec * 120f) * 8f).roundToInt() else 0
    val shakeY = if (screenShakeSec > 0f) (sin(elapsedBattleSec * 95f) * 5f).roundToInt() else 0

    Surface(modifier = Modifier.fillMaxSize(), color = ObsidianHull) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaxSealBadge(text = if (isBossStage) "BOSS 第${stage}关" else "第 ${stage} 关")
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = planet.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassBright
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClickableChip(
                        label = "${speedMult}x",
                        selected = speedMult == 2,
                        accent = CrtGreen,
                        onClick = { speedMult = if (speedMult == 1) 2 else 1 },
                        testTag = "battle_speed_toggle"
                    )
                    ClickableChip(
                        label = "撤退",
                        selected = false,
                        accent = CrimsonBright,
                        onClick = onClose,
                        testTag = "battle_retreat_button"
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            CrtTerminalBox {
                Text(
                    text = "> $calloutBanner",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrtGreen
                )
            }

            Spacer(Modifier.height(8.dp))

            // Main Pixel Combat Canvas with Micro-Shake + Diagonal Ultimate Cut-in Banner!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .offset { IntOffset(shakeX, shakeY) }
                    .border(BorderStroke(1.5.dp, BrassGold), RoundedCornerShape(6.dp))
                    .background(Color(0xFF0A0D13), RoundedCornerShape(6.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("pixel_battle_canvas")
                ) {
                    val animFrame = (elapsedBattleSec * 3.5f).toInt()
                    val unusedTick = frameTick
                    val w = size.width
                    val h = size.height

                    // Planet-tinted gothic combat floor
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF080A10), Color(0xFF151924), Color(0xFF1A1417))
                        )
                    )
                    for (gx in 1..7) {
                        drawLine(BrassDim.copy(alpha = 0.16f), Offset(w * gx / 8f, 0f), Offset(w * gx / 8f, h), 1f)
                    }
                    drawLine(
                        color = WaxCrimson.copy(alpha = 0.45f),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )

                    val spriteScale = (w / 118f).coerceIn(2.9f, 4.6f)

                    units.forEach { u ->
                        if (u.hp <= 0) return@forEach
                        val ux = u.x * w
                        val uy = u.y * h
                        val lungeDir = if (u.isAlly) 1f else -1f
                        val lungePx = if (u.lungeSec > 0f) lungeDir * 18f * (u.lungeSec / 0.20f) else 0f

                        drawOval(
                            color = Color.Black.copy(alpha = 0.55f),
                            topLeft = Offset(ux - 24f, uy + 24f),
                            size = Size(48f, 12f)
                        )
                        if (u.hookedMark) {
                            drawCircle(CrimsonBright.copy(alpha = 0.78f), 34f, Offset(ux, uy), style = Stroke(3f))
                        }

                        drawPixelUnit(
                            config = u.pixelConfig,
                            centerX = ux,
                            centerY = uy,
                            pixelScale = spriteScale,
                            frame = animFrame,
                            flipHorizontal = !u.isAlly,
                            lungeOffsetPx = lungePx,
                            hitFlashWhite = u.hitFlashSec > 0f,
                            animPhaseSec = elapsedBattleSec
                        )

                        // HP & Energy bars
                        val barW = if (u.isBoss) 72f else 52f
                        val barY = if (u.isBoss) uy - 54f else uy - 42f
                        val barLeft = ux - barW / 2f
                        val hpRatio = (u.hp.toFloat() / u.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                        drawRect(Color(0xFF1A1D24), Offset(barLeft, barY), Size(barW, 7f))
                        drawRect(
                            color = if (u.isAlly) CrtGreen else if (u.isBoss) FlameOrange else CrimsonBright,
                            topLeft = Offset(barLeft, barY),
                            size = Size(barW * hpRatio, 7f)
                        )
                        if (u.isAlly) {
                            drawRect(Color(0xFF12151C), Offset(barLeft, barY + 9f), Size(barW, 4f))
                            drawRect(BrassBright, Offset(barLeft, barY + 9f), Size(barW * (u.energy / 100f).coerceIn(0f, 1f), 4f))
                        }
                    }

                    // Beams, Slashes & Gore's Heavy Iron Hook Chain
                    vfxList.forEach { v ->
                        val p1 = Offset(v.startX * w, v.startY * h)
                        val p2 = Offset(v.endX * w, v.endY * h)
                        if (v.isChainHook) {
                            drawLine(BrassBright, p1, p2, strokeWidth = 8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 6f)))
                            drawLine(CrimsonBright, p1, p2, strokeWidth = 3f)
                            drawCircle(CrimsonBright, radius = 14f, center = p2)
                        } else if (v.isSlash) {
                            drawArc(
                                color = v.color,
                                startAngle = -60f,
                                sweepAngle = 120f,
                                useCenter = false,
                                topLeft = Offset(p2.x - 36f, p2.y - 36f),
                                size = Size(72f, 72f),
                                style = Stroke(width = 9f, cap = StrokeCap.Round)
                            )
                        } else {
                            drawLine(v.color.copy(alpha = 0.4f), p1, p2, strokeWidth = 10f)
                            drawLine(v.color, p1, p2, strokeWidth = 3.5f)
                        }
                    }

                    // Pixel Damage Popups
                    dmgNums.forEach { dn ->
                        pixelPaint.color = dn.colorInt
                        pixelPaint.alpha = (dn.life.coerceIn(0f, 1f) * 255).toInt()
                        drawContext.canvas.nativeCanvas.drawText(dn.text, dn.x * w, dn.y * h, pixelPaint)
                    }
                }

                // Dark Brass Diagonal Cut-in Ultimate Banner for Gold / Red Heroes!
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeCutIn != null,
                    enter = slideInHorizontally { -it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    activeCutIn?.let { cut ->
                        val isRed = cut.heroTemplate.rarity == HeroRarity.RED
                        val borderCol = if (isRed) CrimsonBright else BrassBright
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ObsidianHull.copy(alpha = 0.96f),
                                            if (isRed) CrimsonDark.copy(alpha = 0.94f) else Color(0xFF3A2A12).copy(alpha = 0.94f),
                                            ObsidianHull.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                                .border(BorderStroke(2.dp, borderCol))
                        ) {
                            // Diagonal gothic slash accent
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val slash = Path().apply {
                                    moveTo(size.width * 0.25f, 0f)
                                    lineTo(size.width * 0.34f, 0f)
                                    lineTo(size.width * 0.24f, size.height)
                                    lineTo(size.width * 0.15f, size.height)
                                    close()
                                }
                                drawPath(slash, color = borderCol.copy(alpha = 0.22f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(2.dp, borderCol, RoundedCornerShape(6.dp))
                                ) {
                                    when {
                                        !cut.customPortraitUri.isNullOrBlank() -> AsyncImage(
                                            model = cut.customPortraitUri,
                                            contentDescription = cut.heroTemplate.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        cut.heroTemplate.portraitDrawableRes != null -> Image(
                                            painter = painterResource(cut.heroTemplate.portraitDrawableRes),
                                            contentDescription = cut.heroTemplate.name,
                                            contentScale = ContentScale.Crop,
                                            alignment = Alignment.TopCenter,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        else -> ProceduralGothicHeroPortrait(
                                            template = cut.heroTemplate,
                                            haloAngle = 45f,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    WaxSealBadge(text = if (isRed) "✦ 超凡奥义 · RED CUT-IN ✦" else "✦ 传说必杀 · GOLD CUT-IN ✦")
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = cut.skillName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = borderCol
                                    )
                                    Text(
                                        text = "${cut.heroTemplate.name} · ${cut.heroTemplate.quote}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                        color = Parchment,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Victory / Defeat Overlay
                if (battleStatus != "RUNNING") {
                    val isWin = battleStatus == "VICTORY"
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianHull.copy(alpha = 0.80f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .padding(12.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = SteelPlate,
                            border = BorderStroke(2.dp, if (isWin) BrassGold else CrimsonBright)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                WaxSealBadge(text = if (isWin) "远征凯旋" else "战线溃败")
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (isWin) "${planet.name} 第${stage}关告破！" else "第${stage}关遭遇强敌阻击",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isWin) BrassBright else CrimsonBright
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isWin) {
                                        "本次肃清敌人 ${killedEnemyIds.size} 名已记入【肃清图鉴】！触发星球特产：${planet.specialty.label}"
                                    } else {
                                        "已记录击杀 ${killedEnemyIds.size} 名敌军。建议升星、穿橙装或切换阵营星球发育！"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Parchment
                                )
                                Spacer(Modifier.height(14.dp))
                                GothicActionButton(
                                    text = if (isWin) "凯旋结算并领取特产" else "确认战报（查看破局援敕）",
                                    onClick = {
                                        onFinish(isWin, killedEnemyIds.toList())
                                        onClose()
                                    },
                                    isCrimson = !isWin,
                                    testTag = "battle_confirm_result_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "特产: ${planet.specialty.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrassGold
                )
                if (battleStatus == "RUNNING") {
                    ClickableChip(
                        label = "模拟卡关战败",
                        selected = false,
                        accent = WaxCrimson,
                        onClick = { battleStatus = "DEFEAT" },
                        testTag = "battle_simulate_defeat_button"
                    )
                }
            }
        }
    }
}
