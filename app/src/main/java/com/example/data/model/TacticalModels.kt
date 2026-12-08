package com.example.data.model

enum class GameMode(val displayName: String, val subtitle: String) {
    HAZARD_OPS("烽火地带", "撤离摸金 · 高风险遭遇战"),
    HAVOC_WARFARE("全面战场", "据点攻防 · 兵线与载具协同")
}

enum class OperatorRole(
    val displayName: String,
    val roleClass: String,
    val tacticalTrait: String
) {
    D_WOLF("红狼", "突击", "动力外骨骼加速 + 三联装手炮，擅长强突拉枪线与追击"),
    VYRON("威龙", "突击", "喷气推进 + 磁吸炸弹，擅长垂直切入与破除架点"),
    LUNA("露娜", "侦察", "侦察箭矢 + 电击箭矢，擅长排点反架与狭窄通道封锁"),
    HACKCLAW("骇爪", "侦察", "信号破译器 + 数据飞刀，擅长静步摸排与干扰敌方电子技能"),
    STINGER("蜂医", "支援", "激素枪 + 烟幕无人机，擅长封烟救人与无伤转点"),
    SHEPHERD("牧羊人", "工程", "声波陷阱 + 防爆减伤，擅长卡点防冲锋与守包"),
    ULURU("乌鲁鲁", "工程", "巡飞弹 + 速凝掩体，擅长架设临时掩体与远程压制")
}

enum class ThreatLevel(val label: String, val code: String) {
    LOW("低威胁 · 可控", "DEFCON-4"),
    ELEVATED("中等威胁 · 戒备", "DEFCON-3"),
    HIGH("高危交火 · 立即执行", "DEFCON-2"),
    CRITICAL("极危 · 优先保命/撤离", "DEFCON-1")
}

enum class SupplyStatus(val label: String) {
    OPTIMAL("状态满编"),
    LOW_MEDS("缺药 / 甲破"),
    CRITICAL("弹药 / 血线告急")
}

enum class LineupPurpose(val label: String) {
    BREACH("破点强攻"),
    RECON("侦察排点"),
    DENIAL("卡门封锁"),
    SMOKE_EXTRACT("封烟撤离")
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
    val title: String,
    val standPoint: String,
    val aimCue: String,
    val landingEffect: String,
    val timingTip: String,
    val elevationDeg: Int,
    val powerLabel: String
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
    val mode: GameMode,
    val description: String,
    val sectors: List<TacticalSector>
)

data class BattlefieldContext(
    val mode: GameMode = GameMode.HAZARD_OPS,
    val mapId: String = "zero_dam",
    val mapName: String = "零号大坝",
    val operator: OperatorRole = OperatorRole.D_WOLF,
    val squadAlive: Int = 3,
    val supplyStatus: SupplyStatus = SupplyStatus.OPTIMAL,
    val lootTier: String = "常规物资",
    val teamSector: TacticalSector? = null,
    val enemySector: TacticalSector? = null
)

data class TacticalBriefing(
    val id: String,
    val timestampMs: Long,
    val mapName: String,
    val modeName: String,
    val operatorName: String,
    val rawIntel: String,
    val threatLevel: ThreatLevel,
    val situationAssessment: String,
    val primaryCommand: String,
    val actionSteps: List<String>,
    val movementAdvice: String,
    val operatorSynergy: String,
    val voiceCallout: String,
    val isOfflineEngine: Boolean = false,
    val recommendedLineupId: String? = null
)
