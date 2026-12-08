package com.example.data.model

enum class OperatorRole(
    val displayName: String,
    val roleClass: String,
    val tacticalTrait: String
) {
    LUNA("露娜", "侦察", "侦察箭矢高空扫点 + 电击箭矢右键折射卡门，触发骨折减缓敌方打药"),
    VYRON("威龙", "突击", "虎蹲炮瞬爆击倒 + 喷气推进垂直抢点，磁吸炸弹专破架点与掩体"),
    ULURU("乌鲁鲁", "工程", "巡飞弹跨地形远程打击 + 速凝掩体单向架点 + 燃烧封锁通道撤离点"),
    D_WOLF("红狼", "突击", "动力外骨骼加速滑铲 + 三联装手炮清死角 + 战术烟雾强拉枪线"),
    HACKCLAW("骇爪", "侦察", "信号破译器60米轨迹追踪 + 闪光巡飞器沿黄线自动拐弯 + 数据飞刀沉默设备"),
    STINGER("蜂医", "支援", "烟幕无人机长距离拉L型烟墙 + 激素枪穿烟远程抬血无伤救援"),
    SHEPHERD("牧羊人", "工程", "声波陷阱贴门框盲区+F手动引爆 + 声波震爆大幅减速防冲锋")
}

enum class ThreatLevel(val label: String, val code: String) {
    LOW("低风险发育", "TIER-4"),
    ELEVATED("中危交火区", "TIER-3"),
    HIGH("高频抢点区", "TIER-2"),
    CRITICAL("核心绞肉机", "TIER-1")
}

enum class LineupPurpose(val label: String) {
    BREACH("破点强攻"),
    RECON("侦察排点"),
    DENIAL("卡门封锁"),
    SMOKE_EXTRACT("封烟撤离"),
    HIGH_GROUND("身法高架")
}

enum class LineupDifficulty(val label: String) {
    EASY("入门必学"),
    ADVANCED("进阶实战"),
    PRECISION("公式精准")
}

enum class TrajectoryStyle {
    STRAIGHT,
    HIGH_ARC,
    BOUNCE_WALL,
    DRONE_FLIGHT,
    JET_LEAP,
    TRAP_PLACE
}

data class GadgetLineup(
    val id: String,
    val mapId: String,
    val mapName: String,
    val sectorId: String,
    val sectorName: String,
    val operator: OperatorRole,
    val gadgetName: String,
    val purpose: LineupPurpose,
    val difficulty: LineupDifficulty,
    val sideTag: String,
    val title: String,
    val standPoint: String,
    val aimCue: String,
    val executionSteps: List<String>,
    val landingEffect: String,
    val timingTip: String,
    val counterPlay: String,
    val elevationDeg: Int,
    val bounceCount: Int,
    val powerLabel: String,
    val trajectoryStyle: TrajectoryStyle
)

data class TacticalSector(
    val id: String,
    val code: String,
    val name: String,
    val riskLevel: ThreatLevel,
    val xFraction: Float,
    val yFraction: Float,
    val calloutNote: String,
    val isExtraction: Boolean = false
)

data class TacticalMap(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val sectors: List<TacticalSector>
)

data class OperatorMechanicsGuide(
    val operator: OperatorRole,
    val coreGadgets: List<String>,
    val hiddenMechanics: List<String>,
    val bestMaps: String,
    val squadSynergy: String
)

data class ThrowableRule(
    val id: String,
    val title: String,
    val category: String,
    val ruleSummary: String,
    val practicalDetail: String
)
