package com.goalgetter.app.util

import androidx.compose.ui.graphics.Color

object CategoryUtils {
    val categories = listOf(
        "health",
        "career",
        "personal",
        "relationships",
        "finance"
    )

    val categoryColors = mapOf(
        "health" to Color(0xFF10B981),      // Green
        "career" to Color(0xFF3B82F6),      // Blue
        "personal" to Color(0xFFF59E0B),    // Amber
        "relationships" to Color(0xFFF43F5E), // Rose
        "finance" to Color(0xFF8B5CF6)      // Purple
    )

    val trackingTypes = listOf(
        "progress",  // Numeric progress towards a target
        "habit",     // Daily/weekly habit tracking
        "milestone"  // One-time milestone completion
    )

    fun getCategoryColor(category: String): Color {
        return categoryColors[category] ?: Color(0xFF6B7280)
    }

    fun getCategoryEmoji(category: String): String {
        return when (category) {
            "health" -> "💪"
            "career" -> "💼"
            "personal" -> "🎯"
            "relationships" -> "❤️"
            "finance" -> "💰"
            else -> "📌"
        }
    }

    fun getTrackingTypeLabel(type: String): String {
        return when (type) {
            "progress" -> "Progress Tracking"
            "habit" -> "Daily Habit"
            "milestone" -> "Milestone"
            else -> type
        }
    }
}
