package com.example.game.data

import com.example.game.model.EnemyFaction
import com.example.game.model.EnemyTemplate
import com.example.game.model.EnemyTier
import com.example.game.model.PixelBodyTemplate
import com.example.game.model.PixelUnitConfig
import com.example.game.model.PixelWeaponType

/**
 * Complete 30-Enemy Bestiary Roster: 6 Factions x 5 Progression Tiers.
 */
object EnemiesData {

    val allEnemies: List<EnemyTemplate> = listOf(
        // ==================== 1. 猩红血怒 (高攻吸血 / 狂暴) ====================
        EnemyTemplate(
            "e_blood_1", "血怒狂徒", EnemyFaction.BLOOD_FURY, EnemyTier.MORTAL,
            "狂热邪教徒：高攻冲锋，攻击附带少量吸血",
            1650, 210, 75, 1.08f,
            PixelUnitConfig("e_blood_1", PixelBodyTemplate.HUMAN, PixelWeaponType.CHAINSWORD, "#7D161E", "#2E0C10", "#A67C46", "#FF3B3B", "#B8C0CC")
        ),
        EnemyTemplate(
            "e_blood_2", "放血魔卒", EnemyFaction.BLOOD_FURY, EnemyTier.LESSER,
            "次级血魔：锯齿魔刃撕裂护甲并吸血 18%",
            2200, 265, 95, 1.18f,
            PixelUnitConfig("e_blood_2", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.CHAINSWORD, "#B81D24", "#5C0D12", "#2B0C0E", "#FF4444", "#E63946")
        ),
        EnemyTemplate(
            "e_blood_3", "狂战堕落铁卫", EnemyFaction.BLOOD_FURY, EnemyTier.FALLEN_GUARD,
            "混沌阿斯塔特：血量越低攻速与伤害越狂暴",
            3100, 325, 165, 1.05f,
            PixelUnitConfig("e_blood_3", PixelBodyTemplate.ARMORED, PixelWeaponType.GREAT_AXE, "#8C141C", "#240C10", "#C8A258", "#FF2E3D", "#CBD5E1")
        ),
        EnemyTemplate(
            "e_blood_4", "碎颅铜牛兽", EnemyFaction.BLOOD_FURY, EnemyTier.GREATER,
            "高阶黄铜魔兽：重装践踏造成范围血怒斩击",
            4200, 395, 200, 0.96f,
            PixelUnitConfig("e_blood_4", PixelBodyTemplate.ARMORED, PixelWeaponType.THUNDER_HAMMER, "#9C2420", "#4A2A14", "#E0B85A", "#FF5522", "#E0B85A")
        ),
        EnemyTemplate(
            "e_blood_5", "猩红嗜血大魔", EnemyFaction.BLOOD_FURY, EnemyTier.BOSS_DAEMON,
            "大魔BOSS：双翼狂暴斩杀，血量半数以下攻击翻倍并巨额吸血！",
            6800, 520, 235, 1.12f,
            PixelUnitConfig("e_blood_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.GREAT_AXE, "#A8141E", "#2E080C", "#E0B85A", "#FF2E3D", "#FF5533", hasBossAura = true, hasWings = true)
        ),

        // ==================== 2. 腐朽瘟疫 (高血剧毒 / 减攻) ====================
        EnemyTemplate(
            "e_plague_1", "瘟疫行尸", EnemyFaction.PLAGUE_ROT, EnemyTier.MORTAL,
            "混沌凡人：皮糙肉厚，抓伤附加腐朽剧毒",
            2050, 165, 105, 0.85f,
            PixelUnitConfig("e_plague_1", PixelBodyTemplate.HUMAN, PixelWeaponType.CLAWS, "#556B2F", "#2D381B", "#8F9968", "#A3E635", "#6B7C4B")
        ),
        EnemyTemplate(
            "e_plague_2", "脓包小魔", EnemyFaction.PLAGUE_ROT, EnemyTier.LESSER,
            "次级恶魔：喷溅腐毒降低我方攻击力",
            2650, 210, 125, 0.96f,
            PixelUnitConfig("e_plague_2", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.CLAWS, "#658534", "#364A1C", "#B4CC52", "#84CC16", "#A3E635")
        ),
        EnemyTemplate(
            "e_plague_3", "疫病重甲铁卫", EnemyFaction.PLAGUE_ROT, EnemyTier.FALLEN_GUARD,
            "混沌阿斯塔特：超高护甲与持续剧毒光环",
            3950, 265, 220, 0.86f,
            PixelUnitConfig("e_plague_3", PixelBodyTemplate.ARMORED, PixelWeaponType.SCYTHE, "#4B6131", "#263318", "#9C8448", "#84CC16", "#B4CC52")
        ),
        EnemyTemplate(
            "e_plague_4", "腐翼瘟疫蝇", EnemyFaction.PLAGUE_ROT, EnemyTier.GREATER,
            "高阶恶魔：俯冲散播剧毒孢子并缓慢自愈",
            5100, 330, 195, 1.06f,
            PixelUnitConfig("e_plague_4", PixelBodyTemplate.BUG, PixelWeaponType.CLAWS, "#59782E", "#2C3B17", "#B8A65C", "#A3E635", "#84CC16", hasWings = true)
        ),
        EnemyTemplate(
            "e_plague_5", "万疫大不净魔", EnemyFaction.PLAGUE_ROT, EnemyTier.BOSS_DAEMON,
            "大魔BOSS：巨量血池，释放全屏剧毒迷雾并持续回复自身生命！",
            8600, 425, 265, 0.82f,
            PixelUnitConfig("e_plague_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.SCYTHE, "#4E6E28", "#233312", "#A89B54", "#84CC16", "#A3E635", hasBossAura = true)
        ),

        // ==================== 3. 万变诡计 (护盾 / 法伤 / 控场) ====================
        EnemyTemplate(
            "e_trick_1", "诡焰信徒", EnemyFaction.TZEENTCH_TRICK, EnemyTier.MORTAL,
            "混沌凡人：发射诡蓝魔焰，开局自带薄盾",
            1620, 215, 85, 1.08f,
            PixelUnitConfig("e_trick_1", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#1E4B7A", "#122642", "#E0B85A", "#38BDF8", "#66E3FF")
        ),
        EnemyTemplate(
            "e_trick_2", "幻彩尖啸魔", EnemyFaction.TZEENTCH_TRICK, EnemyTier.LESSER,
            "次级恶魔：高频灵能尖啸干扰我方回能",
            2180, 270, 100, 1.22f,
            PixelUnitConfig("e_trick_2", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.STAFF, "#2563EB", "#5B21B6", "#66E3FF", "#E879F9", "#38BDF8")
        ),
        EnemyTemplate(
            "e_trick_3", "尘埃巫师铁卫", EnemyFaction.TZEENTCH_TRICK, EnemyTier.FALLEN_GUARD,
            "混沌阿斯塔特：为友军施加灵能护盾并释放射线",
            3150, 330, 175, 1.04f,
            PixelUnitConfig("e_trick_3", PixelBodyTemplate.ARMORED, PixelWeaponType.STAFF, "#1D4E89", "#0F2544", "#F5DF98", "#38BDF8", "#66E3FF")
        ),
        EnemyTemplate(
            "e_trick_4", "烈焰畸变魔", EnemyFaction.TZEENTCH_TRICK, EnemyTier.GREATER,
            "高阶恶魔：喷射多段万变彩火，法伤极高",
            4150, 415, 155, 1.16f,
            PixelUnitConfig("e_trick_4", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.FLAMER, "#3B82F6", "#7C3AED", "#F5DF98", "#F472B6", "#38BDF8")
        ),
        EnemyTemplate(
            "e_trick_5", "千羽万变大魔", EnemyFaction.TZEENTCH_TRICK, EnemyTier.BOSS_DAEMON,
            "大魔BOSS：羽翼蔽空，为全敌军展开灵能护盾并降下诡蓝灭世射线！",
            6900, 515, 225, 1.15f,
            PixelUnitConfig("e_trick_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.STAFF, "#1D4ED8", "#3B0764", "#F5DF98", "#38BDF8", "#66E3FF", hasBossAura = true, hasWings = true)
        ),

        // ==================== 4. 极乐靡音 (极速闪避 / 暴击) ====================
        EnemyTemplate(
            "e_noise_1", "迷狂歌者", EnemyFaction.ECSTASY_NOISE, EnemyTier.MORTAL,
            "混沌凡人：高速挥刃，自带闪避倾向",
            1550, 225, 72, 1.28f,
            PixelUnitConfig("e_noise_1", PixelBodyTemplate.HUMAN, PixelWeaponType.SCYTHE, "#86198F", "#3B0764", "#EBD08A", "#F472B6", "#E879F9")
        ),
        EnemyTemplate(
            "e_noise_2", "利爪欢愉魔", EnemyFaction.ECSTASY_NOISE, EnemyTier.LESSER,
            "次级恶魔：极速双螯连击，暴击率极高",
            2080, 285, 88, 1.38f,
            PixelUnitConfig("e_noise_2", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.CLAWS, "#A21CAF", "#4A044E", "#F5D0FE", "#F472B6", "#E879F9")
        ),
        EnemyTemplate(
            "e_noise_3", "噪音破甲铁卫", EnemyFaction.ECSTASY_NOISE, EnemyTier.FALLEN_GUARD,
            "混沌阿斯塔特：音波重炮高频轰鸣破甲",
            2980, 355, 152, 1.22f,
            PixelUnitConfig("e_noise_3", PixelBodyTemplate.ARMORED, PixelWeaponType.LASER_CANNON, "#9D174D", "#2E1036", "#EBD08A", "#E879F9", "#F472B6")
        ),
        EnemyTemplate(
            "e_noise_4", "极速魅影魔", EnemyFaction.ECSTASY_NOISE, EnemyTier.GREATER,
            "高阶恶魔：闪避极高，频繁触发紫色暴击突刺",
            3950, 425, 140, 1.42f,
            PixelUnitConfig("e_noise_4", PixelBodyTemplate.DAEMON_SMALL, PixelWeaponType.SCYTHE, "#C026D3", "#3B0764", "#FFF0F5", "#E879F9", "#F472B6")
        ),
        EnemyTemplate(
            "e_noise_5", "堕落守秘大魔", EnemyFaction.ECSTASY_NOISE, EnemyTier.BOSS_DAEMON,
            "大魔BOSS：极速四臂幻影连斩，高暴击并魅惑削弱目标！",
            6400, 545, 205, 1.45f,
            PixelUnitConfig("e_noise_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.SCYTHE, "#A21CAF", "#2E0836", "#F5DF98", "#F472B6", "#E879F9", hasBossAura = true, hasWings = true)
        ),

        // ==================== 5. 绿皮废铁帮 (人海溅射 / 半血狂暴) ====================
        EnemyTemplate(
            "e_ork_1", "绿皮小屁精", EnemyFaction.ORK_SCRAP, EnemyTier.MORTAL,
            "炮灰：成群乱射废铁土枪，低血量但骚扰极烦",
            1520, 185, 72, 1.15f,
            PixelUnitConfig("e_ork_1", PixelBodyTemplate.ORK, PixelWeaponType.BOLTER, "#54A832", "#3B2F28", "#8C5A3C", "#FF4444", "#7C8699")
        ),
        EnemyTemplate(
            "e_ork_2", "废铁大砍小子", EnemyFaction.ORK_SCRAP, EnemyTier.LESSER,
            "步兵：挥舞大砍刀，半血触发Waaagh狂暴！",
            2350, 250, 108, 1.05f,
            PixelUnitConfig("e_ork_2", PixelBodyTemplate.ORK, PixelWeaponType.CHAINSWORD, "#4D9E2E", "#4A3B31", "#9C3A22", "#FF5522", "#CBD5E1")
        ),
        EnemyTemplate(
            "e_ork_3", "铁皮巨斧老大", EnemyFaction.ORK_SCRAP, EnemyTier.FALLEN_GUARD,
            "精锐：重型废铁板甲，巨斧劈砍溅射前排",
            3450, 320, 170, 0.96f,
            PixelUnitConfig("e_ork_3", PixelBodyTemplate.ORK, PixelWeaponType.GREAT_AXE, "#3F8A24", "#3B3E47", "#C8A258", "#FF7A2F", "#B8C0CC")
        ),
        EnemyTemplate(
            "e_ork_4", "嘎吱罐头机甲", EnemyFaction.ORK_SCRAP, EnemyTier.GREATER,
            "重型载具：废铁拼装机甲，重炮轰炸带高额溅射",
            4850, 385, 225, 0.86f,
            PixelUnitConfig("e_ork_4", PixelBodyTemplate.ARMORED, PixelWeaponType.LASER_CANNON, "#7C3F28", "#3B424F", "#E0B85A", "#FF7A2F", "#9DA6B8", hasHeavyCannon = true)
        ),
        EnemyTemplate(
            "e_ork_5", "碎星绿皮军阀", EnemyFaction.ORK_SCRAP, EnemyTier.BOSS_DAEMON,
            "首领BOSS：巨型动力爪与肩扛重炮，半血全军狂暴溅射！",
            7600, 495, 245, 0.98f,
            PixelUnitConfig("e_ork_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.GREAT_AXE, "#3C8F22", "#3B241C", "#E0B85A", "#FF5522", "#CBD5E1", hasBossAura = true, hasHeavyCannon = true)
        ),

        // ==================== 6. 噬星蝗潮 (高攻突袭 / 腐蚀破甲) ====================
        EnemyTemplate(
            "e_swarm_1", "撕裂幼蝗群", EnemyFaction.STAR_SWARM, EnemyTier.MORTAL,
            "炮灰：高速突袭啃咬，削弱护甲",
            1480, 210, 68, 1.32f,
            PixelUnitConfig("e_swarm_1", PixelBodyTemplate.BUG, PixelWeaponType.CLAWS, "#6D28D9", "#3B176E", "#EBD08A", "#38FF7A", "#D966FF")
        ),
        EnemyTemplate(
            "e_swarm_2", "潜影基因贼", EnemyFaction.STAR_SWARM, EnemyTier.LESSER,
            "突袭：锋利利爪无视部分护甲，专切脆皮",
            2120, 295, 88, 1.38f,
            PixelUnitConfig("e_swarm_2", PixelBodyTemplate.BUG, PixelWeaponType.CLAWS, "#7E22CE", "#1E1B4B", "#C084FC", "#38FF7A", "#F0ABFC")
        ),
        EnemyTemplate(
            "e_swarm_3", "镰刀虫族武士", EnemyFaction.STAR_SWARM, EnemyTier.FALLEN_GUARD,
            "精锐：双骨镰高速连斩并附带强酸腐蚀",
            3250, 345, 162, 1.18f,
            PixelUnitConfig("e_swarm_3", PixelBodyTemplate.BUG, PixelWeaponType.SCYTHE, "#5B21B6", "#2E1065", "#D9CBB0", "#A3E635", "#E879F9")
        ),
        EnemyTemplate(
            "e_swarm_4", "酸液重炮巨兽", EnemyFaction.STAR_SWARM, EnemyTier.GREATER,
            "重型：生体酸液炮覆盖轰炸，大幅破甲",
            4750, 410, 205, 0.94f,
            PixelUnitConfig("e_swarm_4", PixelBodyTemplate.BUG, PixelWeaponType.LASER_CANNON, "#4C1D95", "#1E1B4B", "#A3E635", "#38FF7A", "#84CC16", hasHeavyCannon = true)
        ),
        EnemyTemplate(
            "e_swarm_5", "吞星蜂巢暴君", EnemyFaction.STAR_SWARM, EnemyTier.BOSS_DAEMON,
            "首领BOSS：双翼骨剑与腐蚀酸雨，高攻突袭撕裂一切防线！",
            7300, 530, 235, 1.24f,
            PixelUnitConfig("e_swarm_5", PixelBodyTemplate.BOSS_GIANT, PixelWeaponType.SCYTHE, "#581C87", "#1E1038", "#D9CBB0", "#38FF7A", "#E879F9", hasBossAura = true, hasWings = true)
        )
    )

    val byId: Map<String, EnemyTemplate> = allEnemies.associateBy { it.id }

    fun byFaction(faction: EnemyFaction): List<EnemyTemplate> =
        allEnemies.filter { it.faction == faction }
}
