package com.example.data.ai

import android.util.Log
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
                description = "Overall tactical threat severity: LOW, ELEVATED, HIGH, or CRITICAL"
            ),
            "situationAssessment" to Schema.string(
                description = "Concise 1-2 sentence Chinese battlefield assessment based on map POIs, sound cues, and squad status"
            ),
            "primaryCommand" to Schema.string(
                description = "Single decisive 1-sentence tactical command in Chinese for immediate execution"
            ),
            "actionSteps" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short numbered actionable steps in Chinese (e.g. '1. ...', '2. ...', '3. ...')"
            ),
            "movementAdvice" to Schema.string(
                description = "Specific rotation, cover, or extraction route recommendation in Chinese tailored to the current map"
            ),
            "operatorSynergy" to Schema.string(
                description = "Specific skill/gadget usage advice in Chinese for the player's chosen Delta Force operator"
            ),
            "voiceCallout" to Schema.string(
                description = "Ultra-concise 1-2 sentence spoken tactical callout in Chinese suitable for fast TTS audio playback during combat"
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            你是《三角洲行动》(Delta Force) 高阶实战战术指挥官AI，精通“烽火地带”(撤离摸金)与“全面战场”(据点攻防)全部地图结构、关键点位、撤离机制及干员技能体系。
            玩家在紧张对局中通过语音或文字向你口述场上情报（如脚步声数量、方向、楼层、敌方干员大招、队友倒地、护甲/药品状态、背包价值、撤离点位置等）。
            要求：
            1. 全部使用简洁、果断、实战化的中文军事/FPS术语输出，避免空泛废话，让玩家扫一眼或听播报就能立刻执行。
            2. 必须结合玩家当前的地图点位、敌情方位、存活人数、补给状态、背包价值与所选干员技能给出针对性决策。
            3. 在烽火地带若玩家携带“大红/高价值物资”或人数劣势/残血缺药，优先建议止战保命、封烟拉扯与低风险撤离路线。
            4. 严格按指定JSON结构返回结果。
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = tacticalSchema
        maxOutputTokens = 4096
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
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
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

        emit(TacticalAnalysisResult.Analyzing("正在连接 Gemini 战术指挥官分析实时战况..."))

        val promptText = buildPrompt(context, cleaned)

        try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(TacticalAnalysisResult.Analyzing("正在生成实时战术指令与撤离路线..."))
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
            emit(TacticalAnalysisResult.Error("战术分析响应超时，请检查网络后重试。"))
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
        val teamPos = ctx.teamSector?.let { "${it.code} ${it.name} (${it.calloutNote})" } ?: "未在雷达标定"
        val enemyPos = ctx.enemySector?.let { "${it.code} ${it.name} (${it.calloutNote})" } ?: "未在雷达标定"
        return """
            【当前战场环境】
            - 游戏模式：${ctx.mode.displayName} (${ctx.mode.subtitle})
            - 战区地图：${ctx.mapName}
            - 我方操作干员：${ctx.operator.displayName} (${ctx.operator.roleClass} - ${ctx.operator.tacticalTrait})
            - 小队存活人数：${ctx.squadAlive}/3
            - 护甲与补给状态：${ctx.supplyStatus.label}
            - 背包战利品状态：${ctx.lootTier}
            - 雷达我方标点：$teamPos
            - 雷达敌情标点：$enemyPos

            【玩家实时语音/文字报点】
            $report

            请立即给出最精准、可执行的实时战术建议。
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
        } else {
            emptyList()
        }.ifEmpty {
            listOf("1. 立即寻找就近硬掩体确认安全视野。", "2. 与队友同步敌方方位并预留撤离道具。")
        }

        val primaryCommand = json.optString("primaryCommand").ifBlank { "稳住架枪线，确认敌情后再行动！" }
        val voiceCallout = json.optString("voiceCallout").ifBlank {
            "${threatLevel.label}。$primaryCommand"
        }

        return TacticalBriefing(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            mapName = ctx.mapName,
            modeName = ctx.mode.displayName,
            operatorName = ctx.operator.displayName,
            rawIntel = report,
            threatLevel = threatLevel,
            situationAssessment = json.optString("situationAssessment").ifBlank { "已完成战况研判，请按指令执行。" },
            primaryCommand = primaryCommand,
            actionSteps = steps,
            movementAdvice = json.optString("movementAdvice").ifBlank { "依托掩体拉扯站位，注意周边第三方脚步。" },
            operatorSynergy = json.optString("operatorSynergy").ifBlank { "合理利用${ctx.operator.displayName}技能创造局部优势。" },
            voiceCallout = voiceCallout,
            isOfflineEngine = false
        )
    }
}
