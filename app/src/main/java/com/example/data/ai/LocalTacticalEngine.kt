package com.example.data.ai

import com.example.data.catalog.DeltaForceCatalog
import com.example.data.model.BattlefieldContext
import com.example.data.model.GameMode
import com.example.data.model.OperatorRole
import com.example.data.model.SupplyStatus
import com.example.data.model.TacticalBriefing
import com.example.data.model.ThreatLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * Deterministic on-device tactical rule engine for completely offline operation.
 * Cross-references map POI topography, extraction zones, operator gadgets, and squad status.
 */
class LocalTacticalEngine : TacticalAiRepository {

    override fun analyzeBattlefield(
        context: BattlefieldContext,
        intelReport: String
    ): Flow<TacticalAnalysisResult> = flow {
        val cleaned = intelReport.trim()
        if (cleaned.isEmpty()) {
            emit(TacticalAnalysisResult.Error("请先通过语音或文字输入场上情报。"))
            return@flow
        }

        val map = DeltaForceCatalog.findMap(context.mapId)
        val mentionedSector = map.sectors.firstOrNull { sector ->
            sector.name in cleaned || sector.code.equals(cleaned, ignoreCase = true)
        }
        val activeEnemySector = context.enemySector ?: mentionedSector
        val extractionSectors = map.sectors.filter { it.isExtraction }

        val hasHighLoot = "大红" in cleaned || "高价值" in cleaned || "非洲之心" in cleaned ||
            "撤离" in cleaned || "拉闸" in cleaned || "满包" in cleaned ||
            context.lootTier.contains("大红") || context.lootTier.contains("满包")
        val hasDownedOrLow = "倒" in cleaned || "残血" in cleaned || "碎" in cleaned ||
            "没药" in cleaned || "手术" in cleaned ||
            context.squadAlive < 3 || context.supplyStatus != SupplyStatus.OPTIMAL
        val hasClosePush = "脚步" in cleaned || "冲" in cleaned || "大招" in cleaned ||
            "贴脸" in cleaned || "红狼" in cleaned || "威龙" in cleaned || "雷" in cleaned
        val hasSniper = "狙" in cleaned || "架" in cleaned || "高台" in cleaned ||
            "山坡" in cleaned || "锁" in cleaned || "过不去" in cleaned
        val hasThirdParty = "劝架" in cleaned || "两队" in cleaned || "三队" in cleaned || "夹击" in cleaned
        val hasVehicle = "载具" in cleaned || "坦克" in cleaned || "装甲" in cleaned || "直升机" in cleaned

        val threatLevel = when {
            (hasDownedOrLow && hasClosePush) || hasThirdParty -> ThreatLevel.CRITICAL
            hasHighLoot && (hasClosePush || hasSniper) -> ThreatLevel.CRITICAL
            activeEnemySector?.riskLevel == ThreatLevel.CRITICAL && hasClosePush -> ThreatLevel.CRITICAL
            hasClosePush || hasSniper || hasVehicle -> ThreatLevel.HIGH
            hasHighLoot || hasDownedOrLow -> ThreatLevel.ELEVATED
            else -> activeEnemySector?.riskLevel ?: ThreatLevel.ELEVATED
        }

        val locationSummary = buildString {
            context.teamSector?.let { append("我方位于[${it.code} ${it.name}]") }
            activeEnemySector?.let {
                if (isNotEmpty()) append("，")
                append("敌情锁定[${it.code} ${it.name}]（${it.calloutNote}）")
            }
        }.ifBlank { "当前战区：${map.name}（${map.description}）" }

        val situationAssessment = when {
            hasThirdParty ->
                "$locationSummary。场上存在多队夹击/劝架风险，此时留在原交火区极易两面受敌。"
            hasDownedOrLow && hasClosePush ->
                "$locationSummary。我方减员或护甲药品吃紧，且敌方正强突近点，正面对枪胜算极低。"
            hasHighLoot ->
                "$locationSummary。背包已具备高价值战利品，核心优先级为避战止损并安全抵达撤离点。"
            hasSniper ->
                "$locationSummary。敌方占据远点/高打低架枪视野，无遮挡横穿路线极易被瞬间秒杀。"
            hasVehicle && context.mode == GameMode.HAVOC_WARFARE ->
                "$locationSummary。敌方装甲载具正在压制推进线，纯步兵火力无法有效反制。"
            hasClosePush ->
                "$locationSummary。近距离多声源逼近，敌方大概率先丢道具再切入，必须抢先布防交叉火线。"
            else ->
                "$locationSummary。目前属于中低强度遭遇与摸排阶段，需先确认敌方完整编制后再接战。"
        }

        val primaryCommand = when {
            hasThirdParty -> "立刻停火脱离夹击线，借地形向安全外侧拉扯让敌方两队互耗！"
            hasDownedOrLow && hasClosePush -> "脚下封烟后撤重整，放弃正面硬刚，先保存活与状态！"
            hasHighLoot -> "全员静步止战绕边，按低风险通道直奔撤离点！"
            hasSniper -> "立刻低姿缩回硬掩体，封烟切断狙击枪线后再侧翼绕行！"
            hasVehicle && context.mode == GameMode.HAVOC_WARFARE -> "步兵立即散开避开主炮线，标记载具呼叫反坦克火力或烟雾贴近C4！"
            hasClosePush -> "全员分散站位架死入口预瞄，道具拖慢敌方冲锋节奏后打交叉！"
            else -> "梯次掩护推进，先用侦察/道具排清转角老六位再抢占高点！"
        }

        val actionSteps = when {
            hasThirdParty -> listOf(
                "1. 停止盲目开枪暴露具体坐标，全员向侧后方硬掩体同步撤出。",
                "2. 预留烟雾弹或闪光弹防追击，听清两侧枪声减弱后再决定是否回头劝架。",
                "3. 优先确认退路是否安全，避免被后方进圈队伍堵死。"
            )
            hasDownedOrLow && hasClosePush -> listOf(
                "1. 向敌我通道中间直接封烟阻断视野，掩护拉人或打大药/修甲。",
                "2. 存活队员卡住唯一进门拐角预瞄点，不准两人重合站在同一门框。",
                "3. 若无法安全扶起队友，果断撤往${map.name}外围低风险建筑保装。"
            )
            hasHighLoot -> {
                val extractHint = extractionSectors.firstOrNull()?.let { "${it.name}（${it.code}）" } ?: "最近撤离点"
                listOf(
                    "1. 严禁主动去追枪声或舔包，沿地图边缘墙体与反斜面静步向${extractHint}移动。",
                    "2. 接近撤离区前提前停步听声3秒，排查高台与灌木蹲守老六。",
                    "3. 保留至少1颗烟雾弹用于拉闸后或撤离倒计时最后10秒掩护。"
                )
            }
            hasSniper -> listOf(
                "1. 绝不与已提前架好点的狙击手在同一位置二次探头对枪。",
                "2. 向横穿路径封烟或利用低洼地形脱离其直线视野。",
                "3. 若必须清掉狙击位，从侧面视野盲区拉近距离后再交技能。"
            )
            hasClosePush -> listOf(
                "1. 立刻向队友同步精确声源方向与楼层（1楼/2楼/楼梯口）。",
                "2. 往必经门口或转角投掷手雷/燃烧弹/电击道具，强行打断敌方冲脸。",
                "3. 一名队员正面架掩体吸引注意力，另一名侧翼拉枪线形成二打一交叉。"
            )
            else -> listOf(
                "1. 保持队伍15米左右呼应距离，避免被单颗爆炸物同时重创。",
                "2. 优先抢占楼梯二层或高台建筑边缘，获取先手听声与视野优势。",
                "3. 检查弹药与手术包余量，状态未满前避免深入红区核心建筑。"
            )
        }

        val movementAdvice = when {
            context.mode == GameMode.HAZARD_OPS && extractionSectors.isNotEmpty() -> {
                val backupList = extractionSectors.joinToString(" / ") { "${it.name}(${it.code})" }
                "推荐撤离与转点备选：$backupList。避开高危中心直道，优先走阴影建筑与反斜面。"
            }
            context.enemySector != null && context.teamSector != null ->
                "从[${context.teamSector.name}]向背离[${context.enemySector.name}]的侧翼掩体转移，避免直线暴露。"
            else ->
                "依托${map.name}高掩体密度区交替推进，切忌无烟雾横穿开阔地带。"
        }

        val operatorSynergy = when (context.operator) {
            OperatorRole.D_WOLF -> "【红狼】三联装手炮优先轰击敌方卡点拐角逼走位，动力外骨骼留作击倒追击或残血急撤。"
            OperatorRole.VYRON -> "【威龙】利用喷气推进抢占垂直高低差或瞬间拉开枪线，磁吸炸弹封死门口防冲。"
            OperatorRole.LUNA -> "【露娜】向高危盲区射出侦察箭矢探测人数，电击箭封锁楼梯与门框阻止敌方前压。"
            OperatorRole.HACKCLAW -> "【骇爪】开启信号破译器扫描周边敌方电子装置数量，利用静步优势侧翼摸排切入。"
            OperatorRole.STINGER -> "【蜂医】烟幕无人机掩护转点或无伤拉人，激素枪提前给全队抬高血线容错。"
            OperatorRole.SHEPHERD -> "【牧羊人】在楼梯转角或门口布设声波陷阱减速反打，防爆特性可硬吃部分投掷物守包。"
            OperatorRole.ULURU -> "【乌鲁鲁】在开阔或破口处架设速凝掩体隔断枪线，巡飞弹精准逼出掩体后架枪敌人。"
        }

        val voiceCallout = "离线指令：${threatLevel.label}。$primaryCommand"

        emit(
            TacticalAnalysisResult.Success(
                TacticalBriefing(
                    id = UUID.randomUUID().toString(),
                    timestampMs = System.currentTimeMillis(),
                    mapName = map.name,
                    modeName = context.mode.displayName,
                    operatorName = context.operator.displayName,
                    rawIntel = cleaned,
                    threatLevel = threatLevel,
                    situationAssessment = situationAssessment,
                    primaryCommand = primaryCommand,
                    actionSteps = actionSteps,
                    movementAdvice = movementAdvice,
                    operatorSynergy = operatorSynergy,
                    voiceCallout = voiceCallout,
                    isOfflineEngine = true
                )
            )
        )
    }
}
