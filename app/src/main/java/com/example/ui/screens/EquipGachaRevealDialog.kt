package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.data.EquipmentData
import com.example.game.model.EquipGachaRevealState
import com.example.game.model.EquipRarity
import com.example.ui.components.EquipmentArtCanvas
import com.example.ui.components.GothicActionButton
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate

@Composable
fun EquipGachaRevealDialog(
    reveal: EquipGachaRevealState,
    onDismiss: () -> Unit
) {
    val best = reveal.bestItem
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(2.dp, best.rarity.color)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WaxSealBadge(
                    text = when (best.rarity) {
                        EquipRarity.PRISMATIC -> "✦ 至臻炫彩神装降世 ✦"
                        EquipRarity.RED -> "✦ 超凡红装出货 ✦"
                        EquipRarity.ORANGE -> "✦ 传说橙装铸成 ✦"
                        else -> "✦ 军械圣殿铸造收获 ✦"
                    }
                )
                Spacer(Modifier.height(10.dp))

                // Spotlight Featured Best Item
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianHull)
                        .border(1.5.dp, best.rarity.color, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EquipmentArtCanvas(item = best, modifier = Modifier.size(72.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = best.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = best.rarity.color,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${best.rarity.label} · ${best.slot.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassBright
                        )
                        Text(
                            text = EquipmentData.formatMainStats(best),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                        best.set?.let { s ->
                            Text(
                                text = "套装：${s.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = s.themeColor
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (reveal.items.size > 1) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(reveal.items, key = { it.uid }) { eq ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(IronPanel)
                                    .padding(3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EquipmentArtCanvas(item = eq, modifier = Modifier.size(52.dp))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = eq.slot.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = eq.rarity.color,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = eq.set?.shortName ?: eq.rarity.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                GothicActionButton(
                    text = "收入旗舰军械库（共 ${reveal.items.size} 件）",
                    onClick = onDismiss,
                    isCrimson = best.rarity.ordinal >= EquipRarity.ORANGE.ordinal,
                    testTag = "equip_gacha_reveal_confirm",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
