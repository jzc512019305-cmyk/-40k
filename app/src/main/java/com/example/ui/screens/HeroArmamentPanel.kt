package com.example.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.data.EquipmentData
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroTemplate
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.EquipmentArtCanvas
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.HeroPortraitThumb
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaxSealBadge
import com.example.ui.components.formatCompactNumber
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

/**
 * 8-Slot Equipment Assembly Panel arranged 4-Left / Center Hero Portrait / 4-Right.
 * Supports one-tap equip best, one-tap upgrade all 8 slots, one-tap dismantle <Purple,
 * set bonus highlighting (2/4/6/8), and detailed slot inspection/upgrade dialog.
 */
@Composable
fun HeroArmamentPanel(
    template: HeroTemplate,
    instance: HeroInstance,
    state: GameState,
    heroPower: Int,
    onOneTapEquipBest: () -> Unit,
    onOneTapUpgradeAll8: () -> Unit,
    onOneTapDismantleLow: () -> Unit,
    onEquipItem: (equipUid: String) -> Unit,
    onUnequipItem: (equipUid: String) -> Unit,
    onUpgradeEquipOne: (equipUid: String) -> Unit,
    onUpgradeEquipMax: (equipUid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedSlot by remember { mutableStateOf<EquipSlot?>(null) }

    val wornBySlot = remember(state.equipments, template.id) {
        state.equipments
            .filter { it.equippedHeroId == template.id }
            .associateBy { it.slot }
    }
    val bonuses = remember(state.equipments, template.id) {
        EquipmentData.computeHeroEquipBonuses(template.id, state.equipments)
    }

    val leftSlots = remember { EquipSlot.entries.filter { it.isLeftColumn } }
    val rightSlots = remember { EquipSlot.entries.filter { !it.isLeftColumn } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Top One-Tap QoL Action Bar + Stones Counter
        GothicCard(borderColor = BrassGold, contentPadding = PaddingValues(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "总战力：${formatCompactNumber(heroPower)} (装+${formatCompactNumber(bonuses.equipPowerScore)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrtGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "星铸强化石：${formatCompactNumber(state.starforgeStones)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GothicActionButton(
                    text = "一键穿戴最强",
                    onClick = onOneTapEquipBest,
                    enabled = instance.owned,
                    isCrt = true,
                    testTag = "equip_one_tap_best",
                    modifier = Modifier.weight(1f)
                )
                GothicActionButton(
                    text = "8槽一键升级",
                    onClick = onOneTapUpgradeAll8,
                    enabled = instance.owned && wornBySlot.isNotEmpty(),
                    isCrimson = true,
                    testTag = "equip_one_tap_upgrade_all",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            GothicActionButton(
                text = "一键分解紫以下多余装备 (换星铸强化石)",
                onClick = onOneTapDismantleLow,
                testTag = "equip_one_tap_dismantle_low",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Signature 4-Left | Center Hero Portrait | 4-Right 8-Slot Showcase
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(312.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left 4 Slots (HEAD, CHEST, HANDS, LEGS)
            Column(
                modifier = Modifier.width(74.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                leftSlots.forEach { slot ->
                    EquipSlotBox(
                        slot = slot,
                        equipped = wornBySlot[slot],
                        onClick = { inspectedSlot = slot }
                    )
                }
            }

            // Center Full Hero Portrait Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianHull)
                    .border(2.dp, template.rarity.color, RoundedCornerShape(10.dp))
            ) {
                HeroPortraitThumb(
                    template = template,
                    customPortraitUri = instance.customPortraitUri,
                    haloAngle = 25f,
                    shimmerPhase = 0.4f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(ObsidianHull.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = template.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "已穿戴 ${wornBySlot.size}/8 槽 · 点击任意装备槽强化/更换",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CrtGreen,
                            maxLines = 1
                        )
                    }
                }
            }

            // Right 4 Slots (CLOAK, WEAPON, ARMOR, BANNER)
            Column(
                modifier = Modifier.width(74.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rightSlots.forEach { slot ->
                    EquipSlotBox(
                        slot = slot,
                        equipped = wornBySlot[slot],
                        onClick = { inspectedSlot = slot }
                    )
                }
            }
        }

        // 3. Aggregated Combat Bonuses CRT Readout
        CrtTerminalBox {
            Text(
                text = "> [军械总加成] 生命+${bonuses.flatHp}(+${"%.0f".format(bonuses.hpPct)}%) · 攻击+${bonuses.flatAtk}(+${"%.0f".format(bonuses.atkPct)}%) · 护甲+${bonuses.flatDef}(+${"%.0f".format(bonuses.defPct)}%)",
                style = MaterialTheme.typography.labelSmall,
                color = CrtGreen
            )
            Text(
                text = "> 暴击+${"%.1f".format(bonuses.critRatePct)}% · 暴伤+${"%.0f".format(bonuses.critDmgPct)}% · 攻速+${"%.1f".format(bonuses.speedPct)}% · 破甲+${"%.0f".format(bonuses.armorPenPct)}% · 吸血+${"%.0f".format(bonuses.lifestealPct)}% · 初能+${bonuses.initEnergy.toInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = BrassBright
            )
        }

        // 4. Active 4-Set Tier Progress (2 / 4 / 6 / 8 Pieces)
        SectionHeader(
            title = "套装共鸣效果（2 / 4 / 6 / 8 件阶梯激活）",
            subtitle = "紫品以上必带套装 · 8件炫彩苍穹至尊享全队终伤+50%与打捞翻倍"
        )
        EquipSet.entries.forEach { set ->
            val count = bonuses.setCounts[set] ?: 0
            GothicCard(
                borderColor = if (count >= 2) set.themeColor else BrassDim.copy(alpha = 0.35f),
                contentPadding = PaddingValues(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = set.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (count >= 2) set.themeColor else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    WaxSealBadge(text = "已激活 $count / 8 件")
                }
                Spacer(Modifier.height(4.dp))
                SetTierLine(set.bonus2Desc, active = count >= 2, accent = set.themeColor)
                SetTierLine(set.bonus4Desc, active = count >= 4, accent = set.themeColor)
                SetTierLine(set.bonus6Desc, active = count >= 6, accent = set.themeColor)
                SetTierLine(set.bonus8Desc, active = count >= 8, accent = set.themeColor)
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    // Slot Inspection / Upgrade / Swap Dialog
    inspectedSlot?.let { slot ->
        val currentEquipped = state.equipments.find { it.equippedHeroId == template.id && it.slot == slot }
        val bagCandidates = state.equipments
            .filter { it.slot == slot && it.equippedHeroId != template.id }
            .sortedByDescending { EquipmentData.itemPowerScore(it) }

        EquipmentSlotDetailDialog(
            slot = slot,
            equipped = currentEquipped,
            bagCandidates = bagCandidates,
            setCounts = bonuses.setCounts,
            starforgeStones = state.starforgeStones,
            heroOwned = instance.owned,
            onUpgradeOne = { uid -> onUpgradeEquipOne(uid) },
            onUpgradeMax = { uid -> onUpgradeEquipMax(uid) },
            onEquip = { uid -> onEquipItem(uid) },
            onUnequip = { uid -> onUnequipItem(uid) },
            onDismiss = { inspectedSlot = null }
        )
    }
}

@Composable
private fun EquipSlotBox(
    slot: EquipSlot,
    equipped: EquipmentItem?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clickable(onClick = onClick)
            .testTag("equip_slot_${slot.name.lowercase()}")
    ) {
        EquipmentArtCanvas(
            slot = slot,
            rarity = equipped?.rarity,
            set = equipped?.set,
            modifier = Modifier.fillMaxSize()
        )
        // Top-left slot tag
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(3.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(ObsidianHull.copy(alpha = 0.80f))
                .padding(horizontal = 3.dp, vertical = 1.dp)
        ) {
            Text(
                text = slot.shortName,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = equipped?.rarity?.color ?: TextSecondary,
                fontWeight = FontWeight.Bold
            )
        }
        // Bottom-right Level or Empty indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(3.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(ObsidianHull.copy(alpha = 0.85f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = if (equipped != null) "+${equipped.level}" else "空槽",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (equipped != null) CrtGreen else BrassDim,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SetTierLine(text: String, active: Boolean, accent: androidx.compose.ui.graphics.Color) {
    Text(
        text = if (active) "✦ $text [已生效]" else "• $text",
        style = MaterialTheme.typography.labelSmall,
        color = if (active) accent else TextSecondary.copy(alpha = 0.65f),
        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
    )
}

@Composable
private fun EquipmentSlotDetailDialog(
    slot: EquipSlot,
    equipped: EquipmentItem?,
    bagCandidates: List<EquipmentItem>,
    setCounts: Map<EquipSet, Int>,
    starforgeStones: Long,
    heroOwned: Boolean,
    onUpgradeOne: (String) -> Unit,
    onUpgradeMax: (String) -> Unit,
    onEquip: (String) -> Unit,
    onUnequip: (String) -> Unit,
    onDismiss: () -> Unit
) {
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
            border = BorderStroke(1.5.dp, equipped?.rarity?.color ?: BrassGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(slot.displayName, style = MaterialTheme.typography.titleMedium, color = BrassBright)
                        Text("主属性方向：${slot.mainStatLabel} · 强化石：$starforgeStones", style = MaterialTheme.typography.labelSmall, color = CrtGreen)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭", tint = BrassBright)
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (equipped != null) {
                    val cost = EquipmentData.upgradeCostStones(equipped.rarity, equipped.level)
                    val atMax = equipped.level >= equipped.rarity.maxLevel
                    GothicCard(borderColor = equipped.rarity.color, contentPadding = PaddingValues(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EquipmentArtCanvas(item = equipped, modifier = Modifier.size(96.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${equipped.name}  Lv.${equipped.level}/${equipped.rarity.maxLevel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = equipped.rarity.color,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${equipped.rarity.label} · 装备战力 ${EquipmentData.itemPowerScore(equipped)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassBright
                                )
                                Text(
                                    text = EquipmentData.formatMainStats(equipped),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrtGreen
                                )
                                equipped.set?.let { s ->
                                    val count = setCounts[s] ?: 0
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "✦ 套装共鸣：${s.displayName} ($count/8)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = s.themeColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (equipped.affixes.isNotEmpty() || equipped.specialEffectLabel != null) {
                            Spacer(Modifier.height(6.dp))
                            equipped.affixes.forEach { af ->
                                Text(
                                    text = "▸ 词条：${af.formatText()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                            equipped.specialEffectLabel?.let { sp ->
                                Text(
                                    text = sp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = equipped.rarity.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GothicActionButton(
                                text = if (atMax) "已满级" else "强化 +1 (${cost}石)",
                                onClick = { onUpgradeOne(equipped.uid) },
                                enabled = !atMax,
                                testTag = "equip_upgrade_one",
                                modifier = Modifier.weight(1f)
                            )
                            GothicActionButton(
                                text = if (atMax) "MAX" else "一键升级",
                                onClick = { onUpgradeMax(equipped.uid) },
                                enabled = !atMax,
                                isCrt = true,
                                testTag = "equip_upgrade_max",
                                modifier = Modifier.weight(1f)
                            )
                            GothicActionButton(
                                text = "卸下",
                                onClick = { onUnequip(equipped.uid) },
                                isCrimson = true,
                                testTag = "equip_unequip_button",
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                    }
                } else {
                    CrtTerminalBox {
                        Text("> 当前槽位未穿戴装备，请从下方军械库选择穿戴。", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "军械库可用【${slot.shortName}】装备（共 ${bagCandidates.size} 件）",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(6.dp))

                if (bagCandidates.isEmpty()) {
                    Text(
                        text = "暂无其他${slot.shortName}装备，可前往【商敕补给 → 军械圣殿】抽取或在 GM 调试器发放！",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(bagCandidates, key = { it.uid }) { cand ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(IronPanel)
                                    .border(1.dp, cand.rarity.color.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .padding(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EquipmentArtCanvas(item = cand, modifier = Modifier.size(46.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${cand.name} +${cand.level}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cand.rarity.color,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = EquipmentData.formatMainStats(cand),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Parchment,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (cand.equippedHeroId != null) "已被其他英雄穿戴 · 战力 ${EquipmentData.itemPowerScore(cand)}" else "闲置 · 战力 ${EquipmentData.itemPowerScore(cand)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (cand.equippedHeroId != null) CrimsonBright else CrtGreen
                                    )
                                }
                                GothicActionButton(
                                    text = "穿戴",
                                    onClick = { onEquip(cand.uid) },
                                    enabled = heroOwned,
                                    isCrt = cand.equippedHeroId == null,
                                    testTag = "equip_wear_${cand.uid}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
