package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.game.data.EquipmentData
import com.example.game.data.HeroCatalog
import com.example.game.data.ShipClass
import com.example.game.data.ShipSkinSpec
import com.example.game.data.ShipSpec
import com.example.game.data.ShipsData
import com.example.game.model.CabinType
import com.example.game.model.EquipRarity
import com.example.game.model.GameState
import java.io.File
import com.example.game.pixel.PixelSpriteEngine
import com.example.game.pixel.PixelSpriteEngine.drawPixelSprite
import com.example.game.viewmodel.ProductionRates
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaxCrimson
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingDebris(
    val id: Long,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val kind: Int, // 0=废铁, 1=陶钢, 2=燃料, 3=遗物箱
    var hooked: Boolean = false
)

private data class TractorBeam(
    val targetDebrisId: Long,
    var progress: Float = 0f,
    val isAuto: Boolean
)

private data class PixelFloatText(
    val text: String,
    var x: Float,
    var y: Float,
    var life: Float = 1.0f,
    val colorInt: Int
)

private data class StarDot(val x: Float, val y: Float, val speed: Float, val size: Float)

@Composable
fun BridgeSalvageScreen(
    state: GameState,
    rates: ProductionRates,
    cabinBonusProvider: (CabinType) -> Int,
    cabinCostProvider: (CabinType, Int) -> Pair<Long, Long>,
    onSalvageCollected: (Int, Boolean) -> String,
    onUpgradeCabin: (CabinType) -> Unit,
    onForgeEquip: (count: Int) -> Unit,
    onToggleAutoForge: () -> Unit,
    onSelectAutoSmeltThreshold: (EquipRarity) -> Unit,
    onAssignHero: (CabinType, String?) -> Unit,
    onOpenShipDock: () -> Unit,
    onAiGenerateActiveShipArt: () -> Unit,
    onQuickNavigateSupply: () -> Unit,
    modifier: Modifier = Modifier
) {
    var assigningCabin by remember { mutableStateOf<CabinType?>(null) }
    val fleet = state.fleetBonuses
    val customShipArt = state.customArtPaths[ShipsData.artKeyForShip(fleet.activeShip.id)]

    Column(modifier = modifier.fillMaxSize()) {
        // Upper Half (~45%): Monumental Gothic Cathedral Flagship + Void Salvage Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f)
        ) {
            BridgeSalvageCanvas(
                shipSpec = fleet.activeShip,
                activeSkin = fleet.activeSkin,
                customShipArtPath = customShipArt,
                autoServitorActive = state.isAutoServitorActive,
                autoServitorOwned = state.autoServitorOwned,
                rentRemainingSec = state.servitorRentRemainingSec,
                tractorLevel = state.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1,
                onSalvageCollected = onSalvageCollected,
                onOpenShipDock = onOpenShipDock,
                onAiGenerateShipArt = onAiGenerateActiveShipArt,
                onQuickUnlockAuto = onQuickNavigateSupply
            )
        }

        // Lower Half (~58%): CRT Production Telemetry + 6 Progressive Cabins & Hero Garrison
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
                .background(ObsidianHull),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CrtTerminalBox {
                    Text(
                        text = String.format(
                            "产量 // 废铁 +%.1f/s | 陶钢 +%.1f/s | 燃料 +%.1f/s | 淀粉 +%.1f/s",
                            rates.scrapPerSec, rates.ceramitePerSec, rates.fuelPerSec, rates.starchPerSec
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                    Text(
                        text = "8槽军械库: ${state.equipments.size} 件 | 强化石: ${state.starforgeStones} | 全局倍率 x${String.format("%.2f", rates.globalMultiplier)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                }
            }

            item {
                SectionHeader(
                    title = "舰体六大递进舱室 & 装备锻造炉",
                    subtitle = "委任英雄激活【2技能效率】· 升级【装备锻造炉】解锁橙/红/炫彩神装锻造概率"
                )
            }

            items(CabinType.entries, key = { it.name }) { cabinType ->
                val cabinState = state.cabins[cabinType]
                val level = cabinState?.level ?: 1
                val assignedHeroId = cabinState?.assignedHeroId
                val assignedTemplate = assignedHeroId?.let { HeroCatalog.heroById[it] }
                val bonusPct = cabinBonusProvider(cabinType)
                val (scrapCost, ceramiteCost) = cabinCostProvider(cabinType, level)

                CabinCard(
                    type = cabinType,
                    level = level,
                    state = state,
                    assignedHeroName = assignedTemplate?.name,
                    isPreferredMatch = assignedTemplate?.preferredCabin == cabinType,
                    bonusPct = bonusPct,
                    scrapCost = scrapCost,
                    ceramiteCost = ceramiteCost,
                    canAfford = state.scrap >= scrapCost && state.ceramite >= ceramiteCost,
                    onUpgrade = { onUpgradeCabin(cabinType) },
                    onAssignClick = { assigningCabin = cabinType },
                    onForgeEquip = if (cabinType == CabinType.GEAR_FOUNDRY) onForgeEquip else null,
                    onToggleAutoForge = if (cabinType == CabinType.GEAR_FOUNDRY) onToggleAutoForge else null,
                    onSelectAutoSmeltThreshold = if (cabinType == CabinType.GEAR_FOUNDRY) onSelectAutoSmeltThreshold else null
                )
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    assigningCabin?.let { targetCabin ->
        HeroGarrisonDialog(
            cabinType = targetCabin,
            state = state,
            onAssign = { heroId ->
                onAssignHero(targetCabin, heroId)
                assigningCabin = null
            },
            onDismiss = { assigningCabin = null }
        )
    }
}

@Composable
private fun BridgeSalvageCanvas(
    shipSpec: ShipSpec,
    activeSkin: ShipSkinSpec?,
    customShipArtPath: String?,
    autoServitorActive: Boolean,
    autoServitorOwned: Boolean,
    rentRemainingSec: Long,
    tractorLevel: Int,
    onSalvageCollected: (Int, Boolean) -> String,
    onOpenShipDock: () -> Unit,
    onAiGenerateShipArt: () -> Unit,
    onQuickUnlockAuto: () -> Unit
) {
    val latestAuto by rememberUpdatedState(autoServitorActive)
    val latestTractorLvl by rememberUpdatedState(tractorLevel)
    val latestBeamCount by rememberUpdatedState(shipSpec.shipClass.beamCount)
    val latestCallback by rememberUpdatedState(onSalvageCollected)

    val debrisList = remember { mutableStateListOf<FloatingDebris>() }
    val beams = remember { mutableStateListOf<TractorBeam>() }
    val floatTexts = remember { mutableStateListOf<PixelFloatText>() }
    val stars = remember {
        List(42) {
            StarDot(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = 0.015f + Random.nextFloat() * 0.04f,
                size = if (Random.nextFloat() < 0.25f) 3.5f else 2f
            )
        }
    }

    var frameClock by remember { mutableLongStateOf(0L) }
    var canvasWidth by remember { mutableStateOf(360f) }
    var canvasHeight by remember { mutableStateOf(260f) }

    val textPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = false
            textSize = 28f
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(2f, 2f, 2f, android.graphics.Color.BLACK)
        }
    }

    // 60 FPS game loop for drifting void debris, tractor hooks & auto-servitor beams
    LaunchedEffect(Unit) {
        var lastNs = 0L
        var spawnAcc = 0f
        var autoHookAcc = 0f
        var nextId = 1L

        // Pre-seed debris on launch
        repeat(5) { idx ->
            val kindRoll = Random.nextFloat()
            val kind = when {
                kindRoll < 0.45f -> 0
                kindRoll < 0.72f -> 1
                kindRoll < 0.90f -> 2
                else -> 3
            }
            debrisList.add(
                FloatingDebris(
                    id = nextId++,
                    x = 0.14f + idx * 0.18f,
                    y = 0.18f + Random.nextFloat() * 0.34f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * (0.04f + Random.nextFloat() * 0.05f),
                    vy = (Random.nextFloat() - 0.5f) * 0.015f,
                    kind = kind
                )
            )
        }

        while (true) {
            withFrameNanos { nowNs ->
                if (lastNs == 0L) lastNs = nowNs
                val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = nowNs
                frameClock = nowNs

                // Spawn new debris in asteroid lane
                spawnAcc += dt
                val spawnInterval = (1.35f - latestTractorLvl * 0.06f).coerceAtLeast(0.55f)
                if (spawnAcc >= spawnInterval && debrisList.size < 10) {
                    spawnAcc = 0f
                    val fromLeft = Random.nextBoolean()
                    val roll = Random.nextFloat()
                    val kind = when {
                        roll < 0.45f -> 0
                        roll < 0.72f -> 1
                        roll < 0.90f -> 2
                        else -> 3
                    }
                    debrisList.add(
                        FloatingDebris(
                            id = nextId++,
                            x = if (fromLeft) -0.05f else 1.05f,
                            y = 0.14f + Random.nextFloat() * 0.42f,
                            vx = (if (fromLeft) 1f else -1f) * (0.06f + Random.nextFloat() * 0.06f),
                            vy = (Random.nextFloat() - 0.5f) * 0.02f,
                            kind = kind
                        )
                    )
                }

                // Move debris
                val iter = debrisList.iterator()
                while (iter.hasNext()) {
                    val d = iter.next()
                    if (!d.hooked) {
                        d.x += d.vx * dt
                        d.y = (d.y + d.vy * dt).coerceIn(0.12f, 0.58f)
                        if (d.x < -0.14f || d.x > 1.14f) {
                            iter.remove()
                        }
                    }
                }

                // Auto-Servitor multi-hook firing (scales with ship class beams: Frigate 1 / Cruiser 2 / Battleship 3+)
                if (latestAuto) {
                    autoHookAcc += dt
                    val maxBeams = (latestBeamCount + latestTractorLvl / 3).coerceAtLeast(latestBeamCount)
                    if (autoHookAcc >= 0.36f && beams.size < maxBeams) {
                        val candidate = debrisList.firstOrNull { !it.hooked && it.x in 0.08f..0.92f }
                        if (candidate != null) {
                            autoHookAcc = 0f
                            candidate.hooked = true
                            beams.add(TractorBeam(candidate.id, 0f, isAuto = true))
                        }
                    }
                }

                // Pull hooked debris toward flagship at (0.5, 0.78)
                val beamIter = beams.iterator()
                while (beamIter.hasNext()) {
                    val b = beamIter.next()
                    val target = debrisList.find { it.id == b.targetDebrisId }
                    if (target == null) {
                        beamIter.remove()
                        continue
                    }
                    b.progress += dt * (2.4f + latestTractorLvl * 0.15f)
                    val pullT = (dt * 4.5f).coerceAtMost(0.4f)
                    target.x += (0.5f - target.x) * pullT
                    target.y += (0.76f - target.y) * pullT
                    if (b.progress >= 1f || hypot((target.x - 0.5f).toDouble(), (target.y - 0.76f).toDouble()) < 0.06) {
                        val label = latestCallback(target.kind, b.isAuto)
                        val col = when (target.kind) {
                            0 -> android.graphics.Color.parseColor("#EBD08A")
                            1 -> android.graphics.Color.parseColor("#66E3FF")
                            2 -> android.graphics.Color.parseColor("#FF7A2F")
                            else -> android.graphics.Color.parseColor("#38FF7A")
                        }
                        floatTexts.add(
                            PixelFloatText(
                                text = label,
                                x = 0.5f + (Random.nextFloat() - 0.5f) * 0.24f,
                                y = 0.66f,
                                life = 1.0f,
                                colorInt = col
                            )
                        )
                        debrisList.remove(target)
                        beamIter.remove()
                    }
                }

                // Update floating pixel texts
                val textIter = floatTexts.iterator()
                while (textIter.hasNext()) {
                    val ft = textIter.next()
                    ft.y -= dt * 0.18f
                    ft.life -= dt * 1.15f
                    if (ft.life <= 0f) textIter.remove()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF06080D), Color(0xFF101521), Color(0xFF1A1519))
                )
            )
            .border(BorderStroke(1.dp, BrassDim))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("bridge_salvage_canvas")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (canvasWidth <= 0f || canvasHeight <= 0f) return@detectTapGestures
                        val nx = offset.x / canvasWidth
                        val ny = offset.y / canvasHeight
                        // Find closest unhooked debris within generous touch hit radius
                        val hit = debrisList
                            .filter { !it.hooked }
                            .minByOrNull { hypot((it.x - nx).toDouble(), (it.y - ny).toDouble()) }
                        if (hit != null && hypot((hit.x - nx).toDouble(), (hit.y - ny).toDouble()) < 0.16) {
                            hit.hooked = true
                            beams.add(TractorBeam(hit.id, 0f, isAuto = false))
                        }
                    }
                }
        ) {
            // Read frameClock to recompose Canvas draw pass smoothly at 60 FPS
            val tSec = (frameClock / 1_000_000_000.0).toFloat()
            canvasWidth = size.width
            canvasHeight = size.height

            // Draw scrolling pixel starfield + void nebula band
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(WaxCrimson.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.25f, size.height * 0.28f),
                    radius = size.width * 0.6f
                )
            )
            stars.forEach { s ->
                val sx = ((s.x + tSec * s.speed) % 1f) * size.width
                val sy = s.y * size.height
                drawRect(
                    color = Parchment.copy(alpha = 0.55f),
                    topLeft = Offset(sx, sy),
                    size = androidx.compose.ui.geometry.Size(s.size, s.size)
                )
            }

            // Asteroid belt scanline guides
            drawLine(
                color = CrtGreen.copy(alpha = 0.12f),
                start = Offset(0f, size.height * 0.62f),
                end = Offset(size.width, size.height * 0.62f),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )

            val shipCenterX = size.width * 0.5f
            val shipBob = sin(tSec * 2.1f) * 4.5f
            val shipCenterY = size.height * 0.75f + shipBob
            val shipW = size.width * shipSpec.shipClass.widthFraction
            val shipH = (size.height * 0.31f).coerceIn(72f, 128f)

            val hullPrimary = activeSkin?.hullTint ?: shipSpec.hullColor
            val trimPrimary = activeSkin?.trimTint ?: shipSpec.trimColor
            val engineGlow = activeSkin?.engineGlow ?: shipSpec.engineColor
            val isPrismaticSkin = activeSkin?.isPrismatic == true
            val isBattleship = shipSpec.shipClass == ShipClass.BATTLESHIP
            val isCruiser = shipSpec.shipClass == ShipClass.CRUISER

            // Emitter anchor positions for 1 / 2 / 3 tractor beams
            val emitters = when (shipSpec.shipClass.beamCount) {
                3 -> listOf(
                    Offset(shipCenterX - shipW * 0.28f, shipCenterY - shipH * 0.24f),
                    Offset(shipCenterX, shipCenterY - shipH * 0.42f),
                    Offset(shipCenterX + shipW * 0.28f, shipCenterY - shipH * 0.24f)
                )
                2 -> listOf(
                    Offset(shipCenterX - shipW * 0.22f, shipCenterY - shipH * 0.26f),
                    Offset(shipCenterX + shipW * 0.22f, shipCenterY - shipH * 0.26f)
                )
                else -> listOf(Offset(shipCenterX, shipCenterY - shipH * 0.36f))
            }

            // Draw plasma tractor beams first
            beams.forEachIndexed { idx, b ->
                val target = debrisList.find { it.id == b.targetDebrisId } ?: return@forEachIndexed
                val start = emitters[idx % emitters.size]
                val end = Offset(target.x * size.width, target.y * size.height)
                val beamColor = when {
                    isPrismaticSkin -> Color(0xFFFF66E5)
                    isBattleship -> BrassBright
                    b.isAuto -> CrtGreen
                    else -> FrostCyan
                }
                drawLine(
                    color = beamColor.copy(alpha = 0.36f),
                    start = start,
                    end = end,
                    strokeWidth = 11f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = beamColor,
                    start = start,
                    end = end,
                    strokeWidth = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), phase = -tSec * 90f)
                )
                drawCircle(
                    color = beamColor,
                    radius = 16f,
                    center = end,
                    style = Stroke(width = 2.5f)
                )
            }

            // Draw drifting debris pixel sprites (FilterQuality.None!)
            val debrisScale = (size.width / 115f).coerceIn(2.8f, 4.5f)
            debrisList.forEach { d ->
                val sprite = PixelSpriteEngine.getDebrisSprite(d.kind)
                val dx = d.x * size.width
                val dy = d.y * size.height
                if (d.kind == 3) {
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.24f),
                        radius = 28f,
                        center = Offset(dx, dy)
                    )
                }
                drawPixelSprite(
                    sprite = sprite,
                    centerX = dx,
                    centerY = dy,
                    pixelScale = debrisScale
                )
            }

            // ==================== MONUMENTAL GOTHIC CATHEDRAL WARSHIP (55%-75% WIDTH) ====================
            // 1. Protective Energy Shield Halo (Golden for Battleship / Rainbow Prism for Prismatic Skin)
            if (isPrismaticSkin || isBattleship || isCruiser) {
                val rainbow = listOf(
                    Color(0xFFFF3B6B), Color(0xFFFFB830), CrtGreen, FrostCyan, Color(0xFFC084FC), Color(0xFFFF66E5), Color(0xFFFF3B6B)
                )
                val haloBrush = if (isPrismaticSkin) {
                    Brush.sweepGradient(rainbow.map { it.copy(alpha = 0.55f) }, center = Offset(shipCenterX, shipCenterY))
                } else {
                    Brush.radialGradient(
                        listOf(trimPrimary.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(shipCenterX, shipCenterY),
                        radius = shipW * 0.62f
                    )
                }
                drawOval(
                    brush = haloBrush,
                    topLeft = Offset(shipCenterX - shipW * 0.56f, shipCenterY - shipH * 0.58f),
                    size = androidx.compose.ui.geometry.Size(shipW * 1.12f, shipH * 1.16f)
                )
                if (isPrismaticSkin || isBattleship) {
                    rotate((tSec * 22f) % 360f, pivot = Offset(shipCenterX, shipCenterY)) {
                        drawOval(
                            brush = if (isPrismaticSkin) Brush.sweepGradient(rainbow) else Brush.linearGradient(listOf(BrassBright, Color.Transparent, BrassGold)),
                            topLeft = Offset(shipCenterX - shipW * 0.54f, shipCenterY - shipH * 0.52f),
                            size = androidx.compose.ui.geometry.Size(shipW * 1.08f, shipH * 1.04f),
                            style = Stroke(width = if (isPrismaticSkin) 2.8f else 2f)
                        )
                    }
                }
            }

            // 2. Pulsing Multi-Nozzle Plasma Thrusters along stern bottom
            val nozzleCount = if (isBattleship) 5 else if (isCruiser) 4 else 2
            for (n in 0 until nozzleCount) {
                val frac = if (nozzleCount == 1) 0f else (n.toFloat() / (nozzleCount - 1) - 0.5f) * 0.68f
                val nx = shipCenterX + frac * shipW
                val flameH = (12f + sin(tSec * 26f + n * 1.3f) * 6f) * (if (isBattleship) 1.35f else 1f)
                drawRect(
                    color = engineGlow.copy(alpha = 0.45f),
                    topLeft = Offset(nx - 8f, shipCenterY + shipH * 0.26f),
                    size = androidx.compose.ui.geometry.Size(16f, flameH + 6f)
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset(nx - 3.5f, shipCenterY + shipH * 0.26f),
                    size = androidx.compose.ui.geometry.Size(7f, flameH * 0.7f)
                )
            }

            // 3. Lower Armored Cathedral Hull & Swept Armored Wings
            val mainHull = Path().apply {
                moveTo(shipCenterX, shipCenterY - shipH * 0.50f) // Armored Aquila Ram Prow
                lineTo(shipCenterX + shipW * 0.16f, shipCenterY - shipH * 0.30f)
                lineTo(shipCenterX + shipW * 0.48f, shipCenterY - shipH * 0.04f)
                lineTo(shipCenterX + shipW * 0.42f, shipCenterY + shipH * 0.28f)
                lineTo(shipCenterX + shipW * 0.18f, shipCenterY + shipH * 0.34f)
                lineTo(shipCenterX - shipW * 0.18f, shipCenterY + shipH * 0.34f)
                lineTo(shipCenterX - shipW * 0.42f, shipCenterY + shipH * 0.28f)
                lineTo(shipCenterX - shipW * 0.48f, shipCenterY - shipH * 0.04f)
                lineTo(shipCenterX - shipW * 0.16f, shipCenterY - shipH * 0.30f)
                close()
            }
            drawPath(
                mainHull,
                brush = Brush.verticalGradient(
                    listOf(hullPrimary.copy(alpha = 1f), Color(0xFF141821), ObsidianHull),
                    startY = shipCenterY - shipH * 0.50f,
                    endY = shipCenterY + shipH * 0.36f
                )
            )
            drawPath(mainHull, color = trimPrimary, style = Stroke(width = if (isBattleship) 3.2f else 2.2f))

            // 4. Multi-Tier Gothic Cathedral Superstructure & Spires
            val spireCount = if (isBattleship) 5 else if (isCruiser) 3 else 1
            for (s in 0 until spireCount) {
                val offsetFrac = if (spireCount == 1) 0f else (s.toFloat() / (spireCount - 1) - 0.5f) * 0.52f
                val sx = shipCenterX + offsetFrac * shipW
                val spireH = shipH * (if (s == spireCount / 2) 0.46f else 0.30f)
                val spireW = shipW * 0.065f
                val spire = Path().apply {
                    moveTo(sx, shipCenterY - spireH)
                    lineTo(sx + spireW, shipCenterY + shipH * 0.10f)
                    lineTo(sx - spireW, shipCenterY + shipH * 0.10f)
                    close()
                }
                drawPath(spire, color = hullPrimary)
                drawPath(spire, color = trimPrimary, style = Stroke(width = 1.6f))
            }

            // 5. Golden Aquila Wing Ornamentation on Prow + Illuminated Stained-Glass Ports
            for (dir in listOf(-1f, 1f)) {
                drawLine(
                    color = trimPrimary,
                    start = Offset(shipCenterX, shipCenterY - shipH * 0.22f),
                    end = Offset(shipCenterX + dir * shipW * 0.36f, shipCenterY - shipH * 0.02f),
                    strokeWidth = if (isBattleship) 3.6f else 2.4f
                )
                drawLine(
                    color = trimPrimary.copy(alpha = 0.8f),
                    start = Offset(shipCenterX, shipCenterY - shipH * 0.10f),
                    end = Offset(shipCenterX + dir * shipW * 0.30f, shipCenterY + shipH * 0.08f),
                    strokeWidth = 2f
                )
            }
            // Lit gothic cathedral viewport windows along the broadside
            val winCount = if (isBattleship) 9 else if (isCruiser) 7 else 5
            for (wIdx in 0 until winCount) {
                val wf = (wIdx.toFloat() / (winCount - 1) - 0.5f) * 0.64f
                drawRect(
                    color = if (isPrismaticSkin) FrostCyan else BrassBright,
                    topLeft = Offset(shipCenterX + wf * shipW - 2.5f, shipCenterY + shipH * 0.04f),
                    size = androidx.compose.ui.geometry.Size(5f, 8f)
                )
            }

            // 6. Rotating Broadside Flak Turrets
            val turretAngles = sin(tSec * 1.9f) * 0.45f
            for (dir in listOf(-1f, 1f)) {
                val tx = shipCenterX + dir * shipW * 0.28f
                val ty = shipCenterY + shipH * 0.14f
                drawCircle(trimPrimary, 7f, Offset(tx, ty))
                drawLine(
                    color = Color.White,
                    start = Offset(tx, ty),
                    end = Offset(tx + dir * 14f, ty - 10f + turretAngles * 12f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }

            // Draw floating pixel harvest numbers
            floatTexts.forEach { ft ->
                textPaint.color = ft.colorInt
                textPaint.alpha = (ft.life.coerceIn(0f, 1f) * 255).toInt()
                drawContext.canvas.nativeCanvas.drawText(
                    ft.text,
                    ft.x * size.width,
                    ft.y * size.height,
                    textPaint
                )
            }
        }

        // Top-left status overlay (Auto-Servitor status)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ObsidianHull.copy(alpha = 0.84f))
                .border(1.dp, if (autoServitorActive) CrtGreen else BrassGold, RoundedCornerShape(4.dp))
                .clickable(enabled = !autoServitorOwned, onClick = onQuickUnlockAuto)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.PrecisionManufacturing,
                contentDescription = "机仆状态",
                tint = if (autoServitorActive) CrtGreen else BrassBright,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = when {
                    autoServitorOwned -> "机仆托管中 · ${shipSpec.shipClass.beamCount}道牵引"
                    autoServitorActive -> "机仆租用中 (${rentRemainingSec}s)"
                    else -> "点漂浮残骸打捞 · 点此开全自动"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (autoServitorActive) CrtGreen else BrassBright
            )
        }

        // Top-right Quick Entry: 【皇家船坞】 & 【✨AI战舰绘】
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xDD2E0F40))
                    .border(1.dp, Color(0xFFFF66C4), RoundedCornerShape(5.dp))
                    .clickable(onClick = onAiGenerateShipArt)
                    .testTag("bridge_ai_ship_art_button")
                    .padding(horizontal = 7.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "AI战舰立绘", tint = Color(0xFFFF9DE0), modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text("AI战舰绘", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD6F0), fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(ObsidianHull.copy(alpha = 0.88f))
                    .border(1.dp, BrassBright, RoundedCornerShape(5.dp))
                    .clickable(onClick = onOpenShipDock)
                    .testTag("bridge_open_ship_dock_button")
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.DirectionsBoat, contentDescription = "皇家船坞", tint = BrassBright, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("皇家船坞", style = MaterialTheme.typography.labelSmall, color = BrassBright, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom-left Active Ship AI Art Thumbnail (if generated/uploaded) + Flagship Name Badge
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clickable(onClick = onOpenShipDock),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val cleanShipModel: Any? = customShipArtPath?.takeIf { it.isNotBlank() }?.let { raw ->
                val p = raw.substringBefore("?t=")
                if (p.startsWith("/")) File(p) else raw
            }
            if (cleanShipModel != null) {
                AsyncImage(
                    model = cleanShipModel,
                    contentDescription = shipSpec.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp, 30.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, shipSpec.trimColor, RoundedCornerShape(4.dp))
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianHull.copy(alpha = 0.82f))
                    .border(1.dp, shipSpec.trimColor.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${shipSpec.shortName} · ${activeSkin?.name ?: shipSpec.shipClass.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = shipSpec.trimColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CabinCard(
    type: CabinType,
    level: Int,
    state: GameState,
    assignedHeroName: String?,
    isPreferredMatch: Boolean,
    bonusPct: Int,
    scrapCost: Long,
    ceramiteCost: Long,
    canAfford: Boolean,
    onUpgrade: () -> Unit,
    onAssignClick: () -> Unit,
    onForgeEquip: ((Int) -> Unit)?,
    onToggleAutoForge: (() -> Unit)?,
    onSelectAutoSmeltThreshold: ((EquipRarity) -> Unit)?
) {
    GothicCard(
        borderColor = if (type == CabinType.GEAR_FOUNDRY) FlameOrange else if (assignedHeroName != null) BrassGold else BrassDim.copy(alpha = 0.65f),
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Lv.$level",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrtGreen
                    )
                }
                Text(
                    text = "${type.subtitle} (${type.resourceLabel})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            GothicActionButton(
                text = "升级 (${scrapCost}铁" + (if (ceramiteCost > 0) "/${ceramiteCost}钢" else "") + ")",
                onClick = onUpgrade,
                enabled = canAfford,
                testTag = "upgrade_cabin_${type.name.lowercase()}"
            )
        }

        Spacer(Modifier.height(8.dp))

        // Hero Garrison Slot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(IronPanel)
                .border(
                    1.dp,
                    if (isPreferredMatch) CrtGreen else BrassDim.copy(alpha = 0.5f),
                    RoundedCornerShape(4.dp)
                )
                .clickable(onClick = onAssignClick)
                .testTag("assign_cabin_${type.name.lowercase()}")
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = "委任英雄",
                tint = if (assignedHeroName != null) CrtGreen else BrassGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (assignedHeroName != null) {
                    "驻守: $assignedHeroName (+$bonusPct%" + (if (isPreferredMatch) " 专精" else "") + ")"
                } else {
                    "点击委任英雄 · 激活2技能生产加成"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (assignedHeroName != null) CrtGreen else Parchment
            )
        }

        // Reworked 8-Slot x 7-Rarity Equipment Forge Panel inside GEAR_FOUNDRY!
        if (onForgeEquip != null && onToggleAutoForge != null && onSelectAutoSmeltThreshold != null) {
            Spacer(Modifier.height(10.dp))
            val odds = remember(level) { EquipmentData.forgeOddsForLevel(level) }
            val tierBanner = when {
                level >= 26 -> "Lv.26+ 至臻阶 · 已解锁【炫彩至臻】锻造概率！"
                level >= 16 -> "Lv.16~25 超凡阶 · 已解锁【红色超凡套装】（26级开炫彩）"
                level >= 6 -> "Lv.6~15 传说阶 · 已解锁【橙色传说套装】（16级开红装）"
                else -> "Lv.1~5 启航阶 · 白/绿/蓝为主（6级解锁橙色传说套装）"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull.copy(alpha = 0.85f))
                    .border(1.dp, FlameOrange.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "⚒ 新版 8槽×7品级军械锻造炉 · 副产星铸强化石",
                    style = MaterialTheme.typography.labelLarge,
                    color = FlameOrange,
                    fontWeight = FontWeight.Bold
                )
                Text(text = tierBanner, style = MaterialTheme.typography.labelSmall, color = BrassBright)

                // Segmented 7-Rarity Probability Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(IronPanel)
                ) {
                    EquipRarity.entries.forEach { r ->
                        val pct = odds[r] ?: 0f
                        if (pct > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(pct)
                                    .fillMaxSize()
                                    .background(r.color)
                            )
                        }
                    }
                }

                // Odds Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EquipRarity.entries.forEach { r ->
                        val pct = odds[r] ?: 0f
                        if (pct > 0f) {
                            Text(
                                text = "${r.shortLabel}${"%.0f".format(pct)}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = r.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1x and 10x Forge Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "锻造 ×1 (180铁/45钢)",
                        onClick = { onForgeEquip(1) },
                        testTag = "forge_equip_1x_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "⚡ 连续锻造 ×10",
                        onClick = { onForgeEquip(10) },
                        isCrimson = true,
                        testTag = "forge_equip_10x_button",
                        modifier = Modifier.weight(1.1f)
                    )
                }

                // Auto-Forge + Auto-Smelt (Bound to ¥68 Monthly Card)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.autoForgeMonthCardOwned) {
                                if (state.autoForgeEnabled) "✓ 自动锻造+自动熔炼运行中（每4秒）" else "高阶月卡已激活 · 可一键托管锻造"
                            } else {
                                "🔒 自动锻造 + 自动熔炼低品装备（¥68 高级月卡）"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.autoForgeEnabled) CrtGreen else Color(0xFFFF79C6),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GothicActionButton(
                        text = when {
                            !state.autoForgeMonthCardOwned -> "¥68 解锁托管"
                            state.autoForgeEnabled -> "暂停自动"
                            else -> "开启自动"
                        },
                        onClick = onToggleAutoForge,
                        isCrt = state.autoForgeEnabled,
                        isCrimson = !state.autoForgeMonthCardOwned,
                        testTag = "toggle_auto_forge_button"
                    )
                }

                if (state.autoForgeMonthCardOwned) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("自动熔炼阈值:", style = MaterialTheme.typography.labelSmall, color = Parchment)
                        listOf(EquipRarity.WHITE, EquipRarity.GREEN, EquipRarity.BLUE, EquipRarity.PURPLE).forEach { r ->
                            ClickableChip(
                                label = "${r.shortLabel}及以下",
                                selected = state.autoSmeltBelowRarity == r,
                                accent = r.color,
                                onClick = { onSelectAutoSmeltThreshold(r) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGarrisonDialog(
    cabinType: CabinType,
    state: GameState,
    onAssign: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ownedHeroes = HeroCatalog.heroes
        .filter { state.heroes[it.id]?.owned == true }
        .sortedWith(
            compareByDescending<com.example.game.model.HeroTemplate> { it.preferredCabin == cabinType }
                .thenByDescending { it.rarity.ordinal }
        )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "委任进驻 · ${cabinType.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
                Text(
                    text = "已优先置顶专精英雄（触发 100% 生产2技能倍率）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ownedHeroes, key = { it.id }) { template ->
                        val inst = state.heroes[template.id]!!
                        val isMatch = template.preferredCabin == cabinType
                        val pct = if (isMatch) template.cabinBonusPerStarPct * inst.star
                        else (template.cabinBonusPerStarPct * inst.star * 0.45f).toInt()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(IronPanel)
                                .border(
                                    1.dp,
                                    if (isMatch) CrtGreen else BrassDim,
                                    RoundedCornerShape(5.dp)
                                )
                                .clickable { onAssign(template.id) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${template.name} (${inst.star}★)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = template.rarity.color
                                    )
                                    if (isMatch) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "专精匹配",
                                            tint = CrtGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = template.skills[1].description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "+$pct%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isMatch) CrtGreen else BrassGold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "撤回驻守",
                        onClick = { onAssign(null) },
                        isCrimson = true,
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "取消",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
