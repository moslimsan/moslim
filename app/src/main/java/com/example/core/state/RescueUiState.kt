package com.example.core.state

import androidx.compose.runtime.Immutable
import com.example.core.data.local.AppSettingsEntity
import com.example.core.data.local.FocusSessionEntity
import com.example.core.data.local.JournalEntryEntity
import com.example.core.data.local.MistakeEntity
import com.example.core.data.local.StudyBlockEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.SubjectItemEntity
import com.example.core.data.local.TaskEntity
import com.example.core.data.local.TimerStateEntity
import com.example.core.domain.GradeCalculatorEngine
import com.example.core.domain.ProgressStatsEngine
import com.example.core.localization.AppLanguage
import com.example.core.model.MissionConfig
import com.example.core.model.RescueSection
import com.example.core.model.TaskFilter
import com.example.core.model.TimerMode
import com.example.core.model.TimerPhase
import com.example.core.model.TimerStatus
import com.example.core.util.RescueDateUtils

@Immutable
data class TimerSnapshot(
    val mode: TimerMode = TimerMode.POMODORO,
    val phase: TimerPhase = TimerPhase.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val customFocusMinutes: Int = 40,
    val customBreakMinutes: Int = 10,
    val displaySeconds: Long = 25 * 60L,
    val progressFraction: Float = 0f,
    val actualFocusSeconds: Long = 0L,
    val selectedSubjectId: Long? = null,
    val selectedTaskId: Long? = null,
    val hasFinishedCurrentPhase: Boolean = false
)

@Immutable
data class RescueUiState(
    val isLoading: Boolean = true,
    val selectedSection: RescueSection = RescueSection.DASHBOARD,
    val language: AppLanguage = AppLanguage.AR,
    val isMoreSheetOpen: Boolean = false,
    val isSidebarExpanded: Boolean = true,
    val selectedDashboardDay: Int = 1,
    val selectedPlanDay: Int = 1,
    val selectedJournalDay: Int = 1,
    val selectedTaskFilter: TaskFilter = TaskFilter.ALL,
    val selectedSubjectWorkspaceId: Long? = null,
    val subjectsTabIndex: Int = 0, // 0 = Subjects & Workspaces, 1 = Mistake Notebook
    val missionConfig: MissionConfig = MissionConfig(),
    val todayEpochDay: Long = RescueDateUtils.todayEpochDay(),
    val settings: AppSettingsEntity = AppSettingsEntity(challengeStartEpochDay = RescueDateUtils.todayEpochDay()),
    val subjects: List<SubjectEntity> = emptyList(),
    val subjectItems: List<SubjectItemEntity> = emptyList(),
    val mistakes: List<MistakeEntity> = emptyList(),
    val studyBlocks: List<StudyBlockEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val journalEntries: Map<Int, JournalEntryEntity> = emptyMap(),
    val rawTimerState: TimerStateEntity = TimerStateEntity(),
    val timerTickMillis: Long = System.currentTimeMillis(),
    val statusMessage: String? = null
) {
    val challengeStartEpochDay: Long get() = settings.challengeStartEpochDay

    val challengeDay: Int
        get() = ((todayEpochDay - challengeStartEpochDay).toInt() + 1)
            .coerceIn(1, missionConfig.totalDays)

    val remainingDays: Int
        get() = (missionConfig.totalDays - challengeDay).coerceAtLeast(0)

    val weightedUnderstandingPercent: Double
        get() = GradeCalculatorEngine.computeWeightedUnderstanding(subjects)

    val totalFocusedSeconds: Long
        get() = focusSessions.sumOf { it.actualFocusSeconds }

    val todayTasks: List<TaskEntity>
        get() = tasks.filter { it.dueDateEpochDay == todayEpochDay && !it.isCompleted }

    val allTodayTasks: List<TaskEntity>
        get() = tasks.filter { it.dueDateEpochDay == todayEpochDay }

    val todayCompletedCount: Int
        get() = allTodayTasks.count { it.isCompleted }

    val overdueTasks: List<TaskEntity>
        get() = tasks.filter { it.dueDateEpochDay < todayEpochDay && !it.isCompleted }

    val totalCompletedTasks: Int
        get() = tasks.count { it.isCompleted }

    val totalCompletedBlocks: Int
        get() = studyBlocks.count { it.isCompleted }

    val mistakesPendingReviewCount: Int
        get() = mistakes.count { !it.isReviewed }

    val streaks: ProgressStatsEngine.StreakSummary
        get() = ProgressStatsEngine.calculateStreaks(
            todayEpochDay = todayEpochDay,
            sessions = focusSessions,
            tasks = tasks,
            blocks = studyBlocks,
            challengeStartEpochDay = challengeStartEpochDay
        )

    val milestones: List<ProgressStatsEngine.MilestoneStatus>
        get() = ProgressStatsEngine.calculateMilestones(
            totalFocusedSeconds = totalFocusedSeconds,
            completedTasks = totalCompletedTasks,
            completedBlocks = totalCompletedBlocks,
            mistakesReviewed = mistakes.count { it.isReviewed },
            journalCount = journalEntries.size,
            streaks = streaks,
            subjects = subjects,
            completeAverage = semesterSummary.completeSemesterAverage
        )

    val semesterSummary: GradeCalculatorEngine.SemesterSummary
        get() = GradeCalculatorEngine.calculateSemester(subjects)

    val subjectById: Map<Long, SubjectEntity>
        get() = subjects.associateBy { it.id }

    val taskById: Map<Long, TaskEntity>
        get() = tasks.associateBy { it.id }

    fun itemsForSubject(subjectId: Long): List<SubjectItemEntity> =
        subjectItems.filter { it.subjectId == subjectId }

    fun blocksForDay(day: Int): List<StudyBlockEntity> =
        studyBlocks.filter { it.dayNumber == day }.sortedBy { it.slotIndex }

    fun focusedSecondsForChallengeDay(day: Int): Long {
        val targetEpochDay = challengeStartEpochDay + (day - 1)
        return focusSessions
            .filter { it.sessionEpochDay == targetEpochDay }
            .sumOf { it.actualFocusSeconds }
    }

    fun isDayActive(day: Int): Boolean {
        val targetEpochDay = challengeStartEpochDay + (day - 1)
        val hasFocus = focusSessions.any { it.sessionEpochDay == targetEpochDay && it.actualFocusSeconds > 0 }
        val hasCompletedBlock = studyBlocks.any { it.dayNumber == day && it.isCompleted }
        val hasCompletedTask = tasks.any { it.isCompleted && it.dueDateEpochDay == targetEpochDay }
        return hasFocus || hasCompletedBlock || hasCompletedTask
    }

    fun computeTimerSnapshot(nowMillis: Long = timerTickMillis): TimerSnapshot {
        val raw = rawTimerState
        val mode = TimerMode.fromCode(raw.mode)
        val phase = TimerPhase.fromCode(raw.phase)
        val status = TimerStatus.fromCode(raw.status)

        val focusTargetMillis = when (mode) {
            TimerMode.POMODORO -> settings.defaultPomodoroMinutes.coerceIn(5, 90) * 60_000L
            TimerMode.DEEP_WORK -> settings.defaultDeepMinutes.coerceIn(15, 180) * 60_000L
            TimerMode.CUSTOM -> raw.customFocusMinutes.coerceIn(1, 180) * 60_000L
            TimerMode.STOPWATCH -> 0L
        }
        val breakTargetMillis = when (mode) {
            TimerMode.POMODORO -> 5L * 60_000L
            TimerMode.DEEP_WORK -> 10L * 60_000L
            TimerMode.CUSTOM -> raw.customBreakMinutes.coerceIn(0, 60) * 60_000L
            TimerMode.STOPWATCH -> 0L
        }

        val liveSegmentMillis = if (status == TimerStatus.RUNNING && raw.currentSegmentStartedAtMillis != null) {
            (nowMillis - raw.currentSegmentStartedAtMillis).coerceAtLeast(0L)
        } else {
            0L
        }

        val focusElapsedMillis = when {
            phase == TimerPhase.FOCUS && mode == TimerMode.STOPWATCH ->
                raw.accumulatedFocusMillis + liveSegmentMillis
            phase == TimerPhase.FOCUS ->
                (raw.accumulatedFocusMillis + liveSegmentMillis).coerceAtMost(focusTargetMillis)
            else ->
                raw.accumulatedFocusMillis
        }

        val breakElapsedMillis = if (phase == TimerPhase.BREAK) {
            (raw.accumulatedBreakMillis + liveSegmentMillis).coerceAtMost(breakTargetMillis)
        } else {
            raw.accumulatedBreakMillis
        }

        val displayMillis: Long
        val progress: Float
        val finished: Boolean

        if (mode == TimerMode.STOPWATCH) {
            displayMillis = focusElapsedMillis
            progress = ((focusElapsedMillis % 3_600_000L) / 3_600_000f).coerceIn(0f, 1f)
            finished = false
        } else if (phase == TimerPhase.FOCUS) {
            val remaining = (focusTargetMillis - focusElapsedMillis).coerceAtLeast(0L)
            displayMillis = remaining
            progress = if (focusTargetMillis > 0L) (focusElapsedMillis.toFloat() / focusTargetMillis).coerceIn(0f, 1f) else 0f
            finished = status == TimerStatus.RUNNING && remaining == 0L
        } else {
            val remaining = (breakTargetMillis - breakElapsedMillis).coerceAtLeast(0L)
            displayMillis = remaining
            progress = if (breakTargetMillis > 0L) (breakElapsedMillis.toFloat() / breakTargetMillis).coerceIn(0f, 1f) else 0f
            finished = status == TimerStatus.RUNNING && remaining == 0L
        }

        return TimerSnapshot(
            mode = mode,
            phase = phase,
            status = status,
            customFocusMinutes = raw.customFocusMinutes,
            customBreakMinutes = raw.customBreakMinutes,
            displaySeconds = (displayMillis + 500L) / 1000L,
            progressFraction = progress,
            actualFocusSeconds = focusElapsedMillis / 1000L,
            selectedSubjectId = raw.selectedSubjectId,
            selectedTaskId = raw.selectedTaskId,
            hasFinishedCurrentPhase = finished
        )
    }
}
