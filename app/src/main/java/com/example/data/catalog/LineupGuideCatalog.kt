package com.example.data.catalog

import com.example.data.model.GadgetLineup
import com.example.data.model.LineupPurpose
import com.example.data.model.OperatorRole

object LineupGuideCatalog {

    val lineups: List<GadgetLineup> = listOf(
        // ==================== 零号大坝 (Zero Dam) ====================
        GadgetLineup(
            id = "zd_luna_admin_recon",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_admin",
            sectorName = "行政楼",
            operator = OperatorRole.LUNA,
            gadgetName = "侦察箭矢",
            purpose = LineupPurpose.RECON,
            title = "行政楼东/西楼全覆盖透视箭",
            standPoint = "行政楼北侧外部集装箱斜坡后方掩体",
            aimCue = "准星对准行政楼顶层避雷针右侧约1个身位，抬高至屋檐上方15°",
            landingEffect = "落点挂在行政楼外墙二楼横梁，可直接扫描东楼大厅、二楼走廊与拉闸区敌方人数",
            timingTip = "进楼摸金或劝架前必射，先确认有没有老六架楼梯",
            elevationDeg = 38,
            powerLabel = "满蓄力直飞"
        ),
        GadgetLineup(
            id = "zd_luna_admin_shock",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_admin",
            sectorName = "行政楼",
            operator = OperatorRole.LUNA,
            gadgetName = "电击箭矢",
            purpose = LineupPurpose.DENIAL,
            title = "东楼二楼楼梯口反强冲封锁箭",
            standPoint = "行政楼东楼二楼走廊柱子内侧（不露头位置）",
            aimCue = "准星瞄准楼梯转角正上方白色门框左沿，开启1次反弹",
            landingEffect = "电击箭反弹落入一二楼转角平台，持续电伤逼退开大冲脸的红狼/威龙",
            timingTip = "听到一楼大脚步或外骨骼启动音效瞬间立刻放箭",
            elevationDeg = -8,
            powerLabel = "一次反弹卡门"
        ),
        GadgetLineup(
            id = "zd_dwolf_admin_cannon",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_admin",
            sectorName = "行政楼",
            operator = OperatorRole.D_WOLF,
            gadgetName = "三联装手炮",
            purpose = LineupPurpose.BREACH,
            title = "行政楼一楼大厅柱后清点手炮",
            standPoint = "行政楼西侧正门外侧花坛掩体旁",
            aimCue = "准星抬高对准大厅内侧正门门楣上缘，三连发向左右门柱各偏半格",
            landingEffect = "爆炸范围覆盖门后左右双侧架枪死角，逼迫卡门敌人强制位移并掉甲",
            timingTip = "先打手炮逼出走位，听到碎甲声立刻开外骨骼拉出补枪",
            elevationDeg = 14,
            powerLabel = "平射破门溅射"
        ),
        GadgetLineup(
            id = "zd_vyron_admin_c4",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_admin",
            sectorName = "行政楼",
            operator = OperatorRole.VYRON,
            gadgetName = "磁吸炸弹 + 喷气推进",
            purpose = LineupPurpose.BREACH,
            title = "行政楼二楼阳台飞身破点",
            standPoint = "行政楼南侧外墙货车车厢顶部",
            aimCue = "准星锁向二楼破碎窗户上沿，起跳同时向斜上方喷气并甩出磁吸炸弹",
            landingEffect = "越过正面楼梯架枪线直接切入二楼侧翼，磁吸炸弹封死走廊回防口",
            timingTip = "队友在正门吸引枪线开火时再起跳切入，避免单人被集火",
            elevationDeg = 32,
            powerLabel = "喷气跳投切入"
        ),
        GadgetLineup(
            id = "zd_uluru_substation_missile",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_substation",
            sectorName = "变电站",
            operator = OperatorRole.ULURU,
            gadgetName = "巡飞弹",
            purpose = LineupPurpose.BREACH,
            title = "变电站高台狙击位远程逼退弹",
            standPoint = "行政楼东侧外墙低坡石头后（完全隐蔽）",
            aimCue = "朝变电站方向45°仰角起飞，飞越围墙后垂直俯冲变电站变压器二层走廊",
            landingEffect = "精准炸毁高台架枪位并打残架狙敌人，掩护全队无伤跨过东侧公路",
            timingTip = "过马路去东侧撤离点前先放巡飞弹清掉变电站高台视野",
            elevationDeg = 45,
            powerLabel = "高抛越墙俯冲"
        ),
        GadgetLineup(
            id = "zd_shepherd_barracks_trap",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_barracks",
            sectorName = "军营",
            operator = OperatorRole.SHEPHERD,
            gadgetName = "声波陷阱",
            purpose = LineupPurpose.DENIAL,
            title = "军营二楼铁门反劝架双陷阱",
            standPoint = "军营主楼二楼门内侧视觉盲区墙壁",
            aimCue = "准星贴着门框内侧齐胸高度放置第一个，楼梯拐角上方墙面放置第二个",
            landingEffect = "外部进门无法提前打掉陷阱，触发后大幅减速并暴露敌人位置",
            timingTip = "刚打完一队正在舔包修甲时，第一时间封好入口防劝架",
            elevationDeg = 0,
            powerLabel = "盲区贴墙布设"
        ),
        GadgetLineup(
            id = "zd_stinger_extract_smoke",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_extract_east",
            sectorName = "东侧管道撤离点",
            operator = OperatorRole.STINGER,
            gadgetName = "烟幕无人机",
            purpose = LineupPurpose.SMOKE_EXTRACT,
            title = "东侧管道撤离点长烟幕护航道",
            standPoint = "管道口外侧15米斜坡凹槽掩体后",
            aimCue = "准星平指管道入口至撤离圈中心连线，长按操控无人机划出弧形烟墙",
            landingEffect = "同时切断变电站高台与行政楼东窗两条远程架枪视线，安全读条撤离",
            timingTip = "撤离倒计时剩12秒时释放，确保烟雾撑到完成撤离",
            elevationDeg = 6,
            powerLabel = "弧线封锁视野"
        ),
        GadgetLineup(
            id = "zd_hackclaw_cement_knife",
            mapId = "zero_dam",
            mapName = "零号大坝",
            sectorId = "zd_cement",
            sectorName = "水泥厂",
            operator = OperatorRole.HACKCLAW,
            gadgetName = "信号破译器 + 数据飞刀",
            purpose = LineupPurpose.RECON,
            title = "水泥厂厂房静步摸排沉默刀",
            standPoint = "水泥厂南侧集装箱夹道阴影处",
            aimCue = "先开破译器确认二楼电子信号数量，准星对准二楼铁窗下沿投掷飞刀",
            landingEffect = "沉默范围内的敌方牧羊人陷阱/露娜探测，创造无声近身机会",
            timingTip = "摸进厂房前开扫描，有陷阱或敌人技能时先扔飞刀再静步上楼",
            elevationDeg = 18,
            powerLabel = "中距精准直投"
        ),

        // ==================== 航天基地 (Space City) ====================
        GadgetLineup(
            id = "sc_luna_core_recon",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_core",
            sectorName = "核心发射区",
            operator = OperatorRole.LUNA,
            gadgetName = "侦察箭矢",
            purpose = LineupPurpose.RECON,
            title = "中控桥头探测黑室与发射台高空箭",
            standPoint = "中控桥西侧入口立柱掩体后",
            aimCue = "准星对准火箭发射架顶部红色警示灯上方两指位置，满蓄力射出",
            landingEffect = "高空悬挂覆盖黑室出口与发射台二层平台，提前抓出黑室蹲守队",
            timingTip = "准备过桥抢发射区或总裁室前发射，避免过桥被双架瞬秒",
            elevationDeg = 42,
            powerLabel = "满蓄力高空"
        ),
        GadgetLineup(
            id = "sc_uluru_ceo_cover",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_ceo",
            sectorName = "总裁室连廊",
            operator = OperatorRole.ULURU,
            gadgetName = "速凝掩体 + 巡飞弹",
            purpose = LineupPurpose.BREACH,
            title = "总裁室连廊强过点速凝盾+逼退弹",
            standPoint = "总裁室连廊中段玻璃侧墙",
            aimCue = "先往连廊正前方地面斜45°拍下速凝掩体，再贴墙仰角发射巡飞弹绕入总裁室门内",
            landingEffect = "硬造单向掩体隔断总裁室直架大狙，巡飞弹逼退门后所有架枪位",
            timingTip = "连廊对枪陷入僵持或队友倒在过道需要拉人时立刻架掩体",
            elevationDeg = 28,
            powerLabel = "立盾+弯道制导"
        ),
        GadgetLineup(
            id = "sc_vyron_ceo_c4",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_ceo",
            sectorName = "总裁室连廊",
            operator = OperatorRole.VYRON,
            gadgetName = "磁吸炸弹",
            purpose = LineupPurpose.BREACH,
            title = "总裁室保险柜门口反弹C4封杀",
            standPoint = "总裁室正门外侧墙体盲区",
            aimCue = "侧身闪出半步，准星对准门框内侧天花板斜角抛掷磁吸炸弹后立刻喷气后撤",
            landingEffect = "炸弹覆盖总裁室门口与沙发卡点位，逼迫满编守点队分散阵型",
            timingTip = "倒计时引爆前半秒让队友同时丢闪或手雷同步进点",
            elevationDeg = 22,
            powerLabel = "闪身抛投"
        ),
        GadgetLineup(
            id = "sc_dwolf_core_smoke_push",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_core",
            sectorName = "核心发射区",
            operator = OperatorRole.D_WOLF,
            gadgetName = "动力外骨骼 + 战术烟雾",
            purpose = LineupPurpose.SMOKE_EXTRACT,
            title = "黑室转发射台过点高速冲刺",
            standPoint = "黑室东侧出口门内侧",
            aimCue = "往门外斜前方地面10米处丢烟，准星略向下压，开外骨骼贴左侧护栏疾跑",
            landingEffect = "借烟雾掩护与高移速强行穿过中控火力交汇区，抢先占据发射区反斜面",
            timingTip = "不要等烟完全散开，刚爆出烟圈瞬间就开大冲刺抢点",
            elevationDeg = -5,
            powerLabel = "近地封烟强冲"
        ),
        GadgetLineup(
            id = "sc_stinger_extract_smoke",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_extract",
            sectorName = "飞升者撤离区",
            operator = OperatorRole.STINGER,
            gadgetName = "烟幕无人机 + 激素枪",
            purpose = LineupPurpose.SMOKE_EXTRACT,
            title = "飞升者撤离区防堵门双层烟护航",
            standPoint = "撤离区南侧集装箱后方安全位",
            aimCue = "无人机直飞撤离平台中心并横向扫出L型烟幕，提前对两名队友各打一发激素",
            landingEffect = "阻断中控高台与两侧通道全部枪线，高血线硬抗随机盲射完成撤离",
            timingTip = "开闸警报响起后全图队伍都会往这里赶，留满技能最后15秒交",
            elevationDeg = 10,
            powerLabel = "L型双侧封烟"
        ),
        GadgetLineup(
            id = "sc_shepherd_dorm_lock",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_dorm",
            sectorName = "宿舍与打印室",
            operator = OperatorRole.SHEPHERD,
            gadgetName = "声波陷阱 + 声波震爆",
            purpose = LineupPurpose.DENIAL,
            title = "打印室单口守包防强冲连招",
            standPoint = "打印室内部办公桌右侧死角",
            aimCue = "门口内侧地面布陷阱，准星朝走廊顶灯提前预瞄，触发瞬间直接引爆声波震爆",
            landingEffect = "双减速叠加让强突进来的敌人在门口彻底失控，几乎必掉一人",
            timingTip = "在宿舍楼摸到高价值物资被追击时，退进打印室反杀追兵",
            elevationDeg = 4,
            powerLabel = "守门伏击连招"
        ),
        GadgetLineup(
            id = "sc_hackclaw_core_silent",
            mapId = "space_city",
            mapName = "航天基地",
            sectorId = "sc_core",
            sectorName = "核心发射区",
            operator = OperatorRole.HACKCLAW,
            gadgetName = "信号破译器 + 闪光无人机",
            purpose = LineupPurpose.RECON,
            title = "核心区黑室无声摸排与致盲破点",
            standPoint = "黑室一层管道下方台阶处",
            aimCue = "开破译器锁定上方敌方位置轨迹，准星对准楼梯口放出闪光无人机贴墙拐入",
            landingEffect = "不暴露自身枪线即可全盲门口架枪敌人，配合静步直接偷背身",
            timingTip = "确认敌人仅1-2人且背对方向时单摸收益最高",
            elevationDeg = 15,
            powerLabel = "拐角追踪致盲"
        ),

        // ==================== 长弓溪谷 (Layali Grove) ====================
        GadgetLineup(
            id = "lg_luna_hotel_recon",
            mapId = "layali_grove",
            mapName = "长弓溪谷",
            sectorId = "lg_hotel",
            sectorName = "钻石皇后酒店",
            operator = OperatorRole.LUNA,
            gadgetName = "侦察箭矢",
            purpose = LineupPurpose.RECON,
            title = "钻石皇后酒店中庭全览高抛箭",
            standPoint = "酒店西侧围墙外树林石块后",
            aimCue = "准星瞄准酒店正楼尖顶右侧旗杆顶端上方，满蓄力45°射出",
            landingEffect = "落点贯穿酒店露天中庭，能直接标出庭院与二楼走廊走动敌人",
            timingTip = "靠近酒店听到多方枪声准备劝架时先射一箭看清人数",
            elevationDeg = 45,
            powerLabel = "45°满蓄力"
        ),
        GadgetLineup(
            id = "lg_uluru_radar_counter",
            mapId = "layali_grove",
            mapName = "长弓溪谷",
            sectorId = "lg_radar",
            sectorName = "雷达站",
            operator = OperatorRole.ULURU,
            gadgetName = "巡飞弹",
            purpose = LineupPurpose.BREACH,
            title = "雷达站山顶架狙位远程拔点弹",
            standPoint = "雷达站南侧半山腰反斜面岩石后",
            aimCue = "准星朝雷达站白色大球体左侧铁架斜上方发射，绕到铁架背面下压",
            landingEffect = "专打趴在雷达站二层外延架狙的侦察位，直接逼其跳下掩体",
            timingTip = "被山顶连狙压得抬不起头时，先躲反斜面再用巡飞弹反制",
            elevationDeg = 40,
            powerLabel = "反斜面越坡制导"
        ),
        GadgetLineup(
            id = "lg_stinger_wharf_smoke",
            mapId = "layali_grove",
            mapName = "长弓溪谷",
            sectorId = "lg_wharf",
            sectorName = "南侧码头撤离点",
            operator = OperatorRole.STINGER,
            gadgetName = "烟幕无人机",
            purpose = LineupPurpose.SMOKE_EXTRACT,
            title = "南侧码头防山坡老六封烟线",
            standPoint = "码头木栈道入口集装箱旁",
            aimCue = "无人机沿北侧山坡面向撤离点之间横拉出一条长烟带",
            landingEffect = "彻底遮断山坡灌木伏兵视角，杜绝撤离最后3秒被阴死",
            timingTip = "踏上木栈道前先放无人机封住山坡那一侧视野",
            elevationDeg = 12,
            powerLabel = "横拉山坡烟墙"
        ),

        // ==================== 巴克什 (Brakkesh) ====================
        GadgetLineup(
            id = "bk_luna_babel_shock",
            mapId = "brakkesh",
            mapName = "巴克什",
            sectorId = "bk_babel",
            sectorName = "巴别塔",
            operator = OperatorRole.LUNA,
            gadgetName = "电击箭矢",
            purpose = LineupPurpose.DENIAL,
            title = "巴别塔电梯口强守防破点电箭",
            standPoint = "巴别塔二层大厅柱子左侧斜角",
            aimCue = "准星对准电梯门正上方金属牌下沿，不开启反弹直射门框",
            landingEffect = "电梯开门瞬间覆盖整个轿厢出口，配合队友手雷可瞬间清光乘梯敌队",
            timingTip = "听到电梯启动提示音或井道升降声立刻拉弦预备",
            elevationDeg = 5,
            powerLabel = "电梯口直射"
        ),
        GadgetLineup(
            id = "bk_shepherd_extract_lock",
            mapId = "brakkesh",
            mapName = "巴克什",
            sectorId = "bk_extract",
            sectorName = "停机坪撤离点",
            operator = OperatorRole.SHEPHERD,
            gadgetName = "声波陷阱",
            purpose = LineupPurpose.DENIAL,
            title = "停机坪撤离楼梯双入口封锁",
            standPoint = "停机坪二楼铁楼梯平台内侧",
            aimCue = "左右两道上楼楼梯的最末两级台阶内壁各放一个陷阱",
            landingEffect = "拉闸后全图敌队赶来抢撤离时，能提前3秒预警并拖住冲点节奏",
            timingTip = "拉闸后全员立刻退守二楼楼梯上方，不要站在空旷停机坪中心当靶子",
            elevationDeg = -10,
            powerLabel = "楼梯末级埋伏"
        )
    )

    fun lineupsForMap(mapId: String): List<GadgetLineup> =
        lineups.filter { it.mapId == mapId }

    fun findById(id: String?): GadgetLineup? =
        if (id == null) null else lineups.firstOrNull { it.id == id }

    fun findBestMatch(
        mapId: String,
        operator: OperatorRole,
        intelText: String,
        sectorId: String? = null
    ): GadgetLineup? {
        val mapMatches = lineups.filter { it.mapId == mapId }
        if (mapMatches.isEmpty()) return null

        val scored = mapMatches.map { lineup ->
            var score = 0
            if (lineup.operator == operator) score += 50
            if (sectorId != null && lineup.sectorId == sectorId) score += 40
            if (lineup.sectorName in intelText) score += 35
            if (("撤离" in intelText || "大红" in intelText || "满包" in intelText) &&
                lineup.purpose == LineupPurpose.SMOKE_EXTRACT
            ) score += 30
            if (("冲" in intelText || "脚步" in intelText || "门" in intelText) &&
                lineup.purpose == LineupPurpose.DENIAL
            ) score += 25
            if (("狙" in intelText || "架" in intelText || "破" in intelText) &&
                lineup.purpose == LineupPurpose.BREACH
            ) score += 25
            if (("几个人" in intelText || "摸" in intelText || "排点" in intelText) &&
                lineup.purpose == LineupPurpose.RECON
            ) score += 25
            lineup to score
        }
        return scored.maxByOrNull { it.second }?.takeIf { it.second > 0 }?.first
            ?: mapMatches.firstOrNull { it.operator == operator }
            ?: mapMatches.first()
    }
}
