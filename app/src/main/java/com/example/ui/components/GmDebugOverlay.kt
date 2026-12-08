package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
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
import com.example.game.model.GameState
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtBg
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.CrtGreenDim
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

@Composable
fun GmFloatingGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(ObsidianHull.copy(alpha = 0.68f))
            .border(1.dp, CrtGreen.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick)
            .testTag("gm_floating_gear_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = "打开 GM 策划调试器",
            tint = CrtGreen.copy(alpha = 0.85f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun GmDebugDialog(
    state: GameState,
    onDismiss: () -> Unit,
    onGrantResources: () -> Unit,
    onGrantPullTickets100: () -> Unit,
    onUnlockAll30Heroes: () -> Unit,
    onAddAllEnemyKills: (Int) -> Unit,
    onGrantUniversalShards200: () -> Unit,
    onSetServerDay: (Int) -> Unit,
    onTriggerStarPopup: () -> Unit,
    onResetSave: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, CrtGreen)
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "GM 策划调试终端 // COGITATOR v2",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrtGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Day ${state.serverDay} · 抽券:${state.pullTickets} · 精粹:${state.warrantEssence} · 累充¥${state.totalSimulatedSpendRmb}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("gm_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "关闭 GM 调试器",
                            tint = CrtGreen
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                CrtTerminalBox {
                    val ownedCnt = state.heroes.values.count { it.owned }
                    Text(
                        text = "> [STATUS] 英雄 $ownedCnt/30 | 机仆=${if (state.isAutoServitorActive) "ON" else "OFF"} | 50抽保底=${state.gachaPityCount}/50",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "1. 核心资源 / 抽卡券 / 万能碎片测试包",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "+25K铁 / +8K钢 / +12K晶 / +2K精粹 / 全英雄+120片",
                    onClick = onGrantResources,
                    isCrt = true,
                    testTag = "gm_grant_resources_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "赠予 100 抽券",
                        onClick = onGrantPullTickets100,
                        isCrimson = true,
                        testTag = "gm_grant_tickets_100",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "各色万能碎片 +200",
                        onClick = onGrantUniversalShards200,
                        testTag = "gm_grant_universal_200",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "2. 30英雄图鉴 & 30敌人炫彩图鉴一键验证",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "全图鉴 30 英雄一键解锁（测试编队与金红大招）",
                    onClick = onUnlockAll30Heroes,
                    testTag = "gm_unlock_all_30_heroes",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "全30敌人击杀 +60",
                        onClick = { onAddAllEnemyKills(60) },
                        isCrt = true,
                        testTag = "gm_kills_plus_60",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "全30敌人 +500 (炫彩)",
                        onClick = { onAddAllEnemyKills(500) },
                        isCrimson = true,
                        testTag = "gm_kills_plus_500",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "3. 开服商业化节奏切换",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClickableChip(
                        label = "第1天 启航",
                        selected = state.serverDay == 1,
                        accent = CrtGreen,
                        onClick = { onSetServerDay(1) },
                        testTag = "gm_day_1"
                    )
                    ClickableChip(
                        label = "第6天 卡修斯",
                        selected = state.serverDay == 6,
                        accent = CrimsonBright,
                        onClick = { onSetServerDay(6) },
                        testTag = "gm_day_6"
                    )
                    ClickableChip(
                        label = "第8天 蓝波池",
                        selected = state.serverDay == 8,
                        accent = BrassGold,
                        onClick = { onSetServerDay(8) },
                        testTag = "gm_day_8"
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "4. 触发弹窗 & 存档控制",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "触发升星弹窗礼包",
                        onClick = onTriggerStarPopup,
                        testTag = "gm_trigger_popup_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "重置本地存档",
                        onClick = onResetSave,
                        isCrimson = true,
                        testTag = "gm_reset_save_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CrtBg, RoundedCornerShape(4.dp))
                        .border(1.dp, CrtGreenDim, RoundedCornerShape(4.dp))
                        .padding(6.dp)
                ) {
                    Text(
                        text = "提示：所有付费按钮均为【沙盒模拟支付】，不会产生真实扣费。",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
