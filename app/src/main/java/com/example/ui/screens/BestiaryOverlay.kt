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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.EnemiesData
import com.example.game.data.HeroCatalog
import com.example.game.model.BestiarySealTier
import com.example.game.model.EnemyFaction
import com.example.game.model.EnemyTemplate
import com.example.game.model.GameState
import com.example.game.pixel.PixelUnitRenderer.drawPixelUnit
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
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
import com.example.ui.theme.VoidPurple

@Composable
fun BestiaryOverlay(
    state: GameState,
    onClaimSeal: (enemyId: String, tier: BestiarySealTier) -> Unit,
    onClaimAll: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    var selectedFaction by remember { mutableStateOf<EnemyFaction?>(null) }
    val globalBonus = remember(state.claimedBestiaryRewards) {
        HeroCatalog.computeBestiaryGlobalBonus(state)
    }

    val infinite = rememberInfiniteTransition(label = "prismatic_seal")
    val rainbowRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_angle"
    )
    val animFrame = if ((rainbowRotation / 90f).toInt() % 2 == 0) 0 else 1

    val filteredEnemies = remember(selectedFaction) {
        if (selectedFaction == null) EnemiesData.allEnemies
        else EnemiesData.byFaction(selectedFaction!!)
    }

    val claimableCount = remember(state.enemyKills, state.claimedBestiaryRewards) {
        var count = 0
        EnemiesData.allEnemies.forEach { e ->
            val k = state.enemyKills[e.id] ?: 0
            BestiarySealTier.entries.forEach { t ->
                if (k >= t.killsRequired && "${e.id}:${t.killsRequired}" !in state.claimedBestiaryRewards) {
                    count++
                }
            }
        }
        count
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianHull
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteelPlate)
                    .border(BorderStroke(1.dp, BrassDim))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("bestiary_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = BrassBright
                        )
                    }
                    Column {
                        Text(
                            text = "异形与异端肃清图鉴 (30种)",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright
                        )
                        Text(
                            text = "进度：${globalBonus.totalClaimedSeals} / ${globalBonus.totalPossibleSeals} 圣印 · 500杀解锁动态炫彩棱镜边框",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                }
                GothicActionButton(
                    text = if (claimableCount > 0) "一键领($claimableCount)" else "已全领",
                    onClick = onClaimAll,
                    enabled = claimableCount > 0,
                    isCrt = claimableCount > 0,
                    testTag = "bestiary_claim_all_button"
                )
            }

            // Global Progress & Permanent Stat Summary
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                LinearProgressIndicator(
                    progress = {
                        (globalBonus.totalClaimedSeals.toFloat() / globalBonus.totalPossibleSeals.coerceAtLeast(1))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = BrassBright,
                    trackColor = IronPanel
                )
                Spacer(Modifier.height(6.dp))
                CrtTerminalBox {
                    Text(
                        text = String.format(
                            "图鉴永久全局加成 // 攻击 +%.1f%% | 生命 +%.1f%% | 拾荒 +%.1f%% | 暴击 +%.1f%%",
                            globalBonus.atkPct, globalBonus.hpPct, globalBonus.salvagePct, globalBonus.critPct
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                }
                Spacer(Modifier.height(8.dp))

                // 7 Faction Filter Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClickableChip(
                        label = "全部 (30)",
                        selected = selectedFaction == null,
                        accent = BrassBright,
                        onClick = { selectedFaction = null },
                        testTag = "bestiary_tab_all"
                    )
                    EnemyFaction.entries.forEach { faction ->
                        ClickableChip(
                            label = faction.displayName,
                            selected = selectedFaction == faction,
                            accent = faction.themeColor,
                            onClick = { selectedFaction = faction },
                            testTag = "bestiary_tab_${faction.name.lowercase()}"
                        )
                    }
                }
            }

            // 30 Enemy Cards
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredEnemies, key = { it.id }) { enemy ->
                    val kills = state.enemyKills[enemy.id] ?: 0
                    BestiaryEnemyCard(
                        enemy = enemy,
                        kills = kills,
                        claimedKeys = state.claimedBestiaryRewards,
                        animFrame = animFrame,
                        rainbowRotation = rainbowRotation,
                        onClaimTier = { tier -> onClaimSeal(enemy.id, tier) }
                    )
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun BestiaryEnemyCard(
    enemy: EnemyTemplate,
    kills: Int,
    claimedKeys: Set<String>,
    animFrame: Int,
    rainbowRotation: Float,
    onClaimTier: (BestiarySealTier) -> Unit
) {
    val isPrismaticUnlocked = kills >= BestiarySealTier.PRISMATIC.killsRequired

    val prismaticColors = remember {
        listOf(
            Color(0xFFFF3B6B),
            Color(0xFFFFB830),
            Color(0xFF38FF7A),
            Color(0xFF38BDF8),
            Color(0xFFB36BFF),
            Color(0xFFFF3B6B)
        )
    }

    val cardModifier = if (isPrismaticUnlocked) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SteelPlate)
            .drawWithContent {
                drawContent()
                rotate(rainbowRotation, pivot = Offset(size.width / 2f, size.height / 2f)) {
                    drawRoundRect(
                        brush = Brush.sweepGradient(prismaticColors),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 7f)
                    )
                }
            }
    } else {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SteelPlate)
            .border(
                1.dp,
                if (kills > 0) enemy.faction.themeColor.copy(alpha = 0.65f) else BrassDim.copy(alpha = 0.35f),
                RoundedCornerShape(8.dp)
            )
    }

    Column(
        modifier = cardModifier.padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pixel Sprite Box rendered via modular drawPixelUnit
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianHull)
                    .border(
                        1.dp,
                        if (isPrismaticUnlocked) FrostCyan else enemy.faction.themeColor.copy(alpha = 0.7f),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val scale = if (enemy.tier.isBoss) 2.0f else 2.6f
                    drawPixelUnit(
                        config = enemy.pixelConfig,
                        centerX = size.width * 0.5f,
                        centerY = size.height * 0.54f,
                        pixelScale = scale,
                        frame = animFrame,
                        animPhaseSec = rainbowRotation / 60f
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = enemy.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isPrismaticUnlocked) FrostCyan else BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(5.dp))
                        if (isPrismaticUnlocked) {
                            WaxSealBadge(text = "炫彩圣印")
                        }
                    }
                    Text(
                        text = "击杀 $kills",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (kills >= 500) CrtGreen else BrassBright
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = enemy.faction.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = enemy.faction.themeColor
                    )
                    Text(
                        text = "· ${enemy.tier.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enemy.tier.isBoss) CrimsonBright else Parchment
                    )
                }
                Text(
                    text = enemy.traitDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 2
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 4-Tier Achievement Seal Row (Bronze 10 / Silver 50 / Gold 200 / Prismatic 500)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            BestiarySealTier.entries.forEach { tier ->
                val key = "${enemy.id}:${tier.killsRequired}"
                val claimed = key in claimedKeys
                val unlocked = kills >= tier.killsRequired
                val accent = when (tier) {
                    BestiarySealTier.BRONZE -> Color(0xFFCD7F32)
                    BestiarySealTier.SILVER -> Color(0xFFCBD5E1)
                    BestiarySealTier.GOLD -> BrassBright
                    BestiarySealTier.PRISMATIC -> VoidPurple
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when {
                                claimed -> CrtGreen.copy(alpha = 0.14f)
                                unlocked -> accent.copy(alpha = 0.25f)
                                else -> IronPanel
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                claimed -> CrtGreen
                                unlocked -> accent
                                else -> BrassDim.copy(alpha = 0.35f)
                            },
                            RoundedCornerShape(4.dp)
                        )
                        .clickable(enabled = unlocked && !claimed) { onClaimTier(tier) }
                        .padding(vertical = 4.dp, horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${tier.label}(${tier.killsRequired})",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                claimed -> CrtGreen
                                unlocked -> accent
                                else -> TextSecondary
                            }
                        )
                        Text(
                            text = when {
                                claimed -> "已领"
                                unlocked -> "领+${tier.crystalReward}晶"
                                else -> "+${tier.crystalReward}晶"
                            },
                            fontSize = 9.sp,
                            color = if (unlocked && !claimed) BrassBright else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
