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
import com.example.game.model.Faction
import com.example.game.model.HeroRarity
import com.example.game.model.HeroRole
import com.example.game.model.HeroTemplate
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.SteelPlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun parseHexSafe(hex: String, fallback: Color = BrassGold): Color =
    try { Color(AndroidColor.parseColor(hex)) } catch (_: Exception) { fallback }

/**
 * Unified Hero Portrait Renderer used across Detail Stage, Roster Cards, Gacha 10-Pull, and Cut-in Banners.
 * Priority: Persistent High-Res Art Studio local file/URI > Pre-bundled raster drawable >
 * Luxury Dark-Gothic Tarot Crest & Faction Heraldry Emblem (zero crude stick-figure lines!).
 */
@Composable
fun HeroPortraitThumb(
    template: HeroTemplate,
    customPortraitUri: String?,
    haloAngle: Float = 0f,
    shimmerPhase: Float = 0f,
    modifier: Modifier = Modifier
) {
    val cleanModel: Any? = when {
        !customPortraitUri.isNullOrBlank() -> {
            val rawPath = customPortraitUri.substringBefore("?t=")
            if (rawPath.startsWith("/")) java.io.File(rawPath) else customPortraitUri
        }
        else -> null
    }

    when {
        cleanModel != null -> {
            AsyncImage(
                model = cleanModel,
                contentDescription = "${template.name} 高清自定义立绘",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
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
 * Premium Collectible Dark-Gothic Tarot Card Crest Fallback.
 * Renders:
 * 1. Deep Cathedral Velvet & Metallic Radial Glow
 * 2. Ornate Gothic Tarot Filigree Frame with Corner Rivets
 * 3. Rotating Astrolabe / Sacred Halo Rings
 * 4. Faction Heraldic Coat-of-Arms Emblem (Astar Eagle Shield / Cog Gear / Flame Halo / Guard Aquila / Rogue Compass)
 * 5. Role Weapon Crest Medallion & Floating Stardust Motes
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
        HeroRarity.RED -> Color(0xFFFFD86B)
        HeroRarity.GOLD -> BrassBright
        HeroRarity.PURPLE -> Color(0xFFD8B4FE)
        HeroRarity.BLUE -> Color(0xFF93C5FD)
        HeroRarity.GREEN -> Color(0xFF86EFAC)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val minDim = size.minDimension

        // 1. Deep Atmospheric Tarot Backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    rarityColor.copy(alpha = 0.30f),
                    primary.copy(alpha = 0.55f),
                    secondary.copy(alpha = 0.94f),
                    ObsidianHull
                ),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.78f
            )
        )

        // Subtle gothic cathedral vertical ribs
        for (i in -2..2) {
            val rx = cx + i * w * 0.19f
            drawLine(
                color = trim.copy(alpha = 0.08f),
                start = Offset(rx, 0f),
                end = Offset(rx, h),
                strokeWidth = 1.4f
            )
        }

        // 2. Gothic Cathedral Pointed Arch Frame (Tarot Card Trim)
        val inset = (minDim * 0.055f).coerceAtLeast(4f)
        drawRoundRect(
            color = trim.copy(alpha = 0.45f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            cornerRadius = CornerRadius(minDim * 0.06f, minDim * 0.06f),
            style = Stroke(width = (minDim * 0.015f).coerceIn(1.2f, 3.2f))
        )

        val archPath = Path().apply {
            moveTo(inset * 1.9f, h - inset * 1.8f)
            lineTo(inset * 1.9f, h * 0.34f)
            quadraticTo(inset * 1.9f, inset * 2.2f, cx, inset * 1.6f)
            quadraticTo(w - inset * 1.9f, inset * 2.2f, w - inset * 1.9f, h * 0.34f)
            lineTo(w - inset * 1.9f, h - inset * 1.8f)
            close()
        }
        drawPath(
            path = archPath,
            brush = Brush.verticalGradient(
                listOf(rarityColor.copy(alpha = 0.16f), Color.Transparent, ObsidianHull.copy(alpha = 0.55f))
            )
        )
        drawPath(
            path = archPath,
            color = trim.copy(alpha = 0.38f),
            style = Stroke(width = (minDim * 0.011f).coerceIn(1f, 2.2f))
        )

        // 3. Rotating Astrolabe & Sacred Halo Rings
        val haloR = minDim * 0.33f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(glow.copy(alpha = 0.32f), rarityColor.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(cx, cy),
                radius = haloR * 1.38f
            ),
            radius = haloR * 1.38f,
            center = Offset(cx, cy)
        )

        rotate(degrees = haloAngle, pivot = Offset(cx, cy)) {
            drawCircle(
                color = trim.copy(alpha = 0.34f),
                radius = haloR,
                center = Offset(cx, cy),
                style = Stroke(width = (minDim * 0.01f).coerceIn(1f, 2.2f))
            )
            // 8-point cardinal star spikes on astrolabe
            val spikes = if (template.rarity.ordinal >= HeroRarity.GOLD.ordinal) 12 else 8
            for (i in 0 until spikes) {
                val a = Math.toRadians((i * (360.0 / spikes))).toFloat()
                val inner = haloR * 0.86f
                val outer = haloR * (if (i % 2 == 0) 1.18f else 1.04f)
                drawLine(
                    color = (if (i % 2 == 0) glow else trim).copy(alpha = 0.58f),
                    start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                    end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
                    strokeWidth = (minDim * 0.012f).coerceIn(1.2f, 2.6f),
                    cap = StrokeCap.Round
                )
            }
        }

        // Counter-rotating inner arcane geometric octagon
        rotate(degrees = -haloAngle * 0.7f, pivot = Offset(cx, cy)) {
            val oct = Path().apply {
                for (i in 0 until 8) {
                    val a = PI / 4.0 * i
                    val px = cx + (cos(a) * haloR * 0.78f).toFloat()
                    val py = cy + (sin(a) * haloR * 0.78f).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(oct, color = rarityColor.copy(alpha = 0.42f), style = Stroke(width = 1.4f))
        }

        // 4. Heraldic Centerpiece Shield / Faction Crest (Zero stick-figure lines!)
        drawFactionCrest(
            faction = template.faction,
            role = template.role,
            cx = cx,
            cy = cy,
            radius = haloR * 0.66f,
            primary = primary,
            secondary = secondary,
            trim = trim,
            glow = glow
        )

        // 5. Metallic Corner Filigree Diamonds
        val cOff = inset * 1.95f
        val dSz = (minDim * 0.032f).coerceIn(3f, 8f)
        listOf(
            Offset(cOff, cOff),
            Offset(w - cOff, cOff),
            Offset(cOff, h - cOff),
            Offset(w - cOff, h - cOff)
        ).forEach { pt ->
            val diamond = Path().apply {
                moveTo(pt.x, pt.y - dSz)
                lineTo(pt.x + dSz, pt.y)
                lineTo(pt.x, pt.y + dSz)
                lineTo(pt.x - dSz, pt.y)
                close()
            }
            drawPath(diamond, color = trim.copy(alpha = 0.78f))
        }

        // 6. Floating Stardust Motes
        val moteCount = 10 + template.rarity.ordinal * 3
        for (i in 0 until moteCount) {
            val p = (shimmerPhase + i * 0.137f) % 1f
            val px = w * ((0.14f + (i * 0.19f) % 0.74f))
            val py = h * (0.86f - p * 0.76f)
            val a = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.75f
            val r = (minDim * 0.012f).coerceIn(1.5f, 3.6f)
            drawCircle(color = glow.copy(alpha = a), radius = r, center = Offset(px, py))
        }

        // 7. Diagonal Sheen Sweep
        val sx = (shimmerPhase * 1.8f - 0.4f) * w
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                start = Offset(sx - w * 0.25f, 0f),
                end = Offset(sx + w * 0.25f, h)
            ),
            start = Offset(sx - w * 0.18f, 0f),
            end = Offset(sx + w * 0.18f, h),
            strokeWidth = w * 0.16f
        )
    }
}

private fun DrawScope.drawFactionCrest(
    faction: Faction,
    role: HeroRole,
    cx: Float,
    cy: Float,
    radius: Float,
    primary: Color,
    secondary: Color,
    trim: Color,
    glow: Color
) {
    // Escutcheon Heraldic Shield Base
    val shield = Path().apply {
        moveTo(cx, cy - radius * 1.08f)
        lineTo(cx + radius * 0.88f, cy - radius * 0.62f)
        lineTo(cx + radius * 0.72f, cy + radius * 0.36f)
        quadraticTo(cx + radius * 0.45f, cy + radius * 0.85f, cx, cy + radius * 1.15f)
        quadraticTo(cx - radius * 0.45f, cy + radius * 0.85f, cx - radius * 0.72f, cy + radius * 0.36f)
        lineTo(cx - radius * 0.88f, cy - radius * 0.62f)
        close()
    }
    drawPath(
        path = shield,
        brush = Brush.verticalGradient(
            listOf(primary, secondary, ObsidianHull),
            startY = cy - radius,
            endY = cy + radius * 1.1f
        )
    )
    drawPath(
        path = shield,
        color = trim,
        style = Stroke(width = (radius * 0.09f).coerceIn(1.8f, 4.5f))
    )

    // Inner faction-unique geometric insignia
    when (faction) {
        Faction.ASTAR_GUARD -> {
            // Swept Twin-Winged Imperial Eagle Crest
            for (dir in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(cx, cy - radius * 0.18f)
                    lineTo(cx + dir * radius * 0.72f, cy - radius * 0.46f)
                    lineTo(cx + dir * radius * 0.60f, cy - radius * 0.02f)
                    lineTo(cx + dir * radius * 0.42f, cy + radius * 0.28f)
                    lineTo(cx, cy + radius * 0.16f)
                    close()
                }
                drawPath(wing, color = trim.copy(alpha = 0.88f))
            }
            drawCircle(glow, radius * 0.19f, Offset(cx, cy - radius * 0.04f))
        }
        Faction.COG_CONCLAVE -> {
            // Precision Mechanicus Gear Cog & Glowing Optic Core
            for (i in 0 until 8) {
                val a = (PI / 4.0 * i).toFloat()
                drawLine(
                    color = trim,
                    start = Offset(cx + cos(a) * radius * 0.36f, cy + sin(a) * radius * 0.36f),
                    end = Offset(cx + cos(a) * radius * 0.64f, cy + sin(a) * radius * 0.64f),
                    strokeWidth = (radius * 0.16f).coerceIn(2.5f, 7f)
                )
            }
            drawCircle(secondary, radius * 0.44f, Offset(cx, cy))
            drawCircle(trim, radius * 0.44f, Offset(cx, cy), style = Stroke(width = (radius * 0.09f).coerceIn(1.5f, 4f)))
            drawCircle(glow, radius * 0.21f, Offset(cx, cy))
        }
        Faction.FLAME_OATH -> {
            // Sacred Fleur-de-lis & Brazier Flame Crest
            val flame = Path().apply {
                moveTo(cx, cy - radius * 0.66f)
                quadraticTo(cx + radius * 0.42f, cy - radius * 0.05f, cx + radius * 0.22f, cy + radius * 0.45f)
                lineTo(cx, cy + radius * 0.65f)
                lineTo(cx - radius * 0.22f, cy + radius * 0.45f)
                quadraticTo(cx - radius * 0.42f, cy - radius * 0.05f, cx, cy - radius * 0.66f)
                close()
            }
            drawPath(flame, brush = Brush.verticalGradient(listOf(Color.White, glow, trim)))
            drawCircle(trim, radius * 0.56f, Offset(cx, cy - radius * 0.08f), style = Stroke(width = 1.6f))
        }
        Faction.IMPERIAL_GUARD -> {
            // Bastion Crossed Sabers & Star Chevron
            drawLine(
                color = trim,
                start = Offset(cx - radius * 0.48f, cy - radius * 0.45f),
                end = Offset(cx + radius * 0.48f, cy + radius * 0.45f),
                strokeWidth = (radius * 0.12f).coerceIn(2f, 5f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = trim,
                start = Offset(cx + radius * 0.48f, cy - radius * 0.45f),
                end = Offset(cx - radius * 0.48f, cy + radius * 0.45f),
                strokeWidth = (radius * 0.12f).coerceIn(2f, 5f),
                cap = StrokeCap.Round
            )
            val star = Path().apply {
                moveTo(cx, cy - radius * 0.52f)
                lineTo(cx + radius * 0.18f, cy - radius * 0.12f)
                lineTo(cx + radius * 0.52f, cy)
                lineTo(cx + radius * 0.18f, cy + radius * 0.12f)
                lineTo(cx, cy + radius * 0.52f)
                lineTo(cx - radius * 0.18f, cy + radius * 0.12f)
                lineTo(cx - radius * 0.52f, cy)
                lineTo(cx - radius * 0.18f, cy - radius * 0.12f)
                close()
            }
            drawPath(star, color = glow)
        }
        Faction.ROGUE_TRADERS -> {
            // Baroque Star-Compass Rose & Crown Seal
            val compass = Path().apply {
                for (i in 0 until 8) {
                    val a = PI / 4.0 * i
                    val r = if (i % 2 == 0) radius * 0.66f else radius * 0.24f
                    val px = cx + (cos(a) * r).toFloat()
                    val py = cy + (sin(a) * r).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(compass, brush = Brush.radialGradient(listOf(Color.White, glow, trim), Offset(cx, cy), radius * 0.7f))
        }
    }

    // Role accent gem at lower tip of crest
    val gemColor = when (role) {
        HeroRole.TANK -> Color(0xFF60A5FA)
        HeroRole.FIGHTER -> Color(0xFFF97316)
        HeroRole.ASSASSIN -> Color(0xFFE879F9)
        HeroRole.RANGED -> Color(0xFF38FF7A)
        HeroRole.SUPPORT -> Color(0xFFFDE047)
        HeroRole.TECH -> Color(0xFF2DD4BF)
    }
    drawCircle(gemColor, radius * 0.13f, Offset(cx, cy + radius * 0.74f))
    drawCircle(Color.White.copy(alpha = 0.75f), radius * 0.05f, Offset(cx - radius * 0.04f, cy + radius * 0.70f))
}
