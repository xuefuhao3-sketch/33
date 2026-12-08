package com.example.data.ai

import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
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
 * Decisive on-device tactical command engine for instant next-action directives.
 * Outputs ultra-short actionable orders without clutter and links directly to matching map lineups.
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
        val targetSectorName = activeEnemySector?.name ?: context.teamSector?.name ?: map.name
        val safeExit = map.sectors.firstOrNull { it.isExtraction && it.id != activeEnemySector?.id }
            ?: map.sectors.firstOrNull { it.isExtraction }

        val isSoloEnemy = "独狼" in cleaned || "1个" in cleaned || "一个人" in cleaned || "单人" in cleaned
        val isMultiEnemy = "2个" in cleaned || "两个" in cleaned || "满编" in cleaned || "一队" in cleaned || "三个" in cleaned
        val hasHighLoot = "大红" in cleaned || "高价值" in cleaned || "非洲之心" in cleaned ||
            "满包" in cleaned || "撤离" in cleaned || "拉闸" in cleaned ||
            context.lootTier.contains("大红") || context.lootTier.contains("满包")
        val hasDownedOrLow = "倒" in cleaned || "残血" in cleaned || "碎" in cleaned ||
            "没药" in cleaned || "手术" in cleaned ||
            context.squadAlive < 3 || context.supplyStatus != SupplyStatus.OPTIMAL
        val hasClosePush = "脚步" in cleaned || "冲" in cleaned || "大招" in cleaned ||
            "贴脸" in cleaned || "红狼" in cleaned || "威龙" in cleaned || "门" in cleaned
        val hasSniper = "狙" in cleaned || "架" in cleaned || "高台" in cleaned ||
            "山坡" in cleaned || "锁" in cleaned || "过不去" in cleaned
        val hasThirdParty = "劝架" in cleaned || "两队" in cleaned || "三队" in cleaned || "夹击" in cleaned
        val hasVehicle = "载具" in cleaned || "坦克" in cleaned || "装甲" in cleaned || "直升机" in cleaned

        val matchedLineup = LineupGuideCatalog.findBestMatch(
            mapId = map.id,
            operator = context.operator,
            intelText = cleaned,
            sectorId = activeEnemySector?.id ?: context.teamSector?.id
        )

        val threatLevel = when {
            (hasDownedOrLow && hasClosePush) || hasThirdParty -> ThreatLevel.CRITICAL
            hasHighLoot && (hasClosePush || hasSniper || isMultiEnemy) -> ThreatLevel.CRITICAL
            hasClosePush || hasSniper || hasVehicle -> ThreatLevel.HIGH
            hasHighLoot || hasDownedOrLow -> ThreatLevel.ELEVATED
            else -> activeEnemySector?.riskLevel ?: ThreatLevel.ELEVATED
        }

        // Decisive Next-Action Command (<= 18-22 chars, direct order)
        val primaryCommand: String
        val actionSteps: List<String>
        val assessment: String

        when {
            hasThirdParty -> {
                val exitName = safeExit?.name ?: "外侧安全区"
                primaryCommand = "立刻停火向${exitName}撤出，让两队互打！"
                actionSteps = listOf(
                    "1. 别补枪也别舔包，直接贴反斜面拉走",
                    "2. 脚下留烟防追击，等枪声停再回头"
                )
                assessment = "多队夹击胜算极低，先抽身才能吃残局。"
            }
            hasHighLoot -> {
                val exitName = safeExit?.name ?: "备用撤离点"
                primaryCommand = "全员静步绕边直奔${exitName}，严禁接战！"
                actionSteps = listOf(
                    "1. 绕开${targetSectorName}直道，贴地图边线走",
                    "2. 进撤离圈前停步听3秒，最后10秒封烟"
                )
                assessment = "高价值物资已到手，保包撤离高于一切。"
            }
            hasDownedOrLow && hasClosePush -> {
                primaryCommand = "立刻脚下封烟后退保命，别硬扛！"
                actionSteps = listOf(
                    "1. 封烟隔断${targetSectorName}门线再打药修甲",
                    "2. 仅架单一拐角门框，不能救就果断弃点"
                )
                assessment = "状态劣势被强冲时硬拼必团灭，先拖时间重整。"
            }
            hasSniper -> {
                primaryCommand = "低姿退回掩体封烟过线，别原地对狙！"
                actionSteps = listOf(
                    "1. 向横穿路径前方丢烟遮断高台视野",
                    "2. 贴盲区绕侧或用技能炸点后再露头"
                )
                assessment = "远点已被提前预瞄锁定，二次探头必倒。"
            }
            hasVehicle && context.mode == GameMode.HAVOC_WARFARE -> {
                primaryCommand = "立刻散开躲炮线，绕侧贴近打载具！"
                actionSteps = listOf(
                    "1. 绝不站在直线道路，进建筑或反斜面",
                    "2. 标点呼叫反坦克武器或封烟近身贴雷"
                )
                assessment = "正面步兵火力打不动装甲，必须绕盲区。"
            }
            isSoloEnemy && !hasDownedOrLow && context.squadAlive >= 2 -> {
                primaryCommand = "交技能直接夹击${targetSectorName}强吃这名独狼！"
                actionSteps = listOf(
                    "1. 道具逼出掩体，一人架正另一人绕侧",
                    "2. 击倒后先听3秒周围脚步防队友补枪"
                )
                assessment = "人数与状态占绝对优势，果断速战速决防劝架。"
            }
            hasClosePush -> {
                primaryCommand = when (context.operator) {
                    OperatorRole.LUNA -> "往${targetSectorName}门框射电击箭，退柱后卡预瞄！"
                    OperatorRole.D_WOLF -> "手炮先轰拐角，开外骨骼拉侧身反打！"
                    OperatorRole.VYRON -> "丢磁吸炸弹封门，喷气拉开高低差枪线！"
                    OperatorRole.HACKCLAW -> "开破译器确认人数，丢飞刀静步偷侧身！"
                    OperatorRole.STINGER -> "门口封烟掩护拉扯，先打激素再接枪！"
                    OperatorRole.SHEPHERD -> "楼梯口补声波陷阱，退角位等触发秒杀！"
                    OperatorRole.ULURU -> "门口立速凝掩体，后退放巡飞弹逼退！"
                }
                actionSteps = listOf(
                    "1. 不要两人挤同一门框，各自拉开交叉角",
                    "2. 先听清是1人还是多人再决定压出去补枪"
                )
                assessment = "近战强突先手道具与交叉火力决定胜负。"
            }
            else -> {
                primaryCommand = "先向${targetSectorName}丢侦察/道具探路再推进！"
                actionSteps = listOf(
                    "1. 队形拉开15米防一颗雷双杀",
                    "2. 优先抢占二层或高台掩体再清周边"
                )
                assessment = "敌情未明前先用技能换信息，不盲目肉身探点。"
            }
        }

        val movementAdvice = safeExit?.let {
            "撤离/退路锁定：${it.name}（${it.code}），走建筑阴影绕行。"
        } ?: "沿高掩体阴影区交替移动。"

        val operatorSynergy = when (context.operator) {
            OperatorRole.D_WOLF -> "手炮先逼走位，外骨骼留着收割或残血撤退。"
            OperatorRole.VYRON -> "喷气拉出高低差枪线，磁吸炸弹封追兵口。"
            OperatorRole.LUNA -> "侦察箭抓人数，电击箭封死窄门。"
            OperatorRole.HACKCLAW -> "破译器先扫数量，飞刀沉默陷阱再近身。"
            OperatorRole.STINGER -> "烟幕无人机掩护拉人/过线，激素先抬血。"
            OperatorRole.SHEPHERD -> "转角布声波陷阱，触发减速直接拉出打。"
            OperatorRole.ULURU -> "架速凝掩体挡狙线，巡飞弹炸高台架枪。"
        }

        val voiceCallout = primaryCommand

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
                    situationAssessment = assessment,
                    primaryCommand = primaryCommand,
                    actionSteps = actionSteps,
                    movementAdvice = movementAdvice,
                    operatorSynergy = operatorSynergy,
                    voiceCallout = voiceCallout,
                    isOfflineEngine = true,
                    recommendedLineupId = matchedLineup?.id
                )
            )
        )
    }
}
