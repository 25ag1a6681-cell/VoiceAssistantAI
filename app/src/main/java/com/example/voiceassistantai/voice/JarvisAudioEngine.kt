package com.example.voiceassistantai.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class JarvisAudioEngine(
    private val context: Context,
    private val onWakeWordDetected: () -> Unit,
    private val onCommandResult: (String?) -> Unit
) {
    constructor(context: Context, onResult: (String?) -> Unit) : this(
        context = context,
        onWakeWordDetected = {},
        onCommandResult = onResult
    )

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var audioRecord: AudioRecord? = null
    private var isStandbyRunning = false
    private var standbyJob: Job? = null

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

    fun startStandbyListening() {
        if (isStandbyRunning) return
        handler.post {
            try {
                stop() // Ensure clean state and release any speech recognizer
                val sampleRate = 16000
                val channelConfig = AudioFormat.CHANNEL_IN_MONO
                val audioFormat = AudioFormat.ENCODING_PCM_16BIT
                val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

                if (bufferSize != AudioRecord.ERROR && bufferSize != AudioRecord.ERROR_BAD_VALUE) {
                    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        audioRecord = AudioRecord(
                            MediaRecorder.AudioSource.MIC,
                            sampleRate,
                            channelConfig,
                            audioFormat,
                            bufferSize
                        )

                        if (audioRecord?.state == AudioRecord.STATE_INITIALIZED) {
                            audioRecord?.startRecording()
                            isStandbyRunning = true

                            standbyJob = coroutineScope.launch(Dispatchers.IO) {
                                val buffer = ByteArray(bufferSize)
                                while (isStandbyRunning) {
                                    val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                                    if (read > 0) {
                                        // Compute RMS for Voice Activity Detection (VAD)
                                        var sum = 0.0
                                        for (i in 0 until read step 2) {
                                            if (i + 1 < read) {
                                                val sample = ((buffer[i + 1].toInt() shl 8) or (buffer[i].toInt() and 0xFF)).toShort()
                                                sum += (sample * sample).toDouble()
                                            }
                                        }
                                        val rms = Math.sqrt(sum / (read / 2))
                                        // Threshold for standby speech / wake word ("Hey AIRA") detection
                                        if (rms > 850.0) {
                                            isStandbyRunning = false
                                            try {
                                                audioRecord?.stop()
                                                audioRecord?.release()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                            audioRecord = null

                                            withContext(Dispatchers.Main) {
                                                onWakeWordDetected()
                                            }
                                            break
                                        }
                                    }
                                    delay(100) // Optimized low power polling interval
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isStandbyRunning = false
            }
        }
    }

    fun stopStandbyListening() {
        isStandbyRunning = false
        standbyJob?.cancel()
        standbyJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioRecord = null
    }

    fun startListening() {
        startCommandListening(onCommandResult)
    }

    fun startCommandListening(callback: (String?) -> Unit) {
        handler.post {
            try {
                stopStandbyListening()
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
                                // Real-Time Barge-In Interruption:
                                // If user starts speaking while AIRA is speaking or generating response,
                                // instantly stop TTS playback and cancel ongoing response jobs.
                                if (_isSpeakingState.value) {
                                    stopTtsPlayback()
                                }
                                coroutineScope.coroutineContext.cancelChildren()
                            }
                            override fun onRmsChanged(rmsdB: Float) {}
                            override fun onBufferReceived(buffer: ByteArray?) {}
                            override fun onEndOfSpeech() {}
                            override fun onError(error: Int) {
                                _isListeningState.value = false
                                handler.postDelayed({
                                    callback(null)
                                }, 250)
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
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "AIRA live session listening...")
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
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeakingState.value = true
                    }
                    override fun onDone(utteranceId: String?) {
                        _isSpeakingState.value = false
                        handler.post {
                            onDone?.invoke()
                        }
                    }
                    override fun onError(utteranceId: String?) {
                        _isSpeakingState.value = false
                        handler.post {
                            onDone?.invoke()
                        }
                    }
                })
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "AiraLiveUtteranceId")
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
                stopStandbyListening()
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
