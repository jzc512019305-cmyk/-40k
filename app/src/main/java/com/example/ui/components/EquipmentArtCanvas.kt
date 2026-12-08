package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.ui.theme.BrassBright
import com.example.ui.theme.ObsidianHull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SetVisualPalette(
    val metalLight: Color,
    val metalMid: Color,
    val metalDark: Color,
    val trim: Color,
    val glow: Color,
    val bgTint: Color
)

/**
 * Turn 5 Family-Cohesive 8-Slot Equipment Artwork Renderer:
 * Every slot (HEAD, CHEST, HANDS, LEGS, CLOAK, WEAPON, ARMOR, BANNER) renders with multi-layered
 * metallic shading, specular highlights, and unified set-family visual motifs:
 * - null (White/Green/Blue loose gear): riveted industrial iron / olive / steel-blue
 * - IRON_SANCTUARY: deep cobalt steel + heavy gold trim + twin-wing imperial aquila motif
 * - BLOOD_CARNAGE: obsidian black + molten lava crimson + jagged spikes, chains & serrated teeth
 * - MACHINE_OVERDRIVE: dark burgundy-crimson + brass cogwheels + glowing emerald plasma tubes
 * - CELESTIAL_PRISM: sacred platinum-white + radiant gold + animated rainbow prism core & seraph wings
 */
@Composable
fun EquipmentArtCanvas(
    slot: EquipSlot,
    rarity: EquipRarity?,
    set: EquipSet?,
    modifier: Modifier = Modifier
) {
    val isPrismatic = rarity == EquipRarity.PRISMATIC || set == EquipSet.CELESTIAL_PRISM
    val isRed = rarity == EquipRarity.RED

    val infiniteTransition = rememberInfiniteTransition(label = "equip_fx_v5")
    val animAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "prism_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1050, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    val rarityColor = rarity?.color ?: Color(0xFF475569)
    val rainbowColors = listOf(
        Color(0xFFFF3B6B),
        Color(0xFFFFB830),
        Color(0xFF38FF7A),
        Color(0xFF38BDF8),
        Color(0xFFC084FC),
        Color(0xFFFF66E5),
        Color(0xFFFF3B6B)
    )

    val borderBrush = when {
        rarity == EquipRarity.PRISMATIC -> Brush.sweepGradient(rainbowColors)
        isRed -> Brush.linearGradient(
            listOf(Color(0xFFEF4444).copy(alpha = pulse), BrassBright, Color(0xFFDC2626).copy(alpha = pulse))
        )
        else -> Brush.linearGradient(listOf(rarityColor, rarityColor.copy(alpha = 0.65f)))
    }

    val palette = when (set) {
        EquipSet.IRON_SANCTUARY -> SetVisualPalette(
            metalLight = Color(0xFF5386C6),
            metalMid = Color(0xFF24436D),
            metalDark = Color(0xFF0E1B2F),
            trim = Color(0xFFF6CE6F),
            glow = Color(0xFF66E3FF),
            bgTint = Color(0xFF1D4ED8)
        )
        EquipSet.BLOOD_CARNAGE -> SetVisualPalette(
            metalLight = Color(0xFF4B2028),
            metalMid = Color(0xFF211015),
            metalDark = Color(0xFF0A0507),
            trim = Color(0xFFE03A44),
            glow = Color(0xFFFF6B35),
            bgTint = Color(0xFFB91C1C)
        )
        EquipSet.MACHINE_OVERDRIVE -> SetVisualPalette(
            metalLight = Color(0xFF8C2D38),
            metalMid = Color(0xFF4C141D),
            metalDark = Color(0xFF1A070B),
            trim = Color(0xFFD6A84F),
            glow = Color(0xFF38FF7A),
            bgTint = Color(0xFF15803D)
        )
        EquipSet.CELESTIAL_PRISM -> SetVisualPalette(
            metalLight = Color(0xFFF8FAFC),
            metalMid = Color(0xFFCBD5E1),
            metalDark = Color(0xFF475569),
            trim = Color(0xFFFFDF73),
            glow = Color(0xFFFF66E5),
            bgTint = Color(0xFFA855F7)
        )
        null -> when (rarity) {
            EquipRarity.BLUE -> SetVisualPalette(
                metalLight = Color(0xFF607D9E),
                metalMid = Color(0xFF33475E),
                metalDark = Color(0xFF151F2B),
                trim = Color(0xFF93C5FD),
                glow = Color(0xFF38BDF8),
                bgTint = Color(0xFF1E3A8A)
            )
            EquipRarity.GREEN -> SetVisualPalette(
                metalLight = Color(0xFF5D7358),
                metalMid = Color(0xFF354533),
                metalDark = Color(0xFF141C14),
                trim = Color(0xFF86EFAC),
                glow = Color(0xFF4ADE80),
                bgTint = Color(0xFF14532D)
            )
            EquipRarity.WHITE -> SetVisualPalette(
                metalLight = Color(0xFF8A95A5),
                metalMid = Color(0xFF4B5563),
                metalDark = Color(0xFF1F2937),
                trim = Color(0xFFCBD5E1),
                glow = Color(0xFFE2E8F0),
                bgTint = Color(0xFF334155)
            )
            else -> SetVisualPalette(
                metalLight = Color(0xFF475569),
                metalMid = Color(0xFF283140),
                metalDark = Color(0xFF11161F),
                trim = Color(0xFF64748B),
                glow = Color(0xFF475569),
                bgTint = Color(0xFF1E293B)
            )
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianHull)
            .border(
                width = when {
                    rarity == EquipRarity.PRISMATIC -> 2.5.dp
                    isRed -> 2.dp
                    else -> 1.5.dp
                },
                brush = borderBrush,
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f

            // 1. Background Set/Rarity Atmosphere
            if (isPrismatic) {
                rotate(animAngle, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(rainbowColors.map { it.copy(alpha = 0.30f) }),
                        radius = size.maxDimension * 0.72f,
                        center = Offset(cx, cy)
                    )
                }
            } else {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.bgTint.copy(alpha = if (rarity == null) 0.14f else 0.42f * pulse),
                            ObsidianHull
                        ),
                        center = Offset(cx, cy),
                        radius = size.maxDimension * 0.75f
                    )
                )
            }

            // 2. Subtle Set-Family Background Sigil (unifies all 8 slots visually!)
            when (set) {
                EquipSet.IRON_SANCTUARY -> drawAquilaWingBackdrop(cx, cy, w, h, palette.trim.copy(alpha = 0.20f))
                EquipSet.BLOOD_CARNAGE -> drawJaggedFlameBackdrop(cx, cy, w, h, palette.glow.copy(alpha = 0.22f))
                EquipSet.MACHINE_OVERDRIVE -> drawCogwheelRing(cx, cy, w * 0.40f, 10, palette.trim.copy(alpha = 0.22f))
                EquipSet.CELESTIAL_PRISM -> drawSeraphHaloBackdrop(cx, cy, w, h, animAngle, palette.trim.copy(alpha = 0.35f))
                null -> Unit
            }

            // 3. Detailed Slot Artwork + Set-Family Motifs
            drawFamilySlotArtwork(
                slot = slot,
                set = set,
                cx = cx,
                cy = cy,
                w = w,
                h = h,
                p = palette,
                pulse = pulse,
                rainbowColors = rainbowColors
            )

            // 4. Prismatic Star Sparkles
            if (isPrismatic) {
                val starOffsets = listOf(
                    Offset(w * 0.16f, h * 0.18f),
                    Offset(w * 0.84f, h * 0.22f),
                    Offset(w * 0.80f, h * 0.82f),
                    Offset(w * 0.18f, h * 0.78f)
                )
                starOffsets.forEachIndexed { idx, pt ->
                    val phase = ((animAngle + idx * 90f) % 360f) * PI.toFloat() / 180f
                    val r = (w * 0.085f) * (0.6f + 0.4f * sin(phase))
                    drawLine(Color.White, Offset(pt.x - r, pt.y), Offset(pt.x + r, pt.y), strokeWidth = 1.8f)
                    drawLine(Color.White, Offset(pt.x, pt.y - r), Offset(pt.x, pt.y + r), strokeWidth = 1.8f)
                }
            }
        }
    }
}

@Composable
fun EquipmentArtCanvas(
    item: EquipmentItem,
    modifier: Modifier = Modifier
) {
    EquipmentArtCanvas(
        slot = item.slot,
        rarity = item.rarity,
        set = item.set,
        modifier = modifier
    )
}

private fun DrawScope.drawAquilaWingBackdrop(cx: Float, cy: Float, w: Float, h: Float, color: Color) {
    for (dir in listOf(-1f, 1f)) {
        for (f in 0..2) {
            val yOff = cy - h * 0.10f + f * h * 0.09f
            drawLine(
                color = color,
                start = Offset(cx + dir * w * 0.06f, yOff),
                end = Offset(cx + dir * (w * 0.44f - f * w * 0.05f), yOff - h * 0.12f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawJaggedFlameBackdrop(cx: Float, cy: Float, w: Float, h: Float, color: Color) {
    for (i in 0..5) {
        val a = (i * 60f - 30f) * PI.toFloat() / 180f
        drawLine(
            color = color,
            start = Offset(cx + cos(a) * w * 0.18f, cy + sin(a) * h * 0.18f),
            end = Offset(cx + cos(a) * w * 0.46f, cy + sin(a) * h * 0.46f),
            strokeWidth = 2.6f
        )
    }
}

private fun DrawScope.drawCogwheelRing(cx: Float, cy: Float, radius: Float, teeth: Int, color: Color) {
    drawCircle(color = color, radius = radius * 0.80f, center = Offset(cx, cy), style = Stroke(2.2f))
    for (i in 0 until teeth) {
        val a = (PI * 2.0 * i / teeth).toFloat()
        drawLine(
            color = color,
            start = Offset(cx + cos(a) * radius * 0.78f, cy + sin(a) * radius * 0.78f),
            end = Offset(cx + cos(a) * radius * 1.04f, cy + sin(a) * radius * 1.04f),
            strokeWidth = 3.2f
        )
    }
}

private fun DrawScope.drawSeraphHaloBackdrop(cx: Float, cy: Float, w: Float, h: Float, angle: Float, color: Color) {
    rotate(angle * 0.4f, pivot = Offset(cx, cy)) {
        drawCircle(color = color, radius = w * 0.40f, center = Offset(cx, cy), style = Stroke(1.8f))
        for (i in 0..7) {
            val a = (i * 45f) * PI.toFloat() / 180f
            drawLine(
                color = color,
                start = Offset(cx + cos(a) * w * 0.30f, cy + sin(a) * h * 0.30f),
                end = Offset(cx + cos(a) * w * 0.46f, cy + sin(a) * h * 0.46f),
                strokeWidth = 2f
            )
        }
    }
}

private fun DrawScope.drawFamilySlotArtwork(
    slot: EquipSlot,
    set: EquipSet?,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    p: SetVisualPalette,
    pulse: Float,
    rainbowColors: List<Color>
) {
    val metalBrush = Brush.linearGradient(
        colors = listOf(p.metalLight, p.metalMid, p.metalDark),
        start = Offset(w * 0.15f, h * 0.12f),
        end = Offset(w * 0.85f, h * 0.88f)
    )
    val coreBrush = if (set == EquipSet.CELESTIAL_PRISM) {
        Brush.sweepGradient(rainbowColors, center = Offset(cx, cy))
    } else {
        Brush.radialGradient(listOf(Color.White, p.glow, p.glow.copy(alpha = 0.25f)))
    }

    when (slot) {
        EquipSlot.HEAD -> {
            // Set-specific crown / horns / hood / seraph halo
            when (set) {
                EquipSet.IRON_SANCTUARY -> {
                    // Imperial Aquila winged crest on helmet
                    for (d in listOf(-1f, 1f)) {
                        val wing = Path().apply {
                            moveTo(cx + d * w * 0.18f, h * 0.30f)
                            lineTo(cx + d * w * 0.42f, h * 0.12f)
                            lineTo(cx + d * w * 0.36f, h * 0.38f)
                            close()
                        }
                        drawPath(wing, p.trim)
                    }
                }
                EquipSet.BLOOD_CARNAGE -> {
                    // Twin jagged curved crimson horns
                    for (d in listOf(-1f, 1f)) {
                        val horn = Path().apply {
                            moveTo(cx + d * w * 0.20f, h * 0.34f)
                            quadraticTo(cx + d * w * 0.45f, h * 0.22f, cx + d * w * 0.38f, h * 0.08f)
                            quadraticTo(cx + d * w * 0.30f, h * 0.24f, cx + d * w * 0.14f, h * 0.26f)
                            close()
                        }
                        drawPath(horn, p.trim)
                    }
                }
                EquipSet.MACHINE_OVERDRIVE -> {
                    // Tech-Priest Hood Cowl + Brass Cog Crest
                    val hood = Path().apply {
                        moveTo(cx - w * 0.38f, h * 0.78f)
                        quadraticTo(cx - w * 0.42f, h * 0.20f, cx, h * 0.10f)
                        quadraticTo(cx + w * 0.42f, h * 0.20f, cx + w * 0.38f, h * 0.78f)
                        close()
                    }
                    drawPath(hood, Brush.verticalGradient(listOf(p.metalLight, p.metalDark)))
                    drawPath(hood, p.trim, style = Stroke(2f))
                }
                EquipSet.CELESTIAL_PRISM -> {
                    // Radiant Seraph Halo Crown
                    drawCircle(p.trim, w * 0.28f, Offset(cx, h * 0.28f), style = Stroke(2.4f))
                }
                null -> Unit
            }

            val helm = Path().apply {
                moveTo(cx - w * 0.26f, h * 0.76f)
                quadraticTo(cx - w * 0.30f, h * 0.28f, cx, h * 0.18f)
                quadraticTo(cx + w * 0.30f, h * 0.28f, cx + w * 0.26f, h * 0.76f)
                lineTo(cx, h * 0.86f)
                close()
            }
            drawPath(helm, metalBrush)
            drawPath(helm, p.trim, style = Stroke(2.2f, join = StrokeJoin.Round))
            // Specular metal ridge
            drawLine(Color.White.copy(alpha = 0.55f), Offset(cx - w * 0.10f, h * 0.24f), Offset(cx - w * 0.16f, h * 0.62f), strokeWidth = 2f)
            drawLine(p.trim, Offset(cx, h * 0.16f), Offset(cx, h * 0.52f), strokeWidth = 2.6f)

            if (set == EquipSet.MACHINE_OVERDRIVE) {
                // Single large glowing emerald bionic optic + respirator tubes
                drawCircle(p.trim, w * 0.11f, Offset(cx + w * 0.08f, h * 0.48f))
                drawCircle(p.glow, w * 0.07f, Offset(cx + w * 0.08f, h * 0.48f))
                drawCircle(Color.White, w * 0.025f, Offset(cx + w * 0.09f, h * 0.46f))
                drawLine(p.glow.copy(alpha = 0.8f), Offset(cx - w * 0.22f, h * 0.70f), Offset(cx - w * 0.08f, h * 0.62f), strokeWidth = 3f)
                drawLine(p.glow.copy(alpha = 0.8f), Offset(cx + w * 0.22f, h * 0.70f), Offset(cx + w * 0.08f, h * 0.62f), strokeWidth = 3f)
            } else {
                // Fierce glowing dual visor lenses
                drawLine(p.glow, Offset(cx - w * 0.18f, h * 0.48f), Offset(cx - w * 0.04f, h * 0.52f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                drawLine(p.glow, Offset(cx + w * 0.18f, h * 0.48f), Offset(cx + w * 0.04f, h * 0.52f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx - w * 0.14f, h * 0.49f), Offset(cx - w * 0.06f, h * 0.51f), strokeWidth = 1.6f)
                drawLine(Color.White, Offset(cx + w * 0.14f, h * 0.49f), Offset(cx + w * 0.06f, h * 0.51f), strokeWidth = 1.6f)
            }
            // Respirator grille
            for (g in -1..1) {
                drawLine(p.trim.copy(alpha = 0.8f), Offset(cx + g * w * 0.06f, h * 0.66f), Offset(cx + g * w * 0.06f, h * 0.77f), strokeWidth = 1.8f)
            }
        }

        EquipSlot.CHEST -> {
            val plate = Path().apply {
                moveTo(cx - w * 0.36f, h * 0.22f)
                lineTo(cx - w * 0.16f, h * 0.14f)
                lineTo(cx, h * 0.24f)
                lineTo(cx + w * 0.16f, h * 0.14f)
                lineTo(cx + w * 0.36f, h * 0.22f)
                lineTo(cx + w * 0.28f, h * 0.78f)
                lineTo(cx, h * 0.88f)
                lineTo(cx - w * 0.28f, h * 0.78f)
                close()
            }
            drawPath(plate, metalBrush)
            drawPath(plate, p.trim, style = Stroke(2.4f, join = StrokeJoin.Round))

            // Shoulder pauldron caps
            for (d in listOf(-1f, 1f)) {
                drawArc(
                    color = p.trim,
                    startAngle = if (d < 0) 140f else -40f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + d * w * 0.26f - w * 0.14f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.28f),
                    style = Stroke(3.2f)
                )
            }

            // Center Chest Emblem by Set
            when (set) {
                EquipSet.IRON_SANCTUARY -> {
                    // Gold Aquila wings across chest
                    for (d in listOf(-1f, 1f)) {
                        drawLine(p.trim, Offset(cx, h * 0.44f), Offset(cx + d * w * 0.26f, h * 0.34f), strokeWidth = 3.2f)
                        drawLine(p.trim, Offset(cx, h * 0.50f), Offset(cx + d * w * 0.22f, h * 0.44f), strokeWidth = 2.6f)
                    }
                    drawCircle(p.glow, w * 0.06f, Offset(cx, h * 0.46f))
                }
                EquipSet.BLOOD_CARNAGE -> {
                    // Crossed chains + molten core + spikes
                    drawLine(p.trim, Offset(cx - w * 0.24f, h * 0.32f), Offset(cx + w * 0.24f, h * 0.68f), strokeWidth = 3f)
                    drawLine(p.trim, Offset(cx + w * 0.24f, h * 0.32f), Offset(cx - w * 0.24f, h * 0.68f), strokeWidth = 3f)
                    drawCircle(p.glow.copy(alpha = pulse), w * 0.09f, Offset(cx, h * 0.50f))
                }
                EquipSet.MACHINE_OVERDRIVE -> {
                    // Brass cogwheel chest reactor + emerald tubes
                    drawCogwheelRing(cx, h * 0.48f, w * 0.15f, 8, p.trim)
                    drawCircle(p.glow, w * 0.08f, Offset(cx, h * 0.48f))
                    drawLine(p.glow, Offset(cx - w * 0.26f, h * 0.66f), Offset(cx - w * 0.12f, h * 0.54f), strokeWidth = 2.6f)
                    drawLine(p.glow, Offset(cx + w * 0.26f, h * 0.66f), Offset(cx + w * 0.12f, h * 0.54f), strokeWidth = 2.6f)
                }
                EquipSet.CELESTIAL_PRISM -> {
                    // Diamond prismatic crystal core + radiant wings
                    val gem = Path().apply {
                        moveTo(cx, h * 0.32f)
                        lineTo(cx + w * 0.12f, h * 0.48f)
                        lineTo(cx, h * 0.64f)
                        lineTo(cx - w * 0.12f, h * 0.48f)
                        close()
                    }
                    drawPath(gem, coreBrush)
                    drawPath(gem, Color.White, style = Stroke(1.8f))
                }
                null -> {
                    // Industrial bolted rivets
                    drawCircle(p.glow, w * 0.06f, Offset(cx, h * 0.46f))
                    drawCircle(p.trim, 2.5f, Offset(cx - w * 0.22f, h * 0.30f))
                    drawCircle(p.trim, 2.5f, Offset(cx + w * 0.22f, h * 0.30f))
                }
            }
        }

        EquipSlot.HANDS -> {
            val gauntlet = Path().apply {
                moveTo(cx - w * 0.20f, h * 0.86f)
                lineTo(cx - w * 0.28f, h * 0.46f)
                lineTo(cx - w * 0.20f, h * 0.18f)
                lineTo(cx + w * 0.20f, h * 0.20f)
                lineTo(cx + w * 0.28f, h * 0.46f)
                lineTo(cx + w * 0.20f, h * 0.86f)
                close()
            }
            drawPath(gauntlet, metalBrush)
            drawPath(gauntlet, p.trim, style = Stroke(2.2f))
            // Knuckle claws / arc coils
            if (set == EquipSet.BLOOD_CARNAGE || set == EquipSet.MACHINE_OVERDRIVE) {
                for (k in -1..1) {
                    val bx = cx + k * w * 0.13f
                    drawLine(
                        color = if (set == EquipSet.BLOOD_CARNAGE) p.trim else p.glow,
                        start = Offset(bx, h * 0.24f),
                        end = Offset(bx + k * w * 0.04f, h * 0.07f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                for (k in -1..1) {
                    drawCircle(p.glow, w * 0.048f, Offset(cx + k * w * 0.11f, h * 0.34f))
                }
            }
            // Wrist cuff band + energy conduit
            drawRect(p.trim, Offset(cx - w * 0.22f, h * 0.62f), Size(w * 0.44f, h * 0.08f))
            drawCircle(p.glow, w * 0.055f, Offset(cx, h * 0.66f))
        }

        EquipSlot.LEGS -> {
            for (side in listOf(-1f, 1f)) {
                val gx = cx + side * w * 0.18f
                val boot = Path().apply {
                    moveTo(gx - w * 0.11f, h * 0.16f)
                    lineTo(gx + w * 0.11f, h * 0.16f)
                    lineTo(gx + w * 0.13f, h * 0.72f)
                    lineTo(gx + side * w * 0.20f, h * 0.85f)
                    lineTo(gx - side * w * 0.11f, h * 0.85f)
                    close()
                }
                drawPath(boot, metalBrush)
                drawPath(boot, p.trim, style = Stroke(2f))
                // Knee guard + thruster glow
                drawCircle(p.trim, w * 0.065f, Offset(gx, h * 0.42f))
                drawCircle(p.glow, w * 0.036f, Offset(gx, h * 0.42f))
                // Sole magnetic hover line
                drawLine(p.glow, Offset(gx - w * 0.09f, h * 0.88f), Offset(gx + w * 0.09f, h * 0.88f), strokeWidth = 2.6f)
            }
        }

        EquipSlot.CLOAK -> {
            val cape = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.18f)
                quadraticTo(cx, h * 0.10f, cx + w * 0.24f, h * 0.18f)
                lineTo(cx + w * 0.38f, h * 0.86f)
                if (set == EquipSet.BLOOD_CARNAGE) {
                    // Tattered battle-ripped hem
                    lineTo(cx + w * 0.20f, h * 0.74f)
                    lineTo(cx + w * 0.06f, h * 0.88f)
                    lineTo(cx - w * 0.08f, h * 0.74f)
                    lineTo(cx - w * 0.22f, h * 0.86f)
                } else {
                    quadraticTo(cx, h * 0.76f, cx - w * 0.38f, h * 0.86f)
                }
                close()
            }
            drawPath(cape, Brush.verticalGradient(listOf(p.metalLight, p.metalMid, p.metalDark)))
            drawPath(cape, p.trim, style = Stroke(2.2f))
            // Collar clasps + chain
            drawCircle(p.trim, w * 0.065f, Offset(cx - w * 0.18f, h * 0.24f))
            drawCircle(p.trim, w * 0.065f, Offset(cx + w * 0.18f, h * 0.24f))
            drawLine(p.glow, Offset(cx - w * 0.12f, h * 0.24f), Offset(cx + w * 0.12f, h * 0.24f), strokeWidth = 2.6f)
            // Center mantle emblem
            if (set == EquipSet.CELESTIAL_PRISM) {
                drawCircle(coreBrush, w * 0.10f, Offset(cx, h * 0.50f))
            } else {
                drawLine(p.trim.copy(alpha = 0.7f), Offset(cx, h * 0.34f), Offset(cx, h * 0.70f), strokeWidth = 2f)
            }
        }

        EquipSlot.WEAPON -> {
            when (set) {
                EquipSet.IRON_SANCTUARY -> {
                    // Imperial Cobalt-Gold Thunder Warhammer
                    drawLine(p.metalLight, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.68f, h * 0.34f), strokeWidth = 6f, cap = StrokeCap.Round)
                    val head = Path().apply {
                        moveTo(w * 0.48f, h * 0.16f)
                        lineTo(w * 0.84f, h * 0.52f)
                        lineTo(w * 0.68f, h * 0.68f)
                        lineTo(w * 0.32f, h * 0.32f)
                        close()
                    }
                    drawPath(head, metalBrush)
                    drawPath(head, p.trim, style = Stroke(2.5f))
                    drawCircle(p.glow, w * 0.08f, Offset(w * 0.58f, h * 0.42f))
                }
                EquipSet.BLOOD_CARNAGE -> {
                    // Serrated Molten Chain-Blade
                    val blade = Path().apply {
                        moveTo(w * 0.86f, h * 0.12f)
                        lineTo(w * 0.68f, h * 0.16f)
                        lineTo(w * 0.24f, h * 0.60f)
                        lineTo(w * 0.40f, h * 0.76f)
                        lineTo(w * 0.84f, h * 0.32f)
                        close()
                    }
                    drawPath(blade, Brush.linearGradient(listOf(p.glow, p.trim, p.metalDark)))
                    drawPath(blade, p.trim, style = Stroke(2f))
                    // Saw teeth along upper edge
                    for (t in 0..4) {
                        val frac = 0.25f + t * 0.13f
                        val tx = w * (0.24f + frac * 0.56f)
                        val ty = h * (0.76f - frac * 0.56f)
                        drawCircle(Color(0xFFFFD166), 3.2f, Offset(tx, ty))
                    }
                    drawLine(p.trim, Offset(w * 0.16f, h * 0.54f), Offset(w * 0.46f, h * 0.84f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(p.metalLight, Offset(w * 0.14f, h * 0.86f), Offset(w * 0.32f, h * 0.68f), strokeWidth = 5f)
                }
                EquipSet.MACHINE_OVERDRIVE -> {
                    // Cog-Halberd Plasma Lance
                    drawLine(p.trim, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.74f, h * 0.26f), strokeWidth = 4.8f, cap = StrokeCap.Round)
                    drawCogwheelRing(w * 0.66f, h * 0.34f, w * 0.16f, 8, p.trim)
                    val axe = Path().apply {
                        moveTo(w * 0.56f, h * 0.14f)
                        quadraticTo(w * 0.88f, h * 0.14f, w * 0.86f, h * 0.44f)
                        lineTo(w * 0.68f, h * 0.34f)
                        close()
                    }
                    drawPath(axe, Brush.linearGradient(listOf(p.glow, p.metalLight)))
                    drawPath(axe, Color.White, style = Stroke(1.6f))
                }
                else -> {
                    // Sacred Radiant / Prismatic Greatsword
                    val blade = Path().apply {
                        moveTo(w * 0.86f, h * 0.12f)
                        lineTo(w * 0.68f, h * 0.18f)
                        lineTo(w * 0.26f, h * 0.60f)
                        lineTo(w * 0.40f, h * 0.74f)
                        lineTo(w * 0.82f, h * 0.32f)
                        close()
                    }
                    drawPath(blade, if (set == EquipSet.CELESTIAL_PRISM) coreBrush else Brush.linearGradient(listOf(Color.White, p.trim, p.metalMid)))
                    drawPath(blade, Color.White.copy(alpha = 0.85f), style = Stroke(1.8f))
                    // Winged crossguard
                    drawLine(p.trim, Offset(w * 0.16f, h * 0.54f), Offset(w * 0.46f, h * 0.84f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                    drawLine(p.metalLight, Offset(w * 0.15f, h * 0.85f), Offset(w * 0.32f, h * 0.68f), strokeWidth = 5f)
                    drawCircle(p.glow, w * 0.065f, Offset(w * 0.31f, h * 0.69f))
                }
            }
        }

        EquipSlot.ARMOR -> {
            // Void Force-Field Hexagonal Aegis Shield
            val aegis = Path().apply {
                moveTo(cx, h * 0.10f)
                lineTo(cx + w * 0.35f, h * 0.26f)
                lineTo(cx + w * 0.31f, h * 0.66f)
                lineTo(cx, h * 0.90f)
                lineTo(cx - w * 0.31f, h * 0.66f)
                lineTo(cx - w * 0.35f, h * 0.26f)
                close()
            }
            drawPath(aegis, metalBrush)
            drawPath(aegis, p.trim, style = Stroke(2.8f, join = StrokeJoin.Round))
            // Inner force ring
            drawCircle(
                brush = coreBrush,
                radius = w * 0.17f,
                center = Offset(cx, cy),
                alpha = 0.72f * pulse
            )
            drawCircle(Color.White.copy(alpha = 0.85f), w * 0.13f, Offset(cx, cy), style = Stroke(1.8f))
            if (set == EquipSet.MACHINE_OVERDRIVE) {
                drawCogwheelRing(cx, cy, w * 0.22f, 8, p.trim)
            }
        }

        EquipSlot.BANNER -> {
            // Chapter War Standard Banner with Set-Specific Finial & Sigil
            drawLine(p.trim, Offset(cx - w * 0.28f, h * 0.15f), Offset(cx + w * 0.28f, h * 0.15f), strokeWidth = 4.2f, cap = StrokeCap.Round)
            drawLine(p.trim, Offset(cx, h * 0.08f), Offset(cx, h * 0.92f), strokeWidth = 3.2f)
            val cloth = Path().apply {
                moveTo(cx - w * 0.23f, h * 0.17f)
                lineTo(cx + w * 0.23f, h * 0.17f)
                lineTo(cx + w * 0.23f, h * 0.80f)
                lineTo(cx, h * 0.67f)
                lineTo(cx - w * 0.23f, h * 0.80f)
                close()
            }
            drawPath(cloth, Brush.verticalGradient(listOf(p.metalLight, p.metalMid, p.metalDark)))
            drawPath(cloth, p.trim, style = Stroke(2.2f))

            // Banner centerpiece sigil
            when (set) {
                EquipSet.IRON_SANCTUARY -> {
                    drawAquilaWingBackdrop(cx, h * 0.44f, w * 0.56f, h * 0.56f, p.trim)
                    drawCircle(p.glow, w * 0.06f, Offset(cx, h * 0.44f))
                }
                EquipSet.BLOOD_CARNAGE -> {
                    // Burning crimson skull diamond
                    drawCircle(p.glow, w * 0.11f, Offset(cx, h * 0.42f))
                    drawCircle(ObsidianHull, w * 0.025f, Offset(cx - w * 0.04f, h * 0.41f))
                    drawCircle(ObsidianHull, w * 0.025f, Offset(cx + w * 0.04f, h * 0.41f))
                }
                EquipSet.MACHINE_OVERDRIVE -> {
                    drawCogwheelRing(cx, h * 0.44f, w * 0.14f, 8, p.trim)
                    drawCircle(p.glow, w * 0.065f, Offset(cx, h * 0.44f))
                }
                else -> {
                    for (i in 0..7) {
                        val rad = i * PI / 4.0
                        drawLine(
                            p.glow,
                            Offset(cx, h * 0.44f),
                            Offset(cx + (cos(rad) * w * 0.14f).toFloat(), h * 0.44f + (sin(rad) * w * 0.14f).toFloat()),
                            strokeWidth = 2.2f
                        )
                    }
                    drawCircle(p.trim, w * 0.055f, Offset(cx, h * 0.44f))
                }
            }
        }
    }
}
