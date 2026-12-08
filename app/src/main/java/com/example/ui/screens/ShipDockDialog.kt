package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.game.data.ShipSkinSpec
import com.example.game.data.ShipSpec
import com.example.game.data.ShipsData
import com.example.game.model.GameState
import com.example.game.model.SlgFaction
import com.example.ui.components.ClickableChip
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.WaxSealBadge
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidPurple
import java.io.File

/**
 * 【皇家星港船坞】
 * - 6 Warships (3 Frigates / 2 Cruisers / 1 Golden Cathedral Battleship)
 * - 4 Permanent-Stacking Ship Skins (including Rainbow Prismatic Sovereign)
 * - Direct 【✨ AI 一键生成战舰立绘】 + Local Upload per ship
 */
@Composable
fun ShipDockDialog(
    state: GameState,
    generatingArtKey: String?,
    onEquipShip: (String) -> Unit,
    onUnlockShipFreeOrResource: (String) -> Unit,
    onBuyShipRmb: (String) -> Unit,
    onEquipSkin: (String?) -> Unit,
    onBuySkinRmb: (String) -> Unit,
    onAiGenerateShipArt: (ShipSpec) -> Unit,
    onUploadShipArt: (shipId: String, uri: Uri) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=6艘战舰, 1=4款船皮
    var uploadTargetShipId by remember { mutableStateOf<String?>(null) }

    val shipArtPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val sid = uploadTargetShipId
        if (uri != null && sid != null) {
            onUploadShipArt(sid, uri)
        }
        uploadTargetShipId = null
    }

    val bonuses = state.fleetBonuses
    val playerSectorScore = remember(state.sectorNodes) {
        state.sectorNodes.filter { it.owner == SlgFaction.PLAYER_ALLIANCE }.sumOf { it.score }
    }
    val ownedSkins = remember(state.ownedSkinIds, state.goldenAquilaSkinOwned) {
        if (state.goldenAquilaSkinOwned) state.ownedSkinIds + "golden_aquila" else state.ownedSkinIds
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f),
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
                            text = "⚓ 皇家星港船坞 · 旗舰与涂装体系",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "现役旗舰：${bonuses.activeShip.name} · ${bonuses.beamCount}道牵引光束",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrtGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ship_dock_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭船坞", tint = BrassBright)
                    }
                }

                // Active Fleet Total Buff Summary
                CrtTerminalBox {
                    Text(
                        text = "> 旗舰+涂装总加成：拾荒x${"%.2f".format(bonuses.salvageMult)} · 全队攻+${bonuses.teamAtkPct.toInt()}% · 血防+${bonuses.teamHpDefPct.toInt()}% · 暴伤+${bonuses.teamCritDmgPct.toInt()}% · 终伤+${bonuses.teamFinalDmgPct.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrtGreen
                    )
                    Text(
                        text = "> 兵力上限+${bonuses.maxManpowerBonus} · 耐久上限 ${state.maxFleetDurability} · 已藏船皮 ${ownedSkins.size}/4（永久叠加）",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClickableChip(
                        label = "⚔ 6大星际战舰 (${state.ownedShipIds.size}/6)",
                        selected = selectedTab == 0,
                        accent = BrassBright,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f),
                        testTag = "ship_dock_tab_ships"
                    )
                    ClickableChip(
                        label = "✦ 4款船皮涂装 (${ownedSkins.size}/4)",
                        selected = selectedTab == 1,
                        accent = Color(0xFFFF66E5),
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "ship_dock_tab_skins"
                    )
                }

                Spacer(Modifier.height(8.dp))

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(ShipsData.allShips, key = { it.id }) { ship ->
                            val owned = ship.id in state.ownedShipIds
                            val active = state.activeShipId == ship.id
                            val artKey = ShipsData.artKeyForShip(ship.id)
                            val artPath = state.customArtPaths[artKey]
                            val isGenerating = generatingArtKey == artKey

                            ShipCard(
                                ship = ship,
                                owned = owned,
                                active = active,
                                savedArtPath = artPath,
                                isGenerating = isGenerating,
                                canFreeOrResourceUnlock = canUnlockShipByProgress(ship, state, playerSectorScore),
                                freeUnlockButtonText = freeUnlockLabel(ship, state, playerSectorScore),
                                onEquip = { onEquipShip(ship.id) },
                                onFreeUnlock = { onUnlockShipFreeOrResource(ship.id) },
                                onBuyRmb = { onBuyShipRmb(ship.id) },
                                onAiGenerate = { onAiGenerateShipArt(ship) },
                                onUploadLocal = {
                                    uploadTargetShipId = ship.id
                                    shipArtPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        item {
                            GothicCard(borderColor = BrassDim, contentPadding = PaddingValues(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "涂装属性只要拥有即永久全局叠加，可自由切换外观涂装！",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Parchment,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (state.activeSkinId != null) {
                                        GothicActionButton(
                                            text = "恢复原色",
                                            onClick = { onEquipSkin(null) },
                                            modifier = Modifier.padding(start = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        items(ShipsData.allSkins, key = { it.id }) { skin ->
                            val owned = skin.id in ownedSkins
                            val active = state.activeSkinId == skin.id
                            SkinCard(
                                skin = skin,
                                owned = owned,
                                active = active,
                                onEquip = { onEquipSkin(skin.id) },
                                onBuy = { onBuySkinRmb(skin.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun canUnlockShipByProgress(ship: ShipSpec, state: GameState, sectorScore: Int): Boolean {
    return when {
        ship.scrapCost != null && state.scrap >= ship.scrapCost -> true
        ship.requiresSectorScore != null && sectorScore >= ship.requiresSectorScore -> true
        ship.requiresSector2 && state.unlockedSectorMax >= 2 && ship.crystalCost != null && state.voidCrystals >= ship.crystalCost -> true
        !ship.requiresSector2 && ship.crystalCost != null && state.voidCrystals >= ship.crystalCost -> true
        ship.requiresTotalSpendRmb != null && state.totalSimulatedSpendRmb >= ship.requiresTotalSpendRmb -> true
        else -> false
    }
}

private fun freeUnlockLabel(ship: ShipSpec, state: GameState, sectorScore: Int): String? {
    return when {
        ship.scrapCost != null -> "${ship.scrapCost / 1000}K废铁解锁"
        ship.requiresSectorScore != null -> "星域积分 ${sectorScore}/${ship.requiresSectorScore} 领"
        ship.requiresSector2 && ship.crystalCost != null ->
            if (state.unlockedSectorMax >= 2) "${ship.crystalCost}晶解锁" else "需解锁星区2"
        ship.crystalCost != null -> "${ship.crystalCost}晶解锁"
        ship.requiresTotalSpendRmb != null -> "累充¥${state.totalSimulatedSpendRmb}/¥${ship.requiresTotalSpendRmb}免费领"
        else -> null
    }
}

@Composable
private fun ShipCard(
    ship: ShipSpec,
    owned: Boolean,
    active: Boolean,
    savedArtPath: String?,
    isGenerating: Boolean,
    canFreeOrResourceUnlock: Boolean,
    freeUnlockButtonText: String?,
    onEquip: () -> Unit,
    onFreeUnlock: () -> Unit,
    onBuyRmb: () -> Unit,
    onAiGenerate: () -> Unit,
    onUploadLocal: () -> Unit
) {
    val cleanModel: Any? = savedArtPath?.takeIf { it.isNotBlank() }?.let { raw ->
        val p = raw.substringBefore("?t=")
        if (p.startsWith("/")) File(p) else raw
    }

    GothicCard(
        borderColor = when {
            active -> CrtGreen
            ship.id == "celestial_glory" -> BrassBright
            owned -> BrassGold
            else -> BrassDim
        },
        contentPadding = PaddingValues(10.dp)
    ) {
        // Ship Artwork Preview Banner (16:9-ish wide)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(listOf(ObsidianHull, ship.hullColor, ObsidianHull))
                )
                .border(1.dp, ship.trimColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
        ) {
            if (cleanModel != null) {
                AsyncImage(
                    model = cleanModel,
                    contentDescription = ship.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DirectionsBoat, contentDescription = null, tint = ship.trimColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(ship.shipClass.label, style = MaterialTheme.typography.labelMedium, color = ship.trimColor, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = ship.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Parchment
                    )
                }
            }

            // Top-right AI Generate & Upload buttons for this ship
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xDD2E0F40))
                        .border(1.dp, Color(0xFFFF66C4), RoundedCornerShape(5.dp))
                        .clickable(enabled = !isGenerating, onClick = onAiGenerate)
                        .testTag("ship_ai_gen_${ship.id}")
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(color = Color(0xFFFF9DE0), strokeWidth = 1.8.dp, modifier = Modifier.size(12.dp))
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "AI生成战舰立绘", tint = Color(0xFFFF9DE0), modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (isGenerating) "生成中..." else "✨AI战舰绘",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD6F0),
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(ObsidianHull.copy(alpha = 0.85f))
                        .border(1.dp, CrtGreen, RoundedCornerShape(5.dp))
                        .clickable(onClick = onUploadLocal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "上传战舰图", tint = CrtGreen, modifier = Modifier.size(14.dp))
                }
            }

            if (active) {
                WaxSealBadge(
                    text = "现役旗舰",
                    modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)
                )
            }
        }

        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ship.name,
                style = MaterialTheme.typography.titleSmall,
                color = ship.trimColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${ship.shipClass.beamCount}道牵引",
                style = MaterialTheme.typography.labelSmall,
                color = FrostCyan
            )
        }
        Text(text = ship.perkSummary, style = MaterialTheme.typography.labelSmall, color = CrtGreen)
        ship.altUnlockDesc?.let { desc ->
            if (!owned) {
                Text(text = "解锁途径：$desc", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }

        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (owned) {
                GothicActionButton(
                    text = if (active) "✓ 当前已出航" else "切换为现役旗舰",
                    onClick = onEquip,
                    enabled = !active,
                    isCrt = !active,
                    testTag = "ship_equip_${ship.id}",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                if (freeUnlockButtonText != null) {
                    GothicActionButton(
                        text = freeUnlockButtonText,
                        onClick = onFreeUnlock,
                        enabled = canFreeOrResourceUnlock,
                        isCrt = canFreeOrResourceUnlock,
                        testTag = "ship_unlock_res_${ship.id}",
                        modifier = Modifier.weight(1f)
                    )
                }
                ship.priceRmb?.let { price ->
                    GothicActionButton(
                        text = if (ship.id == "celestial_glory") "♡ ¥$price 莉莉丝重磅特权" else "¥$price 直购解封",
                        onClick = onBuyRmb,
                        isCrimson = true,
                        testTag = "ship_buy_rmb_${ship.id}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinCard(
    skin: ShipSkinSpec,
    owned: Boolean,
    active: Boolean,
    onEquip: () -> Unit,
    onBuy: () -> Unit
) {
    GothicCard(
        borderColor = if (skin.isPrismatic) Color(0xFFFF66E5) else if (active) CrtGreen else skin.trimTint,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (skin.isPrismatic) {
                            Brush.sweepGradient(
                                listOf(Color(0xFFFF3B6B), Color(0xFFFFB830), CrtGreen, FrostCyan, VoidPurple, Color(0xFFFF66E5))
                            )
                        } else {
                            Brush.linearGradient(listOf(skin.hullTint, skin.trimTint))
                        }
                    )
                    .border(1.5.dp, skin.trimTint, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Palette, contentDescription = skin.name, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(skin.name, style = MaterialTheme.typography.titleSmall, color = skin.trimTint, fontWeight = FontWeight.Bold)
                    if (owned) {
                        Spacer(Modifier.width(6.dp))
                        Text("[已激活永久加成]", style = MaterialTheme.typography.labelSmall, color = CrtGreen)
                    }
                }
                Text(skin.perkSummary, style = MaterialTheme.typography.labelSmall, color = Parchment)
                if (!owned) {
                    Text(skin.unlockHint, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        if (owned) {
            GothicActionButton(
                text = if (active) "✓ 当前旗舰已涂装" else "应用此涂装外观",
                onClick = onEquip,
                enabled = !active,
                isCrt = !active,
                testTag = "skin_equip_${skin.id}",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            GothicActionButton(
                text = "¥${skin.priceRmb} 模拟解锁涂装（属性永久叠加）",
                onClick = onBuy,
                isCrimson = true,
                testTag = "skin_buy_${skin.id}",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
