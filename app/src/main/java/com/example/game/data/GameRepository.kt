package com.example.game.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.CabinState
import com.example.game.model.CabinType
import com.example.game.model.FlashOfferPopup
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.SectorNode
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
            // Silently ignore transient IO failure in demo loop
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
            put("forgedOrangeGear", state.forgedOrangeGear)
            put("morale", state.morale)
            put("campaignStage", state.campaignStage)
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
                })
            }
        }
        return root.toString()
    }

    private fun deserialize(raw: String): GameState {
        val default = HeroCatalog.createDefaultState()
        val root = JSONObject(raw)
        val now = System.currentTimeMillis()

        val heroesMap = default.heroes.toMutableMap()
        root.optJSONObject("heroes")?.let { hObj ->
            heroesMap.keys.toList().forEach { id ->
                hObj.optJSONObject(id)?.let { item ->
                    heroesMap[id] = HeroInstance(
                        id = id,
                        owned = item.optBoolean("owned", false),
                        star = item.optInt("star", 1).coerceIn(1, 10),
                        shards = item.optInt("shards", 0),
                        weaponLevel = item.optInt("weaponLevel", 0),
                        equippedOrangeGear = item.optInt("equippedOrangeGear", 0),
                        customPortraitUri = item.optString("customPortraitUri", "").ifBlank { null }
                    )
                }
            }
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
                squadSlots[i] = if (arr.isNull(i)) null else arr.optString(i).ifBlank { null }
            }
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
                FlashOfferPopup(
                    id = p.optString("id"),
                    title = p.optString("title"),
                    subtitle = p.optString("subtitle"),
                    triggerReason = p.optString("triggerReason"),
                    heroId = p.optString("heroId"),
                    shardsReward = p.optInt("shardsReward"),
                    crystalsReward = p.optInt("crystalsReward"),
                    priceRmb = p.optInt("priceRmb"),
                    expiresAtMs = exp
                )
            } else null
        }

        return GameState(
            scrap = root.optLong("scrap", default.scrap),
            ceramite = root.optLong("ceramite", default.ceramite),
            fuel = root.optLong("fuel", default.fuel),
            voidCrystals = root.optLong("voidCrystals", default.voidCrystals),
            forgedOrangeGear = root.optInt("forgedOrangeGear", default.forgedOrangeGear),
            morale = root.optInt("morale", default.morale),
            heroes = heroesMap,
            cabins = cabinsMap,
            squadSlots = squadSlots,
            campaignStage = root.optInt("campaignStage", 1).coerceAtLeast(1),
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
