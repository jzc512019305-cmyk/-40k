package com.example.game.data

import com.example.game.model.SectorNode
import com.example.game.model.SlgFaction

/**
 * Three-tier progressive Star Sector SLG starmap data:
 * - Sector 1: 边境碎星带 (7 nodes) — unlocked by default
 * - Sector 2: 铁幕工业星域 (12 nodes) — unlocked after conquering all 7 nodes of Sector 1
 * - Sector 3: 黄金王座外环 (18 nodes, incl. Lv.30 苍穹星枢 500 pts) — unlocked after conquering all 12 nodes of Sector 2
 */
object SectorMapData {

    data class SectorMeta(
        val id: Int,
        val name: String,
        val subtitle: String,
        val nodeCount: Int,
        val unlockRule: String,
        val rewardHint: String
    )

    val sectors: List<SectorMeta> = listOf(
        SectorMeta(
            id = 1,
            name = "第一星区 · 边境碎星带",
            subtitle = "7大据点 · 五方势力初遇争夺",
            nodeCount = 7,
            unlockRule = "默认开放",
            rewardHint = "虚空晶 / 军功箱 / 解锁第二星区"
        ),
        SectorMeta(
            id = 2,
            name = "第二星区 · 铁幕工业星域",
            subtitle = "12大工业星港 · 财团与混沌全面混战",
            nodeCount = 12,
            unlockRule = "完全占领第一星区全部 7 个据点解锁",
            rewardHint = "高额商盟功勋 / 橙红装备箱 / 强化石"
        ),
        SectorMeta(
            id = 3,
            name = "第三星区 · 黄金王座外环",
            subtitle = "18座高阶要塞 · 含30级【苍穹星枢 500分】",
            nodeCount = 18,
            unlockRule = "完全占领第二星区全部 12 个据点解锁",
            rewardHint = "红/炫彩神装碎片 / 顶级联盟分红"
        )
    )

    fun initialAllSectorNodes(): List<SectorNode> = sector1Nodes() + sector2Nodes() + sector3Nodes()

    fun sector1Nodes(): List<SectorNode> = listOf(
        SectorNode("s1_base", "东境前哨星港", 1, 1, 25, 600, 600, SlgFaction.PLAYER_ALLIANCE, false, 0.16f, 0.82f, listOf("s1_dock", "s1_ork_e")),
        SectorNode("s1_ork_e", "废铁绿皮前哨", 1, 2, 30, 520, 420, SlgFaction.NPC_ORKS, false, 0.82f, 0.80f, listOf("s1_base", "s1_foundry")),
        SectorNode("s1_dock", "3号废铁船坞", 1, 3, 45, 760, 640, SlgFaction.NPC_ORKS, false, 0.24f, 0.56f, listOf("s1_base", "s1_relay_w", "s1_citadel")),
        SectorNode("s1_foundry", "黄铜干船坞", 1, 4, 50, 820, 740, SlgFaction.RIVAL_GUILD_A, false, 0.76f, 0.56f, listOf("s1_ork_e", "s1_relay_e", "s1_citadel")),
        SectorNode("s1_relay_w", "7级裂隙站·霜穹", 1, 7, 85, 1150, 980, SlgFaction.RIVAL_GUILD_B, false, 0.26f, 0.30f, listOf("s1_dock", "s1_citadel")),
        SectorNode("s1_relay_e", "7级裂隙站·赤炉", 1, 7, 85, 1150, 1020, SlgFaction.NPC_CHAOS, false, 0.74f, 0.30f, listOf("s1_foundry", "s1_citadel")),
        SectorNode("s1_citadel", "15级·圣山星堡", 1, 15, 200, 2200, 2200, SlgFaction.NPC_CHAOS, true, 0.50f, 0.15f, listOf("s1_dock", "s1_foundry", "s1_relay_w", "s1_relay_e"))
    )

    fun sector2Nodes(): List<SectorNode> = listOf(
        SectorNode("s2_gate_s", "铁幕南境跃迁口", 2, 8, 60, 1000, 1000, SlgFaction.PLAYER_ALLIANCE, false, 0.50f, 0.90f, listOf("s2_mine_w", "s2_mine_e")),
        SectorNode("s2_mine_w", "黑铁采掘环·西", 2, 9, 70, 1100, 950, SlgFaction.NPC_ORKS, false, 0.20f, 0.78f, listOf("s2_gate_s", "s2_forge_w", "s2_hub_c")),
        SectorNode("s2_mine_e", "硫磺炼油台·东", 2, 9, 70, 1100, 960, SlgFaction.RIVAL_GUILD_A, false, 0.80f, 0.78f, listOf("s2_gate_s", "s2_forge_e", "s2_hub_c")),
        SectorNode("s2_forge_w", "齿轮装配坞", 2, 11, 90, 1350, 1180, SlgFaction.RIVAL_GUILD_A, false, 0.14f, 0.56f, listOf("s2_mine_w", "s2_vault_w", "s2_hub_c")),
        SectorNode("s2_hub_c", "铁幕中央转运枢", 2, 12, 120, 1600, 1450, SlgFaction.RIVAL_GUILD_B, false, 0.50f, 0.62f, listOf("s2_mine_w", "s2_mine_e", "s2_forge_w", "s2_forge_e", "s2_citadel_2")),
        SectorNode("s2_forge_e", "熔岩铸造舰台", 2, 11, 90, 1350, 1240, SlgFaction.NPC_ORKS, false, 0.86f, 0.56f, listOf("s2_mine_e", "s2_vault_e", "s2_hub_c")),
        SectorNode("s2_vault_w", "暗影走私星库", 2, 14, 130, 1750, 1550, SlgFaction.RIVAL_GUILD_B, false, 0.20f, 0.36f, listOf("s2_forge_w", "s2_bastion_w", "s2_citadel_2")),
        SectorNode("s2_vault_e", "血锈要塞船坞", 2, 14, 130, 1750, 1620, SlgFaction.NPC_CHAOS, false, 0.80f, 0.36f, listOf("s2_forge_e", "s2_bastion_e", "s2_citadel_2")),
        SectorNode("s2_bastion_w", "16级·机魂壁垒西", 2, 16, 150, 2100, 1950, SlgFaction.RIVAL_GUILD_A, false, 0.28f, 0.18f, listOf("s2_vault_w", "s2_citadel_2", "s2_spire")),
        SectorNode("s2_bastion_e", "16级·猩红裂口东", 2, 16, 150, 2100, 2000, SlgFaction.NPC_CHAOS, false, 0.72f, 0.18f, listOf("s2_vault_e", "s2_citadel_2", "s2_spire")),
        SectorNode("s2_citadel_2", "18级·铁幕中枢垒", 2, 18, 220, 2600, 2400, SlgFaction.NPC_CHAOS, false, 0.50f, 0.38f, listOf("s2_hub_c", "s2_vault_w", "s2_vault_e", "s2_bastion_w", "s2_bastion_e", "s2_spire")),
        SectorNode("s2_spire", "22级·泰坦铸星核心", 2, 22, 320, 3400, 3400, SlgFaction.NPC_CHAOS, true, 0.50f, 0.09f, listOf("s2_bastion_w", "s2_bastion_e", "s2_citadel_2"))
    )

    fun sector3Nodes(): List<SectorNode> = listOf(
        SectorNode("s3_entry", "黄金外环桥头堡", 3, 16, 110, 1800, 1800, SlgFaction.PLAYER_ALLIANCE, false, 0.50f, 0.92f, listOf("s3_w1", "s3_e1", "s3_c1")),
        SectorNode("s3_w1", "金鹰外港·左翼", 3, 18, 120, 1950, 1800, SlgFaction.RIVAL_GUILD_A, false, 0.22f, 0.85f, listOf("s3_entry", "s3_w2", "s3_c1")),
        SectorNode("s3_e1", "星舰墓场·右翼", 3, 18, 120, 1950, 1780, SlgFaction.NPC_ORKS, false, 0.78f, 0.85f, listOf("s3_entry", "s3_e2", "s3_c1")),
        SectorNode("s3_c1", "星敕海关总署", 3, 19, 140, 2100, 1950, SlgFaction.RIVAL_GUILD_B, false, 0.50f, 0.75f, listOf("s3_entry", "s3_w1", "s3_e1", "s3_w2", "s3_e2", "s3_c2")),
        SectorNode("s3_w2", "陶钢圣殿船坞", 3, 20, 150, 2300, 2100, SlgFaction.RIVAL_GUILD_A, false, 0.14f, 0.68f, listOf("s3_w1", "s3_c1", "s3_w3")),
        SectorNode("s3_e2", "绿皮巨兽拆解厂", 3, 20, 150, 2300, 2150, SlgFaction.NPC_ORKS, false, 0.86f, 0.68f, listOf("s3_e1", "s3_c1", "s3_e3")),
        SectorNode("s3_w3", "暗影星贼密港", 3, 21, 165, 2500, 2350, SlgFaction.RIVAL_GUILD_B, false, 0.24f, 0.54f, listOf("s3_w2", "s3_c2", "s3_w4")),
        SectorNode("s3_c2", "外环星轨中继塔", 3, 22, 180, 2700, 2550, SlgFaction.NPC_CHAOS, false, 0.50f, 0.57f, listOf("s3_c1", "s3_w3", "s3_e3", "s3_c3")),
        SectorNode("s3_e3", "赤红折跃锚点", 3, 21, 165, 2500, 2400, SlgFaction.NPC_CHAOS, false, 0.76f, 0.54f, listOf("s3_e2", "s3_c2", "s3_e4")),
        SectorNode("s3_w4", "24级·齿轮军械库", 3, 24, 200, 2900, 2700, SlgFaction.RIVAL_GUILD_A, false, 0.14f, 0.40f, listOf("s3_w3", "s3_w5", "s3_c3")),
        SectorNode("s3_e4", "24级·狂怒血祭坛", 3, 24, 200, 2900, 2800, SlgFaction.NPC_CHAOS, false, 0.86f, 0.40f, listOf("s3_e3", "s3_e5", "s3_c3")),
        SectorNode("s3_c3", "25级·王座御道关", 3, 25, 240, 3200, 3000, SlgFaction.RIVAL_GUILD_B, false, 0.50f, 0.40f, listOf("s3_c2", "s3_w4", "s3_e4", "s3_guard_w", "s3_guard_e", "s3_throne")),
        SectorNode("s3_w5", "26级·霜星防御阵", 3, 26, 250, 3400, 3200, SlgFaction.RIVAL_GUILD_B, false, 0.22f, 0.25f, listOf("s3_w4", "s3_guard_w", "s3_n_w")),
        SectorNode("s3_e5", "26级·瘟疫星环堡", 3, 26, 250, 3400, 3250, SlgFaction.NPC_CHAOS, false, 0.78f, 0.25f, listOf("s3_e4", "s3_guard_e", "s3_n_e")),
        SectorNode("s3_guard_w", "27级·金座左卫垒", 3, 27, 280, 3800, 3600, SlgFaction.RIVAL_GUILD_A, false, 0.36f, 0.24f, listOf("s3_c3", "s3_w5", "s3_throne")),
        SectorNode("s3_guard_e", "27级·金座右卫垒", 3, 27, 280, 3800, 3650, SlgFaction.NPC_CHAOS, false, 0.64f, 0.24f, listOf("s3_c3", "s3_e5", "s3_throne")),
        SectorNode("s3_n_w", "28级·星穹北辰哨", 3, 28, 300, 4100, 3900, SlgFaction.RIVAL_GUILD_B, false, 0.30f, 0.11f, listOf("s3_w5", "s3_throne")),
        SectorNode("s3_n_e", "28级·虚空终焉哨", 3, 28, 300, 4100, 4000, SlgFaction.NPC_CHAOS, false, 0.70f, 0.11f, listOf("s3_e5", "s3_throne")),
        SectorNode("s3_throne", "30级·苍穹星枢", 3, 30, 500, 5500, 5500, SlgFaction.NPC_CHAOS, true, 0.50f, 0.12f, listOf("s3_c3", "s3_guard_w", "s3_guard_e", "s3_n_w", "s3_n_e"))
    ).take(18).let { list ->
        // Ensure exact 18 nodes including s3_throne (remove s3_n_w and keep clean connectivity)
        val withoutNw = listOf(
            SectorNode("s3_entry", "黄金外环桥头堡", 3, 16, 110, 1800, 1800, SlgFaction.PLAYER_ALLIANCE, false, 0.50f, 0.92f, listOf("s3_w1", "s3_e1", "s3_c1")),
            SectorNode("s3_w1", "金鹰外港·左翼", 3, 18, 120, 1950, 1800, SlgFaction.RIVAL_GUILD_A, false, 0.22f, 0.85f, listOf("s3_entry", "s3_w2", "s3_c1")),
            SectorNode("s3_e1", "星舰墓场·右翼", 3, 18, 120, 1950, 1780, SlgFaction.NPC_ORKS, false, 0.78f, 0.85f, listOf("s3_entry", "s3_e2", "s3_c1")),
            SectorNode("s3_c1", "星敕海关总署", 3, 19, 140, 2100, 1950, SlgFaction.RIVAL_GUILD_B, false, 0.50f, 0.75f, listOf("s3_entry", "s3_w1", "s3_e1", "s3_w2", "s3_e2", "s3_c2")),
            SectorNode("s3_w2", "陶钢圣殿船坞", 3, 20, 150, 2300, 2100, SlgFaction.RIVAL_GUILD_A, false, 0.14f, 0.67f, listOf("s3_w1", "s3_c1", "s3_w3")),
            SectorNode("s3_e2", "绿皮巨兽拆解厂", 3, 20, 150, 2300, 2150, SlgFaction.NPC_ORKS, false, 0.86f, 0.67f, listOf("s3_e1", "s3_c1", "s3_e3")),
            SectorNode("s3_w3", "暗影星贼密港", 3, 21, 165, 2500, 2350, SlgFaction.RIVAL_GUILD_B, false, 0.24f, 0.53f, listOf("s3_w2", "s3_c2", "s3_w4")),
            SectorNode("s3_c2", "外环星轨中继塔", 3, 22, 180, 2700, 2550, SlgFaction.NPC_CHAOS, false, 0.50f, 0.56f, listOf("s3_c1", "s3_w3", "s3_e3", "s3_c3")),
            SectorNode("s3_e3", "赤红折跃锚点", 3, 21, 165, 2500, 2400, SlgFaction.NPC_CHAOS, false, 0.76f, 0.53f, listOf("s3_e2", "s3_c2", "s3_e4")),
            SectorNode("s3_w4", "24级·齿轮军械库", 3, 24, 200, 2900, 2700, SlgFaction.RIVAL_GUILD_A, false, 0.14f, 0.39f, listOf("s3_w3", "s3_w5", "s3_c3")),
            SectorNode("s3_e4", "24级·狂怒血祭坛", 3, 24, 200, 2900, 2800, SlgFaction.NPC_CHAOS, false, 0.86f, 0.39f, listOf("s3_e3", "s3_e5", "s3_c3")),
            SectorNode("s3_c3", "25级·王座御道关", 3, 25, 240, 3200, 3000, SlgFaction.RIVAL_GUILD_B, false, 0.50f, 0.39f, listOf("s3_c2", "s3_w4", "s3_e4", "s3_guard_w", "s3_guard_e", "s3_throne")),
            SectorNode("s3_w5", "26级·霜星防御阵", 3, 26, 250, 3400, 3200, SlgFaction.RIVAL_GUILD_B, false, 0.20f, 0.22f, listOf("s3_w4", "s3_guard_w", "s3_throne")),
            SectorNode("s3_e5", "26级·瘟疫星环堡", 3, 26, 250, 3400, 3250, SlgFaction.NPC_CHAOS, false, 0.80f, 0.22f, listOf("s3_e4", "s3_guard_e", "s3_throne")),
            SectorNode("s3_guard_w", "27级·金座左卫垒", 3, 27, 280, 3800, 3600, SlgFaction.RIVAL_GUILD_A, false, 0.34f, 0.26f, listOf("s3_c3", "s3_w5", "s3_throne")),
            SectorNode("s3_guard_e", "27级·金座右卫垒", 3, 27, 280, 3800, 3650, SlgFaction.NPC_CHAOS, false, 0.66f, 0.26f, listOf("s3_c3", "s3_e5", "s3_throne")),
            SectorNode("s3_north", "28级·星穹终焉哨", 3, 28, 320, 4200, 4100, SlgFaction.NPC_CHAOS, false, 0.50f, 0.06f, listOf("s3_w5", "s3_e5", "s3_throne")),
            SectorNode("s3_throne", "30级·苍穹星枢", 3, 30, 500, 5500, 5500, SlgFaction.NPC_CHAOS, true, 0.50f, 0.16f, listOf("s3_c3", "s3_w5", "s3_e5", "s3_guard_w", "s3_guard_e", "s3_north"))
        )
        withoutNw
    }
}
