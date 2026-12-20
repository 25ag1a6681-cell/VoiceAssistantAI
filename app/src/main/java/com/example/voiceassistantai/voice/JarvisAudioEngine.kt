package com.example.voiceassistantai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class JarvisAudioEngine(
    private val context: Context,
    private val onResult: (String?) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())
    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    private val _isListeningState = MutableStateFlow(false)
    val isListeningState: StateFlow<Boolean> = _isListeningState.asStateFlow()

    private val _isSpeakingState = MutableStateFlow(false)
    val isSpeakingState: StateFlow<Boolean> = _isSpeakingState.asStateFlow()

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    fun startListening() {
        startListeningWithCallback(onResult)
    }

    fun startListeningWithCallback(callback: (String?) -> Unit) {
        handler.post {
            try {
                // Real-Time Barge-In Interruption: If TTS is speaking, stop immediately when listening requested
                if (_isSpeakingState.value) {
                    stopTtsPlayback()
                }

                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    speechRecognizer?.destroy()
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                        setRecognitionListener(object : RecognitionListener {
                            override fun onReadyForSpeech(params: Bundle?) {
                                _isListeningState.value = true
                            }
                            override fun onBeginningOfSpeech() {
                                // Barge-in: User started speaking while AI was speaking
                                if (_isSpeakingState.value) {
                                    stopTtsPlayback()
                                }
                            }
                            override fun onRmsChanged(rmsdB: Float) {}
                            override fun onBufferReceived(buffer: ByteArray?) {}
                            override fun onEndOfSpeech() {}
                            override fun onError(error: Int) {
                                _isListeningState.value = false
                                callback(null)
                            }
                            override fun onResults(results: Bundle?) {
                                _isListeningState.value = false
                                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                if (!matches.isNullOrEmpty()) {
                                    callback(matches[0])
                                } else {
                                    callback(null)
                                }
                            }
                            override fun onPartialResults(partialResults: Bundle?) {}
                            override fun onEvent(eventType: Int, params: Bundle?) {}
                        })
                    }

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Aira listening...")
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 10000L)
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 10000L)
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 10000L)
                    }

                    speechRecognizer?.startListening(intent)
                } else {
                    callback(null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                callback(null)
            }
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        handler.post {
            try {
                _isSpeakingState.value = true
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "AiraTTS")
                val delay = (text.length * 60).toLong().coerceAtLeast(1500L)
                handler.postDelayed({
                    _isSpeakingState.value = false
                    onDone?.invoke()
                }, delay)
            } catch (e: Exception) {
                e.printStackTrace()
                _isSpeakingState.value = false
                onDone?.invoke()
            }
        }
    }

    fun stopTtsPlayback() {
        handler.post {
            try {
                tts?.stop()
                _isSpeakingState.value = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun stop() {
        handler.post {
            try {
                stopTtsPlayback()
                speechRecognizer?.stopListening()
                speechRecognizer?.destroy()
                speechRecognizer = null
                _isListeningState.value = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun destroy() {
        stop()
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
