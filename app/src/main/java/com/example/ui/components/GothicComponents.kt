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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtBg
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.CrtGreenDim
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WaxCrimson
import java.util.Locale

fun formatCompactNumber(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
        value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}

@Composable
fun TopResourceHud(
    state: GameState,
    onOpenManpowerRecruit: () -> Unit = {},
    onOpenCargoHold: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianHull, SteelPlate)
                )
            )
            .border(BorderStroke(1.dp, BrassDim.copy(alpha = 0.7f)))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // Row 1: Title crest + Server Day + VIP + Backpack Entry (with Red Dot!)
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
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = "星穹商敕 · 虚空拾荒录",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "DAY ${state.serverDay} · VIP.${state.vipLevel}" +
                            if (state.goldenAquilaSkinOwned) " · 鹰徽+35%" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen,
                        maxLines = 1
                    )
                }
            }

            // Persistent Cargo Hold (Backpack) button with Red Chest Dot!
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(IronPanel)
                    .border(
                        1.dp,
                        if (state.totalUnopenedChests > 0) CrimsonBright else BrassGold.copy(alpha = 0.7f),
                        RoundedCornerShape(5.dp)
                    )
                    .clickable(onClick = onOpenCargoHold)
                    .testTag("hud_open_cargo_button")
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "货仓",
                        style = MaterialTheme.typography.labelSmall,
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
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Leave room on the right for floating GM gear button
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(5.dp))

        // Row 2: 4 Core Resource Counters + Interactive Manpower Bar (+ button)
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
                modifier = Modifier.weight(0.9f)
            )
            ResourcePill(
                icon = Icons.Filled.Shield,
                label = "陶钢",
                value = formatCompactNumber(state.ceramite),
                accent = FrostCyan,
                modifier = Modifier.weight(0.85f)
            )
            ResourcePill(
                icon = Icons.Filled.LocalFireDepartment,
                label = "燃料",
                value = formatCompactNumber(state.fuel),
                accent = FlameOrange,
                modifier = Modifier.weight(0.85f)
            )
            ResourcePill(
                icon = Icons.Filled.Diamond,
                label = "晶",
                value = formatCompactNumber(state.voidCrystals),
                accent = CrtGreen,
                modifier = Modifier.weight(0.9f)
            )
            // Manpower Pill with live countdown & '+' button
            Row(
                modifier = Modifier
                    .weight(1.32f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianHull.copy(alpha = 0.9f))
                    .border(
                        1.dp,
                        if (state.manpower < 15) CrimsonBright else BrassGold.copy(alpha = 0.75f),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable(onClick = onOpenManpowerRecruit)
                    .testTag("hud_manpower_button")
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.manpower < state.maxManpower) "兵力 ${state.nextManpowerInSec}s+1" else "兵力 已满",
                        fontSize = 8.5.sp,
                        lineHeight = 9.5.sp,
                        color = if (state.manpower < 15) CrimsonBright else BrassBright,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.manpower}/${state.maxManpower}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        lineHeight = 11.5.sp,
                        color = if (state.manpower < 15) CrimsonBright else CrtGreen,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(WaxCrimson),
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
            .clip(RoundedCornerShape(4.dp))
            .background(ObsidianHull.copy(alpha = 0.85f))
            .border(1.dp, BrassDim.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                lineHeight = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GothicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BrassDim,
    containerColor: Color = SteelPlate,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun CrtTerminalBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(CrtBg)
            .border(1.dp, CrtGreenDim, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        content = content
    )
}

@Composable
fun WaxSealBadge(
    text: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(if (compact) CircleShape else RoundedCornerShape(4.dp))
            .background(
                Brush.radialGradient(
                    listOf(CrimsonBright, WaxCrimson, CrimsonDark)
                )
            )
            .border(
                width = 1.dp,
                color = BrassGold.copy(alpha = 0.85f),
                shape = if (compact) CircleShape else RoundedCornerShape(4.dp)
            )
            .padding(
                horizontal = if (compact) 7.dp else 8.dp,
                vertical = if (compact) 5.dp else 3.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 9.sp else 10.sp
            ),
            color = Parchment
        )
    }
}

@Composable
fun GothicActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    enabled: Boolean = true,
    isCrimson: Boolean = false,
    isCrt: Boolean = false
) {
    val bg = when {
        !enabled -> IronPanel
        isCrimson -> WaxCrimson
        isCrt -> CrtGreenDim
        else -> BrassGold
    }
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
        isCrimson -> Parchment
        isCrt -> CrtGreen
        else -> ObsidianHull
    }
    val borderCol = when {
        !enabled -> BrassDim.copy(alpha = 0.3f)
        isCrimson -> BrassGold
        isCrt -> CrtGreen
        else -> BrassBright
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 42.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = IronPanel,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = BorderStroke(1.dp, borderCol),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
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
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 14.dp)
                        .background(BrassGold)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 9.dp)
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
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else IronPanel)
            .border(
                1.dp,
                if (selected) accent else BrassDim.copy(alpha = 0.4f),
                RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
