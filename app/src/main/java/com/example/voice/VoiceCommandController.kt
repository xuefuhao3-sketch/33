package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "VoiceCommandController"

sealed interface VoiceListenState {
    data object Idle : VoiceListenState
    data class Listening(val partialText: String, val rmsLevel: Float) : VoiceListenState
    data class Error(val message: String) : VoiceListenState
}

class VoiceCommandController(context: Context) {
    private val appContext = context.applicationContext
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    private val _listenState = MutableStateFlow<VoiceListenState>(VoiceListenState.Idle)
    val listenState: StateFlow<VoiceListenState> = _listenState.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    val isRecognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    init {
        textToSpeech = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = textToSpeech?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                isTtsReady = res != TextToSpeech.LANG_MISSING_DATA &&
                    res != TextToSpeech.LANG_NOT_SUPPORTED
                if (!isTtsReady) {
                    textToSpeech?.setLanguage(Locale.CHINESE)
                    isTtsReady = true
                }
                textToSpeech?.setSpeechRate(1.12f)
            } else {
                Log.w(TAG, "TTS initialization failed with status=$status")
            }
        }
    }

    fun startListening(
        preferOffline: Boolean = false,
        onFinalResult: (String) -> Unit
    ) {
        if (!isRecognitionAvailable) {
            _listenState.value = VoiceListenState.Error(
                "当前设备或模拟器未安装系统语音识别服务，请使用下方文字输入或快捷报点。"
            )
            return
        }

        stopListeningInternal()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _listenState.value = VoiceListenState.Listening("", 0.1f)
            }

            override fun onBeginningOfSpeech() {
                _listenState.value = VoiceListenState.Listening("正在接收战场语音...", 0.3f)
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)
                val current = _listenState.value
                if (current is VoiceListenState.Listening) {
                    _listenState.value = current.copy(rmsLevel = normalized)
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                val current = _listenState.value
                if (current is VoiceListenState.Listening) {
                    _listenState.value = current.copy(rmsLevel = 0.05f)
                }
            }

            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "麦克风录音异常，请检查音频权限"
                    SpeechRecognizer.ERROR_NO_MATCH -> "未识别到清晰语音，请靠近麦克风重试"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "未检测到说话内容，请重试"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "缺少麦克风权限，请授权后再试"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "系统离线语音包未就绪或网络异常，请改用文字或快捷报点"
                    else -> "语音识别暂不可用 (错误码 $error)，可使用文字输入"
                }
                _listenState.value = VoiceListenState.Error(msg)
                stopListeningInternal()
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val finalText = matches?.firstOrNull()?.trim().orEmpty()
                _listenState.value = VoiceListenState.Idle
                stopListeningInternal()
                if (finalText.isNotEmpty()) {
                    onFinalResult(finalText)
                } else {
                    _listenState.value = VoiceListenState.Error("未识别到有效语音内容")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!partial.isNullOrEmpty()) {
                    val current = _listenState.value
                    val rms = (current as? VoiceListenState.Listening)?.rmsLevel ?: 0.3f
                    _listenState.value = VoiceListenState.Listening(partial, rms)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            if (preferOffline) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

        try {
            _listenState.value = VoiceListenState.Listening("", 0.1f)
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _listenState.value = VoiceListenState.Error("启动语音识别失败，请使用文字输入或快捷报点")
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _listenState.value = VoiceListenState.Idle
    }

    fun clearError() {
        if (_listenState.value is VoiceListenState.Error) {
            _listenState.value = VoiceListenState.Idle
        }
    }

    private fun stopListeningInternal() {
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying SpeechRecognizer", e)
        }
        speechRecognizer = null
    }

    fun speak(text: String) {
        if (!isTtsReady || text.isBlank()) return
        _isSpeaking.value = true
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tac_callout_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        stopListeningInternal()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
