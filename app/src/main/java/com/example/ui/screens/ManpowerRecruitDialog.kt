package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.game.model.GameState
import com.example.game.model.TemptationRewardKind
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IronPanel
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

/**
 * 【星区征兵署】 Manpower Recruitment & Resource Sink Modal.
 * Opened from Top HUD Manpower '+' button or automatically when launching a battle/siege with low manpower.
 */
@Composable
fun ManpowerRecruitDialog(
    state: GameState,
    onExchangeScrapStarch: () -> Unit,
    onExchangeCrystals: () -> Unit,
    onUseRecruitmentOrder: () -> Unit,
    onTriggerLilithManpowerPack: (TemptationRewardKind) -> Unit,
    onDismiss: () -> Unit
) {
    val crystalCost = 150L + state.dailyCrystalRecruitCount * 75L
    val scrapLimitLeft = (3 - state.dailyScrapRecruitCount).coerceAtLeast(0)
    val crystalLimitLeft = (5 - state.dailyCrystalRecruitCount).coerceAtLeast(0)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaxSealBadge(text = "兵力署")
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "星区征兵署 · 军团补给",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "当前兵力 ${state.manpower} / ${state.maxManpower} · 每 ${state.manpowerRegenIntervalSec}秒 恢复 +1",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("recruit_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭征兵署", tint = BrassBright)
                    }
                }

                LinearProgressIndicator(
                    progress = { (state.manpower.toFloat() / state.maxManpower.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (state.manpower < 15) CrimsonBright else CrtGreen,
                    trackColor = IronPanel
                )

                CrtTerminalBox {
                    Text(
                        text = "> 消耗规则：普通远征 -10兵力 | BOSS关 -20兵力 | 星域出征/增援 -15兵力\n> 升级【舰桥圣坛】与【合成淀粉舱】可提升兵力上限与恢复速度",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                }

                // 1. Backpack Recruitment Order
                GothicCard(borderColor = CrtGreen, contentPadding = PaddingValues(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "帝国征兵令（库存: ${state.recruitmentOrders}）",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "消耗 1 枚征兵令，立即补充 +60 兵力（可突破上限）",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        GothicActionButton(
                            text = "使用 (+60)",
                            onClick = onUseRecruitmentOrder,
                            enabled = state.recruitmentOrders > 0,
                            isCrt = true,
                            testTag = "recruit_use_order_button"
                        )
                    }
                }

                // 2. Scrap + Starch Daily Limited Exchange
                GothicCard(borderColor = BrassGold, contentPadding = PaddingValues(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "物资征募 · +30 兵力（今日余 $scrapLimitLeft/3）",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "需 5,000 废铁 + 2,000 合成淀粉（当前淀粉: ${state.starch}）",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        GothicActionButton(
                            text = "兑换",
                            onClick = onExchangeScrapStarch,
                            enabled = scrapLimitLeft > 0 && state.scrap >= 5000L && state.starch >= 2000L,
                            testTag = "recruit_exchange_scrap_button"
                        )
                    }
                }

                // 3. Void Crystals Escalating Daily Exchange
                GothicCard(borderColor = FlameOrange, contentPadding = PaddingValues(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "虚空晶急征 · +50 兵力（今日余 $crystalLimitLeft/5）",
                                style = MaterialTheme.typography.titleSmall,
                                color = FlameOrange,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "当前消耗 $crystalCost 虚空晶（随次数递增，当前 ${state.voidCrystals}）",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        GothicActionButton(
                            text = "${crystalCost}晶",
                            onClick = onExchangeCrystals,
                            enabled = crystalLimitLeft > 0 && state.voidCrystals >= crystalCost,
                            testTag = "recruit_exchange_crystal_button"
                        )
                    }
                }

                // 4. Sandbox Direct Purchase Packs -> Trigger Lilith Modal!
                Text(
                    text = "♡ 莉莉丝秘境急援特供（唤起极乐契约弹窗）",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFF79C6),
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicCard(
                        borderColor = Color(0xFFFF4DA6),
                        contentPadding = PaddingValues(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("紧急征兵礼包", style = MaterialTheme.typography.titleSmall, color = BrassBright, fontWeight = FontWeight.Bold)
                        Text("立得 300 兵力\n+ 征兵令 ×3", style = MaterialTheme.typography.labelSmall, color = Parchment)
                        Spacer(Modifier.height(6.dp))
                        GothicActionButton(
                            text = "¥6 模拟直购",
                            onClick = { onTriggerLilithManpowerPack(TemptationRewardKind.MANPOWER_PACK_6) },
                            isCrimson = true,
                            testTag = "recruit_pack_6_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    GothicCard(
                        borderColor = Color(0xFFFF66E5),
                        contentPadding = PaddingValues(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("无畏军团兵源箱", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFF66E5), fontWeight = FontWeight.Bold)
                        Text("立得 1500 兵力\n+ 永久上限 +50", style = MaterialTheme.typography.labelSmall, color = Parchment)
                        Spacer(Modifier.height(6.dp))
                        GothicActionButton(
                            text = "¥30 模拟直购",
                            onClick = { onTriggerLilithManpowerPack(TemptationRewardKind.MANPOWER_PACK_30) },
                            isCrimson = true,
                            testTag = "recruit_pack_30_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
