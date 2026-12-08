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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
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
    isAiGenerating: Boolean = false,
    onCustomPortraitPicked: ((String?) -> Unit)? = null,
    onAiGeneratePortrait: (() -> Unit)? = null,
    onOpenArtStudio: (() -> Unit)? = null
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
        HeroPortraitThumb(
            template = template,
            customPortraitUri = instance.customPortraitUri,
            haloAngle = haloAngle,
            shimmerPhase = emberPhase,
            modifier = Modifier.fillMaxSize()
        )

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

        // Top-right AI Generate + Photo Picker Import + Art Studio Buttons
        if (showImportButton && onCustomPortraitPicked != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (onAiGeneratePortrait != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xDD2B0F3C))
                            .border(1.2.dp, Color(0xFFFF66C4), RoundedCornerShape(6.dp))
                            .clickable(enabled = !isAiGenerating) { onAiGeneratePortrait() }
                            .testTag("hero_ai_generate_portrait_button")
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isAiGenerating) {
                            CircularProgressIndicator(
                                color = Color(0xFFFF9DE0),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "AI一键生成立绘",
                                tint = Color(0xFFFF9DE0),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isAiGenerating) "AI 绘制中..." else "✨ AI一键生成立绘",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD6F0),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (!instance.customPortraitUri.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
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
                                modifier = Modifier.size(16.dp)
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
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "导入本地立绘图片",
                            tint = CrtGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "换图",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (onOpenArtStudio != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(ObsidianHull.copy(alpha = 0.85f))
                                .border(1.dp, BrassGold, RoundedCornerShape(5.dp))
                                .clickable(onClick = onOpenArtStudio)
                                .testTag("open_art_studio_from_hero_button")
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "工坊",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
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
    HeroPortraitArtwork(
        template = template,
        haloAngle = haloAngle,
        shimmerPhase = 0.35f,
        modifier = modifier
    )
}
