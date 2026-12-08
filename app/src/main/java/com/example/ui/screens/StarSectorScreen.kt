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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.game.model.GameState
import com.example.game.model.SectorNode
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
    onClaimAllianceAid: () -> Unit,
    onClaimAllianceLoot: () -> Unit,
    onAttackNode: (nodeId: String, isBlitz: Boolean) -> Unit,
    onRepairFleet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedNodeId by remember { mutableStateOf("n_ork_e") }
    val selectedNode = state.sectorNodes.find { it.id == selectedNodeId } ?: state.sectorNodes.firstOrNull()
    val totalScore = state.sectorNodes.filter { it.captured }.sumOf { it.score }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Alliance Header (苍穹东境商盟) + Aid + Shared Loot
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
                                text = "苍穹东境商盟",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrassBright
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "无感入盟 · 当前星域积分 $totalScore 分 · 每日 20:00 星域会战开启中",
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
                        text = if (state.allianceAidClaimed) "今日已互助" else "一键联盟互助",
                        onClick = onClaimAllianceAid,
                        enabled = !state.allianceAidClaimed,
                        isCrt = true,
                        testTag = "alliance_aid_button",
                        modifier = Modifier.weight(1f)
                    )
                    GothicActionButton(
                        text = "共享战利品箱 (${state.allianceLootCount})",
                        onClick = onClaimAllianceLoot,
                        enabled = state.allianceLootCount > 0,
                        testTag = "alliance_loot_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Fleet Durability Meter (2000 max, <1500 triggers -25% Combat Debuff!)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "出征舰队耐久：${state.fleetDurability} / 2000",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (state.isFleetDebuffed) CrimsonBright else BrassBright
                        )
                        Text(
                            text = if (state.isFleetDebuffed) {
                                "⚠ 耐久低于 1500！已触发【舰体受损】战力衰减 -25% DEBUFF"
                            } else {
                                "耐久 ≥ 1500 保持满额战力 ($squadPower) · 20:00会战攻城 +25%"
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
                    progress = { (state.fleetDurability / 2000f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (state.isFleetDebuffed) CrimsonBright else CrtGreen,
                    trackColor = IronPanel
                )
            }
        }

        // 3. Interactive 7-Node Connected Hex Star Map Canvas
        item {
            SectionHeader(
                title = "星域七大据点星图（点击节点部署攻城）",
                subtitle = "外围绿皮前哨 → 3级星港 → 7级裂隙站 → 核心15级【圣山星堡 200分】"
            )
            StarSectorHexMap(
                nodes = state.sectorNodes,
                selectedNodeId = selectedNodeId,
                onSelectNode = { selectedNodeId = it }
            )
        }

        // 4. Selected Node Tactical Siege & Blitz Control Card
        if (selectedNode != null) {
            item {
                val adjacentCaptured = selectedNode.connectedIds.any { cid ->
                    state.sectorNodes.find { it.id == cid }?.captured == true
                }
                val isBlitzWindow = !selectedNode.captured && selectedNode.currentGarrison <= 200

                GothicCard(
                    borderColor = when {
                        selectedNode.captured -> CrtGreen
                        isBlitzWindow -> CrimsonBright
                        else -> BrassGold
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
                                    color = if (selectedNode.isCoreCitadel) CrimsonBright else BrassBright
                                )
                                Spacer(Modifier.width(6.dp))
                                WaxSealBadge(text = "${selectedNode.score}分")
                            }
                            Text(
                                text = when {
                                    selectedNode.captured -> "状态：已被【苍穹东境商盟】实控，持续提供星域积分"
                                    !adjacentCaptured -> "状态：星路封锁，请先攻克相连的前置据点"
                                    isBlitzWindow -> "⚡ 守军低于 200！立刻发动【全员闪击夺城】造成 280% 爆破伤害！"
                                    else -> "守军兵力：${selectedNode.currentGarrison} / ${selectedNode.maxGarrison}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isBlitzWindow) CrimsonBright else Parchment
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = {
                            if (selectedNode.captured) 1f
                            else (selectedNode.currentGarrison.toFloat() / selectedNode.maxGarrison.coerceAtLeast(1))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (selectedNode.captured) CrtGreen else if (isBlitzWindow) FlameOrange else WaxCrimson,
                        trackColor = IronPanel
                    )

                    Spacer(Modifier.height(10.dp))

                    if (!selectedNode.captured) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GothicActionButton(
                                text = "派遣主力攻打 (-30燃料)",
                                onClick = { onAttackNode(selectedNode.id, false) },
                                enabled = adjacentCaptured,
                                testTag = "sector_attack_button",
                                modifier = Modifier.weight(1f)
                            )
                            if (isBlitzWindow) {
                                GothicActionButton(
                                    text = "⚡ 全员闪击夺城!",
                                    onClick = { onAttackNode(selectedNode.id, true) },
                                    enabled = adjacentCaptured,
                                    isCrimson = true,
                                    testTag = "sector_blitz_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        CrtTerminalBox {
                            Text(
                                text = "> [SECURED] 商盟旗帜已升起，星路跃迁信标已向周边节点开放。",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrtGreen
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
private fun StarSectorHexMap(
    nodes: List<SectorNode>,
    selectedNodeId: String,
    onSelectNode: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sector_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val labelPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 24f
            color = android.graphics.Color.parseColor("#ECE5D5")
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }
    val subPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = 20f
            color = android.graphics.Color.parseColor("#38FF7A")
            typeface = android.graphics.Typeface.MONOSPACE
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    var mapW by remember { mutableStateOf(360f) }
    var mapH by remember { mutableStateOf(280f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(275.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF1A121C), Color(0xFF0C1018), ObsidianHull)
                )
            )
            .border(BorderStroke(1.5.dp, BrassDim), RoundedCornerShape(8.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("star_sector_map_canvas")
                .pointerInput(nodes) {
                    detectTapGestures { tap ->
                        if (mapW <= 0f || mapH <= 0f) return@detectTapGestures
                        val hit = nodes.minByOrNull { n ->
                            hypot((n.normX * mapW - tap.x).toDouble(), (n.normY * mapH - tap.y).toDouble())
                        }
                        if (hit != null && hypot((hit.normX * mapW - tap.x).toDouble(), (hit.normY * mapH - tap.y).toDouble()) < 85.0) {
                            onSelectNode(hit.id)
                        }
                    }
                }
        ) {
            mapW = size.width
            mapH = size.height

            // Draw faint star-chart coordinate rings
            drawCircle(
                color = BrassDim.copy(alpha = 0.16f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                style = Stroke(1.5f)
            )

            // Draw hyperspace supply links between connected nodes
            val drawnEdges = mutableSetOf<String>()
            nodes.forEach { a ->
                a.connectedIds.forEach { bId ->
                    val edgeKey = listOf(a.id, bId).sorted().joinToString("-")
                    if (edgeKey in drawnEdges) return@forEach
                    drawnEdges.add(edgeKey)
                    val b = nodes.find { it.id == bId } ?: return@forEach
                    val bothCaptured = a.captured && b.captured
                    val oneCaptured = a.captured || b.captured
                    drawLine(
                        color = when {
                            bothCaptured -> CrtGreen.copy(alpha = 0.75f)
                            oneCaptured -> BrassGold.copy(alpha = 0.7f)
                            else -> BrassDim.copy(alpha = 0.35f)
                        },
                        start = Offset(a.normX * size.width, a.normY * size.height),
                        end = Offset(b.normX * size.width, b.normY * size.height),
                        strokeWidth = if (bothCaptured) 4f else 2.5f,
                        pathEffect = if (bothCaptured) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }
            }

            // Draw 7 hexagonal star nodes
            nodes.forEach { node ->
                val cx = node.normX * size.width
                val cy = node.normY * size.height
                val radius = if (node.isCoreCitadel) 34f else 24f
                val isSelected = node.id == selectedNodeId
                val isBlitz = !node.captured && node.currentGarrison <= 200

                if (isSelected || isBlitz) {
                    drawCircle(
                        color = (if (isBlitz) CrimsonBright else BrassBright).copy(alpha = 0.28f),
                        radius = radius * (1.2f * pulse),
                        center = Offset(cx, cy)
                    )
                }

                val hexPath = Path().apply {
                    for (i in 0 until 6) {
                        val angle = (PI / 3.0 * i - PI / 6.0)
                        val px = cx + (cos(angle) * radius).toFloat()
                        val py = cy + (sin(angle) * radius).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }

                val fillColor = when {
                    node.captured -> Color(0xFF143B24)
                    node.isCoreCitadel -> Color(0xFF471018)
                    isBlitz -> Color(0xFF522414)
                    else -> Color(0xFF1C2230)
                }
                val strokeColor = when {
                    isSelected -> FrostCyan
                    node.captured -> CrtGreen
                    node.isCoreCitadel -> CrimsonBright
                    isBlitz -> FlameOrange
                    else -> BrassGold
                }

                drawPath(hexPath, color = fillColor)
                drawPath(hexPath, color = strokeColor, style = Stroke(width = if (isSelected) 4.5f else 2.5f))

                // Short label & garrison readout
                val shortLabel = when {
                    node.isCoreCitadel -> "圣山星堡"
                    node.name.contains("前哨") -> node.name.takeLast(4)
                    node.name.contains("星港") -> "3级星港"
                    else -> "裂隙站"
                }
                drawContext.canvas.nativeCanvas.drawText(shortLabel, cx, cy + radius + 24f, labelPaint)
                subPaint.color = if (node.captured) android.graphics.Color.parseColor("#38FF7A")
                else if (isBlitz) android.graphics.Color.parseColor("#FF5C6A")
                else android.graphics.Color.parseColor("#EBD08A")
                val statusStr = if (node.captured) "已占领" else "${node.currentGarrison}"
                drawContext.canvas.nativeCanvas.drawText(statusStr, cx, cy + 7f, subPaint)
            }
        }
    }
}
