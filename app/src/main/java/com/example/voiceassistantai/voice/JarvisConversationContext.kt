package com.example.voiceassistantai.voice

data class DialogueTurn(
    val userQuery: String,
    val aiResponse: String,
    val topic: String,
    val timestamp: Long = System.currentTimeMillis()
)

class JarvisConversationContext {
    private val history = mutableListOf<DialogueTurn>()
    private var activeTopic: String = "general"
    private val maxHistorySize = 15

    fun addTurn(userQuery: String, aiResponse: String, topic: String = "general") {
        activeTopic = topic
        history.add(DialogueTurn(userQuery, aiResponse, topic))
        if (history.size > maxHistorySize) {
            history.removeAt(0)
        }
    }

    fun getActiveTopic(): String = activeTopic

    fun getLastTurn(): DialogueTurn? = history.lastOrNull()

    fun getContextualizedQuery(newQuery: String): String {
        val lastTurn = getLastTurn() ?: return newQuery
        val lower = newQuery.lowercase()
        
        // Multilingual follow-up triggers across English, Hindi, Telugu, and Tanglish
        val isFollowUp = lower.startsWith("give me") || lower.startsWith("make it") || lower.startsWith("tell me more") ||
                lower.startsWith("how") || lower.startsWith("why") || lower.startsWith("what about") ||
                lower.contains("it") || lower.contains("that") || lower.contains("this") ||
                // Hindi follow-ups
                lower.contains("ek example") || lower.contains("aur batao") || lower.contains("aasan") || lower.contains("aise hi") ||
                // Telugu follow-ups
                lower.contains("oka udaharanivvu") || lower.contains("saralanga") || lower.contains("inka cheppu") || lower.contains("idi emiti") ||
                // Tanglish follow-ups
                lower.contains("oru example") || lower.contains("inka") || lower.contains("koncham") ||
                lower.contains("simpler ah") || lower.contains("vera") || lower.contains("puriya") || lower.contains("mari")

        if (isFollowUp) {
            return "Regarding previous topic '$activeTopic' ('${lastTurn.userQuery} -> ${lastTurn.aiResponse}'): $newQuery"
        }
        return newQuery
    }

    fun clear() {
        history.clear()
        activeTopic = "general"
    }
}
