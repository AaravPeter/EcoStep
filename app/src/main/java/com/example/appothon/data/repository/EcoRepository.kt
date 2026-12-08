package com.example.appothon.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.appothon.data.models.EcoBadge
import com.example.appothon.data.models.EcoGoal
import com.example.appothon.data.models.EcoLogEntry
import com.example.appothon.data.models.EcoTip
import com.example.appothon.data.models.GoalCategory
import com.example.appothon.data.models.UserEcoProfile
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EcoRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("eco_step_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_PROFILE = "user_profile_json"
        private const val KEY_GOALS = "goals_json"
        private const val KEY_TIPS = "tips_json"
        private const val KEY_BADGES = "badges_json"
        private const val KEY_LOGS = "logs_json"
        private const val KEY_LAST_DATE = "last_date_str"
    }

    fun getInitialGoals(): List<EcoGoal> {
        val saved = prefs.getString(KEY_GOALS, null)
        if (!saved.isNullOrEmpty()) {
            val list = parseGoalsJson(saved)
            if (list.isNotEmpty()) return list
        }
        val defaultGoals = listOf(
            EcoGoal(
                id = "1",
                title = "Reusable Water Bottle",
                description = "Refill a reusable bottle instead of buying single-use plastic.",
                category = GoalCategory.WASTE,
                points = 15,
                co2SavedKg = 0.2,
                waterSavedLiters = 3,
                targetCount = 2,
                currentCount = 0
            ),
            EcoGoal(
                id = "2",
                title = "Unplug Phantom Devices",
                description = "Unplug idle electronics and chargers to eliminate standby power waste.",
                category = GoalCategory.ENERGY,
                points = 20,
                co2SavedKg = 0.5,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "3",
                title = "Walk / Cycle Short Trip",
                description = "Walk or bike for any trip under 3 kilometers instead of driving.",
                category = GoalCategory.TRANSIT,
                points = 30,
                co2SavedKg = 1.2,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "4",
                title = "100% Plant-Based Meal",
                description = "Enjoy a delicious vegetarian or vegan meal today.",
                category = GoalCategory.FOOD,
                points = 25,
                co2SavedKg = 1.5,
                waterSavedLiters = 500,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "5",
                title = "Short Shower (<5 Mins)",
                description = "Keep your shower under 5 minutes to conserve water & heating energy.",
                category = GoalCategory.WATER,
                points = 20,
                co2SavedKg = 0.4,
                waterSavedLiters = 40,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "6",
                title = "Cloth Shopping Bag",
                description = "Bring reusable tote bags for grocery shopping.",
                category = GoalCategory.WASTE,
                points = 15,
                co2SavedKg = 0.1,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "7",
                title = "Switch Off Extra Lights",
                description = "Ensure all unused room lights are turned off.",
                category = GoalCategory.ENERGY,
                points = 15,
                co2SavedKg = 0.3,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "8",
                title = "Public Transit / Carpool",
                description = "Use bus, train, or ride-share for commute.",
                category = GoalCategory.TRANSIT,
                points = 35,
                co2SavedKg = 2.0,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "9",
                title = "Compost Organic Waste",
                description = "Separate food scraps for composting or green waste bin.",
                category = GoalCategory.WASTE,
                points = 25,
                co2SavedKg = 0.4,
                targetCount = 1,
                currentCount = 0
            ),
            EcoGoal(
                id = "10",
                title = "Turn Off Tap While Brushing",
                description = "Save up to 12 liters of water every time you brush.",
                category = GoalCategory.WATER,
                points = 10,
                co2SavedKg = 0.05,
                waterSavedLiters = 12,
                targetCount = 2,
                currentCount = 0
            )
        )
        saveGoals(defaultGoals)
        return defaultGoals
    }

    fun saveGoals(goals: List<EcoGoal>) {
        val array = JSONArray()
        for (g in goals) {
            val obj = JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("description", g.description)
                put("category", g.category.name)
                put("points", g.points)
                put("co2SavedKg", g.co2SavedKg)
                put("waterSavedLiters", g.waterSavedLiters)
                put("targetCount", g.targetCount)
                put("currentCount", g.currentCount)
                put("isCompletedToday", g.isCompletedToday)
                put("isCustom", g.isCustom)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_GOALS, array.toString()).apply()
    }

    private fun parseGoalsJson(jsonStr: String): List<EcoGoal> {
        val list = mutableListOf<EcoGoal>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val catStr = obj.optString("category", GoalCategory.WASTE.name)
                val category = try {
                    GoalCategory.valueOf(catStr)
                } catch (e: Exception) {
                    GoalCategory.WASTE
                }
                list.add(
                    EcoGoal(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.optString("description", ""),
                        category = category,
                        points = obj.getInt("points"),
                        co2SavedKg = obj.getDouble("co2SavedKg"),
                        waterSavedLiters = obj.optInt("waterSavedLiters", 0),
                        targetCount = obj.optInt("targetCount", 1),
                        currentCount = obj.optInt("currentCount", 0),
                        isCompletedToday = obj.optBoolean("isCompletedToday", false),
                        isCustom = obj.optBoolean("isCustom", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun getInitialTips(): List<EcoTip> {
        val saved = prefs.getString(KEY_TIPS, null)
        if (!saved.isNullOrEmpty()) {
            val list = parseTipsJson(saved)
            if (list.isNotEmpty()) return list
        }
        val defaultTips = listOf(
            EcoTip(
                id = "t1",
                title = "Did you know?",
                description = "Producing 1 plastic water bottle consumes up to 3 liters of water and emits roughly 82g of CO₂.",
                category = GoalCategory.WASTE,
                impactFact = "Using a reusable bottle saves over 150 plastic bottles per year!"
            ),
            EcoTip(
                id = "t2",
                title = "Phantom Energy Load",
                description = "Unplugging electronics when fully charged can reduce your household electric bill by up to 10%.",
                category = GoalCategory.ENERGY,
                impactFact = "Saves ~100 kg of CO₂ per household annually."
            ),
            EcoTip(
                id = "t3",
                title = "Plant Power Factor",
                description = "Replacing just one meat meal per week with plant-based foods saves equivalent emissions of driving 500 miles.",
                category = GoalCategory.FOOD,
                impactFact = "Reduces individual carbon footprint by ~300 kg CO₂/year."
            ),
            EcoTip(
                id = "t4",
                title = "Active Transit Boost",
                description = "Biking to work twice a week cuts annual vehicle carbon emissions by over 400 kg.",
                category = GoalCategory.TRANSIT,
                impactFact = "Also improves cardiovascular health and saves fuel costs!"
            ),
            EcoTip(
                id = "t5",
                title = "Every Drop Counts",
                description = "Fixing a leaky faucet dripping once per second saves over 3,000 gallons (11,000 liters) of water per year.",
                category = GoalCategory.WATER,
                impactFact = "Conserves precious fresh water resources."
            ),
            EcoTip(
                id = "t6",
                title = "Composting Miracle",
                description = "Composting food waste prevents methane production in landfills, turning waste into rich soil nutrient.",
                category = GoalCategory.WASTE,
                impactFact = "Diverts 30% of household trash from landfills."
            )
        )
        saveTips(defaultTips)
        return defaultTips
    }

    fun saveTips(tips: List<EcoTip>) {
        val array = JSONArray()
        for (t in tips) {
            val obj = JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("description", t.description)
                put("category", t.category.name)
                put("impactFact", t.impactFact)
                put("isBookmarked", t.isBookmarked)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TIPS, array.toString()).apply()
    }

    private fun parseTipsJson(jsonStr: String): List<EcoTip> {
        val list = mutableListOf<EcoTip>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val catStr = obj.optString("category", GoalCategory.WASTE.name)
                val category = try {
                    GoalCategory.valueOf(catStr)
                } catch (e: Exception) {
                    GoalCategory.WASTE
                }
                list.add(
                    EcoTip(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        category = category,
                        impactFact = obj.getString("impactFact"),
                        isBookmarked = obj.optBoolean("isBookmarked", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun getInitialBadges(totalPoints: Int): List<EcoBadge> {
        val saved = prefs.getString(KEY_BADGES, null)
        val defaultBadges = listOf(
            EcoBadge(
                id = "b1",
                title = "Seedling Starter",
                description = "Earn your first 50 Eco Points by taking sustainable actions.",
                iconEmoji = "🌱",
                requiredPoints = 50
            ),
            EcoBadge(
                id = "b2",
                title = "Eco Warrior",
                description = "Reach 150 Eco Points and establish green habits.",
                iconEmoji = "🛡️",
                requiredPoints = 150
            ),
            EcoBadge(
                id = "b3",
                title = "Zero Waste Pioneer",
                description = "Accumulate 300 Eco Points in waste reduction & recycling.",
                iconEmoji = "♻️",
                requiredPoints = 300
            ),
            EcoBadge(
                id = "b4",
                title = "Clean Energy Champion",
                description = "Reach 500 Eco Points saving power and energy.",
                iconEmoji = "⚡",
                requiredPoints = 500
            ),
            EcoBadge(
                id = "b5",
                title = "Planet Guardian",
                description = "Achieve 800 Eco Points and become a sustainable role model.",
                iconEmoji = "🌍",
                requiredPoints = 800
            ),
            EcoBadge(
                id = "b6",
                title = "Climate Hero",
                description = "Surpass 1200 Eco Points for legendary environmental impact!",
                iconEmoji = "👑",
                requiredPoints = 1200
            )
        )

        val existing = if (!saved.isNullOrEmpty()) parseBadgesJson(saved) else defaultBadges
        val updated = existing.map { badge ->
            if (!badge.isUnlocked && totalPoints >= badge.requiredPoints) {
                val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
                badge.copy(isUnlocked = true, unlockedDateText = dateStr)
            } else badge
        }
        saveBadges(updated)
        return updated
    }

    fun saveBadges(badges: List<EcoBadge>) {
        val array = JSONArray()
        for (b in badges) {
            val obj = JSONObject().apply {
                put("id", b.id)
                put("title", b.title)
                put("description", b.description)
                put("iconEmoji", b.iconEmoji)
                put("requiredPoints", b.requiredPoints)
                put("isUnlocked", b.isUnlocked)
                put("unlockedDateText", b.unlockedDateText ?: "")
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_BADGES, array.toString()).apply()
    }

    private fun parseBadgesJson(jsonStr: String): List<EcoBadge> {
        val list = mutableListOf<EcoBadge>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    EcoBadge(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        iconEmoji = obj.getString("iconEmoji"),
                        requiredPoints = obj.getInt("requiredPoints"),
                        isUnlocked = obj.optBoolean("isUnlocked", false),
                        unlockedDateText = obj.optString("unlockedDateText", "").takeIf { it.isNotEmpty() }
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun getUserProfile(): UserEcoProfile {
        val saved = prefs.getString(KEY_USER_PROFILE, null)
        if (!saved.isNullOrEmpty()) {
            try {
                val obj = JSONObject(saved)
                return UserEcoProfile(
                    levelName = obj.optString("levelName", "Eco Beginner"),
                    levelNumber = obj.optInt("levelNumber", 1),
                    currentXp = obj.optInt("currentXp", 0),
                    xpToNextLevel = obj.optInt("xpToNextLevel", 100),
                    streakDays = obj.optInt("streakDays", 1),
                    totalPoints = obj.optInt("totalPoints", 0),
                    totalCo2SavedKg = obj.optDouble("totalCo2SavedKg", 0.0),
                    totalWaterSavedLiters = obj.optInt("totalWaterSavedLiters", 0),
                    totalWasteReducedKg = obj.optDouble("totalWasteReducedKg", 0.0)
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return UserEcoProfile()
    }

    fun saveUserProfile(profile: UserEcoProfile) {
        val obj = JSONObject().apply {
            put("levelName", profile.levelName)
            put("levelNumber", profile.levelNumber)
            put("currentXp", profile.currentXp)
            put("xpToNextLevel", profile.xpToNextLevel)
            put("streakDays", profile.streakDays)
            put("totalPoints", profile.totalPoints)
            put("totalCo2SavedKg", profile.totalCo2SavedKg)
            put("totalWaterSavedLiters", profile.totalWaterSavedLiters)
            put("totalWasteReducedKg", profile.totalWasteReducedKg)
        }
        prefs.edit().putString(KEY_USER_PROFILE, obj.toString()).apply()
    }

    fun getLogs(): List<EcoLogEntry> {
        val saved = prefs.getString(KEY_LOGS, null)
        if (!saved.isNullOrEmpty()) {
            return parseLogsJson(saved)
        }
        val defaultLogs = listOf(
            EcoLogEntry(
                id = "l1",
                timestampText = "Today, 08:30 AM",
                actionTitle = "Used Reusable Bottle",
                category = GoalCategory.WASTE,
                pointsEarned = 15,
                co2SavedKg = 0.2,
                note = "Refilled at home before heading out."
            ),
            EcoLogEntry(
                id = "l2",
                timestampText = "Yesterday, 06:15 PM",
                actionTitle = "Biked to Grocery Store",
                category = GoalCategory.TRANSIT,
                pointsEarned = 30,
                co2SavedKg = 1.2,
                note = "Saved gas and got a nice workout!"
            )
        )
        saveLogs(defaultLogs)
        return defaultLogs
    }

    fun saveLogs(logs: List<EcoLogEntry>) {
        val array = JSONArray()
        for (l in logs) {
            val obj = JSONObject().apply {
                put("id", l.id)
                put("timestampText", l.timestampText)
                put("actionTitle", l.actionTitle)
                put("category", l.category.name)
                put("pointsEarned", l.pointsEarned)
                put("co2SavedKg", l.co2SavedKg)
                put("note", l.note)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_LOGS, array.toString()).apply()
    }

    private fun parseLogsJson(jsonStr: String): List<EcoLogEntry> {
        val list = mutableListOf<EcoLogEntry>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val catStr = obj.optString("category", GoalCategory.WASTE.name)
                val category = try {
                    GoalCategory.valueOf(catStr)
                } catch (e: Exception) {
                    GoalCategory.WASTE
                }
                list.add(
                    EcoLogEntry(
                        id = obj.getString("id"),
                        timestampText = obj.getString("timestampText"),
                        actionTitle = obj.getString("actionTitle"),
                        category = category,
                        pointsEarned = obj.getInt("pointsEarned"),
                        co2SavedKg = obj.getDouble("co2SavedKg"),
                        note = obj.optString("note", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun calculateLevel(points: Int): Pair<Int, String> {
        return when {
            points < 100 -> Pair(1, "Eco Beginner")
            points < 250 -> Pair(2, "Green Advocate")
            points < 500 -> Pair(3, "Eco Warrior")
            points < 800 -> Pair(4, "Sustainability Master")
            points < 1200 -> Pair(5, "Earth Ambassador")
            else -> Pair(6, "Planet Legend")
        }
    }
}
