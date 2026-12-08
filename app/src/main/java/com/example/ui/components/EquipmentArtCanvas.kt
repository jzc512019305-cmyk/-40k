package com.example.ui.components

import android.graphics.Color as AndroidColor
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.SteelPlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-precision Equipment Artwork renderer for all 8 slots x 7 rarities x 4 thematic sets.
 * Features rotating rainbow prism border & sparkling stars for PRISMATIC,
 * and pulsing red-gold aura for RED.
 */
@Composable
fun EquipmentArtCanvas(
    slot: EquipSlot,
    rarity: EquipRarity?,
    set: EquipSet?,
    modifier: Modifier = Modifier
) {
    val isPrismatic = rarity == EquipRarity.PRISMATIC
    val isRed = rarity == EquipRarity.RED

    val infiniteTransition = rememberInfiniteTransition(label = "equip_fx")
    val animAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "prism_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "red_pulse"
    )

    val rarityColor = rarity?.color ?: Color(0xFF475569)
    val setAccent = set?.let {
        try { Color(AndroidColor.parseColor(it.accentHex)) } catch (_: Exception) { it.themeColor }
    } ?: rarityColor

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
        isPrismatic -> Brush.sweepGradient(rainbowColors)
        isRed -> Brush.linearGradient(
            listOf(
                Color(0xFFEF4444).copy(alpha = pulse),
                BrassBright.copy(alpha = pulse),
                Color(0xFFDC2626).copy(alpha = pulse)
            )
        )
        else -> Brush.linearGradient(listOf(rarityColor, rarityColor.copy(alpha = 0.65f)))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianHull)
            .border(
                width = when {
                    isPrismatic -> 2.5.dp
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

            // Background Rarity Glow
            if (isPrismatic) {
                rotate(animAngle, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(rainbowColors.map { it.copy(alpha = 0.28f) }),
                        radius = size.maxDimension * 0.68f,
                        center = Offset(cx, cy)
                    )
                }
            } else {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rarityColor.copy(alpha = if (isRed) 0.34f * pulse else if (rarity != null) 0.26f else 0.10f),
                            ObsidianHull
                        ),
                        center = Offset(cx, cy),
                        radius = size.maxDimension * 0.72f
                    )
                )
            }

            val metalPrimary = if (rarity == null) Color(0xFF3A4252) else when (set) {
                EquipSet.IRON_SANCTUARY -> Color(0xFF324C6E)
                EquipSet.BLOOD_CARNAGE -> Color(0xFF7D1924)
                EquipSet.MACHINE_OVERDRIVE -> Color(0xFF1F4736)
                EquipSet.CELESTIAL_PRISM -> Color(0xFF4C1D95)
                null -> SteelPlate
            }
            val trimColor = if (rarity == null) Color(0xFF64748B) else when {
                isPrismatic -> Color(0xFFFFF0A6)
                isRed -> BrassBright
                else -> rarityColor
            }
            val glowColor = if (rarity == null) Color(0xFF475569) else setAccent

            drawSlotVectorArt(slot, cx, cy, w, h, metalPrimary, trimColor, glowColor)

            // Prismatic 4-point star sparkles
            if (isPrismatic) {
                val starOffsets = listOf(
                    Offset(w * 0.18f, h * 0.20f),
                    Offset(w * 0.82f, h * 0.24f),
                    Offset(w * 0.78f, h * 0.82f)
                )
                starOffsets.forEachIndexed { idx, pt ->
                    val phase = ((animAngle + idx * 110f) % 360f) * PI.toFloat() / 180f
                    val r = (w * 0.08f) * (0.65f + 0.35f * sin(phase))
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

private fun DrawScope.drawSlotVectorArt(
    slot: EquipSlot,
    cx: Float, cy: Float, w: Float, h: Float,
    metal: Color, trim: Color, glow: Color
) {
    when (slot) {
        EquipSlot.HEAD -> {
            // Pointed Gothic Crown Helmet
            val helm = Path().apply {
                moveTo(cx - w * 0.28f, h * 0.74f)
                quadraticTo(cx - w * 0.32f, h * 0.26f, cx, h * 0.16f)
                quadraticTo(cx + w * 0.32f, h * 0.26f, cx + w * 0.28f, h * 0.74f)
                lineTo(cx, h * 0.84f)
                close()
            }
            drawPath(helm, brush = Brush.verticalGradient(listOf(metal, ObsidianHull)))
            drawPath(helm, color = trim, style = Stroke(2.2f))
            // Crest spine
            drawLine(trim, Offset(cx, h * 0.12f), Offset(cx, h * 0.50f), strokeWidth = 3f)
            // Glowing visor slit
            drawLine(glow, Offset(cx - w * 0.18f, h * 0.48f), Offset(cx - w * 0.04f, h * 0.52f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(glow, Offset(cx + w * 0.18f, h * 0.48f), Offset(cx + w * 0.04f, h * 0.52f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        EquipSlot.CHEST -> {
            // Heavy Ceramite Breastplate
            val plate = Path().apply {
                moveTo(cx - w * 0.34f, h * 0.22f)
                lineTo(cx - w * 0.14f, h * 0.16f)
                lineTo(cx, h * 0.24f)
                lineTo(cx + w * 0.14f, h * 0.16f)
                lineTo(cx + w * 0.34f, h * 0.22f)
                lineTo(cx + w * 0.26f, h * 0.78f)
                lineTo(cx, h * 0.88f)
                lineTo(cx - w * 0.26f, h * 0.78f)
                close()
            }
            drawPath(plate, brush = Brush.verticalGradient(listOf(metal, ObsidianHull)))
            drawPath(plate, color = trim, style = Stroke(2.2f))
            drawCircle(glow.copy(alpha = 0.4f), radius = w * 0.13f, center = Offset(cx, h * 0.48f))
            drawCircle(glow, radius = w * 0.07f, center = Offset(cx, h * 0.48f))
            drawLine(trim, Offset(cx - w * 0.24f, h * 0.42f), Offset(cx - w * 0.10f, h * 0.48f), strokeWidth = 2.2f)
            drawLine(trim, Offset(cx + w * 0.24f, h * 0.42f), Offset(cx + w * 0.10f, h * 0.48f), strokeWidth = 2.2f)
        }
        EquipSlot.HANDS -> {
            // Powered Armored Gauntlet
            val gauntlet = Path().apply {
                moveTo(cx - w * 0.20f, h * 0.84f)
                lineTo(cx - w * 0.26f, h * 0.44f)
                lineTo(cx - w * 0.18f, h * 0.18f)
                lineTo(cx + w * 0.20f, h * 0.20f)
                lineTo(cx + w * 0.28f, h * 0.46f)
                lineTo(cx + w * 0.20f, h * 0.84f)
                close()
            }
            drawPath(gauntlet, brush = Brush.verticalGradient(listOf(metal, ObsidianHull)))
            drawPath(gauntlet, color = trim, style = Stroke(2.2f))
            // Knuckle power coils
            for (k in -1..1) {
                drawCircle(glow, radius = w * 0.045f, center = Offset(cx + k * w * 0.11f, h * 0.34f))
            }
            drawLine(trim, Offset(cx - w * 0.20f, h * 0.64f), Offset(cx + w * 0.20f, h * 0.64f), strokeWidth = 2.5f)
        }
        EquipSlot.LEGS -> {
            // Mag-Lev Armored Greaves (pair)
            for (side in listOf(-1f, 1f)) {
                val gx = cx + side * w * 0.17f
                val boot = Path().apply {
                    moveTo(gx - w * 0.10f, h * 0.18f)
                    lineTo(gx + w * 0.10f, h * 0.18f)
                    lineTo(gx + w * 0.12f, h * 0.72f)
                    lineTo(gx + side * w * 0.18f, h * 0.84f)
                    lineTo(gx - side * w * 0.10f, h * 0.84f)
                    close()
                }
                drawPath(boot, brush = Brush.verticalGradient(listOf(metal, ObsidianHull)))
                drawPath(boot, color = trim, style = Stroke(2f))
                drawCircle(glow, radius = w * 0.036f, center = Offset(gx, h * 0.44f))
            }
        }
        EquipSlot.CLOAK -> {
            // Flowing Gothic Astral Mantle
            val cape = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.20f)
                quadraticTo(cx, h * 0.12f, cx + w * 0.22f, h * 0.20f)
                lineTo(cx + w * 0.36f, h * 0.86f)
                quadraticTo(cx, h * 0.76f, cx - w * 0.36f, h * 0.86f)
                close()
            }
            drawPath(cape, brush = Brush.verticalGradient(listOf(metal, glow.copy(alpha = 0.35f), ObsidianHull)))
            drawPath(cape, color = trim, style = Stroke(2.2f))
            // Twin gold clasps at collar
            drawCircle(trim, radius = w * 0.055f, center = Offset(cx - w * 0.16f, h * 0.24f))
            drawCircle(trim, radius = w * 0.055f, center = Offset(cx + w * 0.16f, h * 0.24f))
            drawLine(glow, Offset(cx - w * 0.11f, h * 0.24f), Offset(cx + w * 0.11f, h * 0.24f), strokeWidth = 2.4f)
        }
        EquipSlot.WEAPON -> {
            // Sacred Diagonal Greatsword / Relic Blade
            val blade = Path().apply {
                moveTo(w * 0.84f, h * 0.14f)
                lineTo(w * 0.70f, h * 0.18f)
                lineTo(w * 0.26f, h * 0.62f)
                lineTo(w * 0.38f, h * 0.74f)
                lineTo(w * 0.82f, h * 0.30f)
                close()
            }
            drawPath(blade, brush = Brush.linearGradient(listOf(Color.White, trim, metal)))
            drawPath(blade, color = glow, style = Stroke(2f))
            // Crossguard & hilt
            drawLine(trim, Offset(w * 0.18f, h * 0.56f), Offset(w * 0.44f, h * 0.82f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(metal, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.32f, h * 0.68f), strokeWidth = 5f)
            drawCircle(glow, radius = w * 0.055f, center = Offset(w * 0.15f, h * 0.85f))
        }
        EquipSlot.ARMOR -> {
            // Void Force-Field Hexagonal Aegis Shield
            val aegis = Path().apply {
                moveTo(cx, h * 0.12f)
                lineTo(cx + w * 0.34f, h * 0.28f)
                lineTo(cx + w * 0.30f, h * 0.66f)
                lineTo(cx, h * 0.88f)
                lineTo(cx - w * 0.30f, h * 0.66f)
                lineTo(cx - w * 0.34f, h * 0.28f)
                close()
            }
            drawPath(aegis, brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.55f), metal, ObsidianHull), Offset(cx, cy), w * 0.45f))
            drawPath(aegis, color = trim, style = Stroke(2.4f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.11f, center = Offset(cx, cy), style = Stroke(2f))
            drawCircle(glow, radius = w * 0.06f, center = Offset(cx, cy))
        }
        EquipSlot.BANNER -> {
            // Chapter War Standard Banner
            drawLine(trim, Offset(cx - w * 0.26f, h * 0.14f), Offset(cx + w * 0.26f, h * 0.14f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(trim, Offset(cx, h * 0.10f), Offset(cx, h * 0.90f), strokeWidth = 3f)
            val cloth = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.16f)
                lineTo(cx + w * 0.22f, h * 0.16f)
                lineTo(cx + w * 0.22f, h * 0.78f)
                lineTo(cx, h * 0.66f)
                lineTo(cx - w * 0.22f, h * 0.78f)
                close()
            }
            drawPath(cloth, brush = Brush.verticalGradient(listOf(metal, ObsidianHull)))
            drawPath(cloth, color = trim, style = Stroke(2f))
            // Starburst sigil on banner
            for (i in 0..7) {
                val rad = i * PI / 4.0
                drawLine(
                    glow,
                    Offset(cx, h * 0.42f),
                    Offset(cx + (cos(rad) * w * 0.13f).toFloat(), h * 0.42f + (sin(rad) * w * 0.13f).toFloat()),
                    strokeWidth = 2f
                )
            }
            drawCircle(trim, radius = w * 0.05f, center = Offset(cx, h * 0.42f))
        }
    }
}
