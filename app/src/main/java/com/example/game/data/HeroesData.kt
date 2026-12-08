package com.example.game.data

import com.example.R
import com.example.game.model.CabinType
import com.example.game.model.Faction
import com.example.game.model.HeroCombatArchetype
import com.example.game.model.HeroHeadgear
import com.example.game.model.HeroPortraitWeapon
import com.example.game.model.HeroRarity
import com.example.game.model.HeroRole
import com.example.game.model.HeroSilhouette
import com.example.game.model.HeroSkill
import com.example.game.model.HeroTemplate
import com.example.game.model.HeroVisualSpec
import com.example.game.model.PixelBodyTemplate
import com.example.game.model.PixelUnitConfig
import com.example.game.model.PixelWeaponType

/**
 * Complete 30-Hero 5-Tier Roster (Green 10 / Blue 8 / Purple 6 / Gold 4 / Red 2).
 * Every single hero has a unique parametric HeroVisualSpec for HeroPortraitArtwork.
 */
object HeroesData {

    private fun makeSkills(
        s1Name: String, s1Desc: String,
        s2Name: String, s2Desc: String,
        s3Name: String, s3Desc: String,
        s4Name: String, s4Desc: String
    ): List<HeroSkill> = listOf(
        HeroSkill(1, s1Name, s1Desc, 1),
        HeroSkill(2, "$s2Name（生产）", s2Desc, 1),
        HeroSkill(3, s3Name, s3Desc, 1),
        HeroSkill(4, "$s4Name【3★质变】", s4Desc, 3)
    )

    val allHeroes: List<HeroTemplate> = listOf(
        // ==================== 绿色·常见 (10名，初始1星，合成需5片) ====================
        HeroTemplate(
            id = "buck", name = "掘壕兵·巴克", title = "凡人星防军 · 前排铁铲坦",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.GREEN, role = HeroRole.TANK,
            quote = "“只要战壕够深，恶魔的爪子就够不着我！”",
            baseAtk = 145, baseHp = 2350, baseDef = 140, baseSpeed = 0.92f,
            preferredCabin = CabinType.TRACTOR_ARRAY, cabinBonusPerStarPct = 8,
            weaponName = "强化战壕盾铲",
            skills = makeSkills(
                "战壕固守", "举盾顶住前排，造成150%伤害并获得15%生命护盾。",
                "废铁清挖", "委任【牵引钩阵列】废铁产出每星 +8%。",
                "厚重防弹衣", "自身基础护甲提升 +18%。",
                "死守防线", "生命低于40%时额外减伤 25%。"
            ),
            pixelConfig = PixelUnitConfig("buck", PixelBodyTemplate.HUMAN, PixelWeaponType.SHIELD_BLADE, "#4A5A46", "#2B3429", "#A89B74", "#38FF7A", "#9DA6B8"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.GAS_MASK, HeroPortraitWeapon.SHIELD_BLADE, "#4A5A46", "#252E23", "#4ADE80", -4f),
            combatArchetype = HeroCombatArchetype.STANDARD_MELEE
        ),
        HeroTemplate(
            id = "lane", name = "哨兵斥候·莱恩", title = "凡人星防军 · 快射激光步兵",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.GREEN, role = HeroRole.RANGED,
            quote = "“三点一线，激光点射，目标清除！”",
            baseAtk = 185, baseHp = 1580, baseDef = 82, baseSpeed = 1.25f,
            preferredCabin = CabinType.TRACTOR_ARRAY, cabinBonusPerStarPct = 8,
            weaponName = "卡迪安快射激光枪",
            skills = makeSkills(
                "精准三连射", "对前方目标连续点射，造成185%物理伤害。",
                "航道瞭望", "委任【牵引钩阵列】提升打捞扫描频率每星 +8%。",
                "轻装斥候", "攻速额外提高 +14%。",
                "弱点锁定", "每第3次射击必定触发暴击。"
            ),
            pixelConfig = PixelUnitConfig("lane", PixelBodyTemplate.HUMAN, PixelWeaponType.BOLTER, "#4E5F4B", "#262E25", "#C8A258", "#FF4A4A", "#7A8494"),
            visual = HeroVisualSpec(HeroSilhouette.SNIPER_CLOAK, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.BOLTER, "#3E5443", "#1E2A22", "#FF5A5A", 5f),
            combatArchetype = HeroCombatArchetype.STANDARD_RANGED
        ),
        HeroTemplate(
            id = "servitor07", name = "焊工机仆·07号", title = "齿轮修会 · 甲板维修机仆",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.GREEN, role = HeroRole.TECH,
            quote = "“哔——焊枪温度正常，船体完整度修复中。”",
            baseAtk = 155, baseHp = 1820, baseDef = 110, baseSpeed = 0.98f,
            preferredCabin = CabinType.MACHINE_FORGE, cabinBonusPerStarPct = 10,
            weaponName = "工业电弧焊枪",
            skills = makeSkills(
                "紧急焊补", "为血量最低队友修复140%攻击的生命并加少量护盾。",
                "熔炉修补", "委任【机魂熔炉】陶钢产出每星 +10%。",
                "耐热外壳", "受到灼烧与激光伤害降低 20%。",
                "过载修复", "释放技能同时提升目标 15% 护甲。"
            ),
            pixelConfig = PixelUnitConfig("servitor07", PixelBodyTemplate.HUMAN, PixelWeaponType.FLAMER, "#732229", "#3B2828", "#C8A258", "#38FF7A", "#66E3FF"),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.FLAMER, "#732229", "#2C1D1E", "#38FF7A", -6f),
            combatArchetype = HeroCombatArchetype.HEAL_SINGLE
        ),
        HeroTemplate(
            id = "mia", name = "祷告见习·米娅", title = "烈焰誓约 · 见习微奶修女",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.GREEN, role = HeroRole.SUPPORT,
            quote = "“微弱的烛火也能在深空中温暖伤者。”",
            baseAtk = 150, baseHp = 1650, baseDef = 88, baseSpeed = 1.05f,
            preferredCabin = CabinType.STARCH_BAY, cabinBonusPerStarPct = 9,
            weaponName = "黄铜提灯短杖",
            skills = makeSkills(
                "微光慰藉", "为血量最低的友军回复170%攻击的生命。",
                "祈福配餐", "委任【合成淀粉舱】船员士气产出每星 +9%。",
                "虔诚祷言", "治疗效果提升 +12%。",
                "余烬抚慰", "治疗后附带2秒持续微弱回血。"
            ),
            pixelConfig = PixelUnitConfig("mia", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#6E1822", "#3A1016", "#EBD08A", "#FFD25A", "#EBD08A"),
            visual = HeroVisualSpec(HeroSilhouette.SISTER_ROBE, HeroHeadgear.HOOD, HeroPortraitWeapon.STAFF, "#7C1E2B", "#3B1018", "#FFD25A", 3f),
            combatArchetype = HeroCombatArchetype.HEAL_SINGLE
        ),
        HeroTemplate(
            id = "dazhuang", name = "甲板搬运工·大壮", title = "凡人星防军 · 增产废铁壮汉",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.GREEN, role = HeroRole.TANK,
            quote = "“这箱陶钢才三百斤？我单手就能扛进熔炉！”",
            baseAtk = 165, baseHp = 2250, baseDef = 128, baseSpeed = 0.88f,
            preferredCabin = CabinType.TRACTOR_ARRAY, cabinBonusPerStarPct = 12,
            weaponName = "重型液压扳手",
            skills = makeSkills(
                "重锤猛砸", "抡起液压扳手猛击敌人造成175%伤害。",
                "蛮力装卸", "委任【牵引钩阵列】废铁增产每星 +12%（绿卡神级打工仔）。",
                "铁骨硬汉", "最大生命提升 +15%。",
                "货舱狂怒", "受击时额外回复 8 点能量。"
            ),
            pixelConfig = PixelUnitConfig("dazhuang", PixelBodyTemplate.HUMAN, PixelWeaponType.THUNDER_HAMMER, "#5E4F3D", "#332B21", "#C8A258", "#FF7A2F", "#8A94A6"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.GAS_MASK, HeroPortraitWeapon.HEAVY_HAMMER, "#68553E", "#2F261B", "#FF8C42", -5f),
            combatArchetype = HeroCombatArchetype.STANDARD_MELEE
        ),
        HeroTemplate(
            id = "dick", name = "通讯信号兵·迪克", title = "凡人星防军 · 战地回能支援",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.GREEN, role = HeroRole.TECH,
            quote = "“频道校准完毕！轨道指令立刻送达前线！”",
            baseAtk = 155, baseHp = 1620, baseDef = 90, baseSpeed = 1.15f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 8,
            weaponName = "加密电台与手枪",
            skills = makeSkills(
                "战术频段", "为能量最高的2名友军回复 22 点能量并提速。",
                "商路联络", "委任【舰桥圣坛】全局产出每星 +8%。",
                "频段干扰", "普攻降低目标 10% 攻击速度。",
                "全频共振", "开局额外为自己增加 30 点初始能量。"
            ),
            pixelConfig = PixelUnitConfig("dick", PixelBodyTemplate.HUMAN, PixelWeaponType.BOLTER, "#3C4C5C", "#1F2833", "#C8A258", "#38FF7A", "#66E3FF"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.BOLTER, "#394D63", "#1A2530", "#38FF7A", 6f),
            combatArchetype = HeroCombatArchetype.ENERGY_BOOST
        ),
        HeroTemplate(
            id = "servitor19", name = "运弹机仆·19号", title = "齿轮修会 · 供弹加攻速",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.GREEN, role = HeroRole.TECH,
            quote = "“弹链装填完毕，赞美万机之神。”",
            baseAtk = 160, baseHp = 1780, baseDef = 105, baseSpeed = 1.08f,
            preferredCabin = CabinType.GEAR_FOUNDRY, cabinBonusPerStarPct = 9,
            weaponName = "自动供弹机械臂",
            skills = makeSkills(
                "高速供弹", "提升我方全体 16% 攻击速度并射击前方目标。",
                "弹药装配", "委任【装备锻造炉】效率每星 +9%。",
                "机械稳定", "免疫轻微击退效果。",
                "双联弹链", "攻速增益效果延长并附带 +8% 攻击。"
            ),
            pixelConfig = PixelUnitConfig("servitor19", PixelBodyTemplate.HUMAN, PixelWeaponType.BOLTER, "#6B242B", "#2F1B1D", "#B89852", "#38FF7A", "#C8A258"),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.FULL_HELMET, HeroPortraitWeapon.ORBITAL_CANNON, "#6B2830", "#2A1618", "#5CFF9D", 4f),
            combatArchetype = HeroCombatArchetype.ENERGY_BOOST
        ),
        HeroTemplate(
            id = "sarah", name = "战地医护兵·萨拉", title = "凡人星防军 · 单体急救专员",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.GREEN, role = HeroRole.SUPPORT,
            quote = "“别闭眼！止血凝胶已经打进去了！”",
            baseAtk = 152, baseHp = 1680, baseDef = 92, baseSpeed = 1.12f,
            preferredCabin = CabinType.STARCH_BAY, cabinBonusPerStarPct = 9,
            weaponName = "医疗注射枪",
            skills = makeSkills(
                "肾上腺急救", "为濒死友军瞬间恢复195%攻击的大量生命。",
                "营养调配", "委任【合成淀粉舱】船员士气每星 +9%。",
                "战地奔袭", "我方有人低于50%血时自身攻速 +20%。",
                "急救护盾", "治疗同时赋予目标 12% 最大生命护盾。"
            ),
            pixelConfig = PixelUnitConfig("sarah", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#D9D2C5", "#5B6470", "#C92431", "#38FF7A", "#FFFFFF"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.SILVER_HALO, HeroPortraitWeapon.STAFF, "#A8B0B8", "#3D4652", "#38FF7A", -3f),
            combatArchetype = HeroCombatArchetype.HEAL_SINGLE
        ),
        HeroTemplate(
            id = "pete", name = "火炬巡逻员·皮特", title = "烈焰誓约 · 弱灼烧先锋",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.GREEN, role = HeroRole.FIGHTER,
            quote = "“黑漆漆的底舱？点把火就亮堂了！”",
            baseAtk = 178, baseHp = 1920, baseDef = 102, baseSpeed = 1.06f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY, cabinBonusPerStarPct = 9,
            weaponName = "便携喷火枪",
            skills = makeSkills(
                "火舌清扫", "喷射火焰造成170%火系伤害并附加灼烧。",
                "燃料检漏", "委任【普罗米精炼厂】燃料产出每星 +9%。",
                "防火涂装", "护甲提升 +12%。",
                "火星溅射", "灼烧伤害提升 30% 并波及相邻敌人。"
            ),
            pixelConfig = PixelUnitConfig("pete", PixelBodyTemplate.HUMAN, PixelWeaponType.FLAMER, "#6E2B1E", "#2D1814", "#C8A258", "#FF7A2F", "#FF9A3D"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.GAS_MASK, HeroPortraitWeapon.FLAMER, "#7A3022", "#321611", "#FF7A2F", 7f),
            combatArchetype = HeroCombatArchetype.BURN_AOE
        ),
        HeroTemplate(
            id = "noah", name = "见习星航员·诺亚", title = "浪商私军 · 航线加命中",
            faction = Faction.ROGUE_TRADERS, rarity = HeroRarity.GREEN, role = HeroRole.RANGED,
            quote = "“星图坐标锁定，这一枪绝不走空！”",
            baseAtk = 182, baseHp = 1600, baseDef = 85, baseSpeed = 1.20f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 9,
            weaponName = "黄铜燧发等离子手枪",
            skills = makeSkills(
                "星标校准", "射击敌人造成185%伤害并提升全队命中与暴击。",
                "星路导航", "委任【舰桥圣坛】全局产出每星 +9%。",
                "商团直觉", "暴击率额外 +12%。",
                "精准齐射", "技能命中必定无视闪避。"
            ),
            pixelConfig = PixelUnitConfig("noah", PixelBodyTemplate.HUMAN, PixelWeaponType.BOLTER, "#2B3245", "#1A1E2B", "#E0B85A", "#66E3FF", "#EBD08A"),
            visual = HeroVisualSpec(HeroSilhouette.SNIPER_CLOAK, HeroHeadgear.OFFICER_CAP, HeroPortraitWeapon.BOLTER, "#2C3952", "#181F30", "#66E3FF", -5f),
            combatArchetype = HeroCombatArchetype.STANDARD_RANGED
        ),

        // ==================== 蓝色·稀有 (8名，初始2星，合成需10片) ====================
        HeroTemplate(
            id = "cole", name = "爆弹士官·科尔", title = "艾斯塔铁卫 · 重型爆弹射手",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.BLUE, role = HeroRole.RANGED,
            quote = "“爆弹穿甲，一发入魂！”",
            baseAtk = 255, baseHp = 2450, baseDef = 148, baseSpeed = 1.12f,
            preferredCabin = CabinType.GEAR_FOUNDRY, cabinBonusPerStarPct = 12,
            weaponName = "重型神圣爆弹枪",
            skills = makeSkills(
                "穿甲爆弹连射", "发射高爆穿甲弹造成235%物理伤害并破甲15%。",
                "军械质检", "委任【装备锻造炉】效率每星 +12%。",
                "铁卫枪法", "攻击力提升 +15%。",
                "碎甲弹匣", "对重甲目标伤害额外 +30%。"
            ),
            pixelConfig = PixelUnitConfig("cole", PixelBodyTemplate.ARMORED, PixelWeaponType.BOLTER, "#2E4057", "#1C2736", "#C8A258", "#66E3FF", "#A8B2C2"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.FULL_HELMET, HeroPortraitWeapon.BOLTER, "#2E4668", "#18263A", "#38BDF8", -4f),
            combatArchetype = HeroCombatArchetype.STANDARD_RANGED
        ),
        HeroTemplate(
            id = "charcoal", name = "喷火清道夫·焦炭", title = "烈焰誓约 · 扇形灼烧专家",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.BLUE, role = HeroRole.FIGHTER,
            quote = "“把虫子和绿皮都烤成焦炭，底舱才干净！”",
            baseAtk = 248, baseHp = 2620, baseDef = 138, baseSpeed = 1.04f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY, cabinBonusPerStarPct = 13,
            weaponName = "重型普罗米喷火器",
            skills = makeSkills(
                "烈焰扇形洗地", "对前排与中排喷射烈焰，造成210%火伤与高额灼烧。",
                "高能助燃", "委任【普罗米精炼厂】燃料产出每星 +13%。",
                "石棉重甲", "生命值提升 +16%。",
                "爆燃燃料罐", "引爆敌人身上灼烧，造成额外火橙爆伤。"
            ),
            pixelConfig = PixelUnitConfig("charcoal", PixelBodyTemplate.ARMORED, PixelWeaponType.FLAMER, "#8C2D19", "#3B150E", "#E0B85A", "#FF6A2B", "#FF9933"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.GAS_MASK, HeroPortraitWeapon.FLAMER, "#94321D", "#3B150E", "#FF6A2B", 6f),
            combatArchetype = HeroCombatArchetype.BURN_AOE
        ),
        HeroTemplate(
            id = "watt", name = "齿轮学徒·瓦特", title = "齿轮修会 · 伺服攻速拐",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.BLUE, role = HeroRole.TECH,
            quote = "“再加三成电压，主炮的射速还能翻倍！”",
            baseAtk = 225, baseHp = 2120, baseDef = 118, baseSpeed = 1.18f,
            preferredCabin = CabinType.MACHINE_FORGE, cabinBonusPerStarPct = 13,
            weaponName = "超频脉冲扳手",
            skills = makeSkills(
                "伺服超频", "为全队注入翠绿电流，攻速 +28% 并回复 15 能量。",
                "熔炉提频", "委任【机魂熔炉】陶钢产出每星 +13%。",
                "电路护盾", "开局自带 15% 护盾。",
                "过载线圈", "超频期间全队暴击率额外 +12%。"
            ),
            pixelConfig = PixelUnitConfig("watt", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#7A1F28", "#2B1418", "#C8A258", "#38FF7A", "#38FF7A"),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.HOOD, HeroPortraitWeapon.STAFF, "#82202A", "#2C1115", "#38FF7A", -7f),
            combatArchetype = HeroCombatArchetype.ENERGY_BOOST
        ),
        HeroTemplate(
            id = "phantom", name = "虚空狙击手·幽影", title = "凡人星防军 · 残血斩杀狙神",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.BLUE, role = HeroRole.ASSASSIN,
            quote = "“三公里外的暗影里，你的头颅已被标价。”",
            baseAtk = 295, baseHp = 1920, baseDef = 95, baseSpeed = 1.24f,
            preferredCabin = CabinType.TRACTOR_ARRAY, cabinBonusPerStarPct = 12,
            weaponName = "长管隐匿狙击步枪",
            skills = makeSkills(
                "死神点名", "锁定血量最低的敌人射出穿颅弹，造成280%斩杀伤害。",
                "远距侦测", "委任【牵引钩阵列】遗物箱打捞收益每星 +12%。",
                "光学迷彩", "暴击伤害提升 +25%。",
                "绝杀补枪", "目标血量低于35%时伤害翻倍。"
            ),
            pixelConfig = PixelUnitConfig("phantom", PixelBodyTemplate.HUMAN, PixelWeaponType.LASER_CANNON, "#1F2633", "#11151C", "#7A8CA3", "#38FF7A", "#66E3FF"),
            visual = HeroVisualSpec(HeroSilhouette.SNIPER_CLOAK, HeroHeadgear.HOOD, HeroPortraitWeapon.SNIPER_RIFLE, "#1D283A", "#0E141E", "#38BDF8", 8f),
            combatArchetype = HeroCombatArchetype.EXECUTION_ASSASSIN
        ),
        HeroTemplate(
            id = "marcus", name = "突击盾卫·马库斯", title = "艾斯塔铁卫 · 嘲讽壁垒盾卫",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.BLUE, role = HeroRole.TANK,
            quote = "“我即是星穹之盾，一步不退！”",
            baseAtk = 205, baseHp = 3200, baseDef = 195, baseSpeed = 0.94f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 12,
            weaponName = "风暴圆盾与动力短剑",
            skills = makeSkills(
                "铁壁嘲讽", "展开能量圆盾吸收伤害，获得28%最大生命护盾并重击敌前排。",
                "圣坛守卫", "委任【舰桥圣坛】全局产出每星 +12%。",
                "陶钢重甲", "受到所有伤害降低 14%。",
                "盾反震荡", "护盾存在期间反弹 20% 伤害。"
            ),
            pixelConfig = PixelUnitConfig("marcus", PixelBodyTemplate.ARMORED, PixelWeaponType.SHIELD_BLADE, "#324A6D", "#1B283C", "#E0B85A", "#66E3FF", "#EBD08A"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.CROWN, HeroPortraitWeapon.SHIELD_BLADE, "#34517A", "#192942", "#66E3FF", -3f),
            combatArchetype = HeroCombatArchetype.STANDARD_MELEE
        ),
        HeroTemplate(
            id = "ironwrist", name = "重机枪手·铁腕", title = "凡人星防军 · 火力压制扫射",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.BLUE, role = HeroRole.RANGED,
            quote = "“别讲战术了，把整条弹链倾泻过去！”",
            baseAtk = 262, baseHp = 2280, baseDef = 115, baseSpeed = 1.28f,
            preferredCabin = CabinType.GEAR_FOUNDRY, cabinBonusPerStarPct = 12,
            weaponName = "六管转轮重机枪",
            skills = makeSkills(
                "弹幕风暴", "扫射敌方多名单位，造成195%范围压制伤害。",
                "重武组装", "委任【装备锻造炉】产出每星 +12%。",
                "火力倾泻", "普攻有35%概率附加额外溅射。",
                "枪管过热", "越战越勇，每轮射击攻击力 +5%。"
            ),
            pixelConfig = PixelUnitConfig("ironwrist", PixelBodyTemplate.HUMAN, PixelWeaponType.LASER_CANNON, "#4A5240", "#292E24", "#C8A258", "#FF7A2F", "#8A94A6"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.FULL_HELMET, HeroPortraitWeapon.ORBITAL_CANNON, "#4E5942", "#272D22", "#FFA43B", 5f),
            combatArchetype = HeroCombatArchetype.BURN_AOE
        ),
        HeroTemplate(
            id = "lorraine", name = "圣歌牧师·洛琳", title = "烈焰誓约 · 群体圣歌回血",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.BLUE, role = HeroRole.SUPPORT,
            quote = "“聆听星海圣歌，伤痛将在圣光中退散。”",
            baseAtk = 215, baseHp = 2240, baseDef = 118, baseSpeed = 1.08f,
            preferredCabin = CabinType.STARCH_BAY, cabinBonusPerStarPct = 13,
            weaponName = "圣歌鎏金法杖",
            skills = makeSkills(
                "赞美圣歌", "为全体友军回复155%攻击力的生命。",
                "圣歌鼓舞", "委任【合成淀粉舱】士气与全舰产出每星 +13%。",
                "圣洁光环", "全体友军防御 +10%。",
                "复苏之光", "治疗暴击时额外回复目标 15 能量。"
            ),
            pixelConfig = PixelUnitConfig("lorraine", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#8C1D24", "#4A0D12", "#F5DF98", "#FFD25A", "#EBD08A"),
            visual = HeroVisualSpec(HeroSilhouette.SISTER_ROBE, HeroHeadgear.SILVER_HALO, HeroPortraitWeapon.STAFF, "#911E28", "#480C14", "#FFE07D", -4f),
            combatArchetype = HeroCombatArchetype.HEAL_ALL
        ),
        HeroTemplate(
            id = "tesla", name = "电弧步兵·特斯拉", title = "齿轮修会 · 连锁高压闪电",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.BLUE, role = HeroRole.RANGED,
            quote = "“高压电弧已蓄能，准备迎接机魂雷罚！”",
            baseAtk = 268, baseHp = 2050, baseDef = 112, baseSpeed = 1.16f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY, cabinBonusPerStarPct = 13,
            weaponName = "电弧卡宾步枪",
            skills = makeSkills(
                "连锁电弧", "发射跳弹闪电击打3名敌人，造成210%能量伤害。",
                "电解提纯", "委任【普罗米精炼厂】产出每星 +13%。",
                "高压电容", "技能伤害提升 +18%。",
                "麻痹电击", "被闪电击中的敌人攻速降低 20%。"
            ),
            pixelConfig = PixelUnitConfig("tesla", PixelBodyTemplate.HUMAN, PixelWeaponType.LASER_CANNON, "#751D26", "#2E1216", "#C8A258", "#66E3FF", "#38FF7A"),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.SNIPER_RIFLE, "#701E2C", "#241118", "#66E3FF", 6f),
            combatArchetype = HeroCombatArchetype.ORBITAL_BEAM
        ),

        // ==================== 紫色·史诗 (6名，初始3星，合成需20片) ====================
        HeroTemplate(
            id = "gore", name = "链锯屠夫·戈尔", title = "艾斯塔铁卫 · 开局铁链钩杀坦克",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.PURPLE, role = HeroRole.TANK,
            quote = "“后排的懦夫，过来尝尝链锯的咆哮！”",
            baseAtk = 305, baseHp = 4100, baseDef = 235, baseSpeed = 0.96f,
            preferredCabin = CabinType.TRACTOR_ARRAY, cabinBonusPerStarPct = 18,
            weaponName = "噬铁链锯 & 虚空锚链",
            portraitDrawableRes = R.drawable.img_hero_gore_1796736604735,
            skills = makeSkills(
                "死亡锚钩【标志机制】", "开局发射实体高压铁链，将敌方后排脆皮直接拖至前排集火易伤 +38%！",
                "重锚牵引", "委任【牵引钩阵列】打捞与废铁产出每星 +18%。",
                "链锯撕裂", "普攻附加 18% 吸血，稳固前排防线。",
                "血怒屠戮", "钩中目标后自身减伤 35% 并持续嘲讽敌阵。"
            ),
            pixelConfig = PixelUnitConfig("gore", PixelBodyTemplate.ARMORED, PixelWeaponType.HOOK_CHAIN, "#2E333E", "#191C22", "#C8A258", "#FF3333", "#CBD5E1"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.FULL_HELMET, HeroPortraitWeapon.CHAIN_HOOK, "#323847", "#1B1E26", "#FF3B4D", -6f),
            combatArchetype = HeroCombatArchetype.HOOK_TANK
        ),
        HeroTemplate(
            id = "vera", name = "圣焰修女·薇拉", title = "烈焰誓约 · 大群奶+圣盾核心",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.PURPLE, role = HeroRole.SUPPORT,
            quote = "“以烛火庇佑行商，以圣焰焚尽腐朽。”",
            baseAtk = 285, baseHp = 2900, baseDef = 152, baseSpeed = 1.10f,
            preferredCabin = CabinType.STARCH_BAY, cabinBonusPerStarPct = 18,
            weaponName = "纯洁圣火权杖",
            skills = makeSkills(
                "圣焰祷言", "为全体友军回复215%攻击的生命并附加圣焰护盾。",
                "甲板抚慰", "委任【合成淀粉舱】船员士气与产出每星 +18%。",
                "火漆庇护", "血量最低队友常驻 16% 减伤。",
                "不灭赞歌", "治疗溢出转为护盾并提升全队 18% 攻击。"
            ),
            pixelConfig = PixelUnitConfig("vera", PixelBodyTemplate.HUMAN, PixelWeaponType.STAFF, "#7D1620", "#3B0A10", "#EBD08A", "#FF9933", "#FFD25A"),
            visual = HeroVisualSpec(HeroSilhouette.SISTER_ROBE, HeroHeadgear.SILVER_HALO, HeroPortraitWeapon.STAFF, "#8C1826", "#3D0A12", "#FF9933", 4f),
            combatArchetype = HeroCombatArchetype.HEAL_ALL
        ),
        HeroTemplate(
            id = "omega", name = "齿轮贤者·欧米茄", title = "齿轮修会 · 炮台+暴击光环",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.PURPLE, role = HeroRole.TECH,
            quote = "“血肉苦弱，唯精密齿轮与翠绿数据永恒。”",
            baseAtk = 330, baseHp = 2580, baseDef = 148, baseSpeed = 1.20f,
            preferredCabin = CabinType.GEAR_FOUNDRY, cabinBonusPerStarPct = 18,
            weaponName = "电弧伺服权臂",
            skills = makeSkills(
                "超频炮台射线", "发射翠绿激光穿透敌阵，造成245%伤害并赋予全队暴击光环。",
                "神圣校准", "委任【装备锻造炉】全局产出与锻造减耗每星 +18%。",
                "伺服加速", "提升后排友军 20% 攻击速度。",
                "机魂共鸣", "释放必杀技时为全体友军回复 22 点能量。"
            ),
            pixelConfig = PixelUnitConfig("omega", PixelBodyTemplate.ARMORED, PixelWeaponType.LASER_CANNON, "#7D1A21", "#330D11", "#C8A258", "#38FF7A", "#38FF7A"),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.HOOD, HeroPortraitWeapon.ORBITAL_CANNON, "#871C24", "#2E0C10", "#38FF7A", -5f),
            combatArchetype = HeroCombatArchetype.ORBITAL_BEAM
        ),
        HeroTemplate(
            id = "klaus", name = "铁面政委·克劳斯", title = "凡人星防军 · 全队狂暴增伤",
            faction = Faction.IMPERIAL_GUARD, rarity = HeroRarity.PURPLE, role = HeroRole.FIGHTER,
            quote = "“一步不退！谁敢怯战，先吃我的处决手枪！”",
            baseAtk = 315, baseHp = 2850, baseDef = 158, baseSpeed = 1.15f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 17,
            weaponName = "政委链锯佩剑",
            skills = makeSkills(
                "铁血督战令", "挥剑鼓舞全队，使全体友军攻击力 +28%、攻速 +20%！",
                "严明军纪", "委任【舰桥圣坛】全局产出每星 +17%。",
                "绝不溃退", "全队免疫恐惧并提升 12% 暴击。",
                "死战到底", "友军血量越低，督战增伤幅度越高。"
            ),
            pixelConfig = PixelUnitConfig("klaus", PixelBodyTemplate.HUMAN, PixelWeaponType.CHAINSWORD, "#1C1E26", "#8C1D24", "#E0B85A", "#FF4444", "#CBD5E1"),
            visual = HeroVisualSpec(HeroSilhouette.GUARD_INFANTRY, HeroHeadgear.OFFICER_CAP, HeroPortraitWeapon.CHAINSWORD, "#202430", "#7D1A22", "#FF4D4D", 5f),
            combatArchetype = HeroCombatArchetype.ENERGY_BOOST
        ),
        HeroTemplate(
            id = "nightblade", name = "幽灵刺客·夜刃", title = "浪商私军 · 闪现切后排刺客",
            faction = Faction.ROGUE_TRADERS, rarity = HeroRarity.PURPLE, role = HeroRole.ASSASSIN,
            quote = "“星穹商盟不养闲人，也不留活口。”",
            baseAtk = 365, baseHp = 2350, baseDef = 115, baseSpeed = 1.38f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY, cabinBonusPerStarPct = 17,
            weaponName = "相位影刃双匕",
            skills = makeSkills(
                "影袭斩喉", "无视前排直切敌方后排脆皮，造成315%暴击伤害！",
                "暗影走私", "委任【普罗米精炼厂】燃料产出每星 +17%。",
                "相位闪避", "自带 22% 闪避与 20% 暴击率。",
                "致命追猎", "击杀目标后立刻回复 45 点能量并刷新攻速。"
            ),
            pixelConfig = PixelUnitConfig("nightblade", PixelBodyTemplate.HUMAN, PixelWeaponType.SCYTHE, "#181C26", "#2F193B", "#C8A258", "#B36BFF", "#66E3FF"),
            visual = HeroVisualSpec(HeroSilhouette.SNIPER_CLOAK, HeroHeadgear.HOOD, HeroPortraitWeapon.DUAL_BLADES, "#231B36", "#110D1C", "#C084FC", -8f),
            combatArchetype = HeroCombatArchetype.EXECUTION_ASSASSIN
        ),
        HeroTemplate(
            id = "rex", name = "热熔老兵·雷克斯", title = "艾斯塔铁卫 · 百分比破甲大魔克星",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.PURPLE, role = HeroRole.RANGED,
            quote = "“管你什么混沌大魔，热熔射线面前众生平等！”",
            baseAtk = 345, baseHp = 2980, baseDef = 165, baseSpeed = 1.06f,
            preferredCabin = CabinType.MACHINE_FORGE, cabinBonusPerStarPct = 18,
            weaponName = "重型热熔融毁炮",
            skills = makeSkills(
                "热熔穿心炮", "对高血量/BOSS目标造成250%伤害 + 目标最大生命 12% 额外熔毁伤害！",
                "高温熔炼", "委任【机魂熔炉】陶钢产出每星 +18%。",
                "屠魔老兵", "对BOSS及重甲单位伤害额外 +35%。",
                "零距过热", "每次射击削减目标 25% 护甲。"
            ),
            pixelConfig = PixelUnitConfig("rex", PixelBodyTemplate.ARMORED, PixelWeaponType.FLAMER, "#3A3F4B", "#1F242D", "#E0B85A", "#FF6A2B", "#FF9A3D"),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.FLAMER, "#434A59", "#212630", "#FF7326", 4f),
            combatArchetype = HeroCombatArchetype.PERCENT_MELTA
        ),

        // ==================== 金色·传说 (4名，初始3星，合成需30片) ====================
        HeroTemplate(
            id = "tielong", name = "星界重锤·铁龙", title = "艾斯塔铁卫 · 6元首充开荒主力",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.GOLD, role = HeroRole.FIGHTER,
            quote = "“黄金商敕所至，废铁亦可铸雷霆！”",
            baseAtk = 420, baseHp = 3950, baseDef = 225, baseSpeed = 1.08f,
            preferredCabin = CabinType.MACHINE_FORGE, cabinBonusPerStarPct = 22,
            weaponName = "圣雷战锤·苍穹审判",
            portraitDrawableRes = R.drawable.img_hero_tielong_1796736604838,
            skills = makeSkills(
                "苍穹雷霆审判", "触发金色大招横幅！雷锤震击全体前排造成310%伤害并眩晕！",
                "熔炉督造", "委任【机魂熔炉】陶钢产出每星 +22%。",
                "陶钢圣盾", "开场获得 24% 最大生命护盾。",
                "铁龙不屈", "血量低于45%触发雷霆过载，伤害 +45% 并回复 25% 生命。"
            ),
            pixelConfig = PixelUnitConfig("tielong", PixelBodyTemplate.ARMORED, PixelWeaponType.THUNDER_HAMMER, "#242A36", "#8C1D24", "#EBD08A", "#FFE87A", "#FFD54F", hasBossAura = true),
            visual = HeroVisualSpec(HeroSilhouette.HEAVY_ARMOR, HeroHeadgear.CROWN, HeroPortraitWeapon.HEAVY_HAMMER, "#2A3242", "#8C1D24", "#FFE87A", -5f),
            combatArchetype = HeroCombatArchetype.STANDARD_MELEE
        ),
        HeroTemplate(
            id = "lanbo", name = "断刃·蓝波", title = "浪商私军 · S1人权攻速吸血主C",
            faction = Faction.ROGUE_TRADERS, rarity = HeroRarity.GOLD, role = HeroRole.ASSASSIN,
            quote = "“残刃不断，虚空诸敌便无安眠之日。”",
            baseAtk = 515, baseHp = 3150, baseDef = 158, baseSpeed = 1.42f,
            preferredCabin = CabinType.PROMETHIUM_REFINERY, cabinBonusPerStarPct = 22,
            weaponName = "熔核断刃·焚星",
            portraitDrawableRes = R.drawable.img_hero_lanbo_1796736605784,
            skills = makeSkills(
                "赤焰断空连斩", "触发金色大招横幅！极速三连斩造成380%炙烤伤害并吸血 40%！",
                "高能提纯", "委任【普罗米精炼厂】燃料产出每星 +22%。",
                "孤狼猎杀", "每次攻击叠加攻速与暴击，普攻附带 25% 吸血。",
                "绝境焚城", "每第3刀必暴击并溅射全体敌军！"
            ),
            pixelConfig = PixelUnitConfig("lanbo", PixelBodyTemplate.ARMORED, PixelWeaponType.GREAT_AXE, "#1B1F28", "#4A1216", "#E0B85A", "#FF3B3B", "#FF6A2B", hasBossAura = true),
            visual = HeroVisualSpec(HeroSilhouette.SNIPER_CLOAK, HeroHeadgear.BIONIC_EYE, HeroPortraitWeapon.DUAL_BLADES, "#1F2430", "#69181F", "#FF5238", 7f),
            combatArchetype = HeroCombatArchetype.LIFESTEAL_CARRY
        ),
        HeroTemplate(
            id = "seraphina", name = "圣火大修女·塞拉菲娜", title = "烈焰誓约 · 圣翼全屏AOE+团队急救",
            faction = Faction.FLAME_OATH, rarity = HeroRarity.GOLD, role = HeroRole.SUPPORT,
            quote = "“展开炽天使圣翼，净化这片被混沌污染的星海！”",
            baseAtk = 435, baseHp = 3550, baseDef = 190, baseSpeed = 1.18f,
            preferredCabin = CabinType.STARCH_BAY, cabinBonusPerStarPct = 22,
            weaponName = "炽焰圣翼大剑",
            skills = makeSkills(
                "炽翼降世", "触发金色大招横幅！全屏圣火造成260%范围炙烤，同时为全体友军大额急救！",
                "圣翼赐福", "委任【合成淀粉舱】全舰士气与产出每星 +22%。",
                "天使光环", "在场时我方全体治疗与伤害提升 +16%。",
                "涅槃重生", "濒死队友自动触发一次圣火护盾急救。"
            ),
            pixelConfig = PixelUnitConfig("seraphina", PixelBodyTemplate.ARMORED, PixelWeaponType.STAFF, "#9E1B24", "#D9CBB0", "#FFF0A6", "#FF9933", "#FFD25A", hasBossAura = true, hasWings = true),
            visual = HeroVisualSpec(HeroSilhouette.PRIMARCH_WINGS, HeroHeadgear.SILVER_HALO, HeroPortraitWeapon.STAFF, "#A81C28", "#5E1119", "#FFB84D", -3f),
            combatArchetype = HeroCombatArchetype.HEAL_ALL
        ),
        HeroTemplate(
            id = "cawlton", name = "铸造大贤者·考尔顿", title = "齿轮修会 · 轨道激光+全舰产速大师",
            faction = Faction.COG_CONCLAVE, rarity = HeroRarity.GOLD, role = HeroRole.TECH,
            quote = "“启动轨道聚焦矩阵，将一切血肉异端化为标准数据！”",
            baseAtk = 465, baseHp = 3420, baseDef = 200, baseSpeed = 1.15f,
            preferredCabin = CabinType.GEAR_FOUNDRY, cabinBonusPerStarPct = 28,
            weaponName = "轨道脉冲重炮阵列",
            skills = makeSkills(
                "轨道湮灭激光", "触发金色大招横幅！召唤翠绿轨道激光轰击全体敌军造成295%能量破甲伤！",
                "铸造圣典", "委任【装备锻造炉】全舰所有产出每星 +28%（超级经营王）！",
                "机械神佑", "全队攻速 +18% 且技能伤害 +15%。",
                "星舰火力支援", "每释放两次普攻自动触发一次免费轨道副炮。"
            ),
            pixelConfig = PixelUnitConfig("cawlton", PixelBodyTemplate.ARMORED, PixelWeaponType.LASER_CANNON, "#8C1D24", "#2B2F3A", "#E0B85A", "#38FF7A", "#66E3FF", hasBossAura = true, hasHeavyCannon = true),
            visual = HeroVisualSpec(HeroSilhouette.MECH_TENTACLES, HeroHeadgear.CROWN, HeroPortraitWeapon.ORBITAL_CANNON, "#941E28", "#2B242A", "#38FF7A", 5f),
            combatArchetype = HeroCombatArchetype.ORBITAL_BEAM
        ),

        // ==================== 红色·超凡 (2名，初始4星，合成需50片) ====================
        HeroTemplate(
            id = "cassius", name = "寒星统帅·卡修斯", title = "艾斯塔铁卫 · 第6天投放·冰霜清屏霸体",
            faction = Faction.ASTAR_GUARD, rarity = HeroRarity.RED, role = HeroRole.FIGHTER,
            quote = "“星海冻土之下，一切异端皆俯首称臣！”",
            baseAtk = 610, baseHp = 4650, baseDef = 265, baseSpeed = 1.28f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 30,
            weaponName = "霜冕圣遗巨剑",
            portraitDrawableRes = R.drawable.img_hero_cassius_1796736608638,
            skills = makeSkills(
                "极寒星陨敕令", "触发红色超凡大招横幅！全屏冰霜轨道轰炸造成340%清屏伤害并冻结敌军！",
                "商敕威权", "委任【舰桥圣坛】全旗舰所有产出每星 +30%！",
                "寒星霸体", "全程霸体免控，我方全体暴击 +20%、终伤 +18%。",
                "永冻冠冕", "冻结敌军承受 +45% 易伤，斩杀刷新高额冰霜护盾。"
            ),
            pixelConfig = PixelUnitConfig("cassius", PixelBodyTemplate.ARMORED, PixelWeaponType.CHAINSWORD, "#26334D", "#9C1826", "#F5DF98", "#66E3FF", "#9AF2FF", hasBossAura = true, hasWings = true),
            visual = HeroVisualSpec(HeroSilhouette.PRIMARCH_WINGS, HeroHeadgear.CROWN, HeroPortraitWeapon.CHAINSWORD, "#25395C", "#8C1826", "#66E3FF", -4f),
            combatArchetype = HeroCombatArchetype.FROST_NUKE
        ),
        HeroTemplate(
            id = "valdor", name = "金座裁决官·瓦尔多", title = "浪商私军 · 皇庭禁卫·无视防御真伤斩杀",
            faction = Faction.ROGUE_TRADERS, rarity = HeroRarity.RED, role = HeroRole.ASSASSIN,
            quote = "“吾乃金座之矛，凡违逆商敕者，皆以真伤裁决！”",
            baseAtk = 660, baseHp = 4350, baseDef = 245, baseSpeed = 1.36f,
            preferredCabin = CabinType.BRIDGE_SANCTUM, cabinBonusPerStarPct = 30,
            weaponName = "金座阿波罗守卫长戟",
            skills = makeSkills(
                "金座真伤裁决", "触发红色超凡大招横幅！瞬杀锁定敌方核心，造成450%无视护甲真实伤害！",
                "皇庭敕令", "委任【舰桥圣坛】全舰产出与打捞收益每星 +30%！",
                "禁卫金甲", "自身无视敌方 60% 护甲与护盾，暴击伤害 +40%。",
                "不朽裁决", "斩杀目标后立刻对全体敌军追加一次金色冲击波！"
            ),
            pixelConfig = PixelUnitConfig("valdor", PixelBodyTemplate.ARMORED, PixelWeaponType.SCYTHE, "#C8A258", "#8C1D24", "#FFF5C2", "#FF3B4D", "#FFE680", hasBossAura = true, hasWings = true),
            visual = HeroVisualSpec(HeroSilhouette.PRIMARCH_WINGS, HeroHeadgear.CROWN, HeroPortraitWeapon.POWER_HALBERD, "#D4AE5E", "#8C1D24", "#FF3B4D", 4f),
            combatArchetype = HeroCombatArchetype.EXECUTION_ASSASSIN
        )
    )

    val byId: Map<String, HeroTemplate> = allHeroes.associateBy { it.id }
}
