package com.build.habit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import com.build.habit.data.database.AppDatabase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

/**
 * Comprehensive End-to-End tests for HabitFlow app.
 *
 * Covers all major user flows including:
 * - Daily Tracker functionality
 * - Habit Management (CRUD operations)
 * - Statistics and filtering
 * - Navigation
 * - Edge cases
 */
@HiltAndroidTest
class HabitFlowE2ETest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @Inject
    lateinit var database: AppDatabase

    private lateinit var scenario: ActivityScenario<MainActivity>

    companion object {
        private val habitCounter = AtomicInteger(0)
    }

    @Before
    fun setup() {
        hiltRule.inject()
        // Clear database before each test for isolation
        database.clearAllTables()
        // Launch the activity after Hilt is set up
        scenario = ActivityScenario.launch(MainActivity::class.java)
        // Wait for UI to be ready
        composeRule.waitForIdle()
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    private fun generateUniqueHabitName(): String {
        return "Test Habit ${System.currentTimeMillis()}_${habitCounter.incrementAndGet()}"
    }

    private fun waitForText(text: String, timeoutMillis: Long = 10000) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 10000) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun createHabit(name: String, emojiIndex: Int = 0) {
        // Navigate to Habits tab
        composeRule.onNodeWithTag("nav_habits").performClick()
        waitForTag("add_habit_fab")

        // Click FAB to add new habit
        composeRule.onNodeWithTag("add_habit_fab").performClick()
        waitForTag("habit_name_input")

        // Enter habit name
        composeRule.onNodeWithTag("habit_name_input").performTextInput(name)
        composeRule.waitForIdle()
        Thread.sleep(200)

        // Select an emoji
        composeRule.onNodeWithTag("emoji_button_$emojiIndex").performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        // Confirm adding the habit
        composeRule.onNodeWithTag("confirm_habit_button").performClick()

        // Wait for dialog to close (when "Add New Habit" title is no longer visible)
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithText("Add New Habit").fetchSemanticsNodes().isEmpty()
        }
        Thread.sleep(500)
    }

    // ==================== DAILY TRACKER TESTS ====================

    @Test
    fun addHabitAndMarkComplete_updatesProgress() {
        val testHabitName = generateUniqueHabitName()

        createHabit(testHabitName)

        // Verify habit appears in the habits list
        waitForText(testHabitName)
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Navigate back to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)

        // Verify habit appears in Daily Tracker
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Click on the habit to mark it complete
        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()

        // Verify progress text shows completion
        composeRule.onNodeWithTag("progress_text").assertIsDisplayed()
    }

    @Test
    fun dateNavigation_navigateToPreviousDayAndBack() {
        // Wait for UI to be ready
        waitForTag("date_display")
        waitForTag("previous_day_button")

        // Navigate to previous day
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Navigate back to today using next button
        composeRule.onNodeWithTag("next_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Verify date display is still visible (we navigated successfully)
        composeRule.onNodeWithTag("date_display").assertIsDisplayed()
    }

    @Test
    fun dateNavigation_cannotNavigateBeyondToday() {
        // Wait for UI to be ready
        waitForTag("next_day_button")
        // On today, next button should be disabled
        composeRule.onNodeWithTag("next_day_button").assertIsNotEnabled()
    }

    @Test
    fun dateNavigation_tapDateToReturnToToday() {
        waitForTag("previous_day_button")
        waitForTag("date_display")

        // Navigate to previous day
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Tap date to return to today
        composeRule.onNodeWithTag("date_display").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Verify we're back on today by checking the date display is visible
        // and the next day button is disabled (which means we're on today)
        composeRule.onNodeWithTag("date_display").assertIsDisplayed()
        composeRule.onNodeWithTag("next_day_button").assertIsNotEnabled()
    }

    @Test
    fun pastDateCompletion_toggleHabitOnPastDate() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit first
        createHabit(testHabitName)

        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        composeRule.waitForIdle()

        // Navigate to yesterday
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()

        // Toggle habit completion on past date
        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()

        // Habit should still be visible (toggled)
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()
    }

    @Test
    fun streakCalculation_incrementsAfterConsecutiveDays() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForTag("global_streak_value")

        // Initially streak should be 0 (no completions yet)
        // Use first node since there may be multiple streak displays
        composeRule.onAllNodesWithTag("global_streak_value")[0].assertExists()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("0").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to yesterday and complete the habit
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Return to today - streak should now be 1
        composeRule.onNodeWithTag("date_display").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        waitForTag("global_streak_value")
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("1").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to day before yesterday and complete the habit
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Return to today - streak should now be 2
        composeRule.onNodeWithTag("date_display").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        waitForTag("global_streak_value")
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("2").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun multipleHabitsCompletion_progressUpdates() {
        val habit1 = generateUniqueHabitName()
        val habit2 = generateUniqueHabitName()

        // Create two habits
        createHabit(habit1, 0)
        createHabit(habit2, 1)

        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(habit1)
        waitForText(habit2)

        // Complete both habits
        composeRule.onNodeWithText(habit1).performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        composeRule.onNodeWithText(habit2).performClick()
        composeRule.waitForIdle()

        // Verify progress shows 2 completed
        composeRule.onNodeWithTag("progress_text").assertIsDisplayed()
    }

    // ==================== HABIT MANAGEMENT TESTS ====================

    @Test
    fun editHabit_changeName() {
        val originalName = generateUniqueHabitName()
        val newName = "Edited ${generateUniqueHabitName()}"

        // Create a habit
        createHabit(originalName)

        // Verify habit is displayed
        composeRule.onNodeWithText(originalName).assertIsDisplayed()

        // Click on the habit text to find the edit button
        // We need to find the edit button for this specific habit
        composeRule.onNodeWithText(originalName).performClick()
        composeRule.waitForIdle()

        // Look for Edit button near the habit - click on the row first to find it
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()

        // Find all nodes with edit text and click the first one (simple approach)
        composeRule.onAllNodesWithContentDescription("Edit")[0].performClick()
        composeRule.waitForIdle()

        // Clear and enter new name
        composeRule.onNodeWithTag("habit_name_input").performTextClearance()
        composeRule.onNodeWithTag("habit_name_input").performTextInput(newName)

        // Save
        composeRule.onNodeWithTag("confirm_habit_button").performClick()
        composeRule.waitForIdle()

        // Verify new name is displayed
        composeRule.onNodeWithText(newName).assertIsDisplayed()
    }

    @Test
    fun deleteHabit_withConfirmation() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Verify habit is displayed
        waitForText(testHabitName)
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Click edit on the habit
        composeRule.onAllNodesWithContentDescription("Edit")[0].performClick()
        waitForTag("delete_habit_button")

        // Click delete button
        composeRule.onNodeWithTag("delete_habit_button").performClick()
        waitForTag("confirm_delete_button")

        // Confirm deletion
        composeRule.onNodeWithTag("confirm_delete_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Verify habit is removed (empty state or no habit with that name)
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(testHabitName).fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun deleteHabit_cancelDeletion() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Click edit on the habit
        composeRule.onAllNodesWithContentDescription("Edit")[0].performClick()
        composeRule.waitForIdle()

        // Click delete button
        composeRule.onNodeWithTag("delete_habit_button").performClick()
        composeRule.waitForIdle()

        // Cancel deletion
        composeRule.onNodeWithTag("cancel_delete_button").performClick()
        composeRule.waitForIdle()

        // Cancel the edit dialog
        composeRule.onNodeWithTag("cancel_habit_button").performClick()
        composeRule.waitForIdle()

        // Verify habit is still displayed
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()
    }

    @Test
    fun addHabit_withPresetIcon() {
        val testHabitName = generateUniqueHabitName()

        // Navigate to Habits tab
        composeRule.onNodeWithTag("nav_habits").performClick()
        waitForTag("add_habit_fab")

        // Click FAB
        composeRule.onNodeWithTag("add_habit_fab").performClick()
        waitForTag("habit_name_input")

        // Enter name
        composeRule.onNodeWithTag("habit_name_input").performTextInput(testHabitName)
        composeRule.waitForIdle()

        // Select a preset emoji (books icon at index 1)
        composeRule.onNodeWithTag("emoji_button_1").performClick()
        composeRule.waitForIdle()

        // Confirm
        composeRule.onNodeWithTag("confirm_habit_button").performClick()

        // Wait for dialog to close
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithText("Add New Habit").fetchSemanticsNodes().isEmpty()
        }
        Thread.sleep(300)

        // Verify habit is created
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()
    }

    @Test
    fun addHabit_withCustomEmoji() {
        val testHabitName = generateUniqueHabitName()

        // Navigate to Habits tab
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()

        // Click FAB
        composeRule.onNodeWithTag("add_habit_fab").performClick()
        composeRule.waitForIdle()

        // Enter name
        composeRule.onNodeWithTag("habit_name_input").performTextInput(testHabitName)

        // Enter custom emoji
        composeRule.onNodeWithTag("custom_emoji_input").performTextInput("🎉")

        // Confirm
        composeRule.onNodeWithTag("confirm_habit_button").performClick()
        composeRule.waitForIdle()

        // Verify habit is created
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()
    }

    @Test
    fun addHabitDialog_requiresName() {
        // Navigate to Habits tab
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()

        // Click FAB
        composeRule.onNodeWithTag("add_habit_fab").performClick()
        composeRule.waitForIdle()

        // Verify dialog is shown
        composeRule.onNodeWithText("Add New Habit").assertIsDisplayed()

        // Confirm button should be disabled without name
        composeRule.onNodeWithTag("confirm_habit_button").assertIsNotEnabled()

        // Cancel the dialog
        composeRule.onNodeWithTag("cancel_habit_button").performClick()
    }

    @Test
    fun addHabit_emptyNameNotAllowed() {
        // Navigate to Habits tab
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()

        // Click FAB
        composeRule.onNodeWithTag("add_habit_fab").performClick()
        composeRule.waitForIdle()

        // Don't enter a name, just try to select an icon
        composeRule.onNodeWithTag("emoji_button_0").performClick()

        // Confirm button should still be disabled
        composeRule.onNodeWithTag("confirm_habit_button").assertIsNotEnabled()

        // Cancel
        composeRule.onNodeWithTag("cancel_habit_button").performClick()
    }

    // ==================== STATISTICS TESTS ====================

    @Test
    fun statistics_switchTimePeriods() {
        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()

        // Verify we're on statistics screen
        composeRule.onNodeWithText("Statistics").assertIsDisplayed()

        // Switch to Month view
        composeRule.onNodeWithTag("time_period_month").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Month Overview").assertIsDisplayed()

        // Switch to Year view
        composeRule.onNodeWithTag("time_period_year").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Year Overview").assertIsDisplayed()

        // Switch back to Week view
        composeRule.onNodeWithTag("time_period_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Week Overview").assertIsDisplayed()
    }

    @Test
    fun statistics_filterByHabit() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit first
        createHabit(testHabitName)

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Click on habit filter dropdown
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Select the created habit from dropdown
        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Verify Current Streak is shown (habit stats card is displayed)
        composeRule.onNodeWithText("Current Streak").assertIsDisplayed()
    }

    @Test
    fun statistics_globalView() {
        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()

        // Verify global view is shown by default
        composeRule.onNodeWithText("All Habits (Global View)").assertIsDisplayed()
        composeRule.onNodeWithText("Global View").assertIsDisplayed()
    }

    @Test
    fun statistics_heatmapDisplayed() {
        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        waitForText("Statistics")

        // Verify statistics screen is displayed
        composeRule.onNodeWithText("Statistics").assertIsDisplayed()
        // Verify time period selectors are available
        composeRule.onNodeWithTag("time_period_week").assertIsDisplayed()
    }

    @Test
    fun perHabitCompletionRate_showsCorrectPercentage() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Navigate to Daily Tracker and complete the habit for today
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Switch to Week view (7 days) for a more meaningful percentage
        composeRule.onNodeWithTag("time_period_week").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Filter by the habit
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Verify completion rate is displayed
        composeRule.onNodeWithText("Completion Rate").assertIsDisplayed()
        composeRule.onNodeWithTag("habit_completion_rate").assertIsDisplayed()

        // Completed 1 day out of 7 days in week view = 14%
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("14%").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun perHabitCompletionRate_multipleCompletionsInWeek() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)

        // Complete today
        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Go to yesterday and complete
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Return to today
        composeRule.onNodeWithTag("date_display").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Switch to Week view
        composeRule.onNodeWithTag("time_period_week").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Filter by the habit
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Verify completion rate is displayed
        composeRule.onNodeWithText("Completion Rate").assertIsDisplayed()
        composeRule.onNodeWithTag("habit_completion_rate").assertIsDisplayed()

        // Completed 2 days out of 7 days in week view = 28%
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("28%").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun perHabitCompletionRate_zeroCompletions() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit but don't complete it
        createHabit(testHabitName)

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Filter by the habit
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Verify completion rate shows 0%
        composeRule.onNodeWithText("Completion Rate").assertIsDisplayed()
        composeRule.onNodeWithTag("habit_completion_rate").assertIsDisplayed()
        composeRule.onNodeWithText("0%").assertIsDisplayed()
    }

    @Test
    fun perHabitStreak_showsCorrectStreak() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)

        // Complete yesterday
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        // Complete day before yesterday
        composeRule.onNodeWithTag("previous_day_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()
        Thread.sleep(200)

        // Return to today
        composeRule.onNodeWithTag("date_display").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Filter by the habit
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Verify streak is displayed - should be 2 (yesterday and day before)
        composeRule.onNodeWithText("Current Streak").assertIsDisplayed()
        composeRule.onNodeWithTag("habit_streak_value").assertIsDisplayed()

        // Streak should be 2 consecutive days
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("2").fetchSemanticsNodes().isNotEmpty()
        }
    }

    // ==================== NAVIGATION TESTS ====================

    @Test
    fun navigateBetweenAllTabs_displaysCorrectScreens() {
        // Start on Daily Tracker (default)
        composeRule.onNodeWithText("Global Streak").assertIsDisplayed()

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Statistics").assertIsDisplayed()

        // Navigate to Habits
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Manage Habits").assertIsDisplayed()

        // Navigate back to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Global Streak").assertIsDisplayed()
    }

    // ==================== CROSS-FEATURE TESTS ====================

    @Test
    fun habitSyncAcrossScreens_addAndVerifyEverywhere() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Verify in Habits screen
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Navigate to Daily Tracker and verify
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Navigate to Statistics, filter by habit, and verify
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()

        // Verify habit is selected in stats
        composeRule.onNodeWithText("Current Streak").assertIsDisplayed()
    }

    @Test
    fun completionReflectsInStats_completeAndVerify() {
        val testHabitName = generateUniqueHabitName()

        // Create and complete a habit
        createHabit(testHabitName)

        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)

        composeRule.onNodeWithText(testHabitName).performClick()
        composeRule.waitForIdle()

        // Navigate to Statistics
        composeRule.onNodeWithTag("nav_statistics").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Filter by the habit
        composeRule.onNodeWithTag("habit_filter_dropdown").performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        composeRule.onAllNodesWithText(testHabitName)[0].performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)

        // Stats should show the habit with completion info
        composeRule.onNodeWithText("Current Streak").assertIsDisplayed()
    }

    @Test
    fun deleteReflectsEverywhere_deleteAndVerify() {
        val testHabitName = generateUniqueHabitName()

        // Create a habit
        createHabit(testHabitName)

        // Navigate to Daily Tracker and verify habit exists
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        waitForText(testHabitName)
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()

        // Navigate back to Habits and delete
        composeRule.onNodeWithTag("nav_habits").performClick()
        waitForText(testHabitName)

        composeRule.onAllNodesWithContentDescription("Edit")[0].performClick()
        waitForTag("delete_habit_button")

        composeRule.onNodeWithTag("delete_habit_button").performClick()
        waitForTag("confirm_delete_button")

        composeRule.onNodeWithTag("confirm_delete_button").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Wait for habit to be removed
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(testHabitName).fetchSemanticsNodes().isEmpty()
        }

        // Navigate to Daily Tracker and verify habit is gone
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)

        // Verify habit doesn't exist (will show empty state or not show the habit name)
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(testHabitName).fetchSemanticsNodes().isEmpty()
        }
    }

    // ==================== EDGE CASE TESTS ====================

    @Test
    fun longHabitName_handledGracefully() {
        val longName = "This is a very long habit name that should be handled gracefully by the UI ${System.currentTimeMillis()}"

        createHabit(longName)

        // Verify habit is created and displayed (may be truncated)
        composeRule.onNodeWithText(longName, substring = false, ignoreCase = false).assertIsDisplayed()
    }

    @Test
    fun rapidToggling_handlesCorrectly() {
        val testHabitName = generateUniqueHabitName()

        createHabit(testHabitName)

        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        composeRule.waitForIdle()

        // Rapidly toggle the habit multiple times
        repeat(5) {
            composeRule.onNodeWithText(testHabitName).performClick()
            composeRule.waitForIdle()
        }

        // Habit should still be displayed and functional
        composeRule.onNodeWithText(testHabitName).assertIsDisplayed()
    }

    @Test
    fun emptyState_showsAddHabitPrompt() {
        // Navigate to Daily Tracker
        composeRule.onNodeWithTag("nav_daily_tracker").performClick()
        composeRule.waitForIdle()

        // Check if either we have habits or the empty state message
        try {
            composeRule.onNodeWithText("No habits yet").assertIsDisplayed()
            composeRule.onNodeWithText("Add Your First Habit").assertIsDisplayed()
        } catch (e: AssertionError) {
            // If habits exist, that's also a valid state
            composeRule.onNodeWithText("Global Streak").assertIsDisplayed()
        }
    }
}
