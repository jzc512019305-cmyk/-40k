package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.Parchment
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
    onSummonLilithPopup: () -> Unit,
    onOpenArtStudio: () -> Unit,
    onUnlockAllShipsAndSkins: () -> Unit,
    onUnlockWarpAndSweep50: () -> Unit,
    onGrantAll4FullSets32: () -> Unit,
    onFillManpowerAndOrders20: () -> Unit,
    onJumpPlanetStage: (Int) -> Unit,
    onGrantAllChests3: () -> Unit,
    onLiberateCurrentSector: () -> Unit,
    onTrigger5WarRounds: () -> Unit,
    onGrantFullPrismatic8Set: () -> Unit,
    onGrantRandom30Equipments: () -> Unit,
    onImportPortraitMappingJson: (String) -> Unit,
    onCustomTemptressPicked: (String?) -> Unit,
    onSetServerDay: (Int) -> Unit,
    onTriggerStarPopup: () -> Unit,
    onResetSave: () -> Unit
) {
    var showJsonImportDialog by remember { mutableStateOf(false) }

    val lilithPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onCustomTemptressPicked(uri.toString())
    }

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
                            text = "GM 策划调试终端 // COGITATOR v5",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrtGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "战舰:${state.ownedShipIds.size}/6 · 船皮:${state.ownedSkinIds.size}/4 · 扫荡券:${state.sweepTickets} · 兵力:${state.manpower}/${state.maxManpower}",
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
                    val warpStatus = if (state.hasWarpPrivilege) "已激活" else "未激活"
                    Text(
                        text = "> [v5] 英雄 $ownedCnt/30 | 装备 ${state.equipments.size}件 | 曲速:$warpStatus | 资产库 ${state.customArtPaths.size}图",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                }

                Spacer(Modifier.height(10.dp))

                // NEW Section V5: Warships + Skins, Warp/Sweep, 4 Full Sets
                Text(
                    text = "★ 第五轮核心验证：6战舰4船皮 / 曲速扫荡 / 全4套32件神装",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "⚓ 一键解锁全部 6 艘战舰 + 4 款船皮（含圣天荣耀级）",
                    onClick = onUnlockAllShipsAndSkins,
                    isCrimson = true,
                    testTag = "gm_unlock_all_ships_skins",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "⚡ 曲速特权 + 扫荡券×50",
                        onClick = onUnlockWarpAndSweep50,
                        isCrt = true,
                        testTag = "gm_unlock_warp_sweep50",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "✦ 发放4大套装全套(32件)",
                        onClick = onGrantAll4FullSets32,
                        testTag = "gm_grant_all4_sets_32",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Section V4: Art Studio, Manpower, Milestones, Chests, 3-Sector SLG
                Text(
                    text = "★ 第四轮核心验证：立绘工坊 / 兵力 / 里程碑 / 开箱 / 多星区混战",
                    style = MaterialTheme.typography.labelMedium,
                    color = CrtGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "✦ 打开【高清立绘工坊】(批量上传 / 莉莉丝 / 30英雄 / Prompt)",
                    onClick = {
                        onDismiss()
                        onOpenArtStudio()
                    },
                    isCrt = true,
                    testTag = "gm_open_art_studio",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "兵力全满 + 征兵令×20",
                        onClick = onFillManpowerAndOrders20,
                        isCrt = true,
                        testTag = "gm_fill_manpower_orders",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "货仓塞入全宝箱×3",
                        onClick = onGrantAllChests3,
                        isCrimson = true,
                        testTag = "gm_grant_all_chests_3",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "当前星球直跳49关",
                        onClick = { onJumpPlanetStage(49) },
                        testTag = "gm_jump_stage_49",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "当前星球直跳99关",
                        onClick = { onJumpPlanetStage(99) },
                        testTag = "gm_jump_stage_99",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "一键解放当前星区",
                        onClick = onLiberateCurrentSector,
                        isCrt = true,
                        testTag = "gm_liberate_sector",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "触发5轮势力大混战",
                        onClick = onTrigger5WarRounds,
                        isCrimson = true,
                        testTag = "gm_trigger_5_war_rounds",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Section 0: Lilith Temptation & 8-Slot Prismatic Gear
                Text(
                    text = "★ 炫彩 8 槽套装 / 莉莉丝弹窗 / 批量立绘",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFF79C6)
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "♡ 召唤【靡音妖姬·莉莉丝】诱惑弹窗 ♡",
                    onClick = onSummonLilithPopup,
                    isCrimson = true,
                    testTag = "gm_summon_lilith_popup",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "✦ 发放 8 槽全套炫彩神装 + 10万强化石",
                    onClick = onGrantFullPrismatic8Set,
                    isCrt = true,
                    testTag = "gm_grant_prismatic_8set",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GothicActionButton(
                        text = "随机发30件装备",
                        onClick = onGrantRandom30Equipments,
                        testTag = "gm_grant_random_30_equip",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "导入立绘映射JSON",
                        onClick = { showJsonImportDialog = true },
                        testTag = "gm_import_portrait_json",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                GothicActionButton(
                    text = "更换【莉莉丝】高清本地立绘",
                    onClick = {
                        lilithPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    testTag = "gm_pick_lilith_portrait",
                    modifier = Modifier.fillMaxWidth()
                )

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
                        text = "触发升星莉莉丝弹窗",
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

    if (showJsonImportDialog) {
        PortraitMappingJsonDialog(
            onImport = { json ->
                onImportPortraitMappingJson(json)
                showJsonImportDialog = false
            },
            onDismiss = { showJsonImportDialog = false }
        )
    }
}

@Composable
private fun PortraitMappingJsonDialog(
    onImport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var jsonText by remember {
        mutableStateOf(
            "{\n  \"tielong\": \"\",\n  \"cassius\": \"\",\n  \"lilith\": \"\"\n}"
        )
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("批量导入立绘映射 JSON", style = MaterialTheme.typography.titleMedium, color = BrassBright)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "填入英雄 ID（如 tielong / gore / valdor）或 \"lilith\" 对应的图片 URL / URI，一键批量替换立绘。",
                    style = MaterialTheme.typography.labelSmall,
                    color = Parchment
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("portrait_json_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrtGreen,
                        unfocusedBorderColor = BrassGold,
                        focusedTextColor = CrtGreen,
                        unfocusedTextColor = Parchment
                    ),
                    textStyle = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "取消",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "解析并批量替换",
                        onClick = { onImport(jsonText) },
                        isCrt = true,
                        testTag = "portrait_json_apply_button",
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
    }
}
