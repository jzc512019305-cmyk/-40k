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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.data.EquipmentData
import com.example.game.data.HeroCatalog
import com.example.game.data.HeroesData
import com.example.game.model.ChestOpenResult
import com.example.game.model.ChestType
import com.example.game.model.EquipRarity
import com.example.game.model.EquipmentItem
import com.example.game.model.GameState
import com.example.game.model.HeroRarity
import com.example.ui.components.ClickableChip
import com.example.ui.components.EquipmentArtCanvas
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary

/**
 * Global 【舰舱货仓（背包）】 with 5 tabs:
 * 0: 全部 | 1: 宝箱与消耗品 | 2: 基础与养成材料 | 3: 英雄与万能碎片 | 4: 军械装备库
 */
@Composable
fun CargoHoldDialog(
    state: GameState,
    onOpenChest: (ChestType, Int) -> Unit,
    onUseRecruitmentOrder: () -> Unit,
    onToggleEquipLock: (String) -> Unit,
    onDismantleSingleEquip: (String) -> Unit,
    onDismantleLowUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(if (state.totalUnopenedChests > 0) 1 else 0) }
    var equipRarityFilter by remember { mutableStateOf<EquipRarity?>(null) }

    val tabNames = listOf("全部", "宝箱消耗", "基础材料", "英雄碎片", "军械库")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "舰舱货仓 · 全局资产背包",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "待开宝箱 ${state.totalUnopenedChests} · 装备 ${state.equipments.size} 件 · 征兵令 ${state.recruitmentOrders} · 扫荡券 ${state.sweepTickets}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("cargo_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭货仓背包", tint = BrassBright)
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 5 Category Tabs
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(tabNames.indices.toList()) { idx ->
                        val badge = if (idx == 1 && state.totalUnopenedChests > 0) " (${state.totalUnopenedChests})" else ""
                        ClickableChip(
                            label = "${tabNames[idx]}$badge",
                            selected = selectedTab == idx,
                            accent = if (idx == 1 && state.totalUnopenedChests > 0) CrimsonBright else BrassBright,
                            onClick = { selectedTab = idx },
                            testTag = "cargo_tab_$idx"
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Equipment Rarity Filter Bar (when viewing tab 4)
                if (selectedTab == 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            item {
                                ClickableChip(
                                    label = "全品级",
                                    selected = equipRarityFilter == null,
                                    accent = BrassBright,
                                    onClick = { equipRarityFilter = null }
                                )
                            }
                            items(EquipRarity.entries.reversed()) { r ->
                                ClickableChip(
                                    label = r.shortLabel,
                                    selected = equipRarityFilter == r,
                                    accent = r.color,
                                    onClick = { equipRarityFilter = r }
                                )
                            }
                        }
                        GothicActionButton(
                            text = "分解低品",
                            onClick = onDismantleLowUnlocked,
                            isCrimson = true,
                            testTag = "cargo_dismantle_low_button"
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    // Section 1: Chests & Consumables (Tabs 0 & 1)
                    if (selectedTab == 0 || selectedTab == 1) {
                        item {
                            Text("✦ 宝箱与消耗品", style = MaterialTheme.typography.labelLarge, color = BrassBright, fontWeight = FontWeight.Bold)
                        }
                        val ownedChests = ChestType.entries.filter { (state.chests[it] ?: 0) > 0 }
                        if (ownedChests.isEmpty() && selectedTab == 1) {
                            item {
                                GothicCard(borderColor = BrassDim) {
                                    Text(
                                        text = "暂无未开启宝箱。推进星球远征 10/25/50/100/150/200 关里程碑即可领取高阶套装宝箱！",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        items(ownedChests, key = { it.name }) { cType ->
                            val count = state.chests[cType] ?: 0
                            GothicCard(borderColor = cType.accentColor, contentPadding = PaddingValues(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            WaxSealBadge(text = "×$count", compact = true)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = cType.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = cType.accentColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(text = cType.desc, style = MaterialTheme.typography.labelSmall, color = Parchment)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    GothicActionButton(
                                        text = "开启 1 个",
                                        onClick = { onOpenChest(cType, 1) },
                                        testTag = "open_chest_one_${cType.name.lowercase()}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (count > 1) {
                                        GothicActionButton(
                                            text = "全部开启 (×$count)",
                                            onClick = { onOpenChest(cType, count) },
                                            isCrimson = true,
                                            testTag = "open_chest_all_${cType.name.lowercase()}",
                                            modifier = Modifier.weight(1.2f)
                                        )
                                    }
                                }
                            }
                        }

                        // Consumables summary (Orders, Hero Tickets, Equip Tickets)
                        item {
                            GothicCard(borderColor = BrassDim, contentPadding = PaddingValues(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("帝国征兵令 ×${state.recruitmentOrders}", style = MaterialTheme.typography.titleSmall, color = CrtGreen, fontWeight = FontWeight.Bold)
                                        Text("使用立得 +60 兵力，支持星域出征与远征推图", style = MaterialTheme.typography.labelSmall, color = Parchment)
                                    }
                                    GothicActionButton(
                                        text = "使用",
                                        onClick = onUseRecruitmentOrder,
                                        enabled = state.recruitmentOrders > 0,
                                        isCrt = true
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("英雄抽卡券：${state.pullTickets} 张", style = MaterialTheme.typography.labelSmall, color = BrassBright)
                                    Text("装备抽卡券：${state.equipPullTickets} 张", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF66E5))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "⚡ 曲速扫荡券：${state.sweepTickets} 张（可在远征页直接扫荡×5/×10已通星球刷图鉴与神装）",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FrostCyan
                                )
                            }
                        }
                    }

                    // Section 2: Materials (Tabs 0 & 2)
                    if (selectedTab == 0 || selectedTab == 2) {
                        item {
                            Text("✦ 基础与养成材料", style = MaterialTheme.typography.labelLarge, color = BrassBright, fontWeight = FontWeight.Bold)
                        }
                        val materials = listOf(
                            Triple("舰船废铁", state.scrap, "升级六大舱室、锻造炉打造装备、物资征兵"),
                            Triple("军规陶钢", state.ceramite, "高阶舱室升级、专武强化、装备锻造核心材料"),
                            Triple("普罗米燃料", state.fuel, "专武进阶与星域舰队远征推进消耗"),
                            Triple("合成淀粉", state.starch, "淀粉舱产出，星区征兵署兑换兵力的关键粮草"),
                            Triple("虚空晶", state.voidCrystals, "英雄/装备抽卡、征兵急征、防线紧急抢修"),
                            Triple("星铸强化石", state.starforgeStones, "强化 8 槽位装备（最高 Lv.120）核心材料"),
                            Triple("商敕精粹", state.warrantEssence, "基因熔炼炉产出，用于兑换蓝/紫/金/红万能碎片")
                        )
                        items(materials) { (name, qty, usage) ->
                            GothicCard(borderColor = BrassDim.copy(alpha = 0.7f), contentPadding = PaddingValues(9.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(name, style = MaterialTheme.typography.titleSmall, color = BrassBright, fontWeight = FontWeight.Bold)
                                        Text(usage, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    Text(
                                        text = qty.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CrtGreen,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // Section 3: Hero & Universal Shards (Tabs 0 & 3)
                    if (selectedTab == 0 || selectedTab == 3) {
                        item {
                            Text("✦ 万能碎片 & 英雄专属碎片", style = MaterialTheme.typography.labelLarge, color = BrassBright, fontWeight = FontWeight.Bold)
                        }
                        item {
                            GothicCard(borderColor = BrassGold, contentPadding = PaddingValues(10.dp)) {
                                Text("各品级万能碎片（升星/合成自动抵扣）", style = MaterialTheme.typography.labelMedium, color = BrassBright, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf(HeroRarity.BLUE, HeroRarity.PURPLE, HeroRarity.GOLD, HeroRarity.RED).forEach { r ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("${r.shortLabel}万能", style = MaterialTheme.typography.labelSmall, color = r.color, fontWeight = FontWeight.Bold)
                                            Text("${state.universalShards[r] ?: 0}", style = MaterialTheme.typography.titleSmall, color = Parchment, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        val heroShardsList = HeroesData.allHeroes
                            .mapNotNull { t ->
                                val sh = state.heroes[t.id]?.shards ?: 0
                                if (sh > 0) t to sh else null
                            }
                            .sortedByDescending { it.first.rarity.ordinal * 10000 + it.second }

                        items(heroShardsList, key = { it.first.id }) { (hero, sh) ->
                            GothicCard(borderColor = hero.rarity.color.copy(alpha = 0.65f), contentPadding = PaddingValues(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${hero.name}（${hero.rarity.shortLabel} · ${hero.faction.displayName}）",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = hero.rarity.color
                                    )
                                    Text(
                                        text = "$sh 片",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrassBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Section 4: 8-Slot Equipment Vault (Tabs 0 & 4)
                    if (selectedTab == 0 || selectedTab == 4) {
                        item {
                            Text("✦ 军械装备库（支持锁定防误删与分解）", style = MaterialTheme.typography.labelLarge, color = BrassBright, fontWeight = FontWeight.Bold)
                        }
                        val list = state.equipments
                            .filter { equipRarityFilter == null || it.rarity == equipRarityFilter }
                            .sortedByDescending { it.rarity.ordinal * 10000 + EquipmentData.itemPowerScore(it) }
                            .let { if (selectedTab == 0) it.take(8) else it }

                        items(list, key = { it.uid }) { eq ->
                            CargoEquipmentRow(
                                item = eq,
                                onToggleLock = { onToggleEquipLock(eq.uid) },
                                onDismantle = { onDismantleSingleEquip(eq.uid) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CargoEquipmentRow(
    item: EquipmentItem,
    onToggleLock: () -> Unit,
    onDismantle: () -> Unit
) {
    val wearer = item.equippedHeroId?.let { HeroCatalog.heroById[it]?.name }
    val stonesBack = item.rarity.dismantleStones + (item.level - 1) * 8L
    GothicCard(borderColor = item.rarity.color.copy(alpha = 0.8f), contentPadding = PaddingValues(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.5.dp, item.rarity.color, RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
            ) {
                EquipmentArtCanvas(slot = item.slot, rarity = item.rarity, set = item.set, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.name} +${item.level}",
                        style = MaterialTheme.typography.labelLarge,
                        color = item.rarity.color,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (wearer != null) {
                        Spacer(Modifier.width(5.dp))
                        Text("[穿戴:$wearer]", style = MaterialTheme.typography.labelSmall, color = CrtGreen)
                    }
                }
                Text(
                    text = EquipmentData.formatMainStats(item) + (item.set?.let { " · ${it.displayName}" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = Parchment,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleLock,
                modifier = Modifier.size(34.dp).testTag("lock_equip_${item.uid}")
            ) {
                Icon(
                    imageVector = if (item.locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                    contentDescription = if (item.locked) "已锁定" else "未锁定",
                    tint = if (item.locked) BrassBright else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (wearer == null && !item.locked) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(IronPanel)
                        .border(1.dp, CrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .clickable(onClick = onDismantle)
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                ) {
                    Text("分解+$stonesBack", style = MaterialTheme.typography.labelSmall, color = CrimsonBright, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Flashy Rarity-Glowing Chest Opening Settlement Dialog.
 */
@Composable
fun ChestOpenResultDialog(
    result: ChestOpenResult,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = SteelPlate,
            border = BorderStroke(2.dp, result.chestType.accentColor)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(result.chestType.accentColor.copy(alpha = 0.22f), SteelPlate, ObsidianHull)
                        )
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WaxSealBadge(text = "开箱捷报")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "开启【${result.chestType.displayName}】×${result.countOpened}",
                    style = MaterialTheme.typography.titleMedium,
                    color = result.chestType.accentColor,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(10.dp))

                if (result.equipments.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(result.equipments, key = { it.uid }) { eq ->
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ObsidianHull)
                                    .border(1.5.dp, eq.rarity.color, RoundedCornerShape(8.dp))
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(54.dp)) {
                                    EquipmentArtCanvas(slot = eq.slot, rarity = eq.rarity, set = eq.set, modifier = Modifier.fillMaxSize())
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = eq.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = eq.rarity.color,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = eq.rarity.shortLabel + " · " + eq.slot.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Material summary
                val lines = buildList {
                    if (result.stonesGained > 0) add("星铸强化石 +${result.stonesGained}")
                    if (result.crystalsGained > 0) add("虚空晶 +${result.crystalsGained}")
                    if (result.scrapGained > 0) add("舰船废铁 +${result.scrapGained}")
                    if (result.ceramiteGained > 0) add("军规陶钢 +${result.ceramiteGained}")
                    if (result.starchGained > 0) add("合成淀粉 +${result.starchGained}")
                }
                if (lines.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianHull.copy(alpha = 0.85f))
                            .border(1.dp, BrassDim, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = lines.joinToString("  ·  "),
                            style = MaterialTheme.typography.labelMedium,
                            color = CrtGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                GothicActionButton(
                    text = "收入军械库与货仓",
                    onClick = onDismiss,
                    isCrimson = true,
                    testTag = "chest_open_confirm_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
