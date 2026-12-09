package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.GameState
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CinzelDecorativeFontFamily
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.GothicXiaoWeiFontFamily
import com.example.ui.theme.IronPanel
import com.example.ui.theme.NotoSerifScFontFamily
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.Parchment
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WaxCrimson
import java.util.Locale

/**
 * Global compact number formatter (e.g. 8962068 -> 8.96M, 2627430 -> 2.63M, 12500 -> 12.5K).
 * Eliminates long raw digit overflow on upgrade buttons, stones, and HUD counters.
 */
fun formatCompactNumber(value: Long): String {
    return when {
        value >= 1_000_000_000L -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000L -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
        value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}

fun formatCompactNumber(value: Int): String = formatCompactNumber(value.toLong())

/**
 * Warship Bridge Console Recessed Slot HUD:
 * - 3D Crimson-Gold Wax Seal crest + GoldFoilText title + Cinzel Decorative DAY/VIP tag
 * - Compact GM Brass Gear neatly docked LEFT of the 货仓 button (ZERO overlap with Manpower '+')
 * - Recessed forged-iron resource console slots with subtle glowing icons & tabular Orbitron numerals
 */
@Composable
fun TopResourceHud(
    state: GameState,
    onOpenManpowerRecruit: () -> Unit = {},
    onOpenCargoHold: () -> Unit = {},
    onOpenGmPanel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0C12), Color(0xFF141822), Color(0xFF10131A))
                )
            )
            .drawBehind {
                // Bottom gilded bevel trim
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(BrassDim, BrassBright, BrassGold, BrassBright, BrassDim)
                    ),
                    start = Offset(0f, size.height - 1.5f),
                    end = Offset(size.width, size.height - 1.5f),
                    strokeWidth = 2f
                )
            }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        // Row 1: 3D Wax Seal Crest + Gold Foil Title + Compact GM Brass Gear + Cargo Hold
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                WaxSealBadge(text = "商敕", compact = true)
                Spacer(Modifier.width(7.dp))
                Column(modifier = Modifier.weight(1f)) {
                    GoldFoilText(
                        text = "星穹商敕 · 虚空拾荒录",
                        fontSize = 14.5.sp,
                        fontFamily = GothicXiaoWeiFontFamily,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "DAY ${state.serverDay} · VIP.${state.vipLevel}" +
                            if (state.goldenAquilaSkinOwned) " · 鹰徽+35%" else "",
                        fontFamily = CinzelDecorativeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        letterSpacing = 0.4.sp,
                        color = CrtGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            // Compact Brass GM Gear docked cleanly left of Cargo Hold (never blocks Manpower '+'!)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF262A34), Color(0xFF13161E)))
                    )
                    .border(1.dp, BrassGold.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenGmPanel)
                    .testTag("gm_floating_gear_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "打开 GM 策划调试器",
                    tint = BrassBright,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(Modifier.width(5.dp))

            // Persistent Cargo Hold (Backpack) button with Red Chest Dot
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF2A241E), Color(0xFF171310)))
                    )
                    .border(
                        1.2.dp,
                        if (state.totalUnopenedChests > 0) CrimsonBright else BrassGold.copy(alpha = 0.85f),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onOpenCargoHold)
                    .testTag("hud_open_cargo_button")
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "货仓",
                        fontFamily = NotoSerifScFontFamily,
                        fontSize = 11.sp,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.totalUnopenedChests > 0) {
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(CrimsonBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.totalUnopenedChests.coerceAtMost(99).toString(),
                                fontFamily = OrbitronFontFamily,
                                fontSize = 8.5.sp,
                                lineHeight = 9.5.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Row 2: 4 Recessed Console Resource Slots + Interactive Manpower Console Slot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ResourcePill(
                icon = Icons.Filled.Build,
                label = "废铁",
                value = formatCompactNumber(state.scrap),
                accent = Parchment,
                modifier = Modifier.weight(0.92f)
            )
            ResourcePill(
                icon = Icons.Filled.Shield,
                label = "陶钢",
                value = formatCompactNumber(state.ceramite),
                accent = FrostCyan,
                modifier = Modifier.weight(0.88f)
            )
            ResourcePill(
                icon = Icons.Filled.LocalFireDepartment,
                label = "燃料",
                value = formatCompactNumber(state.fuel),
                accent = FlameOrange,
                modifier = Modifier.weight(0.88f)
            )
            ResourcePill(
                icon = Icons.Filled.Diamond,
                label = "晶",
                value = formatCompactNumber(state.voidCrystals),
                accent = CrtGreen,
                modifier = Modifier.weight(0.92f)
            )
            // Manpower Console Slot with live countdown & unobstructed '+' button
            Row(
                modifier = Modifier
                    .weight(1.36f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF0A0C10), Color(0xFF171B24)))
                    )
                    .border(
                        1.1.dp,
                        if (state.manpower < 15) CrimsonBright else BrassGold.copy(alpha = 0.8f),
                        RoundedCornerShape(5.dp)
                    )
                    .clickable(onClick = onOpenManpowerRecruit)
                    .testTag("hud_manpower_button")
                    .padding(horizontal = 5.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.manpower < state.maxManpower) "兵力 ${state.nextManpowerInSec}s+1" else "兵力 已满",
                        fontFamily = ShareTechMonoFontFamily,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        color = if (state.manpower < 15) CrimsonBright else BrassBright,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.manpower}/${state.maxManpower}",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        color = if (state.manpower < 15) CrimsonBright else CrtGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(CrimsonBright, WaxCrimson, CrimsonDark)))
                        .border(0.9.dp, BrassBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", fontSize = 12.sp, lineHeight = 12.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun ResourcePill(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF090B0F), Color(0xFF151922)))
            )
            .border(1.dp, BrassDim.copy(alpha = 0.58f), RoundedCornerShape(5.dp))
            .padding(horizontal = 5.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(11.dp)
            )
        }
        Spacer(Modifier.width(3.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = NotoSerifScFontFamily,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Upgraded Baroque GothicCard — automatically wraps every panel across all screens
 * in dual-beveled metallic borders, 4-corner brass filigree brackets, and smart variant styling!
 */
@Composable
fun GothicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BrassDim,
    containerColor: Color = SteelPlate,
    variant: GothicFrameVariant? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val resolvedVariant = variant ?: when (borderColor) {
        BrassGold, BrassBright -> GothicFrameVariant.GOLDEN_HALL
        CrimsonBright, WaxCrimson -> GothicFrameVariant.CRIMSON_WAX
        Color(0xFFFF4DA6), Color(0xFFFF66E5) -> GothicFrameVariant.VELVET_LILITH
        CrtGreen -> GothicFrameVariant.CRT_TERMINAL
        else -> GothicFrameVariant.IRON_BRASS
    }
    GothicFrame(
        modifier = modifier,
        variant = resolvedVariant,
        accentOverride = if (resolvedVariant == GothicFrameVariant.IRON_BRASS && borderColor != BrassDim) borderColor else null,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun CrtTerminalBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    GothicFrame(
        modifier = modifier,
        variant = GothicFrameVariant.CRT_TERMINAL,
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
        content = content
    )
}

/**
 * Authentic 3D Crimson-Gold Wax Seal Medal Badge.
 */
@Composable
fun WaxSealBadge(
    text: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = if (compact) CircleShape else RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFFE03540), WaxCrimson, Color(0xFF4F090E))
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(listOf(BrassBright, BrassGold, Color(0xFF7D581D))),
                shape = shape
            )
            .padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 6.dp else 3.5.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GothicXiaoWeiFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 10.sp else 10.5.sp,
                letterSpacing = 0.5.sp,
                shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(0f, 1.5f), 2f)
            ),
            color = Color(0xFFFFF2D6)
        )
    }
}

/**
 * Upgraded 3D Sculpted Embossed Metallic Action Button across all screens.
 */
@Composable
fun GothicActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    enabled: Boolean = true,
    isCrimson: Boolean = false,
    isCrt: Boolean = false,
    isAmethyst: Boolean = false
) {
    val style = when {
        isAmethyst -> GothicButtonStyle.AMETHYST
        isCrimson -> GothicButtonStyle.CRIMSON
        isCrt -> GothicButtonStyle.EMERALD
        else -> GothicButtonStyle.GOLD
    }
    GothicEmbossedButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled,
        testTag = testTag
    )
}

@Composable
fun StarPipsRow(
    star: Int,
    maxStars: Int = 10,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val active = i <= star
            val color = when {
                !active -> BrassDim.copy(alpha = 0.28f)
                i >= 8 -> CrimsonBright
                i >= 6 -> FrostCyan
                i >= 3 -> BrassBright
                else -> BrassGold
            }
            Text(
                text = "★",
                fontSize = 11.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Brush.verticalGradient(GoldFoilGradientColors))
                )
                Spacer(Modifier.width(7.dp))
                GoldFoilText(
                    text = title,
                    fontSize = 15.5.sp,
                    fontFamily = GothicXiaoWeiFontFamily,
                    letterSpacing = 0.7.sp
                )
            }
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 11.dp)
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun ClickableChip(
    label: String,
    selected: Boolean,
    accent: Color = BrassGold,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.14f)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF1F232E), IronPanel))
                }
            )
            .border(
                if (selected) 1.3.dp else 1.dp,
                if (selected) accent else BrassDim.copy(alpha = 0.45f),
                RoundedCornerShape(5.dp)
            )
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = NotoSerifScFontFamily
            ),
            color = if (selected) accent else TextPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
