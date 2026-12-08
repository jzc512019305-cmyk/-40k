package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.data.PortraitPromptsData
import com.example.game.data.ShipsData
import com.example.game.model.GameTab
import com.example.game.model.OfflineReport
import com.example.game.viewmodel.GameViewModel
import com.example.ui.components.ArtStudioDialog
import com.example.ui.components.CrtTerminalBox
import com.example.ui.components.GmDebugDialog
import com.example.ui.components.GmFloatingGearButton
import com.example.ui.components.GothicActionButton
import com.example.ui.components.TemptationRechargeModal
import com.example.ui.components.TopResourceHud
import com.example.ui.components.WaxSealBadge
import com.example.ui.screens.BestiaryOverlay
import com.example.ui.screens.BridgeSalvageScreen
import com.example.ui.screens.CargoHoldDialog
import com.example.ui.screens.ChestOpenResultDialog
import com.example.ui.screens.EquipGachaRevealDialog
import com.example.ui.screens.ExpeditionScreen
import com.example.ui.screens.GachaRevealOverlay
import com.example.ui.screens.GeneSmelterDialog
import com.example.ui.screens.HeroDetailOverlay
import com.example.ui.screens.ImperialSupplyScreen
import com.example.ui.screens.ManpowerRecruitDialog
import com.example.ui.screens.PixelBattleOverlay
import com.example.ui.screens.ShipDockDialog
import com.example.ui.screens.StarSectorScreen
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDim
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrtGreen
import com.example.ui.theme.ObsidianHull
import com.example.ui.theme.StarWarrantTheme
import com.example.ui.theme.SteelPlate
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaxCrimson
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            StarWarrantTheme {
                StarWarrantApp()
            }
        }
    }
}

@Composable
fun StarWarrantApp(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedHeroId by viewModel.selectedHeroDetailId.collectAsStateWithLifecycle()
    val showBattle by viewModel.showBattleOverlay.collectAsStateWithLifecycle()
    val showBestiary by viewModel.showBestiaryOverlay.collectAsStateWithLifecycle()
    val showSmelter by viewModel.showSmelterDialog.collectAsStateWithLifecycle()
    val showGm by viewModel.showGmPanel.collectAsStateWithLifecycle()
    val showArtStudio by viewModel.showArtStudio.collectAsStateWithLifecycle()
    val artStudioInitialTab by viewModel.artStudioInitialTab.collectAsStateWithLifecycle()
    val showManpowerRecruit by viewModel.showManpowerRecruit.collectAsStateWithLifecycle()
    val showCargoHold by viewModel.showCargoHold.collectAsStateWithLifecycle()
    val showShipDock by viewModel.showShipDock.collectAsStateWithLifecycle()
    val aiBatchProgress by viewModel.aiBatchProgress.collectAsStateWithLifecycle()
    val generatingArtKey by viewModel.generatingArtKey.collectAsStateWithLifecycle()
    val warpBlitzBanner by viewModel.warpBlitzBanner.collectAsStateWithLifecycle()
    val sweepResult by viewModel.sweepResult.collectAsStateWithLifecycle()
    val chestOpenResult by viewModel.chestOpenResult.collectAsStateWithLifecycle()
    val gachaReveal by viewModel.gachaReveal.collectAsStateWithLifecycle()
    val equipGachaReveal by viewModel.equipGachaReveal.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val offlineReport by viewModel.offlineReport.collectAsStateWithLifecycle()

    val rates = remember(
        state.cabins,
        state.heroes,
        state.equipments,
        state.morale,
        state.goldenAquilaSkinOwned,
        state.activeShipId,
        state.ownedSkinIds,
        state.claimedBestiaryRewards
    ) {
        viewModel.computeProductionRates(state)
    }
    val squadPower = remember(
        state.squadSlots,
        state.heroes,
        state.equipments,
        state.cabins,
        state.activeShipId,
        state.ownedSkinIds,
        state.claimedBestiaryRewards
    ) {
        viewModel.computeSquadPower(state)
    }
    val activeAuras = remember(state.squadSlots) {
        viewModel.computeActiveAuras(state)
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2800L)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianHull),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
        ) {
            Scaffold(
                containerColor = ObsidianHull,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopResourceHud(
                        state = state,
                        onOpenManpowerRecruit = { viewModel.toggleManpowerRecruit(true) },
                        onOpenCargoHold = { viewModel.toggleCargoHold(true) },
                        modifier = Modifier.statusBarsPadding()
                    )
                },
                bottomBar = {
                    GothicBottomNavigationBar(
                        activeTab = activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        GameTab.BRIDGE -> BridgeSalvageScreen(
                            state = state,
                            rates = rates,
                            cabinBonusProvider = { viewModel.computeCabinBonusPct(state, it) },
                            cabinCostProvider = { type, lvl -> viewModel.cabinUpgradeCosts(type, lvl) },
                            onSalvageCollected = viewModel::onSalvageCollected,
                            onUpgradeCabin = viewModel::upgradeCabin,
                            onForgeEquip = viewModel::forgeEquipmentFromFoundry,
                            onToggleAutoForge = viewModel::toggleAutoForge,
                            onSelectAutoSmeltThreshold = viewModel::setAutoSmeltThreshold,
                            onAssignHero = viewModel::assignHeroToCabin,
                            onOpenShipDock = { viewModel.toggleShipDock(true) },
                            onAiGenerateActiveShipArt = viewModel::generateActiveShipAiPortrait,
                            onQuickNavigateSupply = { viewModel.selectTab(GameTab.SUPPLY) }
                        )
                        GameTab.EXPEDITION -> ExpeditionScreen(
                            state = state,
                            squadPower = squadPower,
                            activeAuras = activeAuras,
                            warpBlitzBanner = warpBlitzBanner,
                            sweepResult = sweepResult,
                            onLaunchBattle = viewModel::openBattle,
                            onWarpInstantClear = viewModel::warpInstantClear,
                            onWarpPush5 = viewModel::warpPush5Stages,
                            onSweepPlanet = viewModel::sweepCurrentPlanet,
                            onDismissSweepResult = viewModel::dismissSweepResult,
                            onSelectPlanet = viewModel::selectPlanet,
                            onClaimPlanetMilestone = viewModel::claimPlanetMilestone,
                            onOpenBestiary = { viewModel.toggleBestiary(true) },
                            onOpenSmelter = { viewModel.toggleSmelter(true) },
                            onSwapSlots = viewModel::swapSquadSlots,
                            onToggleHeroInSquad = viewModel::toggleHeroInSquad,
                            onOpenHeroDetail = viewModel::openHeroDetail
                        )
                        GameTab.SECTOR -> StarSectorScreen(
                            state = state,
                            squadPower = squadPower,
                            onSelectSector = viewModel::selectStarSector,
                            onSimulateBattleRound = { viewModel.simulateSectorWarRound(rounds = 1, silent = false) },
                            onClaimAllianceAid = viewModel::claimAllianceAid,
                            onClaimAllianceLoot = viewModel::claimAllianceLootChest,
                            onAttackNode = viewModel::attackSectorNode,
                            onReinforceNode = viewModel::reinforceFriendlyNode,
                            onCrystalRepairNode = viewModel::crystalRepairFriendlyNode,
                            onRepairFleet = viewModel::repairFleetDurability
                        )
                        GameTab.SUPPLY -> ImperialSupplyScreen(
                            state = state,
                            onBuyFirstCharge = viewModel::buyFirstChargeSandbox,
                            onBuyAutoServitor = viewModel::buyAutoServitorChipSandbox,
                            onRentAutoServitor = viewModel::rentAutoServitor3Min,
                            onGachaPull = viewModel::performGachaPull,
                            onEquipGachaPull = viewModel::performEquipGachaPull,
                            onTriggerLilithPack = viewModel::triggerLilithPack,
                            onOpenSmelter = { viewModel.toggleSmelter(true) },
                            onOpenShipDock = { viewModel.toggleShipDock(true) },
                            onExchangeSweepTicketsCrystal = viewModel::exchangeSweepTicketsWithCrystals,
                            onClaimBattlePass = viewModel::claimBattlePassStage
                        )
                    }
                }
            }

            // Full-Screen Hero Detail Stage + 8-Slot Armament Overlay
            selectedHeroId?.let { heroId ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    HeroDetailOverlay(
                        heroId = heroId,
                        state = state,
                        isAiGenerating = generatingArtKey == "hero_$heroId",
                        onStarUp = { viewModel.starUpHero(heroId) },
                        onUpgradeWeapon = { viewModel.upgradeHeroWeapon(heroId) },
                        onOneTapEquipBest8 = { viewModel.oneTapEquipBest8(heroId) },
                        onOneTapUpgradeAll8 = { viewModel.oneTapUpgradeAll8(heroId) },
                        onOneTapDismantleLow = viewModel::oneTapDismantleLowEquipments,
                        onEquipItem = { uid -> viewModel.equipItemToHero(heroId, uid) },
                        onUnequipItem = viewModel::unequipItem,
                        onUpgradeEquipOne = viewModel::upgradeEquipmentOne,
                        onUpgradeEquipMax = viewModel::upgradeEquipmentMax,
                        onCustomPortraitPicked = { uri -> viewModel.updateHeroCustomPortrait(heroId, uri) },
                        onAiGeneratePortrait = { viewModel.generateHeroAiPortrait(heroId) },
                        onOpenArtStudio = { viewModel.openArtStudio(initialTab = 1) },
                        onClose = viewModel::closeHeroDetail
                    )
                }
            }

            // Full-Screen 30-Enemy Bestiary Overlay (6 Factions x 4-Tier Prismatic Seals)
            if (showBestiary) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    BestiaryOverlay(
                        state = state,
                        onClaimSeal = viewModel::claimBestiarySeal,
                        onClaimAll = viewModel::claimAllBestiarySeals,
                        onClose = { viewModel.toggleBestiary(false) }
                    )
                }
            }

            // Full-Screen 5v5 Pixel Auto-Battle Overlay (60 Modular Units + Cut-in Ultimates)
            if (showBattle) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    PixelBattleOverlay(
                        state = state,
                        activeAuras = activeAuras,
                        onFinish = viewModel::onBattleFinished,
                        onClose = viewModel::closeBattle
                    )
                }
            }

            // Full-Screen Gacha Reveal Stage Overlay (Upper 58% HeroPortraitStage)
            gachaReveal?.let { reveal ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    GachaRevealOverlay(
                        reveal = reveal,
                        state = state,
                        onDismiss = viewModel::dismissGachaReveal
                    )
                }
            }

            // Top-Right Semi-Transparent Floating GM Debugger Gear Icon
            GmFloatingGearButton(
                onClick = { viewModel.toggleGmPanel(true) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 6.dp, end = 8.dp)
            )

            // Crisp CRT Toast Banner
            AnimatedVisibility(
                visible = toastMsg != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            ) {
                toastMsg?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SteelPlate.copy(alpha = 0.96f))
                            .border(1.5.dp, BrassGold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassBright
                        )
                    }
                }
            }
        }
    }

    // Gene Smelter Dialog
    if (showSmelter) {
        GeneSmelterDialog(
            state = state,
            onSmeltByRarity = viewModel::smeltAllExcessByRarity,
            onExchangeUniversal = viewModel::exchangeUniversalShard,
            onDismiss = { viewModel.toggleSmelter(false) }
        )
    }

    // Equipment Gacha Reveal Dialog
    equipGachaReveal?.let { eqReveal ->
        EquipGachaRevealDialog(
            reveal = eqReveal,
            onDismiss = viewModel::dismissEquipGachaReveal
        )
    }

    // Global 【舰舱货仓（背包）】 Dialog
    if (showCargoHold) {
        CargoHoldDialog(
            state = state,
            onOpenChest = viewModel::openChest,
            onUseRecruitmentOrder = viewModel::useRecruitmentOrder,
            onToggleEquipLock = viewModel::toggleEquipLock,
            onDismantleSingleEquip = viewModel::dismantleSingleEquip,
            onDismantleLowUnlocked = viewModel::oneTapDismantleLowEquipments,
            onDismiss = { viewModel.toggleCargoHold(false) }
        )
    }

    // Flashy Chest Opening Settlement Dialog
    chestOpenResult?.let { result ->
        ChestOpenResultDialog(
            result = result,
            onDismiss = viewModel::dismissChestOpenResult
        )
    }

    // 【星区征兵署】 Manpower Recruitment Dialog
    if (showManpowerRecruit) {
        ManpowerRecruitDialog(
            state = state,
            onExchangeScrapStarch = viewModel::exchangeManpowerScrapStarch,
            onExchangeCrystals = viewModel::exchangeManpowerCrystals,
            onUseRecruitmentOrder = viewModel::useRecruitmentOrder,
            onTriggerLilithManpowerPack = viewModel::triggerLilithManpowerPack,
            onDismiss = { viewModel.toggleManpowerRecruit(false) }
        )
    }

    // 【皇家星港船坞】 6 Warships + 4 Stacking Skins Dialog
    if (showShipDock) {
        ShipDockDialog(
            state = state,
            generatingArtKey = generatingArtKey,
            onEquipShip = viewModel::equipShip,
            onUnlockShipFreeOrResource = viewModel::unlockShipFreeOrResource,
            onBuyShipRmb = viewModel::buyShipSandboxRmb,
            onEquipSkin = viewModel::equipSkin,
            onBuySkinRmb = viewModel::buySkinSandboxRmb,
            onAiGenerateShipArt = viewModel::generateShipAiPortrait,
            onUploadShipArt = { shipId, uri -> viewModel.uploadSingleArt(ShipsData.artKeyForShip(shipId), uri) },
            onDismiss = { viewModel.toggleShipDock(false) }
        )
    }

    // 【AI 高清立绘工坊 v5】 Persistent Art Studio Dialog
    if (showArtStudio) {
        ArtStudioDialog(
            state = state,
            aiBatchProgress = aiBatchProgress,
            initialTab = artStudioInitialTab,
            onSaveCustomApiKey = viewModel::saveCustomGeminiApiKey,
            onUploadSingleArt = viewModel::uploadSingleArt,
            onBatchUploadArt = viewModel::batchUploadArt,
            onDeleteArt = viewModel::deleteCustomArt,
            onRequestAiPortrait = viewModel::requestAiPortrait,
            onBatchGenerateCoreArt = viewModel::batchGenerateCoreArt,
            onShowToast = viewModel::showToast,
            onDismiss = viewModel::closeArtStudio
        )
    }

    // Collapsible GM Debugger Dialog (v5 with 6 Ships + 4 Skins, Warp/Sweep, 4 Full Sets)
    if (showGm) {
        GmDebugDialog(
            state = state,
            onDismiss = { viewModel.toggleGmPanel(false) },
            onGrantResources = viewModel::gmGrantResources,
            onGrantPullTickets100 = viewModel::gmGrantPullTickets100,
            onUnlockAll30Heroes = viewModel::gmUnlockAll30Heroes,
            onAddAllEnemyKills = viewModel::gmAddAllEnemyKills,
            onGrantUniversalShards200 = viewModel::gmGrantUniversalShards200,
            onSummonLilithPopup = viewModel::gmSummonLilithPopup,
            onOpenArtStudio = { viewModel.openArtStudio(initialTab = 0) },
            onUnlockAllShipsAndSkins = viewModel::gmUnlockAllShipsAndSkins,
            onUnlockWarpAndSweep50 = viewModel::gmUnlockWarpAndSweep50,
            onGrantAll4FullSets32 = viewModel::gmGrantAll4FullSets32,
            onFillManpowerAndOrders20 = viewModel::gmFillManpowerAndOrders20,
            onJumpPlanetStage = viewModel::gmJumpPlanetStage,
            onGrantAllChests3 = viewModel::gmGrantAllChests3,
            onLiberateCurrentSector = viewModel::gmLiberateCurrentSector,
            onTrigger5WarRounds = viewModel::gmTrigger5WarRounds,
            onGrantFullPrismatic8Set = viewModel::gmGrantFullPrismatic8Set,
            onGrantRandom30Equipments = viewModel::gmGrantRandom30Equipments,
            onImportPortraitMappingJson = viewModel::gmImportPortraitMappingJson,
            onCustomTemptressPicked = viewModel::updateCustomTemptressUri,
            onSetServerDay = viewModel::gmSetServerDay,
            onTriggerStarPopup = viewModel::gmTriggerStarUpPopup,
            onResetSave = viewModel::gmResetSave
        )
    }

    // Slaanesh-Inspired Break-Out Temptation Recharge Modal (【靡音妖姬·莉莉丝】)
    state.activePopup?.let { popup ->
        TemptationRechargeModal(
            popup = popup,
            nowMs = state.nowMs,
            customTemptressUri = state.customArtPaths[PortraitPromptsData.LILITH_ART_KEY] ?: state.customTemptressUri,
            isAiGeneratingLilith = generatingArtKey == PortraitPromptsData.LILITH_ART_KEY,
            onAiGenerateLilith = viewModel::generateLilithAiPortrait,
            onCustomTemptressPicked = { uri -> viewModel.uploadSingleArt(PortraitPromptsData.LILITH_ART_KEY, uri) },
            onResetTemptressArt = { viewModel.deleteCustomArt(PortraitPromptsData.LILITH_ART_KEY) },
            onOpenArtStudioForLilith = {
                viewModel.dismissActivePopup()
                viewModel.openArtStudio(initialTab = 0)
            },
            onBuySandbox = viewModel::buyFlashOfferSandbox,
            onDismiss = viewModel::dismissActivePopup
        )
    }

    // Offline Idle Earnings Report Dialog
    offlineReport?.let { report ->
        OfflineReportDialog(
            report = report,
            onDismiss = viewModel::dismissOfflineReport
        )
    }
}

@Composable
private fun GothicBottomNavigationBar(
    activeTab: GameTab,
    onSelectTab: (GameTab) -> Unit
) {
    NavigationBar(
        containerColor = SteelPlate,
        contentColor = BrassBright,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.border(BorderStroke(1.dp, BrassDim.copy(alpha = 0.6f)))
    ) {
        GameTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon = when (tab) {
                GameTab.BRIDGE -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
                GameTab.EXPEDITION -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
                GameTab.SECTOR -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                GameTab.SUPPLY -> if (selected) Icons.Filled.CardGiftcard else Icons.Outlined.CardGiftcard
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = { Icon(imageVector = icon, contentDescription = tab.title) },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrassBright,
                    selectedTextColor = BrassBright,
                    indicatorColor = WaxCrimson.copy(alpha = 0.55f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Composable
private fun OfflineReportDialog(
    report: OfflineReport,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SteelPlate,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaxSealBadge(text = "离线挂机结算")
                    Text(
                        text = "离线 ${report.elapsedSeconds} 秒",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrtGreen
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "旗舰机魂离线巡航汇报",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrassBright
                )
                Spacer(Modifier.height(8.dp))
                CrtTerminalBox {
                    Text(
                        text = "> 回收废铁：+${report.scrapEarned}\n> 精炼陶钢：+${report.ceramiteEarned}\n> 普罗米燃料：+${report.fuelEarned}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrtGreen
                    )
                }
                Spacer(Modifier.height(12.dp))
                GothicActionButton(
                    text = "收入旗舰货舱",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
