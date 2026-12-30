package com.drivenova.auto.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import com.drivenova.auto.model.PaneModuleType
import com.drivenova.auto.model.SplitLayoutMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed class VoiceCommandAction {
    data class OpenModuleInPane(val module: PaneModuleType, val paneIndex: Int, val query: String? = null) : VoiceCommandAction()
    data class ChangeLayout(val layoutMode: SplitLayoutMode) : VoiceCommandAction()
    data class AdjustVolume(val delta: Int) : VoiceCommandAction()
    data class SwitchTheme(val dark: Boolean) : VoiceCommandAction()
    data class Unknown(val transcript: String) : VoiceCommandAction()
}

class VoiceAssistantManager(
    private val context: Context,
    private val onCommandParsed: (VoiceCommandAction) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _lastTranscript = MutableStateFlow("")
    val lastTranscript: StateFlow<String> = _lastTranscript.asStateFlow()

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("vi", "VN")
                ttsReady = true
            }
        }
    }

    fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "drivenova_tts")
        }
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            speak("Thiết bị chưa hỗ trợ nhận diện giọng nói")
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _isListening.value = false
                }
                override fun onError(error: Int) {
                    _isListening.value = false
                }
                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (spoken.isNotBlank()) {
                        _lastTranscript.value = spoken
                        val action = parseVietnameseCommand(spoken)
                        onCommandParsed(action)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Nói lệnh tiếng Việt...")
        }
        speechRecognizer?.startListening(intent)
    }

    fun parseVietnameseCommand(raw: String): VoiceCommandAction {
        val text = raw.lowercase(Locale("vi", "VN")).trim()
        val paneIndex = when {
            text.contains("ô 2") || text.contains("màn 2") || text.contains("bên phải") -> 1
            text.contains("ô 3") || text.contains("màn 3") -> 2
            text.contains("ô 4") || text.contains("màn 4") -> 3
            else -> 0
        }

        return when {
            text.contains("chia 4") || text.contains("4 ô") ->
                VoiceCommandAction.ChangeLayout(SplitLayoutMode.GRID_4)
            text.contains("chia 3") || text.contains("3 ô") ->
                VoiceCommandAction.ChangeLayout(SplitLayoutMode.SPLIT_3)
            text.contains("chia 2") || text.contains("2 ô") || text.contains("chia đôi") ->
                VoiceCommandAction.ChangeLayout(SplitLayoutMode.SPLIT_2)
            text.contains("toàn màn hình") || text.contains("1 ô") ->
                VoiceCommandAction.ChangeLayout(SplitLayoutMode.SINGLE)
            text.contains("tăng âm lượng") || text.contains("to lên") ->
                VoiceCommandAction.AdjustVolume(+2)
            text.contains("giảm âm lượng") || text.contains("nhỏ lại") ->
                VoiceCommandAction.AdjustVolume(-2)
            text.contains("chế độ tối") || text.contains("giao diện tối") ->
                VoiceCommandAction.SwitchTheme(true)
            text.contains("chế độ sáng") || text.contains("giao diện sáng") ->
                VoiceCommandAction.SwitchTheme(false)
            text.contains("youtube") || text.contains("nhạc") || text.contains("video") -> {
                val query = text.replace("mở youtube", "")
                    .replace("phát nhạc", "")
                    .replace("ô 1", "").replace("ô 2", "").trim()
                VoiceCommandAction.OpenModuleInPane(PaneModuleType.NOVA_TUBE, paneIndex, query.ifBlank { null })
            }
            text.contains("bản đồ") || text.contains("chỉ đường") || text.contains("dẫn đường") -> {
                val dest = text.substringAfter("đến", "").substringAfter("tới", "").trim()
                VoiceCommandAction.OpenModuleInPane(PaneModuleType.NOVA_MAP, paneIndex, dest.ifBlank { null })
            }
            text.contains("trình duyệt") || text.contains("web") ->
                VoiceCommandAction.OpenModuleInPane(PaneModuleType.NOVA_BROWSER, paneIndex)
            text.contains("tin nhắn") || text.contains("cuộc gọi") ->
                VoiceCommandAction.OpenModuleInPane(PaneModuleType.NOVA_COMMS, paneIndex)
            else -> VoiceCommandAction.Unknown(raw)
        }
    }

    fun release() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
    }
}
