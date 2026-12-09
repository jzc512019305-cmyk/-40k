package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.window.Dialog
import com.example.game.data.EnemiesData
import com.example.game.data.EquipmentData
import com.example.game.data.HeroCatalog
import com.example.game.data.HeroesData
import com.example.game.data.PlanetsData
import com.example.game.model.BestiarySealTier
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.HeroTemplate
import com.example.game.model.PlanetMilestoneTier
import com.example.game.model.SweepResult
import com.example.game.model.WarpBlitzBanner
import com.example.game.pixel.PixelUnitRenderer
import com.example.game.viewmodel.ActiveFactionAura
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.EquipmentArtCanvas
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.GothicFrameVariant
import com.example.ui.components.HeroPortraitStage
import com.example.ui.components.HeroPortraitThumb
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarPipsRow
import com.example.ui.components.WaxSealBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaxCrimson

@Composable
fun ExpeditionScreen(
    state: GameState,
    squadPower: Int,
    activeAuras: List<ActiveFactionAura>,
    warpBlitzBanner: WarpBlitzBanner,
    sweepResult: SweepResult?,
    onLaunchBattle: () -> Unit,
    onWarpInstantClear: () -> Unit,
    onWarpPush5: () -> Unit,
    onSweepPlanet: (times: Int) -> Unit,
    onDismissSweepResult: () -> Unit,
    onSelectPlanet: (String) -> Unit,
    onClaimPlanetMilestone: (String, PlanetMilestoneTier) -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenSmelter: () -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onToggleHeroInSquad: (String) -> Unit,
    onOpenHeroDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSwapSlot by remember { mutableStateOf<Int?>(null) }
    var rarityFilter by remember { mutableStateOf<HeroRarity?>(null) }
    var showPlanetSelector by remember { mutableStateOf(false) }

    val currentPlanet = remember(state.selectedPlanetId) {
        PlanetsData.byId[state.selectedPlanetId] ?: PlanetsData.allPlanets.first()
    }
    val planetStage = state.currentPlanetStage
    val isNextBoss = planetStage % 5 == 0
    val bestiaryBonus = remember(state.claimedBestiaryRewards) { HeroCatalog.computeBestiaryGlobalBonus(state) }

    val claimableBestiary = remember(state.enemyKills, state.claimedBestiaryRewards) {
        var c = 0
        EnemiesData.allEnemies.forEach { e ->
            val k = state.enemyKills[e.id] ?: 0
            BestiarySealTier.entries.forEach { t ->
                if (k >= t.killsRequired && "${e.id}:${t.killsRequired}" !in state.claimedBestiaryRewards) c++
            }
        }
        c
    }

    val filteredHeroes = remember(rarityFilter, state.heroes) {
        val base = if (rarityFilter == null) HeroesData.allHeroes
        else HeroesData.allHeroes.filter { it.rarity == rarityFilter }
        // Sort owned first, then highest rarity first
        base.sortedWith(
            compareByDescending<HeroTemplate> { state.heroes[it.id]?.owned == true }
                .thenByDescending { it.rarity.ordinal }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 8-Planet Free Expedition Entry Card
        item {
            GothicCard(
                variant = if (isNextBoss) GothicFrameVariant.CRIMSON_WAX else GothicFrameVariant.GOLDEN_HALL,
                borderColor = if (isNextBoss) CrimsonBright else BrassGold
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Crisp Pixel-Art Planet Emblem
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianHull)
                            .border(1.5.dp, BrassGold, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val bmp = PixelUnitRenderer.getPixelPlanetBitmap(currentPlanet)
                            val dim = (size.minDimension * 0.82f).toInt()
                            val off = ((size.minDimension - dim) / 2f).toInt()
                            drawImage(bmp, IntOffset(off, off), IntSize(dim, dim), filterQuality = FilterQuality.None)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentPlanet.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrassBright
                            )
                            Spacer(Modifier.width(6.dp))
                            WaxSealBadge(text = if (isNextBoss) "第${planetStage}关 BOSS!" else "第 $planetStage 关")
                        }
                        Text(
                            text = "战团战力 ${formatCompactNumber(squadPower)} · 特产：${currentPlanet.specialty.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = "切换远征星球 (8星)",
                        onClick = { showPlanetSelector = true },
                        testTag = "switch_expedition_planet_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = if (isNextBoss) "讨伐大魔BOSS (-20兵)" else "开启远征 (-10兵)",
                        onClick = onLaunchBattle,
                        isCrimson = true,
                        testTag = "launch_expedition_battle_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Turn 5: Pay-to-Skip Warp Blitz & Sweep Panel
                Spacer(Modifier.height(8.dp))
                val recPower = PlanetsData.recommendedPowerForStage(currentPlanet, planetStage)
                val warpUnlocked = state.hasWarpPrivilege
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(IronPanel)
                        .border(1.dp, if (warpUnlocked) CrtGreen.copy(alpha = 0.7f) else BrassGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (warpUnlocked) "⚡ 曲速跃迁特权已激活 (推荐战力 $recPower)" else "🔒 曲速跃迁特权 (¥30 或 VIP4 免费)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (warpUnlocked) CrtGreen else BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "扫荡券: ${state.sweepTickets}",
                            style = MaterialTheme.typography.labelSmall,
                            color = FrostCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (warpBlitzBanner.active || warpBlitzBanner.stopReason != null) {
                        CrtTerminalBox {
                            Text(
                                text = if (warpBlitzBanner.active) {
                                    "> ⚡ 曲速连推战报：正在瞬灭第 ${warpBlitzBanner.currentStage} 关（已连破 ${warpBlitzBanner.stagesCleared} 关）..."
                                } else {
                                    "> ✦ 曲速连推结算：本次连破 ${warpBlitzBanner.stagesCleared} 关 · ${warpBlitzBanner.stopReason}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CrtGreen
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GothicActionButton(
                            text = if (warpUnlocked) "⚡ 曲速秒过" else "🔒 曲速秒过",
                            onClick = onWarpInstantClear,
                            enabled = !warpBlitzBanner.active,
                            isCrt = warpUnlocked,
                            testTag = "warp_instant_clear_button",
                            modifier = Modifier.weight(1f)
                        )
                        GothicActionButton(
                            text = if (warpUnlocked) "⚡ 一键连推5关" else "🔒 连推5关(¥30)",
                            onClick = onWarpPush5,
                            enabled = !warpBlitzBanner.active,
                            isCrimson = !warpUnlocked,
                            isCrt = warpUnlocked,
                            testTag = "warp_push_5_button",
                            modifier = Modifier.weight(1.15f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GothicActionButton(
                            text = "扫荡 ×5 (5券)",
                            onClick = { onSweepPlanet(5) },
                            enabled = planetStage > 1 && !warpBlitzBanner.active,
                            testTag = "sweep_planet_5_button",
                            modifier = Modifier.weight(1f)
                        )
                        GothicActionButton(
                            text = "扫荡 ×10 (10券)",
                            onClick = { onSweepPlanet(10) },
                            enabled = planetStage > 1 && !warpBlitzBanner.active,
                            isCrt = planetStage > 1 && state.sweepTickets >= 10,
                            testTag = "sweep_planet_10_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 1B. Planet 10 / 25 / 50 / 100 / 150 / 200 Milestone Progress Strip
        item {
            val clearedStage = (planetStage - 1).coerceAtLeast(0)
            val nextTier = PlanetMilestoneTier.entries.firstOrNull { clearedStage < it.stageRequired }
            val claimableCount = PlanetMilestoneTier.entries.count { tier ->
                val key = "${currentPlanet.id}:${tier.stageRequired}"
                clearedStage >= tier.stageRequired && key !in state.claimedPlanetMilestones
            }
            GothicCard(
                borderColor = if (claimableCount > 0) CrtGreen else BrassDim,
                contentPadding = PaddingValues(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (nextTier != null) {
                                "✦ 星球里程碑：距第${nextTier.stageRequired}关【${nextTier.headline.substringAfter('·')}】还差 ${nextTier.stageRequired - clearedStage} 关"
                            } else {
                                "★ 【${currentPlanet.name}】已突破 200 关全里程碑巅峰！"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (claimableCount > 0) CrtGreen else BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "已通关 $clearedStage 关 · 50关起强化石/精粹掉率×2.4 · 100关起×4.0（宝箱入货仓）",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    if (claimableCount > 0) {
                        WaxSealBadge(text = "可领$claimableCount", compact = true)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(PlanetMilestoneTier.entries, key = { it.stageRequired }) { tier ->
                        val key = "${currentPlanet.id}:${tier.stageRequired}"
                        val claimed = key in state.claimedPlanetMilestones
                        val reached = clearedStage >= tier.stageRequired
                        val canClaim = reached && !claimed
                        val borderColor = when {
                            canClaim -> CrtGreen
                            claimed -> BrassDim.copy(alpha = 0.45f)
                            else -> tier.accentColor.copy(alpha = 0.7f)
                        }
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (canClaim) CrtGreen.copy(alpha = 0.14f)
                                    else if (claimed) ObsidianHull.copy(alpha = 0.55f)
                                    else IronPanel
                                )
                                .border(if (canClaim) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(6.dp))
                                .clickable(enabled = canClaim) { onClaimPlanetMilestone(currentPlanet.id, tier) }
                                .padding(8.dp)
                                .testTag("planet_milestone_${tier.stageRequired}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${tier.stageRequired}关",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tier.accentColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = when {
                                        claimed -> "已领"
                                        canClaim -> "点击领取!"
                                        else -> "未达成"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        claimed -> TextSecondary
                                        canClaim -> CrtGreen
                                        else -> BrassGold
                                    },
                                    fontWeight = if (canClaim) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tier.headline.substringAfter('·'),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (claimed) TextSecondary else Parchment,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tier.rewardSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (claimed) TextSecondary else BrassBright,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Access Bar: 30-Enemy Bestiary + Gene Smelter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GothicActionButton(
                    text = if (claimableBestiary > 0) "肃清图鉴 (可领$claimableBestiary)" else "肃清图鉴 (${bestiaryBonus.totalClaimedSeals}/120)",
                    onClick = onOpenBestiary,
                    isCrt = claimableBestiary > 0,
                    testTag = "open_bestiary_button",
                    modifier = Modifier.weight(1f)
                )
                GothicActionButton(
                    text = "基因熔炼炉 (精粹:${state.warrantEssence})",
                    onClick = onOpenSmelter,
                    testTag = "open_gene_smelter_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. 5-Slot Tactical Formation & 5-Faction Auras
        item {
            GothicCard(borderColor = BrassDim) {
                SectionHeader(
                    title = "5人战术站位（前排2格 + 后排3格）",
                    subtitle = if (selectedSwapSlot != null) "再点击另一个阵位即可交换站位" else "点击阵位换位 · 五大阵营光环实时叠加"
                )
                Spacer(Modifier.height(6.dp))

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
                                if (prev == null) selectedSwapSlot = slotIdx
                                else {
                                    onSwapSlots(prev, slotIdx)
                                    selectedSwapSlot = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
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
                                if (prev == null) selectedSwapSlot = slotIdx
                                else {
                                    onSwapSlots(prev, slotIdx)
                                    selectedSwapSlot = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                CrtTerminalBox {
                    if (activeAuras.isEmpty()) {
                        Text(
                            text = "> 编入 ≥2 名同阵营英雄激活：铁卫护甲 / 齿轮攻速 / 烈焰回能 / 星防生命 / 浪商暴击",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    } else {
                        activeAuras.forEach { aura ->
                            Text(
                                text = "> [光环] ${aura.faction.displayName}(${aura.count}人)：${aura.bonusSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = aura.faction.badgeColor
                            )
                        }
                    }
                }
            }
        }

        // 4. 30-Hero Roster with 5-Tier Rarity Filter Tabs
        item {
            val ownedCount = state.heroes.values.count { it.owned }
            SectionHeader(
                title = "远征英雄名录（已解锁 $ownedCount / 30）",
                subtitle = "点击任意英雄进入大立绘详情页 · 支持本地换图与万能碎片升星"
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ClickableChip(
                    label = "全部(30)",
                    selected = rarityFilter == null,
                    accent = BrassBright,
                    onClick = { rarityFilter = null },
                    testTag = "hero_filter_all"
                )
                listOf(
                    HeroRarity.RED to "红(2)",
                    HeroRarity.GOLD to "金(4)",
                    HeroRarity.PURPLE to "紫(6)",
                    HeroRarity.BLUE to "蓝(8)",
                    HeroRarity.GREEN to "绿(10)"
                ).forEach { (r, lbl) ->
                    ClickableChip(
                        label = lbl,
                        selected = rarityFilter == r,
                        accent = r.color,
                        onClick = { rarityFilter = r },
                        testTag = "hero_filter_${r.name.lowercase()}"
                    )
                }
            }
        }

        items(filteredHeroes, key = { it.id }) { template ->
            val inst = state.heroes[template.id] ?: HeroInstance(template.id, star = template.rarity.initialStar)
            val inSquad = template.id in state.squadSlots
            val eqBonus = EquipmentData.computeHeroEquipBonuses(template.id, state.equipments)
            val power = HeroCatalog.computeHeroPower(template, inst, bestiaryBonus, eqBonus)
            val uniAvail = state.universalShards[template.rarity] ?: 0

            HeroRosterRow(
                template = template,
                instance = inst,
                universalShardsAvail = uniAvail,
                inSquad = inSquad,
                power = power,
                onOpenDetail = { onOpenHeroDetail(template.id) },
                onToggleSquad = { onToggleHeroInSquad(template.id) }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showPlanetSelector) {
        PlanetSelectorDialog(
            state = state,
            onSelectPlanet = onSelectPlanet,
            onDismiss = { showPlanetSelector = false }
        )
    }

    sweepResult?.let { res ->
        SweepResultDialog(
            result = res,
            onDismiss = onDismissSweepResult
        )
    }
}

@Composable
private fun SweepResultDialog(
    result: SweepResult,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = com.example.ui.theme.SteelPlate,
            border = BorderStroke(2.dp, BrassBright)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WaxSealBadge(text = "⚡ 曲速扫荡 ×${result.times} 战利品总览")
                Text(
                    text = "${result.planetName} · 第 ${result.sweptStage} 关扫荡完成！",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright,
                    fontWeight = FontWeight.Bold
                )
                CrtTerminalBox {
                    Text(
                        text = "> 废铁 +${result.scrapGained} · 陶钢 +${result.ceramiteGained} · 燃料 +${result.fuelGained} · 淀粉 +${result.starchGained}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                    Text(
                        text = "> 虚空晶 +${result.crystalsGained} · 商敕精粹 +${result.essenceGained} · 星铸强化石 +${result.stonesGained} · 基因 +${result.geneSamplesGained}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                    Text(
                        text = "> 肃清图鉴击杀数实时累加 +${result.totalEnemyKills} 名敌军！",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostCyan
                    )
                }
                if (result.droppedEquipments.isNotEmpty()) {
                    Text(
                        text = "✦ 扫荡掉落军械 (${result.droppedEquipments.size} 件)：",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(result.droppedEquipments, key = { it.uid }) { eq ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(64.dp)
                            ) {
                                EquipmentArtCanvas(item = eq, modifier = Modifier.size(54.dp))
                                Text(
                                    text = eq.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = eq.rarity.color,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                GothicActionButton(
                    text = "全部收入货仓",
                    onClick = onDismiss,
                    isCrt = true,
                    testTag = "sweep_result_confirm_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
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
            .height(62.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (isSelected) BrassGold.copy(alpha = 0.22f) else IronPanel)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> CrtGreen
                    template != null -> template.rarity.color.copy(alpha = 0.85f)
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
                    Text(slotLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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
                    color = template.rarity.color,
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
    universalShardsAvail: Int,
    inSquad: Boolean,
    power: Int,
    onOpenDetail: () -> Unit,
    onToggleSquad: () -> Unit
) {
    val nextNeed = HeroCatalog.shardsNeededForNextStar(instance.star)
    val totalAvail = instance.shards + universalShardsAvail
    val canStarUp = (instance.owned && nextNeed != null && totalAvail >= nextNeed) ||
        (!instance.owned && totalAvail >= template.rarity.synthShards)

    GothicCard(
        borderColor = if (canStarUp) CrtGreen else if (instance.owned) template.rarity.color.copy(alpha = 0.72f) else BrassDim.copy(alpha = 0.35f),
        contentPadding = PaddingValues(9.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDetail)
                .testTag("hero_card_${template.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
                    .border(1.5.dp, template.rarity.color, RoundedCornerShape(6.dp))
            ) {
                HeroPortraitThumb(
                    template = template,
                    customPortraitUri = instance.customPortraitUri,
                    haloAngle = 0f,
                    shimmerPhase = 0.25f,
                    modifier = Modifier.fillMaxSize()
                )
                if (!instance.owned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianHull.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "未解锁", tint = Parchment, modifier = Modifier.size(18.dp))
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
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = template.rarity.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = template.rarity.color,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (instance.owned) {
                    StarPipsRow(star = instance.star)
                    Text(
                        text = "战力 $power · 碎片 ${instance.shards}(+万$universalShardsAvail)/${nextNeed ?: "MAX"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canStarUp) CrtGreen else TextSecondary
                    )
                } else {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "合成需 ${template.rarity.synthShards} 片 (已有 ${instance.shards}+万$universalShardsAvail)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canStarUp) CrtGreen else BrassGold
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            GothicActionButton(
                text = if (inSquad) "已上阵" else if (instance.owned) "上阵" else "详情",
                onClick = if (instance.owned) onToggleSquad else onOpenDetail,
                isCrt = inSquad,
                testTag = "toggle_squad_${template.id}"
            )
        }
    }
}

@Composable
fun HeroDetailOverlay(
    heroId: String,
    state: GameState,
    isAiGenerating: Boolean = false,
    onStarUp: () -> Unit,
    onUpgradeWeapon: () -> Unit,
    onOneTapEquipBest8: () -> Unit,
    onOneTapUpgradeAll8: () -> Unit,
    onOneTapDismantleLow: () -> Unit,
    onEquipItem: (String) -> Unit,
    onUnequipItem: (String) -> Unit,
    onUpgradeEquipOne: (String) -> Unit,
    onUpgradeEquipMax: (String) -> Unit,
    onCustomPortraitPicked: (String?) -> Unit,
    onAiGeneratePortrait: () -> Unit = {},
    onOpenArtStudio: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val template = HeroCatalog.heroById[heroId] ?: return
    val inst = state.heroes[heroId] ?: HeroInstance(heroId, star = template.rarity.initialStar)
    val nextNeed = HeroCatalog.shardsNeededForNextStar(inst.star)
    val uniAvail = state.universalShards[template.rarity] ?: 0
    val bestiary = HeroCatalog.computeBestiaryGlobalBonus(state)
    val eqBonuses = remember(state.equipments, heroId) {
        EquipmentData.computeHeroEquipBonuses(heroId, state.equipments)
    }
    val power = HeroCatalog.computeHeroPower(template, inst, bestiary, eqBonuses)
    val wornCount = remember(state.equipments, heroId) {
        state.equipments.count { it.equippedHeroId == heroId }
    }

    var detailTab by remember { mutableStateOf(0) } // 0 = 英雄养成, 1 = 军械装配(8槽)

    Surface(modifier = Modifier.fillMaxSize(), color = ObsidianHull) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Mode Switcher Bar: Back + 英雄养成 | 军械装配(8槽)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianHull)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(IronPanel)
                        .border(1.dp, BrassGold, RoundedCornerShape(6.dp))
                        .testTag("hero_detail_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = BrassBright)
                }
                ClickableChip(
                    label = "英雄养成 & 立绘",
                    selected = detailTab == 0,
                    accent = BrassBright,
                    onClick = { detailTab = 0 },
                    testTag = "hero_detail_tab_growth",
                    modifier = Modifier.weight(1f)
                )
                ClickableChip(
                    label = "✦ 军械装配 ($wornCount/8槽)",
                    selected = detailTab == 1,
                    accent = CrtGreen,
                    onClick = { detailTab = 1 },
                    testTag = "hero_detail_tab_armament",
                    modifier = Modifier.weight(1f)
                )
            }

            if (detailTab == 1) {
                HeroArmamentPanel(
                    template = template,
                    instance = inst,
                    state = state,
                    heroPower = power,
                    onOneTapEquipBest = onOneTapEquipBest8,
                    onOneTapUpgradeAll8 = onOneTapUpgradeAll8,
                    onOneTapDismantleLow = onOneTapDismantleLow,
                    onEquipItem = onEquipItem,
                    onUnequipItem = onUnequipItem,
                    onUpgradeEquipOne = onUpgradeEquipOne,
                    onUpgradeEquipMax = onUpgradeEquipMax,
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Upper 55%: Large Hero Portrait Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.55f)
                ) {
                    HeroPortraitStage(
                        template = template,
                        instance = inst,
                        showImportButton = true,
                        isAiGenerating = isAiGenerating,
                        onCustomPortraitPicked = onCustomPortraitPicked,
                        onAiGeneratePortrait = onAiGeneratePortrait,
                        onOpenArtStudio = onOpenArtStudio,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Lower 45%: Multi-dimensional Growth Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                GothicCard(borderColor = template.rarity.color) {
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
                                text = "专武 +${inst.weaponLevel} · 8槽军械 $wornCount/8 · 芯片槽 ${inst.chipSlotsUnlocked}/4",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "专属 ${inst.shards} + 同阶万能 $uniAvail",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassBright
                            )
                            Text(
                                text = if (!inst.owned) "合成需 ${template.rarity.synthShards} 片" else "升星需 ${nextNeed ?: "MAX"} 片",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrtGreen
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val starBtnText = when {
                            !inst.owned -> "合成 (${inst.shards + uniAvail}/${template.rarity.synthShards})"
                            nextNeed == null -> "已满 10★"
                            else -> "升${inst.star + 1}★ (${nextNeed}片)"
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
                            modifier = Modifier.weight(0.88f)
                        )
                        GothicActionButton(
                            text = "8槽军械($wornCount/8)",
                            onClick = { detailTab = 1 },
                            enabled = inst.owned,
                            isCrt = true,
                            testTag = "hero_open_armament_button",
                            modifier = Modifier.weight(1.05f)
                        )
                    }
                }

                CrtTerminalBox {
                    Text(
                        text = "质变卡点 // 3★(180片)开4技能 · 6★专武质变 · 8★满芯片槽 · 升星自动抵扣同阶万能碎片",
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
                        Text(text = sk.description, style = MaterialTheme.typography.bodyMedium, color = Parchment)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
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
