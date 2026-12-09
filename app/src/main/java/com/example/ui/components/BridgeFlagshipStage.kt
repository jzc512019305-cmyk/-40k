package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.game.data.ShipsData
import com.example.game.model.CabinType
import com.example.game.model.GameState
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CinzelDecorativeFontFamily
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.GothicXiaoWeiFontFamily
import com.example.ui.theme.IronPanel
import com.example.ui.theme.NotoSerifScFontFamily
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidPurple
import java.io.File
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class StageDebris(
    val id: Long,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val kind: Int, // 0=废铁, 1=陶钢, 2=燃料, 3=遗物箱
    var hooked: Boolean = false
)

private data class StageTractorBeam(
    val targetDebrisId: Long,
    var progress: Float = 0f,
    val isAuto: Boolean,
    val anchorSlot: Int = 0
)

private data class StageFloatText(
    val text: String,
    var x: Float,
    var y: Float,
    var life: Float = 1.0f,
    val colorInt: Int
)

private data class StageStarDot(val x: Float, val y: Float, val speed: Float, val size: Float, val warm: Boolean)

private fun resolveCoilModel(customPathOrUrl: String?, bundledResId: Int): Any {
    if (!customPathOrUrl.isNullOrBlank()) {
        val clean = customPathOrUrl.substringBefore("?t=")
        return if (clean.startsWith("/")) File(clean) else customPathOrUrl
    }
    return bundledResId
}

/**
 * Turn 7 【旗舰真图渲染层 — 3-Layer Spatial Compositing Stage】
 * - Layer 1 (Bottom Canvas): Deep cosmic nebula, scrolling starfield & drifting salvage debris
 * - Layer 2 (Middle Real HD Ship Image): Real HD Warship / Skin photo (zero wireframe polygons!),
 *   scaled by Frigate(0.78x)/Cruiser(0.89x)/Battleship(1.00x) × user scale (70%~120%),
 *   with smooth floating bob + Screen black-matte removal + radial elliptical edge feathering
 * - Layer 3 (Top Transparent FX Canvas): Thruster plasma plumes, ventral hardpoint tractor beams,
 *   rare/prismatic hull shield halo, and floating salvage gain text
 * - Interactive Bottom-Left Dual Thumbnail Switcher (原舰形态 vs 涂装形态) + Quick Photo Tweak dialog
 */
@Composable
fun BridgeFlagshipStage(
    state: GameState,
    onSalvageCollected: (Int, Boolean) -> String,
    onSelectPreferSkin: (Boolean) -> Unit,
    onUpdateShipPhotoScale: (Float) -> Unit,
    onToggleShipBlackBlend: (Boolean) -> Unit,
    onUploadFlagshipArt: (artKey: String, uri: Uri) -> Unit,
    onSetFlagshipArtUrl: (artKey: String, url: String) -> Unit,
    onResetFlagshipArt: (artKey: String) -> Unit,
    onOpenShipDock: () -> Unit,
    onAiGenerateActiveShipArt: () -> Unit,
    onQuickNavigateSupply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = remember(
        state.activeShipId,
        state.ownedSkinIds,
        state.activeSkinId,
        state.customArtPaths,
        state.shipDisplayPreferSkin
    ) {
        ShipsData.resolveActiveShipVisual(
            activeShipId = state.activeShipId,
            ownedSkinIds = state.ownedSkinIds,
            activeSkinId = state.activeSkinId,
            customArtPaths = state.customArtPaths,
            preferSkin = state.shipDisplayPreferSkin
        )
    }

    var showTweakDialog by remember { mutableStateOf(false) }

    val latestAuto by rememberUpdatedState(state.isAutoServitorActive)
    val latestTractorLvl by rememberUpdatedState(state.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1)
    val latestBeamCount by rememberUpdatedState(visual.shipSpec.shipClass.beamCount)
    val latestCallback by rememberUpdatedState(onSalvageCollected)

    val debrisList = remember { mutableStateListOf<StageDebris>() }
    val beams = remember { mutableStateListOf<StageTractorBeam>() }
    val floatTexts = remember { mutableStateListOf<StageFloatText>() }
    val stars = remember {
        List(54) {
            StageStarDot(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = 0.010f + Random.nextFloat() * 0.036f,
                size = if (Random.nextFloat() < 0.22f) 3.4f else 1.8f,
                warm = Random.nextFloat() < 0.35f
            )
        }
    }

    var frameClock by remember { mutableLongStateOf(0L) }
    var stageWidthPx by remember { mutableStateOf(360f) }
    var stageHeightPx by remember { mutableStateOf(260f) }

    val textPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 29f
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }

    val infinite = rememberInfiniteTransition(label = "ship_hover_anim")
    val hoverOffsetDp by infinite.animateFloat(
        initialValue = -5.5f,
        targetValue = 5.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hover_bob"
    )
    val auraAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "aura_angle"
    )

    // 60 FPS salvage physics & tractor hook loop
    LaunchedEffect(Unit) {
        var lastNs = 0L
        var spawnAcc = 0f
        var autoHookAcc = 0f
        var nextId = 1L
        var slotToggle = 0

        repeat(5) { idx ->
            val roll = Random.nextFloat()
            val kind = when {
                roll < 0.45f -> 0
                roll < 0.72f -> 1
                roll < 0.90f -> 2
                else -> 3
            }
            debrisList.add(
                StageDebris(
                    id = nextId++,
                    x = 0.14f + idx * 0.18f,
                    y = 0.14f + Random.nextFloat() * 0.28f,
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

                spawnAcc += dt
                val spawnInterval = (1.30f - latestTractorLvl * 0.06f).coerceAtLeast(0.50f)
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
                        StageDebris(
                            id = nextId++,
                            x = if (fromLeft) -0.05f else 1.05f,
                            y = 0.13f + Random.nextFloat() * 0.30f,
                            vx = (if (fromLeft) 1f else -1f) * (0.055f + Random.nextFloat() * 0.06f),
                            vy = (Random.nextFloat() - 0.5f) * 0.018f,
                            kind = kind
                        )
                    )
                }

                val iter = debrisList.iterator()
                while (iter.hasNext()) {
                    val d = iter.next()
                    if (!d.hooked) {
                        d.x += d.vx * dt
                        d.y = (d.y + d.vy * dt).coerceIn(0.11f, 0.48f)
                        if (d.x < -0.14f || d.x > 1.14f) iter.remove()
                    }
                }

                if (latestAuto) {
                    autoHookAcc += dt
                    val maxBeams = (latestBeamCount + latestTractorLvl / 3).coerceAtLeast(latestBeamCount)
                    if (autoHookAcc >= 0.35f && beams.size < maxBeams) {
                        val candidate = debrisList.firstOrNull { !it.hooked && it.x in 0.08f..0.92f }
                        if (candidate != null) {
                            autoHookAcc = 0f
                            candidate.hooked = true
                            beams.add(StageTractorBeam(candidate.id, 0f, isAuto = true, anchorSlot = slotToggle++ % latestBeamCount))
                        }
                    }
                }

                // Pull hooked debris toward the flagship ventral anchor at (0.50, 0.62)
                val beamIter = beams.iterator()
                while (beamIter.hasNext()) {
                    val b = beamIter.next()
                    val target = debrisList.find { it.id == b.targetDebrisId }
                    if (target == null) {
                        beamIter.remove()
                        continue
                    }
                    b.progress += dt * (2.4f + latestTractorLvl * 0.15f)
                    val pullT = (dt * 4.5f).coerceAtMost(0.42f)
                    target.x += (0.50f - target.x) * pullT
                    target.y += (0.60f - target.y) * pullT
                    if (b.progress >= 1f || hypot((target.x - 0.50f).toDouble(), (target.y - 0.60f).toDouble()) < 0.065) {
                        val label = latestCallback(target.kind, b.isAuto)
                        val col = when (target.kind) {
                            0 -> android.graphics.Color.parseColor("#FFF0B8")
                            1 -> android.graphics.Color.parseColor("#66E3FF")
                            2 -> android.graphics.Color.parseColor("#FF8A3D")
                            else -> android.graphics.Color.parseColor("#38FF7A")
                        }
                        floatTexts.add(
                            StageFloatText(
                                text = label,
                                x = 0.50f + (Random.nextFloat() - 0.5f) * 0.28f,
                                y = 0.48f,
                                life = 1.0f,
                                colorInt = col
                            )
                        )
                        debrisList.remove(target)
                        beamIter.remove()
                    }
                }

                val textIter = floatTexts.iterator()
                while (textIter.hasNext()) {
                    val ft = textIter.next()
                    ft.y -= dt * 0.17f
                    ft.life -= dt * 1.12f
                    if (ft.life <= 0f) textIter.remove()
                }
            }
        }
    }

    // Contrast (1.14) + Brightness (+12) ColorMatrix for crisp pure-black Screen matte blending
    val shipEnhanceFilter = remember(state.shipBlackBlendEnabled) {
        if (!state.shipBlackBlendEnabled) null
        else {
            val c = 1.14f
            val b = 10f
            val t = (1f - c) * 128f + b
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF04060B), Color(0xFF0B0F1A), Color(0xFF141016))
                )
            )
            .border(BorderStroke(1.2.dp, BrassDim.copy(alpha = 0.85f)))
            .testTag("bridge_salvage_canvas")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (stageWidthPx <= 0f || stageHeightPx <= 0f) return@detectTapGestures
                    val nx = offset.x / stageWidthPx
                    val ny = offset.y / stageHeightPx
                    val hit = debrisList
                        .filter { !it.hooked }
                        .minByOrNull { hypot((it.x - nx).toDouble(), (it.y - ny).toDouble()) }
                    if (hit != null && hypot((hit.x - nx).toDouble(), (hit.y - ny).toDouble()) < 0.17) {
                        hit.hooked = true
                        beams.add(StageTractorBeam(hit.id, 0f, isAuto = false, anchorSlot = 0))
                    }
                }
            }
    ) {
        // ==================== LAYER 1: Deep Void Starfield, Dark-Gold Nebula & Drifting Debris ====================
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tSec = (frameClock / 1_000_000_000.0).toFloat()
            stageWidthPx = size.width
            stageHeightPx = size.height
            val w = size.width
            val h = size.height

            // Subtle dark-gold & violet cosmic nebula clouds
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(visual.accentColor.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.56f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.50f, h * 0.56f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3E1B47).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.25f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.18f, h * 0.25f)
            )

            // Scrolling parallax starfield
            stars.forEach { star ->
                val sx = ((star.x - tSec * star.speed) % 1f + 1f) % 1f
                val twinkle = 0.35f + 0.55f * ((sin(tSec * 2.4f + star.x * 20f) + 1f) * 0.5f)
                val starCol = if (star.warm) BrassBright else Color(0xFFD6E6FF)
                drawRect(
                    color = starCol.copy(alpha = twinkle),
                    topLeft = Offset(sx * w, star.y * h),
                    size = Size(star.size, star.size)
                )
            }

            // Drifting Void Debris & Relic Crates in upper lane
            debrisList.forEach { d ->
                drawStageDebrisSprite(
                    cx = d.x * w,
                    cy = d.y * h,
                    kind = d.kind,
                    pulse = (sin(tSec * 5f + d.id) + 1f) * 0.5f
                )
            }
        }

        // ==================== LAYER 2: REAL HD WARSHIP / SKIN PHOTO (Zero Wireframe!) ====================
        val classScale = visual.shipSpec.shipClass.visualScaleMultiplier
        val widthFraction = (0.86f * classScale * state.shipPhotoScale).coerceIn(0.60f, 0.98f)
        val mainModel = resolveCoilModel(visual.customPathOrUrl, visual.bundledResId)

        val screenPaint = remember { Paint().apply { blendMode = BlendMode.Screen } }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 34.dp, bottom = 12.dp)
                .fillMaxWidth(widthFraction)
                .aspectRatio(16f / 9f)
                .graphicsLayer {
                    translationY = hoverOffsetDp.dp.toPx()
                }
                .then(
                    if (state.shipBlackBlendEnabled) {
                        Modifier.drawWithContent {
                            // Offscreen layer with BlendMode.Screen dissolves #000000 black background
                            // seamlessly into the cosmic starfield + soft radial elliptical edge feathering!
                            drawIntoCanvas { canvas ->
                                canvas.saveLayer(Rect(Offset.Zero, size), screenPaint)
                                drawContent()
                                drawRect(
                                    brush = Brush.radialGradient(
                                        0.0f to Color.White,
                                        0.68f to Color.White,
                                        0.91f to Color.White.copy(alpha = 0.48f),
                                        1.0f to Color.Transparent,
                                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                                        radius = size.width * 0.53f
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                                canvas.restore()
                            }
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = mainModel,
                contentDescription = visual.displayTitle,
                contentScale = ContentScale.Fit,
                colorFilter = shipEnhanceFilter,
                modifier = Modifier.fillMaxSize()
            )
        }

        // ==================== LAYER 3: Transparent FX Overlay (Beams, Thrusters, Aura Shield, Float Text) ====================
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tSec = (frameClock / 1_000_000_000.0).toFloat()
            val w = size.width
            val h = size.height
            val shipCx = w * 0.50f
            val shipCy = h * 0.56f + hoverOffsetDp.dp.toPx()
            val shipHalfW = w * widthFraction * 0.44f
            val shipHalfH = shipHalfW * 0.42f

            // Rare / Prismatic Skin Shield Halo around the real flagship!
            if (visual.activeSkin != null && visual.showingSkin) {
                val auraR = shipHalfW * 1.08f
                if (visual.isPrismaticAura) {
                    rotate(degrees = auraAngle, pivot = Offset(shipCx, shipCy)) {
                        drawOval(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFF5CE1).copy(alpha = 0.42f),
                                    Color(0xFF66F7FF).copy(alpha = 0.48f),
                                    Color(0xFFFFE066).copy(alpha = 0.42f),
                                    Color(0xFFA78BFA).copy(alpha = 0.42f),
                                    Color(0xFFFF5CE1).copy(alpha = 0.42f)
                                ),
                                center = Offset(shipCx, shipCy)
                            ),
                            topLeft = Offset(shipCx - auraR, shipCy - shipHalfH * 1.15f),
                            size = Size(auraR * 2f, shipHalfH * 2.30f),
                            style = Stroke(width = 3.2f)
                        )
                    }
                } else {
                    val pulseA = 0.16f + 0.14f * ((sin(tSec * 3.2f) + 1f) * 0.5f)
                    drawOval(
                        color = visual.accentColor.copy(alpha = pulseA),
                        topLeft = Offset(shipCx - auraR, shipCy - shipHalfH * 1.06f),
                        size = Size(auraR * 2f, shipHalfH * 2.12f),
                        style = Stroke(width = 2.2f)
                    )
                }
            }

            // Pulsing Engine Thruster Particles behind stern
            val engColor = visual.activeSkin?.engineGlow ?: visual.shipSpec.engineColor
            val engCount = visual.shipSpec.shipClass.beamCount
            val engBaseX = shipCx - shipHalfW * 0.88f
            for (i in 0 until engCount) {
                val offsetFrac = if (engCount == 1) 0f else (i - (engCount - 1) / 2f) * 0.24f
                val ey = shipCy + shipHalfH * offsetFrac
                val flicker = 0.72f + 0.28f * sin(tSec * 20f + i * 2.1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.45f * flicker), engColor.copy(alpha = 0.35f * flicker), Color.Transparent),
                        center = Offset(engBaseX, ey),
                        radius = 22f * flicker
                    ),
                    radius = 22f * flicker,
                    center = Offset(engBaseX, ey),
                    blendMode = BlendMode.Plus
                )
            }

            // Ventral Hardpoint Plasma Tractor Beams catching debris
            val beamColor = if (visual.isPrismaticAura) Color(0xFFFF80F5) else CrtGreen
            val anchorPoints = when (visual.shipSpec.shipClass.beamCount) {
                3 -> listOf(
                    Offset(shipCx - shipHalfW * 0.32f, shipCy - shipHalfH * 0.18f),
                    Offset(shipCx, shipCy - shipHalfH * 0.30f),
                    Offset(shipCx + shipHalfW * 0.34f, shipCy - shipHalfH * 0.14f)
                )
                2 -> listOf(
                    Offset(shipCx - shipHalfW * 0.22f, shipCy - shipHalfH * 0.22f),
                    Offset(shipCx + shipHalfW * 0.24f, shipCy - shipHalfH * 0.22f)
                )
                else -> listOf(Offset(shipCx + shipHalfW * 0.08f, shipCy - shipHalfH * 0.22f))
            }

            beams.forEachIndexed { idx, b ->
                val target = debrisList.find { it.id == b.targetDebrisId } ?: return@forEachIndexed
                val anchor = anchorPoints[(b.anchorSlot + idx) % anchorPoints.size]
                val end = Offset(target.x * w, target.y * h)
                val coreColor = if (b.isAuto) beamColor else FrostCyan

                drawLine(
                    color = coreColor.copy(alpha = 0.28f),
                    start = anchor,
                    end = end,
                    strokeWidth = 10f,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.92f),
                    start = anchor,
                    end = end,
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
                // Glowing muzzle flare at ship hardpoint + plasma claw at debris
                drawCircle(coreColor.copy(alpha = 0.85f), 6.5f, anchor, blendMode = BlendMode.Plus)
                drawCircle(coreColor, 7.5f, end, style = Stroke(width = 2.4f))
            }

            // Crisp Floating Salvage Resource Popups
            floatTexts.forEach { ft ->
                textPaint.color = ft.colorInt
                textPaint.alpha = (ft.life.coerceIn(0f, 1f) * 255).toInt()
                drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x * w, ft.y * h, textPaint)
            }
        }

        // ==================== TOP OVERLAY HUD: Flagship Title & Dock/AI Actions ====================
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Flagship Identity Badge
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull.copy(alpha = 0.78f))
                    .border(1.dp, visual.accentColor.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenShipDock)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "[${visual.shipSpec.shipClass.label}]",
                        fontFamily = CinzelDecorativeFontFamily,
                        fontSize = 9.sp,
                        color = visual.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    GoldFoilText(
                        text = visual.shipSpec.shortName,
                        fontSize = 12.5.sp,
                        fontFamily = GothicXiaoWeiFontFamily
                    )
                }
                Text(
                    text = if (visual.showingSkin && visual.activeSkin != null) {
                        "✦ 涂装：${visual.activeSkin.name} · ${visual.shipSpec.shipClass.beamCount}道光束"
                    } else {
                        "原舰形态 · ${visual.shipSpec.shipClass.beamCount}道牵引光束 · 点残骸打捞"
                    },
                    fontFamily = NotoSerifScFontFamily,
                    fontSize = 9.5.sp,
                    color = if (visual.isPrismaticAura) Color(0xFFFF88F0) else CrtGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right: Royal Dock + AI Generate + Auto-Servitor status pills
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF332614), Color(0xFF1A1309))))
                            .border(1.1.dp, BrassBright, RoundedCornerShape(5.dp))
                            .clickable(onClick = onOpenShipDock)
                            .testTag("bridge_open_ship_dock_button")
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "⚓ 皇家船坞 (${state.ownedShipIds.size}/6)",
                            fontFamily = NotoSerifScFontFamily,
                            fontSize = 10.sp,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF421552), Color(0xFF21092B))))
                            .border(1.dp, Color(0xFFFF79C6), RoundedCornerShape(5.dp))
                            .clickable(onClick = onAiGenerateActiveShipArt)
                            .testTag("bridge_ai_ship_art_button")
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "✨ AI绘舰",
                            fontFamily = NotoSerifScFontFamily,
                            fontSize = 10.sp,
                            color = Color(0xFFFFB2E6),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (state.isAutoServitorActive) Color(0xFF0A2416).copy(alpha = 0.9f) else Color(0xFF2B0B10).copy(alpha = 0.9f))
                        .border(1.dp, if (state.isAutoServitorActive) CrtGreen else CrimsonBright, RoundedCornerShape(5.dp))
                        .clickable(onClick = onQuickNavigateSupply)
                        .testTag("bridge_servitor_badge")
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = when {
                            state.autoServitorOwned -> "机仆托管：永久运行"
                            state.isAutoServitorActive -> "机仆体验：${state.servitorRentRemainingSec}s"
                            else -> "手动打捞 · 点此解锁托管"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isAutoServitorActive) CrtGreen else BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==================== BOTTOM-LEFT: Interactive Dual Form Switcher (原舰形态 <-> 涂装形态) + Photo Tweak ====================
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Thumbnail 1: Base Warship Form
            FlagshipFormThumb(
                label = "原舰",
                model = resolveCoilModel(visual.shipCustomPathOrUrl, visual.shipBundledResId),
                selected = !visual.showingSkin,
                accent = BrassBright,
                onClick = { onSelectPreferSkin(false) },
                testTag = "bridge_thumb_base_ship"
            )

            // Thumbnail 2: Equipped Skin Form (shown when a skin is equipped)
            if (visual.activeSkin != null && visual.skinBundledResId != null) {
                FlagshipFormThumb(
                    label = "涂装",
                    model = resolveCoilModel(visual.skinCustomPathOrUrl, visual.skinBundledResId),
                    selected = visual.showingSkin,
                    accent = if (visual.isPrismaticAura) Color(0xFFFF79E5) else visual.activeSkin.trimTint,
                    onClick = { onSelectPreferSkin(true) },
                    testTag = "bridge_thumb_active_skin"
                )
            }

            // Quick Photo Tweak / Upload / URL / Scale / Blend button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull.copy(alpha = 0.86f))
                    .border(1.dp, BrassGold.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .clickable { showTweakDialog = true }
                    .testTag("bridge_ship_photo_tweak_button")
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "微调旗舰真图",
                    tint = BrassBright,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "换图/微调",
                    fontFamily = NotoSerifScFontFamily,
                    fontSize = 10.sp,
                    color = BrassBright,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showTweakDialog) {
        FlagshipPhotoTweakDialog(
            visual = visual,
            photoScale = state.shipPhotoScale,
            blackBlendEnabled = state.shipBlackBlendEnabled,
            onScaleChange = onUpdateShipPhotoScale,
            onBlackBlendToggle = onToggleShipBlackBlend,
            onUploadLocal = { uri -> onUploadFlagshipArt(visual.activeArtKey, uri) },
            onSaveCustomUrl = { url -> onSetFlagshipArtUrl(visual.activeArtKey, url) },
            onResetToBundled = { onResetFlagshipArt(visual.activeArtKey) },
            onDismiss = { showTweakDialog = false }
        )
    }
}

@Composable
private fun FlagshipFormThumb(
    label: String,
    model: Any,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else BrassDim.copy(alpha = 0.6f),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        AsyncImage(
            model = model,
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(ObsidianHull.copy(alpha = if (selected) 0.85f else 0.65f))
                .padding(vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selected) "✦ $label" else label,
                fontFamily = NotoSerifScFontFamily,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                color = if (selected) accent else Parchment,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Quick Flagship Photo Tweak Dialog (Local Photo Upload / Custom URL / Scale 70%~120% / Pure-Black Blend).
 */
@Composable
fun FlagshipPhotoTweakDialog(
    visual: ShipsData.ActiveShipVisual,
    photoScale: Float,
    blackBlendEnabled: Boolean,
    onScaleChange: (Float) -> Unit,
    onBlackBlendToggle: (Boolean) -> Unit,
    onUploadLocal: (Uri) -> Unit,
    onSaveCustomUrl: (String) -> Unit,
    onResetToBundled: () -> Unit,
    onDismiss: () -> Unit
) {
    var urlInput by remember(visual.activeArtKey) {
        mutableStateOf(
            visual.customPathOrUrl?.takeIf { it.startsWith("http://") || it.startsWith("https://") } ?: ""
        )
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onUploadLocal(uri)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(9.dp),
            color = SteelPlate,
            border = BorderStroke(1.8.dp, BrassGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldFoilText(
                            text = "旗舰真图接口与画面微调",
                            fontSize = 15.5.sp
                        )
                        Text(
                            text = "当前资产槽位：${visual.activeArtKey}（${visual.displayTitle}）",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭", tint = BrassBright)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 1. Scale Slider (70% ~ 120%)
                val pct = (photoScale * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("缩放比例微调（70% ~ 120%）", style = MaterialTheme.typography.titleSmall, color = BrassBright)
                    Text("$pct%", style = MaterialTheme.typography.labelLarge, color = CrtGreen)
                }
                Slider(
                    value = photoScale,
                    onValueChange = onScaleChange,
                    valueRange = 0.70f..1.20f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrassBright,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = IronPanel
                    )
                )

                // 2. Pure-Black Matte Screen Blend Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(IronPanel)
                        .border(1.dp, BrassDim.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("纯黑底去底融合（Screen + 羽化遮罩）", style = MaterialTheme.typography.titleSmall, color = Parchment)
                        Text("消融黑底矩形边线，让战舰直接悬浮于深空星云中", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Switch(
                        checked = blackBlendEnabled,
                        onCheckedChange = onBlackBlendToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianHull,
                            checkedTrackColor = CrtGreen
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                // 3. Custom Image URL input
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("自定义战舰图片 URL (https://...)", style = MaterialTheme.typography.labelSmall) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassBright,
                        unfocusedBorderColor = BrassDim,
                        focusedTextColor = Parchment,
                        unfocusedTextColor = Parchment
                    )
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "本地上传照片",
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        isCrt = true,
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "应用图片 URL",
                        onClick = {
                            if (urlInput.trim().startsWith("http")) {
                                onSaveCustomUrl(urlInput.trim())
                            }
                        },
                        enabled = urlInput.trim().startsWith("http"),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (visual.customPathOrUrl != null) {
                    Spacer(Modifier.height(6.dp))
                    GothicActionButton(
                        text = "恢复内置高清旗舰真图",
                        onClick = onResetToBundled,
                        isCrimson = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStageDebrisSprite(cx: Float, cy: Float, kind: Int, pulse: Float) {
    val px = 4.2f
    val mainCol = when (kind) {
        0 -> Color(0xFF9E9484) // Scrap hull chunk
        1 -> Color(0xFF4CA8C8) // Ceramite armor plate
        2 -> Color(0xFFD96426) // Promethium barrel
        else -> Color(0xFF38FF7A) // Glowing relic pod
    }
    val hiCol = when (kind) {
        0 -> Color(0xFFD8CEBC)
        1 -> Color(0xFFA0ECFF)
        2 -> Color(0xFFFFB866)
        else -> Color(0xFFE0FFE8)
    }

    if (kind == 3) {
        drawCircle(
            color = CrtGreen.copy(alpha = 0.25f + 0.22f * pulse),
            radius = 20f,
            center = Offset(cx, cy),
            blendMode = BlendMode.Plus
        )
    }
    val ox = cx - 2.5f * px
    val oy = cy - 2.5f * px
    drawRect(Color(0xFF1A1E28), Offset(ox - 1f, oy - 1f), Size(5 * px + 2f, 5 * px + 2f))
    drawRect(mainCol, Offset(ox, oy + px), Size(5 * px, 3 * px))
    drawRect(mainCol, Offset(ox + px, oy), Size(3 * px, 5 * px))
    drawRect(hiCol, Offset(ox + px, oy + px), Size(2 * px, px))
}
