package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.HeroCatalog
import com.example.game.model.Faction
import com.example.game.model.GameState
import com.example.game.pixel.PixelSpriteEngine
import com.example.game.pixel.PixelSpriteEngine.drawPixelSprite
import com.example.game.viewmodel.ActiveFactionAura
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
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
import kotlin.random.Random

private data class BattleUnit(
    val uid: String,
    val name: String,
    val isAlly: Boolean,
    val heroId: String?,
    val enemyKind: Int,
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
    var hitFlashSec: Float = 0f,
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

@Composable
fun PixelBattleOverlay(
    state: GameState,
    activeAuras: List<ActiveFactionAura>,
    onFinish: (victory: Boolean) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    var speedMult by remember { mutableIntStateOf(1) }
    var battleStatus by remember { mutableStateOf("RUNNING") } // RUNNING, VICTORY, DEFEAT
    var calloutBanner by remember { mutableStateOf("战团跃迁接敌 · 准备交火！") }
    var elapsedBattleSec by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val units = remember { mutableStateListOf<BattleUnit>() }
    val vfxList = remember { mutableStateListOf<BattleVfxBeam>() }
    val dmgNums = remember { mutableStateListOf<BattleDamageNum>() }

    // Initialize 5v5 pixel combatants from current squad + stage difficulty
    LaunchedEffect(Unit) {
        units.clear()
        vfxList.clear()
        dmgNums.clear()

        val armorAuraBonus = activeAuras.find { it.faction == Faction.ASTAR_GUARD }?.let { if (it.tier >= 2) 0.45f else 0.22f } ?: 0f
        val speedAuraBonus = activeAuras.find { it.faction == Faction.COG_CONCLAVE }?.let { if (it.tier >= 2) 0.35f else 0.18f } ?: 0f
        val initEnergyBonus = activeAuras.find { it.faction == Faction.FLAME_OATH }?.let { if (it.tier >= 2) 65f else 35f } ?: 0f

        // Left side allies: slots 0,1 front (x=0.33); slots 2,3,4 back (x=0.14)
        val allyCoords = listOf(
            0.34f to 0.36f,
            0.34f to 0.64f,
            0.15f to 0.26f,
            0.15f to 0.50f,
            0.15f to 0.74f
        )
        state.squadSlots.forEachIndexed { idx, heroId ->
            if (heroId != null) {
                val t = HeroCatalog.heroById[heroId] ?: return@forEachIndexed
                val inst = state.heroes[heroId] ?: return@forEachIndexed
                val powerFactor = 1f + (inst.star - 1) * 0.32f + inst.weaponLevel * 0.08f + inst.equippedOrangeGear * 0.15f
                val maxHp = (t.baseHp * powerFactor).toInt()
                val atk = (t.baseAtk * powerFactor).toInt()
                val def = (t.baseDef * powerFactor * (1f + armorAuraBonus)).toInt()
                units.add(
                    BattleUnit(
                        uid = "ally_$idx",
                        name = t.name,
                        isAlly = true,
                        heroId = heroId,
                        enemyKind = -1,
                        slotIndex = idx,
                        x = allyCoords[idx].first,
                        y = allyCoords[idx].second,
                        maxHp = maxHp,
                        hp = maxHp,
                        atk = atk,
                        def = def,
                        speed = t.baseSpeed * (1f + speedAuraBonus),
                        energy = initEnergyBonus,
                        atkCooldown = 0.55f + idx * 0.12f
                    )
                )
            }
        }

        // Right side 5 enemies: Front 2 (x=0.66) + Back 3 (x=0.85)
        val enemyCoords = listOf(
            0.66f to 0.36f,
            0.66f to 0.64f,
            0.85f to 0.26f,
            0.85f to 0.50f,
            0.85f to 0.74f
        )
        val stageScale = 1f + (state.campaignStage - 1) * 0.30f
        val enemyNames = listOf("绿皮铁爪暴徒", "绿皮废铁盾卫", "噬星毒刺蝗", "裂隙畸变先知", "裂隙狙击畸变体")
        val enemyKinds = listOf(0, 0, 1, 2, 1)
        for (i in 0 until 5) {
            val isBackSquishy = i >= 2
            val isBoss = i == 3
            val hp = ((if (isBoss) 3400 else if (isBackSquishy) 1900 else 2800) * stageScale).toInt()
            val atk = ((if (isBoss) 340 else if (isBackSquishy) 310 else 235) * stageScale).toInt()
            val def = ((if (isBackSquishy) 80 else 150) * stageScale).toInt()
            units.add(
                BattleUnit(
                    uid = "enemy_$i",
                    name = enemyNames[i],
                    isAlly = false,
                    heroId = null,
                    enemyKind = enemyKinds[i],
                    slotIndex = i,
                    x = enemyCoords[i].first,
                    y = enemyCoords[i].second,
                    maxHp = hp,
                    hp = hp,
                    atk = atk,
                    def = def,
                    speed = if (isBackSquishy) 1.15f else 0.92f,
                    energy = 10f,
                    atkCooldown = 0.8f + i * 0.15f
                )
            )
        }

        // Run real-time combat simulation at 60 FPS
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

                // --- Signature Mechanic: Gore's Opening Chain Hook Drag! ---
                if (!goreHookFired && elapsedBattleSec >= 0.70f) {
                    val gore = units.find { it.isAlly && it.heroId == "gore" && it.hp > 0 }
                    val squishyTarget = units.filter { !it.isAlly && it.hp > 0 && it.slotIndex >= 2 }.lastOrNull()
                    if (gore != null && squishyTarget != null) {
                        goreHookFired = true
                        hookedEnemy = squishyTarget
                        hookStartX = squishyTarget.x
                        hookStartY = squishyTarget.y
                        squishyTarget.hookedMark = true
                        calloutBanner = "⚡ 【链锯屠夫·戈尔】发射死亡锚钩！强拉敌方后排脆皮至前排集火！"
                        vfxList.add(
                            BattleVfxBeam(
                                startX = gore.x,
                                startY = gore.y,
                                endX = squishyTarget.x,
                                endY = squishyTarget.y,
                                color = CrimsonBright,
                                isChainHook = true,
                                life = 0.75f
                            )
                        )
                        dmgNums.add(
                            BattleDamageNum(
                                text = "铁链钩杀!",
                                x = squishyTarget.x,
                                y = squishyTarget.y - 0.08f,
                                colorInt = android.graphics.Color.parseColor("#FF3B4D"),
                                life = 1.2f
                            )
                        )
                    } else {
                        goreHookFired = true
                    }
                }

                // Smoothly drag hooked enemy right in front of Gore
                hookedEnemy?.let { target ->
                    val gore = units.find { it.isAlly && it.heroId == "gore" }
                    if (gore != null && hookDragProgress < 1f) {
                        hookDragProgress = (hookDragProgress + dt * 2.2f).coerceAtMost(1f)
                        val destX = gore.x + 0.13f
                        val destY = gore.y
                        target.x = hookStartX + (destX - hookStartX) * hookDragProgress
                        target.y = hookStartY + (destY - hookStartY) * hookDragProgress
                    }
                }

                // Update hit flashes & combat turns
                val aliveAllies = units.filter { it.isAlly && it.hp > 0 }
                val aliveEnemies = units.filter { !it.isAlly && it.hp > 0 }

                if (aliveEnemies.isEmpty()) {
                    battleStatus = "VICTORY"
                    calloutBanner = "远征大捷！敌阵全灭！"
                    return@withFrameNanos
                }
                if (aliveAllies.isEmpty()) {
                    battleStatus = "DEFEAT"
                    calloutBanner = "战团力竭撤退 · 需强化英雄星级或站位！"
                    return@withFrameNanos
                }

                units.forEach { u ->
                    if (u.hp <= 0) return@forEach
                    if (u.hitFlashSec > 0f) u.hitFlashSec = (u.hitFlashSec - dt).coerceAtLeast(0f)
                    u.atkCooldown -= dt * u.speed
                    if (u.atkCooldown <= 0f) {
                        u.atkCooldown = 1.15f
                        u.energy = (u.energy + 28f).coerceAtMost(100f)
                        val isUlt = u.energy >= 100f
                        if (isUlt) u.energy = 0f

                        if (u.isAlly && u.heroId == "vera" && isUlt) {
                            // Vera AOE Heal Ultimate
                            val healAmt = (u.atk * 2.1f).toInt()
                            aliveAllies.forEach { ally ->
                                ally.hp = (ally.hp + healAmt).coerceAtMost(ally.maxHp)
                                dmgNums.add(
                                    BattleDamageNum(
                                        text = "+$healAmt",
                                        x = ally.x,
                                        y = ally.y - 0.06f,
                                        colorInt = android.graphics.Color.parseColor("#38FF7A")
                                    )
                                )
                            }
                            calloutBanner = "✦ 【圣焰修女·薇拉】施放圣焰祷言，全体回复 +$healAmt！"
                        } else {
                            // Target priority: allies focus hooked enemy first!
                            val targets = if (u.isAlly) aliveEnemies else aliveAllies
                            val target = if (u.isAlly) {
                                targets.find { it.hookedMark } ?: targets.minByOrNull { abs(it.x - u.x) }
                            } else {
                                targets.minByOrNull { it.slotIndex }
                            } ?: return@forEach

                            val mult = (if (isUlt) 2.25f else 1.0f) * (if (target.hookedMark) 1.38f else 1.0f)
                            val crit = Random.nextFloat() < (if (u.heroId == "lanbo" || u.heroId == "cassius") 0.35f else 0.18f)
                            val rawDmg = ((u.atk * mult - target.def * 0.35f).coerceAtLeast(u.atk * 0.28f) * (if (crit) 1.55f else 1f)).toInt()
                            target.hp = (target.hp - rawDmg).coerceAtLeast(0)
                            target.hitFlashSec = 0.16f

                            val beamColor = when {
                                !u.isAlly && u.enemyKind == 0 -> OrkGreen
                                !u.isAlly && u.enemyKind == 1 -> VoidPurple
                                !u.isAlly -> CrimsonBright
                                u.heroId == "omega" -> CrtGreen
                                u.heroId == "cassius" -> FrostCyan
                                u.heroId == "lanbo" -> FlameOrange
                                u.heroId == "tielong" -> BrassBright
                                else -> CrimsonBright
                            }
                            val isMeleeSlash = u.heroId in listOf("gore", "lanbo", "tielong", "cassius")
                            vfxList.add(
                                BattleVfxBeam(
                                    startX = u.x,
                                    startY = u.y,
                                    endX = target.x,
                                    endY = target.y,
                                    color = beamColor,
                                    isSlash = isMeleeSlash,
                                    life = if (isUlt) 0.42f else 0.24f
                                )
                            )
                            dmgNums.add(
                                BattleDamageNum(
                                    text = if (crit) "暴击 -$rawDmg!" else "-$rawDmg",
                                    x = target.x + (Random.nextFloat() - 0.5f) * 0.05f,
                                    y = target.y - 0.05f,
                                    colorInt = if (crit) android.graphics.Color.parseColor("#FFD25A")
                                    else if (u.isAlly) android.graphics.Color.WHITE
                                    else android.graphics.Color.parseColor("#FF5C6A")
                                )
                            )
                            if (isUlt && u.isAlly) {
                                calloutBanner = "✦ 【${u.name}】释放核心必杀！重创 ${target.name} -$rawDmg"
                            }
                        }
                    }
                }

                // Decay VFX and damage popups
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
            textSize = 26f
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(2f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianHull
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Top Battle Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaxSealBadge(text = "第 ${state.campaignStage} 关")
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "5v5 像素远征实战",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassBright
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClickableChip(
                        label = "${speedMult}x 倍速",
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

            Spacer(Modifier.height(8.dp))

            // Live CRT Battle Callout
            CrtTerminalBox {
                Text(
                    text = "> $calloutBanner",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrtGreen
                )
            }

            Spacer(Modifier.height(8.dp))

            // Main Pixel Combat Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(BorderStroke(1.5.dp, BrassGold), RoundedCornerShape(6.dp))
                    .background(Color(0xFF0A0D13), RoundedCornerShape(6.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("pixel_battle_canvas")
                ) {
                    val unusedTick = frameTick
                    val w = size.width
                    val h = size.height

                    // Gothic deck floor grid
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF080A10), Color(0xFF151924), Color(0xFF1A1417))
                        )
                    )
                    for (gx in 1..7) {
                        drawLine(
                            color = BrassDim.copy(alpha = 0.16f),
                            start = Offset(w * gx / 8f, 0f),
                            end = Offset(w * gx / 8f, h),
                            strokeWidth = 1f
                        )
                    }
                    // Center battlefield divider
                    drawLine(
                        color = WaxCrimson.copy(alpha = 0.45f),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )

                    val spriteScale = (w / 108f).coerceIn(3.2f, 5.2f)

                    // Draw units + HP & Energy bars
                    units.forEach { u ->
                        if (u.hp <= 0) return@forEach
                        val ux = u.x * w
                        val uy = u.y * h

                        // Ground shadow + Hooked target reticle
                        drawOval(
                            color = Color.Black.copy(alpha = 0.55f),
                            topLeft = Offset(ux - 26f, uy + 24f),
                            size = Size(52f, 14f)
                        )
                        if (u.hookedMark) {
                            drawCircle(
                                color = CrimsonBright.copy(alpha = 0.7f),
                                radius = 34f,
                                center = Offset(ux, uy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(3f)
                            )
                        }

                        val sprite = if (u.isAlly && u.heroId != null) {
                            PixelSpriteEngine.getHeroBattleSprite(u.heroId)
                        } else {
                            PixelSpriteEngine.getEnemySprite(u.enemyKind)
                        }

                        drawPixelSprite(
                            sprite = sprite,
                            centerX = ux,
                            centerY = uy,
                            pixelScale = spriteScale,
                            flipHorizontal = !u.isAlly,
                            tintFlashWhite = u.hitFlashSec > 0f
                        )

                        // HP Bar
                        val barW = 54f
                        val barLeft = ux - barW / 2f
                        val hpRatio = (u.hp.toFloat() / u.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                        drawRect(Color(0xFF1A1D24), Offset(barLeft, uy - 44f), Size(barW, 7f))
                        drawRect(
                            color = if (u.isAlly) CrtGreen else CrimsonBright,
                            topLeft = Offset(barLeft, uy - 44f),
                            size = Size(barW * hpRatio, 7f)
                        )
                        // Energy Bar (allies)
                        if (u.isAlly) {
                            drawRect(Color(0xFF12151C), Offset(barLeft, uy - 35f), Size(barW, 4f))
                            drawRect(
                                color = BrassBright,
                                topLeft = Offset(barLeft, uy - 35f),
                                size = Size(barW * (u.energy / 100f).coerceIn(0f, 1f), 4f)
                            )
                        }
                    }

                    // Draw Laser Beams, Chainsword Slash Arcs & Gore's Heavy Iron Hook Chain!
                    vfxList.forEach { v ->
                        val p1 = Offset(v.startX * w, v.startY * h)
                        val p2 = Offset(v.endX * w, v.endY * h)
                        if (v.isChainHook) {
                            drawLine(
                                color = BrassBright,
                                start = p1,
                                end = p2,
                                strokeWidth = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 6f))
                            )
                            drawLine(
                                color = CrimsonBright,
                                start = p1,
                                end = p2,
                                strokeWidth = 3f
                            )
                            drawCircle(CrimsonBright, radius = 14f, center = p2)
                        } else if (v.isSlash) {
                            drawArc(
                                color = v.color,
                                startAngle = -60f,
                                sweepAngle = 120f,
                                useCenter = false,
                                topLeft = Offset(p2.x - 36f, p2.y - 36f),
                                size = Size(72f, 72f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 9f,
                                    cap = StrokeCap.Round
                                )
                            )
                        } else {
                            drawLine(
                                color = v.color.copy(alpha = 0.4f),
                                start = p1,
                                end = p2,
                                strokeWidth = 10f
                            )
                            drawLine(
                                color = v.color,
                                start = p1,
                                end = p2,
                                strokeWidth = 3.5f
                            )
                        }
                    }

                    // Draw Pixel Damage Numbers
                    dmgNums.forEach { dn ->
                        pixelPaint.color = dn.colorInt
                        pixelPaint.alpha = (dn.life.coerceIn(0f, 1f) * 255).toInt()
                        drawContext.canvas.nativeCanvas.drawText(
                            dn.text,
                            dn.x * w,
                            dn.y * h,
                            pixelPaint
                        )
                    }
                }

                // Victory / Defeat Result Modal inside Battle View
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
                                .fillMaxWidth(0.86f)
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
                                    text = if (isWin) "第 ${state.campaignStage} 关告破！" else "第 ${state.campaignStage} 关遭遇强敌阻击",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isWin) BrassBright else CrimsonBright
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isWin) {
                                        "缴获虚空晶、废铁与英雄碎片！点击结算推进下一星区。"
                                    } else {
                                        "提示：提升星级、穿戴锻造橙装或解锁首充【铁龙】可轻松破关！"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Parchment
                                )
                                Spacer(Modifier.height(16.dp))
                                GothicActionButton(
                                    text = if (isWin) "凯旋结算并领取战利品" else "确认战报（查看破局援敕）",
                                    onClick = {
                                        onFinish(isWin)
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

            // Quick Demo Shortcut to test Defeat Comeback Popup cleanly
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "我方阵位: 前2后3 · 戈尔自动触发开局铁链钩杀",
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
