package com.example.ui.screens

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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.data.SectorMapData
import com.example.game.model.GameState
import com.example.game.model.SectorNode
import com.example.game.model.SlgFaction
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.WaxCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun StarSectorScreen(
    state: GameState,
    squadPower: Int,
    onSelectSector: (Int) -> Unit,
    onSimulateBattleRound: () -> Unit,
    onClaimAllianceAid: () -> Unit,
    onClaimAllianceLoot: () -> Unit,
    onAttackNode: (nodeId: String, isBlitz: Boolean) -> Unit,
    onReinforceNode: (nodeId: String) -> Unit,
    onCrystalRepairNode: (nodeId: String) -> Unit,
    onRepairFleet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSector = state.selectedSector.coerceIn(1, 3)
    val sectorNodes = remember(state.sectorNodes, activeSector) {
        state.sectorNodes.filter { it.sectorId == activeSector }
    }
    val sectorMeta = remember(activeSector) {
        SectorMapData.sectors.find { it.id == activeSector } ?: SectorMapData.sectors.first()
    }

    var selectedNodeId by remember(activeSector) {
        mutableStateOf(
            sectorNodes.firstOrNull { !it.captured }?.id ?: sectorNodes.firstOrNull()?.id.orEmpty()
        )
    }
    LaunchedEffect(activeSector, sectorNodes.size) {
        if (sectorNodes.none { it.id == selectedNodeId }) {
            selectedNodeId = sectorNodes.firstOrNull { !it.captured }?.id ?: sectorNodes.firstOrNull()?.id.orEmpty()
        }
    }

    val selectedNode = sectorNodes.find { it.id == selectedNodeId } ?: sectorNodes.firstOrNull()
    val totalScore = state.sectorNodes.filter { it.captured }.sumOf { it.score }
    val playerOwnedInSector = sectorNodes.count { it.captured }
    val factionCounts = remember(sectorNodes) {
        SlgFaction.entries.associateWith { f -> sectorNodes.count { it.owner == f } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Alliance Header + Aid + Shared Loot
        item {
            GothicCard(borderColor = BrassGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaxSealBadge(text = "商盟")
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "苍穹东境商盟 · 五方星域混战",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "全星域总积分 $totalScore · 已解锁第 ${state.unlockedSectorMax}/3 星区 · 兵力 ${state.manpower}/${state.maxManpower}",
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
                        text = if (state.allianceAidClaimed) "今日已互助" else "联盟互助 (+兵力/物资)",
                        onClick = onClaimAllianceAid,
                        enabled = !state.allianceAidClaimed,
                        isCrt = true,
                        testTag = "alliance_aid_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "共享战利品 (${state.allianceLootCount})",
                        onClick = onClaimAllianceLoot,
                        enabled = state.allianceLootCount > 0,
                        testTag = "alliance_loot_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Live 【星域军情战报条】 + Manual AI War Simulation Trigger
        item {
            val latestLog = state.sectorLogs.firstOrNull()
            val hasPlayerAlert = latestLog?.isPlayerAlert == true
            GothicCard(
                borderColor = if (hasPlayerAlert) CrimsonBright else BrassDim,
                contentPadding = PaddingValues(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasPlayerAlert) "⚠ 星域军情警报（实时混战）" else "✦ 星域军情战报条（每25秒自动交火）",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hasPlayerAlert) CrimsonBright else BrassBright,
                        fontWeight = FontWeight.Bold
                    )
                    GothicActionButton(
                        text = "立即推演一轮战局",
                        onClick = onSimulateBattleRound,
                        isCrimson = hasPlayerAlert,
                        isCrt = !hasPlayerAlert,
                        testTag = "sector_simulate_round_button"
                    )
                }
                Spacer(Modifier.height(6.dp))
                CrtTerminalBox {
                    if (state.sectorLogs.isEmpty()) {
                        Text(
                            text = "> [INTEL] 五方舰队正在边境星路集结，点击上方按钮可立即推演 AI 实时攻防！",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    } else {
                        state.sectorLogs.take(3).forEach { log ->
                            Text(
                                text = "> ${log.message}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (log.isPlayerAlert) CrimsonBright else CrtGreen,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. 3-Sector Progressive Switcher + 5-Faction Territory Legend
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SectorMapData.sectors.forEach { meta ->
                        val unlocked = meta.id <= state.unlockedSectorMax
                        val selected = meta.id == activeSector
                        val owned = state.sectorNodes.count { it.sectorId == meta.id && it.captured }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        selected -> BrassGold.copy(alpha = 0.22f)
                                        unlocked -> IronPanel
                                        else -> ObsidianHull
                                    }
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = when {
                                        selected -> CrtGreen
                                        unlocked -> BrassDim
                                        else -> TextSecondary.copy(alpha = 0.35f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectSector(meta.id) }
                                .padding(horizontal = 6.dp, vertical = 7.dp)
                                .testTag("sector_switch_${meta.id}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!unlocked) {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = "未解锁星区",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Text(
                                        text = "第${meta.id}星区",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) CrtGreen else if (unlocked) BrassBright else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (unlocked) "我盟 $owned/${meta.nodeCount}" else "${meta.nodeCount}点·未解锁",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (owned >= meta.nodeCount) CrtGreen else TextSecondary
                                )
                            }
                        }
                    }
                }

                // 5-Faction live territory chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SlgFaction.entries, key = { it.name }) { faction ->
                        val cnt = factionCounts[faction] ?: 0
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(IronPanel)
                                .border(1.dp, faction.color.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(faction.color)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${faction.shortName}:$cnt",
                                style = MaterialTheme.typography.labelSmall,
                                color = faction.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4. Interactive Pannable & Zoomable Multi-Faction Star Map Canvas
        item {
            SectionHeader(
                title = "${sectorMeta.name}（我盟实控 $playerOwnedInSector/${sectorMeta.nodeCount}）",
                subtitle = "${sectorMeta.subtitle} · 双指缩放/拖拽星图 · 闪红环代表交火中"
            )
            DynamicSectorStarMap(
                nodes = sectorNodes,
                selectedNodeId = selectedNodeId,
                nowMs = state.nowMs,
                onSelectNode = { selectedNodeId = it }
            )
        }

        // 5. Selected Node Tactical Attack / Blitz / Reinforce / Repair Card
        if (selectedNode != null) {
            item {
                val adjacentPlayer = selectedNode.connectedIds.any { cid ->
                    sectorNodes.find { it.id == cid }?.captured == true
                }
                val isFriendly = selectedNode.captured
                val isBlitzWindow = !isFriendly && selectedNode.currentGarrison <= 200
                val isRecentlyHit = (state.nowMs - selectedNode.lastAttackedMs) < 15_000L

                GothicCard(
                    borderColor = when {
                        isRecentlyHit -> CrimsonBright
                        isFriendly -> CrtGreen
                        isBlitzWindow -> FlameOrange
                        else -> selectedNode.owner.color
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedNode.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selectedNode.isCoreCitadel) CrimsonBright else BrassBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(6.dp))
                                WaxSealBadge(text = "${selectedNode.score}分", compact = true)
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(selectedNode.owner.color)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "当前占领：${selectedNode.owner.displayName} (Lv.${selectedNode.level})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = selectedNode.owner.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when {
                                    isFriendly && selectedNode.currentGarrison < selectedNode.maxGarrison ->
                                        "驻军防线受损：${selectedNode.currentGarrison}/${selectedNode.maxGarrison}，建议立即增援或急修防止失守！"
                                    isFriendly ->
                                        "我盟坚固要塞（${selectedNode.currentGarrison}/${selectedNode.maxGarrison}），可向相邻星路发动进攻！"
                                    !adjacentPlayer ->
                                        "星路未接通：需先占领相连的邻接据点才可跃迁攻城"
                                    isBlitzWindow ->
                                        "⚡ 守军 ≤200！立即触发【全盟闪击夺城 3x伤害】一举拿下！"
                                    else ->
                                        "敌方驻军耐久：${selectedNode.currentGarrison} / ${selectedNode.maxGarrison}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isBlitzWindow || (isFriendly && selectedNode.currentGarrison < selectedNode.maxGarrison * 0.6f)) {
                                    CrimsonBright
                                } else {
                                    Parchment
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = {
                            (selectedNode.currentGarrison.toFloat() / selectedNode.maxGarrison.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = when {
                            isFriendly -> CrtGreen
                            isBlitzWindow -> FlameOrange
                            else -> selectedNode.owner.color
                        },
                        trackColor = IronPanel
                    )

                    Spacer(Modifier.height(10.dp))

                    if (!isFriendly) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GothicActionButton(
                                text = "出征进攻 (-15兵 -20燃)",
                                onClick = { onAttackNode(selectedNode.id, false) },
                                enabled = adjacentPlayer,
                                testTag = "sector_attack_button",
                                modifier = Modifier.weight(1f)
                            )
                            if (isBlitzWindow) {
                                GothicActionButton(
                                    text = "⚡ 全盟闪击 3x!",
                                    onClick = { onAttackNode(selectedNode.id, true) },
                                    enabled = adjacentPlayer,
                                    isCrimson = true,
                                    testTag = "sector_blitz_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GothicActionButton(
                                text = "增援驻防 (-15兵 +400防)",
                                onClick = { onReinforceNode(selectedNode.id) },
                                enabled = selectedNode.currentGarrison < selectedNode.maxGarrison,
                                isCrt = true,
                                testTag = "sector_reinforce_button",
                                modifier = Modifier.weight(1f)
                            )
                            GothicActionButton(
                                text = "晶石急修 (-80晶 满防)",
                                onClick = { onCrystalRepairNode(selectedNode.id) },
                                enabled = selectedNode.currentGarrison < selectedNode.maxGarrison,
                                isCrimson = true,
                                testTag = "sector_crystal_repair_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 6. Fleet Durability Telemetry Card
        item {
            GothicCard(
                borderColor = if (state.isFleetDebuffed) CrimsonBright else BrassDim,
                contentPadding = PaddingValues(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val maxDur = state.maxFleetDurability.coerceAtLeast(1)
                    val debuffThreshold = (maxDur * 0.75).toInt()
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "远征舰队耐久：${state.fleetDurability} / $maxDur",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (state.isFleetDebuffed) CrimsonBright else BrassBright
                        )
                        Text(
                            text = if (state.isFleetDebuffed) {
                                "⚠ 耐久 < $debuffThreshold！触发【舰体受损】攻城伤害 -25%"
                            } else {
                                val siegeBonus = state.fleetBonuses.slgSiegeBonusPct.toInt()
                                val siegeNote = if (siegeBonus > 0) " · 旗舰攻城+$siegeBonus%" else ""
                                "战团战力 $squadPower$siegeNote · 20:00会战+25%"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isFleetDebuffed) CrimsonBright else CrtGreen
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GothicActionButton(
                        text = "整备维修",
                        onClick = onRepairFleet,
                        testTag = "fleet_repair_button"
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (state.fleetDurability.toFloat() / state.maxFleetDurability.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (state.isFleetDebuffed) CrimsonBright else CrtGreen,
                    trackColor = IronPanel
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun DynamicSectorStarMap(
    nodes: List<SectorNode>,
    selectedNodeId: String,
    nowMs: Long,
    onSelectNode: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sector_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    var zoom by remember(nodes.firstOrNull()?.sectorId) { mutableFloatStateOf(1f) }
    var panX by remember(nodes.firstOrNull()?.sectorId) { mutableFloatStateOf(0f) }
    var panY by remember(nodes.firstOrNull()?.sectorId) { mutableFloatStateOf(0f) }

    val mapHeight = if (nodes.size >= 15) 360.dp else if (nodes.size >= 10) 320.dp else 280.dp

    val labelPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 21f
            color = android.graphics.Color.parseColor("#ECE5D5")
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }
    val subPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 18f
            color = android.graphics.Color.parseColor("#38FF7A")
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    var mapW by remember { mutableFloatStateOf(360f) }
    var mapH by remember { mutableFloatStateOf(300f) }

    fun nodeScreenOffset(node: SectorNode, w: Float, h: Float): Offset {
        val baseX = node.normX * w
        val baseY = node.normY * h
        val sx = (baseX - w / 2f) * zoom + w / 2f + panX
        val sy = (baseY - h / 2f) * zoom + h / 2f + panY
        return Offset(sx, sy)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(mapHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF1A1220), Color(0xFF0C1018), ObsidianHull)
                )
            )
            .border(BorderStroke(1.5.dp, BrassDim), RoundedCornerShape(8.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("star_sector_map_canvas")
                .pointerInput(nodes, zoom, panX, panY) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val newZoom = (zoom * gestureZoom).coerceIn(0.85f, 2.15f)
                        zoom = newZoom
                        val maxPan = 220f * newZoom
                        panX = (panX + pan.x).coerceIn(-maxPan, maxPan)
                        panY = (panY + pan.y).coerceIn(-maxPan, maxPan)
                    }
                }
                .pointerInput(nodes, zoom, panX, panY) {
                    detectTapGestures { tap ->
                        if (mapW <= 0f || mapH <= 0f) return@detectTapGestures
                        val hit = nodes.minByOrNull { n ->
                            val pt = nodeScreenOffset(n, mapW, mapH)
                            hypot((pt.x - tap.x).toDouble(), (pt.y - tap.y).toDouble())
                        }
                        if (hit != null) {
                            val pt = nodeScreenOffset(hit, mapW, mapH)
                            if (hypot((pt.x - tap.x).toDouble(), (pt.y - tap.y).toDouble()) < 88.0 * zoom.coerceAtLeast(1f)) {
                                onSelectNode(hit.id)
                            }
                        }
                    }
                }
        ) {
            mapW = size.width
            mapH = size.height

            // Starfield rings
            val centerPt = Offset(size.width * 0.5f + panX * 0.4f, size.height * 0.48f + panY * 0.4f)
            drawCircle(BrassDim.copy(alpha = 0.14f), size.minDimension * 0.30f * zoom, centerPt, style = Stroke(1.2f))
            drawCircle(BrassDim.copy(alpha = 0.10f), size.minDimension * 0.52f * zoom, centerPt, style = Stroke(1.2f))

            // Draw connected hyperlane edges
            val drawnEdges = mutableSetOf<String>()
            nodes.forEach { a ->
                val ptA = nodeScreenOffset(a, size.width, size.height)
                a.connectedIds.forEach { bId ->
                    val edgeKey = listOf(a.id, bId).sorted().joinToString("-")
                    if (edgeKey in drawnEdges) return@forEach
                    drawnEdges.add(edgeKey)
                    val b = nodes.find { it.id == bId } ?: return@forEach
                    val ptB = nodeScreenOffset(b, size.width, size.height)
                    val bothPlayer = a.captured && b.captured
                    val frontLine = a.owner != b.owner && (a.captured || b.captured)
                    drawLine(
                        color = when {
                            bothPlayer -> SlgFaction.PLAYER_ALLIANCE.color.copy(alpha = 0.85f)
                            frontLine -> CrimsonBright.copy(alpha = 0.72f)
                            a.owner == b.owner -> a.owner.color.copy(alpha = 0.45f)
                            else -> BrassDim.copy(alpha = 0.30f)
                        },
                        start = ptA,
                        end = ptB,
                        strokeWidth = if (bothPlayer) 3.8f else if (frontLine) 3f else 2f,
                        pathEffect = if (bothPlayer) null else PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
                    )
                }
            }

            // Draw nodes
            val baseNodeR = if (nodes.size >= 15) 18f else if (nodes.size >= 10) 21f else 25f
            nodes.forEach { node ->
                val pt = nodeScreenOffset(node, size.width, size.height)
                val cx = pt.x
                val cy = pt.y
                val radius = (if (node.isCoreCitadel) baseNodeR * 1.38f else baseNodeR) * zoom.coerceIn(0.9f, 1.35f)
                val isSelected = node.id == selectedNodeId
                val isBlitz = !node.captured && node.currentGarrison <= 200
                val isUnderAttack = (nowMs - node.lastAttackedMs) < 15_000L

                // Combat alert flash ring when recently attacked!
                if (isUnderAttack) {
                    drawCircle(
                        color = CrimsonBright.copy(alpha = 0.45f),
                        radius = radius * (1.35f * pulse),
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = radius * (1.12f * pulse),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2f)
                    )
                } else if (isSelected || isBlitz) {
                    drawCircle(
                        color = (if (isBlitz) FlameOrange else FrostCyan).copy(alpha = 0.28f),
                        radius = radius * (1.28f * pulse),
                        center = Offset(cx, cy)
                    )
                }

                val hexPath = Path().apply {
                    val sides = if (node.isCoreCitadel) 8 else 6
                    for (i in 0 until sides) {
                        val angle = (2.0 * PI / sides * i - PI / 6.0)
                        val px = cx + (cos(angle) * radius).toFloat()
                        val py = cy + (sin(angle) * radius).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }

                val fillColor = Color(android.graphics.Color.parseColor(node.owner.fillHex))
                val strokeColor = when {
                    isSelected -> Color.White
                    isBlitz -> FlameOrange
                    else -> node.owner.color
                }

                drawPath(hexPath, color = fillColor)
                drawPath(hexPath, color = strokeColor, style = Stroke(width = if (isSelected) 4.5f else 2.6f))

                // Short name below & garrison inside
                val shortName = node.name.substringAfter('·').take(5)
                labelPaint.textSize = (if (nodes.size >= 15) 18f else 21f) * zoom.coerceIn(0.85f, 1.25f)
                drawContext.canvas.nativeCanvas.drawText(shortName, cx, cy + radius + labelPaint.textSize + 2f, labelPaint)

                subPaint.textSize = (if (nodes.size >= 15) 15f else 17f) * zoom.coerceIn(0.85f, 1.2f)
                subPaint.color = when {
                    node.captured -> android.graphics.Color.parseColor("#38BDF8")
                    isBlitz -> android.graphics.Color.parseColor("#FF5C6A")
                    else -> android.graphics.Color.parseColor("#EBD08A")
                }
                val centerLabel = if (node.isCoreCitadel) "★${node.currentGarrison}" else "${node.currentGarrison}"
                drawContext.canvas.nativeCanvas.drawText(centerLabel, cx, cy + 5f, subPaint)
            }
        }

        // Top-right Zoom & Recenter HUD controls
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MapMiniControl(icon = Icons.Filled.ZoomIn, desc = "放大星图") {
                zoom = (zoom + 0.25f).coerceAtMost(2.15f)
            }
            MapMiniControl(icon = Icons.Filled.ZoomOut, desc = "缩小星图") {
                zoom = (zoom - 0.25f).coerceAtLeast(0.85f)
            }
            MapMiniControl(icon = Icons.Filled.MyLocation, desc = "重置星图视角") {
                zoom = 1f
                panX = 0f
                panY = 0f
            }
        }
    }
}

@Composable
private fun MapMiniControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(SteelPlate.copy(alpha = 0.88f))
            .border(1.dp, BrassGold.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = desc, tint = BrassBright, modifier = Modifier.size(16.dp))
    }
}
