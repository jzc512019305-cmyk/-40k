package com.example.ui.components

import android.graphics.Color as AndroidColor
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
import com.example.game.model.Faction
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate
import com.example.game.model.PixelBodyTemplate
import com.example.game.model.PixelWeaponType
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.SteelPlate
import kotlin.math.cos
import kotlin.math.sin

/**
 * Large 55%-60% height Hero Portrait Stage supporting all 30 five-tier heroes:
 * Custom local Photo Picker URI > Generated Painterly Drawable > Multi-layered Procedural Gothic Vector Portrait.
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
        if (uri != null) onCustomPortraitPicked?.invoke(uri.toString())
    }

    val infiniteTransition = rememberInfiniteTransition(label = "portrait_aura")
    val haloAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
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

    val auraColor = template.rarity.color

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianHull)
            .border(BorderStroke(1.5.dp, auraColor.copy(alpha = 0.78f)))
    ) {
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
                ProceduralGothicHeroPortrait(
                    template = template,
                    haloAngle = haloAngle,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Dynamic Gothic Halo + Rising Embers + Vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = haloAngle, pivot = Offset(size.width * 0.5f, size.height * 0.34f)) {
                drawCircle(
                    color = auraColor.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.44f,
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                    style = Stroke(width = 2.5f)
                )
            }
            for (i in 0 until 14) {
                val progress = (emberPhase + i * 0.173f) % 1f
                val x = size.width * ((0.12f + i * 0.065f) % 0.92f) + sin(progress * 6.28f + i) * 14f
                val y = size.height * (1f - progress)
                drawCircle(
                    color = auraColor.copy(alpha = (1f - progress) * 0.65f),
                    radius = if (i % 3 == 0) 4.5f else 2.5f,
                    center = Offset(x, y)
                )
            }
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

        // Top-left Rarity + Faction + Role Badges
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
                        .background(ObsidianHull.copy(alpha = 0.82f))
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

        // Top-right Photo Picker Import Local Portrait Button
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

        // Bottom Dialogue Quote + Name + Stars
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
                Column(modifier = Modifier.weight(1f)) {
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
                        text = if (instance.owned) "${instance.star}★ / 10★" else "未招募 (${template.rarity.initialStar}★起步)",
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
 * Multi-layered procedural dark gothic vector portrait tailored to any of the 30 heroes
 * based on faction architecture, rarity halo, armored/hooded silhouette, wings, and weapon type.
 */
@Composable
fun ProceduralGothicHeroPortrait(
    template: HeroTemplate,
    haloAngle: Float,
    modifier: Modifier = Modifier
) {
    val primary = Color(AndroidColor.parseColor(template.pixelConfig.primaryHex))
    val secondary = Color(AndroidColor.parseColor(template.pixelConfig.secondaryHex))
    val trim = Color(AndroidColor.parseColor(template.pixelConfig.trimHex))
    val glow = Color(AndroidColor.parseColor(template.pixelConfig.glowHex))
    val weaponCol = Color(AndroidColor.parseColor(template.pixelConfig.weaponHex))
    val isArmored = template.pixelConfig.body == PixelBodyTemplate.ARMORED

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // 1. Faction-keyed cathedral / forge / starfield backdrop
        val bgCenterColor = when (template.faction) {
            Faction.COG_CONCLAVE -> Color(0xFF0E2B1C)
            Faction.FLAME_OATH -> Color(0xFF4A1019)
            Faction.ASTAR_GUARD -> Color(0xFF14243D)
            Faction.ROGUE_TRADERS -> Color(0xFF332312)
            Faction.IMPERIAL_GUARD -> Color(0xFF1D2420)
        }
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(bgCenterColor, secondary.copy(alpha = 0.7f), ObsidianHull),
                center = Offset(cx, h * 0.34f),
                radius = w * 0.9f
            )
        )

        // Gothic pointed cathedral window arch
        val archPath = Path().apply {
            moveTo(w * 0.14f, h * 0.96f)
            lineTo(w * 0.14f, h * 0.36f)
            quadraticTo(w * 0.14f, h * 0.08f, cx, h * 0.03f)
            quadraticTo(w * 0.86f, h * 0.08f, w * 0.86f, h * 0.36f)
            lineTo(w * 0.86f, h * 0.96f)
            close()
        }
        drawPath(archPath, color = ObsidianHull.copy(alpha = 0.42f))
        drawPath(archPath, color = trim.copy(alpha = 0.48f), style = Stroke(width = 3f))

        // 2. Rotating Faction Emblem Halo (Cogwheel / Sunburst / Aquila Astrolabe)
        val haloCenter = Offset(cx, h * 0.31f)
        rotate(haloAngle * 0.45f, pivot = haloCenter) {
            val rayCount = if (template.rarity == HeroRarity.RED || template.rarity == HeroRarity.GOLD) 16 else 12
            for (i in 0 until rayCount) {
                val rad = Math.toRadians(i * (360.0 / rayCount))
                val rIn = w * 0.15f
                val rOut = if (i % 2 == 0) w * 0.34f else w * 0.24f
                drawLine(
                    color = trim.copy(alpha = if (i % 2 == 0) 0.78f else 0.35f),
                    start = Offset(haloCenter.x + (cos(rad) * rIn).toFloat(), haloCenter.y + (sin(rad) * rIn).toFloat()),
                    end = Offset(haloCenter.x + (cos(rad) * rOut).toFloat(), haloCenter.y + (sin(rad) * rOut).toFloat()),
                    strokeWidth = if (template.faction == Faction.COG_CONCLAVE) 11f else 4.5f
                )
            }
            drawCircle(trim.copy(alpha = 0.85f), radius = w * 0.21f, center = haloCenter, style = Stroke(4f))
        }

        // 3. Angelic / Seraphic Wings for winged legends (Seraphina, Valdor, Cassius)
        if (template.pixelConfig.hasWings) {
            for (side in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(cx + side * w * 0.14f, h * 0.48f)
                    quadraticTo(cx + side * w * 0.46f, h * 0.22f, cx + side * w * 0.44f, h * 0.56f)
                    quadraticTo(cx + side * w * 0.34f, h * 0.76f, cx + side * w * 0.14f, h * 0.72f)
                    close()
                }
                drawPath(wing, color = trim.copy(alpha = 0.85f))
                drawPath(wing, color = glow, style = Stroke(3f))
            }
        }

        // 4. Tech-Priest Servo-Arms for Cog Conclave
        if (template.faction == Faction.COG_CONCLAVE) {
            drawLine(Color(0xFF4A5362), Offset(cx - w * 0.18f, h * 0.54f), Offset(cx - w * 0.34f, h * 0.26f), strokeWidth = 10f)
            drawLine(trim, Offset(cx - w * 0.34f, h * 0.26f), Offset(cx - w * 0.25f, h * 0.18f), strokeWidth = 7f)
            drawCircle(glow, radius = 8f, center = Offset(cx - w * 0.25f, h * 0.18f))

            drawLine(Color(0xFF4A5362), Offset(cx + w * 0.18f, h * 0.54f), Offset(cx + w * 0.35f, h * 0.28f), strokeWidth = 10f)
            drawLine(trim, Offset(cx + w * 0.35f, h * 0.28f), Offset(cx + w * 0.28f, h * 0.18f), strokeWidth = 7f)
            drawCircle(glow, radius = 8f, center = Offset(cx + w * 0.28f, h * 0.18f))
        }

        // 5. Cloak / Cape Silhouette
        val cloak = Path().apply {
            moveTo(cx - w * 0.37f, h * 0.96f)
            lineTo(cx - w * 0.24f, h * 0.44f)
            lineTo(cx + w * 0.24f, h * 0.44f)
            lineTo(cx + w * 0.37f, h * 0.96f)
            close()
        }
        drawPath(cloak, brush = Brush.verticalGradient(listOf(secondary, ObsidianHull)))
        drawPath(cloak, color = trim.copy(alpha = 0.55f), style = Stroke(2.5f))

        // 6. Shoulders / Pauldrons & Armored Torso
        val pauldronW = if (isArmored) w * 0.22f else w * 0.15f
        val pauldronH = if (isArmored) h * 0.17f else h * 0.11f
        drawOval(primary, Offset(cx - w * 0.30f, h * 0.42f), Size(pauldronW, pauldronH))
        drawOval(trim, Offset(cx - w * 0.30f, h * 0.42f), Size(pauldronW, pauldronH), style = Stroke(3.5f))
        drawOval(primary, Offset(cx + w * 0.30f - pauldronW, h * 0.42f), Size(pauldronW, pauldronH))
        drawOval(trim, Offset(cx + w * 0.30f - pauldronW, h * 0.42f), Size(pauldronW, pauldronH), style = Stroke(3.5f))

        val torso = Path().apply {
            moveTo(cx - w * 0.19f, h * 0.45f)
            lineTo(cx + w * 0.19f, h * 0.45f)
            lineTo(cx + w * 0.14f, h * 0.88f)
            lineTo(cx - w * 0.14f, h * 0.88f)
            close()
        }
        drawPath(torso, brush = Brush.verticalGradient(listOf(primary, SteelPlate)))
        drawPath(torso, color = trim, style = Stroke(3f))
        // Chest core sigil
        drawCircle(SteelPlate, radius = w * 0.065f, center = Offset(cx, h * 0.60f))
        drawCircle(trim, radius = w * 0.065f, center = Offset(cx, h * 0.60f), style = Stroke(3f))
        drawCircle(glow, radius = w * 0.028f, center = Offset(cx, h * 0.60f))

        // 7. Head / Hood / Helmet + Luminous Visor
        val hoodOrHelm = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.44f)
            quadraticTo(cx - w * 0.15f, h * 0.21f, cx, h * 0.17f)
            quadraticTo(cx + w * 0.15f, h * 0.21f, cx + w * 0.14f, h * 0.44f)
            close()
        }
        drawPath(hoodOrHelm, color = if (isArmored) primary else secondary)
        drawPath(hoodOrHelm, color = trim, style = Stroke(3f))

        if (template.faction == Faction.COG_CONCLAVE || isArmored) {
            drawOval(ObsidianHull, Offset(cx - w * 0.09f, h * 0.25f), Size(w * 0.18f, h * 0.14f))
            drawCircle(glow.copy(alpha = 0.35f), radius = 14f, center = Offset(cx - w * 0.036f, h * 0.32f))
            drawCircle(glow, radius = 5.5f, center = Offset(cx - w * 0.036f, h * 0.32f))
            drawCircle(glow.copy(alpha = 0.35f), radius = 14f, center = Offset(cx + w * 0.036f, h * 0.32f))
            drawCircle(glow, radius = 5.5f, center = Offset(cx + w * 0.036f, h * 0.32f))
        } else {
            drawCircle(Color(0xFFDEC3AE), radius = w * 0.078f, center = Offset(cx, h * 0.31f))
            drawCircle(glow, radius = 4f, center = Offset(cx - w * 0.03f, h * 0.32f))
            drawCircle(glow, radius = 4f, center = Offset(cx + w * 0.03f, h * 0.32f))
        }

        // 8. Heroic Weapon Silhouette on Right Side
        val wx = cx + w * 0.28f
        when (template.pixelConfig.weapon) {
            PixelWeaponType.STAFF, PixelWeaponType.SCYTHE -> {
                drawLine(trim, Offset(wx, h * 0.16f), Offset(wx - w * 0.05f, h * 0.94f), strokeWidth = 7f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, glow, Color.Transparent), Offset(wx, h * 0.17f), w * 0.13f),
                    radius = w * 0.13f,
                    center = Offset(wx, h * 0.17f)
                )
            }
            PixelWeaponType.CHAINSWORD, PixelWeaponType.GREAT_AXE, PixelWeaponType.THUNDER_HAMMER -> {
                drawLine(weaponCol, Offset(wx + w * 0.06f, h * 0.16f), Offset(wx - w * 0.10f, h * 0.72f), strokeWidth = 14f)
                drawLine(glow, Offset(wx + w * 0.06f, h * 0.16f), Offset(wx - w * 0.10f, h * 0.72f), strokeWidth = 3f)
            }
            else -> {
                drawLine(weaponCol, Offset(wx - w * 0.04f, h * 0.58f), Offset(wx + w * 0.16f, h * 0.32f), strokeWidth = 13f)
                drawCircle(glow, radius = 9f, center = Offset(wx + w * 0.16f, h * 0.32f))
            }
        }
    }
}
