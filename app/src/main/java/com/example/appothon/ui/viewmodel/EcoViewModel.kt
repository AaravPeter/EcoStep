package com.example.appothon.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.appothon.data.models.EcoBadge
import com.example.appothon.data.models.EcoGoal
import com.example.appothon.data.models.EcoLogEntry
import com.example.appothon.data.models.EcoTip
import com.example.appothon.data.models.GoalCategory
import com.example.appothon.data.models.UserEcoProfile
import com.example.appothon.data.repository.EcoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class EcoUiState(
    val goals: List<EcoGoal> = emptyList(),
    val tips: List<EcoTip> = emptyList(),
    val badges: List<EcoBadge> = emptyList(),
    val logs: List<EcoLogEntry> = emptyList(),
    val userProfile: UserEcoProfile = UserEcoProfile(),
    val selectedCategory: GoalCategory = GoalCategory.ALL,
    val selectedTab: Int = 0,
    val currentTipIndex: Int = 0,
    val newlyUnlockedBadge: EcoBadge? = null,
    val showAddGoalDialog: Boolean = false,
    val showLogActionDialog: Boolean = false,
    val selectedBadgeDetail: EcoBadge? = null
) {
    val filteredGoals: List<EcoGoal>
        get() = if (selectedCategory == GoalCategory.ALL) {
            goals
        } else {
            goals.filter { it.category == selectedCategory }
        }

    val completedGoalsCountToday: Int
        get() = goals.count { it.isCompletedToday }

    val totalGoalsCountToday: Int
        get() = goals.size

    val todayCompletionPercentage: Float
        get() = if (totalGoalsCountToday == 0) 0f else (completedGoalsCountToday.toFloat() / totalGoalsCountToday.toFloat())

    val pointsEarnedToday: Int
        get() = goals.filter { it.isCompletedToday }.sumOf { it.points }

    val co2SavedTodayKg: Double
        get() = goals.filter { it.isCompletedToday }.sumOf { it.co2SavedKg }

    val currentTip: EcoTip?
        get() = if (tips.isNotEmpty()) tips[currentTipIndex % tips.size] else null
}

class EcoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EcoRepository(application)

    private val _uiState = MutableStateFlow(EcoUiState())
    val uiState: StateFlow<EcoUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val profile = repository.getUserProfile()
        val goals = repository.getInitialGoals()
        val tips = repository.getInitialTips()
        val badges = repository.getInitialBadges(profile.totalPoints)
        val logs = repository.getLogs()

        _uiState.update {
            it.copy(
                userProfile = profile,
                goals = goals,
                tips = tips,
                badges = badges,
                logs = logs
            )
        }
    }

    fun setSelectedCategory(category: GoalCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setSelectedTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun toggleGoalCompleted(goalId: String) {
        var unlockedBadge: EcoBadge? = null

        _uiState.update { currentState ->
            val updatedGoals = currentState.goals.map { goal ->
                if (goal.id == goalId) {
                    val nextCompleted = !goal.isCompletedToday
                    val nextCount = if (nextCompleted) goal.targetCount else 0
                    goal.copy(isCompletedToday = nextCompleted, currentCount = nextCount)
                } else goal
            }

            val targetGoal = currentState.goals.find { it.id == goalId }
            val isNowCompleted = updatedGoals.find { it.id == goalId }?.isCompletedToday == true

            var profile = currentState.userProfile
            if (targetGoal != null) {
                val pointDelta = if (isNowCompleted) targetGoal.points else -targetGoal.points
                val co2Delta = if (isNowCompleted) targetGoal.co2SavedKg else -targetGoal.co2SavedKg
                val waterDelta = if (isNowCompleted) targetGoal.waterSavedLiters else -targetGoal.waterSavedLiters
                val wasteDelta = if (targetGoal.category == GoalCategory.WASTE) (if (isNowCompleted) 0.3 else -0.3) else 0.0

                val newTotalPoints = (profile.totalPoints + pointDelta).coerceAtLeast(0)
                val newCo2 = (profile.totalCo2SavedKg + co2Delta).coerceAtLeast(0.0)
                val newWater = (profile.totalWaterSavedLiters + waterDelta).coerceAtLeast(0)
                val newWaste = (profile.totalWasteReducedKg + wasteDelta).coerceAtLeast(0.0)

                val (levelNum, levelName) = repository.calculateLevel(newTotalPoints)
                val currentXp = newTotalPoints % 100
                val xpToNext = 100

                profile = profile.copy(
                    levelNumber = levelNum,
                    levelName = levelName,
                    currentXp = currentXp,
                    xpToNextLevel = xpToNext,
                    totalPoints = newTotalPoints,
                    totalCo2SavedKg = newCo2,
                    totalWaterSavedLiters = newWater,
                    totalWasteReducedKg = newWaste
                )
            }

            val updatedBadges = repository.getInitialBadges(profile.totalPoints)
            unlockedBadge = updatedBadges.find { b ->
                val prev = currentState.badges.find { it.id == b.id }
                prev != null && !prev.isUnlocked && b.isUnlocked
            }

            repository.saveGoals(updatedGoals)
            repository.saveUserProfile(profile)

            currentState.copy(
                goals = updatedGoals,
                userProfile = profile,
                badges = updatedBadges,
                newlyUnlockedBadge = unlockedBadge ?: currentState.newlyUnlockedBadge
            )
        }
    }

    fun incrementGoalCount(goalId: String) {
        _uiState.update { currentState ->
            val targetGoal = currentState.goals.find { it.id == goalId } ?: return@update currentState
            val newCount = targetGoal.currentCount + 1
            val isCompleted = newCount >= targetGoal.targetCount

            val updatedGoals = currentState.goals.map { goal ->
                if (goal.id == goalId) {
                    goal.copy(currentCount = newCount, isCompletedToday = isCompleted)
                } else goal
            }

            repository.saveGoals(updatedGoals)

            if (isCompleted && !targetGoal.isCompletedToday) {
                // Award points on reaching target
                val profile = currentState.userProfile
                val newPoints = profile.totalPoints + targetGoal.points
                val newCo2 = profile.totalCo2SavedKg + targetGoal.co2SavedKg
                val newWater = profile.totalWaterSavedLiters + targetGoal.waterSavedLiters

                val (levelNum, levelName) = repository.calculateLevel(newPoints)

                val updatedProfile = profile.copy(
                    levelNumber = levelNum,
                    levelName = levelName,
                    totalPoints = newPoints,
                    totalCo2SavedKg = newCo2,
                    totalWaterSavedLiters = newWater,
                    currentXp = newPoints % 100
                )
                repository.saveUserProfile(updatedProfile)

                val updatedBadges = repository.getInitialBadges(updatedProfile.totalPoints)

                currentState.copy(
                    goals = updatedGoals,
                    userProfile = updatedProfile,
                    badges = updatedBadges
                )
            } else {
                currentState.copy(goals = updatedGoals)
            }
        }
    }

    fun addCustomGoal(title: String, description: String, category: GoalCategory, points: Int, co2Kg: Double) {
        _uiState.update { currentState ->
            val newGoal = EcoGoal(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                category = category,
                points = points,
                co2SavedKg = co2Kg,
                targetCount = 1,
                currentCount = 0,
                isCompletedToday = false,
                isCustom = true
            )
            val updated = currentState.goals + newGoal
            repository.saveGoals(updated)
            currentState.copy(goals = updated, showAddGoalDialog = false)
        }
    }

    fun logAction(title: String, category: GoalCategory, points: Int, co2Kg: Double, note: String) {
        _uiState.update { currentState ->
            val dateStr = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())
            val newEntry = EcoLogEntry(
                id = UUID.randomUUID().toString(),
                timestampText = dateStr,
                actionTitle = title,
                category = category,
                pointsEarned = points,
                co2SavedKg = co2Kg,
                note = note
            )
            val updatedLogs = listOf(newEntry) + currentState.logs
            repository.saveLogs(updatedLogs)

            val profile = currentState.userProfile
            val newPoints = profile.totalPoints + points
            val newCo2 = profile.totalCo2SavedKg + co2Kg
            val (levelNum, levelName) = repository.calculateLevel(newPoints)

            val updatedProfile = profile.copy(
                totalPoints = newPoints,
                totalCo2SavedKg = newCo2,
                levelNumber = levelNum,
                levelName = levelName,
                currentXp = newPoints % 100
            )
            repository.saveUserProfile(updatedProfile)

            val updatedBadges = repository.getInitialBadges(updatedProfile.totalPoints)

            currentState.copy(
                logs = updatedLogs,
                userProfile = updatedProfile,
                badges = updatedBadges,
                showLogActionDialog = false
            )
        }
    }

    fun nextTip() {
        _uiState.update { currentState ->
            if (currentState.tips.isEmpty()) currentState
            else currentState.copy(currentTipIndex = (currentState.currentTipIndex + 1) % currentState.tips.size)
        }
    }

    fun toggleTipBookmark(tipId: String) {
        _uiState.update { currentState ->
            val updated = currentState.tips.map { tip ->
                if (tip.id == tipId) tip.copy(isBookmarked = !tip.isBookmarked) else tip
            }
            repository.saveTips(updated)
            currentState.copy(tips = updated)
        }
    }

    fun openAddGoalDialog(show: Boolean) {
        _uiState.update { it.copy(showAddGoalDialog = show) }
    }

    fun openLogActionDialog(show: Boolean) {
        _uiState.update { it.copy(showLogActionDialog = show) }
    }

    fun dismissBadgeUnlockedDialog() {
        _uiState.update { it.copy(newlyUnlockedBadge = null) }
    }

    fun setSelectedBadgeDetail(badge: EcoBadge?) {
        _uiState.update { it.copy(selectedBadgeDetail = badge) }
    }

    fun resetDailyGoals() {
        _uiState.update { currentState ->
            val resetGoals = currentState.goals.map { it.copy(currentCount = 0, isCompletedToday = false) }
            repository.saveGoals(resetGoals)
            currentState.copy(goals = resetGoals)
        }
    }
}
