package com.example.game.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.AffixStat
import com.example.game.model.CabinState
import com.example.game.model.CabinType
import com.example.game.model.ChestType
import com.example.game.model.EquipAffix
import com.example.game.model.EquipRarity
import com.example.game.model.EquipSet
import com.example.game.model.EquipSlot
import com.example.game.model.EquipmentItem
import com.example.game.model.FlashOfferPopup
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.SectorBattleLog
import com.example.game.model.SectorNode
import com.example.game.model.SlgFaction
import com.example.game.model.TemptationRewardKind
import com.example.game.model.TemptationTriggerType
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.gameDataStore by preferencesDataStore(name = "star_warrant_save_v1")

class GameRepository(private val context: Context) {

    private val stateKey = stringPreferencesKey("game_state_json")

    suspend fun loadState(): GameState {
        val artPaths = ArtStorageManager.listSavedArtKeys(context)
        val loaded = try {
            val prefs = context.gameDataStore.data.first()
            val raw = prefs[stateKey] ?: return HeroCatalog.createDefaultState().copy(customArtPaths = artPaths)
            deserialize(raw)
        } catch (_: Exception) {
            HeroCatalog.createDefaultState()
        }
        // Merge binary disk art storage into heroes & Lilith seamlessly
        val mergedHeroes = loaded.heroes.mapValues { (id, inst) ->
            val diskPath = artPaths["hero_$id"]
            if (diskPath != null) inst.copy(customPortraitUri = diskPath) else inst
        }
        val mergedLilith = artPaths[PortraitPromptsData.LILITH_ART_KEY] ?: loaded.customTemptressUri
        val mergedArtPaths = loaded.customArtPaths + artPaths
        return loaded.copy(
            heroes = mergedHeroes,
            customTemptressUri = mergedLilith,
            customArtPaths = mergedArtPaths
        )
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
            put("starch", state.starch)
            put("voidCrystals", state.voidCrystals)
            put("warrantEssence", state.warrantEssence)
            put("pullTickets", state.pullTickets)
            put("equipPullTickets", state.equipPullTickets)
            put("geneSamples", state.geneSamples)
            put("starforgeStones", state.starforgeStones)
            put("equipGachaPity", state.equipGachaPity)
            if (state.customTemptressUri != null) {
                put("customTemptressUri", state.customTemptressUri)
            }
            // Turn 5: Custom Gemini Key, Warp Sweep, Fleet Ships & Skins
            put("customGeminiApiKey", state.customGeminiApiKey)
            put("warpPrivilegeOwned", state.warpPrivilegeOwned)
            put("sweepTickets", state.sweepTickets)
            put("dailyCrystalSweepBought", state.dailyCrystalSweepBought)
            put("activeShipId", state.activeShipId)
            if (state.activeSkinId != null) put("activeSkinId", state.activeSkinId)
            val ownedShipsArr = JSONArray()
            state.ownedShipIds.forEach { ownedShipsArr.put(it) }
            put("ownedShipIds", ownedShipsArr)
            val ownedSkinsArr = JSONArray()
            state.ownedSkinIds.forEach { ownedSkinsArr.put(it) }
            put("ownedSkinIds", ownedSkinsArr)
            // Turn 7: Real Flagship Photo Preferences & Custom Art URLs
            put("shipDisplayPreferSkin", state.shipDisplayPreferSkin)
            put("shipPhotoScale", state.shipPhotoScale.toDouble())
            put("shipBlackBlendEnabled", state.shipBlackBlendEnabled)
            val customUrlObj = JSONObject()
            state.customArtPaths.forEach { (k, v) ->
                if (v.startsWith("http://") || v.startsWith("https://")) {
                    customUrlObj.put(k, v)
                }
            }
            put("customArtUrls", customUrlObj)
            // Manpower & Forge Auto
            put("manpower", state.manpower)
            put("permanentManpowerBonus", state.permanentManpowerBonus)
            put("manpowerRegenAccSec", state.manpowerRegenAccSec)
            put("recruitmentOrders", state.recruitmentOrders)
            put("dailyScrapRecruitCount", state.dailyScrapRecruitCount)
            put("dailyCrystalRecruitCount", state.dailyCrystalRecruitCount)
            put("autoForgeMonthCardOwned", state.autoForgeMonthCardOwned)
            put("autoForgeEnabled", state.autoForgeEnabled)
            put("autoSmeltBelowRarity", state.autoSmeltBelowRarity.name)

            put("morale", state.morale)
            put("campaignStage", state.campaignStage)
            put("selectedPlanetId", state.selectedPlanetId)
            put("fleetDurability", state.fleetDurability)
            put("unlockedSectorMax", state.unlockedSectorMax)
            put("selectedSector", state.selectedSector)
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

            val chestsObj = JSONObject()
            state.chests.forEach { (cType, cnt) -> if (cnt > 0) chestsObj.put(cType.name, cnt) }
            put("chests", chestsObj)

            val milestoneArr = JSONArray()
            state.claimedPlanetMilestones.forEach { milestoneArr.put(it) }
            put("claimedPlanetMilestones", milestoneArr)

            val eqArr = JSONArray()
            state.equipments.forEach { eq ->
                eqArr.put(JSONObject().apply {
                    put("uid", eq.uid)
                    put("name", eq.name)
                    put("slot", eq.slot.name)
                    put("rarity", eq.rarity.name)
                    if (eq.set != null) put("set", eq.set.name)
                    put("level", eq.level)
                    put("locked", eq.locked)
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
                    put("owner", node.owner.name)
                })
            }
            put("sectorNodes", nodesArr)

            val logsArr = JSONArray()
            state.sectorLogs.take(15).forEach { log ->
                logsArr.put(JSONObject().apply {
                    put("id", log.id)
                    put("message", log.message)
                    put("isPlayerAlert", log.isPlayerAlert)
                    put("timestampMs", log.timestampMs)
                })
            }
            put("sectorLogs", logsArr)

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
                    if (p.targetShipOrSkinId != null) put("targetShipOrSkinId", p.targetShipOrSkinId)
                })
            }
        }
        return root.toString()
    }

    /**
     * Backward-compatible deserialization: safely migrates v1/v2/v3 saves into v4
     * (drops legacy forgedOrangeGear / equippedOrangeGear, seeds Manpower, Chests, Milestones, 3-Sector SLG).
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
                        customPortraitUri = item.optString("customPortraitUri", "").ifBlank { null }
                    )
                }
            }
        }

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
                            equippedHeroId = o.optString("equippedHeroId", "").ifBlank { null },
                            locked = o.optBoolean("locked", false)
                        )
                    )
                }
            }
            list
        } else {
            default.equipments
        }

        val chestsMap = if (root.has("chests")) {
            val map = mutableMapOf<ChestType, Int>()
            root.optJSONObject("chests")?.let { cObj ->
                ChestType.entries.forEach { ct ->
                    val cnt = cObj.optInt(ct.name, 0)
                    if (cnt > 0) map[ct] = cnt
                }
            }
            map
        } else {
            default.chests
        }

        val claimedMilestones = mutableSetOf<String>()
        root.optJSONArray("claimedPlanetMilestones")?.let { arr ->
            for (i in 0 until arr.length()) claimedMilestones.add(arr.optString(i))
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

        val savedNodesById = mutableMapOf<String, Pair<Int, SlgFaction>>()
        root.optJSONArray("sectorNodes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val ownerStr = obj.optString("owner", "")
                val owner = if (ownerStr.isNotBlank()) {
                    runCatching { SlgFaction.valueOf(ownerStr) }.getOrNull()
                } else null
                if (owner != null) {
                    savedNodesById[id] = obj.optInt("currentGarrison", 0) to owner
                }
            }
        }
        val mergedNodes: List<SectorNode> = SectorMapData.initialAllSectorNodes().map { node ->
            val saved = savedNodesById[node.id]
            if (saved != null) {
                node.copy(
                    currentGarrison = saved.first.coerceIn(0, node.maxGarrison),
                    owner = saved.second
                )
            } else node
        }

        val loadedLogs = mutableListOf<SectorBattleLog>()
        root.optJSONArray("sectorLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                loadedLogs.add(
                    SectorBattleLog(
                        id = o.optString("id", "log_$i"),
                        message = o.optString("message", ""),
                        isPlayerAlert = o.optBoolean("isPlayerAlert", false),
                        timestampMs = o.optLong("timestampMs", now)
                    )
                )
            }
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
                    stonesReward = p.optLong("stonesReward", 1500L),
                    targetShipOrSkinId = p.optString("targetShipOrSkinId", "").ifBlank { null }
                )
            } else null
        }

        val selectedPlanet = root.optString("selectedPlanetId", default.selectedPlanetId)
            .takeIf { PlanetsData.byId.containsKey(it) } ?: default.selectedPlanetId

        val autoSmelt = runCatching {
            EquipRarity.valueOf(root.optString("autoSmeltBelowRarity", EquipRarity.BLUE.name))
        }.getOrDefault(EquipRarity.BLUE)

        val ownedShips = mutableSetOf("rust_raider")
        root.optJSONArray("ownedShipIds")?.let { arr ->
            for (i in 0 until arr.length()) {
                val sid = arr.optString(i)
                if (ShipsData.shipsById.containsKey(sid)) ownedShips.add(sid)
            }
        }
        val activeShip = root.optString("activeShipId", "rust_raider")
            .takeIf { it in ownedShips } ?: "rust_raider"

        val goldenLegacy = root.optBoolean("goldenAquilaSkinOwned", false)
        val ownedSkins = mutableSetOf<String>()
        root.optJSONArray("ownedSkinIds")?.let { arr ->
            for (i in 0 until arr.length()) {
                val skid = arr.optString(i)
                if (ShipsData.skinsById.containsKey(skid)) ownedSkins.add(skid)
            }
        }
        if (goldenLegacy) ownedSkins.add("golden_aquila")
        val activeSkin = root.optString("activeSkinId", "").ifBlank { null }
            ?.takeIf { it in ownedSkins }
            ?: if (goldenLegacy && !root.has("activeSkinId")) "golden_aquila" else null

        val customUrlMap = mutableMapOf<String, String>()
        root.optJSONObject("customArtUrls")?.let { uObj ->
            val keys = uObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = uObj.optString(k, "").trim()
                if (v.startsWith("http://") || v.startsWith("https://")) {
                    customUrlMap[k] = v
                }
            }
        }

        val maxDurabilityForShip = 2000 + (ShipsData.shipsById[activeShip]?.fleetDurabilityBonus ?: 0)

        return GameState(
            scrap = root.optLong("scrap", default.scrap),
            ceramite = root.optLong("ceramite", default.ceramite),
            fuel = root.optLong("fuel", default.fuel),
            starch = root.optLong("starch", default.starch),
            voidCrystals = root.optLong("voidCrystals", default.voidCrystals),
            warrantEssence = root.optLong("warrantEssence", default.warrantEssence),
            pullTickets = root.optInt("pullTickets", default.pullTickets),
            equipPullTickets = root.optInt("equipPullTickets", default.equipPullTickets),
            geneSamples = root.optLong("geneSamples", default.geneSamples),
            starforgeStones = root.optLong("starforgeStones", default.starforgeStones),
            equipments = equipmentsList,
            equipGachaPity = root.optInt("equipGachaPity", 0),
            customTemptressUri = root.optString("customTemptressUri", "").ifBlank { null },
            customArtPaths = customUrlMap,
            customGeminiApiKey = root.optString("customGeminiApiKey", ""),
            warpPrivilegeOwned = root.optBoolean("warpPrivilegeOwned", false),
            sweepTickets = root.optInt("sweepTickets", default.sweepTickets).coerceAtLeast(0),
            dailyCrystalSweepBought = root.optInt("dailyCrystalSweepBought", 0).coerceAtLeast(0),
            ownedShipIds = ownedShips,
            activeShipId = activeShip,
            ownedSkinIds = ownedSkins,
            activeSkinId = activeSkin,
            shipDisplayPreferSkin = root.optBoolean("shipDisplayPreferSkin", true),
            shipPhotoScale = root.optDouble("shipPhotoScale", 1.0).toFloat().coerceIn(0.70f, 1.20f),
            shipBlackBlendEnabled = root.optBoolean("shipBlackBlendEnabled", true),
            manpower = root.optInt("manpower", default.manpower).coerceAtLeast(0),
            permanentManpowerBonus = root.optInt("permanentManpowerBonus", 0),
            manpowerRegenAccSec = root.optInt("manpowerRegenAccSec", 0),
            recruitmentOrders = root.optInt("recruitmentOrders", default.recruitmentOrders),
            dailyScrapRecruitCount = root.optInt("dailyScrapRecruitCount", 0),
            dailyCrystalRecruitCount = root.optInt("dailyCrystalRecruitCount", 0),
            chests = chestsMap,
            claimedPlanetMilestones = claimedMilestones,
            autoForgeMonthCardOwned = root.optBoolean("autoForgeMonthCardOwned", false),
            autoForgeEnabled = root.optBoolean("autoForgeEnabled", false),
            autoSmeltBelowRarity = autoSmelt,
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
            fleetDurability = root.optInt("fleetDurability", maxDurabilityForShip).coerceIn(0, maxDurabilityForShip),
            sectorNodes = mergedNodes,
            unlockedSectorMax = root.optInt("unlockedSectorMax", 1).coerceIn(1, 3),
            selectedSector = root.optInt("selectedSector", 1).coerceIn(1, 3),
            sectorLogs = if (loadedLogs.isEmpty()) default.sectorLogs else loadedLogs,
            allianceAidClaimed = root.optBoolean("allianceAidClaimed", false),
            allianceLootCount = root.optInt("allianceLootCount", 3),
            primeTimeSiegeActive = root.optBoolean("primeTimeSiegeActive", true),
            autoServitorOwned = root.optBoolean("autoServitorOwned", false),
            autoServitorRentUntilMs = root.optLong("autoServitorRentUntilMs", 0L),
            firstChargeBought = root.optBoolean("firstChargeBought", false),
            goldenAquilaSkinOwned = goldenLegacy || "golden_aquila" in ownedSkins,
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
