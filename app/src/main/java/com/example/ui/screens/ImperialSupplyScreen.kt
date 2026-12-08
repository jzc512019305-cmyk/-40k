package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.HeroCatalog
import com.example.game.model.GachaRevealState
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.HeroPortraitStage
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ImperialSupplyScreen(
    state: GameState,
    onBuyFirstCharge: () -> Unit,
    onBuyAutoServitor: () -> Unit,
    onRentAutoServitor: () -> Unit,
    onGachaPull: (Int) -> Unit,
    onOpenSmelter: () -> Unit,
    onClaimBattlePass: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredHeroId = when {
        state.serverDay >= 8 -> "lanbo"
        state.serverDay >= 6 -> "cassius"
        else -> "tielong"
    }
    val featuredHero = HeroCatalog.heroById[featuredHeroId]!!
    val bannerHeadline = when {
        state.serverDay >= 8 -> "开服第8天 · S1人权主C【断刃·蓝波】专属转盘 UP！"
        state.serverDay >= 6 -> "开服第6天 · 红色超凡【寒星统帅·卡修斯】限时投放！"
        else -> "开服第1天 · 30英雄五阶星穹转盘（十连必出紫+）！"
    }

    val battlePassMilestones = listOf(1, 2, 3, 5, 8)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. VIP + Pull Tickets + Gene Smelter Quick Card
        item {
            GothicCard(borderColor = BrassGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaxSealBadge(text = "金座商敕 VIP.${state.vipLevel}")
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "模拟累充：¥${state.totalSimulatedSpendRmb}",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrassBright
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "抽卡券：${state.pullTickets} 张 · 商敕精粹：${state.warrantEssence}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    GothicActionButton(
                        text = "基因熔炼炉",
                        onClick = onOpenSmelter,
                        isCrt = true,
                        testTag = "supply_open_smelter_button"
                    )
                }
            }
        }

        // 2. 5-Tier Gacha Wheel (46% Green / 30% Blue / 15% Purple / 7% Gold / 2% Red, 50 Pity)
        item {
            GothicCard(borderColor = featuredHero.rarity.color) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "30英雄五阶转盘")
                    Text(
                        text = "保底：${state.gachaPityCount} / 50 必出金/红",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bannerHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    color = featuredHero.rarity.color
                )
                Text(
                    text = "概率：绿46% · 蓝30% · 紫15% · 金7% · 红2%（十连保底紫+，重复转碎片：绿5/蓝10/紫15/金25/红40）",
                    style = MaterialTheme.typography.labelSmall,
                    color = Parchment
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (state.gachaPityCount / 50f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = featuredHero.rarity.color,
                    trackColor = IronPanel
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = if (state.pullTickets >= 1) "单抽 (耗1抽券)" else "单抽 (180晶)",
                        onClick = { onGachaPull(1) },
                        testTag = "gacha_pull_1_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = if (state.pullTickets >= 10) "十连 (耗10抽券)" else "十连 (1680晶)",
                        onClick = { onGachaPull(10) },
                        isCrimson = true,
                        testTag = "gacha_pull_10_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. First Charge ¥6 Icebreaker Pack
        item {
            GothicCard(borderColor = if (state.firstChargeBought) CrtGreen else CrimsonBright) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "破冰首充 · 模拟 ¥6")
                    Text(
                        text = if (state.firstChargeBought) "已解锁" else "限购 1 次 · 1200% 返利",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.firstChargeBought) CrtGreen else BrassBright
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "立得金色主力【星界重锤·铁龙】+ 黄金鹰徽号涂装(+35%收益)",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
                Text(
                    text = "• 黄金鹰徽号涂装：全舰订单与打捞收益永久 +35%，舰桥像素旗舰换装镀金形态！\n• 附赠 铁龙碎片 ×80 & 虚空晶 ×680",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment
                )
                Spacer(Modifier.height(8.dp))
                GothicActionButton(
                    text = if (state.firstChargeBought) "已领取破冰首充" else "【沙盒模拟支付】¥6 立刻激活首充",
                    onClick = onBuyFirstCharge,
                    enabled = !state.firstChargeBought,
                    isCrimson = true,
                    testTag = "buy_first_charge_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Auto-Servitor Chip ¥12 Core QoL + 500 Crystal 3-Min Rental
        item {
            GothicCard(borderColor = if (state.autoServitorOwned) CrtGreen else BrassGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "核心减负 · 模拟 ¥12")
                    Text(
                        text = when {
                            state.autoServitorOwned -> "永久生效中"
                            state.isAutoServitorActive -> "体验租用剩余 ${state.servitorRentRemainingSec}s"
                            else -> "多道牵引钩全自动打捞"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isAutoServitorActive) CrtGreen else BrassBright
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "机仆全自动托管芯片",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GothicActionButton(
                        text = if (state.autoServitorOwned) "已永久解锁" else "【沙盒模拟】¥12 永久解锁",
                        onClick = onBuyAutoServitor,
                        enabled = !state.autoServitorOwned,
                        isCrimson = true,
                        testTag = "buy_auto_servitor_button",
                        modifier = Modifier.weight(1.15f)
                    )
                    if (!state.autoServitorOwned) {
                        GothicActionButton(
                            text = "500晶 租用3分钟",
                            onClick = onRentAutoServitor,
                            isCrt = true,
                            testTag = "rent_auto_servitor_button",
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }
        }

        // 5. Expedition Battle Pass
        item {
            SectionHeader(
                title = "勇者推图战令（累计远征第 ${state.campaignStage} 关）",
                subtitle = "突破关键远征胜场领取虚空晶、抽卡券与核心碎片"
            )
            GothicCard(borderColor = BrassDim) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    battlePassMilestones.forEach { stageGoal ->
                        val reached = state.campaignStage >= stageGoal
                        val claimed = stageGoal in state.battlePassClaimedStages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(IronPanel)
                                .border(
                                    1.dp,
                                    if (claimed) CrtGreen.copy(alpha = 0.45f) else if (reached) BrassGold else BrassDim.copy(alpha = 0.3f),
                                    RoundedCornerShape(5.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("累计胜场抵达 $stageGoal 关", style = MaterialTheme.typography.titleSmall, color = BrassBright)
                                Text("奖励：虚空晶 +${240 + stageGoal * 60} · 抽券 +2 · 核心碎片 ×35", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            GothicActionButton(
                                text = when {
                                    claimed -> "已领取"
                                    reached -> "领取"
                                    else -> "未达成"
                                },
                                onClick = { onClaimBattlePass(stageGoal) },
                                enabled = reached && !claimed,
                                isCrt = reached && !claimed,
                                testTag = "battle_pass_claim_$stageGoal"
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
fun GachaRevealOverlay(
    reveal: GachaRevealState,
    state: GameState,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val template = HeroCatalog.heroById[reveal.featuredHeroId] ?: return
    val inst = state.heroes[reveal.featuredHeroId] ?: HeroInstance(reveal.featuredHeroId, owned = true, star = template.rarity.initialStar)
    val isRedMythic = template.rarity == HeroRarity.RED
    val burstColor = template.rarity.color

    val infiniteTransition = rememberInfiniteTransition(label = "gacha_burst")
    val rayAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_angle"
    )

    Surface(modifier = Modifier.fillMaxSize(), color = ObsidianHull) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.58f)
            ) {
                HeroPortraitStage(
                    template = template,
                    instance = inst,
                    showImportButton = false,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.42f)
                    for (i in 0 until 12) {
                        val rad = Math.toRadians((i * 30.0) + rayAngle)
                        drawLine(
                            color = burstColor.copy(alpha = 0.24f),
                            start = center,
                            end = Offset(
                                center.x + (cos(rad) * size.maxDimension).toFloat(),
                                center.y + (sin(rad) * size.maxDimension).toFloat()
                            ),
                            strokeWidth = 18f
                        )
                    }
                }
                WaxSealBadge(
                    text = when (template.rarity) {
                        HeroRarity.RED -> "✦ 超凡红光降临 ✦"
                        HeroRarity.GOLD -> "✦ 传说金光敕召 ✦"
                        HeroRarity.PURPLE -> "✦ 史诗紫光降临 ✦"
                        else -> "✦ 星穹商敕招募 ✦"
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (isRedMythic) CrimsonDark.copy(alpha = 0.65f) else SteelPlate,
                                ObsidianHull
                            )
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "本次商敕招募收获（共 ${reveal.items.size} 份）",
                        style = MaterialTheme.typography.titleMedium,
                        color = burstColor
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(reveal.items) { item ->
                            val h = HeroCatalog.heroById[item.heroId]
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(IronPanel)
                                    .border(1.5.dp, item.rarity.color, RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (item.isNew) "NEW! ${item.rarity.shortLabel}" else item.rarity.label.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isNew) CrtGreen else item.rarity.color,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = h?.name?.substringAfter("·", h.name) ?: item.heroId,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrassBright,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (item.isNew) "${item.rarity.initialStar}★ 整卡" else "转碎片 +${item.shardsGranted}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    CrtTerminalBox {
                        Text(
                            text = "> 多余绿/蓝/紫碎片可在【基因熔炼炉】熔炼为商敕精粹，向上兑换高阶万能碎片！",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                }

                GothicActionButton(
                    text = "收入星穹战团",
                    onClick = onDismiss,
                    isCrimson = isRedMythic,
                    testTag = "gacha_reveal_confirm_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
