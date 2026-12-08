package com.example.game.data

import com.example.R
import com.example.game.model.CabinState
import com.example.game.model.CabinType
import com.example.game.model.Faction
import com.example.game.model.GameState
import com.example.game.model.HeroInstance
import com.example.game.model.HeroRarity
import com.example.game.model.HeroRole
import com.example.game.model.HeroSkill
import com.example.game.model.HeroTemplate
import com.example.game.model.SectorNode
import com.example.game.model.VectorPortraitStyle

object HeroCatalog {

    // Steep 1->10 star shard thresholds (3★ = 180 shards milestone, 6★ weapon, 8★ full chip slots)
    val starShardCost: Map<Int, Int> = mapOf(
        1 to 40,
        2 to 180,
        3 to 260,
        4 to 360,
        5 to 480,
        6 to 600,
        7 to 750,
        8 to 900,
        9 to 1200
    )

    fun shardsNeededForNextStar(currentStar: Int): Int? =
        if (currentStar >= 10) null else starShardCost[currentStar]

    val heroes: List<HeroTemplate> = listOf(
        HeroTemplate(
            id = "tielong",
            name = "星界重锤·铁龙",
            title = "6元首充破冰主力 · 雷霆壁垒",
            faction = Faction.ASTAR_GUARD,
            rarity = HeroRarity.SSR,
            role = HeroRole.FIGHTER,
            quote = "“黄金商敕所至，废铁亦可铸雷霆！”",
            baseAtk = 340,
            baseHp = 3200,
            baseDef = 185,
            baseSpeed = 1.05f,
            preferredCabin = CabinType.MACHINE_FORGE,
            cabinBonusPerStarPct = 18,
            weaponName = "圣雷战锤·苍穹审判",
            portraitDrawableRes = R.drawable.img_hero_tielong_1796736604838,
            skills = listOf(
                HeroSkill(1, "雷霆震击", "挥舞等离子重锤重击前方区域，造成 240% 攻击伤害并眩晕目标 1.5 秒。"),
                HeroSkill(2, "熔炉督造（生产）", "委任至【机魂熔炉】时，陶钢精炼产出每星 +18%，并降低锻造损耗。"),
                HeroSkill(3, "陶钢圣盾", "开场获得自身最大生命 22% 的护盾，持续抵抗裂隙冲击。"),
                HeroSkill(4, "铁龙不屈【3★质变】", "生命低于 45% 时触发雷霆过载，伤害提升 45% 并回复 25% 生命。", unlockStar = 3)
            )
        ),
        HeroTemplate(
            id = "lanbo",
            name = "断刃·蓝波",
            title = "S1人权主C · 炽焰孤狼",
            faction = Faction.FLAME_OATH,
            rarity = HeroRarity.SSR,
            role = HeroRole.ASSASSIN,
            quote = "“残刃不断，虚空诸敌便无安眠之日。”",
            baseAtk = 460,
            baseHp = 2350,
            baseDef = 120,
            baseSpeed = 1.35f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY,
            cabinBonusPerStarPct = 20,
            weaponName = "熔核断刃·焚星",
            portraitDrawableRes = R.drawable.img_hero_lanbo_1796736605784,
            skills = listOf(
                HeroSkill(1, "赤焰断空斩", "连续斩击敌方生命最低目标 3 次，总计造成 340% 真实炙烤伤害。"),
                HeroSkill(2, "高能提纯（生产）", "委任至【普罗米精炼厂】时，燃料产出每星 +20%。"),
                HeroSkill(3, "孤狼猎杀", "每击杀或助攻 1 名敌人，暴击率永久 +15% 并立刻回复 40 能量。"),
                HeroSkill(4, "绝境焚城【3★质变】", "普攻附带灼烧爆炸，第 3 刀必暴击并溅射全体敌军。", unlockStar = 3)
            )
        ),
        HeroTemplate(
            id = "gore",
            name = "链锯屠夫·戈尔",
            title = "开局铁链钩杀 · 机制坦克",
            faction = Faction.ASTAR_GUARD,
            rarity = HeroRarity.SSR,
            role = HeroRole.TANK,
            quote = "“后排的懦夫，过来尝尝链锯的咆哮！”",
            baseAtk = 275,
            baseHp = 3900,
            baseDef = 225,
            baseSpeed = 0.95f,
            preferredCabin = CabinType.TRACTOR_ARRAY,
            cabinBonusPerStarPct = 22,
            weaponName = "噬铁链锯 & 虚空锚链",
            portraitDrawableRes = R.drawable.img_hero_gore_1796736604735,
            hasHookMechanic = true,
            skills = listOf(
                HeroSkill(1, "死亡锚钩【标志机制】", "开局立刻发射高压铁链，将敌方后排脆皮直接拖拽至前排并标记集火易伤 +35%！"),
                HeroSkill(2, "重锚牵引（生产）", "委任至【牵引钩阵列】时，打捞效率与废铁收益每星 +22%。"),
                HeroSkill(3, "链锯撕裂", "普攻对流血目标附加 18% 吸血，稳固前排战线。"),
                HeroSkill(4, "血怒屠戮【3★质变】", "钩中目标后自身获得 35% 减伤并立刻嘲讽周围敌军 3 秒。", unlockStar = 3)
            )
        ),
        HeroTemplate(
            id = "vera",
            name = "圣焰修女·薇拉",
            title = "祈祷与净化 · 战团奶妈",
            faction = Faction.FLAME_OATH,
            rarity = HeroRarity.SR,
            role = HeroRole.SUPPORT,
            quote = "“以烛火庇佑行商，以圣焰焚尽腐朽。”",
            baseAtk = 250,
            baseHp = 2600,
            baseDef = 135,
            baseSpeed = 1.10f,
            preferredCabin = CabinType.STARCH_BAY,
            cabinBonusPerStarPct = 16,
            weaponName = "纯洁圣火权杖",
            vectorPortraitStyle = VectorPortraitStyle.VERA_SISTER,
            skills = listOf(
                HeroSkill(1, "圣焰祷言", "为全体友军回复相当于攻击力 190% 的生命，并净化负面状态。"),
                HeroSkill(2, "甲板抚慰（生产）", "委任至【合成淀粉舱】时，船员士气与全舰产出每星 +16%。"),
                HeroSkill(3, "火漆庇护", "为血量最低队友施加 15% 减伤火漆印记。"),
                HeroSkill(4, "不灭赞歌【3★质变】", "治疗溢出转化为护盾，并提升全队 18% 攻击力。", unlockStar = 3)
            )
        ),
        HeroTemplate(
            id = "omega",
            name = "齿轮贤者·欧米茄",
            title = "机魂布道者 · 战术技术官",
            faction = Faction.COG_CONCLAVE,
            rarity = HeroRarity.SR,
            role = HeroRole.TECH,
            quote = "“血肉苦弱，唯精密齿轮与翠绿数据永恒。”",
            baseAtk = 310,
            baseHp = 2280,
            baseDef = 130,
            baseSpeed = 1.20f,
            preferredCabin = CabinType.GEAR_FOUNDRY,
            cabinBonusPerStarPct = 20,
            weaponName = "电弧伺服权臂",
            vectorPortraitStyle = VectorPortraitStyle.OMEGA_SAGE,
            skills = listOf(
                HeroSkill(1, "电弧超频射线", "发射穿透翠绿激光束，对直线敌军造成 230% 伤害并降低其 25% 护甲。"),
                HeroSkill(2, "神圣校准（生产）", "委任至【装备锻造炉】时，全舱室产出每星 +20%，并缩短锻造损耗。"),
                HeroSkill(3, "伺服加速", "提升后排友军 20% 攻击速度。"),
                HeroSkill(4, "机魂共鸣【3★质变】", "释放必杀技时为全体齿轮修会/铁卫队友回复 25 点能量。", unlockStar = 3)
            )
        ),
        HeroTemplate(
            id = "cassius",
            name = "寒星统帅·卡修斯",
            title = "顶级红卡 · 极寒舰队元帅",
            faction = Faction.ASTAR_GUARD,
            rarity = HeroRarity.UR,
            role = HeroRole.FIGHTER,
            quote = "“星海冻土之下，一切异端皆俯首称臣。”",
            baseAtk = 540,
            baseHp = 3750,
            baseDef = 215,
            baseSpeed = 1.25f,
            preferredCabin = CabinType.BRIDGE_SANCTUM,
            cabinBonusPerStarPct = 25,
            weaponName = "霜冕圣遗巨剑",
            portraitDrawableRes = R.drawable.img_hero_cassius_1796736608638,
            skills = listOf(
                HeroSkill(1, "极寒星陨敕令", "召唤轨道冰霜炮击覆盖全体敌军，造成 290% 伤害并冻结 2 秒。"),
                HeroSkill(2, "商敕威权（生产）", "委任至【舰桥圣坛】时，全旗舰所有产出每星 +25%！"),
                HeroSkill(3, "寒星统御", "在场时我方全体获得 +18% 暴击与 +15% 最终伤害加成。"),
                HeroSkill(4, "永冻冠冕【3★质变】", "敌方被冻结期间承受额外 45% 易伤，斩杀敌军立刻刷新护盾。", unlockStar = 3)
            )
        )
    )

    val heroById: Map<String, HeroTemplate> = heroes.associateBy { it.id }

    fun computeHeroPower(template: HeroTemplate, instance: HeroInstance): Int {
        if (!instance.owned) return 0
        val starMult = 1.0 + (instance.star - 1) * 0.34 +
            (if (instance.star >= 3) 0.25 else 0.0) +
            (if (instance.star >= 6) 0.38 else 0.0) +
            (if (instance.star >= 8) 0.45 else 0.0)
        val weaponBonus = instance.weaponLevel * 180 + (if (instance.weaponUnlocked) 650 else 0)
        val gearBonus = instance.equippedOrangeGear * 420
        val baseScore = template.baseAtk * 4 + template.baseHp / 4 + template.baseDef * 5
        return (baseScore * starMult).toInt() + weaponBonus + gearBonus
    }

    fun initialSectorNodes(): List<SectorNode> = listOf(
        SectorNode("n_ork_w", "废铁绿皮前哨·西", 1, 20, 400, 0, true, false, 0.18f, 0.78f, listOf("n_port_w", "n_ork_e")),
        SectorNode("n_ork_e", "废铁绿皮前哨·东", 2, 25, 480, 160, false, false, 0.82f, 0.78f, listOf("n_ork_w", "n_port_e")),
        SectorNode("n_port_w", "3级星港·灰烬锚地", 3, 45, 760, 320, false, false, 0.24f, 0.54f, listOf("n_ork_w", "n_rift_w", "n_citadel")),
        SectorNode("n_port_e", "3级星港·黄铜干船坞", 3, 45, 760, 580, false, false, 0.76f, 0.54f, listOf("n_ork_e", "n_rift_e", "n_citadel")),
        SectorNode("n_rift_w", "7级裂隙中继站·霜穹", 7, 80, 1200, 1200, false, false, 0.28f, 0.28f, listOf("n_port_w", "n_citadel")),
        SectorNode("n_rift_e", "7级裂隙中继站·赤炉", 7, 80, 1200, 1200, false, false, 0.72f, 0.28f, listOf("n_port_e", "n_citadel")),
        SectorNode("n_citadel", "15级·圣山星堡", 15, 200, 2400, 2400, false, true, 0.50f, 0.16f, listOf("n_port_w", "n_port_e", "n_rift_w", "n_rift_e"))
    )

    fun createDefaultState(): GameState {
        val now = System.currentTimeMillis()
        val initialHeroes = mapOf(
            "gore" to HeroInstance("gore", owned = true, star = 2, shards = 190, weaponLevel = 1, equippedOrangeGear = 1),
            "vera" to HeroInstance("vera", owned = true, star = 1, shards = 55, weaponLevel = 0, equippedOrangeGear = 0),
            "omega" to HeroInstance("omega", owned = true, star = 1, shards = 45, weaponLevel = 0, equippedOrangeGear = 0),
            "tielong" to HeroInstance("tielong", owned = false, star = 1, shards = 0),
            "lanbo" to HeroInstance("lanbo", owned = false, star = 1, shards = 15),
            "cassius" to HeroInstance("cassius", owned = false, star = 1, shards = 0)
        )
        val initialCabins = mapOf(
            CabinType.TRACTOR_ARRAY to CabinState(CabinType.TRACTOR_ARRAY, level = 2, assignedHeroId = "gore"),
            CabinType.STARCH_BAY to CabinState(CabinType.STARCH_BAY, level = 1, assignedHeroId = "vera"),
            CabinType.MACHINE_FORGE to CabinState(CabinType.MACHINE_FORGE, level = 1, assignedHeroId = null),
            CabinType.PROMETHIUM_REFINERY to CabinState(CabinType.PROMETHIUM_REFINERY, level = 1, assignedHeroId = null),
            CabinType.GEAR_FOUNDRY to CabinState(CabinType.GEAR_FOUNDRY, level = 1, assignedHeroId = "omega"),
            CabinType.BRIDGE_SANCTUM to CabinState(CabinType.BRIDGE_SANCTUM, level = 2, assignedHeroId = null)
        )
        return GameState(
            heroes = initialHeroes,
            cabins = initialCabins,
            squadSlots = listOf("gore", null, "vera", "omega", null),
            sectorNodes = initialSectorNodes(),
            lastSavedMs = now,
            nowMs = now
        )
    }
}
