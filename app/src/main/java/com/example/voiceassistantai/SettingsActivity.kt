package com.example.voiceassistantai

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.voiceassistantai.voice.JarvisAssistantManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var switchHeyAira: SwitchCompat
    private lateinit var seekBarSensitivity: SeekBar
    private lateinit var tvSensitivityValue: TextView
    private lateinit var switchVoiceResponse: SwitchCompat
    private lateinit var switchBackgroundListening: SwitchCompat
    private lateinit var tvMicStatus: TextView
    private lateinit var btnGrantMic: Button
    private lateinit var tvDefaultAssistantStatus: TextView
    private lateinit var btnOpenDefaultAssistant: Button
    private lateinit var btnTestWakeWord: Button

    private lateinit var assistantManager: JarvisAssistantManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        assistantManager = JarvisAssistantManager(this)

        switchHeyAira = findViewById(R.id.switchHeyAira)
        seekBarSensitivity = findViewById(R.id.seekBarSensitivity)
        tvSensitivityValue = findViewById(R.id.tvSensitivityValue)
        switchVoiceResponse = findViewById(R.id.switchVoiceResponse)
        switchBackgroundListening = findViewById(R.id.switchBackgroundListening)
        tvMicStatus = findViewById(R.id.tvMicStatus)
        btnGrantMic = findViewById(R.id.btnGrantMic)
        tvDefaultAssistantStatus = findViewById(R.id.tvDefaultAssistantStatus)
        btnOpenDefaultAssistant = findViewById(R.id.btnOpenDefaultAssistant)
        btnTestWakeWord = findViewById(R.id.btnTestWakeWord)

        loadPreferences()
        updateStatuses()

        switchHeyAira.setOnCheckedChangeListener { _, isChecked ->
            savePreference("key_hey_aira_enabled", isChecked)
            Toast.makeText(this, "Hey AIRA wake word ${if (isChecked) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
        }

        seekBarSensitivity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvSensitivityValue.text = "Sensitivity: $progress%"
                if (fromUser) {
                    savePreference("key_wake_word_sensitivity", progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        switchVoiceResponse.setOnCheckedChangeListener { _, isChecked ->
            savePreference("key_voice_response", isChecked)
            Toast.makeText(this, "Voice Response ${if (isChecked) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
        }

        switchBackgroundListening.setOnCheckedChangeListener { _, isChecked ->
            savePreference("key_background_listening", isChecked)
            Toast.makeText(this, "Background Listening ${if (isChecked) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
            if (isChecked) {
                val serviceIntent = Intent(this, VoiceAssistantService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
            }
        }

        btnGrantMic.setOnClickListener {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1001)
        }

        btnOpenDefaultAssistant.setOnClickListener {
            try {
                // Open Voice Input / Default Assistant settings
                val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
                startActivity(intent)
            } catch (e: Exception) {
                try {
                    val intent = Intent(Settings.ACTION_SETTINGS)
                    startActivity(intent)
                } catch (ex: Exception) {
                    Toast.makeText(this, "Unable to open settings", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnTestWakeWord.setOnClickListener {
            Toast.makeText(this, "Simulating wake word 'Hey AIRA'...", Toast.LENGTH_SHORT).show()
            assistantManager.startListeningWithPrompt("Yes Master, I'm listening") { response ->
                Toast.makeText(this, "AIRA Action Result: $response", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadPreferences() {
        val prefs = getSharedPreferences("aira_prefs", Context.MODE_PRIVATE)
        switchHeyAira.isChecked = prefs.getBoolean("key_hey_aira_enabled", true)
        val sensitivity = prefs.getInt("key_wake_word_sensitivity", 75)
        seekBarSensitivity.progress = sensitivity
        tvSensitivityValue.text = "Sensitivity: $sensitivity%"
        switchVoiceResponse.isChecked = prefs.getBoolean("key_voice_response", true)
        switchBackgroundListening.isChecked = prefs.getBoolean("key_background_listening", true)
    }

    private fun savePreference(key: String, value: Any) {
        val prefs = getSharedPreferences("aira_prefs", Context.MODE_PRIVATE).edit()
        when (value) {
            is Boolean -> prefs.putBoolean(key, value)
            is Int -> prefs.putInt(key, value)
            is String -> prefs.putString(key, value)
        }
        prefs.apply()
    }

    private fun updateStatuses() {
        val micGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micGranted) {
            tvMicStatus.text = "Microphone Permission: Granted"
            btnGrantMic.isEnabled = false
            btnGrantMic.alpha = 0.5f
        } else {
            tvMicStatus.text = "Microphone Permission: Not Granted"
            btnGrantMic.isEnabled = true
            btnGrantMic.alpha = 1.0f
        }

        // Check default assistant status heuristic
        val defaultAssistant = Settings.Secure.getString(contentResolver, "assistant")
        if (defaultAssistant != null && defaultAssistant.contains(packageName)) {
            tvDefaultAssistantStatus.text = "Default Assistant Status: Configured (AIRA Active)"
        } else {
            tvDefaultAssistantStatus.text = "Default Assistant Status: Tap below to set AIRA as Default Assistant"
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatuses()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            updateStatuses()
        }
    }

    override fun onDestroy() {
        assistantManager.destroy()
        super.onDestroy()
    }
}
