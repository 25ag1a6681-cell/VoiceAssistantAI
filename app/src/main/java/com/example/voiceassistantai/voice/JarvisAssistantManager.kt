package com.example.voiceassistantai.voice

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class JarvisAssistantManager(private val context: Context) {
    private val audioEngine = JarvisAudioEngine(context) {}
    private val commandProcessor = JarvisCommandProcessor(context)
    private val scope = CoroutineScope(Dispatchers.Main)

    fun startListeningWithPrompt(prompt: String, onFinished: (String) -> Unit) {
        audioEngine.speak(prompt) {
            audioEngine.startListeningWithCallback { command ->
                if (!command.isNullOrBlank()) {
                    scope.launch {
                        val response = commandProcessor.processCommandAsync(command)
                        audioEngine.speak(response) {
                            onFinished(response)
                        }
                    }
                } else {
                    onFinished("No command recognized.")
                }
            }
        }
    }

    fun stop() {
        audioEngine.stop()
    }

    fun destroy() {
        audioEngine.destroy()
    }
}
