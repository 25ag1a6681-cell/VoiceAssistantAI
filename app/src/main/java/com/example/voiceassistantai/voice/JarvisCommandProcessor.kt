package com.example.voiceassistantai.voice

import android.content.Context
import android.content.Intent
import com.example.voiceassistantai.ActionRegistry
import com.example.voiceassistantai.NormalizationUtils

class JarvisCommandProcessor(private val context: Context) {

    fun processCommand(rawCommand: String, onResponse: (String) -> Unit) {
        val normalized = NormalizationUtils.normalizeCommand(rawCommand)

        // Multi-Step Command Execution (separated by "and", ",", "then", "apram", "pinbe")
        if (normalized.contains(" and ") || normalized.contains(",") || normalized.contains(" then ") || normalized.contains(" apram ") || normalized.contains(" pinbe ")) {
            val steps = normalized.split(" and |, | then | apram | pinbe ".toRegex()).dropLastWhile { it.isEmpty() }
            for (step in steps) {
                val subCmd = step.trim()
                if (subCmd.isNotEmpty()) {
                    val result = ActionRegistry.executeAction(context, subCmd)
                    if (result.intent != null) {
                        try {
                            result.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(result.intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
            onResponse("All actions executed successfully, Master.")
        } else {
            val result = ActionRegistry.executeAction(context, normalized)
            if (result.intent != null) {
                try {
                    result.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(result.intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            onResponse(result.message ?: "Action completed.")
        }
    }
}
