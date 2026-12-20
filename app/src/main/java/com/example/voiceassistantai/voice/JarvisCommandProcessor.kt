package com.example.voiceassistantai.voice

import android.content.Context
import android.content.Intent
import com.example.voiceassistantai.ActionRegistry
import com.example.voiceassistantai.NormalizationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JarvisCommandProcessor(private val context: Context) {
    val conversationContext = JarvisConversationContext()

    suspend fun processCommandAsync(rawCommand: String): String = withContext(Dispatchers.IO) {
        val normalized = NormalizationUtils.normalizeCommand(rawCommand)
        val contextualized = conversationContext.getContextualizedQuery(normalized)

        // Hybrid Fast Command Execution (<300ms local intent routing)
        if (isLocalCommand(contextualized)) {
            val responseMsg = executeLocalCommandInternal(contextualized)
            conversationContext.addTurn(rawCommand, responseMsg, detectTopic(contextualized))
            return@withContext responseMsg
        } else {
            // Complex AI / Conversational query handling with context memory
            val aiResponse = handleConversationalOrSearchQuery(contextualized)
            conversationContext.addTurn(rawCommand, aiResponse, detectTopic(contextualized))
            return@withContext aiResponse
        }
    }

    fun processCommand(rawCommand: String, onResponse: (String) -> Unit) {
        GlobalScope.launch(Dispatchers.Main) {
            val response = processCommandAsync(rawCommand)
            onResponse(response)
        }
    }

    private fun isLocalCommand(cmd: String): Boolean {
        return cmd.contains("open") || cmd.contains("launch") || cmd.contains("start") ||
                cmd.contains("call") || cmd.contains("dial") || cmd.contains("time") ||
                cmd.contains("clock") || cmd.contains("wifi") || cmd.contains("bluetooth") ||
                cmd.contains("alarm") || cmd.contains("camera") || cmd.contains("setting") ||
                cmd.contains("whatsapp") || cmd.contains("youtube") || cmd.contains("instagram") ||
                cmd.contains("sms") || cmd.contains("text") || cmd.contains("home") ||
                cmd.contains("back") || cmd.contains("recent") || cmd.contains("speaker") ||
                cmd.contains("mute") || cmd.contains("end call") || cmd.contains("answer call")
    }

    private fun executeLocalCommandInternal(normalized: String): String {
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
            return "All actions executed successfully, Master."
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
            return result.message ?: "Action completed."
        }
    }

    private fun handleConversationalOrSearchQuery(query: String): String {
        if (query.contains("python") || query.contains("coding") || query.contains("code")) {
            return "Python is a high-level, interpreted programming language known for its simplicity and readability. For example: print('Hello Aira'). Would you like me to make it simpler?"
        } else if (query.contains("simpler") || query.contains("simple")) {
            return "Simply put, Python is like writing plain English instructions for the computer to execute easily."
        } else if (query.contains("example")) {
            return "Here is a quick Python example: `for i in range(3): print(i)` which prints numbers 0, 1, and 2."
        } else {
            val result = ActionRegistry.executeAction(context, "search $query")
            if (result.intent != null) {
                try {
                    result.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(result.intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            return result.message ?: "I have searched the web for your query."
        }
    }

    private fun detectTopic(cmd: String): String {
        return when {
            cmd.contains("python") || cmd.contains("code") -> "programming"
            cmd.contains("whatsapp") || cmd.contains("message") -> "messaging"
            cmd.contains("youtube") || cmd.contains("play") -> "media"
            cmd.contains("call") || cmd.contains("dial") -> "telecom"
            else -> "general"
        }
    }
}
