package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.data.EnemiesData
import com.example.game.data.EquipmentData
import com.example.game.data.GameRepository
import com.example.game.data.HeroCatalog
import com.example.game.data.HeroesData
import com.example.game.data.PlanetsData
import com.example.game.model.BestiarySealTier
import com.example.game.model.CabinType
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
import com.example.game.model.PlanetDropSpecialty
import com.example.game.model.TemptationRewardKind
import com.example.game.model.TemptationTriggerType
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
                val sGain = (rates.scrapPerSec * elapsedSec).toLong()
                val cGain = (rates.ceramitePerSec * elapsedSec).toLong()
                val fGain = (rates.fuelPerSec * elapsedSec).toLong()
                val updated = loaded.copy(
                    scrap = loaded.scrap + sGain,
                    ceramite = loaded.ceramite + cGain,
                    fuel = loaded.fuel + fGain,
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
                    val newDurability = if (tickCounter % 5 == 0 && s.fleetDurability < 2000) {
                        (s.fleetDurability + 12).coerceAtMost(2000)
                    } else s.fleetDurability

                    s.copy(
                        scrap = s.scrap + rates.scrapPerSec.roundToInt().coerceAtLeast(1),
                        ceramite = s.ceramite + rates.ceramitePerSec.roundToInt(),
                        fuel = s.fuel + rates.fuelPerSec.roundToInt(),
                        fleetDurability = newDurability,
                        activePopup = expiredPopup,
                        nowMs = now
                    )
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
    fun dismissGachaReveal() { _gachaReveal.value = null }
    fun dismissEquipGachaReveal() { _equipGachaReveal.value = null }
    fun dismissOfflineReport() { _offlineReport.value = null }
    fun dismissActivePopup() { _state.update { it.copy(activePopup = null) } }
    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    fun openBattle() {
        if (_state.value.squadSlots.none { it != null }) {
            showToast("请至少编入 1 名远征英雄再出击！")
            return
        }
        _showBattleOverlay.value = true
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
        val skinMult = if (state.goldenAquilaSkinOwned) 1.35 else 1.0
        val sanctumHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.BRIDGE_SANCTUM) / 100.0
        val foundryHeroMult = if (state.cabins[CabinType.GEAR_FOUNDRY]?.assignedHeroId == "cawlton") {
            1.0 + computeCabinBonusPct(state, CabinType.GEAR_FOUNDRY) / 100.0
        } else 1.0
        val starchHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.STARCH_BAY) / 100.0
        val moraleMult = (0.75 + (state.morale / 200.0)) * (1.0 + (starchLvl - 1) * 0.06)
        val globalMult = skinMult * celestial8Mult * bestiarySalvageMult * sanctumHeroMult * foundryHeroMult *
            (1.0 + (sanctumLvl - 1) * 0.08) * moraleMult * (1.0 + (starchHeroMult - 1.0) * 0.5)

        val tractorBonus = 1.0 + computeCabinBonusPct(state, CabinType.TRACTOR_ARRAY) / 100.0
        val forgeBonus = 1.0 + computeCabinBonusPct(state, CabinType.MACHINE_FORGE) / 100.0
        val fuelBonus = 1.0 + computeCabinBonusPct(state, CabinType.PROMETHIUM_REFINERY) / 100.0

        val scrapPerSec = (6.0 + tractorLvl * 4.5) * tractorBonus * globalMult
        val ceramitePerSec = (1.5 + forgeLvl * 1.6) * forgeBonus * globalMult
        val fuelPerSec = (1.2 + fuelLvl * 1.4) * fuelBonus * globalMult

        return ProductionRates(scrapPerSec, ceramitePerSec, fuelPerSec, globalMult)
    }

    fun cabinUpgradeCosts(type: CabinType, currentLevel: Int): Pair<Long, Long> {
        val scale = 1.42.pow(currentLevel - 1)
        return (type.baseScrapCost * scale).toLong() to (type.baseCeramiteCost * scale).toLong()
    }

    fun onSalvageCollected(debrisKind: Int, isAuto: Boolean): String {
        val s = _state.value
        val tractorLvl = s.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1
        val bestiary = HeroCatalog.computeBestiaryGlobalBonus(s)
        val skinMult = if (s.goldenAquilaSkinOwned) 1.35 else 1.0
        val celestial8Mult = if (EquipmentData.hasAnyCelestial8Set(s.equipments)) 2.0 else 1.0
        val heroMult = 1.0 + computeCabinBonusPct(s, CabinType.TRACTOR_ARRAY) / 100.0
        val totalMult = skinMult * celestial8Mult * heroMult * (1.0 + bestiary.salvagePct / 100.0) *
            (1.0 + (tractorLvl - 1) * 0.15) * (if (isAuto) 1.15 else 1.0)

        var label = ""
        _state.update { st ->
            when (debrisKind) {
                0 -> {
                    val amt = (38 * totalMult).roundToInt().toLong()
                    label = "+$amt 废铁"
                    st.copy(scrap = st.scrap + amt)
                }
                1 -> {
                    val amt = (14 * totalMult).roundToInt().toLong()
                    label = "+$amt 陶钢"
                    st.copy(ceramite = st.ceramite + amt)
                }
                2 -> {
                    val amt = (12 * totalMult).roundToInt().toLong()
                    label = "+$amt 燃料"
                    st.copy(fuel = st.fuel + amt)
                }
                else -> {
                    val cry = (28 * (if (st.goldenAquilaSkinOwned) 1.35 else 1.0)).roundToInt().toLong()
                    val scrapBonus = (50 * totalMult).roundToInt().toLong()
                    label = "+$cry 虚空晶!"
                    st.copy(voidCrystals = st.voidCrystals + cry, scrap = st.scrap + scrapBonus)
                }
            }
        }
        return label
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

    fun forgeOrangeGear() {
        val s = _state.value
        val foundryLvl = s.cabins[CabinType.GEAR_FOUNDRY]?.level ?: 1
        val discount = (1.0 - (computeCabinBonusPct(s, CabinType.GEAR_FOUNDRY) * 0.002).coerceAtMost(0.35))
        val scrapCost = (420 * discount).toLong()
        val ceramiteCost = (110 * discount).toLong()
        if (s.scrap < scrapCost || s.ceramite < ceramiteCost) {
            showToast("锻造需 $scrapCost 废铁 与 $ceramiteCost 陶钢")
            return
        }
        val bonusCount = if (foundryLvl >= 5) 2 else 1
        _state.update { st ->
            st.copy(
                scrap = st.scrap - scrapCost,
                ceramite = st.ceramite - ceramiteCost,
                forgedOrangeGear = st.forgedOrangeGear + bonusCount
            )
        }
        showToast("机魂锻造成功！获得 军规橙装 x$bonusCount")
        persistAsync()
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
        return (rawPower * auraMult * sanctumBonus).toInt()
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

    fun oneTapEquipOrangeGear(heroId: String) {
        val st = _state.value
        val inst = st.heroes[heroId]?.takeIf { it.owned } ?: return
        val freeSlots = (inst.maxGearSlots - inst.equippedOrangeGear).coerceAtLeast(0)
        if (freeSlots == 0) {
            showToast("当前星级橙装槽已穿戴满（升星解锁更多槽位）")
            return
        }
        if (st.forgedOrangeGear <= 0) {
            showToast("库存无锻造橙装，请前往【舰桥拾荒 → 装备锻造炉】打造！")
            return
        }
        val toEquip = minOf(freeSlots, st.forgedOrangeGear)
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            updated[heroId] = inst.copy(equippedOrangeGear = inst.equippedOrangeGear + toEquip)
            cur.copy(
                forgedOrangeGear = cur.forgedOrangeGear - toEquip,
                heroes = updated
            )
        }
        showToast("一键穿戴 $toEquip 件军规橙装，战力飙升！")
        persistAsync()
    }

    fun updateHeroCustomPortrait(heroId: String, uriString: String?) {
        _state.update { cur ->
            val inst = cur.heroes[heroId] ?: return@update cur
            val updated = cur.heroes.toMutableMap()
            updated[heroId] = inst.copy(customPortraitUri = uriString)
            cur.copy(heroes = updated)
        }
        showToast(if (uriString != null) "已替换本地自定义立绘预览！" else "已恢复默认暗黑哥特立绘")
        persistAsync()
    }

    fun updateCustomTemptressUri(uriString: String?) {
        _state.update { it.copy(customTemptressUri = uriString) }
        showToast(if (uriString != null) "已替换【靡音妖姬·莉莉丝】高清本地立绘！" else "已恢复默认莉莉丝立绘")
        persistAsync()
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

    fun oneTapDismantleLowEquipments() {
        val st = _state.value
        val toDismantle = st.equipments.filter {
            it.equippedHeroId == null && it.rarity.ordinal < EquipRarity.PURPLE.ordinal
        }
        if (toDismantle.isEmpty()) {
            showToast("军械库中没有多余的紫品以下闲置装备")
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
        showToast("分解 ${toDismantle.size} 件白/绿/蓝多余装备 → 星铸强化石 +$stonesGain！")
        persistAsync()
    }

    fun performEquipGachaPull(count: Int) {
        val st = _state.value
        val cost = if (count == 10) 1600L else 180L
        if (st.voidCrystals < cost) {
            showToast("虚空晶不足（需 $cost 晶）")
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
                voidCrystals = cur.voidCrystals - cost,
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
        val essenceGain = totalShardsSmelted.toLong() * rarity.smeltEssence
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
            var rewardCrystals = ((140L + pStage * 22L) * bossMult).toLong()
            var rewardScrap = ((240L + pStage * 48L) * bossMult).toLong()
            var rewardCeramite = ((45L + pStage * 12L) * bossMult).toLong()
            var rewardFuel = ((35L + pStage * 8L) * bossMult).toLong()
            var rewardEssence = (18L * bossMult).toLong()
            var rewardTickets = if (isBoss) 2 else 0
            var rewardGenes = (35L * bossMult).toLong()
            var rewardOrangeGear = 0

            // Planet Specialty Drop Multipliers!
            when (planet.specialty) {
                PlanetDropSpecialty.FORGE_MATS -> {
                    rewardCeramite = (rewardCeramite * 1.8).toLong()
                    if (isBoss || Random.nextFloat() < 0.35f) rewardOrangeGear = 1
                }
                PlanetDropSpecialty.STARCH_HP -> {
                    rewardScrap = (rewardScrap * 1.4).toLong()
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
            val dropStones = ((110L + pStage * 24L) * bossMult).toLong()
            val dropGearRarity = when {
                isBoss && pStage >= 10 -> EquipRarity.ORANGE
                isBoss -> EquipRarity.PURPLE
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
                    warrantEssence = cur.warrantEssence + rewardEssence,
                    pullTickets = cur.pullTickets + rewardTickets,
                    geneSamples = cur.geneSamples + rewardGenes,
                    forgedOrangeGear = cur.forgedOrangeGear + rewardOrangeGear,
                    starforgeStones = cur.starforgeStones + dropStones,
                    equipments = cur.equipments + droppedGear,
                    heroes = updatedHeroes
                )
            }
            val bossTag = if (isBoss) "【首领BOSS讨伐成功】" else ""
            showToast("$bossTag${planet.name} 第${pStage}关告破！晶+$rewardCrystals / 强化石+$dropStones / 获【${droppedGear.name}】")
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

    fun claimAllianceAid() {
        val st = _state.value
        if (st.allianceAidClaimed) {
            showToast("今日已领取【苍穹东境商盟】互助补给")
            return
        }
        _state.update { cur ->
            cur.copy(
                allianceAidClaimed = true,
                scrap = cur.scrap + 450,
                ceramite = cur.ceramite + 140,
                fuel = cur.fuel + 120,
                fleetDurability = (cur.fleetDurability + 300).coerceAtMost(2000)
            )
        }
        showToast("商盟互助生效！废铁+450 / 陶钢+140 / 燃料+120 / 耐久+300")
        persistAsync()
    }

    fun claimAllianceLootChest() {
        val st = _state.value
        if (st.allianceLootCount <= 0) {
            showToast("暂无待开启的盟友共享战利品箱")
            return
        }
        val crystals = Random.nextLong(90, 220)
        val scrap = Random.nextLong(180, 420)
        _state.update { cur ->
            cur.copy(
                allianceLootCount = cur.allianceLootCount - 1,
                voidCrystals = cur.voidCrystals + crystals,
                scrap = cur.scrap + scrap
            )
        }
        showToast("开启商盟共享箱：虚空晶 +$crystals，废铁 +$scrap！")
        persistAsync()
    }

    fun attackSectorNode(nodeId: String, isBlitz: Boolean) {
        val st = _state.value
        val node = st.sectorNodes.find { it.id == nodeId } ?: return
        if (node.captured) {
            showToast("【${node.name}】已被苍穹东境商盟占领！")
            return
        }
        val isAdjacentCaptured = node.connectedIds.any { connId ->
            st.sectorNodes.find { it.id == connId }?.captured == true
        }
        if (!isAdjacentCaptured) {
            showToast("星路未接通！需先占领相邻据点才能跃迁进攻")
            return
        }
        val fuelCost = if (isBlitz) 15L else 30L
        if (st.fuel < fuelCost) {
            showToast("普罗米燃料不足（需 $fuelCost 燃料）")
            return
        }
        val durCost = if (isBlitz) 90 else 180
        if (st.fleetDurability < 200) {
            showToast("舰队耐久过低（<200），请先整备维修！")
            return
        }

        val squadPower = computeSquadPower(st).coerceAtLeast(1200)
        val debuffMult = if (st.isFleetDebuffed) 0.75 else 1.0
        val primeMult = if (st.primeTimeSiegeActive) 1.25 else 1.0
        val blitzMult = if (isBlitz && node.currentGarrison <= 200) 2.8 else 1.0
        val damage = ((115 + squadPower / 110.0) * debuffMult * primeMult * blitzMult).roundToInt()

        val remaining = (node.currentGarrison - damage).coerceAtLeast(0)
        val nowCaptured = remaining == 0

        _state.update { cur ->
            val updatedNodes = cur.sectorNodes.map { n ->
                if (n.id == nodeId) n.copy(currentGarrison = remaining, captured = nowCaptured) else n
            }
            val bonusCrystals = if (nowCaptured) (node.score * 3L) else 25L
            val bonusLoot = if (nowCaptured) 1 else 0
            cur.copy(
                fuel = cur.fuel - fuelCost,
                fleetDurability = (cur.fleetDurability - durCost).coerceAtLeast(0),
                sectorNodes = updatedNodes,
                voidCrystals = cur.voidCrystals + bonusCrystals,
                allianceLootCount = cur.allianceLootCount + bonusLoot
            )
        }
        if (nowCaptured) {
            showToast("⚡ 占领【${node.name}】！商盟积分 +${node.score}，获虚空晶 +${node.score * 3}！")
        } else if (remaining <= 200) {
            showToast("重创守军 -$damage（剩余 $remaining），已触发【全员闪击夺城】窗口！")
        } else {
            showToast("舰队齐射造成 -$damage 守军损毁")
        }
        persistAsync()
    }

    fun repairFleetDurability() {
        val st = _state.value
        if (st.fleetDurability >= 2000) {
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
                fleetDurability = (cur.fleetDurability + 650).coerceAtMost(2000)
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
        }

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
            cur.copy(
                heroes = updated,
                equipments = cur.equipments + newEquipments,
                starforgeStones = cur.starforgeStones + popup.stonesReward,
                voidCrystals = cur.voidCrystals + popup.crystalsReward,
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + popup.priceRmb,
                activePopup = null,
                purchasedOfferIds = cur.purchasedOfferIds + popup.id
            )
        }
        val extraMsg = if (popup.shardsReward > 0) "${heroName}碎片×${popup.shardsReward} + " else ""
        showToast("♡ 契约达成(¥${popup.priceRmb}模拟)！获得 ${extraMsg}${newEquipments.size}件绝世装备 & 强化石+${popup.stonesReward}！")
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
                voidCrystals = cur.voidCrystals + 12000,
                warrantEssence = cur.warrantEssence + 2000,
                forgedOrangeGear = cur.forgedOrangeGear + 6,
                heroes = boostedHeroes
            )
        }
        showToast("[GM] 已空投海量资源、2000精粹、橙装与全英雄 +120 碎片！")
        persistAsync()
    }

    fun gmGrantPullTickets100() {
        _state.update { cur -> cur.copy(pullTickets = cur.pullTickets + 100) }
        showToast("[GM] 已赠予 100 张星穹抽卡券！前往【商敕补给】畅享十连！")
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
                    equippedOrangeGear = existing?.equippedOrangeGear ?: 1,
                    customPortraitUri = existing?.customPortraitUri
                )
            }
            cur.copy(heroes = allUnlocked)
        }
        showToast("[GM] 全图鉴 30 名英雄已一键解锁！可自由测试编队与金红大招横幅！")
        persistAsync()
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
            _showGmPanel.value = false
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
        stonesReward: Long = 1500L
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
        stonesReward = stonesReward
    )
}
