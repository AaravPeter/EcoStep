package com.example.appothon.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appothon.data.models.EcoGoal
import com.example.appothon.data.models.GoalCategory
import com.example.appothon.ui.components.CategoryFilterRow
import com.example.appothon.ui.components.EcoGoalCard
import com.example.appothon.ui.components.EcoScoreCard
import com.example.appothon.ui.theme.DeepForestGreen

@Composable
fun HomeScreen(
    completionPercentage: Float,
    completedCount: Int,
    totalCount: Int,
    pointsToday: Int,
    co2TodayKg: Double,
    streakDays: Int,
    goals: List<EcoGoal>,
    selectedCategory: GoalCategory,
    onCategorySelected: (GoalCategory) -> Unit,
    onToggleGoalCompleted: (String) -> Unit,
    onIncrementGoalCount: (String) -> Unit,
    onAddGoalClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Score Progress Banner
        item {
            EcoScoreCard(
                completionPercentage = completionPercentage,
                completedCount = completedCount,
                totalCount = totalCount,
                pointsToday = pointsToday,
                co2TodayKg = co2TodayKg,
                streakDays = streakDays,
                onResetClick = onResetClick
            )
        }

        // Category Filters
        item {
            Column {
                Text(
                    text = "Explore Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
                CategoryFilterRow(
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        // Section Title & Add Goal Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Goals (${goals.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Button(
                    onClick = onAddGoalClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Goal")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Custom Goal", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Goal Cards List
        if (goals.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🌱", style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No goals found in this category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            items(
                items = goals,
                key = { it.id }
            ) { goal ->
                EcoGoalCard(
                    goal = goal,
                    onToggleCompleted = { onToggleGoalCompleted(goal.id) },
                    onIncrementCount = { onIncrementGoalCount(goal.id) }
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    com.example.appothon.ui.theme.EcoTheme {
        HomeScreen(
            completionPercentage = 0.65f,
            completedCount = 4,
            totalCount = 6,
            pointsToday = 85,
            co2TodayKg = 2.4,
            streakDays = 5,
            goals = listOf(
                EcoGoal("1", "Reusable Bottle", "Refill reusable water bottle", GoalCategory.WASTE, 15, 0.2, 0, 1, 1, true),
                EcoGoal("2", "Unplug Devices", "Unplug idle electronics", GoalCategory.ENERGY, 20, 0.5, 0, 1, 0, false)
            ),
            selectedCategory = GoalCategory.ALL,
            onCategorySelected = {},
            onToggleGoalCompleted = {},
            onIncrementGoalCount = {},
            onAddGoalClick = {},
            onResetClick = {}
        )
    }
}
