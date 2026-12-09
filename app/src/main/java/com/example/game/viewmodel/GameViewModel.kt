package com.example.game.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.data.AiArtGenerator
import com.example.game.data.AiBatchProgress
import com.example.game.data.ArtStorageManager
import com.example.game.data.EnemiesData
import com.example.game.data.EquipmentData
import com.example.game.data.GameRepository
import com.example.game.data.HeroCatalog
import com.example.game.data.HeroesData
import com.example.game.data.PlanetsData
import com.example.game.data.PortraitAiResult
import com.example.game.data.PortraitPromptsData
import com.example.game.data.SectorMapData
import com.example.game.data.ShipSpec
import com.example.game.data.ShipsData
import com.example.game.model.BestiarySealTier
import com.example.game.model.CabinType
import com.example.game.model.ChestOpenResult
import com.example.game.model.ChestType
import com.example.game.model.EquipGachaRevealState
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.game.model.Faction
import com.example.game.model.FlashOfferPopup
import com.example.game.model.GachaPullItem
import com.example.game.model.GachaRevealState
import com.example.game.model.GameState
import com.example.game.model.GameTab
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.OfflineReport
import com.example.game.model.PlanetConfig
import com.example.game.model.PlanetDropSpecialty
import com.example.game.model.PlanetMilestoneTier
import com.example.game.model.SectorBattleLog
import com.example.game.model.SlgFaction
import com.example.game.model.SweepResult
import com.example.game.model.TemptationRewardKind
import com.example.game.model.TemptationTriggerType
import com.example.game.model.WarpBlitzBanner
import org.json.JSONObject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

data class ProductionRates(
    val scrapPerSec: Double,
    val ceramitePerSec: Double,
    val fuelPerSec: Double,
    val starchPerSec: Double,
    val globalMultiplier: Double
)

data class ActiveFactionAura(
    val faction: Faction,
    val count: Int,
    val tier: Int,
    val bonusSummary: String
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)

    private val _state = MutableStateFlow(HeroCatalog.createDefaultState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _activeTab = MutableStateFlow(GameTab.BRIDGE)
    val activeTab: StateFlow<GameTab> = _activeTab.asStateFlow()

    private val _selectedHeroDetailId = MutableStateFlow<String?>(null)
    val selectedHeroDetailId: StateFlow<String?> = _selectedHeroDetailId.asStateFlow()

    private val _showBattleOverlay = MutableStateFlow(false)
    val showBattleOverlay: StateFlow<Boolean> = _showBattleOverlay.asStateFlow()

    private val _showBestiaryOverlay = MutableStateFlow(false)
    val showBestiaryOverlay: StateFlow<Boolean> = _showBestiaryOverlay.asStateFlow()

    private val _showSmelterDialog = MutableStateFlow(false)
    val showSmelterDialog: StateFlow<Boolean> = _showSmelterDialog.asStateFlow()

    private val _showGmPanel = MutableStateFlow(false)
    val showGmPanel: StateFlow<Boolean> = _showGmPanel.asStateFlow()

    private val _showArtStudio = MutableStateFlow(false)
    val showArtStudio: StateFlow<Boolean> = _showArtStudio.asStateFlow()

    private val _artStudioInitialTab = MutableStateFlow(0)
    val artStudioInitialTab: StateFlow<Int> = _artStudioInitialTab.asStateFlow()

    private val _showManpowerRecruit = MutableStateFlow(false)
    val showManpowerRecruit: StateFlow<Boolean> = _showManpowerRecruit.asStateFlow()

    private val _showCargoHold = MutableStateFlow(false)
    val showCargoHold: StateFlow<Boolean> = _showCargoHold.asStateFlow()

    private val _showShipDock = MutableStateFlow(false)
    val showShipDock: StateFlow<Boolean> = _showShipDock.asStateFlow()

    private val _aiBatchProgress = MutableStateFlow(AiBatchProgress())
    val aiBatchProgress: StateFlow<AiBatchProgress> = _aiBatchProgress.asStateFlow()

    private val _generatingArtKey = MutableStateFlow<String?>(null)
    val generatingArtKey: StateFlow<String?> = _generatingArtKey.asStateFlow()

    private val _warpBlitzBanner = MutableStateFlow(WarpBlitzBanner())
    val warpBlitzBanner: StateFlow<WarpBlitzBanner> = _warpBlitzBanner.asStateFlow()

    private val _sweepResult = MutableStateFlow<SweepResult?>(null)
    val sweepResult: StateFlow<SweepResult?> = _sweepResult.asStateFlow()

    private val _chestOpenResult = MutableStateFlow<ChestOpenResult?>(null)
    val chestOpenResult: StateFlow<ChestOpenResult?> = _chestOpenResult.asStateFlow()

    private val _gachaReveal = MutableStateFlow<GachaRevealState?>(null)
    val gachaReveal: StateFlow<GachaRevealState?> = _gachaReveal.asStateFlow()

    private val _equipGachaReveal = MutableStateFlow<EquipGachaRevealState?>(null)
    val equipGachaReveal: StateFlow<EquipGachaRevealState?> = _equipGachaReveal.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _offlineReport = MutableStateFlow<OfflineReport?>(null)
    val offlineReport: StateFlow<OfflineReport?> = _offlineReport.asStateFlow()

    private var tickCounter = 0

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            val now = System.currentTimeMillis()
            val elapsedSec = ((now - loaded.lastSavedMs) / 1000L).coerceIn(0L, 12 * 3600L)
            if (elapsedSec >= 15L) {
                val rates = computeProductionRates(loaded)
                val offlineMult = 1.0 + loaded.fleetBonuses.offlineBonusPct / 100.0
                val sGain = (rates.scrapPerSec * elapsedSec * offlineMult).toLong()
                val cGain = (rates.ceramitePerSec * elapsedSec * offlineMult).toLong()
                val fGain = (rates.fuelPerSec * elapsedSec * offlineMult).toLong()
                val stGain = (rates.starchPerSec * elapsedSec * offlineMult).toLong()
                val mpGain = (elapsedSec / loaded.manpowerRegenIntervalSec.coerceAtLeast(8)).toInt()
                val updated = loaded.copy(
                    scrap = loaded.scrap + sGain,
                    ceramite = loaded.ceramite + cGain,
                    fuel = loaded.fuel + fGain,
                    starch = loaded.starch + stGain,
                    manpower = (loaded.manpower + mpGain).coerceAtMost(maxOf(loaded.manpower, loaded.maxManpower)),
                    lastSavedMs = now,
                    nowMs = now
                )
                _state.value = updated
                _offlineReport.value = OfflineReport(elapsedSec, sGain, cGain, fGain)
                repository.saveState(updated)
            } else {
                _state.value = loaded.copy(nowMs = now)
            }
            startIdleLoop()
        }
    }

    private fun startIdleLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                tickCounter++
                val now = System.currentTimeMillis()
                _state.update { s ->
                    val rates = computeProductionRates(s)
                    val expiredPopup = s.activePopup?.takeIf { it.expiresAtMs > now }
                    val maxDur = s.maxFleetDurability
                    val newDurability = if (tickCounter % 5 == 0 && s.fleetDurability < maxDur) {
                        (s.fleetDurability + 14).coerceAtMost(maxDur)
                    } else s.fleetDurability

                    // Natural Manpower Regeneration
                    val maxMp = s.maxManpower
                    var newMp = s.manpower
                    var newRegenAcc = s.manpowerRegenAccSec
                    if (newMp < maxMp) {
                        newRegenAcc++
                        if (newRegenAcc >= s.manpowerRegenIntervalSec) {
                            newMp = (newMp + 1).coerceAtMost(maxMp)
                            newRegenAcc = 0
                        }
                    } else {
                        newRegenAcc = 0
                    }

                    var nextState = s.copy(
                        scrap = s.scrap + rates.scrapPerSec.roundToInt().coerceAtLeast(1),
                        ceramite = s.ceramite + rates.ceramitePerSec.roundToInt(),
                        fuel = s.fuel + rates.fuelPerSec.roundToInt(),
                        starch = s.starch + rates.starchPerSec.roundToInt().coerceAtLeast(1),
                        manpower = newMp,
                        manpowerRegenAccSec = newRegenAcc,
                        fleetDurability = newDurability,
                        activePopup = expiredPopup,
                        nowMs = now
                    )

                    // Auto-Forge Tick (every 4s if ¥68 monthly card enabled)
                    if (tickCounter % 4 == 0 && nextState.autoForgeMonthCardOwned && nextState.autoForgeEnabled) {
                        nextState = runAutoForgeSingleTick(nextState)
                    }

                    nextState
                }

                // Dynamic 5-Faction SLG AI War Simulation every 25s
                if (tickCounter % 25 == 0) {
                    simulateSectorWarRound(rounds = 1, silent = true)
                }

                if (tickCounter % 5 == 0) {
                    repository.saveState(_state.value)
                }
            }
        }
    }

    fun selectTab(tab: GameTab) { _activeTab.value = tab }
    fun openHeroDetail(heroId: String) { _selectedHeroDetailId.value = heroId }
    fun closeHeroDetail() { _selectedHeroDetailId.value = null }
    fun toggleBestiary(show: Boolean) { _showBestiaryOverlay.value = show }
    fun toggleSmelter(show: Boolean) { _showSmelterDialog.value = show }
    fun toggleGmPanel(show: Boolean) { _showGmPanel.value = show }
    fun openArtStudio(initialTab: Int = 0) {
        _artStudioInitialTab.value = initialTab
        _showArtStudio.value = true
    }
    fun closeArtStudio() { _showArtStudio.value = false }
    fun toggleManpowerRecruit(show: Boolean) { _showManpowerRecruit.value = show }
    fun toggleCargoHold(show: Boolean) { _showCargoHold.value = show }
    fun toggleShipDock(show: Boolean) { _showShipDock.value = show }
    fun dismissSweepResult() { _sweepResult.value = null }
    fun dismissChestOpenResult() { _chestOpenResult.value = null }
    fun dismissGachaReveal() { _gachaReveal.value = null }
    fun dismissEquipGachaReveal() { _equipGachaReveal.value = null }
    fun dismissOfflineReport() { _offlineReport.value = null }
    fun dismissActivePopup() { _state.update { it.copy(activePopup = null) } }
    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    fun openBattle() {
        val st = _state.value
        if (st.squadSlots.none { it != null }) {
            showToast("请至少编入 1 名远征英雄再出击！")
            return
        }
        val isBoss = st.currentPlanetStage % 5 == 0
        val mpCost = if (isBoss) 20 else 10
        if (st.manpower < mpCost) {
            _showManpowerRecruit.value = true
            showToast("兵力不足！本次远征需 $mpCost 兵力（当前 ${st.manpower}），已打开【星区征兵署】！")
            return
        }
        _state.update { it.copy(manpower = (it.manpower - mpCost).coerceAtLeast(0)) }
        _showBattleOverlay.value = true
        persistAsync()
    }

    fun closeBattle() { _showBattleOverlay.value = false }

    private fun persistAsync() {
        val snap = _state.value
        viewModelScope.launch { repository.saveState(snap) }
    }

    // --- Economy & Cabin Production ---

    fun computeCabinBonusPct(state: GameState, cabinType: CabinType): Int {
        val cabin = state.cabins[cabinType] ?: return 0
        val assignedId = cabin.assignedHeroId ?: return 0
        val heroInst = state.heroes[assignedId]?.takeIf { it.owned } ?: return 0
        val template = HeroCatalog.heroById[assignedId] ?: return 0
        val basePct = template.cabinBonusPerStarPct * heroInst.star
        val corePct = if (template.preferredCabin == cabinType) basePct else (basePct * 0.45f).roundToInt()
        // Machine Overdrive 6-pc Set Bonus: +50% cabin production speed!
        val eqBonus = EquipmentData.computeHeroEquipBonuses(assignedId, state.equipments)
        return corePct + eqBonus.cabinProdBonusPct.toInt()
    }

    fun computeProductionRates(state: GameState): ProductionRates {
        val tractorLvl = state.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1
        val starchLvl = state.cabins[CabinType.STARCH_BAY]?.level ?: 1
        val forgeLvl = state.cabins[CabinType.MACHINE_FORGE]?.level ?: 1
        val fuelLvl = state.cabins[CabinType.PROMETHIUM_REFINERY]?.level ?: 1
        val sanctumLvl = state.cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1

        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(state)
        val bestiarySalvageMult = 1.0 + bestiary.salvagePct / 100.0
        val celestial8Mult = if (EquipmentData.hasAnyCelestial8Set(state.equipments)) 2.0 else 1.0
        val fleet = state.fleetBonuses
        val shipCabinMult = (1.0 + fleet.cabinProdPct / 100.0) * fleet.orderIncomeMult
        val sanctumHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.BRIDGE_SANCTUM) / 100.0
        val foundryHeroMult = if (state.cabins[CabinType.GEAR_FOUNDRY]?.assignedHeroId == "cawlton") {
            1.0 + computeCabinBonusPct(state, CabinType.GEAR_FOUNDRY) / 100.0
        } else 1.0
        val starchHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.STARCH_BAY) / 100.0
        val moraleMult = (0.75 + (state.morale / 200.0)) * (1.0 + (starchLvl - 1) * 0.06)
        val globalMult = shipCabinMult * celestial8Mult * bestiarySalvageMult * sanctumHeroMult * foundryHeroMult *
            (1.0 + (sanctumLvl - 1) * 0.08) * moraleMult * (1.0 + (starchHeroMult - 1.0) * 0.5)

        val tractorBonus = (1.0 + computeCabinBonusPct(state, CabinType.TRACTOR_ARRAY) / 100.0) * fleet.salvageMult
        val forgeBonus = 1.0 + computeCabinBonusPct(state, CabinType.MACHINE_FORGE) / 100.0
        val fuelBonus = 1.0 + computeCabinBonusPct(state, CabinType.PROMETHIUM_REFINERY) / 100.0

        val scrapPerSec = (6.0 + tractorLvl * 4.5) * tractorBonus * globalMult
        val ceramitePerSec = (1.5 + forgeLvl * 1.6) * forgeBonus * globalMult
        val fuelPerSec = (1.2 + fuelLvl * 1.4) * fuelBonus * globalMult
        val starchPerSec = (4.2 + starchLvl * 3.5) * starchHeroMult * globalMult

        return ProductionRates(scrapPerSec, ceramitePerSec, fuelPerSec, starchPerSec, globalMult)
    }

    fun cabinUpgradeCosts(type: CabinType, currentLevel: Int): Pair<Long, Long> {
        val scale = 1.42.pow(currentLevel - 1)
        return (type.baseScrapCost * scale).toLong() to (type.baseCeramiteCost * scale).toLong()
    }

    fun onSalvageCollected(debrisKind: Int, isAuto: Boolean): String {
        val s = _state.value
        val tractorLvl = s.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1
        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(s)
        val fleet = s.fleetBonuses
        val celestial8Mult = if (EquipmentData.hasAnyCelestial8Set(s.equipments)) 2.0 else 1.0
        val heroMult = 1.0 + computeCabinBonusPct(s, CabinType.TRACTOR_ARRAY) / 100.0
        val isCrit = fleet.salvageCritPct > 0.0 && Random.nextDouble() * 100.0 < fleet.salvageCritPct
        val critMult = if (isCrit) 2.0 else 1.0
        val totalMult = fleet.salvageMult * celestial8Mult * heroMult * (1.0 + bestiary.salvagePct / 100.0) *
            (1.0 + (tractorLvl - 1) * 0.15) * (if (isAuto) 1.15 else 1.0) * critMult

        val effectiveKind = if (debrisKind != 3 && fleet.relicRatePct > 0.0 && Random.nextDouble() * 100.0 < fleet.relicRatePct * 0.25) {
            3
        } else debrisKind

        val extraStones = if (fleet.salvageBonusStones && Random.nextFloat() < 0.35f) {
            (18L * fleet.stoneDropMult).toLong()
        } else 0L

        var label = ""
        val critTag = if (isCrit) "暴击!" else ""
        val stoneTag = if (extraStones > 0L) " +${compactPopupAmt(extraStones)}石" else ""
        _state.update { st ->
            when (effectiveKind) {
                0 -> {
                    val amt = (38 * totalMult).roundToInt().toLong()
                    label = "${critTag}+${compactPopupAmt(amt)} 废铁$stoneTag"
                    st.copy(scrap = st.scrap + amt, starforgeStones = st.starforgeStones + extraStones)
                }
                1 -> {
                    val amt = (14 * totalMult).roundToInt().toLong()
                    label = "${critTag}+${compactPopupAmt(amt)} 陶钢$stoneTag"
                    st.copy(ceramite = st.ceramite + amt, starforgeStones = st.starforgeStones + extraStones)
                }
                2 -> {
                    val amt = (12 * totalMult).roundToInt().toLong()
                    label = "${critTag}+${compactPopupAmt(amt)} 燃料$stoneTag"
                    st.copy(fuel = st.fuel + amt, starforgeStones = st.starforgeStones + extraStones)
                }
                else -> {
                    val cry = (28 * fleet.orderIncomeMult * critMult).roundToInt().toLong()
                    val scrapBonus = (50 * totalMult).roundToInt().toLong()
                    label = "${critTag}+${compactPopupAmt(cry)} 虚空晶!$stoneTag"
                    st.copy(
                        voidCrystals = st.voidCrystals + cry,
                        scrap = st.scrap + scrapBonus,
                        starforgeStones = st.starforgeStones + extraStones
                    )
                }
            }
        }
        return label
    }

    private fun compactPopupAmt(value: Long): String = when {
        value >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
        value >= 10_000L -> String.format("%.1fK", value / 1_000.0)
        else -> value.toString()
    }

    fun upgradeCabin(type: CabinType) {
        val s = _state.value
        val cabin = s.cabins[type] ?: return
        val sanctumLvl = s.cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1
        if (type != CabinType.BRIDGE_SANCTUM && cabin.level >= sanctumLvl + 2) {
            showToast("请先升级【舰桥圣坛】以突破舱室等级上限！")
            return
        }
        val (scrapCost, ceramiteCost) = cabinUpgradeCosts(type, cabin.level)
        if (s.scrap < scrapCost || s.ceramite < ceramiteCost) {
            showToast("资源不足：需 $scrapCost 废铁 / $ceramiteCost 陶钢")
            return
        }
        _state.update { st ->
            val updatedCabins = st.cabins.toMutableMap()
            updatedCabins[type] = cabin.copy(level = cabin.level + 1)
            val newMorale = if (type == CabinType.STARCH_BAY) (st.morale + 4).coerceAtMost(100) else st.morale
            st.copy(
                scrap = st.scrap - scrapCost,
                ceramite = st.ceramite - ceramiteCost,
                cabins = updatedCabins,
                morale = newMorale
            )
        }
        showToast("【${type.displayName}】升至 Lv.${cabin.level + 1}！")
        persistAsync()
    }

    private fun foundryUnitCost(s: GameState): Pair<Long, Long> {
        val fleetEff = s.fleetBonuses.foundryEfficiencyPct / 100.0
        val discount = (1.0 - (computeCabinBonusPct(s, CabinType.GEAR_FOUNDRY) * 0.002 + fleetEff * 0.5).coerceAtMost(0.55))
        return (180 * discount).toLong().coerceAtLeast(50L) to (45 * discount).toLong().coerceAtLeast(12L)
    }

    private fun rollForgeRarityWithFleet(foundryLvl: Int, s: GameState): EquipRarity {
        val base = EquipmentData.rollForgeRarity(foundryLvl)
        val highBonusPct = s.fleetBonuses.foundryHighRarityPct
        if (highBonusPct > 0.0 && base.ordinal < EquipRarity.RED.ordinal && Random.nextDouble() * 100.0 < highBonusPct) {
            return EquipRarity.entries[base.ordinal + 1]
        }
        return base
    }

    private fun runAutoForgeSingleTick(s: GameState): GameState {
        val (scrapCost, ceramiteCost) = foundryUnitCost(s)
        if (s.scrap < scrapCost || s.ceramite < ceramiteCost) return s
        val foundryLvl = s.cabins[CabinType.GEAR_FOUNDRY]?.level ?: 1
        val rolledRarity = rollForgeRarityWithFleet(foundryLvl, s)
        val item = EquipmentData.generateEquipment(rarity = rolledRarity)
        val baseStones = ((25L + foundryLvl * 4L) * s.fleetBonuses.stoneDropMult).toLong()
        return if (rolledRarity.ordinal < s.autoSmeltBelowRarity.ordinal) {
            s.copy(
                scrap = s.scrap - scrapCost,
                ceramite = s.ceramite - ceramiteCost,
                starforgeStones = s.starforgeStones + baseStones + rolledRarity.dismantleStones
            )
        } else {
            s.copy(
                scrap = s.scrap - scrapCost,
                ceramite = s.ceramite - ceramiteCost,
                starforgeStones = s.starforgeStones + baseStones,
                equipments = s.equipments + item
            )
        }
    }

    fun forgeEquipmentFromFoundry(count: Int) {
        val st = _state.value
        val (unitScrap, unitCeramite) = foundryUnitCost(st)
        val totalScrap = unitScrap * count
        val totalCeramite = unitCeramite * count
        if (st.scrap < totalScrap || st.ceramite < totalCeramite) {
            showToast("锻造 ×$count 需 $totalScrap 废铁 与 $totalCeramite 陶钢")
            return
        }
        val foundryLvl = st.cabins[CabinType.GEAR_FOUNDRY]?.level ?: 1
        val allRolled = List(count) {
            EquipmentData.generateEquipment(rarity = rollForgeRarityWithFleet(foundryLvl, st))
        }
        val autoSmelt = st.autoForgeMonthCardOwned && st.autoForgeEnabled
        val kept = mutableListOf<EquipmentItem>()
        var smeltedCount = 0
        var smeltStones = 0L
        allRolled.forEach { eq ->
            if (autoSmelt && eq.rarity.ordinal < st.autoSmeltBelowRarity.ordinal) {
                smeltedCount++
                smeltStones += eq.rarity.dismantleStones
            } else {
                kept.add(eq)
            }
        }
        val byproductStones = (count * (25L + foundryLvl * 4L) * st.fleetBonuses.stoneDropMult).toLong()
        val totalStones = byproductStones + smeltStones

        _state.update { cur ->
            cur.copy(
                scrap = cur.scrap - totalScrap,
                ceramite = cur.ceramite - totalCeramite,
                starforgeStones = cur.starforgeStones + totalStones,
                equipments = cur.equipments + kept
            )
        }
        if (count >= 10) {
            val best = allRolled.maxByOrNull { it.rarity.ordinal * 10000 + EquipmentData.itemPowerScore(it) } ?: allRolled.first()
            _equipGachaReveal.value = EquipGachaRevealState(allRolled, best)
            if (smeltedCount > 0) {
                showToast("锻造 ×10 完成！自动分解低品 ${smeltedCount} 件，共获星铸强化石 +$totalStones！")
            }
        } else {
            val item = allRolled.first()
            val msg = if (smeltedCount > 0) {
                "锻出【${item.rarity.shortLabel}·${item.name}】已自动熔炼 → 强化石 +$totalStones！"
            } else {
                "锻造成功！【${item.rarity.shortLabel}·${item.name}】入军械库，副产强化石 +$totalStones！"
            }
            showToast(msg)
        }
        persistAsync()
    }

    fun toggleAutoForge() {
        val st = _state.value
        if (!st.autoForgeMonthCardOwned) {
            val popup = buildFlashOffer(
                id = "lilith_autoforge_68_${System.currentTimeMillis()}",
                title = "机魂永动月卡 · 莉莉丝锻造托管契约",
                subtitle = "解锁【自动连续锻造 + 低品自动分解换强化石】特权，睡前挂机一夜满仓神装！",
                triggerReason = "锻造炉自动挂机特权",
                heroId = "cawlton",
                shardsReward = 0,
                crystalsReward = 1980,
                priceRmb = 68,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.AUTO_FORGE_MONTHLY_68,
                rebateLabel = "尊享月卡 900% 返利",
                stonesReward = 5000L
            )
            _state.update { it.copy(activePopup = popup) }
            return
        }
        val next = !st.autoForgeEnabled
        _state.update { it.copy(autoForgeEnabled = next) }
        showToast(if (next) "机魂自动连续锻造已开启（每4秒自动打造）！" else "已暂停自动锻造")
        persistAsync()
    }

    fun setAutoSmeltThreshold(rarity: EquipRarity) {
        _state.update { it.copy(autoSmeltBelowRarity = rarity) }
        showToast("自动分解阈值已设为：低于【${rarity.shortLabel}】自动熔炼换强化石")
        persistAsync()
    }

    // --- Manpower Recruitment & Economic Sinks ---

    fun exchangeManpowerScrapStarch() {
        val st = _state.value
        if (st.dailyScrapRecruitCount >= 3) {
            showToast("今日废铁+淀粉征募次数已用完（3/3）")
            return
        }
        if (st.scrap < 5000L || st.starch < 2000L) {
            showToast("物资不足：需要 5,000 废铁 与 2,000 合成淀粉")
            return
        }
        _state.update { cur ->
            cur.copy(
                scrap = cur.scrap - 5000L,
                starch = cur.starch - 2000L,
                manpower = cur.manpower + 30,
                dailyScrapRecruitCount = cur.dailyScrapRecruitCount + 1
            )
        }
        showToast("物资征募完成！兵力 +30（剩余 ${2 - st.dailyScrapRecruitCount}/3 次）")
        persistAsync()
    }

    fun exchangeManpowerCrystals() {
        val st = _state.value
        if (st.dailyCrystalRecruitCount >= 5) {
            showToast("今日虚空晶急征次数已用完（5/5）")
            return
        }
        val cost = 150L + st.dailyCrystalRecruitCount * 75L
        if (st.voidCrystals < cost) {
            showToast("虚空晶不足（当前需 $cost 晶）")
            return
        }
        _state.update { cur ->
            cur.copy(
                voidCrystals = cur.voidCrystals - cost,
                manpower = cur.manpower + 50,
                dailyCrystalRecruitCount = cur.dailyCrystalRecruitCount + 1
            )
        }
        showToast("虚空晶急征生效！兵力 +50")
        persistAsync()
    }

    fun useRecruitmentOrder() {
        val st = _state.value
        if (st.recruitmentOrders <= 0) {
            showToast("货仓中没有可用的【帝国征兵令】")
            return
        }
        _state.update { cur ->
            cur.copy(
                recruitmentOrders = cur.recruitmentOrders - 1,
                manpower = cur.manpower + 60
            )
        }
        showToast("使用【帝国征兵令】×1！军团兵力立增 +60！")
        persistAsync()
    }

    fun triggerLilithManpowerPack(kind: TemptationRewardKind) {
        _showManpowerRecruit.value = false
        val popup = if (kind == TemptationRewardKind.MANPOWER_PACK_6) {
            buildFlashOffer(
                id = "lilith_mp6_${System.currentTimeMillis()}",
                title = "紧急征兵契约 · 莉莉丝的军团急援",
                subtitle = "立得 300 兵力 + 帝国征兵令 ×3 + 680 虚空晶，立刻重返远征与星域前线！",
                triggerReason = "星区征兵署·¥6紧急征兵包",
                heroId = "gore",
                shardsReward = 0,
                crystalsReward = 680,
                priceRmb = 6,
                triggerType = TemptationTriggerType.RESOURCE_SHORTAGE,
                rewardKind = TemptationRewardKind.MANPOWER_PACK_6,
                rebateLabel = "紧急驰援 1000% 返利",
                stonesReward = 600L
            )
        } else {
            buildFlashOffer(
                id = "lilith_mp30_${System.currentTimeMillis()}",
                title = "无畏军团兵源箱 · 永久兵力扩容契约",
                subtitle = "立得 1,500 兵力 + 永久兵力上限 +50 + 征兵令 ×8，助您横扫三大星区！",
                triggerReason = "星区征兵署·¥30无畏兵源箱",
                heroId = "tielong",
                shardsReward = 0,
                crystalsReward = 1980,
                priceRmb = 30,
                triggerType = TemptationTriggerType.RESOURCE_SHORTAGE,
                rewardKind = TemptationRewardKind.MANPOWER_PACK_30,
                rebateLabel = "超值兵源 1200% 返利",
                stonesReward = 2000L
            )
        }
        _state.update { it.copy(activePopup = popup) }
    }

    fun assignHeroToCabin(cabinType: CabinType, heroId: String?) {
        _state.update { st ->
            val updated = st.cabins.toMutableMap()
            if (heroId != null) {
                updated.forEach { (k, v) ->
                    if (v.assignedHeroId == heroId) {
                        updated[k] = v.copy(assignedHeroId = null)
                    }
                }
            }
            val current = updated[cabinType] ?: return@update st
            updated[cabinType] = current.copy(assignedHeroId = heroId)
            st.copy(cabins = updated)
        }
        val heroName = heroId?.let { HeroCatalog.heroById[it]?.name }
        showToast(if (heroName != null) "已委任【$heroName】进驻【${cabinType.displayName}】，2技能生效！" else "已撤回该舱室委任英雄")
        persistAsync()
    }

    // --- Expedition Squad, 8 Planets, Faction Auras & Hero Growth ---

    fun selectPlanet(planetId: String) {
        val planet = PlanetsData.byId[planetId] ?: return
        _state.update { it.copy(selectedPlanetId = planetId) }
        showToast("战舰跃迁至【${planet.name}】 · 当前第 ${_state.value.currentPlanetStage} 关")
        persistAsync()
    }

    fun computeSquadPower(state: GameState): Int {
        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(state)
        val rawPower = state.squadSlots.filterNotNull().sumOf { id ->
            val t = HeroCatalog.heroById[id] ?: return@sumOf 0
            val inst = state.heroes[id] ?: return@sumOf 0
            val eq = EquipmentData.computeHeroEquipBonuses(id, state.equipments)
            HeroCatalog.computeHeroPower(t, inst, bestiary, eq)
        }
        val auras = computeActiveAuras(state)
        val auraMult = 1.0 + auras.sumOf { if (it.tier >= 2) 0.16 else 0.08 }
        val sanctumBonus = 1.0 + ((state.cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1) - 1) * 0.05
        val fleet = state.fleetBonuses
        val fleetCombatMult = 1.0 + (fleet.teamAtkPct + fleet.teamHpDefPct * 0.8 + fleet.teamCritDmgPct * 0.4 + fleet.teamFinalDmgPct * 1.1) / 100.0
        return (rawPower * auraMult * sanctumBonus * fleetCombatMult).toInt()
    }

    fun computeActiveAuras(state: GameState): List<ActiveFactionAura> {
        val counts = mutableMapOf<Faction, Int>()
        state.squadSlots.filterNotNull().forEach { id ->
            val f = HeroCatalog.heroById[id]?.faction ?: return@forEach
            counts[f] = (counts[f] ?: 0) + 1
        }
        return counts.mapNotNull { (faction, cnt) ->
            if (cnt >= 2) {
                val tier = if (cnt >= 3) 2 else 1
                val summary = when (faction) {
                    Faction.ASTAR_GUARD -> if (tier == 2) "全队护甲 +45%" else "全队护甲 +22%"
                    Faction.COG_CONCLAVE -> if (tier == 2) "全队攻速 +35%" else "全队攻速 +18%"
                    Faction.FLAME_OATH -> if (tier == 2) "初始能量 +65" else "初始能量 +35"
                    Faction.IMPERIAL_GUARD -> if (tier == 2) "全队生命 +38%" else "全队生命 +18%"
                    Faction.ROGUE_TRADERS -> if (tier == 2) "全队暴击 +30%" else "全队暴击 +15%"
                }
                ActiveFactionAura(faction, cnt, tier, summary)
            } else null
        }
    }

    fun swapSquadSlots(slotA: Int, slotB: Int) {
        if (slotA !in 0..4 || slotB !in 0..4 || slotA == slotB) return
        _state.update { st ->
            val list = st.squadSlots.toMutableList()
            val tmp = list[slotA]
            list[slotA] = list[slotB]
            list[slotB] = tmp
            st.copy(squadSlots = list)
        }
        persistAsync()
    }

    fun toggleHeroInSquad(heroId: String) {
        val st = _state.value
        val inst = st.heroes[heroId]
        if (inst == null || !inst.owned) {
            showToast("尚未招募该英雄，可在卡池招募或碎片合成！")
            return
        }
        val existingIdx = st.squadSlots.indexOf(heroId)
        _state.update { cur ->
            val list = cur.squadSlots.toMutableList()
            if (existingIdx >= 0) {
                if (list.count { it != null } <= 1) {
                    showToast("远征战团至少保留 1 名成员！")
                    return@update cur
                }
                list[existingIdx] = null
            } else {
                val template = HeroCatalog.heroById[heroId]
                val preferredIndices = if (template?.role?.name in listOf("TANK", "FIGHTER")) {
                    listOf(0, 1, 2, 3, 4)
                } else {
                    listOf(2, 3, 4, 0, 1)
                }
                val freeIdx = preferredIndices.firstOrNull { list[it] == null }
                if (freeIdx == null) {
                    showToast("5 人阵位已满，请先下阵 1 名英雄或点击阵位调整")
                    return@update cur
                }
                list[freeIdx] = heroId
            }
            cur.copy(squadSlots = list)
        }
        persistAsync()
    }

    /**
     * Star-up or synthesize hero. Automatically supplements missing shards with
     * matching-rarity Universal Shards (蓝/紫/金/红万能碎片)!
     */
    fun starUpHero(heroId: String) {
        val st = _state.value
        val inst = st.heroes[heroId] ?: return
        val template = HeroCatalog.heroById[heroId] ?: return
        val uniAvailable = st.universalShards[template.rarity] ?: 0

        if (!inst.owned) {
            val synthNeed = template.rarity.synthShards
            val totalAvail = inst.shards + uniAvailable
            if (totalAvail >= synthNeed) {
                val useHeroShards = minOf(inst.shards, synthNeed)
                val useUniShards = synthNeed - useHeroShards
                _state.update { cur ->
                    val updated = cur.heroes.toMutableMap()
                    updated[heroId] = inst.copy(
                        owned = true,
                        star = template.rarity.initialStar,
                        shards = inst.shards - useHeroShards
                    )
                    val updatedUni = cur.universalShards.toMutableMap()
                    if (useUniShards > 0) updatedUni[template.rarity] = (uniAvailable - useUniShards).coerceAtLeast(0)
                    cur.copy(heroes = updated, universalShards = updatedUni)
                }
                val uniNote = if (useUniShards > 0) "（含万能碎片×$useUniShards）" else ""
                showToast("合成成功！招募【${template.name}】(${template.rarity.initialStar}★)$uniNote")
                persistAsync()
            } else {
                showToast("需要 $synthNeed 碎片合成（当前专属 ${inst.shards} + 同阶万能 $uniAvailable）")
            }
            return
        }

        val needed = HeroCatalog.shardsNeededForNextStar(inst.star)
        if (needed == null) {
            showToast("已达最高 10★ 星穹巅峰！")
            return
        }
        val totalAvail = inst.shards + uniAvailable
        if (totalAvail < needed) {
            showToast("碎片不足！升至 ${inst.star + 1}★ 需 $needed 片（专属 ${inst.shards} + 万能 $uniAvailable）")
            return
        }

        val useHeroShards = minOf(inst.shards, needed)
        val useUniShards = needed - useHeroShards
        val newStar = inst.star + 1
        val milestoneMsg = when (newStar) {
            3 -> "解锁第 4 核心质变技能！"
            6 -> "解锁专属武器质变形态！"
            8 -> "芯片槽全部开放！"
            else -> "全属性大幅跃升！"
        }

        val shouldTriggerFirstStarPopup = !st.firstStarUpTriggered
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            updated[heroId] = inst.copy(star = newStar, shards = inst.shards - useHeroShards)
            val updatedUni = cur.universalShards.toMutableMap()
            if (useUniShards > 0) updatedUni[template.rarity] = (uniAvailable - useUniShards).coerceAtLeast(0)

            val popup = if (shouldTriggerFirstStarPopup) {
                buildFlashOffer(
                    id = "star_up_${heroId}_${newStar}",
                    title = "火漆急敕·升星跃迁秘匣",
                    subtitle = "恭喜【${template.name}】突破 ${newStar}★！限时 15 分钟冲刺下一质变节点",
                    triggerReason = "首次英雄升星触发",
                    heroId = heroId,
                    shardsReward = 180,
                    crystalsReward = 1280,
                    priceRmb = 98
                )
            } else cur.activePopup

            cur.copy(
                heroes = updated,
                universalShards = updatedUni,
                firstStarUpTriggered = true,
                activePopup = popup
            )
        }
        val uniNote = if (useUniShards > 0) "（自动补足万能碎片×$useUniShards）" else ""
        showToast("【${template.name}】晋升 ${newStar}★！$milestoneMsg$uniNote")
        persistAsync()
    }

    fun upgradeHeroWeapon(heroId: String) {
        val st = _state.value
        val inst = st.heroes[heroId]?.takeIf { it.owned } ?: return
        val costCeramite = 60L + inst.weaponLevel * 45L
        val costFuel = 35L + inst.weaponLevel * 25L
        if (st.ceramite < costCeramite || st.fuel < costFuel) {
            showToast("专武强化需 $costCeramite 陶钢 与 $costFuel 燃料")
            return
        }
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            updated[heroId] = inst.copy(weaponLevel = inst.weaponLevel + 1)
            cur.copy(
                ceramite = cur.ceramite - costCeramite,
                fuel = cur.fuel - costFuel,
                heroes = updated
            )
        }
        showToast("专武强化至 +${inst.weaponLevel + 1}！")
        persistAsync()
    }

    fun updateHeroCustomPortrait(heroId: String, uriString: String?) {
        val artKey = "hero_$heroId"
        if (uriString == null) {
            deleteCustomArt(artKey)
            return
        }
        if (uriString.startsWith("content://")) {
            uploadSingleArt(artKey, Uri.parse(uriString))
            return
        }
        _state.update { cur ->
            val inst = cur.heroes[heroId] ?: return@update cur
            val updated = cur.heroes.toMutableMap()
            updated[heroId] = inst.copy(customPortraitUri = uriString)
            cur.copy(
                heroes = updated,
                customArtPaths = cur.customArtPaths + (artKey to uriString)
            )
        }
        showToast("已替换并永久绑定高清立绘！")
        persistAsync()
    }

    fun updateCustomTemptressUri(uriString: String?) {
        if (uriString == null) {
            deleteCustomArt(PortraitPromptsData.LILITH_ART_KEY)
            return
        }
        if (uriString.startsWith("content://")) {
            uploadSingleArt(PortraitPromptsData.LILITH_ART_KEY, Uri.parse(uriString))
            return
        }
        _state.update {
            it.copy(
                customTemptressUri = uriString,
                customArtPaths = it.customArtPaths + (PortraitPromptsData.LILITH_ART_KEY to uriString)
            )
        }
        showToast("已替换【靡音妖姬·莉莉丝】高清立绘！")
        persistAsync()
    }

    fun uploadSingleArt(artKey: String, uri: Uri) {
        viewModelScope.launch {
            val savedPath = ArtStorageManager.saveFromUri(getApplication(), artKey, uri)
            if (savedPath == null) {
                showToast("读取图片失败，请重试选择本地高清图片")
                return@launch
            }
            applySavedArtPath(artKey, savedPath)
            showToast("高清立绘已永久写入本地资产库（重启不丢失）！")
            persistAsync()
        }
    }

    fun batchUploadArt(uris: List<Uri>) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            var matchedCount = 0
            var unmatchedCount = 0
            val savedMap = mutableMapOf<String, String>()
            uris.forEach { uri ->
                val name = ArtStorageManager.resolveDisplayName(ctx, uri)
                val key = ArtStorageManager.matchArtKeyFromFilename(name)
                if (key != null) {
                    val savedPath = ArtStorageManager.saveFromUri(ctx, key, uri)
                    if (savedPath != null) {
                        savedMap[key] = savedPath
                        matchedCount++
                    }
                } else {
                    unmatchedCount++
                }
            }
            if (savedMap.isNotEmpty()) {
                _state.update { cur ->
                    val heroesCopy = cur.heroes.toMutableMap()
                    var newLilith = cur.customTemptressUri
                    savedMap.forEach { (k, p) ->
                        if (k == PortraitPromptsData.LILITH_ART_KEY) {
                            newLilith = p
                        } else if (k.startsWith("hero_")) {
                            val hid = k.removePrefix("hero_")
                            heroesCopy[hid]?.let { heroesCopy[hid] = it.copy(customPortraitUri = p) }
                        }
                    }
                    cur.copy(
                        customArtPaths = cur.customArtPaths + savedMap,
                        customTemptressUri = newLilith,
                        heroes = heroesCopy
                    )
                }
                persistAsync()
            }
            val extra = if (unmatchedCount > 0) "（另有 $unmatchedCount 张未匹配文件名）" else ""
            showToast("批量导入完成！成功绑定 $matchedCount 张高清立绘$extra")
        }
    }

    fun deleteCustomArt(artKey: String) {
        ArtStorageManager.deleteArt(getApplication(), artKey)
        _state.update { cur ->
            val updatedArt = cur.customArtPaths - artKey
            val heroesCopy = cur.heroes.toMutableMap()
            var newLilith = cur.customTemptressUri
            if (artKey == PortraitPromptsData.LILITH_ART_KEY) {
                newLilith = null
            } else if (artKey.startsWith("hero_")) {
                val hid = artKey.removePrefix("hero_")
                heroesCopy[hid]?.let { heroesCopy[hid] = it.copy(customPortraitUri = null) }
            }
            cur.copy(
                customArtPaths = updatedArt,
                customTemptressUri = newLilith,
                heroes = heroesCopy
            )
        }
        showToast("已恢复该槽位的默认高清资产")
        persistAsync()
    }

    fun setCustomArtUrl(artKey: String, url: String) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            showToast("请输入以 https:// 或 http:// 开头的有效图片直链")
            return
        }
        _state.update { cur ->
            cur.copy(customArtPaths = cur.customArtPaths + (artKey to trimmed))
        }
        showToast("✓ 自定义舰船/涂装图片直链已生效并写入存档！")
        persistAsync()
    }

    fun saveCustomGeminiApiKey(key: String) {
        val trimmed = key.trim()
        _state.update { it.copy(customGeminiApiKey = trimmed) }
        showToast(if (trimmed.isNotBlank()) "✓ Gemini API Key 已永久加密保存至本地存档！" else "已清除自定义 API Key")
        persistAsync()
    }

    suspend fun requestAiPortrait(
        artKey: String,
        prompt: String,
        aspectRatio: String = "3:4"
    ): PortraitAiResult {
        _generatingArtKey.value = artKey
        return try {
            val res = AiArtGenerator.generateAndSave(
                context = getApplication(),
                artKey = artKey,
                prompt = prompt,
                aspectRatio = aspectRatio,
                userCustomKey = _state.value.customGeminiApiKey
            )
            if (res is PortraitAiResult.Success) {
                applySavedArtPath(artKey, res.savedPath)
                persistAsync()
            }
            res
        } finally {
            if (_generatingArtKey.value == artKey) {
                _generatingArtKey.value = null
            }
        }
    }

    fun generateHeroAiPortrait(heroId: String) {
        val template = HeroCatalog.heroById[heroId] ?: return
        val artKey = "hero_$heroId"
        if (_generatingArtKey.value != null) {
            showToast("正在生成立绘，请稍候片刻...")
            return
        }
        viewModelScope.launch {
            showToast("✨ 正在调用 AI 绘制【${template.name}】哥特立绘...")
            when (val res = requestAiPortrait(artKey, PortraitPromptsData.promptForHero(template), "3:4")) {
                is PortraitAiResult.Success -> showToast("✦【${template.name}】高清立绘生成成功并已永久保存！")
                is PortraitAiResult.Error -> showToast(res.message)
            }
        }
    }

    fun generateLilithAiPortrait() {
        if (_generatingArtKey.value != null) {
            showToast("正在生成立绘，请稍候片刻...")
            return
        }
        viewModelScope.launch {
            showToast("✨ 正在召唤 AI 绘制【靡音妖姬·莉莉丝】魅惑高清立绘...")
            when (val res = requestAiPortrait(PortraitPromptsData.LILITH_ART_KEY, PortraitPromptsData.LILITH_PROMPT, "3:4")) {
                is PortraitAiResult.Success -> showToast("♡ 莉莉丝高清立绘生成成功并已永久保存！")
                is PortraitAiResult.Error -> showToast(res.message)
            }
        }
    }

    fun generateShipAiPortrait(ship: ShipSpec) {
        if (_generatingArtKey.value != null) {
            showToast("正在生成立绘，请稍候片刻...")
            return
        }
        viewModelScope.launch {
            showToast("✨ 正在绘制【${ship.shortName}】星际哥特战舰立绘...")
            val artKey = ShipsData.artKeyForShip(ship.id)
            when (val res = requestAiPortrait(artKey, PortraitPromptsData.promptForShip(ship), "16:9")) {
                is PortraitAiResult.Success -> showToast("⚓【${ship.shortName}】战舰立绘生成成功并已永久保存！")
                is PortraitAiResult.Error -> showToast(res.message)
            }
        }
    }

    fun generateActiveShipAiPortrait() {
        generateShipAiPortrait(_state.value.fleetBonuses.activeShip)
    }

    fun batchGenerateCoreArt() {
        if (_aiBatchProgress.value.active) return
        val st = _state.value
        val activeShip = st.fleetBonuses.activeShip
        val goldAndRed = HeroesData.allHeroes.filter { it.rarity == HeroRarity.GOLD || it.rarity == HeroRarity.RED }
        val tasks = buildList {
            add(Triple(PortraitPromptsData.LILITH_ART_KEY, "靡音妖姬·莉莉丝", Pair(PortraitPromptsData.LILITH_PROMPT, "3:4")))
            goldAndRed.forEach { h ->
                add(Triple("hero_${h.id}", h.name, Pair(PortraitPromptsData.promptForHero(h), "3:4")))
            }
            add(Triple(ShipsData.artKeyForShip(activeShip.id), activeShip.shortName, Pair(PortraitPromptsData.promptForShip(activeShip), "16:9")))
        }
        viewModelScope.launch {
            var successCount = 0
            var failCount = 0
            for ((idx, task) in tasks.withIndex()) {
                val (key, label, promptPair) = task
                _aiBatchProgress.value = AiBatchProgress(
                    active = true,
                    currentIndex = idx + 1,
                    totalCount = tasks.size,
                    currentLabel = label,
                    activeKey = key
                )
                val res = requestAiPortrait(key, promptPair.first, promptPair.second)
                when (res) {
                    is PortraitAiResult.Success -> successCount++
                    is PortraitAiResult.Error -> {
                        failCount++
                        if (res.message.contains("未检测到 Gemini API Key")) {
                            showToast(res.message)
                            break
                        }
                    }
                }
            }
            _aiBatchProgress.value = AiBatchProgress(
                active = false,
                currentIndex = tasks.size,
                totalCount = tasks.size,
                currentLabel = "",
                activeKey = null
            )
            if (successCount > 0) {
                showToast("✦ 批量核心立绘生成完毕：成功 $successCount 张，失败 $failCount 张！")
            }
        }
    }

    private fun applySavedArtPath(artKey: String, savedPath: String) {
        _state.update { cur ->
            val heroesCopy = cur.heroes.toMutableMap()
            var newLilith = cur.customTemptressUri
            if (artKey == PortraitPromptsData.LILITH_ART_KEY) {
                newLilith = savedPath
            } else if (artKey.startsWith("hero_")) {
                val hid = artKey.removePrefix("hero_")
                heroesCopy[hid]?.let { heroesCopy[hid] = it.copy(customPortraitUri = savedPath) }
            }
            cur.copy(
                customArtPaths = cur.customArtPaths + (artKey to savedPath),
                customTemptressUri = newLilith,
                heroes = heroesCopy
            )
        }
    }

    // --- 8-Slot x 7-Rarity x 4-Set Equipment Management ---

    fun equipItemToHero(heroId: String, equipUid: String) {
        val st = _state.value
        val target = st.equipments.find { it.uid == equipUid } ?: return
        _state.update { cur ->
            val updated = cur.equipments.map { eq ->
                when {
                    eq.uid == equipUid -> eq.copy(equippedHeroId = heroId)
                    eq.equippedHeroId == heroId && eq.slot == target.slot -> eq.copy(equippedHeroId = null)
                    else -> eq
                }
            }
            cur.copy(equipments = updated)
        }
        showToast("已穿戴【${target.name}】(+${target.level})，战力实时刷新！")
        persistAsync()
    }

    fun unequipItem(equipUid: String) {
        _state.update { cur ->
            cur.copy(equipments = cur.equipments.map { if (it.uid == equipUid) it.copy(equippedHeroId = null) else it })
        }
        showToast("已卸下该装备至军械库")
        persistAsync()
    }

    fun upgradeEquipmentOne(equipUid: String) {
        val st = _state.value
        val eq = st.equipments.find { it.uid == equipUid } ?: return
        if (eq.level >= eq.rarity.maxLevel) {
            showToast("该装备已达最高等级 Lv.${eq.rarity.maxLevel}！")
            return
        }
        val cost = EquipmentData.upgradeCostStones(eq.rarity, eq.level)
        if (st.starforgeStones < cost) {
            showToast("星铸强化石不足（需 $cost 石，当前 ${st.starforgeStones}）")
            if (st.activePopup == null) triggerResourceShortagePopup("强化石不足触发")
            return
        }
        val oldScore = EquipmentData.itemPowerScore(eq)
        val upgraded = eq.copy(level = eq.level + 1)
        val newScore = EquipmentData.itemPowerScore(upgraded)
        _state.update { cur ->
            cur.copy(
                starforgeStones = cur.starforgeStones - cost,
                equipments = cur.equipments.map { if (it.uid == equipUid) upgraded else it }
            )
        }
        showToast("✦【${eq.name}】强化至 +${upgraded.level}！战力暴涨 +${newScore - oldScore}")
        persistAsync()
    }

    fun upgradeEquipmentMax(equipUid: String) {
        val st = _state.value
        val eq = st.equipments.find { it.uid == equipUid } ?: return
        if (eq.level >= eq.rarity.maxLevel) {
            showToast("已达当前品级最高等级 Lv.${eq.rarity.maxLevel}")
            return
        }
        var stones = st.starforgeStones
        var curLv = eq.level
        while (curLv < eq.rarity.maxLevel) {
            val c = EquipmentData.upgradeCostStones(eq.rarity, curLv)
            if (stones < c) break
            stones -= c
            curLv++
        }
        val gained = curLv - eq.level
        if (gained == 0) {
            showToast("星铸强化石不足，无法继续一键升级！")
            if (st.activePopup == null) triggerResourceShortagePopup("强化石不足触发")
            return
        }
        val oldScore = EquipmentData.itemPowerScore(eq)
        val upgraded = eq.copy(level = curLv)
        val delta = EquipmentData.itemPowerScore(upgraded) - oldScore
        _state.update { cur ->
            cur.copy(
                starforgeStones = stones,
                equipments = cur.equipments.map { if (it.uid == equipUid) upgraded else it }
            )
        }
        showToast("⚡ 一键连升 +$gained 级（Lv.$curLv）！战力飙升 +$delta！")
        persistAsync()
    }

    fun oneTapEquipBest8(heroId: String) {
        val st = _state.value
        val list = st.equipments.toMutableList()
        var changed = 0

        EquipSlot.entries.forEach { slot ->
            val current = list.find { it.equippedHeroId == heroId && it.slot == slot }
            val currentScore = current?.let { EquipmentData.itemPowerScore(it) } ?: -1
            val bestIdle = list
                .filter { it.slot == slot && it.equippedHeroId == null }
                .maxByOrNull { EquipmentData.itemPowerScore(it) }
            if (bestIdle != null && EquipmentData.itemPowerScore(bestIdle) > currentScore) {
                if (current != null) {
                    val idxCur = list.indexOfFirst { it.uid == current.uid }
                    if (idxCur >= 0) list[idxCur] = current.copy(equippedHeroId = null)
                }
                val idxBest = list.indexOfFirst { it.uid == bestIdle.uid }
                if (idxBest >= 0) list[idxBest] = bestIdle.copy(equippedHeroId = heroId)
                changed++
            }
        }
        if (changed == 0) {
            showToast("当前 8 槽已穿戴军械库中最强闲置装备！")
            return
        }
        _state.update { it.copy(equipments = list) }
        showToast("✦ 一键穿戴最强生效！更换 $changed 个装备槽，套装与战力已刷新！")
        persistAsync()
    }

    fun oneTapUpgradeAll8(heroId: String) {
        val st = _state.value
        val wornIndices = st.equipments.indices.filter { st.equipments[it].equippedHeroId == heroId }
        if (wornIndices.isEmpty()) {
            showToast("该英雄尚未穿戴装备，请先【一键穿戴最强】！")
            return
        }
        val list = st.equipments.toMutableList()
        var stones = st.starforgeStones
        val oldTotal = wornIndices.sumOf { EquipmentData.itemPowerScore(list[it]) }
        var totalUpgrades = 0

        // Round-robin upgrade all 8 worn slots fairly until stones run out or all hit max level
        var progressed = true
        while (progressed && totalUpgrades < 480) {
            progressed = false
            for (idx in wornIndices) {
                val eq = list[idx]
                if (eq.level < eq.rarity.maxLevel) {
                    val c = EquipmentData.upgradeCostStones(eq.rarity, eq.level)
                    if (stones >= c) {
                        stones -= c
                        list[idx] = eq.copy(level = eq.level + 1)
                        totalUpgrades++
                        progressed = true
                    }
                }
            }
        }
        if (totalUpgrades == 0) {
            showToast("星铸强化石不足或全身 8 槽均已满级！")
            return
        }
        val newTotal = wornIndices.sumOf { EquipmentData.itemPowerScore(list[it]) }
        _state.update { it.copy(starforgeStones = stones, equipments = list) }
        showToast("⚡ 全身 8 槽一键强化共 +$totalUpgrades 级！总战力暴涨 +${newTotal - oldTotal}！")
        persistAsync()
    }

    fun toggleEquipLock(equipUid: String) {
        _state.update { cur ->
            cur.copy(
                equipments = cur.equipments.map { eq ->
                    if (eq.uid == equipUid) eq.copy(locked = !eq.locked) else eq
                }
            )
        }
        persistAsync()
    }

    fun dismantleSingleEquip(equipUid: String) {
        val st = _state.value
        val eq = st.equipments.find { it.uid == equipUid } ?: return
        if (eq.equippedHeroId != null) {
            showToast("请先卸下该装备再分解")
            return
        }
        if (eq.locked) {
            showToast("该装备已锁定防误删，请先解锁")
            return
        }
        val stonesBack = eq.rarity.dismantleStones + (eq.level - 1) * 8L
        _state.update { cur ->
            cur.copy(
                starforgeStones = cur.starforgeStones + stonesBack,
                equipments = cur.equipments.filterNot { it.uid == equipUid }
            )
        }
        showToast("分解【${eq.name}】→ 星铸强化石 +$stonesBack")
        persistAsync()
    }

    fun oneTapDismantleLowEquipments() {
        val st = _state.value
        val toDismantle = st.equipments.filter {
            it.equippedHeroId == null && !it.locked && it.rarity.ordinal < EquipRarity.PURPLE.ordinal
        }
        if (toDismantle.isEmpty()) {
            showToast("军械库中没有未锁定的紫品以下闲置装备")
            return
        }
        val stonesGain = toDismantle.sumOf { it.rarity.dismantleStones + (it.level - 1) * 8L }
        val dismantleIds = toDismantle.map { it.uid }.toSet()
        _state.update { cur ->
            cur.copy(
                starforgeStones = cur.starforgeStones + stonesGain,
                equipments = cur.equipments.filterNot { it.uid in dismantleIds }
            )
        }
        showToast("分解 ${toDismantle.size} 件白/绿/蓝未锁定装备 → 星铸强化石 +$stonesGain！")
        persistAsync()
    }

    fun openChest(type: ChestType, countRequested: Int) {
        val st = _state.value
        val avail = st.chests[type] ?: 0
        val count = countRequested.coerceIn(1, avail)
        if (avail <= 0) {
            showToast("该宝箱库存不足")
            return
        }

        val generatedEquips = mutableListOf<EquipmentItem>()
        var stonesGain = 0L
        var crystalsGain = 0L
        var scrapGain = 0L
        var ceramiteGain = 0L
        var starchGain = 0L

        repeat(count) {
            when (type) {
                ChestType.BLUE_EQUIP -> {
                    generatedEquips.add(EquipmentData.generateEquipment(rarity = EquipRarity.BLUE))
                    stonesGain += 120L
                }
                ChestType.PURPLE_SET -> {
                    generatedEquips.add(EquipmentData.generateEquipment(rarity = EquipRarity.PURPLE, forcedSet = EquipSet.entries.random()))
                    stonesGain += 320L
                }
                ChestType.ORANGE_SET -> {
                    generatedEquips.add(EquipmentData.generateEquipment(rarity = EquipRarity.ORANGE, forcedSet = EquipSet.entries.random()))
                    stonesGain += 750L
                }
                ChestType.RED_SET -> {
                    generatedEquips.add(EquipmentData.generateEquipment(rarity = EquipRarity.RED, forcedSet = EquipSet.entries.random(), level = 5))
                    stonesGain += 1800L
                }
                ChestType.PRISMATIC_EQUIP -> {
                    generatedEquips.add(EquipmentData.generateEquipment(rarity = EquipRarity.PRISMATIC, forcedSet = EquipSet.CELESTIAL_PRISM, level = 8))
                    stonesGain += 3500L
                }
                ChestType.PRISMATIC_WEAPON_SELECT -> {
                    generatedEquips.add(EquipmentData.generateEquipment(slot = EquipSlot.WEAPON, rarity = EquipRarity.PRISMATIC, forcedSet = EquipSet.CELESTIAL_PRISM, level = 12))
                    stonesGain += 5000L
                }
                ChestType.RESOURCE_SELECT -> {
                    scrapGain += 6000L
                    ceramiteGain += 1800L
                    starchGain += 2500L
                    crystalsGain += 240L
                }
            }
        }

        _state.update { cur ->
            val updatedChests = cur.chests.toMutableMap()
            val left = (avail - count).coerceAtLeast(0)
            if (left == 0) updatedChests.remove(type) else updatedChests[type] = left
            cur.copy(
                chests = updatedChests,
                equipments = cur.equipments + generatedEquips,
                starforgeStones = cur.starforgeStones + stonesGain,
                voidCrystals = cur.voidCrystals + crystalsGain,
                scrap = cur.scrap + scrapGain,
                ceramite = cur.ceramite + ceramiteGain,
                starch = cur.starch + starchGain
            )
        }
        _chestOpenResult.value = ChestOpenResult(
            chestType = type,
            countOpened = count,
            equipments = generatedEquips,
            stonesGained = stonesGain,
            crystalsGained = crystalsGain,
            scrapGained = scrapGain,
            ceramiteGained = ceramiteGain,
            starchGained = starchGain
        )
        persistAsync()
    }

    fun performEquipGachaPull(count: Int) {
        val st = _state.value
        val useEquipTickets = st.equipPullTickets >= count
        val cost = if (count == 10) 1600L else 180L
        if (!useEquipTickets && st.voidCrystals < cost) {
            showToast("装备抽卡券与虚空晶不足（需 $cost 晶）")
            if (st.activePopup == null) triggerResourceShortagePopup("军械圣殿抽卡晶石不足")
            return
        }
        var pity = st.equipGachaPity
        val pulled = mutableListOf<EquipmentItem>()
        for (i in 0 until count) {
            pity++
            val hit30Pity = pity >= 30
            val need10Purple = (count == 10 && i == 9 && pulled.none { it.rarity.ordinal >= EquipRarity.PURPLE.ordinal })
            val rarity = when {
                hit30Pity -> {
                    pity = 0
                    if (Random.nextFloat() < 0.22f) EquipRarity.PRISMATIC else EquipRarity.RED
                }
                need10Purple -> EquipRarity.PURPLE
                else -> {
                    val roll = Random.nextFloat() * 100f
                    when {
                        roll < 0.8f -> { pity = 0; EquipRarity.PRISMATIC }
                        roll < 3.5f -> { pity = 0; EquipRarity.RED }
                        roll < 10.0f -> EquipRarity.ORANGE
                        roll < 24.0f -> EquipRarity.PURPLE
                        roll < 44.0f -> EquipRarity.BLUE
                        roll < 72.0f -> EquipRarity.GREEN
                        else -> EquipRarity.WHITE
                    }
                }
            }
            pulled.add(EquipmentData.generateEquipment(rarity = rarity))
        }
        val best = pulled.maxByOrNull { it.rarity.ordinal * 10000 + EquipmentData.itemPowerScore(it) } ?: pulled.first()
        _state.update { cur ->
            cur.copy(
                equipPullTickets = if (useEquipTickets) cur.equipPullTickets - count else cur.equipPullTickets,
                voidCrystals = if (useEquipTickets) cur.voidCrystals else cur.voidCrystals - cost,
                equipGachaPity = pity,
                equipments = cur.equipments + pulled
            )
        }
        _equipGachaReveal.value = EquipGachaRevealState(pulled, best)
        persistAsync()
    }

    fun triggerLilithPack(kind: TemptationRewardKind) {
        val popup = when (kind) {
            TemptationRewardKind.PURPLE_SET_PACK -> buildFlashOffer(
                id = "lilith_purple_${System.currentTimeMillis()}",
                title = "极乐秘匣 · 首充紫装四件套",
                subtitle = "莉莉丝亲手为您准备的开荒史诗四件套，瞬间激活 4 件套装特效！",
                triggerReason = "军械圣殿·首充紫装套",
                heroId = "gore",
                shardsReward = 0,
                crystalsReward = 680,
                priceRmb = 6,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.PURPLE_SET_PACK,
                rebateLabel = "限时 1200% 返利",
                stonesReward = 1500L
            )
            TemptationRewardKind.ORANGE_SELECT_PACK -> buildFlashOffer(
                id = "lilith_orange_${System.currentTimeMillis()}",
                title = "秘境私藏 · 传说橙装四件套箱",
                subtitle = "高阶传说橙装四件齐发，解锁血刃狂屠暴击与吸血质变！",
                triggerReason = "军械圣殿·68元橙装自选",
                heroId = "lanbo",
                shardsReward = 0,
                crystalsReward = 1980,
                priceRmb = 68,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.ORANGE_SELECT_PACK,
                rebateLabel = "限时 900% 返利",
                stonesReward = 6000L
            )
            TemptationRewardKind.PRISMATIC_WEAPON_PACK -> buildFlashOffer(
                id = "lilith_prismatic_328_${System.currentTimeMillis()}",
                title = "苍穹至尊 · 炫彩神兵秘宝匣",
                subtitle = "25倍基础倍率【炫彩·苍穹至尊武器】+ 超凡红旗 + 2万星铸强化石！",
                triggerReason = "军械圣殿·328元炫彩武器箱",
                heroId = "valdor",
                shardsReward = 0,
                crystalsReward = 6480,
                priceRmb = 328,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.PRISMATIC_WEAPON_PACK,
                rebateLabel = "限时 800% 至臻返利",
                stonesReward = 20000L
            )
            TemptationRewardKind.WARP_PRIVILEGE_30 -> buildFlashOffer(
                id = "lilith_warp30_${System.currentTimeMillis()}",
                title = "曲速跃迁特权卡 · 跳过战斗一键连推",
                subtitle = "永久解锁【曲速秒过】与【一键连推5关】极速刷关！立得扫荡券 ×30 + 虚空晶 ×1,280！",
                triggerReason = "远征·曲速跃迁特权卡",
                heroId = "cassius",
                shardsReward = 0,
                crystalsReward = 1280,
                priceRmb = 30,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.WARP_PRIVILEGE_30,
                rebateLabel = "VIP4免费 / ¥30永久特权",
                stonesReward = 3000L
            )
            TemptationRewardKind.SWEEP_PACK_12 -> buildFlashOffer(
                id = "lilith_sweep12_${System.currentTimeMillis()}",
                title = "每日曲速扫荡补给包 · 刷图鉴神装必备",
                subtitle = "立得【曲速扫荡券 ×20 + 军团兵力 +180 + 虚空晶 ×680】，疯狂横扫八大星球！",
                triggerReason = "补给·¥12每日扫荡包",
                heroId = "gore",
                shardsReward = 0,
                crystalsReward = 680,
                priceRmb = 12,
                triggerType = TemptationTriggerType.RESOURCE_SHORTAGE,
                rewardKind = TemptationRewardKind.SWEEP_PACK_12,
                rebateLabel = "超高性价比 1000% 返利",
                stonesReward = 1500L
            )
            else -> buildFlashOffer(
                id = "lilith_forbidden_${System.currentTimeMillis()}",
                title = "禁忌炫彩装备特惠 · 莉莉丝的秘密恩赐",
                subtitle = "1件至臻炫彩神装 + 1件超凡红装 + 12,000 星铸强化石，只为您敞开！",
                triggerReason = "商敕补给·禁忌炫彩特惠",
                heroId = "cassius",
                shardsReward = 0,
                crystalsReward = 3280,
                priceRmb = 198,
                triggerType = TemptationTriggerType.ARMAMENT_PACK,
                rewardKind = TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL,
                rebateLabel = "限时 800% 返利",
                stonesReward = 12000L
            )
        }
        _state.update { it.copy(activePopup = popup) }
    }

    private fun triggerResourceShortagePopup(reason: String) {
        val popup = buildFlashOffer(
            id = "lilith_shortage_${System.currentTimeMillis() / 60000}",
            title = "极乐商会 · 急需补给与炫彩特惠",
            subtitle = "莉莉丝为您备妥海量星铸强化石、虚空晶与禁忌高阶装备！",
            triggerReason = reason,
            heroId = "tielong",
            shardsReward = 60,
            crystalsReward = 2480,
            priceRmb = 68,
            triggerType = TemptationTriggerType.RESOURCE_SHORTAGE,
            rewardKind = TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL,
            rebateLabel = "限时 800% 返利",
            stonesReward = 8000L
        )
        _state.update { it.copy(activePopup = popup) }
    }

    // --- Gene Smelter (5-Tier Smelting -> Warrant Essence -> Universal Shards) ---

    fun smeltAllExcessByRarity(rarity: HeroRarity) {
        val st = _state.value
        var totalShardsSmelted = 0
        val updatedHeroes = st.heroes.toMutableMap()

        HeroesData.allHeroes.filter { it.rarity == rarity }.forEach { t ->
            val inst = updatedHeroes[t.id] ?: return@forEach
            if (!inst.owned) return@forEach
            // Keep safety reserve for gold unless max star or explicitly smelting excess
            val keepMin = if (rarity == HeroRarity.GOLD && inst.star < 10) 10 else 0
            val smeltable = (inst.shards - keepMin).coerceAtLeast(0)
            if (smeltable > 0) {
                totalShardsSmelted += smeltable
                updatedHeroes[t.id] = inst.copy(shards = inst.shards - smeltable)
            }
        }

        if (totalShardsSmelted == 0) {
            showToast("当前没有可熔炼的多余${rarity.shortLabel}卡碎片")
            return
        }
        val essenceGain = (totalShardsSmelted.toLong() * rarity.smeltEssence * st.fleetBonuses.essenceYieldMult).toLong()
        _state.update { cur ->
            cur.copy(
                heroes = updatedHeroes,
                warrantEssence = cur.warrantEssence + essenceGain
            )
        }
        showToast("基因熔炼成功！分解 ${rarity.shortLabel}碎片 ×$totalShardsSmelted → 商敕精粹 +$essenceGain")
        persistAsync()
    }

    fun exchangeUniversalShard(targetRarity: HeroRarity, count: Int = 1) {
        val unitCost = targetRarity.universalCost ?: return
        val totalCost = unitCost.toLong() * count
        val st = _state.value
        if (st.warrantEssence < totalCost) {
            showToast("商敕精粹不足！需 $totalCost 精粹（当前 ${st.warrantEssence}）")
            return
        }
        _state.update { cur ->
            val updated = cur.universalShards.toMutableMap()
            updated[targetRarity] = (updated[targetRarity] ?: 0) + count
            cur.copy(
                warrantEssence = cur.warrantEssence - totalCost,
                universalShards = updated
            )
        }
        showToast("兑换成功！获得【${targetRarity.shortLabel}阶万能碎片】×$count")
        persistAsync()
    }

    // --- Planet Expedition Battle Outcome & Bestiary Kill Tracking ---

    fun onBattleFinished(victory: Boolean, killedEnemyIds: List<String>) {
        val st = _state.value
        val planet = PlanetsData.byId[st.selectedPlanetId] ?: PlanetsData.allPlanets.first()
        val pStage = st.currentPlanetStage

        // Always record enemy kills into Bestiary even on partial defeat!
        val updatedKills = st.enemyKills.toMutableMap()
        killedEnemyIds.forEach { eid ->
            updatedKills[eid] = (updatedKills[eid] ?: 0) + 1
        }

        if (victory) {
            val isBoss = pStage % 5 == 0
            val bossMult = if (isBoss) 2.2 else 1.0
            val stageTierMult = when {
                pStage >= 100 -> 4.0
                pStage >= 50 -> 2.4
                else -> 1.0
            }
            var rewardCrystals = ((140L + pStage * 22L) * bossMult).toLong()
            var rewardScrap = ((240L + pStage * 48L) * bossMult).toLong()
            var rewardCeramite = ((45L + pStage * 12L) * bossMult).toLong()
            var rewardFuel = ((35L + pStage * 8L) * bossMult).toLong()
            var rewardStarch = ((90L + pStage * 16L) * bossMult).toLong()
            var rewardEssence = (18L * bossMult * stageTierMult).toLong()
            var rewardTickets = if (isBoss) 2 else 0
            var rewardGenes = (35L * bossMult).toLong()
            var bonusForgeStones = 0L

            // Planet Specialty Drop Multipliers!
            when (planet.specialty) {
                PlanetDropSpecialty.FORGE_MATS -> {
                    rewardCeramite = (rewardCeramite * 1.8).toLong()
                    bonusForgeStones = (180L * stageTierMult).toLong()
                }
                PlanetDropSpecialty.STARCH_HP -> {
                    rewardScrap = (rewardScrap * 1.4).toLong()
                    rewardStarch = (rewardStarch * 2.2).toLong()
                }
                PlanetDropSpecialty.ESSENCE_TICKET -> {
                    rewardEssence = (rewardEssence * 2.0).toLong()
                    rewardTickets += 1
                }
                PlanetDropSpecialty.CRYSTAL_FUEL -> {
                    rewardCrystals = (rewardCrystals * 1.45).toLong()
                    rewardFuel = (rewardFuel * 2.0).toLong()
                }
                PlanetDropSpecialty.DOUBLE_SCRAP_CERAMITE -> {
                    rewardScrap *= 2
                    rewardCeramite *= 2
                }
                PlanetDropSpecialty.HERO_EXP_GENE -> {
                    rewardGenes *= 3
                }
                PlanetDropSpecialty.DOUBLE_ESSENCE_CHAOS -> {
                    rewardEssence *= 2
                    rewardCrystals = (rewardCrystals * 1.35).toLong()
                }
                PlanetDropSpecialty.ALL_RESOURCES_MAX -> {
                    rewardCrystals = (rewardCrystals * 1.75).toLong()
                    rewardScrap = (rewardScrap * 1.6).toLong()
                    rewardCeramite = (rewardCeramite * 1.6).toLong()
                    rewardEssence = (rewardEssence * 1.6).toLong()
                    rewardTickets += 1
                }
            }

            val dropHero = HeroesData.allHeroes.filter { it.rarity != HeroRarity.RED }.random()
            val dropShards = if (isBoss) 15 else 8
            val dropStones = ((110L + pStage * 24L) * bossMult * stageTierMult).toLong() + bonusForgeStones
            val dropGearRarity = when {
                isBoss && pStage >= 100 -> EquipRarity.RED
                isBoss && pStage >= 50 -> EquipRarity.ORANGE
                isBoss && pStage >= 10 -> EquipRarity.ORANGE
                isBoss -> EquipRarity.PURPLE
                pStage >= 50 && Random.nextFloat() < 0.35f -> EquipRarity.PURPLE
                Random.nextFloat() < 0.35f -> EquipRarity.BLUE
                else -> EquipRarity.GREEN
            }
            val droppedGear = EquipmentData.generateEquipment(rarity = dropGearRarity)

            _state.update { cur ->
                val updatedHeroes = cur.heroes.toMutableMap()
                val h = updatedHeroes[dropHero.id]
                if (h != null) updatedHeroes[dropHero.id] = h.copy(shards = h.shards + dropShards)
                val updatedPlanets = cur.planetStages.toMutableMap()
                updatedPlanets[planet.id] = pStage + 1
                cur.copy(
                    campaignStage = cur.campaignStage + 1,
                    planetStages = updatedPlanets,
                    enemyKills = updatedKills,
                    voidCrystals = cur.voidCrystals + rewardCrystals,
                    scrap = cur.scrap + rewardScrap,
                    ceramite = cur.ceramite + rewardCeramite,
                    fuel = cur.fuel + rewardFuel,
                    starch = cur.starch + rewardStarch,
                    warrantEssence = cur.warrantEssence + rewardEssence,
                    pullTickets = cur.pullTickets + rewardTickets,
                    geneSamples = cur.geneSamples + rewardGenes,
                    starforgeStones = cur.starforgeStones + dropStones,
                    equipments = cur.equipments + droppedGear,
                    heroes = updatedHeroes
                )
            }
            val milestoneHit = PlanetMilestoneTier.entries.find { it.stageRequired == pStage }
            val msHint = if (milestoneHit != null) " ✦解锁【${milestoneHit.headline}】宝箱可领！" else ""
            val bossTag = if (isBoss) "【首领BOSS讨伐成功】" else ""
            showToast("$bossTag${planet.name} 第${pStage}关告破！晶+$rewardCrystals / 强化石+$dropStones$msHint")
        } else {
            val targetHeroId = if (st.serverDay >= 8) "lanbo" else if (st.serverDay >= 6) "cassius" else "tielong"
            val targetName = HeroCatalog.heroById[targetHeroId]?.name ?: "星界重锤·铁龙"
            val popup = buildFlashOffer(
                id = "defeat_${planet.id}_${pStage}_${System.currentTimeMillis() / 60000}",
                title = "靡音密匣 · 绝境破局禁忌神装",
                subtitle = "【${planet.name} 第${pStage}关】遭遇强敌阻击！莉莉丝奉上【$targetName】与高阶神装",
                triggerReason = "推图战败卡关触发",
                heroId = targetHeroId,
                shardsReward = 260,
                crystalsReward = 3280,
                priceRmb = 198,
                triggerType = TemptationTriggerType.STAGE_DEFEAT,
                rewardKind = TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL,
                rebateLabel = "限时 800% 返利",
                stonesReward = 10000L
            )
            _state.update { cur ->
                cur.copy(
                    enemyKills = updatedKills,
                    activePopup = popup
                )
            }
            showToast("远征受挫（已计入图鉴击杀 ${killedEnemyIds.size} 只），莉莉丝现身奉上破局密匣！")
        }
        persistAsync()
    }

    fun claimPlanetMilestone(planetId: String, tier: PlanetMilestoneTier) {
        val st = _state.value
        val key = "$planetId:${tier.stageRequired}"
        if (key in st.claimedPlanetMilestones) return
        val cleared = ((st.planetStages[planetId] ?: 1) - 1).coerceAtLeast(0)
        if (cleared < tier.stageRequired) {
            showToast("需通关该星球第 ${tier.stageRequired} 关才可领取")
            return
        }
        _state.update { cur ->
            val updatedChests = cur.chests.toMutableMap()
            updatedChests[tier.chestReward] = (updatedChests[tier.chestReward] ?: 0) + tier.chestCount
            tier.extraChest?.let { extra ->
                updatedChests[extra] = (updatedChests[extra] ?: 0) + 1
            }
            val updatedUni = cur.universalShards.toMutableMap()
            if (tier.universalRarity != null && tier.universalCount > 0) {
                updatedUni[tier.universalRarity] = (updatedUni[tier.universalRarity] ?: 0) + tier.universalCount
            }
            cur.copy(
                claimedPlanetMilestones = cur.claimedPlanetMilestones + key,
                chests = updatedChests,
                universalShards = updatedUni,
                voidCrystals = cur.voidCrystals + tier.crystals,
                starforgeStones = cur.starforgeStones + tier.stones,
                recruitmentOrders = cur.recruitmentOrders + tier.recruitOrders
            )
        }
        showToast("✦ 领取【${tier.headline}】！宝箱已存入顶部【货仓】等待开启！")
        persistAsync()
    }

    // --- Turn 5: Warp Skip, 5-Stage Blitz & Sweep Engine ---

    private data class StageDropPackage(
        val crystals: Long,
        val scrap: Long,
        val ceramite: Long,
        val fuel: Long,
        val starch: Long,
        val essence: Long,
        val tickets: Int,
        val genes: Long,
        val stones: Long,
        val gear: EquipmentItem,
        val dropHeroId: String,
        val dropShards: Int,
        val killedEnemyIds: List<String>
    )

    private fun rollStageRewards(st: GameState, planet: PlanetConfig, pStage: Int): StageDropPackage {
        val isBoss = pStage % 5 == 0
        val bossMult = if (isBoss) 2.2 else 1.0
        val stageTierMult = when {
            pStage >= 100 -> 4.0
            pStage >= 50 -> 2.4
            else -> 1.0
        }
        val fleet = st.fleetBonuses
        var rewardCrystals = ((140L + pStage * 22L) * bossMult).toLong()
        var rewardScrap = ((240L + pStage * 48L) * bossMult).toLong()
        var rewardCeramite = ((45L + pStage * 12L) * bossMult).toLong()
        var rewardFuel = ((35L + pStage * 8L) * bossMult).toLong()
        var rewardStarch = ((90L + pStage * 16L) * bossMult).toLong()
        var rewardEssence = (18L * bossMult * stageTierMult * fleet.essenceYieldMult).toLong()
        var rewardTickets = if (isBoss) 2 else 0
        var rewardGenes = (35L * bossMult).toLong()
        var bonusForgeStones = 0L

        when (planet.specialty) {
            PlanetDropSpecialty.FORGE_MATS -> {
                rewardCeramite = (rewardCeramite * 1.8).toLong()
                bonusForgeStones = (180L * stageTierMult).toLong()
            }
            PlanetDropSpecialty.STARCH_HP -> {
                rewardScrap = (rewardScrap * 1.4).toLong()
                rewardStarch = (rewardStarch * 2.2).toLong()
            }
            PlanetDropSpecialty.ESSENCE_TICKET -> {
                rewardEssence = (rewardEssence * 2.0).toLong()
                rewardTickets += 1
            }
            PlanetDropSpecialty.CRYSTAL_FUEL -> {
                rewardCrystals = (rewardCrystals * 1.45).toLong()
                rewardFuel = (rewardFuel * 2.0).toLong()
            }
            PlanetDropSpecialty.DOUBLE_SCRAP_CERAMITE -> {
                rewardScrap *= 2
                rewardCeramite *= 2
            }
            PlanetDropSpecialty.HERO_EXP_GENE -> rewardGenes *= 3
            PlanetDropSpecialty.DOUBLE_ESSENCE_CHAOS -> {
                rewardEssence *= 2
                rewardCrystals = (rewardCrystals * 1.35).toLong()
            }
            PlanetDropSpecialty.ALL_RESOURCES_MAX -> {
                rewardCrystals = (rewardCrystals * 1.75).toLong()
                rewardScrap = (rewardScrap * 1.6).toLong()
                rewardCeramite = (rewardCeramite * 1.6).toLong()
                rewardEssence = (rewardEssence * 1.6).toLong()
                rewardTickets += 1
            }
        }

        val dropHero = HeroesData.allHeroes.filter { it.rarity != HeroRarity.RED }.random()
        val dropShards = if (isBoss) 15 else 8
        val dropStones = (((110L + pStage * 24L) * bossMult * stageTierMult).toLong() + bonusForgeStones) * fleet.stoneDropMult
        val dropGearRarity = when {
            isBoss && pStage >= 100 -> EquipRarity.RED
            isBoss && pStage >= 50 -> EquipRarity.ORANGE
            isBoss && pStage >= 10 -> EquipRarity.ORANGE
            isBoss -> EquipRarity.PURPLE
            pStage >= 50 && Random.nextFloat() < 0.35f -> EquipRarity.PURPLE
            Random.nextFloat() < 0.35f -> EquipRarity.BLUE
            else -> EquipRarity.GREEN
        }
        val droppedGear = EquipmentData.generateEquipment(rarity = dropGearRarity)
        val waveIds = PlanetsData.generateWaveForStage(planet, pStage).map { it.id }

        return StageDropPackage(
            crystals = rewardCrystals,
            scrap = rewardScrap,
            ceramite = rewardCeramite,
            fuel = rewardFuel,
            starch = rewardStarch,
            essence = rewardEssence,
            tickets = rewardTickets,
            genes = rewardGenes,
            stones = dropStones.toLong(),
            gear = droppedGear,
            dropHeroId = dropHero.id,
            dropShards = dropShards,
            killedEnemyIds = waveIds
        )
    }

    fun warpInstantClear() {
        val st = _state.value
        if (!st.hasWarpPrivilege) {
            triggerLilithPack(TemptationRewardKind.WARP_PRIVILEGE_30)
            return
        }
        val planet = PlanetsData.byId[st.selectedPlanetId] ?: PlanetsData.allPlanets.first()
        val pStage = st.currentPlanetStage
        val recPower = PlanetsData.recommendedPowerForStage(planet, pStage)
        val myPower = computeSquadPower(st)
        if (myPower < (recPower * 0.95).toInt()) {
            showToast("战力不足以曲速碾压！需 ≥ ${(recPower * 0.95).toInt()}（当前 $myPower），请手动迎战或强化装备")
            return
        }
        val mpCost = if (pStage % 5 == 0) 20 else 10
        if (st.manpower < mpCost) {
            _showManpowerRecruit.value = true
            showToast("兵力不足（需 $mpCost 兵力），已打开【星区征兵署】！")
            return
        }
        val pkg = rollStageRewards(st, planet, pStage)
        _state.update { cur ->
            val updatedKills = cur.enemyKills.toMutableMap()
            pkg.killedEnemyIds.forEach { eid -> updatedKills[eid] = (updatedKills[eid] ?: 0) + 1 }
            val updatedHeroes = cur.heroes.toMutableMap()
            updatedHeroes[pkg.dropHeroId]?.let { h -> updatedHeroes[pkg.dropHeroId] = h.copy(shards = h.shards + pkg.dropShards) }
            val updatedPlanets = cur.planetStages.toMutableMap()
            updatedPlanets[planet.id] = pStage + 1
            cur.copy(
                manpower = (cur.manpower - mpCost).coerceAtLeast(0),
                campaignStage = cur.campaignStage + 1,
                planetStages = updatedPlanets,
                enemyKills = updatedKills,
                voidCrystals = cur.voidCrystals + pkg.crystals,
                scrap = cur.scrap + pkg.scrap,
                ceramite = cur.ceramite + pkg.ceramite,
                fuel = cur.fuel + pkg.fuel,
                starch = cur.starch + pkg.starch,
                warrantEssence = cur.warrantEssence + pkg.essence,
                pullTickets = cur.pullTickets + pkg.tickets,
                geneSamples = cur.geneSamples + pkg.genes,
                starforgeStones = cur.starforgeStones + pkg.stones,
                equipments = cur.equipments + pkg.gear,
                heroes = updatedHeroes
            )
        }
        val msHit = PlanetMilestoneTier.entries.find { it.stageRequired == pStage }
        val msHint = if (msHit != null) " ✦解锁【${msHit.headline}】里程碑！" else ""
        showToast("⚡ 曲速秒过【${planet.name} 第${pStage}关】！晶+${pkg.crystals} / 石+${pkg.stones}$msHint")
        persistAsync()
    }

    fun warpPush5Stages() {
        val st0 = _state.value
        if (!st0.hasWarpPrivilege) {
            triggerLilithPack(TemptationRewardKind.WARP_PRIVILEGE_30)
            return
        }
        if (_warpBlitzBanner.value.active) return

        viewModelScope.launch {
            var cleared = 0
            var stopReason: String? = null
            var totalCrystals = 0L
            var totalStones = 0L

            for (step in 1..5) {
                val cur = _state.value
                val planet = PlanetsData.byId[cur.selectedPlanetId] ?: PlanetsData.allPlanets.first()
                val pStage = cur.currentPlanetStage
                val recPower = PlanetsData.recommendedPowerForStage(planet, pStage)
                val myPower = computeSquadPower(cur)
                if (myPower < (recPower * 0.95).toInt()) {
                    stopReason = "第${pStage}关战力不足(需${(recPower * 0.95).toInt()})"
                    break
                }
                val mpCost = if (pStage % 5 == 0) 20 else 10
                if (cur.manpower < mpCost) {
                    stopReason = "兵力耗尽（需 $mpCost 兵力）"
                    break
                }

                _warpBlitzBanner.value = WarpBlitzBanner(
                    active = true,
                    currentStage = pStage,
                    stagesCleared = cleared,
                    stopReason = null
                )
                delay(250L)

                val pkg = rollStageRewards(cur, planet, pStage)
                totalCrystals += pkg.crystals
                totalStones += pkg.stones
                cleared++

                _state.update { s ->
                    val updatedKills = s.enemyKills.toMutableMap()
                    pkg.killedEnemyIds.forEach { eid -> updatedKills[eid] = (updatedKills[eid] ?: 0) + 1 }
                    val updatedHeroes = s.heroes.toMutableMap()
                    updatedHeroes[pkg.dropHeroId]?.let { h -> updatedHeroes[pkg.dropHeroId] = h.copy(shards = h.shards + pkg.dropShards) }
                    val updatedPlanets = s.planetStages.toMutableMap()
                    updatedPlanets[planet.id] = pStage + 1
                    s.copy(
                        manpower = (s.manpower - mpCost).coerceAtLeast(0),
                        campaignStage = s.campaignStage + 1,
                        planetStages = updatedPlanets,
                        enemyKills = updatedKills,
                        voidCrystals = s.voidCrystals + pkg.crystals,
                        scrap = s.scrap + pkg.scrap,
                        ceramite = s.ceramite + pkg.ceramite,
                        fuel = s.fuel + pkg.fuel,
                        starch = s.starch + pkg.starch,
                        warrantEssence = s.warrantEssence + pkg.essence,
                        pullTickets = s.pullTickets + pkg.tickets,
                        geneSamples = s.geneSamples + pkg.genes,
                        starforgeStones = s.starforgeStones + pkg.stones,
                        equipments = s.equipments + pkg.gear,
                        heroes = updatedHeroes
                    )
                }

                if (pStage in listOf(50, 100, 150, 200)) {
                    stopReason = "抵达第${pStage}关里程碑大奖！"
                    break
                }
            }

            _warpBlitzBanner.value = WarpBlitzBanner(
                active = false,
                currentStage = _state.value.currentPlanetStage,
                stagesCleared = cleared,
                stopReason = stopReason
            )
            if (cleared == 0) {
                showToast("连推中止：${stopReason ?: "条件不足"}")
                if (stopReason?.contains("兵力") == true) _showManpowerRecruit.value = true
            } else {
                val note = if (stopReason != null) "（$stopReason）" else ""
                showToast("⚡ 一键曲速连推 $cleared 关完成！共获虚空晶 +$totalCrystals · 强化石 +$totalStones$note")
                persistAsync()
            }
        }
    }

    fun sweepCurrentPlanet(times: Int) {
        val st = _state.value
        val planet = PlanetsData.byId[st.selectedPlanetId] ?: PlanetsData.allPlanets.first()
        val sweptStage = st.currentPlanetStage - 1
        if (sweptStage < 1) {
            showToast("请先通关【${planet.name}】第 1 关后即可解锁曲速扫荡！")
            return
        }
        if (st.sweepTickets < times) {
            showToast("曲速扫荡券不足（需 $times 张，当前 ${st.sweepTickets} 张）！")
            triggerLilithPack(TemptationRewardKind.SWEEP_PACK_12)
            return
        }
        val mpCost = times * 5
        if (st.manpower < mpCost) {
            _showManpowerRecruit.value = true
            showToast("兵力不足（扫荡 ×$times 需 $mpCost 兵力），已打开【星区征兵署】！")
            return
        }

        var totalScrap = 0L
        var totalCeramite = 0L
        var totalFuel = 0L
        var totalStarch = 0L
        var totalCrystals = 0L
        var totalEssence = 0L
        var totalStones = 0L
        var totalGenes = 0L
        var totalKills = 0
        val killedAll = mutableListOf<String>()
        val equips = mutableListOf<EquipmentItem>()

        repeat(times) {
            val pkg = rollStageRewards(st, planet, sweptStage)
            totalScrap += pkg.scrap
            totalCeramite += pkg.ceramite
            totalFuel += pkg.fuel
            totalStarch += pkg.starch
            totalCrystals += (pkg.crystals * 0.45).toLong().coerceAtLeast(25L)
            totalEssence += pkg.essence
            totalStones += pkg.stones
            totalGenes += pkg.genes
            killedAll.addAll(pkg.killedEnemyIds)
            totalKills += pkg.killedEnemyIds.size
            if (Random.nextFloat() < 0.65f) {
                equips.add(pkg.gear)
            }
        }

        _state.update { cur ->
            val updatedKills = cur.enemyKills.toMutableMap()
            killedAll.forEach { eid -> updatedKills[eid] = (updatedKills[eid] ?: 0) + 1 }
            cur.copy(
                sweepTickets = (cur.sweepTickets - times).coerceAtLeast(0),
                manpower = (cur.manpower - mpCost).coerceAtLeast(0),
                enemyKills = updatedKills,
                scrap = cur.scrap + totalScrap,
                ceramite = cur.ceramite + totalCeramite,
                fuel = cur.fuel + totalFuel,
                starch = cur.starch + totalStarch,
                voidCrystals = cur.voidCrystals + totalCrystals,
                warrantEssence = cur.warrantEssence + totalEssence,
                starforgeStones = cur.starforgeStones + totalStones,
                geneSamples = cur.geneSamples + totalGenes,
                equipments = cur.equipments + equips
            )
        }
        _sweepResult.value = SweepResult(
            planetName = planet.name,
            sweptStage = sweptStage,
            times = times,
            scrapGained = totalScrap,
            ceramiteGained = totalCeramite,
            fuelGained = totalFuel,
            starchGained = totalStarch,
            crystalsGained = totalCrystals,
            essenceGained = totalEssence,
            stonesGained = totalStones,
            geneSamplesGained = totalGenes,
            totalEnemyKills = totalKills,
            droppedEquipments = equips
        )
        persistAsync()
    }

    fun exchangeSweepTicketsWithCrystals() {
        val st = _state.value
        if (st.dailyCrystalSweepBought >= 3) {
            showToast("今日虚空晶兑换扫荡券已达上限（3/3）")
            return
        }
        if (st.voidCrystals < 300L) {
            showToast("虚空晶不足（需要 300 虚空晶）")
            return
        }
        _state.update { cur ->
            cur.copy(
                voidCrystals = cur.voidCrystals - 300L,
                sweepTickets = cur.sweepTickets + 5,
                dailyCrystalSweepBought = cur.dailyCrystalSweepBought + 1
            )
        }
        showToast("兑换成功！获得【曲速扫荡券】×5（现有 ${_state.value.sweepTickets} 张）")
        persistAsync()
    }

    // --- Turn 5: Royal Starport Ship Dock (6 Warships + 4 Stacking Skins) ---

    fun equipShip(shipId: String) {
        val st = _state.value
        if (shipId !in st.ownedShipIds) return
        val spec = ShipsData.shipsById[shipId] ?: return
        _state.update { cur ->
            val next = cur.copy(activeShipId = shipId)
            next.copy(fleetDurability = next.maxFleetDurability)
        }
        showToast("⚓ 旗舰切换为【${spec.name}】！${spec.shipClass.beamCount}道牵引钩与专属特性生效！")
        persistAsync()
    }

    fun unlockShipFreeOrResource(shipId: String) {
        val st = _state.value
        if (shipId in st.ownedShipIds) {
            equipShip(shipId)
            return
        }
        val spec = ShipsData.shipsById[shipId] ?: return
        val playerSectorScore = st.sectorNodes.filter { it.captured }.sumOf { it.score }
        if (spec.requiresSectorScore != null && playerSectorScore < spec.requiresSectorScore) {
            showToast("需星域商盟积分 ≥ ${spec.requiresSectorScore}（当前 $playerSectorScore）")
            return
        }
        if (spec.requiresSector2 && st.unlockedSectorMax < 2) {
            showToast("需先攻占并解锁【第2星区】！")
            return
        }
        if (spec.requiresTotalSpendRmb != null && st.totalSimulatedSpendRmb < spec.requiresTotalSpendRmb) {
            showToast("需累计充值 ≥ ¥${spec.requiresTotalSpendRmb}（当前 ¥${st.totalSimulatedSpendRmb}），或可直接模拟购买")
            return
        }
        val scrapNeed = spec.scrapCost ?: 0L
        val crystalNeed = spec.crystalCost ?: 0L
        if (st.scrap < scrapNeed || st.voidCrystals < crystalNeed) {
            showToast("资源不足：需 ${scrapNeed}废铁 / ${crystalNeed}虚空晶")
            return
        }
        _state.update { cur ->
            val next = cur.copy(
                scrap = cur.scrap - scrapNeed,
                voidCrystals = cur.voidCrystals - crystalNeed,
                ownedShipIds = cur.ownedShipIds + shipId,
                activeShipId = shipId
            )
            next.copy(fleetDurability = next.maxFleetDurability)
        }
        showToast("⚓ 成功建造并换装【${spec.name}】！舰桥外观与全舰战力飞跃！")
        persistAsync()
    }

    fun buyShipSandboxRmb(shipId: String) {
        val spec = ShipsData.shipsById[shipId] ?: return
        val price = spec.priceRmb ?: return
        _showShipDock.value = false
        val popup = buildFlashOffer(
            id = "lilith_ship_${shipId}_${System.currentTimeMillis()}",
            title = "皇家船坞直购 · ${spec.name}",
            subtitle = "即刻列装【${spec.shipClass.label}】${spec.perkSummary}！附赠虚空晶与强化石！",
            triggerReason = "皇家船坞·战舰直购",
            heroId = if (shipId == "celestial_glory") "valdor" else "cassius",
            shardsReward = 0,
            crystalsReward = price * 20,
            priceRmb = price,
            triggerType = TemptationTriggerType.ARMAMENT_PACK,
            rewardKind = TemptationRewardKind.SHIP_PURCHASE,
            rebateLabel = "旗舰列装 1000% 返利",
            stonesReward = price * 60L,
            targetShipOrSkinId = shipId
        )
        _state.update { it.copy(activePopup = popup) }
    }

    fun equipSkin(skinId: String?) {
        val st = _state.value
        if (skinId != null && skinId !in st.ownedSkinIds) return
        _state.update {
            it.copy(
                activeSkinId = skinId,
                shipDisplayPreferSkin = skinId != null
            )
        }
        val name = skinId?.let { ShipsData.skinsById[it]?.name } ?: "舰体原色涂装"
        showToast("✦ 旗舰外装已切换为【$name】（所有已拥有船皮属性均永久叠加生效！）")
        persistAsync()
    }

    fun setShipDisplayPreferSkin(preferSkin: Boolean) {
        _state.update { it.copy(shipDisplayPreferSkin = preferSkin) }
        val modeLabel = if (preferSkin) "涂装形态" else "原舰形态"
        showToast("⚓ 主界面旗舰已切换为【$modeLabel】")
        persistAsync()
    }

    fun setShipPhotoScale(scale: Float) {
        val clamped = scale.coerceIn(0.70f, 1.20f)
        _state.update { it.copy(shipPhotoScale = clamped) }
        persistAsync()
    }

    fun setShipBlackBlendEnabled(enabled: Boolean) {
        _state.update { it.copy(shipBlackBlendEnabled = enabled) }
        showToast(if (enabled) "✓ 已开启纯黑底融图（星空透视融合）" else "已切换为常规舰照展示模式")
        persistAsync()
    }

    fun buySkinSandboxRmb(skinId: String) {
        val skin = ShipsData.skinsById[skinId] ?: return
        if (skinId == "golden_aquila" && !_state.value.firstChargeBought) {
            _showShipDock.value = false
            buyFirstChargeSandbox()
            return
        }
        _showShipDock.value = false
        val popup = buildFlashOffer(
            id = "lilith_skin_${skinId}_${System.currentTimeMillis()}",
            title = "旗舰传奇涂装 · ${skin.name}",
            subtitle = "拥有即永久全局叠加生效：${skin.perkSummary}！附赠虚空晶与星铸强化石！",
            triggerReason = "皇家船坞·涂装契约",
            heroId = if (skin.isPrismatic) "lanbo" else "tielong",
            shardsReward = 0,
            crystalsReward = skin.priceRmb * 18,
            priceRmb = skin.priceRmb,
            triggerType = TemptationTriggerType.ARMAMENT_PACK,
            rewardKind = TemptationRewardKind.SKIN_PURCHASE,
            rebateLabel = "永久全局叠加 900% 返利",
            stonesReward = skin.priceRmb * 50L,
            targetShipOrSkinId = skinId
        )
        _state.update { it.copy(activePopup = popup) }
    }

    // --- Bestiary 4-Tier Achievements ---

    fun claimBestiarySeal(enemyId: String, tier: BestiarySealTier) {
        val st = _state.value
        val key = "$enemyId:${tier.killsRequired}"
        if (key in st.claimedBestiaryRewards) return
        val kills = st.enemyKills[enemyId] ?: 0
        if (kills < tier.killsRequired) return

        _state.update { cur ->
            cur.copy(
                claimedBestiaryRewards = cur.claimedBestiaryRewards + key,
                voidCrystals = cur.voidCrystals + tier.crystalReward
            )
        }
        val enemyName = EnemiesData.byId[enemyId]?.name ?: enemyId
        showToast("领取【$enemyName·${tier.label}】：虚空晶 +${tier.crystalReward}，${tier.statBonusDesc}！")
        persistAsync()
    }

    fun claimAllBestiarySeals() {
        val st = _state.value
        var totalCrystals = 0L
        val newlyClaimed = mutableSetOf<String>()

        EnemiesData.allEnemies.forEach { enemy ->
            val kills = st.enemyKills[enemy.id] ?: 0
            BestiarySealTier.entries.forEach { tier ->
                val key = "${enemy.id}:${tier.killsRequired}"
                if (kills >= tier.killsRequired && key !in st.claimedBestiaryRewards) {
                    newlyClaimed.add(key)
                    totalCrystals += tier.crystalReward
                }
            }
        }
        if (newlyClaimed.isEmpty()) {
            showToast("暂无可领取的新肃清图鉴成就")
            return
        }
        _state.update { cur ->
            cur.copy(
                claimedBestiaryRewards = cur.claimedBestiaryRewards + newlyClaimed,
                voidCrystals = cur.voidCrystals + totalCrystals
            )
        }
        showToast("一键领取 ${newlyClaimed.size} 枚肃清圣印！虚空晶 +$totalCrystals，永久全局属性已叠加！")
        persistAsync()
    }

    // --- Star Sector SLG ---

    fun selectStarSector(sectorId: Int) {
        val st = _state.value
        if (sectorId > st.unlockedSectorMax) {
            val prevMeta = SectorMapData.sectors.find { it.id == sectorId - 1 }
            showToast("第${sectorId}星区尚未解锁！请先完全占领【${prevMeta?.name ?: "前置星区"}】全部据点！")
            return
        }
        _state.update { it.copy(selectedSector = sectorId.coerceIn(1, 3)) }
        persistAsync()
    }

    fun claimAllianceAid() {
        val st = _state.value
        if (st.allianceAidClaimed) {
            showToast("今日已领取【苍穹东境商盟】互助补给")
            return
        }
        _state.update { cur ->
            cur.copy(
                allianceAidClaimed = true,
                scrap = cur.scrap + 650,
                ceramite = cur.ceramite + 180,
                fuel = cur.fuel + 120,
                starch = cur.starch + 400,
                manpower = cur.manpower + 25,
                fleetDurability = (cur.fleetDurability + 300).coerceAtMost(cur.maxFleetDurability)
            )
        }
        showToast("商盟互助生效！兵力+25 / 废铁+650 / 淀粉+400 / 耐久+300")
        persistAsync()
    }

    fun claimAllianceLootChest() {
        val st = _state.value
        if (st.allianceLootCount <= 0) {
            showToast("暂无待开启的盟友共享战利品箱")
            return
        }
        val crystals = Random.nextLong(90, 220)
        val scrap = Random.nextLong(220, 480)
        val stones = Random.nextLong(120, 260)
        _state.update { cur ->
            cur.copy(
                allianceLootCount = cur.allianceLootCount - 1,
                voidCrystals = cur.voidCrystals + crystals,
                scrap = cur.scrap + scrap,
                starforgeStones = cur.starforgeStones + stones
            )
        }
        showToast("开启商盟共享箱：虚空晶 +$crystals，强化石 +$stones，废铁 +$scrap！")
        persistAsync()
    }

    fun attackSectorNode(nodeId: String, isBlitz: Boolean) {
        val st = _state.value
        val node = st.sectorNodes.find { it.id == nodeId } ?: return
        if (node.captured) {
            showToast("【${node.name}】已由我盟实控！")
            return
        }
        val isAdjacentCaptured = node.connectedIds.any { connId ->
            st.sectorNodes.find { it.id == connId }?.captured == true
        }
        if (!isAdjacentCaptured) {
            showToast("星路未接通！需先占领相邻据点才能跃迁进攻")
            return
        }
        val mpCost = 15
        if (st.manpower < mpCost) {
            _showManpowerRecruit.value = true
            showToast("兵力不足！星域出征需 $mpCost 兵力（当前 ${st.manpower}），已打开【星区征兵署】！")
            return
        }
        val fuelCost = if (isBlitz) 10L else 20L
        if (st.fuel < fuelCost) {
            showToast("普罗米燃料不足（需 $fuelCost 燃料）")
            return
        }
        val durCost = if (isBlitz) 80 else 150
        if (st.fleetDurability < 200) {
            showToast("舰队耐久过低（<200），请先整备维修！")
            return
        }

        val squadPower = computeSquadPower(st).coerceAtLeast(1500)
        val debuffMult = if (st.isFleetDebuffed) 0.75 else 1.0
        val primeMult = if (st.primeTimeSiegeActive) 1.25 else 1.0
        val blitzMult = if (isBlitz && node.currentGarrison <= 200) 3.0 else 1.0
        val shipSiegeMult = 1.0 + st.fleetBonuses.slgSiegeBonusPct / 100.0
        val damage = ((130 + squadPower / 95.0) * debuffMult * primeMult * blitzMult * shipSiegeMult).roundToInt()

        val remaining = (node.currentGarrison - damage).coerceAtLeast(0)
        val nowCaptured = remaining == 0
        val now = System.currentTimeMillis()
        var newlyUnlockedSector: Int? = null

        _state.update { cur ->
            val updatedNodes = cur.sectorNodes.map { n ->
                if (n.id == nodeId) {
                    if (nowCaptured) {
                        n.copy(
                            owner = SlgFaction.PLAYER_ALLIANCE,
                            currentGarrison = (n.maxGarrison * 0.72f).roundToInt().coerceAtLeast(300),
                            lastAttackedMs = now
                        )
                    } else {
                        n.copy(currentGarrison = remaining, lastAttackedMs = now)
                    }
                } else n
            }

            var nextUnlocked = cur.unlockedSectorMax
            if (nowCaptured && node.sectorId == nextUnlocked && nextUnlocked < 3) {
                val allOwned = updatedNodes.filter { it.sectorId == node.sectorId }.all { it.captured }
                if (allOwned) {
                    nextUnlocked = (nextUnlocked + 1).coerceAtMost(3)
                    newlyUnlockedSector = nextUnlocked
                }
            }

            val logMsg = if (nowCaptured) {
                "【我盟捷报】苍穹东境商盟攻克【${node.name}】（原属${node.owner.shortName}），积分+${node.score}！"
            } else {
                "【前线战报】我盟舰队重创【${node.name}】守军 -$damage（剩余 $remaining）"
            }
            val newLogs = (listOf(SectorBattleLog("atk_$now", logMsg, false, now)) + cur.sectorLogs).take(12)

            val bonusCrystals = if (nowCaptured) (node.score * 3L) else 30L
            val bonusLoot = if (nowCaptured) 1 else 0
            cur.copy(
                manpower = (cur.manpower - mpCost).coerceAtLeast(0),
                fuel = cur.fuel - fuelCost,
                fleetDurability = (cur.fleetDurability - durCost).coerceAtLeast(0),
                sectorNodes = updatedNodes,
                unlockedSectorMax = nextUnlocked,
                sectorLogs = newLogs,
                voidCrystals = cur.voidCrystals + bonusCrystals,
                allianceLootCount = cur.allianceLootCount + bonusLoot
            )
        }
        if (newlyUnlockedSector != null) {
            showToast("★ 全境解放！第 $newlyUnlockedSector 星区【高阶星域战场】已正式解锁！")
        } else if (nowCaptured) {
            showToast("⚡ 攻克【${node.name}】！积分 +${node.score}，获虚空晶 +${node.score * 3}！")
        } else if (remaining <= 200) {
            showToast("重创守军 -$damage（剩余 $remaining），触发【全盟闪击 3x伤害】窗口！")
        } else {
            showToast("舰队齐射造成 -$damage 守军损毁")
        }
        persistAsync()
    }

    fun reinforceFriendlyNode(nodeId: String) {
        val st = _state.value
        val node = st.sectorNodes.find { it.id == nodeId } ?: return
        if (!node.captured) {
            showToast("仅可对我盟已占领的据点增援驻防")
            return
        }
        if (node.currentGarrison >= node.maxGarrison) {
            showToast("【${node.name}】防线守军已满编！")
            return
        }
        if (st.manpower < 15) {
            _showManpowerRecruit.value = true
            showToast("兵力不足！增援驻防需 15 兵力，已打开【星区征兵署】！")
            return
        }
        val now = System.currentTimeMillis()
        _state.update { cur ->
            val updatedNodes = cur.sectorNodes.map { n ->
                if (n.id == nodeId) n.copy(currentGarrison = (n.currentGarrison + 400).coerceAtMost(n.maxGarrison)) else n
            }
            val log = SectorBattleLog("reinf_$now", "【后方增援】我盟向【${node.name}】空投援军，守军耐久 +400", false, now)
            cur.copy(
                manpower = (cur.manpower - 15).coerceAtLeast(0),
                sectorNodes = updatedNodes,
                sectorLogs = (listOf(log) + cur.sectorLogs).take(12)
            )
        }
        showToast("增援成功！【${node.name}】守军耐久 +400")
        persistAsync()
    }

    fun crystalRepairFriendlyNode(nodeId: String) {
        val st = _state.value
        val node = st.sectorNodes.find { it.id == nodeId } ?: return
        if (!node.captured) return
        if (node.currentGarrison >= node.maxGarrison) {
            showToast("【${node.name}】防线耐久已满")
            return
        }
        if (st.voidCrystals < 80L) {
            showToast("虚空晶不足（紧急抢修需 80 虚空晶）")
            return
        }
        val now = System.currentTimeMillis()
        _state.update { cur ->
            val updatedNodes = cur.sectorNodes.map { n ->
                if (n.id == nodeId) n.copy(currentGarrison = n.maxGarrison) else n
            }
            val log = SectorBattleLog("rep_$now", "【虚空晶急修】机魂瞬间修复【${node.name}】至满额防线！", false, now)
            cur.copy(
                voidCrystals = cur.voidCrystals - 80L,
                sectorNodes = updatedNodes,
                sectorLogs = (listOf(log) + cur.sectorLogs).take(12)
            )
        }
        showToast("急修完成！【${node.name}】防线耐久已回满！")
        persistAsync()
    }

    fun simulateSectorWarRound(rounds: Int = 1, silent: Boolean = false) {
        val now = System.currentTimeMillis()
        var playerHitSummary: String? = null
        var lastBattleSummary: String? = null

        _state.update { cur ->
            val nodes = cur.sectorNodes.toMutableList()
            val newLogs = mutableListOf<SectorBattleLog>()

            repeat(rounds) { rIdx ->
                val activeNodes = nodes.filter { it.sectorId <= cur.unlockedSectorMax }
                val nodeById = activeNodes.associateBy { it.id }

                // Collect valid adjacent frontline skirmishes initiated by AI factions
                val skirmishes = mutableListOf<Pair<Int, Int>>()
                activeNodes.forEach { attacker ->
                    if (attacker.owner.isPlayer) return@forEach
                    attacker.connectedIds.forEach { targetId ->
                        val target = nodeById[targetId] ?: return@forEach
                        if (target.owner != attacker.owner) {
                            // Protect the player's last remaining foothold in a sector from complete wipeout
                            val playerCountInSector = activeNodes.count { it.sectorId == target.sectorId && it.captured }
                            if (target.captured && playerCountInSector <= 1) return@forEach
                            val atkIdx = nodes.indexOfFirst { it.id == attacker.id }
                            val tgtIdx = nodes.indexOfFirst { it.id == target.id }
                            if (atkIdx >= 0 && tgtIdx >= 0) skirmishes.add(atkIdx to tgtIdx)
                        }
                    }
                }

                if (skirmishes.isNotEmpty()) {
                    val chosenCount = minOf(2, skirmishes.size)
                    skirmishes.shuffled().take(chosenCount).forEachIndexed { sIdx, (atkIdx, tgtIdx) ->
                        val attacker = nodes[atkIdx]
                        val target = nodes[tgtIdx]
                        if (attacker.owner == target.owner) return@forEachIndexed
                        val dmg = Random.nextInt(150, 340) + attacker.level * 12
                        val rem = (target.currentGarrison - dmg).coerceAtLeast(0)
                        val flipped = rem == 0
                        val ts = now + rIdx * 10L + sIdx
                        val isAlert = target.captured

                        if (flipped) {
                            nodes[tgtIdx] = target.copy(
                                owner = attacker.owner,
                                currentGarrison = (target.maxGarrison * 0.58f).roundToInt().coerceAtLeast(260),
                                lastAttackedMs = ts
                            )
                            val msg = if (isAlert) {
                                "⚠ 急报！【${attacker.owner.displayName}】攻陷了我盟【${target.name}】！"
                            } else {
                                "【易主】${attacker.owner.shortName} 攻占了 ${target.owner.shortName} 的【${target.name}】！"
                            }
                            newLogs.add(SectorBattleLog("war_${ts}", msg, isAlert, ts))
                            if (isAlert) playerHitSummary = msg
                            lastBattleSummary = msg
                        } else {
                            nodes[tgtIdx] = target.copy(
                                currentGarrison = rem,
                                lastAttackedMs = ts
                            )
                            val msg = if (isAlert) {
                                "⚠ 警报！【${attacker.owner.displayName}】正在强攻我盟【${target.name}】（防线余 $rem）！"
                            } else {
                                "【混战】${attacker.owner.shortName} 突袭 ${target.owner.shortName}【${target.name}】(-$dmg，余$rem)"
                            }
                            newLogs.add(SectorBattleLog("war_${ts}", msg, isAlert, ts))
                            if (isAlert) playerHitSummary = msg
                            lastBattleSummary = msg
                        }
                    }
                }
            }

            cur.copy(
                sectorNodes = nodes,
                sectorLogs = (newLogs.reversed() + cur.sectorLogs).take(12),
                nowMs = now
            )
        }

        if (!silent) {
            showToast(playerHitSummary ?: lastBattleSummary ?: "星域各方舰队已完成一轮边境推演！")
            persistAsync()
        }
    }

    fun repairFleetDurability() {
        val st = _state.value
        val maxDur = st.maxFleetDurability
        if (st.fleetDurability >= maxDur) {
            showToast("旗舰与护航舰队耐久已满！")
            return
        }
        if (st.scrap < 180L) {
            showToast("舰体整备需要 180 废铁")
            return
        }
        _state.update { cur ->
            cur.copy(
                scrap = cur.scrap - 180L,
                fleetDurability = (cur.fleetDurability + 650).coerceAtMost(cur.maxFleetDurability)
            )
        }
        showToast("舰队紧急修缮完成！耐久度大幅恢复")
        persistAsync()
    }

    // --- Imperial Supply: 5-Tier Gacha (46/30/15/7/2%, 10x Purple+, 50-Pity Gold/Red) ---

    fun buyFirstChargeSandbox() {
        val st = _state.value
        if (st.firstChargeBought) return
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            val curTielong = updated["tielong"] ?: HeroInstance("tielong")
            updated["tielong"] = curTielong.copy(
                owned = true,
                star = curTielong.star.coerceAtLeast(3),
                shards = curTielong.shards + 80
            )
            cur.copy(
                firstChargeBought = true,
                goldenAquilaSkinOwned = true,
                ownedSkinIds = cur.ownedSkinIds + "golden_aquila",
                activeSkinId = cur.activeSkinId ?: "golden_aquila",
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + 6,
                voidCrystals = cur.voidCrystals + 680,
                heroes = updated
            )
        }
        _gachaReveal.value = GachaRevealState(
            items = listOf(GachaPullItem("tielong", HeroRarity.GOLD, true, 80)),
            featuredHeroId = "tielong",
            hasMythicOrLegend = true
        )
        showToast("【沙盒模拟支付 ¥6 成功】获得金色主力【星界重锤·铁龙】+ 黄金鹰徽号涂装(+35%)！")
        persistAsync()
    }

    fun buyAutoServitorChipSandbox() {
        val st = _state.value
        if (st.autoServitorOwned) return
        _state.update { cur ->
            cur.copy(
                autoServitorOwned = true,
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + 12,
                voidCrystals = cur.voidCrystals + 300
            )
        }
        showToast("【沙盒模拟支付 ¥12 成功】永久解锁机仆全自动托管芯片！")
        persistAsync()
    }

    fun rentAutoServitor3Min() {
        val st = _state.value
        if (st.autoServitorOwned) return
        if (st.voidCrystals < 500) {
            showToast("虚空晶不足 500，无法租用 3 分钟体验")
            return
        }
        _state.update { cur ->
            cur.copy(
                voidCrystals = cur.voidCrystals - 500,
                autoServitorRentUntilMs = System.currentTimeMillis() + 3 * 60 * 1000L,
                nowMs = System.currentTimeMillis()
            )
        }
        showToast("消耗 500 虚空晶租用【机仆全自动托管】3 分钟！")
        persistAsync()
    }

    fun buyFlashOfferSandbox() {
        val popup = _state.value.activePopup ?: return
        val heroName = HeroCatalog.heroById[popup.heroId]?.name ?: "英雄"
        val t = HeroCatalog.heroById[popup.heroId]
        val newEquipments = when (popup.rewardKind) {
            TemptationRewardKind.PURPLE_SET_PACK -> listOf(
                EquipmentData.generateEquipment(EquipSlot.HEAD, EquipRarity.PURPLE, EquipSet.IRON_SANCTUARY),
                EquipmentData.generateEquipment(EquipSlot.CHEST, EquipRarity.PURPLE, EquipSet.IRON_SANCTUARY),
                EquipmentData.generateEquipment(EquipSlot.HANDS, EquipRarity.PURPLE, EquipSet.IRON_SANCTUARY),
                EquipmentData.generateEquipment(EquipSlot.LEGS, EquipRarity.PURPLE, EquipSet.IRON_SANCTUARY)
            )
            TemptationRewardKind.ORANGE_SELECT_PACK -> listOf(
                EquipmentData.generateEquipment(EquipSlot.WEAPON, EquipRarity.ORANGE, EquipSet.BLOOD_CARNAGE),
                EquipmentData.generateEquipment(EquipSlot.HANDS, EquipRarity.ORANGE, EquipSet.BLOOD_CARNAGE),
                EquipmentData.generateEquipment(EquipSlot.CLOAK, EquipRarity.ORANGE, EquipSet.BLOOD_CARNAGE),
                EquipmentData.generateEquipment(EquipSlot.ARMOR, EquipRarity.ORANGE, EquipSet.BLOOD_CARNAGE)
            )
            TemptationRewardKind.PRISMATIC_WEAPON_PACK -> listOf(
                EquipmentData.generateEquipment(EquipSlot.WEAPON, EquipRarity.PRISMATIC, EquipSet.CELESTIAL_PRISM, level = 10),
                EquipmentData.generateEquipment(EquipSlot.BANNER, EquipRarity.RED, EquipSet.CELESTIAL_PRISM, level = 8)
            )
            TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL -> listOf(
                EquipmentData.generateEquipment(rarity = EquipRarity.PRISMATIC, forcedSet = EquipSet.CELESTIAL_PRISM, level = 6),
                EquipmentData.generateEquipment(rarity = EquipRarity.RED, forcedSet = EquipSet.CELESTIAL_PRISM, level = 5)
            )
            TemptationRewardKind.HERO_SHARDS_PACK -> listOf(
                EquipmentData.generateEquipment(rarity = EquipRarity.ORANGE)
            )
            TemptationRewardKind.MANPOWER_PACK_6,
            TemptationRewardKind.MANPOWER_PACK_30,
            TemptationRewardKind.AUTO_FORGE_MONTHLY_68,
            TemptationRewardKind.WARP_PRIVILEGE_30,
            TemptationRewardKind.SWEEP_PACK_12,
            TemptationRewardKind.SHIP_PURCHASE,
            TemptationRewardKind.SKIN_PURCHASE -> emptyList()
        }

        val mpAdd = when (popup.rewardKind) {
            TemptationRewardKind.MANPOWER_PACK_6 -> 300
            TemptationRewardKind.MANPOWER_PACK_30 -> 1500
            TemptationRewardKind.SWEEP_PACK_12 -> 180
            else -> 0
        }
        val permMpAdd = if (popup.rewardKind == TemptationRewardKind.MANPOWER_PACK_30) 50 else 0
        val ordersAdd = when (popup.rewardKind) {
            TemptationRewardKind.MANPOWER_PACK_6 -> 3
            TemptationRewardKind.MANPOWER_PACK_30 -> 8
            else -> 0
        }
        val sweepTicketsAdd = when (popup.rewardKind) {
            TemptationRewardKind.WARP_PRIVILEGE_30 -> 30
            TemptationRewardKind.SWEEP_PACK_12 -> 20
            else -> 0
        }
        val unlockAutoForge = popup.rewardKind == TemptationRewardKind.AUTO_FORGE_MONTHLY_68
        val unlockWarp = popup.rewardKind == TemptationRewardKind.WARP_PRIVILEGE_30
        val boughtShipId = if (popup.rewardKind == TemptationRewardKind.SHIP_PURCHASE) popup.targetShipOrSkinId else null
        val boughtSkinId = if (popup.rewardKind == TemptationRewardKind.SKIN_PURCHASE) popup.targetShipOrSkinId else null

        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            if (popup.shardsReward > 0) {
                val inst = updated[popup.heroId] ?: HeroInstance(popup.heroId, star = t?.rarity?.initialStar ?: 1)
                updated[popup.heroId] = inst.copy(
                    owned = true,
                    star = if (inst.owned) inst.star else (t?.rarity?.initialStar ?: 1),
                    shards = inst.shards + popup.shardsReward
                )
            }
            val nextOwnedShips = if (boughtShipId != null) cur.ownedShipIds + boughtShipId else cur.ownedShipIds
            val nextActiveShip = boughtShipId ?: cur.activeShipId
            val nextOwnedSkins = if (boughtSkinId != null) cur.ownedSkinIds + boughtSkinId else cur.ownedSkinIds
            val nextActiveSkin = boughtSkinId ?: cur.activeSkinId
            val nextState = cur.copy(
                heroes = updated,
                equipments = cur.equipments + newEquipments,
                starforgeStones = cur.starforgeStones + popup.stonesReward,
                voidCrystals = cur.voidCrystals + popup.crystalsReward,
                manpower = cur.manpower + mpAdd,
                permanentManpowerBonus = cur.permanentManpowerBonus + permMpAdd,
                recruitmentOrders = cur.recruitmentOrders + ordersAdd,
                sweepTickets = cur.sweepTickets + sweepTicketsAdd,
                warpPrivilegeOwned = cur.warpPrivilegeOwned || unlockWarp,
                autoForgeMonthCardOwned = cur.autoForgeMonthCardOwned || unlockAutoForge,
                autoForgeEnabled = if (unlockAutoForge) true else cur.autoForgeEnabled,
                ownedShipIds = nextOwnedShips,
                activeShipId = nextActiveShip,
                ownedSkinIds = nextOwnedSkins,
                activeSkinId = nextActiveSkin,
                goldenAquilaSkinOwned = cur.goldenAquilaSkinOwned || ("golden_aquila" in nextOwnedSkins),
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + popup.priceRmb,
                activePopup = null,
                purchasedOfferIds = cur.purchasedOfferIds + popup.id
            )
            if (boughtShipId != null) nextState.copy(fleetDurability = nextState.maxFleetDurability) else nextState
        }
        val toastDetail = when (popup.rewardKind) {
            TemptationRewardKind.MANPOWER_PACK_6 -> "兵力 +300 & 征兵令 ×3 & 虚空晶 +${popup.crystalsReward}！"
            TemptationRewardKind.MANPOWER_PACK_30 -> "兵力 +1500 & 永久兵力上限 +50 & 征兵令 ×8！"
            TemptationRewardKind.AUTO_FORGE_MONTHLY_68 -> "已永久解锁【机魂自动连续锻造 + 自动分解】月卡特权！"
            TemptationRewardKind.WARP_PRIVILEGE_30 -> "已永久激活【曲速跃迁秒过 + 连推5关】特权 + 扫荡券×30！"
            TemptationRewardKind.SWEEP_PACK_12 -> "曲速扫荡券 +20 & 兵力 +180 & 虚空晶 +${popup.crystalsReward}！"
            TemptationRewardKind.SHIP_PURCHASE -> "皇家旗舰【${ShipsData.shipsById[boughtShipId]?.name ?: "新战舰"}】已列装舰桥！"
            TemptationRewardKind.SKIN_PURCHASE -> "传奇船皮【${ShipsData.skinsById[boughtSkinId]?.name ?: "新涂装"}】已永久叠加生效！"
            else -> {
                val extraMsg = if (popup.shardsReward > 0) "${heroName}碎片×${popup.shardsReward} + " else ""
                "${extraMsg}${newEquipments.size}件绝世装备 & 强化石+${popup.stonesReward}！"
            }
        }
        showToast("♡ 契约达成(¥${popup.priceRmb}模拟)！获得 $toastDetail")
        persistAsync()
    }

    fun performGachaPull(count: Int) {
        val st = _state.value
        val useTickets = st.pullTickets >= count
        val crystalCost = if (count == 10) 1680L else 180L
        if (!useTickets && st.voidCrystals < crystalCost) {
            showToast("抽卡券与虚空晶不足（可在右上角 GM 调试器一键赠予 100 抽券！）")
            return
        }

        val featuredId = when {
            st.serverDay >= 8 -> "lanbo"
            st.serverDay >= 6 -> "cassius"
            else -> "tielong"
        }

        val pools = HeroRarity.entries.associateWith { r -> HeroesData.allHeroes.filter { it.rarity == r } }
        var pity = st.gachaPityCount
        val heroesCopy = st.heroes.toMutableMap()
        val results = mutableListOf<GachaPullItem>()

        for (i in 0 until count) {
            pity++
            val hit50Pity = pity >= 50
            val need10PurpleGuarantee = (count == 10 && i == 9 && results.none { it.rarity.ordinal >= HeroRarity.PURPLE.ordinal })

            val rolledRarity: HeroRarity = when {
                hit50Pity -> {
                    pity = 0
                    if (Random.nextFloat() < 0.25f) HeroRarity.RED else HeroRarity.GOLD
                }
                need10PurpleGuarantee -> HeroRarity.PURPLE
                else -> {
                    val roll = Random.nextFloat() * 100f
                    when {
                        roll < 2f -> { pity = 0; HeroRarity.RED }       // 2% Red
                        roll < 9f -> { pity = 0; HeroRarity.GOLD }      // 7% Gold
                        roll < 24f -> HeroRarity.PURPLE                 // 15% Purple
                        roll < 54f -> HeroRarity.BLUE                   // 30% Blue
                        else -> HeroRarity.GREEN                        // 46% Green
                    }
                }
            }

            val candidates = pools[rolledRarity].orEmpty()
            val picked = if (rolledRarity >= HeroRarity.GOLD &&
                HeroCatalog.heroById[featuredId]?.rarity == rolledRarity &&
                Random.nextFloat() < 0.55f
            ) {
                HeroCatalog.heroById[featuredId]!!
            } else {
                candidates.random()
            }

            val curInst = heroesCopy[picked.id] ?: HeroInstance(picked.id, star = picked.rarity.initialStar)
            val isNew = !curInst.owned
            val shardsGain = if (isNew) 0 else picked.rarity.dupShards
            heroesCopy[picked.id] = curInst.copy(
                owned = true,
                star = if (isNew) picked.rarity.initialStar else curInst.star,
                shards = curInst.shards + shardsGain
            )
            results.add(GachaPullItem(picked.id, picked.rarity, isNew, shardsGain))
        }

        val bestItem = results.maxByOrNull { it.rarity.ordinal * 10 + (if (it.isNew) 5 else 0) } ?: results.first()

        _state.update { cur ->
            cur.copy(
                pullTickets = if (useTickets) cur.pullTickets - count else cur.pullTickets,
                voidCrystals = if (useTickets) cur.voidCrystals else cur.voidCrystals - crystalCost,
                gachaPityCount = pity,
                heroes = heroesCopy
            )
        }
        _gachaReveal.value = GachaRevealState(
            items = results,
            featuredHeroId = bestItem.heroId,
            hasMythicOrLegend = results.any { it.rarity == HeroRarity.RED || it.rarity == HeroRarity.GOLD }
        )
        persistAsync()
    }

    fun claimBattlePassStage(stageMilestone: Int) {
        val st = _state.value
        if (st.campaignStage < stageMilestone) {
            showToast("累计远征胜场达到 $stageMilestone 关即可领取")
            return
        }
        if (stageMilestone in st.battlePassClaimedStages) return

        val crystals = 240L + stageMilestone * 60L
        val targetHero = if (stageMilestone >= 5) "lanbo" else "gore"
        val shards = 35
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            val h = updated[targetHero] ?: HeroInstance(targetHero)
            updated[targetHero] = h.copy(shards = h.shards + shards)
            cur.copy(
                voidCrystals = cur.voidCrystals + crystals,
                pullTickets = cur.pullTickets + 2,
                heroes = updated,
                battlePassClaimedStages = cur.battlePassClaimedStages + stageMilestone
            )
        }
        val heroName = HeroCatalog.heroById[targetHero]?.name ?: ""
        showToast("领取战令第 $stageMilestone 阶：晶+$crystals、抽卡券+2、${heroName}碎片+$shards！")
        persistAsync()
    }

    // --- Upgraded GM Debugger Commands ---

    fun gmGrantResources() {
        _state.update { cur ->
            val boostedHeroes = cur.heroes.mapValues { (_, h) -> h.copy(shards = h.shards + 120) }
            cur.copy(
                scrap = cur.scrap + 25000,
                ceramite = cur.ceramite + 8000,
                fuel = cur.fuel + 5000,
                starch = cur.starch + 8000,
                voidCrystals = cur.voidCrystals + 12000,
                warrantEssence = cur.warrantEssence + 2000,
                starforgeStones = cur.starforgeStones + 5000,
                heroes = boostedHeroes
            )
        }
        showToast("[GM] 已空投海量废铁/陶钢/淀粉/虚空晶/强化石与全英雄 +120 碎片！")
        persistAsync()
    }

    fun gmGrantPullTickets100() {
        _state.update { cur -> cur.copy(pullTickets = cur.pullTickets + 100, equipPullTickets = cur.equipPullTickets + 50) }
        showToast("[GM] 已赠予 100 英雄抽卡券 + 50 装备抽卡券！")
        persistAsync()
    }

    fun gmUnlockAll30Heroes() {
        _state.update { cur ->
            val allUnlocked = HeroesData.allHeroes.associate { t ->
                val existing = cur.heroes[t.id]
                t.id to HeroInstance(
                    id = t.id,
                    owned = true,
                    star = maxOf(existing?.star ?: t.rarity.initialStar, t.rarity.initialStar.coerceAtLeast(3)),
                    shards = (existing?.shards ?: 0) + 60,
                    weaponLevel = existing?.weaponLevel ?: 1,
                    customPortraitUri = existing?.customPortraitUri
                )
            }
            cur.copy(heroes = allUnlocked)
        }
        showToast("[GM] 全图鉴 30 名英雄已一键解锁！可自由测试编队与金红大招横幅！")
        persistAsync()
    }

    fun gmFillManpowerAndOrders20() {
        _state.update { cur ->
            cur.copy(
                manpower = maxOf(cur.manpower, cur.maxManpower),
                recruitmentOrders = cur.recruitmentOrders + 20,
                starch = cur.starch + 10000L
            )
        }
        showToast("[GM] 兵力已瞬间回满 + 发放【帝国征兵令】×20 + 合成淀粉 +10,000！")
        persistAsync()
    }

    fun gmJumpPlanetStage(targetStage: Int) {
        val st = _state.value
        val pid = st.selectedPlanetId
        val pName = PlanetsData.byId[pid]?.name ?: "当前星球"
        _state.update { cur ->
            val updated = cur.planetStages.toMutableMap()
            updated[pid] = targetStage
            cur.copy(planetStages = updated)
        }
        showToast("[GM] 【$pName】已直跳第 $targetStage 关（再通 1 关立领 ${targetStage + 1} 关大奖里程碑）！")
        persistAsync()
    }

    fun gmGrantAllChests3() {
        _state.update { cur ->
            val updated = cur.chests.toMutableMap()
            ChestType.entries.forEach { ct ->
                updated[ct] = (updated[ct] ?: 0) + 3
            }
            cur.copy(chests = updated)
        }
        showToast("[GM] 已向顶部【舰舱货仓】塞入全 7 种宝箱各 ×3（含炫彩武器自选箱）！")
        persistAsync()
    }

    fun gmLiberateCurrentSector() {
        val st = _state.value
        val sec = st.selectedSector
        val now = System.currentTimeMillis()
        val nextUnlock = (sec + 1).coerceAtMost(3)
        _state.update { cur ->
            val updatedNodes = cur.sectorNodes.map { n ->
                if (n.sectorId == sec) n.copy(owner = SlgFaction.PLAYER_ALLIANCE, currentGarrison = n.maxGarrison, lastAttackedMs = now)
                else n
            }
            val log = SectorBattleLog("gm_lib_$now", "★ [GM敕令] 第 $sec 星区已全境解放！第 $nextUnlock 星区跃迁通道开放！", false, now)
            cur.copy(
                sectorNodes = updatedNodes,
                unlockedSectorMax = maxOf(cur.unlockedSectorMax, nextUnlock),
                sectorLogs = (listOf(log) + cur.sectorLogs).take(12)
            )
        }
        showToast("[GM] 第 $sec 星区全部据点已解放！第 $nextUnlock 星区已解锁！")
        persistAsync()
    }

    fun gmTrigger5WarRounds() {
        simulateSectorWarRound(rounds = 5, silent = false)
    }

    fun gmAddAllEnemyKills(delta: Int) {
        _state.update { cur ->
            val updated = cur.enemyKills.toMutableMap()
            EnemiesData.allEnemies.forEach { e ->
                updated[e.id] = (updated[e.id] ?: 0) + delta
            }
            cur.copy(enemyKills = updated)
        }
        showToast("[GM] 全部 30 种敌人累计击杀数 +$delta！打开【肃清图鉴】检验炫彩流光！")
        persistAsync()
    }

    fun gmGrantUniversalShards200() {
        _state.update { cur ->
            val updated = cur.universalShards.toMutableMap()
            listOf(HeroRarity.BLUE, HeroRarity.PURPLE, HeroRarity.GOLD, HeroRarity.RED).forEach { r ->
                updated[r] = (updated[r] ?: 0) + 200
            }
            cur.copy(universalShards = updated)
        }
        showToast("[GM] 蓝/紫/金/红 各色万能碎片各 +200！")
        persistAsync()
    }

    fun gmSetServerDay(day: Int) {
        val bannerName = when (day) {
            6 -> "开服第6天：红色超凡【寒星统帅·卡修斯】限时投放开启！"
            8 -> "开服第8天：S1人权主C【断刃·蓝波】专属转盘开启！"
            else -> "开服第1天：废船拾荒启航期（标准五阶卡池）"
        }
        _state.update { cur -> cur.copy(serverDay = day) }
        showToast("[GM] 已切换节奏 -> $bannerName")
        persistAsync()
    }

    fun gmSummonLilithPopup() {
        val popup = buildFlashOffer(
            id = "gm_lilith_${System.currentTimeMillis()}",
            title = "极乐秘境 · 苍穹至尊炫彩契约",
            subtitle = "莉莉丝为您奉上至臻炫彩神装与超凡红装，点击立绘可触发私语互动！",
            triggerReason = "GM 手动召唤莉莉丝弹窗",
            heroId = "cassius",
            shardsReward = 0,
            crystalsReward = 3280,
            priceRmb = 198,
            triggerType = TemptationTriggerType.GM_PREVIEW,
            rewardKind = TemptationRewardKind.FORBIDDEN_PRISMATIC_DEAL,
            rebateLabel = "限时 800% 返利",
            stonesReward = 15000L
        )
        _state.update { it.copy(activePopup = popup) }
        _showGmPanel.value = false
    }

    fun gmGrantFullPrismatic8Set() {
        val full8 = EquipSlot.entries.map { slot ->
            EquipmentData.generateEquipment(
                slot = slot,
                rarity = EquipRarity.PRISMATIC,
                forcedSet = EquipSet.CELESTIAL_PRISM,
                level = 15
            )
        }
        _state.update { cur ->
            cur.copy(
                equipments = cur.equipments + full8,
                starforgeStones = cur.starforgeStones + 100_000L
            )
        }
        showToast("[GM] 已发放 8 槽全套【苍穹至尊·炫彩神装】+ 10万星铸强化石！前往英雄【军械装配】一键穿戴！")
        persistAsync()
    }

    fun gmGrantRandom30Equipments() {
        val rarities = listOf(
            EquipRarity.WHITE, EquipRarity.WHITE, EquipRarity.WHITE,
            EquipRarity.GREEN, EquipRarity.GREEN, EquipRarity.GREEN,
            EquipRarity.BLUE, EquipRarity.BLUE, EquipRarity.BLUE,
            EquipRarity.PURPLE, EquipRarity.PURPLE, EquipRarity.ORANGE,
            EquipRarity.RED, EquipRarity.PRISMATIC
        )
        val batch = List(30) {
            EquipmentData.generateEquipment(rarity = rarities.random())
        }
        _state.update { cur ->
            cur.copy(equipments = cur.equipments + batch)
        }
        showToast("[GM] 已随机发放 30 件白~炫彩各品级装备！可测试一键穿戴与一键分解！")
        persistAsync()
    }

    fun gmImportPortraitMappingJson(rawJson: String) {
        try {
            val obj = JSONObject(rawJson.trim())
            var updatedHeroesCount = 0
            var lilithUpdated = false
            _state.update { cur ->
                val heroesCopy = cur.heroes.toMutableMap()
                var newLilithUri = cur.customTemptressUri
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val url = obj.optString(key, "").trim()
                    if (url.isBlank()) continue
                    if (key.equals("lilith", ignoreCase = true) || key.equals("temptress", ignoreCase = true)) {
                        newLilithUri = url
                        lilithUpdated = true
                    } else if (heroesCopy.containsKey(key)) {
                        heroesCopy[key] = heroesCopy[key]!!.copy(customPortraitUri = url)
                        updatedHeroesCount++
                    }
                }
                cur.copy(heroes = heroesCopy, customTemptressUri = newLilithUri)
            }
            val lilithNote = if (lilithUpdated) " + 莉莉丝立绘" else ""
            showToast("[GM] 立绘 JSON 解析成功！批量更新 $updatedHeroesCount 名英雄$lilithNote")
            persistAsync()
        } catch (_: Exception) {
            showToast("JSON 格式有误，请检查是否为 {\"tielong\":\"https://...\"} 结构")
        }
    }

    fun gmTriggerStarUpPopup() {
        val targetId = when {
            _state.value.serverDay >= 8 -> "lanbo"
            _state.value.serverDay >= 6 -> "cassius"
            else -> "gore"
        }
        val heroName = HeroCatalog.heroById[targetId]?.name ?: "链锯屠夫·戈尔"
        val popup = buildFlashOffer(
            id = "gm_popup_${System.currentTimeMillis()}",
            title = "火漆急敕·升星质变限定匣",
            subtitle = "【$heroName】碎片直通 3★/6★ 核心质变！15 分钟后火漆销毁",
            triggerReason = "GM 手动触发升星弹窗演示",
            heroId = targetId,
            shardsReward = 180,
            crystalsReward = 1680,
            priceRmb = 98,
            triggerType = TemptationTriggerType.HERO_STAR_UP,
            rewardKind = TemptationRewardKind.HERO_SHARDS_PACK,
            rebateLabel = "限时 800% 返利",
            stonesReward = 3500L
        )
        _state.update { cur -> cur.copy(activePopup = popup) }
        _showGmPanel.value = false
    }

    // --- Turn 5 GM Commands ---

    fun gmUnlockAllShipsAndSkins() {
        _state.update { cur ->
            val allShipIds = ShipsData.allShips.map { it.id }.toSet()
            val allSkinIds = ShipsData.allSkins.map { it.id }.toSet()
            val next = cur.copy(
                ownedShipIds = allShipIds,
                activeShipId = "celestial_glory",
                ownedSkinIds = allSkinIds,
                activeSkinId = "prismatic_sovereign",
                goldenAquilaSkinOwned = true
            )
            next.copy(fleetDurability = next.maxFleetDurability)
        }
        showToast("[GM] 已解锁全部 6 艘战舰 + 4 款船皮，自动换装【圣天荣耀级·炫彩至尊】！")
        persistAsync()
    }

    fun gmUnlockWarpAndSweep50() {
        _state.update { cur ->
            cur.copy(
                warpPrivilegeOwned = true,
                sweepTickets = cur.sweepTickets + 50,
                manpower = maxOf(cur.manpower + 200, cur.maxManpower)
            )
        }
        showToast("[GM] 已激活【曲速跃迁秒过/连推5关】特权 + 发放扫荡券 ×50 + 兵力补满！")
        persistAsync()
    }

    fun gmGrantAll4FullSets32() {
        val all32 = buildList {
            EquipSet.entries.forEach { set ->
                val rarity = if (set == EquipSet.CELESTIAL_PRISM) EquipRarity.PRISMATIC else EquipRarity.RED
                val lvl = if (set == EquipSet.CELESTIAL_PRISM) 15 else 12
                EquipSlot.entries.forEach { slot ->
                    add(EquipmentData.generateEquipment(slot = slot, rarity = rarity, forcedSet = set, level = lvl))
                }
            }
        }
        _state.update { cur ->
            cur.copy(
                equipments = cur.equipments + all32,
                starforgeStones = cur.starforgeStones + 80_000L
            )
        }
        showToast("[GM] 已发放 4 大套装全套共 32 件神装（圣殿/血刃/机魂红装 + 苍穹炫彩）+ 8万强化石！")
        persistAsync()
    }

    fun gmResetSave() {
        viewModelScope.launch {
            repository.clearState()
            _state.value = HeroCatalog.createDefaultState()
            _selectedHeroDetailId.value = null
            _gachaReveal.value = null
            _equipGachaReveal.value = null
            _showBattleOverlay.value = false
            _showBestiaryOverlay.value = false
            _showSmelterDialog.value = false
            _showShipDock.value = false
            _showGmPanel.value = false
            _sweepResult.value = null
            showToast("[GM] 本地存档已重置为开服初始状态！")
        }
    }

    private fun buildFlashOffer(
        id: String,
        title: String,
        subtitle: String,
        triggerReason: String,
        heroId: String,
        shardsReward: Int,
        crystalsReward: Int,
        priceRmb: Int,
        triggerType: TemptationTriggerType = TemptationTriggerType.HERO_STAR_UP,
        rewardKind: TemptationRewardKind = TemptationRewardKind.HERO_SHARDS_PACK,
        rebateLabel: String = "限时 800% 返利",
        stonesReward: Long = 1500L,
        targetShipOrSkinId: String? = null
    ): FlashOfferPopup = FlashOfferPopup(
        id = id,
        title = title,
        subtitle = subtitle,
        triggerReason = triggerReason,
        heroId = heroId,
        shardsReward = shardsReward,
        crystalsReward = crystalsReward,
        priceRmb = priceRmb,
        expiresAtMs = System.currentTimeMillis() + 15 * 60 * 1000L,
        triggerType = triggerType,
        rewardKind = rewardKind,
        rebateLabel = rebateLabel,
        stonesReward = stonesReward,
        targetShipOrSkinId = targetShipOrSkinId
    )
}
