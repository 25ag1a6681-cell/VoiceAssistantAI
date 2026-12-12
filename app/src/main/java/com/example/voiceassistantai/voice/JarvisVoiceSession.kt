package com.example.voiceassistantai.voice

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.service.voice.VoiceInteractionSession

class JarvisVoiceSession(context: Context) : VoiceInteractionSession(context) {

    private lateinit var audioEngine: JarvisAudioEngine
    private lateinit var commandProcessor: JarvisCommandProcessor

    override fun onCreate() {
        super.onCreate()
        // Critical: setUiEnabled(false) prevents showing assistant window / stealing screen focus / black screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setUiEnabled(false)
        }
        commandProcessor = JarvisCommandProcessor(context)
        audioEngine = JarvisAudioEngine(context) { command: String? ->
            if (!command.isNullOrBlank()) {
                commandProcessor.processCommand(command) { response: String ->
                    audioEngine.speak(response) {
                        finish()
                    }
                }
            } else {
                finish()
            }
        }
    }

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        audioEngine.speak("Yes Master, Jarvis is listening...") {
            audioEngine.startListening()
        }
    }

    override fun onHide() {
        super.onHide()
        audioEngine.stop()
    }

    override fun onDestroy() {
        audioEngine.destroy()
        super.onDestroy()
    }
}
