package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.data.GameRepository
import com.example.game.data.HeroCatalog
import com.example.game.model.CabinType
import com.example.game.model.Faction
import com.example.game.model.FlashOfferPopup
import com.example.game.model.GachaPullItem
import com.example.game.model.GachaRevealState
import com.example.game.model.GameState
import com.example.game.model.GameTab
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.OfflineReport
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

    private val _showGmPanel = MutableStateFlow(false)
    val showGmPanel: StateFlow<Boolean> = _showGmPanel.asStateFlow()

    private val _gachaReveal = MutableStateFlow<GachaRevealState?>(null)
    val gachaReveal: StateFlow<GachaRevealState?> = _gachaReveal.asStateFlow()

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

    fun selectTab(tab: GameTab) {
        _activeTab.value = tab
    }

    fun openHeroDetail(heroId: String) {
        _selectedHeroDetailId.value = heroId
    }

    fun closeHeroDetail() {
        _selectedHeroDetailId.value = null
    }

    fun openBattle() {
        val activeSquad = _state.value.squadSlots.filterNotNull()
        if (activeSquad.isEmpty()) {
            showToast("请至少编入 1 名远征英雄再出击！")
            return
        }
        _showBattleOverlay.value = true
    }

    fun closeBattle() {
        _showBattleOverlay.value = false
    }

    fun toggleGmPanel(show: Boolean) {
        _showGmPanel.value = show
    }

    fun dismissGachaReveal() {
        _gachaReveal.value = null
    }

    fun dismissOfflineReport() {
        _offlineReport.value = null
    }

    fun dismissActivePopup() {
        _state.update { it.copy(activePopup = null) }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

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
        return if (template.preferredCabin == cabinType) basePct else (basePct * 0.45f).roundToInt()
    }

    fun computeProductionRates(state: GameState): ProductionRates {
        val tractorLvl = state.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1
        val starchLvl = state.cabins[CabinType.STARCH_BAY]?.level ?: 1
        val forgeLvl = state.cabins[CabinType.MACHINE_FORGE]?.level ?: 1
        val fuelLvl = state.cabins[CabinType.PROMETHIUM_REFINERY]?.level ?: 1
        val sanctumLvl = state.cabins[CabinType.BRIDGE_SANCTUM]?.level ?: 1

        val skinMult = if (state.goldenAquilaSkinOwned) 1.35 else 1.0
        val sanctumHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.BRIDGE_SANCTUM) / 100.0
        val starchHeroMult = 1.0 + computeCabinBonusPct(state, CabinType.STARCH_BAY) / 100.0
        val moraleMult = (0.75 + (state.morale / 200.0)) * (1.0 + (starchLvl - 1) * 0.06)
        val globalMult = skinMult * sanctumHeroMult * (1.0 + (sanctumLvl - 1) * 0.08) * moraleMult * (1.0 + (starchHeroMult - 1.0) * 0.5)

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
        val scrapCost = (type.baseScrapCost * scale).toLong()
        val ceramiteCost = (type.baseCeramiteCost * scale).toLong()
        return scrapCost to ceramiteCost
    }

    fun onSalvageCollected(debrisKind: Int, isAuto: Boolean): String {
        val s = _state.value
        val tractorLvl = s.cabins[CabinType.TRACTOR_ARRAY]?.level ?: 1
        val skinMult = if (s.goldenAquilaSkinOwned) 1.35 else 1.0
        val heroMult = 1.0 + computeCabinBonusPct(s, CabinType.TRACTOR_ARRAY) / 100.0
        val totalMult = skinMult * heroMult * (1.0 + (tractorLvl - 1) * 0.15) * (if (isAuto) 1.15 else 1.0)

        var label = ""
        _state.update { st ->
            when (debrisKind) {
                0 -> { // 舰船废铁
                    val amt = (38 * totalMult).roundToInt().toLong()
                    label = "+$amt 废铁"
                    st.copy(scrap = st.scrap + amt)
                }
                1 -> { // 陶钢残片
                    val amt = (14 * totalMult).roundToInt().toLong()
                    label = "+$amt 陶钢"
                    st.copy(ceramite = st.ceramite + amt)
                }
                2 -> { // 普罗米燃料罐
                    val amt = (12 * totalMult).roundToInt().toLong()
                    label = "+$amt 燃料"
                    st.copy(fuel = st.fuel + amt)
                }
                else -> { // 古代遗物箱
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
            // Unassign hero from any other cabin first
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
        showToast(if (heroName != null) "已委任【$heroName】进驻【${cabinType.displayName}】，生产2技能生效！" else "已撤回该舱室委任英雄")
        persistAsync()
    }

    // --- Expedition Squad, Faction Auras & Hero Growth ---

    fun computeSquadPower(state: GameState): Int {
        val rawPower = state.squadSlots.filterNotNull().sumOf { id ->
            val t = HeroCatalog.heroById[id] ?: return@sumOf 0
            val inst = state.heroes[id] ?: return@sumOf 0
            HeroCatalog.computeHeroPower(t, inst)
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
                    Faction.FLAME_OATH -> if (tier == 2) "开局初始能量 +65" else "开局初始能量 +35"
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
            showToast("尚未招募该英雄，请前往【商敕补给】获取！")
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
                    showToast("5 人阵位已满，请点击阵位替换或先下阵 1 名英雄")
                    return@update cur
                }
                list[freeIdx] = heroId
            }
            cur.copy(squadSlots = list)
        }
        persistAsync()
    }

    fun starUpHero(heroId: String) {
        val st = _state.value
        val inst = st.heroes[heroId] ?: return
        val template = HeroCatalog.heroById[heroId] ?: return
        if (!inst.owned) {
            if (inst.shards >= 60) {
                _state.update { cur ->
                    val updated = cur.heroes.toMutableMap()
                    updated[heroId] = inst.copy(owned = true, shards = inst.shards - 60)
                    cur.copy(heroes = updated)
                }
                showToast("碎片合成成功！招募【${template.name}】")
                persistAsync()
            } else {
                showToast("需要 60 碎片合成招募（当前 ${inst.shards}/60）")
            }
            return
        }
        val needed = HeroCatalog.shardsNeededForNextStar(inst.star)
        if (needed == null) {
            showToast("已达最高 10★ 星穹巅峰！")
            return
        }
        if (inst.shards < needed) {
            showToast("碎片不足！升至 ${inst.star + 1}★ 需要 $needed 碎片（当前 ${inst.shards}）")
            return
        }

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
            updated[heroId] = inst.copy(star = newStar, shards = inst.shards - needed)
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
                firstStarUpTriggered = true,
                activePopup = popup
            )
        }
        showToast("【${template.name}】晋升 ${newStar}★！$milestoneMsg")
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

    // --- Campaign Battle Outcome ---

    fun onBattleFinished(victory: Boolean) {
        val st = _state.value
        if (victory) {
            val rewardCrystals = 160L + st.campaignStage * 20L
            val rewardScrap = 220L + st.campaignStage * 45L
            val dropHero = listOf("gore", "vera", "omega", "lanbo").random()
            val dropShards = 15
            _state.update { cur ->
                val updatedHeroes = cur.heroes.toMutableMap()
                val h = updatedHeroes[dropHero]
                if (h != null) {
                    updatedHeroes[dropHero] = h.copy(shards = h.shards + dropShards)
                }
                cur.copy(
                    campaignStage = cur.campaignStage + 1,
                    voidCrystals = cur.voidCrystals + rewardCrystals,
                    scrap = cur.scrap + rewardScrap,
                    heroes = updatedHeroes
                )
            }
            val heroName = HeroCatalog.heroById[dropHero]?.name ?: ""
            showToast("远征凯旋！推进至第 ${st.campaignStage + 1} 关，获 $rewardCrystals 晶 & ${heroName}碎片 x$dropShards")
        } else {
            // Defeat triggers a 15-min limited wax-sealed comeback popup!
            val targetHeroId = if (st.serverDay >= 8) "lanbo" else if (st.serverDay >= 6) "cassius" else "tielong"
            val targetName = HeroCatalog.heroById[targetHeroId]?.name ?: "星界重锤·铁龙"
            val popup = buildFlashOffer(
                id = "defeat_stage_${st.campaignStage}_${System.currentTimeMillis() / 60000}",
                title = "绝境援敕·战团破局特惠",
                subtitle = "第 ${st.campaignStage} 关遭遇裂隙阻击！即刻补强【$targetName】横扫敌阵",
                triggerReason = "推图战败卡关触发",
                heroId = targetHeroId,
                shardsReward = 260,
                crystalsReward = 3280,
                priceRmb = 328
            )
            _state.update { cur -> cur.copy(activePopup = popup) }
            showToast("远征受挫，已触发火漆密封破局救援礼包！")
        }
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
        showToast("商盟互助生效！获废铁+450 / 陶钢+140 / 燃料+120 / 耐久+300")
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
        val damage = ((115 + squadPower / 90.0) * debuffMult * primeMult * blitzMult).roundToInt()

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
            val debuffNote = if (st.isFleetDebuffed) "（耐久<1500战力衰减中）" else ""
            showToast("舰队齐射造成 -$damage 守军损毁$debuffNote")
        }
        persistAsync()
    }

    fun repairFleetDurability() {
        val st = _state.value
        if (st.fleetDurability >= 2000) {
            showToast("旗舰与护航舰队耐久已满！")
            return
        }
        val scrapCost = 180L
        if (st.scrap < scrapCost) {
            showToast("舰体整备需要 $scrapCost 废铁")
            return
        }
        _state.update { cur ->
            cur.copy(
                scrap = cur.scrap - scrapCost,
                fleetDurability = (cur.fleetDurability + 650).coerceAtMost(2000)
            )
        }
        showToast("舰队紧急修缮完成！耐久度大幅恢复")
        persistAsync()
    }

    // --- Imperial Supply (Sandbox Simulated Monetization & Gacha) ---

    fun buyFirstChargeSandbox() {
        val st = _state.value
        if (st.firstChargeBought) {
            showToast("已领取【6元破冰首充】！")
            return
        }
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            val curTielong = updated["tielong"] ?: HeroInstance("tielong")
            updated["tielong"] = curTielong.copy(
                owned = true,
                star = curTielong.star.coerceAtLeast(2),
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
            items = listOf(GachaPullItem("tielong", HeroRarity.SSR, true, 80)),
            featuredHeroId = "tielong",
            hasMythicOrLegend = true
        )
        showToast("【沙盒模拟支付 ¥6 成功】获得星界重锤·铁龙 + 黄金鹰徽号旗舰涂装(+35%收益)！")
        persistAsync()
    }

    fun buyAutoServitorChipSandbox() {
        val st = _state.value
        if (st.autoServitorOwned) {
            showToast("已永久拥有【机仆全自动托管芯片】！")
            return
        }
        _state.update { cur ->
            cur.copy(
                autoServitorOwned = true,
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + 12,
                voidCrystals = cur.voidCrystals + 300
            )
        }
        showToast("【沙盒模拟支付 ¥12 成功】永久解锁机仆全自动托管芯片，多道牵引钩全自动打捞！")
        persistAsync()
    }

    fun rentAutoServitor3Min() {
        val st = _state.value
        if (st.autoServitorOwned) {
            showToast("您已永久解锁机仆芯片，无需租用")
            return
        }
        if (st.voidCrystals < 500) {
            showToast("虚空晶不足 500，无法租用 3 分钟体验")
            return
        }
        val until = System.currentTimeMillis() + 3 * 60 * 1000L
        _state.update { cur ->
            cur.copy(
                voidCrystals = cur.voidCrystals - 500,
                autoServitorRentUntilMs = until,
                nowMs = System.currentTimeMillis()
            )
        }
        showToast("消耗 500 虚空晶租用【机仆全自动托管】3 分钟！快回舰桥体验全自动打捞")
        persistAsync()
    }

    fun buyFlashOfferSandbox() {
        val popup = _state.value.activePopup ?: return
        val heroName = HeroCatalog.heroById[popup.heroId]?.name ?: "英雄"
        _state.update { cur ->
            val updated = cur.heroes.toMutableMap()
            val inst = updated[popup.heroId] ?: HeroInstance(popup.heroId)
            updated[popup.heroId] = inst.copy(
                owned = true,
                shards = inst.shards + popup.shardsReward
            )
            cur.copy(
                heroes = updated,
                voidCrystals = cur.voidCrystals + popup.crystalsReward,
                totalSimulatedSpendRmb = cur.totalSimulatedSpendRmb + popup.priceRmb,
                activePopup = null,
                purchasedOfferIds = cur.purchasedOfferIds + popup.id
            )
        }
        showToast("【沙盒模拟支付 ¥${popup.priceRmb} 成功】获 ${heroName}碎片 x${popup.shardsReward} & 虚空晶 +${popup.crystalsReward}！")
        persistAsync()
    }

    fun performGachaPull(count: Int) {
        val cost = if (count == 10) 1680L else 180L
        val st = _state.value
        if (st.voidCrystals < cost) {
            showToast("虚空晶不足 $cost（可在右上角 GM 调试器一键补给测试）")
            return
        }

        val featuredId = when {
            st.serverDay >= 8 -> "lanbo"
            st.serverDay >= 6 -> "cassius"
            else -> "gore"
        }

        var pity = st.gachaPityCount
        val heroesCopy = st.heroes.toMutableMap()
        val results = mutableListOf<GachaPullItem>()

        repeat(count) {
            pity++
            val hitTop = pity >= 30 || Random.nextFloat() < 0.08f
            val pulledId: String
            if (hitTop) {
                pity = 0
                pulledId = if (Random.nextFloat() < 0.65f) featuredId else listOf("tielong", "gore", "lanbo", "cassius").random()
            } else {
                val roll = Random.nextFloat()
                pulledId = when {
                    roll < 0.14f -> featuredId
                    roll < 0.34f -> listOf("gore", "tielong", "lanbo").random()
                    else -> listOf("vera", "omega").random()
                }
            }
            val template = HeroCatalog.heroById[pulledId]!!
            val curInst = heroesCopy[pulledId] ?: HeroInstance(pulledId)
            val isNew = !curInst.owned
            val shards = when (template.rarity) {
                HeroRarity.UR -> if (isNew) 40 else 65
                HeroRarity.SSR -> if (isNew) 30 else 50
                HeroRarity.SR -> if (isNew) 15 else 25
            }
            heroesCopy[pulledId] = curInst.copy(owned = true, shards = curInst.shards + shards)
            results.add(GachaPullItem(pulledId, template.rarity, isNew, shards))
        }

        val bestItem = results.maxByOrNull {
            when (it.rarity) {
                HeroRarity.UR -> 3
                HeroRarity.SSR -> 2
                HeroRarity.SR -> 1
            } * 10 + (if (it.isNew) 5 else 0)
        } ?: results.first()

        _state.update { cur ->
            cur.copy(
                voidCrystals = cur.voidCrystals - cost,
                gachaPityCount = pity,
                heroes = heroesCopy
            )
        }
        _gachaReveal.value = GachaRevealState(
            items = results,
            featuredHeroId = bestItem.heroId,
            hasMythicOrLegend = results.any { it.rarity == HeroRarity.UR || it.rarity == HeroRarity.SSR }
        )
        persistAsync()
    }

    fun claimBattlePassStage(stageMilestone: Int) {
        val st = _state.value
        if (st.campaignStage < stageMilestone) {
            showToast("推进至远征第 $stageMilestone 关即可领取该战令奖励")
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
                heroes = updated,
                battlePassClaimedStages = cur.battlePassClaimedStages + stageMilestone
            )
        }
        val heroName = HeroCatalog.heroById[targetHero]?.name ?: ""
        showToast("领取战令第 $stageMilestone 阶：虚空晶 +$crystals，${heroName}碎片 +$shards！")
        persistAsync()
    }

    // --- GM Debug Panel Actions ---

    fun gmGrantResources() {
        _state.update { cur ->
            val boostedHeroes = cur.heroes.mapValues { (_, h) ->
                h.copy(shards = h.shards + 240)
            }
            cur.copy(
                scrap = cur.scrap + 25000,
                ceramite = cur.ceramite + 8000,
                fuel = cur.fuel + 5000,
                voidCrystals = cur.voidCrystals + 12000,
                forgedOrangeGear = cur.forgedOrangeGear + 6,
                heroes = boostedHeroes
            )
        }
        showToast("[GM] 已空投海量废铁/陶钢/燃料/虚空晶/橙装与全英雄 240 碎片！")
        persistAsync()
    }

    fun gmSetServerDay(day: Int) {
        val bannerName = when (day) {
            6 -> "开服第6天：顶级红卡【寒星统帅·卡修斯】限时投放开启！"
            8 -> "开服第8天：S1人权主C【断刃·蓝波】专属转盘开启！"
            else -> "开服第1天：废船拾荒启航期（标准卡池）"
        }
        _state.update { cur -> cur.copy(serverDay = day) }
        showToast("[GM] 已切换节奏 -> $bannerName")
        persistAsync()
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
            priceRmb = 98
        )
        _state.update { cur -> cur.copy(activePopup = popup) }
        _showGmPanel.value = false
    }

    fun gmResetSave() {
        viewModelScope.launch {
            repository.clearState()
            val fresh = HeroCatalog.createDefaultState()
            _state.value = fresh
            _selectedHeroDetailId.value = null
            _gachaReveal.value = null
            _showBattleOverlay.value = false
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
        priceRmb: Int
    ): FlashOfferPopup {
        return FlashOfferPopup(
            id = id,
            title = title,
            subtitle = subtitle,
            triggerReason = triggerReason,
            heroId = heroId,
            shardsReward = shardsReward,
            crystalsReward = crystalsReward,
            priceRmb = priceRmb,
            expiresAtMs = System.currentTimeMillis() + 15 * 60 * 1000L
        )
    }
}
