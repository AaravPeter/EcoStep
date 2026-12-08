package com.example.appothon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appothon.data.models.GoalCategory
import com.example.appothon.data.models.UserEcoProfile
import com.example.appothon.ui.theme.DeepForestGreen
import com.example.appothon.ui.theme.FreshLeafGreen
import com.example.appothon.ui.theme.SunlightGold

@Composable
fun StatsScreen(
    userProfile: UserEcoProfile,
    modifier: Modifier = Modifier
) {
    val treesEquiv = String.format("%.1f", (userProfile.totalCo2SavedKg / 20.0).coerceAtLeast(0.0))
    val bottlesEquiv = (userProfile.totalCo2SavedKg / 0.15).toInt().coerceAtLeast(0)
    val kmEquiv = (userProfile.totalCo2SavedKg * 2.5).toInt().coerceAtLeast(0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Impact Summary Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepForestGreen)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "🌍 Your Lifetime Eco Impact",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Every sustainable choice reduces global carbon footprint.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ImpactMetric(
                            icon = "✨",
                            label = "Total Points",
                            value = "${userProfile.totalPoints}"
                        )
                        ImpactMetric(
                            icon = "🌿",
                            label = "CO₂ Saved",
                            value = String.format("%.1f kg", userProfile.totalCo2SavedKg)
                        )
                        ImpactMetric(
                            icon = "💧",
                            label = "Water Saved",
                            value = "${userProfile.totalWaterSavedLiters} L"
                        )
                    }
                }
            }
        }

        // Real-world Equivalents
        item {
            Text(
                text = "Environmental Equivalents",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EquivalentCard(
                    icon = "🌲",
                    title = "$treesEquiv Trees Planted",
                    subtitle = "Equivalent CO₂ absorbed by mature trees per year",
                    bgColor = FreshLeafGreen.copy(alpha = 0.15f)
                )

                EquivalentCard(
                    icon = "🍾",
                    title = "$bottlesEquiv Plastic Bottles Avoided",
                    subtitle = "Single-use plastic manufacturing & landfill waste prevented",
                    bgColor = SunlightGold.copy(alpha = 0.2f)
                )

                EquivalentCard(
                    icon = "🚗",
                    title = "$kmEquiv km Driving Saved",
                    subtitle = "Gasoline emissions offset through green mobility & choices",
                    bgColor = Color(0xFF00ACC1).copy(alpha = 0.15f)
                )
            }
        }

        // Category Impact Distribution
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Impact Breakdown by Category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    GoalCategory.entries.filter { it != GoalCategory.ALL }.forEach { category ->
                        CategoryProgressItem(category = category)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactMetric(
    icon: String,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = icon, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun EquivalentCard(
    icon: String,
    title: String,
    subtitle: String,
    bgColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun CategoryProgressItem(category: GoalCategory) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${category.iconEmoji} ${category.displayName}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Active Habit",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { 0.7f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(category.hexColor),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
