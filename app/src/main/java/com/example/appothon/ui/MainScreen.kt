package com.example.appothon.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appothon.ui.components.AddGoalDialog
import com.example.appothon.ui.components.BadgeUnlockedDialog
import com.example.appothon.ui.components.LogActionDialog
import com.example.appothon.ui.screens.BadgesScreen
import com.example.appothon.ui.screens.HomeScreen
import com.example.appothon.ui.screens.StatsScreen
import com.example.appothon.ui.screens.TipsJournalScreen
import com.example.appothon.ui.theme.DeepForestGreen
import com.example.appothon.ui.theme.FreshLeafGreen
import com.example.appothon.ui.theme.SunlightGold
import com.example.appothon.ui.viewmodel.EcoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: EcoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🌱", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "EcoStep",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    // Level Badge
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(
                                color = DeepForestGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Lvl ${uiState.userProfile.levelNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DeepForestGreen
                        )
                    }

                    // Streak Pill
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                color = SunlightGold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${uiState.userProfile.streakDays}d",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    icon = { Icon(Icons.Default.TaskAlt, contentDescription = "Goals") },
                    label = { Text("Goals") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepForestGreen,
                        selectedTextColor = DeepForestGreen,
                        indicatorColor = FreshLeafGreen.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    icon = { Icon(Icons.Default.PieChart, contentDescription = "Impact") },
                    label = { Text("Impact") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepForestGreen,
                        selectedTextColor = DeepForestGreen,
                        indicatorColor = FreshLeafGreen.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Badges") },
                    label = { Text("Badges") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepForestGreen,
                        selectedTextColor = DeepForestGreen,
                        indicatorColor = FreshLeafGreen.copy(alpha = 0.2f)
                    )
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == 3,
                    onClick = { viewModel.setSelectedTab(3) },
                    icon = { Icon(Icons.Default.Lightbulb, contentDescription = "Tips & Journal") },
                    label = { Text("Journal") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepForestGreen,
                        selectedTextColor = DeepForestGreen,
                        indicatorColor = FreshLeafGreen.copy(alpha = 0.2f)
                    )
                )
            }
        },
        floatingActionButton = {
            if (uiState.selectedTab == 0 || uiState.selectedTab == 3) {
                FloatingActionButton(
                    onClick = {
                        if (uiState.selectedTab == 0) viewModel.openAddGoalDialog(true)
                        else viewModel.openLogActionDialog(true)
                    },
                    containerColor = DeepForestGreen,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Quick Action")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (uiState.selectedTab) {
                0 -> HomeScreen(
                    completionPercentage = uiState.todayCompletionPercentage,
                    completedCount = uiState.completedGoalsCountToday,
                    totalCount = uiState.totalGoalsCountToday,
                    pointsToday = uiState.pointsEarnedToday,
                    co2TodayKg = uiState.co2SavedTodayKg,
                    streakDays = uiState.userProfile.streakDays,
                    goals = uiState.filteredGoals,
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { viewModel.setSelectedCategory(it) },
                    onToggleGoalCompleted = { viewModel.toggleGoalCompleted(it) },
                    onIncrementGoalCount = { viewModel.incrementGoalCount(it) },
                    onAddGoalClick = { viewModel.openAddGoalDialog(true) },
                    onResetClick = { viewModel.resetDailyGoals() }
                )
                1 -> StatsScreen(userProfile = uiState.userProfile)
                2 -> BadgesScreen(
                    userProfile = uiState.userProfile,
                    badges = uiState.badges,
                    onBadgeClick = { viewModel.setSelectedBadgeDetail(it) }
                )
                3 -> TipsJournalScreen(
                    currentTip = uiState.currentTip,
                    logs = uiState.logs,
                    onNextTip = { viewModel.nextTip() },
                    onToggleBookmark = { viewModel.toggleTipBookmark(it) },
                    onLogActionClick = { viewModel.openLogActionDialog(true) }
                )
            }
        }

        // Dialogs
        if (uiState.showAddGoalDialog) {
            AddGoalDialog(
                onDismiss = { viewModel.openAddGoalDialog(false) },
                onAddGoal = { title, desc, cat, pts, co2 ->
                    viewModel.addCustomGoal(title, desc, cat, pts, co2)
                }
            )
        }

        if (uiState.showLogActionDialog) {
            LogActionDialog(
                onDismiss = { viewModel.openLogActionDialog(false) },
                onLogAction = { title, cat, pts, co2, note ->
                    viewModel.logAction(title, cat, pts, co2, note)
                }
            )
        }

        val badgeToDisplay = uiState.newlyUnlockedBadge ?: uiState.selectedBadgeDetail
        if (badgeToDisplay != null) {
            BadgeUnlockedDialog(
                badge = badgeToDisplay,
                onDismiss = {
                    viewModel.dismissBadgeUnlockedDialog()
                    viewModel.setSelectedBadgeDetail(null)
                }
            )
        }
    }
}
