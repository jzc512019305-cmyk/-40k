package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaxCrimson
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ImperialSupplyScreen(
    state: GameState,
    onBuyFirstCharge: () -> Unit,
    onBuyAutoServitor: () -> Unit,
    onRentAutoServitor: () -> Unit,
    onGachaPull: (Int) -> Unit,
    onClaimBattlePass: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredHeroId = when {
        state.serverDay >= 8 -> "lanbo"
        state.serverDay >= 6 -> "cassius"
        else -> "gore"
    }
    val featuredHero = HeroCatalog.heroById[featuredHeroId]!!
    val bannerHeadline = when {
        state.serverDay >= 8 -> "开服第8天 · S1人权主C【断刃·蓝波】专属转盘 UP！"
        state.serverDay >= 6 -> "开服第6天 · 顶级红卡【寒星统帅·卡修斯】限时投放！"
        else -> "开服第1天 · 启航星穹转盘【链锯屠夫·戈尔】概率 UP！"
    }

    val battlePassMilestones = listOf(1, 2, 3, 5, 8)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 《金座商敕》VIP & Sandbox Simulated Billing Header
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
                                text = "沙盒模拟累充：¥${state.totalSimulatedSpendRmb}",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrassBright
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "全站付费均为【沙盒模拟支付】，点击直接演练商业化闭环与VIP成长",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                }
            }
        }

        // 2. First Charge ¥6 Icebreaker Pack
        item {
            GothicCard(
                borderColor = if (state.firstChargeBought) CrtGreen else CrimsonBright
            ) {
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
                    text = "立得【星界重锤·铁龙】+ 旗舰涂装“黄金鹰徽号”",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
                Text(
                    text = "• 黄金鹰徽号涂装：全舰订单与打捞收益永久 +35%，舰桥像素旗舰换装镀金形态！\n• 额外赠送 铁龙碎片 ×80 & 虚空晶 ×680",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment
                )
                Spacer(Modifier.height(8.dp))
                GothicActionButton(
                    text = if (state.firstChargeBought) "已领取破冰首充（黄金鹰徽号生效中）" else "【沙盒模拟支付】¥6 立刻激活首充",
                    onClick = onBuyFirstCharge,
                    enabled = !state.firstChargeBought,
                    isCrimson = true,
                    testTag = "buy_first_charge_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Auto-Servitor Chip ¥12 Core QoL + 500 Crystal 3-Min Rental
        item {
            GothicCard(
                borderColor = if (state.autoServitorOwned) CrtGreen else BrassGold
            ) {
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
                            else -> "告别手动点击打捞"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isAutoServitorActive) CrtGreen else BrassBright
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "机仆全自动托管芯片（多道牵引钩全自动打捞）",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassBright
                )
                Text(
                    text = "解锁后舰桥自动并发多道翠绿等离子牵引钩拦截虚空残骸，打捞收益额外 +15%，直观呈现从肝到爽的减负体验！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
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

        // 4. Featured Gacha Wheel (Day 1 / Day 6 Cassius / Day 8 Lanbo)
        item {
            GothicCard(borderColor = featuredHero.rarity.color) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "星穹人权转盘")
                    Text(
                        text = "保底进度：${state.gachaPityCount} / 30 必出核心",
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
                    text = "本期核心UP：【${featuredHero.name}】（${featuredHero.title}） · 抽卡出货触发大篇幅立绘金光/红光演出！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Parchment
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (state.gachaPityCount / 30f).coerceIn(0f, 1f) },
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
                        text = "单抽招募 (180晶)",
                        onClick = { onGachaPull(1) },
                        testTag = "gacha_pull_1_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "十连敕召 (1680晶)",
                        onClick = { onGachaPull(10) },
                        isCrimson = true,
                        testTag = "gacha_pull_10_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Expedition Battle Pass (勇者战令)
        item {
            SectionHeader(
                title = "勇者推图战令（当前远征第 ${state.campaignStage} 关）",
                subtitle = "每突破关键远征关卡即可领取高额虚空晶与核心碎片"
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
                                Text(
                                    text = "远征抵达 第 $stageGoal 关",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrassBright
                                )
                                Text(
                                    text = "奖励：虚空晶 +${240 + stageGoal * 60} · 核心碎片 ×35",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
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

/**
 * Full-Screen Gacha Pull Reveal Stage featuring a 58% height HeroPortraitStage
 * with rotating gold/red divine light rays and pull summary strip!
 */
@Composable
fun GachaRevealOverlay(
    reveal: GachaRevealState,
    state: GameState,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val template = HeroCatalog.heroById[reveal.featuredHeroId] ?: return
    val inst = state.heroes[reveal.featuredHeroId] ?: HeroInstance(reveal.featuredHeroId, owned = true)
    val isRedMythic = template.rarity == HeroRarity.UR
    val burstColor = if (isRedMythic) CrimsonBright else BrassBright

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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianHull
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Upper 58%: Dramatic Large Hero Portrait Stage + Gold/Red Light Burst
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
                // Overlay animated golden/crimson reveal rays
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.42f)
                    for (i in 0 until 12) {
                        val rad = Math.toRadians((i * 30.0) + rayAngle)
                        drawLine(
                            color = burstColor.copy(alpha = 0.22f),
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
                    text = if (isRedMythic) "✦ 神话红光降临 ✦" else "✦ 传奇金光敕召 ✦",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                )
            }

            // Lower 42%: Pull Summary Strip & Confirm CTA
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
                                    text = if (item.isNew) "NEW!" else item.rarity.label.take(2),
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
                                    text = "碎片 +${item.shardsGranted}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    CrtTerminalBox {
                        Text(
                            text = "> 已自动折算对应英雄碎片并存入战团档案，可前往【远征战团】突破星级！",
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
