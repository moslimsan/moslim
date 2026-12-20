package com.example.core.domain

import com.example.core.data.local.FocusSessionEntity
import com.example.core.data.local.JournalEntryEntity
import com.example.core.data.local.MistakeEntity
import com.example.core.data.local.StudyBlockEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.TaskEntity

/**
 * Pure domain calculation for real streaks, milestones, and achievements.
 * Strictly derived from actual user data — zero fake badges or fabricated streaks.
 */
object ProgressStatsEngine {

    data class StreakSummary(
        val currentStreakDays: Int,
        val bestStreakDays: Int,
        val activeDaysCount: Int
    )

    data class MilestoneStatus(
        val id: String,
        val unlocked: Boolean,
        val currentValue: Int,
        val targetValue: Int
    )

    fun calculateStreaks(
        todayEpochDay: Long,
        sessions: List<FocusSessionEntity>,
        tasks: List<TaskEntity>,
        blocks: List<StudyBlockEntity>,
        challengeStartEpochDay: Long
    ): StreakSummary {
        val activeEpochDays = mutableSetOf<Long>()
        sessions.filter { it.actualFocusSeconds > 0L }.forEach { activeEpochDays.add(it.sessionEpochDay) }
        tasks.filter { it.isCompleted }.forEach {
            val day = it.completedAtMillis?.let { millis ->
                val offset = java.util.TimeZone.getDefault().getOffset(millis)
                (millis + offset) / 86_400_000L
            } ?: it.dueDateEpochDay
            activeEpochDays.add(day)
        }
        blocks.filter { it.isCompleted }.forEach {
            activeEpochDays.add(challengeStartEpochDay + (it.dayNumber - 1))
        }

        if (activeEpochDays.isEmpty()) return StreakSummary(0, 0, 0)

        var current = 0
        var cursor = if (todayEpochDay in activeEpochDays) todayEpochDay else todayEpochDay - 1
        while (cursor in activeEpochDays) {
            current++
            cursor--
        }

        val sorted = activeEpochDays.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }

        return StreakSummary(
            currentStreakDays = current,
            bestStreakDays = best,
            activeDaysCount = activeEpochDays.size
        )
    }

    fun calculateMilestones(
        totalFocusedSeconds: Long,
        completedTasks: Int,
        completedBlocks: Int,
        mistakesReviewed: Int,
        journalCount: Int,
        streaks: StreakSummary,
        subjects: List<SubjectEntity>,
        completeAverage: Double?
    ): List<MilestoneStatus> {
        val focusedHours = (totalFocusedSeconds / 3600L).toInt()
        val weightedPct = GradeCalculatorEngine.computeWeightedUnderstanding(subjects).toInt()
        return listOf(
            MilestoneStatus("first_focus", totalFocusedSeconds >= 60L, (totalFocusedSeconds / 60L).toInt(), 1),
            MilestoneStatus("five_hours", focusedHours >= 5, focusedHours, 5),
            MilestoneStatus("five_tasks", completedTasks >= 5, completedTasks, 5),
            MilestoneStatus("full_day_plan", completedBlocks >= 4, completedBlocks, 4),
            MilestoneStatus("streak_3", streaks.bestStreakDays >= 3, streaks.bestStreakDays, 3),
            MilestoneStatus("mistakes_3", mistakesReviewed >= 3, mistakesReviewed, 3),
            MilestoneStatus("journal_3", journalCount >= 3, journalCount, 3),
            MilestoneStatus("weighted_60", weightedPct >= 60, weightedPct, 60),
            MilestoneStatus("avg_pass_10", (completeAverage ?: 0.0) >= 10.0, (completeAverage ?: 0.0).toInt(), 10),
            MilestoneStatus("avg_goal_12", (completeAverage ?: 0.0) >= 12.0, (completeAverage ?: 0.0).toInt(), 12)
        )
    }
}
