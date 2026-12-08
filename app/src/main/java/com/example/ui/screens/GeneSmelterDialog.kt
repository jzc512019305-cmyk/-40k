package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.game.data.HeroesData
import com.example.game.model.GameState
import com.example.game.model.HeroRarity
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.IronPanel
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

@Composable
fun GeneSmelterDialog(
    state: GameState,
    onSmeltByRarity: (HeroRarity) -> Unit,
    onExchangeUniversal: (HeroRarity, Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "基因熔炼炉 · 五阶万能转化",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright
                        )
                        Text(
                            text = "分解多余英雄碎片 → 商敕精粹 → 兑换高阶万能碎片",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("smelter_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭熔炼炉", tint = BrassBright)
                    }
                }

                Spacer(Modifier.height(8.dp))

                CrtTerminalBox {
                    Text(
                        text = "> 当前【商敕精粹】：${state.warrantEssence}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrtGreen
                    )
                    Text(
                        text = "万能库存：蓝×${state.universalShards[HeroRarity.BLUE] ?: 0} | 紫×${state.universalShards[HeroRarity.PURPLE] ?: 0} | 金×${state.universalShards[HeroRarity.GOLD] ?: 0} | 红×${state.universalShards[HeroRarity.RED] ?: 0}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "一、一键分解多余英雄碎片（保留未满星金卡安全余量）",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(HeroRarity.GREEN, HeroRarity.BLUE, HeroRarity.PURPLE, HeroRarity.GOLD).forEach { rarity ->
                        val smeltableCount = HeroesData.allHeroes
                            .filter { it.rarity == rarity }
                            .sumOf { t ->
                                val inst = state.heroes[t.id]
                                if (inst == null || !inst.owned) 0
                                else {
                                    val keep = if (rarity == HeroRarity.GOLD && inst.star < 10) 10 else 0
                                    (inst.shards - keep).coerceAtLeast(0)
                                }
                            }
                        val potentialEssence = smeltableCount * rarity.smeltEssence

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(IronPanel)
                                .border(1.dp, rarity.color.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rarity.label}（单价 ${rarity.smeltEssence} 精粹）",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = rarity.color,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "可分解 $smeltableCount 片 → 预计 +$potentialEssence 精粹",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                            GothicActionButton(
                                text = "一键熔炼",
                                onClick = { onSmeltByRarity(rarity) },
                                enabled = smeltableCount > 0,
                                testTag = "smelt_btn_${rarity.name.lowercase()}"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "二、精粹向上兑换万能碎片（英雄升星时自动抵扣补足）",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(HeroRarity.BLUE, HeroRarity.PURPLE, HeroRarity.GOLD, HeroRarity.RED).forEach { target ->
                        val cost = target.universalCost ?: return@forEach
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(IronPanel)
                                .border(1.dp, target.color.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${target.shortLabel}阶万能碎片（$cost 精粹/片）",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = target.color,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "当前拥有：${state.universalShards[target] ?: 0} 片",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                GothicActionButton(
                                    text = "换×1",
                                    onClick = { onExchangeUniversal(target, 1) },
                                    enabled = state.warrantEssence >= cost,
                                    isCrt = true,
                                    testTag = "exchange_uni_1_${target.name.lowercase()}"
                                )
                                GothicActionButton(
                                    text = "换×5",
                                    onClick = { onExchangeUniversal(target, 5) },
                                    enabled = state.warrantEssence >= cost * 5L,
                                    isCrimson = target == HeroRarity.RED || target == HeroRarity.GOLD,
                                    testTag = "exchange_uni_5_${target.name.lowercase()}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
