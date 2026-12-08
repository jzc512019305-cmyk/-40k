package com.example.game.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.AffixStat
import com.example.game.model.CabinState
import com.example.game.model.CabinType
import com.example.game.model.EquipAffix
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.game.model.FlashOfferPopup
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.SectorNode
import com.example.game.model.TemptationRewardKind
import com.example.game.model.TemptationTriggerType
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.gameDataStore by preferencesDataStore(name = "star_warrant_save_v1")

class GameRepository(private val context: Context) {

    private val stateKey = stringPreferencesKey("game_state_json")

    suspend fun loadState(): GameState {
        return try {
            val prefs = context.gameDataStore.data.first()
            val raw = prefs[stateKey] ?: return HeroCatalog.createDefaultState()
            deserialize(raw)
        } catch (_: Exception) {
            HeroCatalog.createDefaultState()
        }
    }

    suspend fun saveState(state: GameState) {
        try {
            val json = serialize(state)
            context.gameDataStore.edit { prefs ->
                prefs[stateKey] = json
            }
        } catch (_: Exception) {
            // Silently ignore transient IO error in demo loop
        }
    }

    suspend fun clearState() {
        context.gameDataStore.edit { prefs ->
            prefs.remove(stateKey)
        }
    }

    private fun serialize(state: GameState): String {
        val root = JSONObject().apply {
            put("scrap", state.scrap)
            put("ceramite", state.ceramite)
            put("fuel", state.fuel)
            put("voidCrystals", state.voidCrystals)
            put("warrantEssence", state.warrantEssence)
            put("pullTickets", state.pullTickets)
            put("geneSamples", state.geneSamples)
            put("forgedOrangeGear", state.forgedOrangeGear)
            put("starforgeStones", state.starforgeStones)
            put("equipGachaPity", state.equipGachaPity)
            if (state.customTemptressUri != null) {
                put("customTemptressUri", state.customTemptressUri)
            }
            put("morale", state.morale)
            put("campaignStage", state.campaignStage)
            put("selectedPlanetId", state.selectedPlanetId)
            put("fleetDurability", state.fleetDurability)
            put("allianceAidClaimed", state.allianceAidClaimed)
            put("allianceLootCount", state.allianceLootCount)
            put("primeTimeSiegeActive", state.primeTimeSiegeActive)
            put("autoServitorOwned", state.autoServitorOwned)
            put("autoServitorRentUntilMs", state.autoServitorRentUntilMs)
            put("firstChargeBought", state.firstChargeBought)
            put("goldenAquilaSkinOwned", state.goldenAquilaSkinOwned)
            put("totalSimulatedSpendRmb", state.totalSimulatedSpendRmb)
            put("gachaPityCount", state.gachaPityCount)
            put("serverDay", state.serverDay)
            put("firstStarUpTriggered", state.firstStarUpTriggered)
            put("lastSavedMs", System.currentTimeMillis())

            val eqArr = JSONArray()
            state.equipments.forEach { eq ->
                eqArr.put(JSONObject().apply {
                    put("uid", eq.uid)
                    put("name", eq.name)
                    put("slot", eq.slot.name)
                    put("rarity", eq.rarity.name)
                    if (eq.set != null) put("set", eq.set.name)
                    put("level", eq.level)
                    if (eq.specialEffectLabel != null) put("specialEffectLabel", eq.specialEffectLabel)
                    if (eq.equippedHeroId != null) put("equippedHeroId", eq.equippedHeroId)
                    val afArr = JSONArray()
                    eq.affixes.forEach { af ->
                        afArr.put(JSONObject().apply {
                            put("stat", af.stat.name)
                            put("value", af.value.toDouble())
                        })
                    }
                    put("affixes", afArr)
                })
            }
            put("equipments", eqArr)

            val uniObj = JSONObject()
            state.universalShards.forEach { (r, count) -> uniObj.put(r.name, count) }
            put("universalShards", uniObj)

            val heroesObj = JSONObject()
            state.heroes.forEach { (id, hero) ->
                heroesObj.put(id, JSONObject().apply {
                    put("owned", hero.owned)
                    put("star", hero.star)
                    put("shards", hero.shards)
                    put("weaponLevel", hero.weaponLevel)
                    put("equippedOrangeGear", hero.equippedOrangeGear)
                    if (hero.customPortraitUri != null) {
                        put("customPortraitUri", hero.customPortraitUri)
                    }
                })
            }
            put("heroes", heroesObj)

            val cabinsObj = JSONObject()
            state.cabins.forEach { (type, cabin) ->
                cabinsObj.put(type.name, JSONObject().apply {
                    put("level", cabin.level)
                    if (cabin.assignedHeroId != null) {
                        put("assignedHeroId", cabin.assignedHeroId)
                    }
                })
            }
            put("cabins", cabinsObj)

            val squadArr = JSONArray()
            state.squadSlots.forEach { slot -> squadArr.put(slot ?: JSONObject.NULL) }
            put("squadSlots", squadArr)

            val planetStagesObj = JSONObject()
            state.planetStages.forEach { (pid, stg) -> planetStagesObj.put(pid, stg) }
            put("planetStages", planetStagesObj)

            val killsObj = JSONObject()
            state.enemyKills.forEach { (eid, cnt) -> killsObj.put(eid, cnt) }
            put("enemyKills", killsObj)

            val bestiaryClaimedArr = JSONArray()
            state.claimedBestiaryRewards.forEach { bestiaryClaimedArr.put(it) }
            put("claimedBestiaryRewards", bestiaryClaimedArr)

            val bpArr = JSONArray()
            state.battlePassClaimedStages.forEach { bpArr.put(it) }
            put("battlePassClaimedStages", bpArr)

            val purchasedArr = JSONArray()
            state.purchasedOfferIds.forEach { purchasedArr.put(it) }
            put("purchasedOfferIds", purchasedArr)

            val nodesArr = JSONArray()
            state.sectorNodes.forEach { node ->
                nodesArr.put(JSONObject().apply {
                    put("id", node.id)
                    put("currentGarrison", node.currentGarrison)
                    put("captured", node.captured)
                })
            }
            put("sectorNodes", nodesArr)

            state.activePopup?.let { p ->
                put("activePopup", JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("subtitle", p.subtitle)
                    put("triggerReason", p.triggerReason)
                    put("heroId", p.heroId)
                    put("shardsReward", p.shardsReward)
                    put("crystalsReward", p.crystalsReward)
                    put("priceRmb", p.priceRmb)
                    put("expiresAtMs", p.expiresAtMs)
                    put("triggerType", p.triggerType.name)
                    put("rewardKind", p.rewardKind.name)
                    put("rebateLabel", p.rebateLabel)
                    put("stonesReward", p.stonesReward)
                })
            }
        }
        return root.toString()
    }

    /**
     * Backward-compatible deserialization: safely merges older v1/v2 saves with
     * all 30 heroes, 8 planets, 30-enemy bestiary, 8-slot equipments, starforgeStones,
     * and customTemptressUri.
     */
    private fun deserialize(raw: String): GameState {
        val default = HeroCatalog.createDefaultState()
        val root = JSONObject(raw)
        val now = System.currentTimeMillis()

        val heroesMap = default.heroes.toMutableMap()
        root.optJSONObject("heroes")?.let { hObj ->
            HeroesData.allHeroes.forEach { t ->
                hObj.optJSONObject(t.id)?.let { item ->
                    heroesMap[t.id] = HeroInstance(
                        id = t.id,
                        owned = item.optBoolean("owned", false),
                        star = item.optInt("star", t.rarity.initialStar).coerceIn(1, 10),
                        shards = item.optInt("shards", 0),
                        weaponLevel = item.optInt("weaponLevel", 0),
                        equippedOrangeGear = item.optInt("equippedOrangeGear", 0),
                        customPortraitUri = item.optString("customPortraitUri", "").ifBlank { null }
                    )
                }
            }
        }

        // Safely deserialize 8-slot equipments (or seed starter equipment if migrating from older save)
        val equipmentsList = if (root.has("equipments")) {
            val list = mutableListOf<EquipmentItem>()
            root.optJSONArray("equipments")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val slot = runCatching { EquipSlot.valueOf(o.optString("slot")) }.getOrNull() ?: continue
                    val rarity = runCatching { EquipRarity.valueOf(o.optString("rarity")) }.getOrNull() ?: continue
                    val setName = o.optString("set", "")
                    val eqSet = if (setName.isNotBlank()) runCatching { EquipSet.valueOf(setName) }.getOrNull() else null
                    val affixes = mutableListOf<EquipAffix>()
                    o.optJSONArray("affixes")?.let { aArr ->
                        for (j in 0 until aArr.length()) {
                            val ao = aArr.optJSONObject(j) ?: continue
                            val stat = runCatching { AffixStat.valueOf(ao.optString("stat")) }.getOrNull() ?: continue
                            affixes.add(EquipAffix(stat, ao.optDouble("value", 0.0).toFloat()))
                        }
                    }
                    list.add(
                        EquipmentItem(
                            uid = o.optString("uid", "eq_migrated_$i"),
                            name = o.optString("name", EquipmentData.buildEquipName(slot, rarity, eqSet)),
                            slot = slot,
                            rarity = rarity,
                            set = eqSet,
                            level = o.optInt("level", 1).coerceIn(1, rarity.maxLevel),
                            affixes = affixes,
                            specialEffectLabel = o.optString("specialEffectLabel", "").ifBlank { null },
                            equippedHeroId = o.optString("equippedHeroId", "").ifBlank { null }
                        )
                    )
                }
            }
            list
        } else {
            default.equipments
        }

        val cabinsMap = default.cabins.toMutableMap()
        root.optJSONObject("cabins")?.let { cObj ->
            CabinType.entries.forEach { type ->
                cObj.optJSONObject(type.name)?.let { item ->
                    cabinsMap[type] = CabinState(
                        type = type,
                        level = item.optInt("level", 1).coerceAtLeast(1),
                        assignedHeroId = item.optString("assignedHeroId", "").ifBlank { null }
                    )
                }
            }
        }

        val squadSlots = MutableList<String?>(5) { idx -> default.squadSlots.getOrNull(idx) }
        root.optJSONArray("squadSlots")?.let { arr ->
            for (i in 0 until minOf(5, arr.length())) {
                val id = if (arr.isNull(i)) null else arr.optString(i).ifBlank { null }
                squadSlots[i] = if (id != null && HeroesData.byId.containsKey(id)) id else null
            }
        }

        val uniMap = default.universalShards.toMutableMap()
        root.optJSONObject("universalShards")?.let { uObj ->
            HeroRarity.entries.forEach { r ->
                if (uObj.has(r.name)) uniMap[r] = uObj.optInt(r.name, 0).coerceAtLeast(0)
            }
        }

        val planetStages = PlanetsData.defaultPlanetStages().toMutableMap()
        root.optJSONObject("planetStages")?.let { pObj ->
            PlanetsData.allPlanets.forEach { p ->
                if (pObj.has(p.id)) {
                    planetStages[p.id] = pObj.optInt(p.id, 1).coerceAtLeast(1)
                }
            }
        }

        val killsMap = default.enemyKills.toMutableMap()
        root.optJSONObject("enemyKills")?.let { kObj ->
            EnemiesData.allEnemies.forEach { e ->
                if (kObj.has(e.id)) killsMap[e.id] = kObj.optInt(e.id, 0).coerceAtLeast(0)
            }
        }

        val claimedBestiary = mutableSetOf<String>()
        root.optJSONArray("claimedBestiaryRewards")?.let { arr ->
            for (i in 0 until arr.length()) claimedBestiary.add(arr.optString(i))
        }

        val bpSet = mutableSetOf<Int>()
        root.optJSONArray("battlePassClaimedStages")?.let { arr ->
            for (i in 0 until arr.length()) bpSet.add(arr.optInt(i))
        }

        val purchasedSet = mutableSetOf<String>()
        root.optJSONArray("purchasedOfferIds")?.let { arr ->
            for (i in 0 until arr.length()) purchasedSet.add(arr.optString(i))
        }

        val savedNodesById = mutableMapOf<String, Pair<Int, Boolean>>()
        root.optJSONArray("sectorNodes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                savedNodesById[obj.optString("id")] =
                    obj.optInt("currentGarrison", 0) to obj.optBoolean("captured", false)
            }
        }
        val mergedNodes: List<SectorNode> = HeroCatalog.initialSectorNodes().map { node ->
            val saved = savedNodesById[node.id]
            if (saved != null) {
                node.copy(
                    currentGarrison = saved.first.coerceIn(0, node.maxGarrison),
                    captured = saved.second
                )
            } else node
        }

        val activePopup = root.optJSONObject("activePopup")?.let { p ->
            val exp = p.optLong("expiresAtMs", 0L)
            if (exp > now) {
                val tType = runCatching { TemptationTriggerType.valueOf(p.optString("triggerType")) }
                    .getOrDefault(TemptationTriggerType.HERO_STAR_UP)
                val rKind = runCatching { TemptationRewardKind.valueOf(p.optString("rewardKind")) }
                    .getOrDefault(TemptationRewardKind.HERO_SHARDS_PACK)
                FlashOfferPopup(
                    id = p.optString("id"),
                    title = p.optString("title"),
                    subtitle = p.optString("subtitle"),
                    triggerReason = p.optString("triggerReason"),
                    heroId = p.optString("heroId"),
                    shardsReward = p.optInt("shardsReward"),
                    crystalsReward = p.optInt("crystalsReward"),
                    priceRmb = p.optInt("priceRmb"),
                    expiresAtMs = exp,
                    triggerType = tType,
                    rewardKind = rKind,
                    rebateLabel = p.optString("rebateLabel", "限时 800% 返利"),
                    stonesReward = p.optLong("stonesReward", 1500L)
                )
            } else null
        }

        val selectedPlanet = root.optString("selectedPlanetId", default.selectedPlanetId)
            .takeIf { PlanetsData.byId.containsKey(it) } ?: default.selectedPlanetId

        return GameState(
            scrap = root.optLong("scrap", default.scrap),
            ceramite = root.optLong("ceramite", default.ceramite),
            fuel = root.optLong("fuel", default.fuel),
            voidCrystals = root.optLong("voidCrystals", default.voidCrystals),
            warrantEssence = root.optLong("warrantEssence", default.warrantEssence),
            pullTickets = root.optInt("pullTickets", default.pullTickets),
            geneSamples = root.optLong("geneSamples", default.geneSamples),
            forgedOrangeGear = root.optInt("forgedOrangeGear", default.forgedOrangeGear),
            starforgeStones = root.optLong("starforgeStones", default.starforgeStones),
            equipments = equipmentsList,
            equipGachaPity = root.optInt("equipGachaPity", 0),
            customTemptressUri = root.optString("customTemptressUri", "").ifBlank { null },
            morale = root.optInt("morale", default.morale),
            universalShards = uniMap,
            heroes = heroesMap,
            cabins = cabinsMap,
            squadSlots = squadSlots,
            campaignStage = root.optInt("campaignStage", 1).coerceAtLeast(1),
            selectedPlanetId = selectedPlanet,
            planetStages = planetStages,
            enemyKills = killsMap,
            claimedBestiaryRewards = claimedBestiary,
            fleetDurability = root.optInt("fleetDurability", 2000).coerceIn(0, 2000),
            sectorNodes = mergedNodes,
            allianceAidClaimed = root.optBoolean("allianceAidClaimed", false),
            allianceLootCount = root.optInt("allianceLootCount", 3),
            primeTimeSiegeActive = root.optBoolean("primeTimeSiegeActive", true),
            autoServitorOwned = root.optBoolean("autoServitorOwned", false),
            autoServitorRentUntilMs = root.optLong("autoServitorRentUntilMs", 0L),
            firstChargeBought = root.optBoolean("firstChargeBought", false),
            goldenAquilaSkinOwned = root.optBoolean("goldenAquilaSkinOwned", false),
            totalSimulatedSpendRmb = root.optInt("totalSimulatedSpendRmb", 0),
            gachaPityCount = root.optInt("gachaPityCount", 0),
            serverDay = root.optInt("serverDay", 1),
            battlePassClaimedStages = bpSet,
            firstStarUpTriggered = root.optBoolean("firstStarUpTriggered", false),
            activePopup = activePopup,
            purchasedOfferIds = purchasedSet,
            lastSavedMs = root.optLong("lastSavedMs", now),
            nowMs = now
        )
    }
}
