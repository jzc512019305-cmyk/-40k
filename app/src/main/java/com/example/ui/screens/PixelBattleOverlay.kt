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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.example.game.data.ShipBarrageType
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
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.VoidPurple
import com.example.ui.theme.WaxCrimson
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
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
    val factionColor: Color,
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
    val isHuge: Boolean = false,
    var life: Float = 0.90f
)

private enum class FullScreenFxType {
    FROST_STORM,        // Cassius
    GOLDEN_GREATSWORD,  // Valdor
    CRIMSON_CROSS_SLASH,// Lanbo
    SERAPH_METEORS,     // Seraphina
    ORBITAL_PLASMA,     // Cawlton
    CHAIN_SHOCKWAVE,    // Gore
    ARCANE_BURST,       // Other Purple/Gold/Red
    CRUISER_BROADSIDE,  // Dauntless Cruiser 10s
    MACRO_CANNON_BARRAGE // Celestial Glory 8s
}

private data class FullScreenFx(
    val type: FullScreenFxType,
    val casterX: Float,
    val casterY: Float,
    val accentColor: Color,
    var remainingSec: Float = 0.95f,
    val totalSec: Float = 0.95f
)

private data class UltimateCutInBanner(
    val heroTemplate: HeroTemplate,
    val customPortraitUri: String?,
    val skillName: String,
    val casterUid: String,
    var remainingSec: Float = 1.35f
)

@Composable
fun PixelBattleOverlay(
    state: GameState,
    activeAuras: List<ActiveFactionAura>,
    onFinish: (victory: Boolean, killedEnemyIds: List<String>) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val density = LocalDensity.current
    val normalUnitPx = with(density) { 76.dp.toPx() }
    val bossUnitPx = with(density) { 104.dp.toPx() }
    val shakeMaxPx = with(density) { 13.dp.toPx() }

    val planet = remember(state.selectedPlanetId) {
        PlanetsData.byId[state.selectedPlanetId] ?: PlanetsData.allPlanets.first()
    }
    val stage = state.currentPlanetStage
    val isBossStage = stage % 5 == 0
    val fleet = state.fleetBonuses

    var speedMult by remember { mutableIntStateOf(1) }
    var battleStatus by remember { mutableStateOf("RUNNING") }
    var calloutBanner by remember {
        mutableStateOf(
            if (isBossStage) "⚠ 警告：【${planet.name} 第${stage}关】高危大魔/首领BOSS降临！"
            else "战团跃迁【${planet.name} 第${stage}关】 · 旗舰【${fleet.activeShip.shortName}】轨道支援就绪！"
        )
    }
    var elapsedBattleSec by remember { mutableFloatStateOf(0f) }
    var hitStopSec by remember { mutableFloatStateOf(0f) }
    var screenShakeSec by remember { mutableFloatStateOf(0f) }
    var screenShakeAmp by remember { mutableFloatStateOf(0.6f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var activeCutIn by remember { mutableStateOf<UltimateCutInBanner?>(null) }

    val units = remember { mutableStateListOf<BattleUnit>() }
    val vfxList = remember { mutableStateListOf<BattleVfxBeam>() }
    val fullFxList = remember { mutableStateListOf<FullScreenFx>() }
    val dmgNums = remember { mutableStateListOf<BattleDamageNum>() }
    val killedEnemyIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        units.clear()
        vfxList.clear()
        fullFxList.clear()
        dmgNums.clear()
        killedEnemyIds.clear()

        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(state)
        val armorBonus = (activeAuras.find { it.faction == Faction.ASTAR_GUARD }?.let { if (it.tier >= 2) 0.45f else 0.22f } ?: 0f) +
            (fleet.teamHpDefPct / 100.0).toFloat()
        val speedBonus = activeAuras.find { it.faction == Faction.COG_CONCLAVE }?.let { if (it.tier >= 2) 0.35f else 0.18f } ?: 0f
        val initEnergy = activeAuras.find { it.faction == Faction.FLAME_OATH }?.let { if (it.tier >= 2) 65f else 35f } ?: 0f
        val hpBonus = (activeAuras.find { it.faction == Faction.IMPERIAL_GUARD }?.let { if (it.tier >= 2) 0.38f else 0.18f } ?: 0f) +
            (bestiary.hpPct / 100.0).toFloat() + (fleet.teamHpDefPct / 100.0).toFloat()
        val critBonus = (activeAuras.find { it.faction == Faction.ROGUE_TRADERS }?.let { if (it.tier >= 2) 0.30f else 0.15f } ?: 0f) +
            (bestiary.critPct / 100.0).toFloat()
        val atkMult = 1f + ((bestiary.atkPct + fleet.teamAtkPct) / 100.0).toFloat()

        val squadHeroBonuses = state.squadSlots.filterNotNull().associateWith { hid ->
            EquipmentData.computeHeroEquipBonuses(hid, state.equipments)
        }
        val teamBannerAtkPct = squadHeroBonuses.values.sumOf { it.teamAuraAtkPct.toDouble() }.toFloat()
        val teamStartShieldPct = squadHeroBonuses.values.maxOfOrNull { it.teamStartShieldPct } ?: 0f
        val teamFinalDmgBonus = (squadHeroBonuses.values.maxOfOrNull { it.teamFinalDmgPct } ?: 0f) + fleet.teamFinalDmgPct.toFloat()

        // 2.5D Depth-Staggered Formation (front 2 lower/forward, back 3 higher/staggered so 76dp sprites never overlap HP bars!)
        val allyCoords = listOf(
            0.35f to 0.44f, // Front 1
            0.33f to 0.76f, // Front 2
            0.13f to 0.28f, // Back 1
            0.16f to 0.56f, // Back 2
            0.12f to 0.84f  // Back 3
        )
        state.squadSlots.forEachIndexed { idx, heroId ->
            if (heroId != null) {
                val t = HeroCatalog.heroById[heroId] ?: return@forEachIndexed
                val inst = state.heroes[heroId] ?: return@forEachIndexed
                val eq = squadHeroBonuses[heroId] ?: EquipmentData.computeHeroEquipBonuses(heroId, state.equipments)

                val powerFactor = 1f + (inst.star - 1) * 0.32f + inst.weaponLevel * 0.08f
                val maxHp = ((t.baseHp * powerFactor + eq.flatHp) * (1f + hpBonus + eq.hpPct / 100f)).toInt()
                val atk = ((t.baseAtk * powerFactor + eq.flatAtk) * atkMult * (1f + (eq.atkPct + teamBannerAtkPct) / 100f)).toInt()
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
                        factionColor = t.faction.badgeColor,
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
                        atkCooldown = 0.42f + idx * 0.11f,
                        shield = startShield,
                        critRate = (0.18f + critBonus + eq.critRatePct / 100f).coerceAtMost(0.95f),
                        critDmgMult = 1.6f + (eq.critDmgPct + fleet.teamCritDmgPct.toFloat()) / 100f,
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

        // Enemies with staggered 2.5D coordinates (BOSS centered slightly proud on right!)
        val enemyWave = PlanetsData.generateWaveForStage(planet, stage)
        val enemyCoords = listOf(
            0.65f to 0.44f,
            0.67f to 0.76f,
            0.87f to 0.28f,
            0.84f to 0.56f,
            0.88f to 0.84f
        )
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
                    factionColor = e.faction.themeColor,
                    isBoss = e.tier.isBoss,
                    pixelConfig = e.pixelConfig,
                    archetype = HeroCombatArchetype.STANDARD_MELEE,
                    slotIndex = idx,
                    x = if (e.tier.isBoss) 0.78f else enemyCoords[idx].first,
                    y = if (e.tier.isBoss) 0.54f else enemyCoords[idx].second,
                    maxHp = hp,
                    hp = hp,
                    atk = atk,
                    def = def,
                    speed = e.baseSpeed,
                    energy = 10f,
                    atkCooldown = 0.70f + idx * 0.14f
                )
            )
        }

        // 60 FPS Combat Loop with Hit-stop & Ship Orbital Barrages
        var lastNs = 0L
        var goreHookFired = false
        var hookDragProgress = 0f
        var hookedEnemy: BattleUnit? = null
        var hookStartX = 0f
        var hookStartY = 0f
        var shipBarrageAcc = 0f

        while (battleStatus == "RUNNING") {
            withFrameNanos { nowNs ->
                if (lastNs == 0L) lastNs = nowNs
                val rawDt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = nowNs
                frameTick = nowNs

                if (screenShakeSec > 0f) screenShakeSec = (screenShakeSec - rawDt).coerceAtLeast(0f)

                activeCutIn?.let { banner ->
                    banner.remainingSec -= rawDt
                    if (banner.remainingSec <= 0f) activeCutIn = null
                }

                // Update full-screen FX even during hit-stop for dramatic visual pop
                val fxIter = fullFxList.iterator()
                while (fxIter.hasNext()) {
                    val fx = fxIter.next()
                    fx.remainingSec -= rawDt
                    if (fx.remainingSec <= 0f) fxIter.remove()
                }

                // 0.5s Dark-Screen Hit-Stop pauses unit action timers!
                if (hitStopSec > 0f) {
                    hitStopSec = (hitStopSec - rawDt).coerceAtLeast(0f)
                    return@withFrameNanos
                }

                val dt = rawDt * speedMult
                elapsedBattleSec += dt

                // Ship Orbital Bombardment Support (Cruiser 10s / Golden Battleship 8s)
                if (fleet.barrageType != ShipBarrageType.NONE) {
                    shipBarrageAcc += dt
                    val interval = if (fleet.barrageType == ShipBarrageType.ORBITAL_MACRO_CANNON_8S) 8.0f else 10.0f
                    if (shipBarrageAcc >= interval) {
                        shipBarrageAcc -= interval
                        val aliveEnemiesNow = units.filter { !it.isAlly && it.hp > 0 }
                        val teamAvgAtk = units.filter { it.isAlly }.map { it.atk }.average().toFloat().coerceAtLeast(180f)
                        if (aliveEnemiesNow.isNotEmpty()) {
                            val isBattleship = fleet.barrageType == ShipBarrageType.ORBITAL_MACRO_CANNON_8S
                            val dmgMult = if (isBattleship) 3.4f else 2.2f
                            fullFxList.add(
                                FullScreenFx(
                                    type = if (isBattleship) FullScreenFxType.MACRO_CANNON_BARRAGE else FullScreenFxType.CRUISER_BROADSIDE,
                                    casterX = 0.5f,
                                    casterY = 0.1f,
                                    accentColor = if (isBattleship) BrassBright else FlameOrange,
                                    remainingSec = 1.1f,
                                    totalSec = 1.1f
                                )
                            )
                            screenShakeSec = 0.42f
                            screenShakeAmp = if (isBattleship) 1.0f else 0.78f
                            calloutBanner = if (isBattleship) {
                                "★ 旗舰【苍穹荣光级】发射【轨道宏炮齐射】毁灭性轰炸敌方全体！"
                            } else {
                                "⚔ 旗舰【无畏火炮巡洋舰】发动【巡洋舰主炮齐射】覆盖炮击全体敌军！"
                            }
                            aliveEnemiesNow.forEach { e ->
                                val barrageDmg = (teamAvgAtk * dmgMult).toInt().coerceAtLeast(120)
                                e.hp = (e.hp - barrageDmg).coerceAtLeast(0)
                                e.hitFlashSec = 0.22f
                                if (e.hp == 0 && e.enemyId != null) killedEnemyIds.add(e.enemyId)
                                dmgNums.add(
                                    BattleDamageNum(
                                        text = if (isBattleship) "宏炮 -$barrageDmg!" else "主炮 -$barrageDmg!",
                                        x = e.x,
                                        y = e.y - 0.08f,
                                        colorInt = if (isBattleship) android.graphics.Color.parseColor("#FFE566") else android.graphics.Color.parseColor("#FF8C32"),
                                        isHuge = true,
                                        life = 1.15f
                                    )
                                )
                            }
                        }
                    }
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
                        screenShakeSec = 0.28f
                        screenShakeAmp = 0.75f
                        calloutBanner = "⚡ 【链锯屠夫·戈尔】甩出带火花铁链！强拉【${squishy.name}】至前排集火秒杀！"
                        vfxList.add(BattleVfxBeam(gore.x, gore.y, squishy.x, squishy.y, CrimsonBright, isChainHook = true, life = 0.90f))
                        fullFxList.add(FullScreenFx(FullScreenFxType.CHAIN_SHOCKWAVE, gore.x, gore.y, CrimsonBright, 0.75f, 0.75f))
                        dmgNums.add(BattleDamageNum("铁链钩杀!", squishy.x, squishy.y - 0.10f, android.graphics.Color.parseColor("#FF3B4D"), isHuge = true, life = 1.25f))
                    } else {
                        goreHookFired = true
                    }
                }

                hookedEnemy?.let { target ->
                    val gore = units.find { it.isAlly && it.heroId == "gore" }
                    if (gore != null && hookDragProgress < 1f) {
                        hookDragProgress = (hookDragProgress + dt * 2.4f).coerceAtMost(1f)
                        val destX = gore.x + 0.16f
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
                    calloutBanner = "战团力竭撤退 · 强化星级、装备或升级旗舰！"
                    return@withFrameNanos
                }

                units.forEach { u ->
                    if (u.hp <= 0) return@forEach
                    if (u.hitFlashSec > 0f) u.hitFlashSec = (u.hitFlashSec - dt).coerceAtLeast(0f)
                    if (u.lungeSec > 0f) u.lungeSec = (u.lungeSec - dt).coerceAtLeast(0f)

                    if (u.regenPerSecPct > 0f && u.hp < u.maxHp) {
                        u.regenAccumSec += dt
                        if (u.regenAccumSec >= 1.0f) {
                            u.regenAccumSec -= 1.0f
                            val regen = (u.maxHp * (u.regenPerSecPct / 100f)).toInt().coerceAtLeast(15)
                            u.hp = (u.hp + regen).coerceAtMost(u.maxHp)
                            dmgNums.add(BattleDamageNum("圣铸+$regen", u.x, u.y - 0.08f, android.graphics.Color.parseColor("#38FF7A"), life = 0.65f))
                        }
                    }

                    u.atkCooldown -= dt * u.speed
                    if (u.atkCooldown <= 0f) {
                        u.atkCooldown = 1.12f
                        u.lungeSec = 0.22f
                        u.energy = (u.energy + 32f).coerceAtMost(100f)
                        val isUlt = u.energy >= 100f
                        if (isUlt) u.energy = 0f

                        // Cinema-Grade Hit-Stop + Cut-in Banner + Hero-Specific Full-Screen Particle FX for Purple / Gold / Red!
                        if (isUlt && u.isAlly && u.heroId != null) {
                            val tpl = HeroCatalog.heroById[u.heroId]
                            if (tpl != null && tpl.rarity in listOf(HeroRarity.PURPLE, HeroRarity.GOLD, HeroRarity.RED)) {
                                val artPath = state.customArtPaths["hero_${tpl.id}"] ?: state.heroes[tpl.id]?.customPortraitUri
                                activeCutIn = UltimateCutInBanner(
                                    heroTemplate = tpl,
                                    customPortraitUri = artPath,
                                    skillName = tpl.skills.firstOrNull()?.name ?: "星穹裁决",
                                    casterUid = u.uid
                                )
                                hitStopSec = if (tpl.rarity == HeroRarity.PURPLE) 0.32f else 0.50f
                                screenShakeSec = 0.40f
                                screenShakeAmp = if (tpl.rarity == HeroRarity.RED) 1.0f else if (tpl.rarity == HeroRarity.GOLD) 0.85f else 0.65f
                                val fxType = when (tpl.id) {
                                    "cassius" -> FullScreenFxType.FROST_STORM
                                    "valdor" -> FullScreenFxType.GOLDEN_GREATSWORD
                                    "lanbo" -> FullScreenFxType.CRIMSON_CROSS_SLASH
                                    "seraphina" -> FullScreenFxType.SERAPH_METEORS
                                    "cawlton" -> FullScreenFxType.ORBITAL_PLASMA
                                    "gore" -> FullScreenFxType.CHAIN_SHOCKWAVE
                                    else -> FullScreenFxType.ARCANE_BURST
                                }
                                fullFxList.add(
                                    FullScreenFx(
                                        type = fxType,
                                        casterX = u.x,
                                        casterY = u.y,
                                        accentColor = tpl.rarity.color,
                                        remainingSec = 1.05f,
                                        totalSec = 1.05f
                                    )
                                )
                            }
                        }

                        // Support Healers
                        if (u.isAlly && isUlt && (u.archetype == HeroCombatArchetype.HEAL_ALL || u.archetype == HeroCombatArchetype.HEAL_SINGLE)) {
                            val healTargets = if (u.archetype == HeroCombatArchetype.HEAL_ALL) aliveAllies
                            else listOfNotNull(aliveAllies.minByOrNull { it.hp.toFloat() / it.maxHp })
                            val healAmt = (u.atk * 2.3f).toInt()
                            healTargets.forEach { ally ->
                                ally.hp = (ally.hp + healAmt).coerceAtMost(ally.maxHp)
                                dmgNums.add(BattleDamageNum("+$healAmt", ally.x, ally.y - 0.08f, android.graphics.Color.parseColor("#38FF7A"), isHuge = true))
                            }
                            calloutBanner = "✦ 【${u.name}】展开炽天使圣翼，全队回复 +$healAmt！"
                            if (u.heroId == "seraphina") {
                                aliveEnemies.forEach { enemy ->
                                    val fd = (u.atk * 2.1f).toInt()
                                    enemy.hp = (enemy.hp - fd).coerceAtLeast(0)
                                    enemy.hitFlashSec = 0.20f
                                    if (enemy.hp == 0 && enemy.enemyId != null) killedEnemyIds.add(enemy.enemyId)
                                    dmgNums.add(BattleDamageNum("圣火陨石 -$fd!", enemy.x, enemy.y - 0.07f, android.graphics.Color.parseColor("#FF7A2F"), isHuge = true))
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

                        val isAoeUlt = isUlt && u.isAlly && (u.archetype in listOf(
                            HeroCombatArchetype.FROST_NUKE,
                            HeroCombatArchetype.ORBITAL_BEAM,
                            HeroCombatArchetype.BURN_AOE
                        ) || u.heroId in listOf("valdor", "lanbo", "cassius", "cawlton"))
                        val affected = if (isAoeUlt) targets.take(5) else listOf(primaryTarget)

                        affected.forEach { target ->
                            if (target.dodgeChance > 0f && Random.nextFloat() < target.dodgeChance) {
                                dmgNums.add(BattleDamageNum("闪避!", target.x, target.y - 0.08f, android.graphics.Color.parseColor("#66E3FF"), life = 0.7f))
                                return@forEach
                            }
                            val isTrueDmg = u.heroId == "valdor"
                            val meltaBonus = if (u.archetype == HeroCombatArchetype.PERCENT_MELTA) (target.maxHp * 0.11f) else 0f
                            val bloodSetTrueDmg = if (u.trueDmgMaxHpPct > 0f) (target.maxHp * (u.trueDmgMaxHpPct / 100f)) else 0f
                            val mult = (if (isUlt) 2.55f * u.skillDmgMult else 1.0f) * (if (target.hookedMark) 1.38f else 1.0f)
                            val crit = Random.nextFloat() < (if (u.isAlly) u.critRate else 0.14f)
                            val effectiveDef = if (isTrueDmg) 0f else target.def * (1f - u.armorPen) * 0.34f
                            val baseAfterDef = (u.atk * mult - effectiveDef).coerceAtLeast(u.atk * 0.30f)
                            val scaled = ((baseAfterDef + meltaBonus) * (if (crit) u.critDmgMult else 1f) * u.finalDmgMult)
                            val mitigated = scaled * (1f - target.dmgReduction)
                            var rawDmg = (mitigated + bloodSetTrueDmg).toInt().coerceAtLeast(1)

                            if (target.shield > 0) {
                                val absorbed = minOf(target.shield, rawDmg)
                                target.shield -= absorbed
                                rawDmg -= absorbed
                            }

                            target.hp = (target.hp - rawDmg).coerceAtLeast(0)
                            target.hitFlashSec = 0.18f
                            if (crit) {
                                screenShakeSec = maxOf(screenShakeSec, 0.16f)
                                screenShakeAmp = maxOf(screenShakeAmp, 0.6f)
                            }

                            if (!target.isAlly && target.hp == 0 && target.enemyId != null) {
                                killedEnemyIds.add(target.enemyId)
                            }

                            val totalVampRate = u.lifesteal +
                                (if (u.archetype == HeroCombatArchetype.LIFESTEAL_CARRY || u.enemyFaction == EnemyFaction.BLOOD_FURY) 0.25f else 0f)
                            if (totalVampRate > 0f && rawDmg > 0) {
                                val vamp = (rawDmg * totalVampRate).toInt().coerceAtLeast(15)
                                u.hp = (u.hp + vamp).coerceAtMost(u.maxHp)
                                dmgNums.add(BattleDamageNum("+$vamp", u.x, u.y - 0.09f, android.graphics.Color.parseColor("#38FF7A"), life = 0.65f))
                            }

                            val (labelText, numColor) = when {
                                u.enemyFaction == EnemyFaction.PLAGUE_ROT || u.enemyFaction == EnemyFaction.STAR_SWARM ->
                                    "剧毒 -$rawDmg" to android.graphics.Color.parseColor("#84CC16")
                                u.archetype == HeroCombatArchetype.BURN_AOE ->
                                    "灼烧 -$rawDmg" to android.graphics.Color.parseColor("#FF7A2F")
                                isTrueDmg && isUlt ->
                                    "裁决 -$rawDmg!" to android.graphics.Color.parseColor("#FFE680")
                                crit ->
                                    "暴击 -$rawDmg!" to android.graphics.Color.parseColor("#FFD25A")
                                else ->
                                    "-$rawDmg" to android.graphics.Color.WHITE
                            }
                            dmgNums.add(
                                BattleDamageNum(
                                    text = labelText,
                                    x = target.x + (Random.nextFloat() - 0.5f) * 0.06f,
                                    y = target.y - 0.07f,
                                    colorInt = numColor,
                                    isHuge = isUlt || crit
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
                                    life = if (isUlt) 0.45f else 0.25f
                                )
                            )
                        }

                        if (isUlt && u.isAlly) {
                            calloutBanner = "✦ 【${u.name}】释放核心必杀奥义，撼动虚空战线！"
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
                    n.y -= dt * 0.10f
                    n.life -= dt
                    if (n.life <= 0f) nIter.remove()
                }
            }
        }
    }

    val pixelPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = false
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(3f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }

    // Damped 8-14dp Screen Shake
    val shakeDecay = (screenShakeSec / 0.42f).coerceIn(0f, 1f)
    val shakeX = if (screenShakeSec > 0f) (sin(frameTick * 0.00000011f) * shakeMaxPx * screenShakeAmp * shakeDecay).roundToInt() else 0
    val shakeY = if (screenShakeSec > 0f) (cos(frameTick * 0.00000009f) * shakeMaxPx * 0.65f * screenShakeAmp * shakeDecay).roundToInt() else 0

    Surface(modifier = Modifier.fillMaxSize(), color = ObsidianHull) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaxSealBadge(text = if (isBossStage) "BOSS 第${stage}关" else "第 $stage 关")
                    Spacer(Modifier.width(7.dp))
                    Text(planet.name, style = MaterialTheme.typography.titleMedium, color = BrassBright)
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
                Text(text = "> $calloutBanner", style = MaterialTheme.typography.labelSmall, color = CrtGreen)
            }

            Spacer(Modifier.height(8.dp))

            // Expanded Large-Scale 5v5 Battle Canvas (min 360.dp!) + Cinema Hit-Stop + Cut-In Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 360.dp)
                    .offset { IntOffset(shakeX, shakeY) }
                    .border(BorderStroke(1.5.dp, BrassGold), RoundedCornerShape(6.dp))
                    .background(Color(0xFF0A0D13), RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("pixel_battle_canvas")
                ) {
                    val animFrame = (elapsedBattleSec * 3.8f).toInt()
                    val unusedTick = frameTick
                    val w = size.width
                    val h = size.height

                    // Gothic deck / planet surface floor with 2.5D perspective grid
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF07090F), Color(0xFF141824), Color(0xFF1D161A))
                        )
                    )
                    for (gx in 1..7) {
                        drawLine(BrassDim.copy(alpha = 0.14f), Offset(w * gx / 8f, 0f), Offset(w * gx / 8f, h), 1f)
                    }
                    for (gy in 1..4) {
                        drawLine(BrassDim.copy(alpha = 0.10f), Offset(0f, h * gy / 5f), Offset(w, h * gy / 5f), 1f)
                    }
                    drawLine(
                        color = WaxCrimson.copy(alpha = 0.45f),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )

                    // Hit-stop 65% dark overlay (dim battlefield behind spotlighted caster)
                    if (hitStopSec > 0f) {
                        drawRect(Color.Black.copy(alpha = 0.65f))
                    }

                    // 2.5D Y-sorted render order so front units cleanly overlap back units
                    val sortedAlive = units.filter { it.hp > 0 }.sortedBy { it.y }
                    val normalScale = (normalUnitPx / 16f).coerceIn(3.6f, 6.2f)
                    val bossScale = (bossUnitPx / 24f).coerceIn(3.8f, 6.0f)

                    sortedAlive.forEach { u ->
                        val ux = u.x * w
                        val breatheY = sin(elapsedBattleSec * 4.2f + u.slotIndex * 1.4f) * 3.5f
                        val uy = u.y * h + breatheY
                        val lungeDir = if (u.isAlly) 1f else -1f
                        val lungePx = if (u.lungeSec > 0f) lungeDir * 24f * (u.lungeSec / 0.22f) else 0f
                        val unitDim = if (u.isBoss) bossUnitPx else normalUnitPx
                        val scale = if (u.isBoss) bossScale else normalScale

                        // Spotlight ring during hit-stop for the active ult caster
                        if (hitStopSec > 0f && activeCutIn?.casterUid == u.uid) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(u.factionColor.copy(alpha = 0.65f), Color.Transparent),
                                    center = Offset(ux, uy),
                                    radius = unitDim * 0.95f
                                ),
                                radius = unitDim * 0.95f,
                                center = Offset(ux, uy),
                                blendMode = BlendMode.Plus
                            )
                        }

                        // Ground shadow + Faction Aura Ring
                        drawOval(
                            color = Color.Black.copy(alpha = 0.62f),
                            topLeft = Offset(ux - unitDim * 0.44f, uy + unitDim * 0.34f),
                            size = Size(unitDim * 0.88f, unitDim * 0.22f)
                        )
                        drawOval(
                            color = u.factionColor.copy(alpha = if (u.energy >= 85f) 0.72f else 0.34f),
                            topLeft = Offset(ux - unitDim * 0.46f, uy + unitDim * 0.34f),
                            size = Size(unitDim * 0.92f, unitDim * 0.22f),
                            style = Stroke(width = if (u.energy >= 85f) 3f else 1.8f)
                        )

                        // Weapon Charge Aura when Ally Energy >= 80%
                        if (u.isAlly && u.energy >= 80f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(BrassBright.copy(alpha = 0.42f), Color.Transparent),
                                    center = Offset(ux, uy),
                                    radius = unitDim * 0.62f
                                ),
                                radius = unitDim * 0.62f,
                                center = Offset(ux, uy),
                                blendMode = BlendMode.Plus
                            )
                        }

                        if (u.hookedMark) {
                            drawCircle(CrimsonBright.copy(alpha = 0.85f), unitDim * 0.56f, Offset(ux, uy), style = Stroke(3.5f))
                        }

                        drawPixelUnit(
                            config = u.pixelConfig,
                            centerX = ux,
                            centerY = uy,
                            pixelScale = scale,
                            frame = animFrame,
                            flipHorizontal = !u.isAlly,
                            lungeOffsetPx = lungePx,
                            hitFlashWhite = u.hitFlashSec > 0f,
                            animPhaseSec = elapsedBattleSec
                        )

                        // Crisp Overhead HP & Energy Bars scaled cleanly above 76dp/104dp sprites
                        val barW = if (u.isBoss) unitDim * 0.95f else unitDim * 0.80f
                        val barY = uy - unitDim * 0.58f
                        val barLeft = ux - barW / 2f
                        val hpRatio = (u.hp.toFloat() / u.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                        drawRect(Color(0xDD11141B), Offset(barLeft - 1f, barY - 1f), Size(barW + 2f, 10f))
                        drawRect(
                            color = if (u.isAlly) CrtGreen else if (u.isBoss) FlameOrange else CrimsonBright,
                            topLeft = Offset(barLeft, barY),
                            size = Size(barW * hpRatio, 8f)
                        )
                        if (u.shield > 0) {
                            val shieldRatio = (u.shield.toFloat() / u.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                            drawRect(FrostCyan.copy(alpha = 0.85f), Offset(barLeft, barY), Size(barW * shieldRatio, 3f))
                        }
                        if (u.isAlly) {
                            drawRect(Color(0xDD0B0E14), Offset(barLeft, barY + 10f), Size(barW, 4.5f))
                            drawRect(BrassBright, Offset(barLeft, barY + 10f), Size(barW * (u.energy / 100f).coerceIn(0f, 1f), 4.5f))
                        }
                    }

                    // Normal Combat Beams, Slashes & Gore's Heavy Iron Chain
                    vfxList.forEach { v ->
                        val p1 = Offset(v.startX * w, v.startY * h)
                        val p2 = Offset(v.endX * w, v.endY * h)
                        if (v.isChainHook) {
                            drawLine(BrassBright, p1, p2, strokeWidth = 10f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 6f)))
                            drawLine(CrimsonBright, p1, p2, strokeWidth = 4f)
                            drawCircle(Color(0xFFFFD166), radius = 18f, center = p2, blendMode = BlendMode.Plus)
                        } else if (v.isSlash) {
                            drawArc(
                                color = v.color,
                                startAngle = -65f,
                                sweepAngle = 130f,
                                useCenter = false,
                                topLeft = Offset(p2.x - 44f, p2.y - 44f),
                                size = Size(88f, 88f),
                                style = Stroke(width = 11f, cap = StrokeCap.Round),
                                blendMode = BlendMode.Plus
                            )
                        } else {
                            drawLine(v.color.copy(alpha = 0.45f), p1, p2, strokeWidth = 13f, blendMode = BlendMode.Plus)
                            drawLine(Color.White, p1, p2, strokeWidth = 4f, blendMode = BlendMode.Plus)
                        }
                    }

                    // ==================== FULL-SCREEN HERO ULTIMATE & SHIP ORBITAL FX (BlendMode.Plus) ====================
                    fullFxList.forEach { fx ->
                        val progress = 1f - (fx.remainingSec / fx.totalSec).coerceIn(0f, 1f)
                        val alpha = (1f - progress * 0.85f).coerceIn(0f, 1f)
                        when (fx.type) {
                            FullScreenFxType.FROST_STORM -> {
                                // Cassius: Ice-blue screen cracks + giant falling icicles
                                drawRect(FrostCyan.copy(alpha = alpha * 0.22f), blendMode = BlendMode.Plus)
                                for (i in 0..6) {
                                    val ix = w * (0.14f + i * 0.13f)
                                    val iy = h * (progress * 1.15f - i * 0.06f)
                                    val icicle = Path().apply {
                                        moveTo(ix, iy + 68f)
                                        lineTo(ix - 14f, iy)
                                        lineTo(ix + 14f, iy)
                                        close()
                                    }
                                    drawPath(icicle, FrostCyan.copy(alpha = alpha), blendMode = BlendMode.Plus)
                                    drawLine(Color.White.copy(alpha = alpha), Offset(ix, iy - 40f), Offset(ix, iy + 68f), strokeWidth = 3f, blendMode = BlendMode.Plus)
                                }
                            }
                            FullScreenFxType.GOLDEN_GREATSWORD -> {
                                // Valdor: Colossal golden greatsword descending from sky splitting the arena
                                val swordX = w * 0.72f
                                val tipY = h * (0.15f + progress * 0.82f)
                                drawRect(
                                    brush = Brush.verticalGradient(listOf(Color.Transparent, BrassBright.copy(alpha = alpha * 0.55f), Color.White.copy(alpha = alpha))),
                                    topLeft = Offset(swordX - 24f, 0f),
                                    size = Size(48f, tipY),
                                    blendMode = BlendMode.Plus
                                )
                                drawLine(BrassBright.copy(alpha = alpha), Offset(swordX - 75f, tipY - 120f), Offset(swordX + 75f, tipY - 120f), strokeWidth = 14f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                                drawCircle(BrassBright.copy(alpha = alpha * 0.7f), radius = w * 0.36f * progress, center = Offset(swordX, h * 0.65f), style = Stroke(8f), blendMode = BlendMode.Plus)
                            }
                            FullScreenFxType.CRIMSON_CROSS_SLASH -> {
                                // Lanbo: High-speed multi-angle crimson cross-slashes across entire screen
                                val slashPairs = listOf(
                                    Offset(w * 0.15f, h * 0.15f) to Offset(w * 0.95f, h * 0.85f),
                                    Offset(w * 0.95f, h * 0.18f) to Offset(w * 0.25f, h * 0.88f),
                                    Offset(w * 0.35f, h * 0.08f) to Offset(w * 0.90f, h * 0.62f),
                                    Offset(w * 0.45f, h * 0.92f) to Offset(w * 0.96f, h * 0.32f)
                                )
                                slashPairs.forEach { (s, e) ->
                                    drawLine(CrimsonBright.copy(alpha = alpha), s, e, strokeWidth = 18f * (1f - progress * 0.5f), cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                                    drawLine(Color.White.copy(alpha = alpha), s, e, strokeWidth = 5f, blendMode = BlendMode.Plus)
                                }
                            }
                            FullScreenFxType.SERAPH_METEORS -> {
                                // Seraphina: Golden seraph wings + meteor rain + healing pillars
                                for (m in 0..5) {
                                    val mx = w * (0.48f + m * 0.09f)
                                    val my = h * ((progress * 1.4f + m * 0.12f) % 1f)
                                    drawLine(FlameOrange.copy(alpha = alpha), Offset(mx - 35f, my - 55f), Offset(mx, my), strokeWidth = 10f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                                    drawCircle(BrassBright.copy(alpha = alpha), 18f, Offset(mx, my), blendMode = BlendMode.Plus)
                                }
                                drawRect(CrtGreen.copy(alpha = alpha * 0.22f), Offset(0f, 0f), Size(w * 0.45f, h), blendMode = BlendMode.Plus)
                            }
                            FullScreenFxType.ORBITAL_PLASMA -> {
                                // Cawlton: Giant emerald/cyan orbital plasma death-beam from sky
                                val bx = w * 0.75f
                                val bw = 68f * (1f - progress * 0.4f)
                                drawRect(CrtGreen.copy(alpha = alpha * 0.6f), Offset(bx - bw, 0f), Size(bw * 2f, h), blendMode = BlendMode.Plus)
                                drawRect(Color.White.copy(alpha = alpha), Offset(bx - bw * 0.35f, 0f), Size(bw * 0.7f, h), blendMode = BlendMode.Plus)
                                drawCircle(FrostCyan.copy(alpha = alpha), radius = w * 0.34f * progress, center = Offset(bx, h * 0.56f), style = Stroke(7f), blendMode = BlendMode.Plus)
                            }
                            FullScreenFxType.CHAIN_SHOCKWAVE, FullScreenFxType.ARCANE_BURST -> {
                                val cx = fx.casterX * w
                                val cy = fx.casterY * h
                                drawCircle(fx.accentColor.copy(alpha = alpha * 0.8f), radius = w * 0.65f * progress, center = Offset(cx, cy), style = Stroke(12f), blendMode = BlendMode.Plus)
                                for (ray in 0..7) {
                                    val ang = (ray * 45f) * PI.toFloat() / 180f
                                    drawLine(
                                        fx.accentColor.copy(alpha = alpha),
                                        Offset(cx, cy),
                                        Offset(cx + cos(ang) * w * 0.42f * progress, cy + sin(ang) * h * 0.42f * progress),
                                        strokeWidth = 6f,
                                        blendMode = BlendMode.Plus
                                    )
                                }
                            }
                            FullScreenFxType.CRUISER_BROADSIDE -> {
                                // Dauntless Cruiser 10s Artillery Shell Rain on right half
                                for (s in 0..4) {
                                    val sx = w * (0.58f + s * 0.085f)
                                    val sy = h * (0.28f + (s % 3) * 0.24f)
                                    drawLine(FlameOrange.copy(alpha = alpha), Offset(sx - 60f, 0f), Offset(sx, sy), strokeWidth = 8f, blendMode = BlendMode.Plus)
                                    drawCircle(FlameOrange.copy(alpha = alpha * 0.75f), 44f * progress + 12f, Offset(sx, sy), blendMode = BlendMode.Plus)
                                    drawCircle(BrassBright.copy(alpha = alpha), 24f * progress + 6f, Offset(sx, sy), style = Stroke(5f), blendMode = BlendMode.Plus)
                                }
                            }
                            FullScreenFxType.MACRO_CANNON_BARRAGE -> {
                                // Celestial Glory Golden Battleship 8s Full-Screen Orbital Macro-Cannon Beams!
                                drawRect(BrassBright.copy(alpha = alpha * 0.22f), blendMode = BlendMode.Plus)
                                for (b in 0..2) {
                                    val bx = w * (0.60f + b * 0.14f)
                                    drawRect(BrassBright.copy(alpha = alpha * 0.68f), Offset(bx - 28f, 0f), Size(56f, h), blendMode = BlendMode.Plus)
                                    drawRect(Color.White.copy(alpha = alpha), Offset(bx - 10f, 0f), Size(20f, h), blendMode = BlendMode.Plus)
                                    drawCircle(BrassBright.copy(alpha = alpha), w * 0.30f * progress, Offset(bx, h * (0.35f + b * 0.20f)), style = Stroke(8f), blendMode = BlendMode.Plus)
                                }
                            }
                        }
                    }

                    // Pixel Damage Popups (Huge bold for Crit / Ult / Orbital Barrage)
                    dmgNums.forEach { dn ->
                        pixelPaint.textSize = if (dn.isHuge) 34f else 24f
                        pixelPaint.color = dn.colorInt
                        pixelPaint.alpha = (dn.life.coerceIn(0f, 1f) * 255).toInt()
                        drawContext.canvas.nativeCanvas.drawText(dn.text, dn.x * w, dn.y * h, pixelPaint)
                    }
                }

                // Wide Brass-Crack Diagonal Cut-in Ultimate Banner (Purple / Gold / Red Heroes!)
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeCutIn != null,
                    enter = slideInHorizontally { -it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    activeCutIn?.let { cut ->
                        val isRed = cut.heroTemplate.rarity == HeroRarity.RED
                        val isGold = cut.heroTemplate.rarity == HeroRarity.GOLD
                        val borderCol = when {
                            isRed -> CrimsonBright
                            isGold -> BrassBright
                            else -> VoidPurple
                        }
                        val cleanModel: Any? = cut.customPortraitUri?.takeIf { it.isNotBlank() }?.let { raw ->
                            val p = raw.substringBefore("?t=")
                            if (p.startsWith("/")) File(p) else raw
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ObsidianHull.copy(alpha = 0.96f),
                                            if (isRed) CrimsonDark.copy(alpha = 0.94f)
                                            else if (isGold) Color(0xFF3E2B10).copy(alpha = 0.94f)
                                            else Color(0xFF28123E).copy(alpha = 0.94f),
                                            ObsidianHull.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                                .border(BorderStroke(2.5.dp, borderCol))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val slash = Path().apply {
                                    moveTo(size.width * 0.24f, 0f)
                                    lineTo(size.width * 0.35f, 0f)
                                    lineTo(size.width * 0.24f, size.height)
                                    lineTo(size.width * 0.13f, size.height)
                                    close()
                                }
                                drawPath(slash, color = borderCol.copy(alpha = 0.25f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(94.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(2.dp, borderCol, RoundedCornerShape(6.dp))
                                ) {
                                    when {
                                        cleanModel != null -> AsyncImage(
                                            model = cleanModel,
                                            contentDescription = cut.heroTemplate.name,
                                            contentScale = ContentScale.Crop,
                                            alignment = Alignment.TopCenter,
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
                                    WaxSealBadge(
                                        text = when {
                                            isRed -> "✦ 超凡奥义 · RED CUT-IN ✦"
                                            isGold -> "✦ 传说必杀 · GOLD CUT-IN ✦"
                                            else -> "✦ 史诗绝技 · EPIC CUT-IN ✦"
                                        }
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = cut.skillName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = borderCol,
                                        fontWeight = FontWeight.ExtraBold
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
                                        "已记录击杀 ${killedEnemyIds.size} 名敌军。建议升星、强化8槽装备或升级帝国主力战舰！"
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
                    text = "旗舰支援：${
                        when (fleet.barrageType) {
                            ShipBarrageType.ORBITAL_MACRO_CANNON_8S -> "苍穹荣光·8秒轨道宏炮"
                            ShipBarrageType.CRUISER_BROADSIDE_10S -> "无畏巡洋·10秒主炮齐射"
                            ShipBarrageType.NONE -> "${fleet.activeShip.shortName}（无轨道炮）"
                        }
                    }",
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
