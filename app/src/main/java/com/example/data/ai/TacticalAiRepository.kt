package com.example.data.ai

import android.util.Log
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.model.BattlefieldContext
import com.example.data.model.TacticalBriefing
import com.example.data.model.ThreatLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiTacticalAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface TacticalAnalysisResult {
    data object Idle : TacticalAnalysisResult
    data class Analyzing(val partialStatus: String) : TacticalAnalysisResult
    data class Success(val briefing: TacticalBriefing) : TacticalAnalysisResult
    data class Error(val message: String) : TacticalAnalysisResult
}

interface TacticalAiRepository {
    fun analyzeBattlefield(
        context: BattlefieldContext,
        intelReport: String
    ): Flow<TacticalAnalysisResult>
}

class GeminiTacticalAiRepository : TacticalAiRepository {

    private val tacticalSchema = Schema.obj(
        properties = mapOf(
            "threatLevel" to Schema.enumeration(
                values = listOf("LOW", "ELEVATED", "HIGH", "CRITICAL"),
                description = "Overall tactical threat severity"
            ),
            "primaryCommand" to Schema.string(
                description = "A single ultra-decisive Chinese imperative order under 18 characters telling the player the exact next move (e.g., '立刻封烟退水泥厂，别硬刚！')"
            ),
            "actionSteps" to Schema.array(
                items = Schema.string(),
                description = "Exactly 2 ultra-short numbered Chinese execution steps, each under 16 characters"
            ),
            "voiceCallout" to Schema.string(
                description = "Ultra-short spoken Chinese command under 24 characters for instant TTS"
            ),
            "situationAssessment" to Schema.string(
                description = "One concise sentence explaining why this is the optimal call"
            ),
            "movementAdvice" to Schema.string(
                description = "One short sentence giving exact next cover or extraction destination"
            ),
            "operatorSynergy" to Schema.string(
                description = "One short sentence telling exactly which operator skill to press right now"
            ),
            "recommendedLineupId" to Schema.string(
                description = "Optional matching lineup ID from the provided candidate list, or empty string",
                nullable = true
            )
        ),
        optionalProperties = listOf("recommendedLineupId")
    )

    private val systemPrompt = content {
        text(
            """
            你是《三角洲行动》前线指挥官AI。玩家正在紧张交火中，没时间看长篇分析，不要摆条件、不要写“如果……可以……”的废话！
            你必须直接替玩家拍板，只告诉他【现在这一秒最应该干什么】：
            1. primaryCommand 必须是 1 句不超过 18 个字的死命令（动词+点位/技能，例如：“立刻向东门封烟，贴墙撤进变电站！”或“手炮轰门后开大直接强吃！”）。
            2. actionSteps 严格只给 2 条，每条不超过 16 个字，写清楚具体手脚动作。
            3. voiceCallout 不超过 24 个字，直接喊出核心动作。
            4. 如果携带大红/满包或人数劣势/缺药，无条件优先指令保命撤离，禁止建议对枪。
            5. 若候选道具描点中有匹配的，填入其 id 到 recommendedLineupId。
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = tacticalSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildConfig(level),
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override fun analyzeBattlefield(
        context: BattlefieldContext,
        intelReport: String
    ): Flow<TacticalAnalysisResult> = flow {
        val cleaned = intelReport.trim()
        if (cleaned.isEmpty()) {
            emit(TacticalAnalysisResult.Error("请先通过语音或文字输入场上情报。"))
            return@flow
        }

        emit(TacticalAnalysisResult.Analyzing("正在生成即刻行动指令..."))

        val promptText = buildPrompt(context, cleaned)

        try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                emit(TacticalAnalysisResult.Error("战术指挥官返回空响应，请重试。"))
                return@flow
            }

            val briefing = parseBriefing(context, cleaned, jsonString)
            emit(TacticalAnalysisResult.Success(briefing))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tactical inference timed out after fallback attempt", e)
            emit(TacticalAnalysisResult.Error("战术分析响应超时，请重试或切换本地引擎。"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI tactical inference failed", e)
            emit(
                TacticalAnalysisResult.Error(
                    e.localizedMessage ?: "实时战术分析请求失败，请稍后重试。"
                )
            )
        }
    }

    private fun buildPrompt(ctx: BattlefieldContext, report: String): String {
        val teamPos = ctx.teamSector?.let { "${it.code} ${it.name}" } ?: "未标"
        val enemyPos = ctx.enemySector?.let { "${it.code} ${it.name}" } ?: "未标"
        val candidateLineups = LineupGuideCatalog.lineupsForMap(ctx.mapId)
            .filter { it.operator == ctx.operator }
            .joinToString("\n") { "- id=${it.id}: [${it.sectorName}] ${it.title} (${it.gadgetName})" }
            .ifBlank { "无" }

        return """
            模式:${ctx.mode.displayName} | 地图:${ctx.mapName} | 干员:${ctx.operator.displayName}
            存活:${ctx.squadAlive}/3 | 补给:${ctx.supplyStatus.label} | 背包:${ctx.lootTier}
            我方:${teamPos} | 敌方:${enemyPos}
            当前干员可用描点:
            $candidateLineups

            情报：$report
            直接拍板给出下一步唯一最优先指令！
        """.trimIndent()
    }

    private fun parseBriefing(
        ctx: BattlefieldContext,
        report: String,
        rawJson: String
    ): TacticalBriefing {
        val json = JSONObject(rawJson)
        val threatStr = json.optString("threatLevel", "ELEVATED").uppercase()
        val threatLevel = ThreatLevel.entries.firstOrNull { it.name == threatStr }
            ?: ThreatLevel.ELEVATED

        val stepsArray = json.optJSONArray("actionSteps")
        val steps = if (stepsArray != null) {
            (0 until stepsArray.length())
                .map { stepsArray.optString(it).trim() }
                .filter { it.isNotEmpty() }
                .take(2)
        } else {
            emptyList()
        }.ifEmpty {
            listOf("1. 立刻贴近硬掩体断枪线", "2. 预留烟雾随时准备转点")
        }

        val primaryCommand = json.optString("primaryCommand").ifBlank { "立刻缩回硬掩体，别露头！" }
        val voiceCallout = json.optString("voiceCallout").ifBlank { primaryCommand }

        val candidateId = json.optString("recommendedLineupId").takeIf { it.isNotBlank() && it != "null" }
        val matchedLineupId = LineupGuideCatalog.findById(candidateId)?.id
            ?: LineupGuideCatalog.findBestMatch(
                mapId = ctx.mapId,
                operator = ctx.operator,
                intelText = report,
                sectorId = ctx.enemySector?.id ?: ctx.teamSector?.id
            )?.id

        return TacticalBriefing(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            mapName = ctx.mapName,
            modeName = ctx.mode.displayName,
            operatorName = ctx.operator.displayName,
            rawIntel = report,
            threatLevel = threatLevel,
            situationAssessment = json.optString("situationAssessment").ifBlank { "已按当前战力与点位锁定最优解。" },
            primaryCommand = primaryCommand,
            actionSteps = steps,
            movementAdvice = json.optString("movementAdvice").ifBlank { "贴反斜面掩体转移至安全区。" },
            operatorSynergy = json.optString("operatorSynergy").ifBlank { "优先使用${ctx.operator.displayName}技能抢先手。" },
            voiceCallout = voiceCallout,
            isOfflineEngine = false,
            recommendedLineupId = matchedLineupId
        )
    }
}
