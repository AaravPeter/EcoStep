package com.example.appothon.data.models

enum class GoalCategory(
    val displayName: String,
    val iconEmoji: String,
    val hexColor: Long
) {
    ALL("All", "🌱", 0xFF4CAF50L),
    WASTE("Waste & Plastic", "♻️", 0xFF388E3CL),
    ENERGY("Energy Saving", "⚡", 0xFFFBC02DL),
    TRANSIT("Green Mobility", "🚲", 0xFF0288D1L),
    FOOD("Sustainable Food", "🌿", 0xFF8BC34AL),
    WATER("Water Care", "💧", 0xFF00ACC1L)
}

data class EcoGoal(
    val id: String,
    val title: String,
    val description: String,
    val category: GoalCategory,
    val points: Int,
    val co2SavedKg: Double,
    val waterSavedLiters: Int = 0,
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isCompletedToday: Boolean = false,
    val isCustom: Boolean = false
)

data class EcoBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val requiredPoints: Int,
    val isUnlocked: Boolean = false,
    val unlockedDateText: String? = null
)

data class EcoTip(
    val id: String,
    val title: String,
    val description: String,
    val category: GoalCategory,
    val impactFact: String,
    val isBookmarked: Boolean = false
)

data class EcoLogEntry(
    val id: String,
    val timestampText: String,
    val actionTitle: String,
    val category: GoalCategory,
    val pointsEarned: Int,
    val co2SavedKg: Double,
    val note: String = ""
)

data class UserEcoProfile(
    val levelName: String = "Eco Beginner",
    val levelNumber: Int = 1,
    val currentXp: Int = 0,
    val xpToNextLevel: Int = 100,
    val streakDays: Int = 1,
    val totalPoints: Int = 0,
    val totalCo2SavedKg: Double = 0.0,
    val totalWaterSavedLiters: Int = 0,
    val totalWasteReducedKg: Double = 0.0
)
