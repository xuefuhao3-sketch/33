package com.example.data.catalog

import com.example.data.model.OperatorMechanicsGuide
import com.example.data.model.OperatorRole
import com.example.data.model.TacticalMap
import com.example.data.model.TacticalSector
import com.example.data.model.ThreatLevel
import com.example.data.model.ThrowableRule

object DeltaForceCatalog {

    val maps: List<TacticalMap> = listOf(
        TacticalMap(
            id = "zero_dam",
            name = "零号大坝",
            subtitle = "高交火密集 · 立体攻楼与卡门圣地",
            description = "含行政楼、变电站、水泥厂、军营与坝顶滑索，室内吊顶折射与高抛反架道具收益极高。",
            sectors = listOf(
                TacticalSector("zd_admin", "A1", "行政楼", ThreatLevel.CRITICAL, 0.50f, 0.24f, "东西楼双层结构，走廊、楼梯死角与窗台多，必用高抛探测箭与折射电箭/吊顶火清点"),
                TacticalSector("zd_barracks", "B1", "军营", ThreatLevel.HIGH, 0.22f, 0.34f, "多排营房与二楼铁门夹角多，适合声波陷阱防劝架与闪光无人机洗房"),
                TacticalSector("zd_substation", "B2", "变电站", ThreatLevel.HIGH, 0.76f, 0.42f, "高台架枪与井下管道并存，进场前建议巡飞弹或吊顶火逼退变压器上方老六"),
                TacticalSector("zd_cement", "C1", "水泥厂", ThreatLevel.ELEVATED, 0.20f, 0.62f, "钢架屋顶与集装箱夹道交错，威龙卡墙与露娜钢梁高空箭极强"),
                TacticalSector("zd_visitor", "C2", "游客中心", ThreatLevel.ELEVATED, 0.78f, 0.72f, "南侧外围制高点，威龙可从铁板喷气连跳登顶俯瞰大坝主干道"),
                TacticalSector("zd_dam_top", "T1", "坝顶滑索", ThreatLevel.HIGH, 0.50f, 0.44f, "坝顶支架与滑索夹缝隐蔽性强，适合截击拉闸与过桥队伍"),
                TacticalSector("zd_extract_east", "EX1", "东侧管道撤离", ThreatLevel.HIGH, 0.86f, 0.20f, "管道狭长区易被变电站高台与行政楼抽靶，需前置长烟与燃烧封路", isExtraction = true),
                TacticalSector("zd_extract_west", "EX2", "河道拉闸撤离", ThreatLevel.ELEVATED, 0.16f, 0.84f, "桥头高打低明显，撤离倒计时前先铺烟或巡飞弹压桥头", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "space_city",
            name = "航天基地",
            subtitle = "五大房重装绞肉 · 露娜76箭与威龙虎蹲34式核心图",
            description = "离心室(H1)、浮力室(H2)、蓝室(H3)、黑室/黑市(H4)、总裁连廊、中控二员与组装牢区全覆盖。",
            sectors = listOf(
                TacticalSector("sc_dorm", "W1", "宿舍与西大", ThreatLevel.HIGH, 0.16f, 0.24f, "西北复活区与打印室，开局花坛抽西大/二员电箭高频爆发区"),
                TacticalSector("sc_core", "H1", "离心室与发射区", ThreatLevel.CRITICAL, 0.40f, 0.20f, "全图最肥且含联动电闸与水池，水传导10米电箭与发射台老太点必学"),
                TacticalSector("sc_ceo", "VIP", "总裁室连廊", ThreatLevel.CRITICAL, 0.68f, 0.18f, "高级保险与超算争夺中心，威龙门侧台子虎蹲与露娜折射电箭核心（15点位+）"),
                TacticalSector("sc_buoyancy", "H2", "浮力室", ThreatLevel.HIGH, 0.86f, 0.34f, "深潜池水传导与黄板反弹电二楼核心区，含威龙大深坑下落保命身法"),
                TacticalSector("sc_mid", "MID", "中控与二员通道", ThreatLevel.HIGH, 0.44f, 0.44f, "五大建筑交通动脉，全复活点抽二员电箭、黄板瞬炸与65米极限炮核心"),
                TacticalSector("sc_blue", "H3", "蓝室", ThreatLevel.HIGH, 0.82f, 0.56f, "东北侧双层回廊含保险箱与直升机闸，二楼折射打断一楼拉闸极强"),
                TacticalSector("sc_black", "H4", "黑室", ThreatLevel.HIGH, 0.62f, 0.64f, "黑室(黑市)暗角航空箱与通往总裁必经楼梯，侦察箭+楼梯反弹电/瞬爆虎蹲必清"),
                TacticalSector("sc_assembly", "A2", "组装室与牢区", ThreatLevel.HIGH, 0.18f, 0.60f, "西南立体机械台与牢大/牢三窄道，二通反电牢大与喷气登高台主战场"),
                TacticalSector("sc_extract", "EX1", "飞升者/双闸撤离", ThreatLevel.CRITICAL, 0.46f, 0.84f, "拉闸全图通报，蜂医双L烟、露娜防老六扫箭与乌鲁鲁火烧撤离博弈点", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "layali_grove",
            name = "长弓溪谷",
            subtitle = "大地形山丘与酒店攻坚 · 远距反架主导",
            description = "开阔山地、钻石皇后酒店、雷达站与车站交错，高抛侦察箭、反斜面巡飞弹与跨路长烟缺一不可。",
            sectors = listOf(
                TacticalSector("lg_hotel", "A1", "钻石皇后酒店", ThreatLevel.CRITICAL, 0.48f, 0.28f, "多入口庭院与走廊刷卡房，高抛中庭探测箭+外墙喷气切窗是破点核心"),
                TacticalSector("lg_radar", "A2", "雷达站", ThreatLevel.HIGH, 0.78f, 0.22f, "北部最高制高点，被山顶连狙压制时可用反斜面巡飞弹精准拔除"),
                TacticalSector("lg_station", "B1", "阿米亚小镇", ThreatLevel.ELEVATED, 0.22f, 0.46f, "巷战低矮屋脊多，红狼快速破烟拉枪线与牧羊人门口阴陷阱收益高"),
                TacticalSector("lg_train", "B2", "超星火车站", ThreatLevel.HIGH, 0.56f, 0.62f, "中部刷卡枢纽与桥梁要道，集装箱夹角多，进站前必先用飞刀/电箭排老六"),
                TacticalSector("lg_wharf", "EX1", "蓝港/南侧码头", ThreatLevel.ELEVATED, 0.30f, 0.84f, "开阔水域木栈道极易被山坡灌木伏兵偷袭，蜂医必须横拉山坡烟墙护航", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "brakkesh",
            name = "巴克什",
            subtitle = "巷战迷宫与巴别塔垂直攻防 · 声源博弈",
            description = "巴别塔多层电梯、皇家博物馆、大浴场与集市转角密集，需靠电箭守电梯、数据飞刀排陷阱与双楼梯封锁。",
            sectors = listOf(
                TacticalSector("bk_babel", "A1", "巴别塔", ThreatLevel.CRITICAL, 0.54f, 0.24f, "多层垂直战场，电梯井道声响极易误判，露娜电梯口电箭与骇爪楼梯追踪闪封神"),
                TacticalSector("bk_museum", "B1", "皇家博物馆", ThreatLevel.HIGH, 0.24f, 0.42f, "1楼展厅红沙发与雕塑区高资点，前置烟雾+高挂探测箭可防人机与老六混战偷背身"),
                TacticalSector("bk_bathhouse", "B2", "大浴场", ThreatLevel.HIGH, 0.46f, 0.54f, "院门与室内沙发转角死角极多，乌鲁鲁封门火+掐雷清角落最稳"),
                TacticalSector("bk_market", "C1", "集市巷区", ThreatLevel.ELEVATED, 0.78f, 0.50f, "楼顶架枪与货摊死角多，红狼手炮溅射逼位后外骨骼追击"),
                TacticalSector("bk_extract", "EX1", "停机坪撤离点", ThreatLevel.CRITICAL, 0.50f, 0.84f, "拉闸全图通报，全队应占二楼楼梯平台，末级台阶布双声波陷阱防冲点", isExtraction = true)
            )
        ),
        TacticalMap(
            id = "tide_prison",
            name = "潮汐监狱",
            subtitle = "水下涨潮迫迁 · 高压越狱与拉闸生死战",
            description = "开局赤手空拳搜挂画挡板，黑潮自下而上淹没监区，高层楼梯口道具封锁与撤离防“水鬼”尤为致命。",
            sectors = listOf(
                TacticalSector("tp_east_cell", "C1", "东侧牢房区", ThreatLevel.HIGH, 0.26f, 0.36f, "初期破挡板抢装备核心区，窄走廊交火全靠卡门声波与反弹闪"),
                TacticalSector("tp_central", "A1", "中央黑潮监区", ThreatLevel.CRITICAL, 0.52f, 0.46f, "海水涨潮迫使全图向高层汇合，楼梯转角极易爆发混战，必用吊顶反弹电箭/燃烧弹"),
                TacticalSector("tp_extract", "EX1", "水上拉闸撤离", ThreatLevel.CRITICAL, 0.72f, 0.80f, "撤离点稀少且全图通报，拉闸前先扫描水中与高台“收过路费”队伍再双烟进圈", isExtraction = true)
            )
        )
    )

    val operatorGuides: List<OperatorMechanicsGuide> = listOf(
        OperatorMechanicsGuide(
            operator = OperatorRole.LUNA,
            coreGadgets = listOf("侦察箭矢(X) · 飞行10米高空扫描约80米无遮挡敌人", "电击箭矢(V) · 5米电流场持续5秒，附带骨折大幅减缓打药", "增强型破片手雷 · 破甲爆发收割电伤残血"),
            hiddenMechanics = listOf(
                "电击箭按右键可切换折射模式，支持墙面/门框/吊顶弹射无伤清死角",
                "侦察箭对人机显示红框、真人玩家显示橙框，切忌平射，高抛挂屋檐扫描范围翻倍",
                "露娜被动技能在造成伤害后触发短暂高亮追踪，打电伤后直接穿烟/穿木门补枪"
            ),
            bestMaps = "零号大坝、航天基地、长弓溪谷",
            squadSynergy = "永远先射侦察箭报位置 -> 电箭逼出掩体/打断打药 -> 威龙或红狼拉枪线收割"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.VYRON,
            coreGadgets = listOf("虎蹲炮 · 发射压缩空气弹落地瞬爆击倒/硬直敌人", "动力喷气推进 · 高低差跨墙、空中转向与极速撤步", "磁吸炸弹(C4) · 粘附门框/墙体/载具弱点爆破"),
            hiddenMechanics = listOf(
                "从高台跳下距地面1~2米时反向喷气，可实现完全无伤落地并立即开枪",
                "利用柱子或墙角贴身喷气可取消部分动作后摇，实现极快身位拉扯",
                "虎蹲炮可配合窗口/蓝色装饰板做公式化反弹瞬炸，贴门台探头即可零身位轰飞门后敌人"
            ),
            bestMaps = "航天基地、零号大坝、巴克什",
            squadSynergy = "露娜给点位信息或骇爪丢闪后，威龙喷气抢高台/跨门瞬炸破点，撕开防守第一道口子"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.ULURU,
            coreGadgets = listOf("巡飞弹 · 远程手动制导爆炸，支持越坡跨楼打靶", "速凝掩体 · 原地拍出防弹实体掩体，连廊救人神器", "燃烧道具 · 持续封锁楼梯、门框与拉闸撤离圈"),
            hiddenMechanics = listOf(
                "释放巡飞弹时本体原地静止，必须在石头/箱子/墙后安全位起飞",
                "巡飞弹飞行时贴地或贴建筑边缘走位防被射爆，临近目标前大弧度拉高再垂直俯冲最难防",
                "面对通道强架时斜45°拍出速凝掩体制造单向夹角，再切燃烧弹封门拖延回防"
            ),
            bestMaps = "航天基地、零号大坝、长弓溪谷",
            squadSynergy = "队友过桥或连廊倒地时第一时间拍速凝盾拉人，攻防僵持期直接用公式巡飞弹点名狙击位"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.HACKCLAW,
            coreGadgets = listOf("信号破译器(X) · 周期性扫描前方60米敌方电子轨迹", "闪光巡飞器(V) · 致盲敌人且可追踪破译轨迹自动拐弯", "数据飞刀(G) · 造成伤害并沉默10米内全部电子陷阱与技能"),
            hiddenMechanics = listOf(
                "打开信号破译器后，最近敌人轨迹显示为红色；准星对准轨迹使其变黄再丢闪光，无人机就会沿轨迹自动拐进房间",
                "数据飞刀可隔着门框或铁窗边缘投掷，直接瘫痪牧羊人声波陷阱与敌方侦察设备",
                "配合静步摸排，极其适合残局1v多偷背身或逐一拆解固守房区"
            ),
            bestMaps = "航天基地、零号大坝、巴克什",
            squadSynergy = "破译器报出楼内精确走位 -> 飞刀拆陷阱 -> 轨迹追踪闪光洗房，掩护突击手零伤进门"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.SHEPHERD,
            coreGadgets = listOf("声波陷阱 · 贴附墙体/门框，4米自动触发造成伤害与强减速", "声波震爆无人机 · 大范围压低敌人移速、射速并剧烈晃屏", "防爆减伤被动 · 极高抗炸容错率"),
            hiddenMechanics = listOf(
                "声波陷阱可按 F 键手动引爆！卡在掩体后时等敌人进圈瞬间手动引爆打满伤害",
                "布放时务必贴在门框正上方内侧、楼梯侧面墙或高箱顶部，敌人平视进门完全看不到",
                "反制敌方声波陷阱口诀：中招后立刻向垂直声波扩散的左右两侧冲刺，可缩短60%减速时长"
            ),
            bestMaps = "零号大坝、航天基地、巴克什、潮汐监狱",
            squadSynergy = "队伍刚清完一队舔包或占领钥匙房/拉闸点时，立即双陷阱封锁全部入口并配合震爆反杀劝架队"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.STINGER,
            coreGadgets = listOf("烟幕无人机 · 长距离手控飞行拉出弧形/L型长烟墙", "激素枪 · 远程高额治疗并可无视烟雾安全抬血", "战术烟雾 · 快速近身掩护"),
            hiddenMechanics = listOf(
                "拉闸或过桥前不要往自己脚下丢烟，用无人机直接飞向敌方枪线前方拉L型或横线长烟",
                "烟幕配合激素枪可让队友顶着盲射强行踩撤离圈或原地满血拉起倒地队友",
                "倒计时剩12~15秒时再交烟幕无人机，保证烟墙撑过读条完成瞬间"
            ),
            bestMaps = "零号大坝、航天基地、长弓溪谷、潮汐监狱",
            squadSynergy = "团队最后一道撤离保险，专职应对拉闸全图追击与大坝/码头/飞升区架枪"
        ),
        OperatorMechanicsGuide(
            operator = OperatorRole.D_WOLF,
            coreGadgets = listOf("动力外骨骼 · 极高移速与滑铲机动，击败敌人回血续航", "三联装手炮 · 连续三发榴弹轰炸掩体后与门后死角", "战术烟雾 · 瞬爆短烟用于高速过路与拉枪线"),
            hiddenMechanics = listOf(
                "手炮不要全打同一点，瞄准门楣上沿左右微调半格散射可覆盖门后左右双侧架枪位",
                "听到手炮碎甲音效瞬间开外骨骼滑铲拉出补枪，不给敌方打甲时间",
                "外骨骼状态下切近点打完一人立刻利用滑铲换位，是1打多拉扯的绝对核心"
            ),
            bestMaps = "航天基地、零号大坝、巴克什",
            squadSynergy = "由露娜或骇爪给到位置后，红狼用烟雾+手炮撕开入口，开外骨骼单兵或双人压垮对手"
        )
    )

    val throwableRules: List<ThrowableRule> = listOf(
        ThrowableRule(
            id = "rule_cook_nade",
            title = "掐雷 1.5 秒落地瞬爆",
            category = "高爆破片雷",
            ruleSummary = "拉环捏在手里约 1.5 秒再出手，让手雷飞到门后/掩体后直接空中或落地瞬间炸开。",
            practicalDetail = "面对零号大坝行政楼或航天走廊死卡不动的敌人，直接丢雷会被听声跑掉；捏够1.5秒配合墙面折射丢出，几乎不给躲避反应时间。"
        ),
        ThrowableRule(
            id = "rule_front_smoke",
            title = "前置封烟（封敌方枪口，非封自己脚下）",
            category = "烟雾弹 / 烟幕无人机",
            ruleSummary = "烟必须丢在敌人架枪视线与我方走位路线中间，越靠近敌方枪口，我方视野遮蔽面积越大。",
            practicalDetail = "脚下自闭烟会让自己走出烟圈瞬间被白打一梭子；把烟封在对手门口/高台下方，我方反而能贴烟边抓露头脚步。"
        ),
        ThrowableRule(
            id = "rule_bounce_angle",
            title = "45° / 90° 门框与吊顶折射清盲区",
            category = "电击箭 / 闪光 / 燃烧弹",
            ruleSummary = "决不直挺挺探头进房扔道具，利用对面墙体、门框内沿或斜角天花板反弹落入死角。",
            practicalDetail = "露娜右键电箭、乌鲁鲁吊顶反弹火与骇爪沿轨迹拐弯闪光，都能实现本体全程在墙后掩体里安全消耗对方。"
        ),
        ThrowableRule(
            id = "rule_c4_vehicle",
            title = "磁吸炸弹粘门边与载具弱点（履带 / 散热口 / 底盘）",
            category = "磁吸炸弹 / 反装甲",
            ruleSummary = "室内粘门框边缘靠溅射逼人走位；全面战场打坦克优先贴履带、尾部发动机散热口或车底。",
            practicalDetail = "不要正脸硬扔坦克正面装甲，利用威龙喷气从侧面或高台空降，贴尾部散热口两枚即可瞬间重创或秒杀。"
        )
    )

    fun findMap(mapId: String): TacticalMap =
        maps.firstOrNull { it.id == mapId } ?: maps.first()
}
