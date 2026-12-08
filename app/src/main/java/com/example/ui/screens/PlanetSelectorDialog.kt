package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.game.data.PlanetsData
import com.example.game.model.GameState
import com.example.game.model.PlanetConfig
import com.example.game.pixel.PixelUnitRenderer
import com.example.ui.components.GothicActionButton
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

@Composable
fun PlanetSelectorDialog(
    state: GameState,
    onSelectPlanet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianHull)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "星域星球远征选择器 (8大战区)",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright
                        )
                        Text(
                            text = "6颗纯阵营特产星 + 2颗高危混合战区 · 每5关镇守大魔/首领BOSS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("planet_selector_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭星球列表", tint = BrassBright)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PlanetsData.allPlanets, key = { it.id }) { planet ->
                        val stage = state.planetStages[planet.id] ?: 1
                        val isCurrent = state.selectedPlanetId == planet.id
                        PlanetCardRow(
                            planet = planet,
                            currentStage = stage,
                            isSelected = isCurrent,
                            onMarch = {
                                onSelectPlanet(planet.id)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanetCardRow(
    planet: PlanetConfig,
    currentStage: Int,
    isSelected: Boolean,
    onMarch: () -> Unit
) {
    val isNextBoss = currentStage % 5 == 0
    val accentColor = if (planet.isMixedWarzone) CrimsonBright else planet.factions.first().themeColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(if (isSelected) accentColor.copy(alpha = 0.14f) else IronPanel)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) CrtGreen else accentColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(7.dp)
            )
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Crisp Pixel-Art Planet Icon (FilterQuality.None)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
                    .border(1.dp, accentColor, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bmp = PixelUnitRenderer.getPixelPlanetBitmap(planet)
                    val dim = (size.minDimension * 0.82f).toInt()
                    val off = ((size.minDimension - dim) / 2f).toInt()
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(off, off),
                        dstSize = IntSize(dim, dim),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = planet.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    WaxSealBadge(
                        text = if (isNextBoss) "第${currentStage}关 BOSS!" else "第 $currentStage 关"
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (planet.isMixedWarzone) "混合战区 · ${planet.factions.size}阵营混编" else "主导阵营：${planet.factions.first().displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "特产加成：${planet.specialty.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrtGreen
                )
            }
        }

        Spacer(Modifier.height(7.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = planet.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            GothicActionButton(
                text = if (isSelected) "当前战区" else "进军此星",
                onClick = onMarch,
                isCrimson = planet.isMixedWarzone && !isSelected,
                isCrt = isSelected,
                testTag = "select_planet_${planet.id}"
            )
        }
    }
}
