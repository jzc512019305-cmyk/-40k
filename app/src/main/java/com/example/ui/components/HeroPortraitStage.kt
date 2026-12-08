package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate
import com.example.game.model.VectorPortraitStyle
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
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.WaxCrimson
import kotlin.math.cos
import kotlin.math.sin

/**
 * Large 55%-60% height Hero Portrait Stage with animated gothic aura, faction crest,
 * star pips, floating parchment quote, and zero-permission Android Photo Picker import.
 */
@Composable
fun HeroPortraitStage(
    template: HeroTemplate,
    instance: HeroInstance,
    modifier: Modifier = Modifier,
    showImportButton: Boolean = true,
    onCustomPortraitPicked: ((String?) -> Unit)? = null
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onCustomPortraitPicked?.invoke(uri.toString())
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "portrait_aura")
    val haloAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )
    val emberPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_phase"
    )

    val auraColor = when (template.rarity) {
        HeroRarity.UR -> CrimsonBright
        HeroRarity.SSR -> BrassGold
        HeroRarity.SR -> template.faction.badgeColor
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianHull)
            .border(BorderStroke(1.5.dp, auraColor.copy(alpha = 0.7f)))
    ) {
        // Layer 1: Portrait Artwork (Custom URI > Generated Painterly Drawable > Multi-layer Gothic Vector)
        when {
            !instance.customPortraitUri.isNullOrBlank() -> {
                AsyncImage(
                    model = instance.customPortraitUri,
                    contentDescription = "${template.name} 自定义立绘",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            template.portraitDrawableRes != null -> {
                Image(
                    painter = painterResource(id = template.portraitDrawableRes),
                    contentDescription = "${template.name} 立绘",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                GothicVectorHeroPortrait(
                    style = template.vectorPortraitStyle ?: VectorPortraitStyle.VERA_SISTER,
                    haloAngle = haloAngle,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Layer 2: Dynamic Gothic Rotating Halo & Floating Embers + Vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle rotating imperial astrolabe arc in upper corner
            rotate(degrees = haloAngle, pivot = Offset(size.width * 0.5f, size.height * 0.34f)) {
                drawCircle(
                    color = auraColor.copy(alpha = 0.18f),
                    radius = size.minDimension * 0.44f,
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                    style = Stroke(width = 2.5f)
                )
            }
            // Rising embers / void sparks
            for (i in 0 until 14) {
                val seed = i * 0.173f
                val progress = (emberPhase + seed) % 1f
                val x = size.width * ((0.12f + i * 0.065f) % 0.92f) + sin(progress * 6.28f + i) * 14f
                val y = size.height * (1f - progress)
                val alpha = (1f - progress) * 0.65f
                drawCircle(
                    color = auraColor.copy(alpha = alpha),
                    radius = if (i % 3 == 0) 4.5f else 2.5f,
                    center = Offset(x, y)
                )
            }
            // Bottom dramatic vignette for legible HUD overlays
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianHull.copy(alpha = 0.55f),
                        Color.Transparent,
                        Color.Transparent,
                        ObsidianHull.copy(alpha = 0.94f)
                    )
                )
            )
        }

        // Layer 3: Top-left Faction Emblem + Rarity Tag
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WaxSealBadge(text = template.rarity.label)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianHull.copy(alpha = 0.8f))
                        .border(1.dp, template.faction.badgeColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = template.faction.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = template.faction.badgeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianHull.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = template.role.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Parchment
                )
            }
        }

        // Layer 4: Top-right "Import Local Portrait Image" Test Button (Photo Picker)
        if (showImportButton && onCustomPortraitPicked != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!instance.customPortraitUri.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(ObsidianHull.copy(alpha = 0.85f))
                            .border(1.dp, BrassDim, RoundedCornerShape(5.dp))
                            .clickable { onCustomPortraitPicked(null) }
                            .testTag("reset_portrait_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "恢复默认立绘",
                            tint = Parchment,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(ObsidianHull.copy(alpha = 0.85f))
                        .border(1.dp, CrtGreen, RoundedCornerShape(5.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("import_local_portrait_button")
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddPhotoAlternate,
                        contentDescription = "导入本地立绘图片",
                        tint = CrtGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "导入本地立绘图片",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Layer 5: Bottom Floating Quote Bubble + Hero Name + Star Tier Pips
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ParchmentDark.copy(alpha = 0.88f))
                    .border(1.dp, BrassGold.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(
                    text = template.quote,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = Parchment
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrassBright
                    )
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = auraColor
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (instance.owned) "${instance.star}★ / 10★" else "未招募",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassBright
                    )
                    StarPipsRow(star = if (instance.owned) instance.star else 0)
                }
            }
        }
    }
}

/**
 * Multi-layered dark gothic vector illustration rendered via Compose Canvas
 * for heroes without raster drawables (圣焰修女·薇拉 & 齿轮贤者·欧米茄).
 */
@Composable
fun GothicVectorHeroPortrait(
    style: VectorPortraitStyle,
    haloAngle: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        when (style) {
            VectorPortraitStyle.VERA_SISTER -> {
                // Cathedral stained-glass backdrop
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4A1019), Color(0xFF1A0D12), ObsidianHull),
                        center = Offset(cx, h * 0.32f),
                        radius = w * 0.85f
                    )
                )
                // Gothic pointed arch window
                val archPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.95f)
                    lineTo(w * 0.16f, h * 0.36f)
                    quadraticTo(w * 0.16f, h * 0.10f, cx, h * 0.04f)
                    quadraticTo(w * 0.84f, h * 0.10f, w * 0.84f, h * 0.36f)
                    lineTo(w * 0.84f, h * 0.95f)
                    close()
                }
                drawPath(archPath, color = Color(0xFF281016))
                drawPath(archPath, color = BrassDim.copy(alpha = 0.65f), style = Stroke(width = 3f))

                // Rotating sunburst radiant saint halo
                val haloCenter = Offset(cx, h * 0.30f)
                rotate(haloAngle * 0.4f, pivot = haloCenter) {
                    for (i in 0 until 16) {
                        val rad = Math.toRadians(i * 22.5)
                        val rInner = w * 0.14f
                        val rOuter = if (i % 2 == 0) w * 0.33f else w * 0.24f
                        drawLine(
                            color = BrassGold.copy(alpha = if (i % 2 == 0) 0.85f else 0.45f),
                            start = Offset(
                                haloCenter.x + (cos(rad) * rInner).toFloat(),
                                haloCenter.y + (sin(rad) * rInner).toFloat()
                            ),
                            end = Offset(
                                haloCenter.x + (cos(rad) * rOuter).toFloat(),
                                haloCenter.y + (sin(rad) * rOuter).toFloat()
                            ),
                            strokeWidth = if (i % 2 == 0) 5f else 2.5f
                        )
                    }
                    drawCircle(BrassBright, radius = w * 0.19f, center = haloCenter, style = Stroke(4f))
                }

                // Flowing Crimson Mantle & Armored Corset Silhouette
                val cloak = Path().apply {
                    moveTo(cx - w * 0.36f, h * 0.96f)
                    lineTo(cx - w * 0.24f, h * 0.46f)
                    lineTo(cx + w * 0.24f, h * 0.46f)
                    lineTo(cx + w * 0.38f, h * 0.96f)
                    close()
                }
                drawPath(
                    cloak,
                    brush = Brush.verticalGradient(listOf(WaxCrimson, CrimsonDark, Color(0xFF1A070A)))
                )
                // Ornate gilded pauldrons
                drawOval(
                    color = Color(0xFF252833),
                    topLeft = Offset(cx - w * 0.28f, h * 0.43f),
                    size = Size(w * 0.18f, h * 0.13f)
                )
                drawOval(
                    color = BrassGold,
                    topLeft = Offset(cx - w * 0.28f, h * 0.43f),
                    size = Size(w * 0.18f, h * 0.13f),
                    style = Stroke(3.5f)
                )
                drawOval(
                    color = Color(0xFF252833),
                    topLeft = Offset(cx + w * 0.10f, h * 0.43f),
                    size = Size(w * 0.18f, h * 0.13f)
                )
                drawOval(
                    color = BrassGold,
                    topLeft = Offset(cx + w * 0.10f, h * 0.43f),
                    size = Size(w * 0.18f, h * 0.13f),
                    style = Stroke(3.5f)
                )

                // Dark obsidian battle-nun cuirass with golden fleur emblem
                val torso = Path().apply {
                    moveTo(cx - w * 0.16f, h * 0.46f)
                    lineTo(cx + w * 0.16f, h * 0.46f)
                    lineTo(cx + w * 0.12f, h * 0.85f)
                    lineTo(cx - w * 0.12f, h * 0.85f)
                    close()
                }
                drawPath(torso, color = SteelPlate)
                drawPath(torso, color = BrassGold, style = Stroke(3f))

                // Hooded Veiled Head + Luminous Eyes
                val hood = Path().apply {
                    moveTo(cx - w * 0.14f, h * 0.45f)
                    quadraticTo(cx - w * 0.16f, h * 0.20f, cx, h * 0.16f)
                    quadraticTo(cx + w * 0.16f, h * 0.20f, cx + w * 0.14f, h * 0.45f)
                    close()
                }
                drawPath(hood, color = Color(0xFF191116))
                drawPath(hood, color = BrassGold, style = Stroke(3f))
                drawCircle(color = Color(0xFFDEC3AE), radius = w * 0.08f, center = Offset(cx, h * 0.31f))
                // Silver bob bangs
                drawArc(
                    color = Color(0xFFE6ECF5),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.085f, h * 0.22f),
                    size = Size(w * 0.17f, h * 0.14f)
                )
                // Glowing golden eyes
                drawCircle(BrassBright, radius = 4f, center = Offset(cx - w * 0.03f, h * 0.32f))
                drawCircle(BrassBright, radius = 4f, center = Offset(cx + w * 0.03f, h * 0.32f))

                // Sacred Flamer Staff on right side
                val staffX = cx + w * 0.27f
                drawLine(
                    color = BrassGold,
                    start = Offset(staffX, h * 0.16f),
                    end = Offset(staffX - w * 0.04f, h * 0.94f),
                    strokeWidth = 7f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White, FlameOrange, Color.Transparent),
                        center = Offset(staffX, h * 0.16f),
                        radius = w * 0.14f
                    ),
                    radius = w * 0.14f,
                    center = Offset(staffX, h * 0.16f)
                )
            }

            VectorPortraitStyle.OMEGA_SAGE -> {
                // Dark cog-cathedral CRT green glow backdrop
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0E2B1C), Color(0xFF0E1418), ObsidianHull),
                        center = Offset(cx, h * 0.35f),
                        radius = w * 0.85f
                    )
                )
                // Giant rotating brass cogwheel behind Tech-Priest
                val cogCenter = Offset(cx, h * 0.34f)
                rotate(haloAngle * 0.6f, pivot = cogCenter) {
                    drawCircle(BrassDim.copy(alpha = 0.55f), radius = w * 0.31f, center = cogCenter, style = Stroke(18f))
                    for (i in 0 until 12) {
                        val rad = Math.toRadians(i * 30.0)
                        drawLine(
                            color = BrassGold.copy(alpha = 0.7f),
                            start = Offset(
                                cogCenter.x + (cos(rad) * w * 0.28f).toFloat(),
                                cogCenter.y + (sin(rad) * w * 0.28f).toFloat()
                            ),
                            end = Offset(
                                cogCenter.x + (cos(rad) * w * 0.38f).toFloat(),
                                cogCenter.y + (sin(rad) * w * 0.38f).toFloat()
                            ),
                            strokeWidth = 14f
                        )
                    }
                }

                // Articulated Mechadendrite Servo-Arms
                drawLine(Color(0xFF4A5362), Offset(cx - w * 0.18f, h * 0.52f), Offset(cx - w * 0.34f, h * 0.26f), strokeWidth = 10f)
                drawLine(BrassGold, Offset(cx - w * 0.34f, h * 0.26f), Offset(cx - w * 0.26f, h * 0.17f), strokeWidth = 7f)
                drawCircle(CrtGreen, radius = 8f, center = Offset(cx - w * 0.26f, h * 0.17f))

                drawLine(Color(0xFF4A5362), Offset(cx + w * 0.18f, h * 0.52f), Offset(cx + w * 0.35f, h * 0.28f), strokeWidth = 10f)
                drawLine(BrassGold, Offset(cx + w * 0.35f, h * 0.28f), Offset(cx + w * 0.29f, h * 0.18f), strokeWidth = 7f)
                drawCircle(FrostCyan, radius = 8f, center = Offset(cx + w * 0.29f, h * 0.18f))

                // Heavy Crimson Tech-Robe & Cowl
                val robe = Path().apply {
                    moveTo(cx - w * 0.35f, h * 0.96f)
                    lineTo(cx - w * 0.22f, h * 0.42f)
                    lineTo(cx + w * 0.22f, h * 0.42f)
                    lineTo(cx + w * 0.35f, h * 0.96f)
                    close()
                }
                drawPath(
                    robe,
                    brush = Brush.verticalGradient(listOf(Color(0xFF8C1D24), Color(0xFF4A0D12), Color(0xFF14080B)))
                )
                drawPath(robe, color = BrassGold, style = Stroke(3.5f))

                // Deep Shadowed Tech-Hood
                val cowl = Path().apply {
                    moveTo(cx - w * 0.17f, h * 0.46f)
                    lineTo(cx - w * 0.14f, h * 0.22f)
                    lineTo(cx, h * 0.15f)
                    lineTo(cx + w * 0.14f, h * 0.22f)
                    lineTo(cx + w * 0.17f, h * 0.46f)
                    close()
                }
                drawPath(cowl, color = Color(0xFF6B131B))
                drawPath(cowl, color = BrassBright, style = Stroke(3f))

                // Void Dark Face Cavity + Twin Glowing CRT Green Lenses
                drawOval(
                    color = ObsidianHull,
                    topLeft = Offset(cx - w * 0.095f, h * 0.24f),
                    size = Size(w * 0.19f, h * 0.17f)
                )
                drawCircle(CrtGreen.copy(alpha = 0.35f), radius = 16f, center = Offset(cx - w * 0.038f, h * 0.32f))
                drawCircle(CrtGreen, radius = 6.5f, center = Offset(cx - w * 0.038f, h * 0.32f))
                drawCircle(CrtGreen.copy(alpha = 0.35f), radius = 12f, center = Offset(cx + w * 0.042f, h * 0.32f))
                drawCircle(CrtGreen, radius = 5f, center = Offset(cx + w * 0.042f, h * 0.32f))

                // Chest Brass Cog Core
                drawCircle(SteelPlate, radius = w * 0.09f, center = Offset(cx, h * 0.60f))
                drawCircle(BrassGold, radius = w * 0.09f, center = Offset(cx, h * 0.60f), style = Stroke(4f))
                drawCircle(CrtGreen, radius = w * 0.032f, center = Offset(cx, h * 0.60f))
            }
        }
    }
}
