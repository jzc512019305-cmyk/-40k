package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.game.model.HeroHeadgear
import com.example.game.model.HeroPortraitWeapon
import com.example.game.model.HeroRarity
import com.example.game.model.HeroSilhouette
import com.example.game.model.HeroTemplate
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.SteelPlate
import kotlin.math.cos
import kotlin.math.sin

private fun parseHexSafe(hex: String, fallback: Color = BrassGold): Color =
    try { Color(AndroidColor.parseColor(hex)) } catch (_: Exception) { fallback }

/**
 * Unified Hero Portrait Renderer used across Detail Stage, Roster Cards, Gacha 10-Pull, and Cut-in Banners.
 * Priority: Custom local URI/JSON override > Generated Drawable > Multi-Layer Parametric Gothic Vector Artwork.
 */
@Composable
fun HeroPortraitThumb(
    template: HeroTemplate,
    customPortraitUri: String?,
    haloAngle: Float = 0f,
    shimmerPhase: Float = 0f,
    modifier: Modifier = Modifier
) {
    when {
        !customPortraitUri.isNullOrBlank() -> {
            AsyncImage(
                model = customPortraitUri,
                contentDescription = "${template.name} 自定义立绘",
                contentScale = ContentScale.Crop,
                modifier = modifier.fillMaxSize()
            )
        }
        template.portraitDrawableRes != null -> {
            Image(
                painter = painterResource(id = template.portraitDrawableRes),
                contentDescription = "${template.name} 立绘",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = modifier.fillMaxSize()
            )
        }
        else -> {
            HeroPortraitArtwork(
                template = template,
                haloAngle = haloAngle,
                shimmerPhase = shimmerPhase,
                modifier = modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Parametric Multi-Layer Dark Gothic Half-Body Portrait Engine for all 30 Heroes.
 * Layers:
 * 1. Dark Gothic Cathedral Arch + Stained Glass Backdrop
 * 2. Rotating Rarity Aura Halo + Flowing Particles (Green/Blue/Purple/Gold/Red)
 * 3. Back Layer (Primarch Wings / Mechadendrite Tentacles / Sniper Cloak / Flowing Vestments)
 * 4. Torso + Layered Pauldrons + Metallic Specular Highlights & Drop Shadows
 * 5. Face / Headgear (Full Helmet, Hood, Bionic Eye, Silver Hair & Halo, Crown, Gas Mask, Officer Cap)
 * 6. Foreground Iconic Weapon (11 bespoke silhouettes tilted by poseAngle)
 */
@Composable
fun HeroPortraitArtwork(
    template: HeroTemplate,
    haloAngle: Float = 0f,
    shimmerPhase: Float = 0f,
    modifier: Modifier = Modifier
) {
    val vis = template.visual
    val primary = parseHexSafe(vis.primaryColor, SteelPlate)
    val secondary = parseHexSafe(vis.secondaryColor, ObsidianHull)
    val glow = parseHexSafe(vis.glowColor, BrassBright)
    val rarityColor = template.rarity.color
    val trim = when (template.rarity) {
        HeroRarity.RED -> Color(0xFFFFE082)
        HeroRarity.GOLD -> BrassBright
        HeroRarity.PURPLE -> Color(0xFFD8B4FE)
        HeroRarity.BLUE -> Color(0xFF93C5FD)
        HeroRarity.GREEN -> Color(0xFFA7F3D0)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // 1. Cathedral Backdrop + Rarity Atmospheric Gradient
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    rarityColor.copy(alpha = 0.34f),
                    secondary.copy(alpha = 0.88f),
                    ObsidianHull
                ),
                center = Offset(cx, h * 0.34f),
                radius = w * 0.95f
            )
        )

        // Pointed Gothic Window Arch + Tracery
        val outerArch = Path().apply {
            moveTo(w * 0.10f, h * 0.98f)
            lineTo(w * 0.10f, h * 0.34f)
            quadraticTo(w * 0.10f, h * 0.06f, cx, h * 0.02f)
            quadraticTo(w * 0.90f, h * 0.06f, w * 0.90f, h * 0.34f)
            lineTo(w * 0.90f, h * 0.98f)
            close()
        }
        drawPath(outerArch, color = ObsidianHull.copy(alpha = 0.48f))
        drawPath(outerArch, color = trim.copy(alpha = 0.55f), style = Stroke(width = (w * 0.012f).coerceAtLeast(1.8f)))

        // Inner Gothic Lancet Lines
        drawLine(trim.copy(alpha = 0.22f), Offset(w * 0.26f, h * 0.16f), Offset(w * 0.26f, h * 0.92f), strokeWidth = 1.5f)
        drawLine(trim.copy(alpha = 0.22f), Offset(w * 0.74f, h * 0.16f), Offset(w * 0.74f, h * 0.92f), strokeWidth = 1.5f)

        // 2. Rotating Rarity Halo & Flowing Shimmer Particles
        val haloCenter = Offset(cx, h * 0.31f)
        rotate(haloAngle * 0.55f, pivot = haloCenter) {
            val rays = when (template.rarity) {
                HeroRarity.RED -> 18
                HeroRarity.GOLD -> 14
                HeroRarity.PURPLE -> 12
                else -> 8
            }
            for (i in 0 until rays) {
                val rad = Math.toRadians(i * (360.0 / rays))
                val rIn = w * 0.14f
                val rOut = if (i % 2 == 0) w * 0.36f else w * 0.24f
                drawLine(
                    color = rarityColor.copy(alpha = if (i % 2 == 0) 0.58f else 0.24f),
                    start = Offset(haloCenter.x + (cos(rad) * rIn).toFloat(), haloCenter.y + (sin(rad) * rIn).toFloat()),
                    end = Offset(haloCenter.x + (cos(rad) * rOut).toFloat(), haloCenter.y + (sin(rad) * rOut).toFloat()),
                    strokeWidth = if (template.rarity.ordinal >= HeroRarity.GOLD.ordinal) 4.2f else 2.5f
                )
            }
            drawCircle(
                color = trim.copy(alpha = 0.65f),
                radius = w * 0.22f,
                center = haloCenter,
                style = Stroke(width = 2.4f)
            )
        }

        // Flowing particles keyed to shimmerPhase
        val particleCount = if (template.rarity.ordinal >= HeroRarity.GOLD.ordinal) 14 else 8
        for (i in 0 until particleCount) {
            val prog = (shimmerPhase + i * 0.19f) % 1f
            val px = w * ((0.12f + i * 0.087f) % 0.86f) + sin(prog * 6.28f + i) * w * 0.03f
            val py = h * (0.95f - prog * 0.88f)
            drawCircle(
                color = glow.copy(alpha = (1f - prog) * 0.68f),
                radius = (w * if (i % 3 == 0) 0.015f else 0.008f).coerceAtLeast(1.5f),
                center = Offset(px, py)
            )
        }

        // Character Upper Body Group subtly tilted by poseAngle
        rotate(degrees = vis.poseAngle * 0.45f, pivot = Offset(cx, h * 0.66f)) {
            // 3. Silhouette Back Layer
            drawSilhouetteBack(vis.silhouette, cx, w, h, primary, secondary, trim, glow)

            // 4. Torso + Pauldrons + Specular Highlights + Ambient Shadow
            drawTorsoAndPauldrons(vis.silhouette, cx, w, h, primary, secondary, trim, glow)

            // 5. Head + Headgear Layer
            drawHeadAndHeadgear(vis.headgear, cx, w, h, primary, secondary, trim, glow)

            // 6. Foreground Weapon Layer
            drawHeroWeaponForeground(vis.weapon, cx, w, h, primary, trim, glow, vis.poseAngle)
        }

        // Dark Bottom Vignette for readability
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Transparent, ObsidianHull.copy(alpha = 0.72f))
            )
        )
    }
}

private fun DrawScope.drawSilhouetteBack(
    silhouette: HeroSilhouette,
    cx: Float, w: Float, h: Float,
    primary: Color, secondary: Color, trim: Color, glow: Color
) {
    when (silhouette) {
        HeroSilhouette.PRIMARCH_WINGS -> {
            for (side in listOf(-1f, 1f)) {
                for (feather in 0..3) {
                    val fScale = 1f - feather * 0.14f
                    val wing = Path().apply {
                        moveTo(cx + side * w * 0.12f, h * (0.46f + feather * 0.05f))
                        quadraticTo(
                            cx + side * w * (0.48f * fScale),
                            h * (0.14f + feather * 0.09f),
                            cx + side * w * (0.45f * fScale),
                            h * (0.50f + feather * 0.08f)
                        )
                        quadraticTo(
                            cx + side * w * (0.30f * fScale),
                            h * (0.68f + feather * 0.05f),
                            cx + side * w * 0.12f,
                            h * (0.64f + feather * 0.04f)
                        )
                        close()
                    }
                    drawPath(
                        wing,
                        brush = Brush.linearGradient(
                            colors = listOf(trim, glow.copy(alpha = 0.65f), secondary),
                            start = Offset(cx, h * 0.25f),
                            end = Offset(cx + side * w * 0.45f, h * 0.70f)
                        )
                    )
                    drawPath(wing, color = Color.White.copy(alpha = 0.5f), style = Stroke(1.6f))
                }
            }
        }
        HeroSilhouette.MECH_TENTACLES -> {
            for (side in listOf(-1f, 1f)) {
                val arm1 = Path().apply {
                    moveTo(cx + side * w * 0.16f, h * 0.56f)
                    cubicTo(
                        cx + side * w * 0.44f, h * 0.46f,
                        cx + side * w * 0.42f, h * 0.20f,
                        cx + side * w * 0.28f, h * 0.16f
                    )
                }
                drawPath(arm1, color = Color(0xFF475569), style = Stroke(width = (w * 0.036f).coerceAtLeast(3.5f), cap = StrokeCap.Round))
                drawPath(arm1, color = trim, style = Stroke(width = (w * 0.012f).coerceAtLeast(1.4f)))
                drawCircle(glow.copy(alpha = 0.35f), radius = w * 0.045f, center = Offset(cx + side * w * 0.28f, h * 0.16f))
                drawCircle(glow, radius = w * 0.022f, center = Offset(cx + side * w * 0.28f, h * 0.16f))

                val arm2 = Path().apply {
                    moveTo(cx + side * w * 0.18f, h * 0.66f)
                    quadraticTo(cx + side * w * 0.46f, h * 0.64f, cx + side * w * 0.40f, h * 0.36f)
                }
                drawPath(arm2, color = Color(0xFF334155), style = Stroke(width = (w * 0.026f).coerceAtLeast(2.5f), cap = StrokeCap.Round))
                drawCircle(trim, radius = w * 0.02f, center = Offset(cx + side * w * 0.40f, h * 0.36f))
            }
        }
        HeroSilhouette.SNIPER_CLOAK -> {
            val cloak = Path().apply {
                moveTo(cx - w * 0.42f, h * 0.98f)
                quadraticTo(cx - w * 0.34f, h * 0.52f, cx - w * 0.20f, h * 0.38f)
                lineTo(cx + w * 0.20f, h * 0.38f)
                quadraticTo(cx + w * 0.34f, h * 0.52f, cx + w * 0.44f, h * 0.98f)
                close()
            }
            drawPath(cloak, brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.9f), secondary, ObsidianHull)))
            drawPath(cloak, color = glow.copy(alpha = 0.45f), style = Stroke(2f))
        }
        HeroSilhouette.SISTER_ROBE -> {
            val mantle = Path().apply {
                moveTo(cx - w * 0.38f, h * 0.98f)
                lineTo(cx - w * 0.24f, h * 0.42f)
                lineTo(cx + w * 0.24f, h * 0.42f)
                lineTo(cx + w * 0.38f, h * 0.98f)
                close()
            }
            drawPath(mantle, brush = Brush.verticalGradient(listOf(primary, secondary)))
            // Gold liturgical stole stripes
            drawLine(trim, Offset(cx - w * 0.09f, h * 0.48f), Offset(cx - w * 0.12f, h * 0.96f), strokeWidth = (w * 0.024f).coerceAtLeast(2f))
            drawLine(trim, Offset(cx + w * 0.09f, h * 0.48f), Offset(cx + w * 0.12f, h * 0.96f), strokeWidth = (w * 0.024f).coerceAtLeast(2f))
        }
        HeroSilhouette.HEAVY_ARMOR -> {
            // Armored Power Pack Exhaust Vents behind shoulders
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - w * 0.28f, h * 0.30f),
                size = Size(w * 0.56f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawCircle(trim, radius = w * 0.055f, center = Offset(cx - w * 0.26f, h * 0.33f))
            drawCircle(glow.copy(alpha = 0.7f), radius = w * 0.025f, center = Offset(cx - w * 0.26f, h * 0.33f))
            drawCircle(trim, radius = w * 0.055f, center = Offset(cx + w * 0.26f, h * 0.33f))
            drawCircle(glow.copy(alpha = 0.7f), radius = w * 0.025f, center = Offset(cx + w * 0.26f, h * 0.33f))
        }
        HeroSilhouette.GUARD_INFANTRY -> {
            // Radio antenna & field pack
            drawLine(trim, Offset(cx - w * 0.20f, h * 0.44f), Offset(cx - w * 0.24f, h * 0.10f), strokeWidth = 2.5f)
            drawCircle(glow, radius = w * 0.015f, center = Offset(cx - w * 0.24f, h * 0.10f))
            val coat = Path().apply {
                moveTo(cx - w * 0.32f, h * 0.98f)
                lineTo(cx - w * 0.22f, h * 0.44f)
                lineTo(cx + w * 0.22f, h * 0.44f)
                lineTo(cx + w * 0.32f, h * 0.98f)
                close()
            }
            drawPath(coat, brush = Brush.verticalGradient(listOf(secondary, ObsidianHull)))
        }
    }
}

private fun DrawScope.drawTorsoAndPauldrons(
    silhouette: HeroSilhouette,
    cx: Float, w: Float, h: Float,
    primary: Color, secondary: Color, trim: Color, glow: Color
) {
    val isBulky = silhouette == HeroSilhouette.HEAVY_ARMOR || silhouette == HeroSilhouette.PRIMARCH_WINGS
    val pauldronW = if (isBulky) w * 0.24f else w * 0.16f
    val pauldronH = if (isBulky) h * 0.19f else h * 0.12f
    val shoulderSpan = if (isBulky) w * 0.33f else w * 0.25f

    // Left & Right Pauldrons with metallic gradient highlight
    for (side in listOf(-1f, 1f)) {
        val leftX = if (side < 0f) cx - shoulderSpan else cx + shoulderSpan - pauldronW
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), primary, secondary),
                start = Offset(leftX, h * 0.40f),
                end = Offset(leftX + pauldronW, h * 0.40f + pauldronH)
            ),
            topLeft = Offset(leftX, h * 0.42f),
            size = Size(pauldronW, pauldronH)
        )
        drawOval(
            color = trim,
            topLeft = Offset(leftX, h * 0.42f),
            size = Size(pauldronW, pauldronH),
            style = Stroke(width = (w * 0.014f).coerceAtLeast(1.8f))
        )
        // Specular metallic highlight arc
        drawArc(
            color = Color.White.copy(alpha = 0.42f),
            startAngle = 200f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = Offset(leftX + pauldronW * 0.14f, h * 0.435f),
            size = Size(pauldronW * 0.7f, pauldronH * 0.55f),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    }

    // Chest Armor / Cuirass
    val torsoW = if (isBulky) w * 0.21f else w * 0.16f
    val torso = Path().apply {
        moveTo(cx - torsoW, h * 0.44f)
        lineTo(cx + torsoW, h * 0.44f)
        lineTo(cx + torsoW * 0.72f, h * 0.90f)
        lineTo(cx - torsoW * 0.72f, h * 0.90f)
        close()
    }
    drawPath(
        torso,
        brush = Brush.linearGradient(
            colors = listOf(primary, secondary, ObsidianHull),
            start = Offset(cx - torsoW, h * 0.44f),
            end = Offset(cx + torsoW, h * 0.88f)
        )
    )
    drawPath(torso, color = trim.copy(alpha = 0.85f), style = Stroke(width = (w * 0.012f).coerceAtLeast(1.6f)))

    // Chest Aquila / Core Reactor Medallion
    val coreCenter = Offset(cx, h * 0.59f)
    drawCircle(ObsidianHull, radius = w * 0.068f, center = coreCenter)
    drawCircle(trim, radius = w * 0.068f, center = coreCenter, style = Stroke(width = 2.4f))
    drawCircle(glow.copy(alpha = 0.38f), radius = w * 0.052f, center = coreCenter)
    drawCircle(glow, radius = w * 0.028f, center = coreCenter)
    // Winged Aquila chevrons beside chest core
    drawLine(trim, Offset(cx - w * 0.14f, h * 0.55f), Offset(cx - w * 0.07f, h * 0.59f), strokeWidth = 2.5f)
    drawLine(trim, Offset(cx + w * 0.14f, h * 0.55f), Offset(cx + w * 0.07f, h * 0.59f), strokeWidth = 2.5f)

    // Crimson Wax Purity Seal hanging on chest
    drawCircle(Color(0xFF9E1B24), radius = w * 0.024f, center = Offset(cx - w * 0.10f, h * 0.70f))
    drawRect(Color(0xFFE6D5B8), Offset(cx - w * 0.115f, h * 0.72f), Size(w * 0.03f, h * 0.08f))
}

private fun DrawScope.drawHeadAndHeadgear(
    headgear: HeroHeadgear,
    cx: Float, w: Float, h: Float,
    primary: Color, secondary: Color, trim: Color, glow: Color
) {
    val headCenter = Offset(cx, h * 0.30f)
    val headR = w * 0.105f

    when (headgear) {
        HeroHeadgear.FULL_HELMET -> {
            val helm = Path().apply {
                moveTo(cx - headR * 1.15f, h * 0.42f)
                quadraticTo(cx - headR * 1.25f, h * 0.18f, cx, h * 0.15f)
                quadraticTo(cx + headR * 1.25f, h * 0.18f, cx + headR * 1.15f, h * 0.42f)
                lineTo(cx, h * 0.45f)
                close()
            }
            drawPath(helm, brush = Brush.linearGradient(listOf(primary, secondary)))
            drawPath(helm, color = trim, style = Stroke(2.4f))
            // Angular glowing visor lenses
            val leftEye = Path().apply {
                moveTo(cx - w * 0.075f, h * 0.29f)
                lineTo(cx - w * 0.015f, h * 0.315f)
                lineTo(cx - w * 0.065f, h * 0.328f)
                close()
            }
            val rightEye = Path().apply {
                moveTo(cx + w * 0.075f, h * 0.29f)
                lineTo(cx + w * 0.015f, h * 0.315f)
                lineTo(cx + w * 0.065f, h * 0.328f)
                close()
            }
            drawPath(leftEye, color = glow)
            drawPath(rightEye, color = glow)
            // Vox-grille respirator
            for (g in -2..2) {
                drawLine(trim.copy(alpha = 0.8f), Offset(cx + g * w * 0.015f, h * 0.36f), Offset(cx + g * w * 0.015f, h * 0.415f), strokeWidth = 1.6f)
            }
        }
        HeroHeadgear.HOOD -> {
            val hood = Path().apply {
                moveTo(cx - headR * 1.5f, h * 0.44f)
                quadraticTo(cx - headR * 1.6f, h * 0.17f, cx, h * 0.12f)
                quadraticTo(cx + headR * 1.6f, h * 0.17f, cx + headR * 1.5f, h * 0.44f)
                close()
            }
            drawPath(hood, color = secondary)
            drawPath(hood, color = trim, style = Stroke(2.4f))
            drawOval(ObsidianHull, Offset(cx - headR * 0.9f, h * 0.22f), Size(headR * 1.8f, h * 0.19f))
            // Piercing glowing eyes inside shadow
            drawCircle(glow.copy(alpha = 0.4f), radius = w * 0.036f, center = Offset(cx - w * 0.042f, h * 0.31f))
            drawCircle(glow, radius = w * 0.016f, center = Offset(cx - w * 0.042f, h * 0.31f))
            drawCircle(glow.copy(alpha = 0.4f), radius = w * 0.036f, center = Offset(cx + w * 0.042f, h * 0.31f))
            drawCircle(glow, radius = w * 0.016f, center = Offset(cx + w * 0.042f, h * 0.31f))
        }
        HeroHeadgear.BIONIC_EYE -> {
            drawCircle(Color(0xFFD8B8A0), radius = headR * 0.92f, center = headCenter)
            // Half-face cybernetic steel plate
            drawArc(
                color = Color(0xFF475569),
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR * 0.95f, headCenter.y - headR * 0.95f),
                size = Size(headR * 1.9f, headR * 1.9f)
            )
            // Normal eye left, glowing bionic optical targeter right
            drawCircle(Color(0xFF1E293B), radius = w * 0.016f, center = Offset(cx - w * 0.038f, h * 0.30f))
            drawCircle(glow.copy(alpha = 0.45f), radius = w * 0.045f, center = Offset(cx + w * 0.042f, h * 0.30f))
            drawCircle(glow, radius = w * 0.022f, center = Offset(cx + w * 0.042f, h * 0.30f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(cx + w * 0.042f, h * 0.30f))
        }
        HeroHeadgear.SILVER_HALO -> {
            // Saintly Iron Halo behind head
            drawCircle(trim, radius = headR * 1.65f, center = Offset(cx, h * 0.28f), style = Stroke(width = 3.2f))
            // Flowing silver bob hair
            val hair = Path().apply {
                moveTo(cx - headR * 1.3f, h * 0.41f)
                quadraticTo(cx - headR * 1.35f, h * 0.16f, cx, h * 0.16f)
                quadraticTo(cx + headR * 1.35f, h * 0.16f, cx + headR * 1.3f, h * 0.41f)
                lineTo(cx + headR * 0.85f, h * 0.37f)
                lineTo(cx - headR * 0.85f, h * 0.37f)
                close()
            }
            drawPath(hair, color = Color(0xFFE2E8F0))
            drawCircle(Color(0xFFF1D6C5), radius = headR * 0.82f, center = Offset(cx, h * 0.31f))
            drawCircle(glow, radius = w * 0.015f, center = Offset(cx - w * 0.032f, h * 0.31f))
            drawCircle(glow, radius = w * 0.015f, center = Offset(cx + w * 0.032f, h * 0.31f))
            // Fleur-de-lis circlet
            drawLine(trim, Offset(cx - headR * 0.8f, h * 0.24f), Offset(cx + headR * 0.8f, h * 0.24f), strokeWidth = 2.6f)
        }
        HeroHeadgear.CROWN -> {
            // Regal Battle Helm + Spiked Golden Crown
            drawCircle(primary, radius = headR, center = headCenter)
            drawCircle(trim, radius = headR, center = headCenter, style = Stroke(2.2f))
            val crown = Path().apply {
                moveTo(cx - headR * 1.05f, h * 0.23f)
                lineTo(cx - headR * 1.15f, h * 0.11f)
                lineTo(cx - headR * 0.45f, h * 0.17f)
                lineTo(cx, h * 0.08f)
                lineTo(cx + headR * 0.45f, h * 0.17f)
                lineTo(cx + headR * 1.15f, h * 0.11f)
                lineTo(cx + headR * 1.05f, h * 0.23f)
                close()
            }
            drawPath(crown, brush = Brush.verticalGradient(listOf(Color(0xFFFFF5C2), BrassGold)))
            drawPath(crown, color = Color.White.copy(alpha = 0.65f), style = Stroke(1.5f))
            drawCircle(glow, radius = w * 0.019f, center = Offset(cx - w * 0.038f, h * 0.31f))
            drawCircle(glow, radius = w * 0.019f, center = Offset(cx + w * 0.038f, h * 0.31f))
        }
        HeroHeadgear.GAS_MASK -> {
            // Steel Brodie/Krieg Helmet + Dual Filter Gas Mask
            drawArc(
                color = primary,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR * 1.25f, h * 0.16f),
                size = Size(headR * 2.5f, headR * 1.9f)
            )
            drawRoundRect(
                color = Color(0xFF262A30),
                topLeft = Offset(cx - headR * 0.82f, h * 0.27f),
                size = Size(headR * 1.64f, headR * 1.35f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            // Goggle lenses
            drawCircle(glow, radius = w * 0.026f, center = Offset(cx - w * 0.038f, h * 0.315f))
            drawCircle(glow, radius = w * 0.026f, center = Offset(cx + w * 0.038f, h * 0.315f))
            // Breathing hose canister
            drawCircle(trim, radius = w * 0.032f, center = Offset(cx, h * 0.39f))
        }
        HeroHeadgear.OFFICER_CAP -> {
            drawCircle(Color(0xFFDEC1AC), radius = headR * 0.88f, center = Offset(cx, h * 0.32f))
            // Peaked Gothic Commissar / Void Captain Cap
            val cap = Path().apply {
                moveTo(cx - headR * 1.35f, h * 0.25f)
                lineTo(cx - headR * 1.1f, h * 0.13f)
                lineTo(cx, h * 0.10f)
                lineTo(cx + headR * 1.1f, h * 0.13f)
                lineTo(cx + headR * 1.35f, h * 0.25f)
                close()
            }
            drawPath(cap, color = Color(0xFF151820))
            drawPath(cap, color = trim, style = Stroke(2.2f))
            drawCircle(BrassBright, radius = w * 0.024f, center = Offset(cx, h * 0.18f))
            drawCircle(glow, radius = w * 0.016f, center = Offset(cx - w * 0.035f, h * 0.315f))
            drawCircle(glow, radius = w * 0.016f, center = Offset(cx + w * 0.035f, h * 0.315f))
        }
    }
}

private fun DrawScope.drawHeroWeaponForeground(
    weapon: HeroPortraitWeapon,
    cx: Float, w: Float, h: Float,
    primary: Color, trim: Color, glow: Color, poseAngle: Float
) {
    val wx = cx + w * 0.28f
    rotate(degrees = poseAngle * 0.7f, pivot = Offset(wx, h * 0.56f)) {
        when (weapon) {
            HeroPortraitWeapon.CHAINSWORD -> {
                drawLine(Color(0xFFCBD5E1), Offset(wx + w * 0.06f, h * 0.12f), Offset(wx - w * 0.08f, h * 0.76f), strokeWidth = (w * 0.055f).coerceAtLeast(6f))
                drawLine(primary, Offset(wx + w * 0.03f, h * 0.14f), Offset(wx - w * 0.09f, h * 0.70f), strokeWidth = (w * 0.025f).coerceAtLeast(3f))
                drawLine(glow, Offset(wx + w * 0.09f, h * 0.14f), Offset(wx - w * 0.05f, h * 0.72f), strokeWidth = 2.5f)
                drawLine(trim, Offset(wx - w * 0.15f, h * 0.70f), Offset(wx + w * 0.02f, h * 0.74f), strokeWidth = 6f)
            }
            HeroPortraitWeapon.HEAVY_HAMMER -> {
                drawLine(trim, Offset(wx + w * 0.02f, h * 0.18f), Offset(wx - w * 0.08f, h * 0.90f), strokeWidth = (w * 0.03f).coerceAtLeast(3.5f))
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(BrassBright, primary, SteelPlate)),
                    topLeft = Offset(wx - w * 0.14f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = glow,
                    topLeft = Offset(wx - w * 0.14f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(2.5f)
                )
            }
            HeroPortraitWeapon.DUAL_BLADES -> {
                // Right blade + Left counter-blade
                drawLine(Color(0xFFE2E8F0), Offset(wx + w * 0.10f, h * 0.18f), Offset(wx - w * 0.08f, h * 0.78f), strokeWidth = (w * 0.036f).coerceAtLeast(4f))
                drawLine(glow, Offset(wx + w * 0.10f, h * 0.18f), Offset(wx - w * 0.08f, h * 0.78f), strokeWidth = 2f)
                val lx = cx - w * 0.30f
                drawLine(Color(0xFFE2E8F0), Offset(lx - w * 0.08f, h * 0.24f), Offset(lx + w * 0.08f, h * 0.80f), strokeWidth = (w * 0.036f).coerceAtLeast(4f))
                drawLine(glow, Offset(lx - w * 0.08f, h * 0.24f), Offset(lx + w * 0.08f, h * 0.80f), strokeWidth = 2f)
            }
            HeroPortraitWeapon.BOLTER -> {
                drawRoundRect(
                    color = Color(0xFF2B3240),
                    topLeft = Offset(wx - w * 0.14f, h * 0.44f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawRoundRect(trim, Offset(wx - w * 0.14f, h * 0.44f), Size(w * 0.28f, h * 0.14f), CornerRadius(5f, 5f), style = Stroke(2f))
                drawCircle(glow, radius = w * 0.032f, center = Offset(wx + w * 0.15f, h * 0.50f))
            }
            HeroPortraitWeapon.FLAMER -> {
                drawRoundRect(Color(0xFF475569), Offset(wx - w * 0.12f, h * 0.44f), Size(w * 0.24f, h * 0.13f), CornerRadius(5f, 5f))
                drawCircle(Color(0xFFEA580C), radius = w * 0.05f, center = Offset(wx - w * 0.03f, h * 0.59f))
                // Roaring pilot flame
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFFD25A), glow, Color.Transparent), Offset(wx + w * 0.14f, h * 0.46f), w * 0.11f),
                    radius = w * 0.11f,
                    center = Offset(wx + w * 0.14f, h * 0.46f)
                )
            }
            HeroPortraitWeapon.STAFF -> {
                drawLine(trim, Offset(wx + w * 0.02f, h * 0.14f), Offset(wx - w * 0.06f, h * 0.94f), strokeWidth = (w * 0.028f).coerceAtLeast(3f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, glow, Color.Transparent), Offset(wx + w * 0.02f, h * 0.16f), w * 0.12f),
                    radius = w * 0.12f,
                    center = Offset(wx + w * 0.02f, h * 0.16f)
                )
                drawCircle(trim, radius = w * 0.065f, center = Offset(wx + w * 0.02f, h * 0.16f), style = Stroke(2.4f))
            }
            HeroPortraitWeapon.SNIPER_RIFLE -> {
                drawLine(Color(0xFF1E293B), Offset(wx - w * 0.18f, h * 0.68f), Offset(wx + w * 0.16f, h * 0.14f), strokeWidth = (w * 0.032f).coerceAtLeast(3.5f))
                drawLine(trim, Offset(wx - w * 0.06f, h * 0.46f), Offset(wx + w * 0.05f, h * 0.28f), strokeWidth = (w * 0.02f).coerceAtLeast(2f))
                drawCircle(glow, radius = w * 0.028f, center = Offset(wx + w * 0.16f, h * 0.14f))
            }
            HeroPortraitWeapon.POWER_HALBERD -> {
                drawLine(BrassBright, Offset(wx + w * 0.04f, h * 0.10f), Offset(wx - w * 0.08f, h * 0.94f), strokeWidth = (w * 0.03f).coerceAtLeast(3.5f))
                val halberdHead = Path().apply {
                    moveTo(wx + w * 0.04f, h * 0.08f)
                    lineTo(wx + w * 0.16f, h * 0.22f)
                    lineTo(wx + w * 0.02f, h * 0.34f)
                    lineTo(wx - w * 0.08f, h * 0.24f)
                    close()
                }
                drawPath(halberdHead, brush = Brush.linearGradient(listOf(Color.White, BrassBright, glow)))
                drawPath(halberdHead, color = glow, style = Stroke(2f))
            }
            HeroPortraitWeapon.CHAIN_HOOK -> {
                // Jagged chainsword + heavy barbed iron anchor hook
                drawLine(Color(0xFF94A3B8), Offset(wx + w * 0.05f, h * 0.16f), Offset(wx - w * 0.06f, h * 0.78f), strokeWidth = (w * 0.05f).coerceAtLeast(5f))
                val hook = Path().apply {
                    moveTo(cx - w * 0.26f, h * 0.72f)
                    quadraticTo(cx - w * 0.44f, h * 0.56f, cx - w * 0.32f, h * 0.36f)
                    lineTo(cx - w * 0.24f, h * 0.44f)
                }
                drawPath(hook, color = Color(0xFFE2E8F0), style = Stroke(width = (w * 0.032f).coerceAtLeast(3.5f), cap = StrokeCap.Round))
                drawCircle(glow, radius = w * 0.025f, center = Offset(cx - w * 0.32f, h * 0.36f))
            }
            HeroPortraitWeapon.ORBITAL_CANNON -> {
                drawRoundRect(Color(0xFF334155), Offset(wx - w * 0.12f, h * 0.26f), Size(w * 0.24f, h * 0.18f), CornerRadius(6f, 6f))
                drawLine(glow, Offset(wx + w * 0.10f, h * 0.30f), Offset(wx + w * 0.18f, h * 0.18f), strokeWidth = 5f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, glow, Color.Transparent), Offset(wx + w * 0.14f, h * 0.34f), w * 0.10f),
                    radius = w * 0.10f,
                    center = Offset(wx + w * 0.14f, h * 0.34f)
                )
            }
            HeroPortraitWeapon.SHIELD_BLADE -> {
                val shield = Path().apply {
                    moveTo(cx - w * 0.38f, h * 0.44f)
                    lineTo(cx - w * 0.16f, h * 0.44f)
                    lineTo(cx - w * 0.18f, h * 0.78f)
                    lineTo(cx - w * 0.27f, h * 0.88f)
                    lineTo(cx - w * 0.36f, h * 0.78f)
                    close()
                }
                drawPath(shield, brush = Brush.verticalGradient(listOf(primary, SteelPlate)))
                drawPath(shield, color = trim, style = Stroke(3f))
                drawCircle(glow, radius = w * 0.03f, center = Offset(cx - w * 0.27f, h * 0.62f))
                drawLine(Color(0xFFE2E8F0), Offset(wx + w * 0.06f, h * 0.24f), Offset(wx - w * 0.06f, h * 0.72f), strokeWidth = 5f)
            }
        }
    }
}
