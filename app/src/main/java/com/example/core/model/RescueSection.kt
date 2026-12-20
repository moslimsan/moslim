package com.example.core.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.localization.AppStrings

/**
 * The 9 primary sections of 12-Day Rescue.
 * Route keys are stable for future Navigation Compose or deep-link integration.
 */
enum class RescueSection(
    val route: String,
    val testTag: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isPrimaryBottomNav: Boolean
) {
    DASHBOARD(
        route = "dashboard",
        testTag = "nav_dashboard",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        isPrimaryBottomNav = true
    ),
    STUDY_PLAN(
        route = "study_plan",
        testTag = "nav_study_plan",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        isPrimaryBottomNav = true
    ),
    TASKS(
        route = "tasks",
        testTag = "nav_tasks",
        selectedIcon = Icons.Filled.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        isPrimaryBottomNav = true
    ),
    FOCUS_TIMER(
        route = "focus_timer",
        testTag = "nav_focus_timer",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        isPrimaryBottomNav = true
    ),
    SUBJECTS(
        route = "subjects",
        testTag = "nav_subjects",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        isPrimaryBottomNav = false
    ),
    GRADE_CALCULATOR(
        route = "grade_calculator",
        testTag = "nav_grade_calculator",
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        isPrimaryBottomNav = false
    ),
    ANALYTICS(
        route = "analytics",
        testTag = "nav_analytics",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        isPrimaryBottomNav = false
    ),
    DAILY_JOURNAL(
        route = "daily_journal",
        testTag = "nav_daily_journal",
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Outlined.Book,
        isPrimaryBottomNav = false
    ),
    SETTINGS(
        route = "settings",
        testTag = "nav_settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        isPrimaryBottomNav = false
    );

    fun title(strings: AppStrings): String = when (this) {
        DASHBOARD -> strings.navDashboard
        STUDY_PLAN -> strings.navStudyPlan
        TASKS -> strings.navTasks
        FOCUS_TIMER -> strings.navFocusTimer
        SUBJECTS -> strings.navSubjects
        GRADE_CALCULATOR -> strings.navGradeCalculator
        ANALYTICS -> strings.navAnalytics
        DAILY_JOURNAL -> strings.navDailyJournal
        SETTINGS -> strings.navSettings
    }

    fun shortTitle(strings: AppStrings): String = when (this) {
        DASHBOARD -> strings.navShortDashboard
        STUDY_PLAN -> strings.navShortPlan
        TASKS -> strings.navShortTasks
        FOCUS_TIMER -> strings.navShortTimer
        else -> title(strings)
    }

    companion object {
        val primaryTabs: List<RescueSection> = entries.filter { it.isPrimaryBottomNav }
        val secondaryTabs: List<RescueSection> = entries.filterNot { it.isPrimaryBottomNav }
    }
}
