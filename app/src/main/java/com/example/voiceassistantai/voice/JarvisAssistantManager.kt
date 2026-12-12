package com.example.voiceassistantai.voice

import android.content.Context

class JarvisAssistantManager(private val context: Context) {
    private val audioEngine = JarvisAudioEngine(context) {}
    private val commandProcessor = JarvisCommandProcessor(context)

    fun startListeningWithPrompt(prompt: String, onFinished: (String) -> Unit) {
        audioEngine.speak(prompt) {
            audioEngine.startListeningWithCallback { command ->
                if (!command.isNullOrBlank()) {
                    commandProcessor.processCommand(command) { response ->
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
