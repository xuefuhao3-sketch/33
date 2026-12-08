package com.example.data.catalog

import com.example.data.model.GameMode
import com.example.data.model.TacticalMap
import com.example.data.model.TacticalSector
import com.example.data.model.ThreatLevel

object DeltaForceCatalog {

    val maps: List<TacticalMap> = listOf(
        TacticalMap(
            id = "zero_dam",
            name = "零号大坝",
            mode = GameMode.HAZARD_OPS,
            description = "核心高价值行政楼与水泥厂三角区，交火高频，注意大坝闸门撤离时机。",
            sectors = listOf(
                TacticalSector("zd_admin", "A1", "行政楼", ThreatLevel.CRITICAL, 0.50f, 0.24f, "核心高资区，东西两侧楼道易卡视角，谨防二楼拉栓与红狼突进"),
                TacticalSector("zd_barracks", "B1", "军营", ThreatLevel.HIGH, 0.24f, 0.34f, "前期刷人密集区，通往行政楼西侧的必经缓冲带"),
                TacticalSector("zd_substation", "B2", "变电站", ThreatLevel.HIGH, 0.74f, 0.44f, "行政楼东侧高台衔接位，适合架枪截击撤离队伍"),
                TacticalSector("zd_cement", "C1", "水泥厂", ThreatLevel.ELEVATED, 0.22f, 0.62f, "掩体复杂，多集装箱与厂房二层，适合打游击拉扯"),
                TacticalSector("zd_visitor", "C2", "游客中心", ThreatLevel.ELEVATED, 0.78f, 0.74f, "南侧低风险补给与拉扯点，方便绕后前往撤离点"),
                TacticalSector("zd_extract_east", "EX1", "东侧管道撤离点", ThreatLevel.HIGH, 0.84f, 0.22f, "条件/限时撤离点，容易遭遇变电站与行政楼方向蹲守", isExtraction = true),
                TacticalSector("zd_extract_west", "EX2", "河道拉闸撤离", ThreatLevel.ELEVATED, 0.16f, 0.82f, "需注意桥头高打低，撤离前建议封烟", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "layali_grove",
            name = "长弓溪谷",
            mode = GameMode.HAZARD_OPS,
            description = "开阔丘陵与大型酒店建筑群交错，中远距离狙击威胁极大。",
            sectors = listOf(
                TacticalSector("lg_hotel", "A1", "钻石皇后酒店", ThreatLevel.CRITICAL, 0.48f, 0.30f, "全图最高战利品热点，多入口走廊与庭院交火激烈"),
                TacticalSector("lg_radar", "A2", "雷达站", ThreatLevel.HIGH, 0.76f, 0.24f, "北部制高点，视野辐射半张地图，警惕连狙与露娜侦察"),
                TacticalSector("lg_station", "B1", "阿米亚小镇", ThreatLevel.ELEVATED, 0.24f, 0.46f, "巷战房区，适合近战冲锋枪与绕翼转移"),
                TacticalSector("lg_train", "B2", "火车站", ThreatLevel.HIGH, 0.56f, 0.62f, "中部交通枢纽，撤离与补给交汇必争之地"),
                TacticalSector("lg_wharf", "EX1", "南侧码头撤离点", ThreatLevel.ELEVATED, 0.34f, 0.84f, "开阔水域边缘，务必提前排山坡灌木伏兵", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "brakkesh",
            name = "巴克什",
            mode = GameMode.HAZARD_OPS,
            description = "密集巷战与巴别塔垂直多层攻防，声音信息判断极为关键。",
            sectors = listOf(
                TacticalSector("bk_babel", "A1", "巴别塔", ThreatLevel.CRITICAL, 0.52f, 0.26f, "多层垂直立体战场，电梯与楼梯声源易误判，需清晰报楼层"),
                TacticalSector("bk_museum", "B1", "博物馆", ThreatLevel.HIGH, 0.26f, 0.46f, "室内展厅穿插多，适合牧羊人陷阱与骇爪静步"),
                TacticalSector("bk_market", "B2", "集市巷区", ThreatLevel.ELEVATED, 0.74f, 0.52f, "转角极多，注意楼顶老六与拐角闪身枪"),
                TacticalSector("bk_extract", "EX1", "停机坪撤离点", ThreatLevel.CRITICAL, 0.50f, 0.82f, "拉闸后全图高亮预警，需提前占据周边二楼控场", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "space_city",
            name = "航天基地",
            mode = GameMode.HAZARD_OPS,
            description = "高门槛强竞技图，核心发射区与总裁室争夺极其残酷，撤离机制严格。",
            sectors = listOf(
                TacticalSector("sc_core", "A1", "核心发射区", ThreatLevel.CRITICAL, 0.50f, 0.32f, "重装满编队主战场，中控桥与黑室通道火力极猛"),
                TacticalSector("sc_ceo", "A2", "总裁室连廊", ThreatLevel.CRITICAL, 0.68f, 0.26f, "高频架枪点，需要道具撕开口子后再推进"),
                TacticalSector("sc_dorm", "B1", "宿舍与打印室", ThreatLevel.HIGH, 0.24f, 0.50f, "外围发育与打野队聚集点，注意桥头堵截"),
                TacticalSector("sc_extract", "EX1", "飞升者撤离区", ThreatLevel.CRITICAL, 0.50f, 0.80f, "开闸倒计时压力巨大，需预留烟雾与手雷守点", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "ascension",
            name = "攀升",
            mode = GameMode.HAVOC_WARFARE,
            description = "海岸滩头向山顶灯塔逐层推进，高低差与载具压制明显。",
            sectors = listOf(
                TacticalSector("as_beach", "A", "滩头防线", ThreatLevel.HIGH, 0.24f, 0.74f, "进攻方起始滩头，利用烟雾弹掩护步兵冲破机枪阵地"),
                TacticalSector("as_bunker", "B", "山腰碉堡群", ThreatLevel.CRITICAL, 0.50f, 0.50f, "核心绞肉机，侧翼小路绕后比正面硬冲效率高"),
                TacticalSector("as_tower", "C", "山顶灯塔", ThreatLevel.CRITICAL, 0.72f, 0.22f, "最终制高点，注意防空与反坦克导弹清理载具")
            )
        ),
        TacticalMap(
            id = "cracked",
            name = "烬区",
            mode = GameMode.HAVOC_WARFARE,
            description = "中东废墟城镇战，建筑可破坏，巷道与坦克通道并存。",
            sectors = listOf(
                TacticalSector("cr_plaza", "A", "中心广场", ThreatLevel.CRITICAL, 0.50f, 0.48f, "载具与步兵混合交火点，切勿无掩体横穿"),
                TacticalSector("cr_ruins", "B", "西侧废墟楼", ThreatLevel.HIGH, 0.24f, 0.36f, "二楼架枪窗口多，可用威龙C4或乌鲁鲁巡飞弹清楼"),
                TacticalSector("cr_depot", "C", "东侧油库", ThreatLevel.ELEVATED, 0.76f, 0.64f, "侧翼绕点关键路径，适合放置重生信标")
            )
        )
    )

    val quickIntelPresets: List<String> = listOf(
        "行政楼东侧听到两个大脚步，对面开大招准备冲脸",
        "队友倒地一个，我甲碎了缺手术包，对面在门口卡视角",
        "包里刚摸出大红，现在想避战安全摸去撤离点",
        "远处山坡有狙击手架我们，过不去马路",
        "听到拉闸声，前方撤离点疑似有满编队蹲守"
    )

    fun mapsForMode(mode: GameMode): List<TacticalMap> =
        maps.filter { it.mode == mode }

    fun findMap(mapId: String): TacticalMap =
        maps.firstOrNull { it.id == mapId } ?: maps.first()
}
