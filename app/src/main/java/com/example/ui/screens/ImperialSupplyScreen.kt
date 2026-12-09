package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.HeroCatalog
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.GachaRevealState
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.TemptationRewardKind
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.EquipmentArtCanvas
import com.example.ui.components.GoldFoilText
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.GothicFrameVariant
import com.example.ui.components.HeroPortraitStage
import com.example.ui.components.HeroPortraitThumb
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaxSealBadge
import com.example.ui.components.formatCompactNumber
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
    onEquipGachaPull: (Int) -> Unit,
    onTriggerLilithPack: (TemptationRewardKind) -> Unit,
    onOpenSmelter: () -> Unit,
    onOpenShipDock: () -> Unit,
    onExchangeSweepTicketsCrystal: () -> Unit,
    onClaimBattlePass: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = 英雄商敕, 1 = 军械圣殿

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
        // Top Sub-Tab Switcher: 英雄商敕 | 军械圣殿
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClickableChip(
                    label = "英雄商敕 & 战令",
                    selected = subTab == 0,
                    accent = BrassBright,
                    onClick = { subTab = 0 },
                    testTag = "supply_subtab_heroes",
                    modifier = Modifier.weight(1f)
                )
                ClickableChip(
                    label = "✦ 军械圣殿 (装备抽卡/炫彩)",
                    selected = subTab == 1,
                    accent = Color(0xFFFF66E5),
                    onClick = { subTab = 1 },
                    testTag = "supply_subtab_armament",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // VIP + Tickets + Stones + Smelter Banner
        item {
            GothicCard(variant = GothicFrameVariant.GOLDEN_HALL, borderColor = BrassGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaxSealBadge(text = "金座商敕 VIP.${state.vipLevel}")
                            Spacer(Modifier.width(6.dp))
                            GoldFoilText(
                                text = "累充 ¥${state.totalSimulatedSpendRmb}",
                                fontSize = 13.5.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "抽券:${state.pullTickets} · 扫荡券:${state.sweepTickets} · 强化石:${formatCompactNumber(state.starforgeStones)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        GothicActionButton(
                            text = "皇家船坞",
                            onClick = onOpenShipDock,
                            testTag = "supply_open_ship_dock_button"
                        )
                        GothicActionButton(
                            text = "熔炼炉",
                            onClick = onOpenSmelter,
                            isCrt = true,
                            testTag = "supply_open_smelter_button"
                        )
                    }
                }
            }
        }

        if (subTab == 0) {
            // ==================== TAB 0: 英雄商敕 ====================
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
                        text = "概率：绿46% · 蓝30% · 紫15% · 金7% · 红2%（十连保底紫+）",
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

            // Forbidden Prismatic Deal Entry (Summons Lilith!)
            item {
                GothicCard(variant = GothicFrameVariant.VELVET_LILITH, borderColor = Color(0xFFFF4DA6)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EquipmentArtCanvas(
                            slot = EquipSlot.WEAPON,
                            rarity = EquipRarity.PRISMATIC,
                            set = EquipSet.CELESTIAL_PRISM,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "♡ 禁忌炫彩装备特惠 · 莉莉丝密匣",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFFF79C6),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "点击开启极乐商会秘境侍女专属诱惑契约（800%返利）",
                                style = MaterialTheme.typography.labelSmall,
                                color = Parchment
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    GothicActionButton(
                        text = "✦ 拜访靡音妖姬·莉莉丝 ✦",
                        onClick = { onTriggerLilithPack(TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL) },
                        isCrimson = true,
                        testTag = "supply_open_lilith_deal",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Warp Skip Privilege Card & Sweep Ticket Supply Card (v5)
            item {
                val warpUnlocked = state.hasWarpPrivilege
                GothicCard(borderColor = if (warpUnlocked) CrtGreen else Color(0xFF66E3FF)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WaxSealBadge(text = "⚡ 曲速跃迁 & 扫荡补给")
                        Text(
                            text = if (warpUnlocked) {
                                if (state.vipLevel >= 4 && !state.warpPrivilegeOwned) "VIP4 免费已激活" else "特权已永久激活"
                            } else "VIP4免费 或 ¥30永久",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (warpUnlocked) CrtGreen else Color(0xFF66E3FF),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "曲速跃迁特权卡 · 跳过动画一键连推5关",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassBright
                    )
                    Text(
                        text = "• 解锁远征【⚡ 曲速秒过】与【⚡ 一键连推5关】高速刷关（战力≥推荐95%秒通）\n• 购买附赠：扫荡券 ×30 + 虚空晶 ×1,280 + 星铸强化石 ×3,000",
                        style = MaterialTheme.typography.labelSmall,
                        color = Parchment
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GothicActionButton(
                            text = if (warpUnlocked) "✓ 曲速特权生效中" else "¥30 解锁曲速特权",
                            onClick = { onTriggerLilithPack(TemptationRewardKind.WARP_PRIVILEGE_30) },
                            enabled = !warpUnlocked,
                            isCrimson = !warpUnlocked,
                            testTag = "buy_warp_privilege_button",
                            modifier = Modifier.weight(1.1f)
                        )
                        GothicActionButton(
                            text = "¥12 扫荡包(20券+180兵)",
                            onClick = { onTriggerLilithPack(TemptationRewardKind.SWEEP_PACK_12) },
                            testTag = "buy_sweep_pack_12_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val leftCrystalBuy = (3 - state.dailyCrystalSweepBought).coerceAtLeast(0)
                    GothicActionButton(
                        text = "300 虚空晶限量兑换 5张扫荡券（今日剩 $leftCrystalBuy/3 · 现有 ${state.sweepTickets} 张）",
                        onClick = onExchangeSweepTicketsCrystal,
                        enabled = leftCrystalBuy > 0 && state.voidCrystals >= 300L,
                        isCrt = true,
                        testTag = "exchange_sweep_tickets_crystal_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // First Charge ¥6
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
                        text = "• 黄金鹰徽号涂装：全舰订单与打捞收益永久 +35%\n• 附赠 铁龙碎片 ×80 & 虚空晶 ×680",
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

            // Auto-Servitor Chip ¥12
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
                    Text(text = "机仆全自动托管芯片", style = MaterialTheme.typography.titleMedium, color = BrassBright)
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

            // Battle Pass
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
                                    Text("奖励：虚空晶 +${240 + stageGoal * 60} · 抽券 +2 · 碎片 ×35", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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
        } else {
            // ==================== TAB 1: 军械圣殿 (装备抽卡与礼包) ====================
            item {
                GothicCard(variant = GothicFrameVariant.PRISMATIC_SUPREME, borderColor = EquipRarity.PRISMATIC.color) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WaxSealBadge(text = "军械圣殿 · 7品级铸装池")
                        Text(
                            text = "保底：${state.equipGachaPity} / 30 必出红/炫彩",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "8大装备槽位 · 4大套装随机铸造（含至臻炫彩惊喜掉落！）",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassBright
                    )
                    Text(
                        text = "白30% · 绿28% · 蓝20% · 紫13% · 橙6% · 红2.5% · 炫彩0.5%（十连保底紫+，30抽保底红/炫彩）",
                        style = MaterialTheme.typography.labelSmall,
                        color = Parchment
                    )
                    Spacer(Modifier.height(8.dp))
                    // Preview row of iconic Prismatic & Red gear artworks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EquipmentArtCanvas(EquipSlot.WEAPON, EquipRarity.PRISMATIC, EquipSet.CELESTIAL_PRISM, Modifier.size(54.dp))
                        EquipmentArtCanvas(EquipSlot.ARMOR, EquipRarity.RED, EquipSet.IRON_SANCTUARY, Modifier.size(54.dp))
                        EquipmentArtCanvas(EquipSlot.BANNER, EquipRarity.PRISMATIC, EquipSet.CELESTIAL_PRISM, Modifier.size(54.dp))
                        EquipmentArtCanvas(EquipSlot.HEAD, EquipRarity.ORANGE, EquipSet.BLOOD_CARNAGE, Modifier.size(54.dp))
                        EquipmentArtCanvas(EquipSlot.CLOAK, EquipRarity.PURPLE, EquipSet.MACHINE_OVERDRIVE, Modifier.size(54.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.equipGachaPity / 30f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EquipRarity.PRISMATIC.color,
                        trackColor = IronPanel
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GothicActionButton(
                            text = "装备单抽 (180晶)",
                            onClick = { onEquipGachaPull(1) },
                            testTag = "equip_gacha_pull_1",
                            modifier = Modifier.weight(1f)
                        )
                        GothicActionButton(
                            text = "装备十连 (1600晶)",
                            onClick = { onEquipGachaPull(10) },
                            isCrimson = true,
                            testTag = "equip_gacha_pull_10",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "极乐商会 · 禁忌军械直购礼盒",
                    subtitle = "点击任意礼盒将召唤【靡音妖姬·莉莉丝】确认沙盒契约"
                )
            }

            // Pack 1: 首充紫装套 ¥6
            item {
                ArmamentPackCard(
                    title = "首充紫装四件套 · 铁卫/血刃启航匣",
                    subtitle = "立得4件随机部位史诗紫装 + 星铸强化石 ×1,500 + 虚空晶 ×680",
                    priceLabel = "¥6 模拟契约",
                    slot = EquipSlot.CHEST,
                    rarity = EquipRarity.PURPLE,
                    set = EquipSet.IRON_SANCTUARY,
                    testTag = "armament_pack_purple_6",
                    onClick = { onTriggerLilithPack(TemptationRewardKind.PURPLE_SET_PACK) }
                )
            }

            // Pack 2: 68元橙装自选箱
            item {
                ArmamentPackCard(
                    title = "68元传说橙装四件套自选箱",
                    subtitle = "立得4件高阶传说橙装（激活4件套装特效）+ 星铸强化石 ×6,000 + 虚空晶 ×1,980",
                    priceLabel = "¥68 模拟契约",
                    slot = EquipSlot.HANDS,
                    rarity = EquipRarity.ORANGE,
                    set = EquipSet.BLOOD_CARNAGE,
                    testTag = "armament_pack_orange_68",
                    onClick = { onTriggerLilithPack(TemptationRewardKind.ORANGE_SELECT_PACK) }
                )
            }

            // Pack 3: 328元炫彩至尊武器箱
            item {
                ArmamentPackCard(
                    title = "328元苍穹至尊·炫彩武器箱",
                    subtitle = "必得【苍穹至尊·炫彩武器(25x倍率+4顶配词条)】+ 红·苍穹旗帜 + 强化石 ×20,000",
                    priceLabel = "¥328 模拟契约",
                    slot = EquipSlot.WEAPON,
                    rarity = EquipRarity.PRISMATIC,
                    set = EquipSet.CELESTIAL_PRISM,
                    testTag = "armament_pack_prismatic_328",
                    onClick = { onTriggerLilithPack(TemptationRewardKind.PRISMATIC_WEAPON_PACK) }
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun ArmamentPackCard(
    title: String,
    subtitle: String,
    priceLabel: String,
    slot: EquipSlot,
    rarity: EquipRarity,
    set: EquipSet,
    testTag: String,
    onClick: () -> Unit
) {
    val cardVariant = when (rarity) {
        EquipRarity.PRISMATIC -> GothicFrameVariant.PRISMATIC_SUPREME
        EquipRarity.RED, EquipRarity.ORANGE -> GothicFrameVariant.GOLDEN_HALL
        else -> GothicFrameVariant.VELVET_LILITH
    }
    GothicCard(variant = cardVariant, borderColor = rarity.color) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EquipmentArtCanvas(slot = slot, rarity = rarity, set = set, modifier = Modifier.size(62.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = rarity.color, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Parchment)
            }
        }
        Spacer(Modifier.height(8.dp))
        GothicActionButton(
            text = "♡ $priceLabel · 呼出莉莉丝契约 ♡",
            onClick = onClick,
            isCrimson = rarity.ordinal >= EquipRarity.ORANGE.ordinal,
            testTag = testTag,
            modifier = Modifier.fillMaxWidth()
        )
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
                    .fillMaxHeight(0.56f)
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
                            val hInst = state.heroes[item.heroId]
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(IronPanel)
                                    .border(1.5.dp, item.rarity.color, RoundedCornerShape(6.dp))
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Every pulled hero displays its bespoke portrait!
                                if (h != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .border(1.dp, item.rarity.color, RoundedCornerShape(5.dp))
                                    ) {
                                        HeroPortraitThumb(
                                            template = h,
                                            customPortraitUri = hInst?.customPortraitUri,
                                            haloAngle = rayAngle * 0.4f,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    text = if (item.isNew) "NEW! ${item.rarity.shortLabel}" else item.rarity.label.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isNew) CrtGreen else item.rarity.color,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = h?.name?.substringAfter("·", h.name) ?: item.heroId,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrassBright,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (item.isNew) "${item.rarity.initialStar}★ 整卡" else "碎片 +${item.shardsGranted}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Parchment
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    CrtTerminalBox {
                        Text(
                            text = "> 多余碎片可在【基因熔炼炉】熔炼精粹，向上兑换高阶万能碎片！",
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
