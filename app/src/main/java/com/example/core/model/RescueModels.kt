package com.example.core.model

import androidx.compose.runtime.Immutable
import com.example.core.localization.AppStrings

@Immutable
data class MissionConfig(
    val totalDays: Int = 12,
    val totalSubjects: Int = 7,
    val totalCoefficients: Int = 19,
    val passTargetAverage: Double = 10.0,
    val ambitiousTargetAverage: Double = 12.0,
    val maxScore: Double = 20.0
)

/** Structural phases dividing the 12-day rescue timeline. */
enum class SprintPhase(val dayRange: IntRange) {
    FOUNDATION(1..2),
    CORE_COVERAGE(3..6),
    PRACTICE(7..9),
    FINAL_REVISION(10..12);

    fun title(strings: AppStrings): String = when (this) {
        FOUNDATION -> strings.phaseFoundation
        CORE_COVERAGE -> strings.phaseCore
        PRACTICE -> strings.phasePractice
        FINAL_REVISION -> strings.phaseFinal
    }

    companion object {
        fun forDay(day: Int): SprintPhase =
            entries.firstOrNull { day in it.dayRange } ?: FINAL_REVISION
    }
}

/** 4 daily study blocks: 90, 90, 60, 60 minutes (300 minutes / 5h per day). */
enum class DailyBlockSlot(val slotIndex: Int, val defaultMinutes: Int, val windowLabel: String) {
    MORNING(0, 90, "08:30 – 10:00"),
    AFTERNOON(1, 90, "10:30 – 12:00"),
    EVENING(2, 60, "15:00 – 16:00"),
    REVIEW(3, 60, "19:30 – 20:30");

    fun label(strings: AppStrings): String = when (this) {
        MORNING -> strings.planBlockMorning
        AFTERNOON -> strings.planBlockAfternoon
        EVENING -> strings.planBlockEvening
        REVIEW -> strings.planBlockReview
    }

    companion object {
        fun fromIndex(index: Int): DailyBlockSlot =
            entries.firstOrNull { it.slotIndex == index } ?: REVIEW
    }
}

enum class TaskPriority(val code: String) {
    CRITICAL("CRITICAL"),
    HIGH("HIGH"),
    NORMAL("NORMAL");

    fun label(strings: AppStrings): String = when (this) {
        CRITICAL -> strings.tierCriticalLabel
        HIGH -> strings.tierHighLabel
        NORMAL -> strings.tierStandardLabel
    }

    companion object {
        fun fromCode(code: String): TaskPriority =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NORMAL
    }
}

enum class TaskFilter(val testTag: String) {
    ALL("filter_tasks_all"),
    TODAY("filter_tasks_today"),
    OVERDUE("filter_tasks_overdue"),
    CRITICAL("filter_tasks_critical"),
    DONE("filter_tasks_done");

    fun label(strings: AppStrings): String = when (this) {
        ALL -> strings.filterAll
        TODAY -> strings.filterToday
        OVERDUE -> strings.filterOverdue
        CRITICAL -> strings.filterCritical
        DONE -> strings.filterDone
    }
}

enum class TimerMode(
    val code: String,
    val focusMinutes: Int?,
    val breakMinutes: Int?,
    val testTag: String
) {
    POMODORO("POMODORO", 25, 5, "timer_mode_pomodoro"),
    DEEP_WORK("DEEP_WORK", 50, 10, "timer_mode_deep"),
    CUSTOM("CUSTOM", null, null, "timer_mode_custom"),
    STOPWATCH("STOPWATCH", null, null, "timer_mode_stopwatch");

    fun label(strings: AppStrings): String = when (this) {
        POMODORO -> strings.timerModePomodoro
        DEEP_WORK -> strings.timerModeDeep
        CUSTOM -> strings.timerModeCustom
        STOPWATCH -> strings.timerModeStopwatch
    }

    companion object {
        fun fromCode(code: String): TimerMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: POMODORO
    }
}

enum class TimerPhase(val code: String) {
    FOCUS("FOCUS"),
    BREAK("BREAK");

    companion object {
        fun fromCode(code: String): TimerPhase =
            if (code.equals("BREAK", ignoreCase = true)) BREAK else FOCUS
    }
}

enum class TimerStatus(val code: String) {
    IDLE("IDLE"),
    RUNNING("RUNNING"),
    PAUSED("PAUSED");

    companion object {
        fun fromCode(code: String): TimerStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: IDLE
    }
}
