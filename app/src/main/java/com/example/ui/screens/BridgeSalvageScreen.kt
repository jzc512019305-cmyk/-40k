package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.data.EquipmentData
import com.example.game.data.HeroCatalog
import com.example.game.model.CabinType
import com.example.game.model.EquipRarity
import com.example.game.model.GameState
import com.example.game.model.HeroTemplate
import com.example.game.viewmodel.ProductionRates
import com.example.ui.components.BridgeFlagshipStage
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GoldFoilText
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.GothicFrameVariant
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IronPanel
import com.example.ui.theme.NotoSerifScFontFamily
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

@Composable
fun BridgeSalvageScreen(
    state: GameState,
    rates: ProductionRates,
    cabinBonusProvider: (CabinType) -> Int,
    cabinCostProvider: (CabinType, Int) -> Pair<Long, Long>,
    onSalvageCollected: (Int, Boolean) -> String,
    onUpgradeCabin: (CabinType) -> Unit,
    onForgeEquip: (count: Int) -> Unit,
    onToggleAutoForge: () -> Unit,
    onSelectAutoSmeltThreshold: (EquipRarity) -> Unit,
    onAssignHero: (CabinType, String?) -> Unit,
    onOpenShipDock: () -> Unit,
    onAiGenerateActiveShipArt: () -> Unit,
    onQuickNavigateSupply: () -> Unit,
    onSelectPreferSkin: (Boolean) -> Unit,
    onUpdateShipPhotoScale: (Float) -> Unit,
    onToggleShipBlackBlend: (Boolean) -> Unit,
    onUploadFlagshipArt: (artKey: String, uri: Uri) -> Unit,
    onSetFlagshipArtUrl: (artKey: String, url: String) -> Unit,
    onResetFlagshipArt: (artKey: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var assigningCabin by remember { mutableStateOf<CabinType?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        // Upper Half (~45%): Turn 7 Real HD Flagship 3-Layer Spatial Stage (Zero Wireframe!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f)
        ) {
            BridgeFlagshipStage(
                state = state,
                onSalvageCollected = onSalvageCollected,
                onSelectPreferSkin = onSelectPreferSkin,
                onUpdateShipPhotoScale = onUpdateShipPhotoScale,
                onToggleShipBlackBlend = onToggleShipBlackBlend,
                onUploadFlagshipArt = onUploadFlagshipArt,
                onSetFlagshipArtUrl = onSetFlagshipArtUrl,
                onResetFlagshipArt = onResetFlagshipArt,
                onOpenShipDock = onOpenShipDock,
                onAiGenerateActiveShipArt = onAiGenerateActiveShipArt,
                onQuickNavigateSupply = onQuickNavigateSupply
            )
        }

        // Lower Half (~55%): CRT Production Telemetry + 6 Progressive Cabins & Hero Garrison
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f)
                .background(ObsidianHull),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                CrtTerminalBox {
                    Text(
                        text = String.format(
                            "产量 // 废铁 +%.1f/s | 陶钢 +%.1f/s | 燃料 +%.1f/s | 淀粉 +%.1f/s",
                            rates.scrapPerSec, rates.ceramitePerSec, rates.fuelPerSec, rates.starchPerSec
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                    Text(
                        text = "8槽军械库: ${state.equipments.size} 件 | 强化石: ${formatCompactNumber(state.starforgeStones)} | 全局倍率 x${String.format("%.2f", rates.globalMultiplier)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                }
            }

            item {
                SectionHeader(
                    title = "舰体六大递进舱室 & 装备锻造炉",
                    subtitle = "委任英雄激活【2技能效率】· 升级【装备锻造炉】解锁橙/红/炫彩神装锻造概率"
                )
            }

            items(CabinType.entries, key = { it.name }) { cabinType ->
                val cabinState = state.cabins[cabinType]
                val level = cabinState?.level ?: 1
                val assignedHeroId = cabinState?.assignedHeroId
                val assignedTemplate = assignedHeroId?.let { HeroCatalog.heroById[it] }
                val bonusPct = cabinBonusProvider(cabinType)
                val (scrapCost, ceramiteCost) = cabinCostProvider(cabinType, level)

                CabinCard(
                    type = cabinType,
                    level = level,
                    state = state,
                    assignedHeroName = assignedTemplate?.name,
                    isPreferredMatch = assignedTemplate?.preferredCabin == cabinType,
                    bonusPct = bonusPct,
                    scrapCost = scrapCost,
                    ceramiteCost = ceramiteCost,
                    canAfford = state.scrap >= scrapCost && state.ceramite >= ceramiteCost,
                    onUpgrade = { onUpgradeCabin(cabinType) },
                    onAssignClick = { assigningCabin = cabinType },
                    onForgeEquip = if (cabinType == CabinType.GEAR_FOUNDRY) onForgeEquip else null,
                    onToggleAutoForge = if (cabinType == CabinType.GEAR_FOUNDRY) onToggleAutoForge else null,
                    onSelectAutoSmeltThreshold = if (cabinType == CabinType.GEAR_FOUNDRY) onSelectAutoSmeltThreshold else null
                )
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }

    assigningCabin?.let { targetCabin ->
        HeroGarrisonDialog(
            cabinType = targetCabin,
            state = state,
            onAssign = { heroId ->
                onAssignHero(targetCabin, heroId)
                assigningCabin = null
            },
            onDismiss = { assigningCabin = null }
        )
    }
}

@Composable
private fun CabinCard(
    type: CabinType,
    level: Int,
    state: GameState,
    assignedHeroName: String?,
    isPreferredMatch: Boolean,
    bonusPct: Int,
    scrapCost: Long,
    ceramiteCost: Long,
    canAfford: Boolean,
    onUpgrade: () -> Unit,
    onAssignClick: () -> Unit,
    onForgeEquip: ((Int) -> Unit)? = null,
    onToggleAutoForge: (() -> Unit)? = null,
    onSelectAutoSmeltThreshold: ((EquipRarity) -> Unit)? = null
) {
    val variant = when (type) {
        CabinType.BRIDGE_SANCTUM -> GothicFrameVariant.GOLDEN_HALL
        CabinType.GEAR_FOUNDRY -> GothicFrameVariant.CRIMSON_WAX
        else -> GothicFrameVariant.IRON_BRASS
    }
    val upgradeText = buildString {
        append("升级 (")
        append(formatCompactNumber(scrapCost))
        append("铁")
        if (ceramiteCost > 0L) {
            append("/")
            append(formatCompactNumber(ceramiteCost))
            append("钢")
        }
        append(")")
    }

    GothicCard(
        variant = variant,
        borderColor = if (type == CabinType.GEAR_FOUNDRY) FlameOrange else BrassDim,
        contentPadding = PaddingValues(11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(IronPanel)
                    .border(
                        1.dp,
                        if (type == CabinType.GEAR_FOUNDRY) FlameOrange.copy(alpha = 0.8f) else BrassGold.copy(alpha = 0.7f),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (type == CabinType.GEAR_FOUNDRY) Icons.Filled.PrecisionManufacturing else Icons.Filled.Build,
                    contentDescription = type.displayName,
                    tint = if (type == CabinType.GEAR_FOUNDRY) FlameOrange else BrassBright,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Lv.$level",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrtGreen
                    )
                }
                Text(
                    text = "${type.subtitle} (${type.resourceLabel})",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }
            GothicActionButton(
                text = upgradeText,
                onClick = onUpgrade,
                enabled = canAfford,
                testTag = "upgrade_cabin_${type.name.lowercase()}"
            )
        }

        Spacer(Modifier.height(9.dp))

        // Hero Garrison Slot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(IronPanel)
                .border(
                    1.dp,
                    if (isPreferredMatch) CrtGreen else BrassDim.copy(alpha = 0.55f),
                    RoundedCornerShape(5.dp)
                )
                .clickable(onClick = onAssignClick)
                .testTag("assign_cabin_${type.name.lowercase()}")
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = "委任英雄",
                tint = if (assignedHeroName != null) CrtGreen else BrassGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (assignedHeroName != null) {
                    "驻守: $assignedHeroName (+$bonusPct%" + (if (isPreferredMatch) " 专精" else "") + ")"
                } else {
                    "点击委任英雄 · 激活2技能生产加成"
                },
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                color = if (assignedHeroName != null) CrtGreen else Parchment
            )
        }

        // Reworked 8-Slot x 7-Rarity Equipment Forge Panel inside GEAR_FOUNDRY!
        if (onForgeEquip != null && onToggleAutoForge != null && onSelectAutoSmeltThreshold != null) {
            Spacer(Modifier.height(10.dp))
            val odds = remember(level) { EquipmentData.forgeOddsForLevel(level) }
            val tierBanner = when {
                level >= 26 -> "Lv.26+ 至臻阶 · 已解锁【炫彩至臻】锻造概率！"
                level >= 16 -> "Lv.16~25 超凡阶 · 已解锁【红色超凡套装】（26级开炫彩）"
                level >= 6 -> "Lv.6~15 传说阶 · 已解锁【橙色传说套装】（16级开红装）"
                else -> "Lv.1~5 启航阶 · 白/绿/蓝为主（6级解锁橙色传说套装）"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull.copy(alpha = 0.88f))
                    .border(1.dp, FlameOrange.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "⚒ 新版 8槽×7品级军械锻造炉 · 副产星铸强化石",
                    style = MaterialTheme.typography.labelLarge,
                    color = FlameOrange,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tierBanner,
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                    color = BrassBright
                )

                // Segmented 7-Rarity Probability Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(IronPanel)
                ) {
                    EquipRarity.entries.forEach { r ->
                        val pct = odds[r] ?: 0f
                        if (pct > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(pct)
                                    .fillMaxSize()
                                    .background(r.color)
                            )
                        }
                    }
                }

                // Odds Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EquipRarity.entries.forEach { r ->
                        val pct = odds[r] ?: 0f
                        if (pct > 0f) {
                            Text(
                                text = "${r.shortLabel}${"%.0f".format(pct)}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = r.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1x and 10x Forge Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "锻造 ×1 (180铁/45钢)",
                        onClick = { onForgeEquip(1) },
                        testTag = "forge_equip_1x_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "⚡ 连续锻造 ×10",
                        onClick = { onForgeEquip(10) },
                        isCrimson = true,
                        testTag = "forge_equip_10x_button",
                        modifier = Modifier.weight(1.1f)
                    )
                }

                // Auto-Forge + Auto-Smelt (Bound to ¥68 Monthly Card)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    ) {
                        Text(
                            text = if (state.autoForgeMonthCardOwned) {
                                if (state.autoForgeEnabled) "✓ 自动锻造+自动熔炼运行中（每4秒）" else "高阶月卡已激活 · 可一键托管锻造"
                            } else {
                                "🔒 自动锻造 + 自动熔炼低品装备（¥68 高级月卡）"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                            color = if (state.autoForgeEnabled) CrtGreen else Color(0xFFFF79C6),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GothicActionButton(
                        text = when {
                            !state.autoForgeMonthCardOwned -> "¥68 解锁托管"
                            state.autoForgeEnabled -> "暂停自动"
                            else -> "开启自动"
                        },
                        onClick = onToggleAutoForge,
                        isCrt = state.autoForgeEnabled,
                        isCrimson = !state.autoForgeMonthCardOwned,
                        testTag = "toggle_auto_forge_button"
                    )
                }

                if (state.autoForgeMonthCardOwned) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("自动熔炼阈值:", style = MaterialTheme.typography.labelSmall, color = Parchment)
                        listOf(EquipRarity.WHITE, EquipRarity.GREEN, EquipRarity.BLUE, EquipRarity.PURPLE).forEach { r ->
                            ClickableChip(
                                label = "${r.shortLabel}及以下",
                                selected = state.autoSmeltBelowRarity == r,
                                accent = r.color,
                                onClick = { onSelectAutoSmeltThreshold(r) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGarrisonDialog(
    cabinType: CabinType,
    state: GameState,
    onAssign: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ownedHeroes = HeroCatalog.heroes
        .filter { state.heroes[it.id]?.owned == true }
        .sortedWith(
            compareByDescending<HeroTemplate> { it.preferredCabin == cabinType }
                .thenByDescending { it.rarity.ordinal }
        )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                GoldFoilText(
                    text = "委任进驻 · ${cabinType.displayName}",
                    fontSize = 16.sp,
                    fontFamily = NotoSerifScFontFamily
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "已优先置顶专精英雄（触发 100% 生产2技能倍率）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ownedHeroes, key = { it.id }) { template ->
                        val inst = state.heroes[template.id]!!
                        val isMatch = template.preferredCabin == cabinType
                        val pct = if (isMatch) template.cabinBonusPerStarPct * inst.star
                        else (template.cabinBonusPerStarPct * inst.star * 0.45f).toInt()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(IronPanel)
                                .border(
                                    1.dp,
                                    if (isMatch) CrtGreen else BrassDim,
                                    RoundedCornerShape(5.dp)
                                )
                                .clickable { onAssign(template.id) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${template.name} (${inst.star}★)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = template.rarity.color
                                    )
                                    if (isMatch) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "专精匹配",
                                            tint = CrtGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = template.skills[1].description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "+$pct%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isMatch) CrtGreen else BrassGold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "撤回驻守",
                        onClick = { onAssign(null) },
                        isCrimson = true,
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "取消",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
