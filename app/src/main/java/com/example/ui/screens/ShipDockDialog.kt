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
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.FlagshipPhotoTweakDialog
import com.example.ui.components.GoldFoilText
import com.example.ui.components.GothicActionButton
import com.example.ui.components.GothicCard
import com.example.ui.components.GothicFrameVariant
import com.example.ui.components.WaxSealBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.GothicXiaoWeiFontFamily
import com.example.ui.theme.IronPanel
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.Parchment
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import java.io.File
import kotlin.math.roundToInt

private fun resolveDockCoilModel(customPathOrUrl: String?, bundledResId: Int): Any {
    if (!customPathOrUrl.isNullOrBlank()) {
        val clean = customPathOrUrl.substringBefore("?t=")
        return if (clean.startsWith("/")) File(clean) else customPathOrUrl
    }
    return bundledResId
}

/**
 * 【皇家星港船坞】 Turn 7 Upgraded:
 * - Real HD Warship & Skin Photographs on every card (custom file/URL -> bundled HD drawable)
 * - Direct Flagship Visual Calibration (Scale 70%~120%, Pure-Black Blend, Custom URL, Local Upload)
 * - 6 Warships (3 Frigates / 2 Cruisers / 1 Golden Cathedral Battleship) + 4 Stacking Skins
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
    onUploadArtByKey: (artKey: String, uri: Uri) -> Unit,
    onSetArtUrlByKey: (artKey: String, url: String) -> Unit,
    onResetArtByKey: (artKey: String) -> Unit,
    onUpdateShipPhotoScale: (Float) -> Unit,
    onToggleShipBlackBlend: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=6艘战舰, 1=4款船皮
    var uploadTargetArtKey by remember { mutableStateOf<String?>(null) }
    var showVisualTweakDialog by remember { mutableStateOf(false) }

    val artPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val key = uploadTargetArtKey
        if (uri != null && key != null) {
            onUploadArtByKey(key, uri)
        }
        uploadTargetArtKey = null
    }

    val bonuses = state.fleetBonuses
    val activeVisual = remember(
        state.activeShipId,
        state.ownedSkinIds,
        state.activeSkinId,
        state.customArtPaths,
        state.shipDisplayPreferSkin
    ) {
        ShipsData.resolveActiveShipVisual(
            activeShipId = state.activeShipId,
            ownedSkinIds = state.ownedSkinIds,
            activeSkinId = state.activeSkinId,
            customArtPaths = state.customArtPaths,
            preferSkin = state.shipDisplayPreferSkin
        )
    }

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
                .fillMaxHeight(0.91f),
            shape = RoundedCornerShape(10.dp),
            color = SteelPlate,
            border = BorderStroke(1.6.dp, BrassGold)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldFoilText(
                            text = "⚓ 皇家星港船坞 · 旗舰与涂装圣殿",
                            fontSize = 16.sp,
                            fontFamily = GothicXiaoWeiFontFamily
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

                Spacer(Modifier.height(7.dp))

                // Quick Bridge Flagship Real-Photo Calibration Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(IronPanel)
                        .border(1.dp, BrassDim.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .clickable { showVisualTweakDialog = true }
                        .testTag("ship_dock_open_tweak_button")
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "旗舰真图微调",
                            tint = BrassBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(
                                text = "主界面旗舰真图参数 · 缩放 ${(state.shipPhotoScale * 100).roundToInt()}% · ${if (state.shipBlackBlendEnabled) "纯黑抠图开" else "常规混合"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "支持自定义图床 URL、本地上传与舰体视觉缩放校准",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary
                            )
                        }
                    }
                    Text(
                        text = "校准 ›",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrtGreen,
                        fontWeight = FontWeight.Bold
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
                                    uploadTargetArtKey = artKey
                                    artPicker.launch(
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
                                        text = "涂装属性只要拥有即永久全局叠加！点击缩略图或下方按钮可自由切换主界面形态。",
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
                            val skinArtKey = ShipsData.artKeyForSkin(skin.id)
                            SkinCard(
                                skin = skin,
                                owned = owned,
                                active = active,
                                savedArtPath = state.customArtPaths[skinArtKey],
                                onEquip = { onEquipSkin(skin.id) },
                                onBuy = { onBuySkinRmb(skin.id) },
                                onUploadLocal = {
                                    uploadTargetArtKey = skinArtKey
                                    artPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVisualTweakDialog) {
        FlagshipPhotoTweakDialog(
            visual = activeVisual,
            photoScale = state.shipPhotoScale,
            blackBlendEnabled = state.shipBlackBlendEnabled,
            onScaleChange = onUpdateShipPhotoScale,
            onBlackBlendToggle = onToggleShipBlackBlend,
            onUploadLocal = { uri -> onUploadArtByKey(activeVisual.activeArtKey, uri) },
            onSaveCustomUrl = { url -> onSetArtUrlByKey(activeVisual.activeArtKey, url) },
            onResetToBundled = { onResetArtByKey(activeVisual.activeArtKey) },
            onDismiss = { showVisualTweakDialog = false }
        )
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
        ship.scrapCost != null -> "${formatCompactNumber(ship.scrapCost)}废铁解锁"
        ship.requiresSectorScore != null -> "星域积分 ${sectorScore}/${ship.requiresSectorScore} 领"
        ship.requiresSector2 && ship.crystalCost != null ->
            if (state.unlockedSectorMax >= 2) "${formatCompactNumber(ship.crystalCost)}晶解锁" else "需解锁星区2"
        ship.crystalCost != null -> "${formatCompactNumber(ship.crystalCost)}晶解锁"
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
    val imageModel = remember(savedArtPath, ship.id) {
        resolveDockCoilModel(savedArtPath, ShipsData.bundledDrawableForShip(ship.id))
    }
    val variant = when {
        ship.id == "celestial_glory" -> GothicFrameVariant.GOLDEN_HALL
        active -> GothicFrameVariant.CRT_TERMINAL
        else -> GothicFrameVariant.IRON_BRASS
    }

    GothicCard(
        variant = variant,
        borderColor = when {
            active -> CrtGreen
            ship.id == "celestial_glory" -> BrassBright
            owned -> BrassGold
            else -> BrassDim
        },
        contentPadding = PaddingValues(10.dp)
    ) {
        // Real HD Ship Artwork Banner (16:9-ish wide)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black)
                .border(1.dp, ship.trimColor.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
        ) {
            AsyncImage(
                model = imageModel,
                contentDescription = ship.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom readability gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, ObsidianHull.copy(alpha = 0.85f)))
                    )
            )

            // Top-left class badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ObsidianHull.copy(alpha = 0.78f))
                    .border(1.dp, ship.trimColor.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${ship.shipClass.label} · 比例 ${(ship.shipClass.visualScaleMultiplier * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = ship.trimColor,
                    fontWeight = FontWeight.Bold
                )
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
                        text = if (isGenerating) "生成中..." else "✨AI重绘",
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
    savedArtPath: String?,
    onEquip: () -> Unit,
    onBuy: () -> Unit,
    onUploadLocal: () -> Unit
) {
    val imageModel = remember(savedArtPath, skin.id) {
        resolveDockCoilModel(savedArtPath, ShipsData.bundledDrawableForSkin(skin.id))
    }
    val variant = when (skin.id) {
        "prismatic_sovereign" -> GothicFrameVariant.PRISMATIC_SUPREME
        "velvet_amethyst" -> GothicFrameVariant.VELVET_LILITH
        "crimson_mechanicus" -> GothicFrameVariant.CRIMSON_WAX
        else -> GothicFrameVariant.GOLDEN_HALL
    }

    GothicCard(
        variant = variant,
        borderColor = if (skin.isPrismatic) Color(0xFFFF66E5) else if (active) CrtGreen else skin.trimTint,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Real HD Skin Photo Thumbnail + Quick Upload button
            Box(
                modifier = Modifier
                    .size(width = 88.dp, height = 58.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.Black)
                    .border(
                        width = if (active) 2.dp else 1.4.dp,
                        color = if (active) CrtGreen else skin.trimTint,
                        shape = RoundedCornerShape(7.dp)
                    )
            ) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = skin.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ObsidianHull.copy(alpha = 0.82f))
                        .border(0.8.dp, CrtGreen, RoundedCornerShape(4.dp))
                        .clickable(onClick = onUploadLocal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddPhotoAlternate,
                        contentDescription = "更换涂装真图",
                        tint = CrtGreen,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = skin.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = skin.trimTint,
                        fontWeight = FontWeight.Bold
                    )
                    if (owned) {
                        Spacer(Modifier.width(6.dp))
                        Text("[永久叠加]", style = MaterialTheme.typography.labelSmall, color = CrtGreen)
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
                text = if (active) "✓ 当前主界面已应用此涂装" else "应用此涂装至主界面旗舰",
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
