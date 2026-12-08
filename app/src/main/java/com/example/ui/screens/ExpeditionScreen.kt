package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.game.data.HeroCatalog
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroTemplate
import com.example.game.model.VectorPortraitStyle
import com.example.game.viewmodel.ActiveFactionAura
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.GothicVectorHeroPortrait
import com.example.ui.components.HeroPortraitStage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarPipsRow
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaxCrimson

@Composable
fun ExpeditionScreen(
    state: GameState,
    squadPower: Int,
    activeAuras: List<ActiveFactionAura>,
    onLaunchBattle: () -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onToggleHeroInSquad: (String) -> Unit,
    onOpenHeroDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSwapSlot by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Campaign Expedition Banner & Launch 5v5 Battle CTA
        item {
            GothicCard(borderColor = BrassGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaxSealBadge(text = "远征第 ${state.campaignStage} 关")
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "战团战力 $squadPower",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrtGreen
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "敌军情报：绿皮废铁帮 · 噬星蝗潮 · 裂隙畸变体",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    GothicActionButton(
                        text = "开启远征",
                        onClick = onLaunchBattle,
                        isCrimson = true,
                        testTag = "launch_expedition_battle_button"
                    )
                }
            }
        }

        // 2. 5-Slot Tactical Formation (Front 2 + Back 3) & Faction Auras
        item {
            GothicCard(borderColor = BrassDim) {
                SectionHeader(
                    title = "5人战术站位（前排2格 + 后排3格）",
                    subtitle = if (selectedSwapSlot != null) "再点击另一个阵位即可交换站位" else "点击任意阵位进行换位调整 · 阵营光环实时生效"
                )
                Spacer(Modifier.height(6.dp))

                // Front 2 Slots
                Text(
                    text = "前排承伤位（抗线 / 戈尔钩杀）",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrassGold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (slotIdx in 0..1) {
                        SquadSlotTile(
                            slotLabel = "前排 ${slotIdx + 1}",
                            heroId = state.squadSlots[slotIdx],
                            state = state,
                            isSelected = selectedSwapSlot == slotIdx,
                            onClick = {
                                val prev = selectedSwapSlot
                                if (prev == null) {
                                    selectedSwapSlot = slotIdx
                                } else {
                                    onSwapSlots(prev, slotIdx)
                                    selectedSwapSlot = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Back 3 Slots
                Text(
                    text = "后排输出 / 辅助位",
                    style = MaterialTheme.typography.labelSmall,
                    color = FrostCyan
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (slotIdx in 2..4) {
                        SquadSlotTile(
                            slotLabel = "后排 ${slotIdx - 1}",
                            heroId = state.squadSlots[slotIdx],
                            state = state,
                            isSelected = selectedSwapSlot == slotIdx,
                            onClick = {
                                val prev = selectedSwapSlot
                                if (prev == null) {
                                    selectedSwapSlot = slotIdx
                                } else {
                                    onSwapSlots(prev, slotIdx)
                                    selectedSwapSlot = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Faction Auras CRT Readout
                CrtTerminalBox {
                    if (activeAuras.isEmpty()) {
                        Text(
                            text = "> 阵营光环未激活：编入 ≥2 名同阵营英雄触发铁卫/齿轮/烈焰光环",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    } else {
                        activeAuras.forEach { aura ->
                            Text(
                                text = "> [激活] ${aura.faction.displayName}(${aura.count}人)：${aura.bonusSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = aura.faction.badgeColor
                            )
                        }
                    }
                }
            }
        }

        // 3. Hero Roster (6 Iconic Heroes -> Tap for Large Portrait Detail Screen)
        item {
            SectionHeader(
                title = "远征英雄名录（点击进入大立绘养成页）",
                subtitle = "支持 1~10★ 质变升星、专武强化、一键穿橙装与导入本地立绘"
            )
        }

        items(HeroCatalog.heroes, key = { it.id }) { template ->
            val inst = state.heroes[template.id] ?: HeroInstance(template.id)
            val inSquad = template.id in state.squadSlots
            val power = HeroCatalog.computeHeroPower(template, inst)

            HeroRosterRow(
                template = template,
                instance = inst,
                inSquad = inSquad,
                power = power,
                onOpenDetail = { onOpenHeroDetail(template.id) },
                onToggleSquad = { onToggleHeroInSquad(template.id) }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun SquadSlotTile(
    slotLabel: String,
    heroId: String?,
    state: GameState,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val template = heroId?.let { HeroCatalog.heroById[it] }
    val inst = heroId?.let { state.heroes[it] }
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (isSelected) BrassGold.copy(alpha = 0.22f) else IronPanel)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> CrtGreen
                    template != null -> template.rarity.color.copy(alpha = 0.8f)
                    else -> BrassDim.copy(alpha = 0.4f)
                },
                shape = RoundedCornerShape(5.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        if (template != null && inst != null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = slotLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "换位",
                        tint = if (isSelected) CrtGreen else BrassDim,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = template.name.substringAfter("·", template.name),
                    style = MaterialTheme.typography.titleSmall,
                    color = BrassBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${inst.star}★ · ${template.faction.displayName.take(2)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = template.faction.badgeColor
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(slotLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("空位", style = MaterialTheme.typography.labelSmall, color = BrassDim)
            }
        }
    }
}

@Composable
private fun HeroRosterRow(
    template: HeroTemplate,
    instance: HeroInstance,
    inSquad: Boolean,
    power: Int,
    onOpenDetail: () -> Unit,
    onToggleSquad: () -> Unit
) {
    val nextNeed = HeroCatalog.shardsNeededForNextStar(instance.star)
    val canStarUp = instance.owned && nextNeed != null && instance.shards >= nextNeed

    GothicCard(
        borderColor = if (canStarUp) CrtGreen else if (instance.owned) template.rarity.color.copy(alpha = 0.7f) else BrassDim.copy(alpha = 0.35f),
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDetail)
                .testTag("hero_card_${template.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Portrait Thumbnail (Custom URI > Drawable > Vector)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
                    .border(1.5.dp, template.rarity.color, RoundedCornerShape(6.dp))
            ) {
                when {
                    !instance.customPortraitUri.isNullOrBlank() -> {
                        AsyncImage(
                            model = instance.customPortraitUri,
                            contentDescription = template.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    template.portraitDrawableRes != null -> {
                        Image(
                            painter = painterResource(id = template.portraitDrawableRes),
                            contentDescription = template.name,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        GothicVectorHeroPortrait(
                            style = template.vectorPortraitStyle ?: VectorPortraitStyle.VERA_SISTER,
                            haloAngle = 0f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                if (!instance.owned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianHull.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "未解锁",
                            tint = Parchment,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = template.rarity.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = template.rarity.color
                    )
                }
                if (instance.owned) {
                    StarPipsRow(star = instance.star)
                    Text(
                        text = "战力 $power · 碎片 ${instance.shards}/${nextNeed ?: "MAX"} · 橙装 ${instance.equippedOrangeGear}/${instance.maxGearSlots}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canStarUp) CrtGreen else TextSecondary
                    )
                } else {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "碎片进度 ${instance.shards}/60 · 点此预览大立绘",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GothicActionButton(
                    text = if (inSquad) "已上阵" else if (instance.owned) "上阵" else "详情",
                    onClick = if (instance.owned) onToggleSquad else onOpenDetail,
                    isCrt = inSquad,
                    testTag = "toggle_squad_${template.id}"
                )
            }
        }
    }
}

/**
 * Full-Screen Hero Detail Stage:
 * Upper 57% = HeroPortraitStage (large half/full body gothic portrait + local image import)
 * Lower 43% = 1~10★ Milestone Growth, Signature Weapon, One-Tap Equip Orange Gear & Skills
 */
@Composable
fun HeroDetailOverlay(
    heroId: String,
    state: GameState,
    onStarUp: () -> Unit,
    onUpgradeWeapon: () -> Unit,
    onOneTapEquipGear: () -> Unit,
    onCustomPortraitPicked: (String?) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val template = HeroCatalog.heroById[heroId] ?: return
    val inst = state.heroes[heroId] ?: HeroInstance(heroId)
    val nextNeed = HeroCatalog.shardsNeededForNextStar(inst.star)
    val power = HeroCatalog.computeHeroPower(template, inst)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianHull
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Upper 57%: Large Hero Portrait Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.57f)
            ) {
                HeroPortraitStage(
                    template = template,
                    instance = inst,
                    showImportButton = true,
                    onCustomPortraitPicked = onCustomPortraitPicked,
                    modifier = Modifier.fillMaxSize()
                )
                // Back button overlay top-left below status
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 58.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianHull.copy(alpha = 0.8f))
                        .border(1.dp, BrassGold, RoundedCornerShape(6.dp))
                        .testTag("hero_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回远征战团",
                        tint = BrassBright
                    )
                }
            }

            // Lower 43%: Multi-dimensional Growth Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Core Growth Action Bar (Star Up / Weapon / One-Tap Orange Gear)
                GothicCard(borderColor = BrassGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "当前战力：$power",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrtGreen
                            )
                            Text(
                                text = "专武 +${inst.weaponLevel} · 橙装 ${inst.equippedOrangeGear}/${inst.maxGearSlots} · 芯片槽 ${inst.chipSlotsUnlocked}/4",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                        Text(
                            text = "碎片: ${inst.shards}/${nextNeed ?: "MAX"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassBright
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val starBtnText = when {
                            !inst.owned -> "合成招募 (${inst.shards}/60)"
                            nextNeed == null -> "已满 10★"
                            else -> "升至 ${inst.star + 1}★ (${nextNeed}片)"
                        }
                        GothicActionButton(
                            text = starBtnText,
                            onClick = onStarUp,
                            isCrimson = true,
                            testTag = "hero_star_up_button",
                            modifier = Modifier.weight(1.25f)
                        )
                        GothicActionButton(
                            text = "专武强化",
                            onClick = onUpgradeWeapon,
                            enabled = inst.owned,
                            testTag = "hero_weapon_upgrade_button",
                            modifier = Modifier.weight(0.9f)
                        )
                        GothicActionButton(
                            text = "一键橙装(${state.forgedOrangeGear})",
                            onClick = onOneTapEquipGear,
                            enabled = inst.owned,
                            isCrt = true,
                            testTag = "hero_equip_gear_button",
                            modifier = Modifier.weight(1.05f)
                        )
                    }
                }

                // 1~10★ Qualitative Milestone Tracker
                CrtTerminalBox {
                    Text(
                        text = "质变卡点里程碑 // 3★(180片)开4技能 · 6★开专武质变 · 8★满芯片槽",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MilestoneBadge("3★ 第4技能", inst.fourthSkillUnlocked)
                        MilestoneBadge("6★ 专武质变", inst.weaponUnlocked)
                        MilestoneBadge("8★ 满芯片槽", inst.star >= 8)
                    }
                }

                // 4 Skills Breakdown
                SectionHeader(title = "英雄技能与生产委任加成")
                template.skills.forEach { sk ->
                    val unlocked = inst.owned && inst.star >= sk.unlockStar
                    GothicCard(
                        borderColor = if (unlocked) BrassDim else WaxCrimson.copy(alpha = 0.5f),
                        contentPadding = PaddingValues(9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "技能${sk.slot} · ${sk.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) BrassBright else TextSecondary
                            )
                            Text(
                                text = if (unlocked) "已生效" else "${sk.unlockStar}★解锁",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) CrtGreen else CrimsonBright
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = sk.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Parchment
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MilestoneBadge(label: String, unlocked: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
            contentDescription = label,
            tint = if (unlocked) CrtGreen else TextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (unlocked) CrtGreen else TextSecondary
        )
    }
}
