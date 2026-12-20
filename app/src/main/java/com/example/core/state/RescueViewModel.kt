package com.example.core.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.RescueRepository
import com.example.core.data.local.AppSettingsEntity
import com.example.core.data.local.FocusSessionEntity
import com.example.core.data.local.JournalEntryEntity
import com.example.core.data.local.MistakeEntity
import com.example.core.data.local.RescueDatabase
import com.example.core.data.local.StudyBlockEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.SubjectItemEntity
import com.example.core.data.local.TaskEntity
import com.example.core.data.local.TimerStateEntity
import com.example.core.localization.AppLanguage
import com.example.core.model.RescueSection
import com.example.core.model.TaskFilter
import com.example.core.model.TaskPriority
import com.example.core.model.TimerMode
import com.example.core.model.TimerPhase
import com.example.core.model.TimerStatus
import com.example.core.notifications.ReminderScheduler
import com.example.core.util.RescueDateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RescueViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RescueRepository = RescueRepository(
        RescueDatabase.getInstance(application)
    )

    private val _uiState = MutableStateFlow(RescueUiState())
    val uiState: StateFlow<RescueUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            observeDatabase()
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            val primaryFlow = combine(
                repository.subjects,
                repository.subjectItems,
                repository.mistakes,
                repository.studyBlocks,
                repository.tasks
            ) { subjects, items, mistakes, blocks, tasks ->
                PrimaryBundle(subjects, items, mistakes, blocks, tasks)
            }
            val secondaryFlow = combine(
                repository.focusSessions,
                repository.journalEntries,
                repository.timerState,
                repository.settings
            ) { sessions, journal, timer, settings ->
                SecondaryBundle(sessions, journal, timer, settings)
            }

            combine(primaryFlow, secondaryFlow) { p, s -> p to s }.collectLatest { (p, s) ->
                val settings = s.settings ?: AppSettingsEntity(challengeStartEpochDay = RescueDateUtils.todayEpochDay())
                val language = if (settings.languageCode == "en") AppLanguage.EN else AppLanguage.AR
                val today = RescueDateUtils.todayEpochDay()
                val activeTimer = s.timer ?: TimerStateEntity()

                _uiState.update { current ->
                    val shouldSyncDay = current.isLoading
                    val computedDay = ((today - settings.challengeStartEpochDay).toInt() + 1).coerceIn(1, 12)
                    current.copy(
                        isLoading = false,
                        language = language,
                        todayEpochDay = today,
                        settings = settings,
                        selectedDashboardDay = if (shouldSyncDay) computedDay else current.selectedDashboardDay,
                        selectedPlanDay = if (shouldSyncDay) computedDay else current.selectedPlanDay,
                        selectedJournalDay = if (shouldSyncDay) computedDay else current.selectedJournalDay,
                        subjects = p.subjects,
                        subjectItems = p.items,
                        mistakes = p.mistakes,
                        studyBlocks = p.blocks,
                        tasks = p.tasks,
                        focusSessions = s.sessions,
                        journalEntries = s.journal.associateBy { it.dayNumber },
                        rawTimerState = activeTimer,
                        timerTickMillis = System.currentTimeMillis()
                    )
                }

                syncTickerLoop(activeTimer)
            }
        }
    }

    private data class PrimaryBundle(
        val subjects: List<SubjectEntity>,
        val items: List<SubjectItemEntity>,
        val mistakes: List<MistakeEntity>,
        val blocks: List<StudyBlockEntity>,
        val tasks: List<TaskEntity>
    )

    private data class SecondaryBundle(
        val sessions: List<FocusSessionEntity>,
        val journal: List<JournalEntryEntity>,
        val timer: TimerStateEntity?,
        val settings: AppSettingsEntity?
    )

    private fun syncTickerLoop(timer: TimerStateEntity) {
        val shouldRun = TimerStatus.fromCode(timer.status) == TimerStatus.RUNNING
        if (shouldRun && tickerJob?.isActive != true) {
            tickerJob = viewModelScope.launch {
                while (true) {
                    val now = System.currentTimeMillis()
                    _uiState.update { it.copy(timerTickMillis = now) }
                    checkCountdownPhaseCompletion(now)
                    delay(500L)
                }
            }
        } else if (!shouldRun) {
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    private suspend fun checkCountdownPhaseCompletion(nowMillis: Long) {
        val state = _uiState.value
        val raw = state.rawTimerState
        val mode = TimerMode.fromCode(raw.mode)
        if (mode == TimerMode.STOPWATCH || TimerStatus.fromCode(raw.status) != TimerStatus.RUNNING) return
        val started = raw.currentSegmentStartedAtMillis ?: return

        val phase = TimerPhase.fromCode(raw.phase)
        val segElapsed = (nowMillis - started).coerceAtLeast(0L)
        if (phase == TimerPhase.FOCUS) {
            val target = focusTargetMillis(mode, raw.customFocusMinutes, state.settings)
            if (raw.accumulatedFocusMillis + segElapsed >= target) {
                val breakTarget = breakTargetMillis(mode, raw.customBreakMinutes)
                val updated = if (breakTarget > 0L) {
                    raw.copy(
                        phase = TimerPhase.BREAK.code,
                        status = TimerStatus.PAUSED.code,
                        accumulatedFocusMillis = target,
                        accumulatedBreakMillis = 0L,
                        currentSegmentStartedAtMillis = null
                    )
                } else {
                    raw.copy(
                        status = TimerStatus.PAUSED.code,
                        accumulatedFocusMillis = target,
                        currentSegmentStartedAtMillis = null
                    )
                }
                repository.saveTimerState(updated)
            }
        } else {
            val target = breakTargetMillis(mode, raw.customBreakMinutes)
            if (raw.accumulatedBreakMillis + segElapsed >= target) {
                repository.saveTimerState(
                    raw.copy(
                        phase = TimerPhase.FOCUS.code,
                        status = TimerStatus.PAUSED.code,
                        accumulatedBreakMillis = target,
                        currentSegmentStartedAtMillis = null
                    )
                )
            }
        }
    }

    // Navigation
    fun selectSection(section: RescueSection) {
        _uiState.update { it.copy(selectedSection = section, isMoreSheetOpen = false) }
    }

    fun openSubjectWorkspace(subjectId: Long) {
        _uiState.update {
            it.copy(
                selectedSection = RescueSection.SUBJECTS,
                subjectsTabIndex = 0,
                selectedSubjectWorkspaceId = subjectId,
                isMoreSheetOpen = false
            )
        }
    }

    fun selectSubjectsTab(index: Int) {
        _uiState.update { it.copy(subjectsTabIndex = index.coerceIn(0, 1)) }
    }

    fun toggleSubjectWorkspaceExpanded(subjectId: Long) {
        _uiState.update {
            it.copy(
                selectedSubjectWorkspaceId = if (it.selectedSubjectWorkspaceId == subjectId) null else subjectId
            )
        }
    }

    fun navigateBackToDashboard() {
        _uiState.update { it.copy(selectedSection = RescueSection.DASHBOARD, isMoreSheetOpen = false) }
    }

    fun openMoreSheet() { _uiState.update { it.copy(isMoreSheetOpen = true) } }
    fun closeMoreSheet() { _uiState.update { it.copy(isMoreSheetOpen = false) } }
    fun toggleSidebar() { _uiState.update { it.copy(isSidebarExpanded = !it.isSidebarExpanded) } }

    fun selectDashboardDay(day: Int) {
        _uiState.update { it.copy(selectedDashboardDay = day.coerceIn(1, it.missionConfig.totalDays)) }
    }

    fun selectPlanDay(day: Int) {
        _uiState.update { it.copy(selectedPlanDay = day.coerceIn(1, it.missionConfig.totalDays)) }
    }

    fun selectJournalDay(day: Int) {
        _uiState.update { it.copy(selectedJournalDay = day.coerceIn(1, it.missionConfig.totalDays)) }
    }

    fun selectTaskFilter(filter: TaskFilter) {
        _uiState.update { it.copy(selectedTaskFilter = filter) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // Settings & Reminders
    fun toggleLanguage() = setLanguage(_uiState.value.language.toggled())

    fun setLanguage(language: AppLanguage) {
        val updated = _uiState.value.settings.copy(languageCode = language.code)
        updateSettings(updated)
    }

    fun setThemeMode(mode: String) {
        updateSettings(_uiState.value.settings.copy(themeMode = mode))
    }

    fun updateTimerDefaults(pomodoroMin: Int, deepMin: Int) {
        updateSettings(
            _uiState.value.settings.copy(
                defaultPomodoroMinutes = pomodoroMin.coerceIn(5, 90),
                defaultDeepMinutes = deepMin.coerceIn(15, 180)
            )
        )
    }

    fun updateReminderSettings(
        studyEnabled: Boolean? = null,
        studyHour: Int? = null,
        studyMinute: Int? = null,
        tasksEnabled: Boolean? = null,
        tasksHour: Int? = null,
        tasksMinute: Int? = null,
        bedtimeEnabled: Boolean? = null,
        bedtimeHour: Int? = null,
        bedtimeMinute: Int? = null
    ) {
        val cur = _uiState.value.settings
        val updated = cur.copy(
            notifyStudySessions = studyEnabled ?: cur.notifyStudySessions,
            studyReminderHour = (studyHour ?: cur.studyReminderHour).coerceIn(0, 23),
            studyReminderMinute = (studyMinute ?: cur.studyReminderMinute).coerceIn(0, 59),
            notifyUnfinishedTasks = tasksEnabled ?: cur.notifyUnfinishedTasks,
            tasksReminderHour = (tasksHour ?: cur.tasksReminderHour).coerceIn(0, 23),
            tasksReminderMinute = (tasksMinute ?: cur.tasksReminderMinute).coerceIn(0, 59),
            notifyBedtime = bedtimeEnabled ?: cur.notifyBedtime,
            bedtimeHour = (bedtimeHour ?: cur.bedtimeHour).coerceIn(0, 23),
            bedtimeMinute = (bedtimeMinute ?: cur.bedtimeMinute).coerceIn(0, 59)
        )
        updateSettings(updated)
    }

    fun shiftChallengeStartDate(deltaDays: Long) {
        updateSettings(_uiState.value.settings.copy(challengeStartEpochDay = _uiState.value.settings.challengeStartEpochDay + deltaDays))
    }

    fun resetChallengeStartToToday() {
        updateSettings(_uiState.value.settings.copy(challengeStartEpochDay = RescueDateUtils.todayEpochDay()))
    }

    private fun updateSettings(updated: AppSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(updated)
            ReminderScheduler.syncAll(getApplication(), updated, updated.languageCode != "en")
        }
    }

    // Export / Import JSON via Storage Access Framework
    fun exportJsonToUri(uri: Uri, successMessage: String, errorMessage: String) {
        viewModelScope.launch {
            try {
                val json = withContext(Dispatchers.IO) { repository.exportBackupJson() }
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Output stream unavailable")
                }
                _uiState.update { it.copy(statusMessage = successMessage) }
            } catch (_: Exception) {
                _uiState.update { it.copy(statusMessage = errorMessage) }
            }
        }
    }

    fun importJsonFromUri(uri: Uri, successMessage: String, errorMessage: String) {
        viewModelScope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Input stream unavailable")
                }
                withContext(Dispatchers.IO) { repository.importBackupJson(json) }
                _uiState.update { it.copy(statusMessage = successMessage) }
            } catch (_: Exception) {
                _uiState.update { it.copy(statusMessage = errorMessage) }
            }
        }
    }

    // Subjects & Grades
    fun updateSubjectDetails(
        subject: SubjectEntity,
        understandingPercent: Int,
        examDate: String,
        targetScore: Double
    ) {
        viewModelScope.launch {
            repository.updateSubject(
                subject.copy(
                    understandingPercent = understandingPercent.coerceIn(0, 100),
                    examDate = examDate.trim(),
                    targetScore = targetScore.coerceIn(0.0, 20.0)
                )
            )
        }
    }

    fun updateSubjectMarks(subject: SubjectEntity, tdMark: Double?, examMark: Double?) {
        viewModelScope.launch {
            repository.updateSubject(
                subject.copy(
                    tdMark = tdMark?.coerceIn(0.0, 20.0),
                    examMark = examMark?.coerceIn(0.0, 20.0)
                )
            )
        }
    }

    // Subject Workspace Items (lessons, exercises, notes, formulas)
    fun addSubjectItem(subjectId: Long, category: String, title: String, content: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            repository.saveSubjectItem(
                SubjectItemEntity(
                    subjectId = subjectId,
                    category = category,
                    title = cleanTitle,
                    content = content.trim()
                )
            )
        }
    }

    fun toggleSubjectItemDone(item: SubjectItemEntity) {
        viewModelScope.launch {
            repository.updateSubjectItem(item.copy(isDone = !item.isDone))
        }
    }

    fun deleteSubjectItem(item: SubjectItemEntity) {
        viewModelScope.launch {
            repository.deleteSubjectItem(item)
        }
    }

    // Mistake Notebook
    fun addMistake(subjectId: Long?, question: String, wrongAnswer: String, correction: String) {
        val cleanQ = question.trim()
        if (cleanQ.isEmpty()) return
        viewModelScope.launch {
            repository.saveMistake(
                MistakeEntity(
                    subjectId = subjectId,
                    question = cleanQ,
                    wrongAnswer = wrongAnswer.trim(),
                    correction = correction.trim()
                )
            )
        }
    }

    fun toggleMistakeReviewed(mistake: MistakeEntity) {
        viewModelScope.launch {
            repository.updateMistake(mistake.copy(isReviewed = !mistake.isReviewed))
        }
    }

    fun deleteMistake(mistake: MistakeEntity) {
        viewModelScope.launch {
            repository.deleteMistake(mistake)
        }
    }

    // Study Blocks
    fun updateStudyBlock(
        block: StudyBlockEntity,
        subjectId: Long?,
        title: String,
        durationMinutes: Int,
        notes: String,
        isCompleted: Boolean
    ) {
        viewModelScope.launch {
            repository.updateStudyBlock(
                block.copy(
                    subjectId = subjectId,
                    title = title.trim(),
                    durationMinutes = durationMinutes.coerceIn(15, 240),
                    notes = notes.trim(),
                    isCompleted = isCompleted
                )
            )
        }
    }

    fun toggleStudyBlockCompletion(block: StudyBlockEntity) {
        viewModelScope.launch {
            repository.updateStudyBlock(block.copy(isCompleted = !block.isCompleted))
        }
    }

    // Tasks
    fun addOrUpdateTask(
        existing: TaskEntity?,
        subjectId: Long?,
        title: String,
        priority: TaskPriority,
        durationMinutes: Int,
        dueDateEpochDay: Long,
        notes: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            if (existing == null) {
                repository.saveTask(
                    TaskEntity(
                        subjectId = subjectId,
                        title = cleanTitle,
                        priority = priority.code,
                        durationMinutes = durationMinutes.coerceIn(5, 480),
                        dueDateEpochDay = dueDateEpochDay,
                        notes = notes.trim()
                    )
                )
            } else {
                repository.updateTask(
                    existing.copy(
                        subjectId = subjectId,
                        title = cleanTitle,
                        priority = priority.code,
                        durationMinutes = durationMinutes.coerceIn(5, 480),
                        dueDateEpochDay = dueDateEpochDay,
                        notes = notes.trim()
                    )
                )
            }
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val nowCompleted = !task.isCompleted
            repository.updateTask(
                task.copy(
                    isCompleted = nowCompleted,
                    completedAtMillis = if (nowCompleted) System.currentTimeMillis() else null
                )
            )
        }
    }

    fun rescheduleTask(task: TaskEntity, newEpochDay: Long) {
        viewModelScope.launch { repository.updateTask(task.copy(dueDateEpochDay = newEpochDay)) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    // Timer
    fun selectTimerMode(mode: TimerMode) {
        val raw = _uiState.value.rawTimerState
        if (TimerStatus.fromCode(raw.status) == TimerStatus.RUNNING) return
        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    mode = mode.code,
                    phase = TimerPhase.FOCUS.code,
                    status = TimerStatus.IDLE.code,
                    accumulatedFocusMillis = 0L,
                    accumulatedBreakMillis = 0L,
                    currentSegmentStartedAtMillis = null,
                    sessionStartedAtMillis = null
                )
            )
        }
    }

    fun updateCustomTimerDurations(focusMinutes: Int, breakMinutes: Int) {
        val raw = _uiState.value.rawTimerState
        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    customFocusMinutes = focusMinutes.coerceIn(1, 180),
                    customBreakMinutes = breakMinutes.coerceIn(0, 60)
                )
            )
        }
    }

    fun selectTimerSubject(subjectId: Long?) {
        val raw = _uiState.value.rawTimerState
        viewModelScope.launch { repository.saveTimerState(raw.copy(selectedSubjectId = subjectId)) }
    }

    fun selectTimerTask(taskId: Long?) {
        val raw = _uiState.value.rawTimerState
        viewModelScope.launch { repository.saveTimerState(raw.copy(selectedTaskId = taskId)) }
    }

    fun startOrResumeTimer() {
        val raw = _uiState.value.rawTimerState
        val now = System.currentTimeMillis()
        if (TimerStatus.fromCode(raw.status) == TimerStatus.RUNNING) return
        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    status = TimerStatus.RUNNING.code,
                    currentSegmentStartedAtMillis = now,
                    sessionStartedAtMillis = raw.sessionStartedAtMillis ?: now
                )
            )
        }
    }

    fun pauseTimer() {
        val state = _uiState.value
        val raw = state.rawTimerState
        if (TimerStatus.fromCode(raw.status) != TimerStatus.RUNNING) return
        val now = System.currentTimeMillis()
        val segElapsed = (now - (raw.currentSegmentStartedAtMillis ?: now)).coerceAtLeast(0L)
        val phase = TimerPhase.fromCode(raw.phase)
        val mode = TimerMode.fromCode(raw.mode)

        val newFocus = if (phase == TimerPhase.FOCUS) {
            if (mode == TimerMode.STOPWATCH) raw.accumulatedFocusMillis + segElapsed
            else (raw.accumulatedFocusMillis + segElapsed).coerceAtMost(focusTargetMillis(mode, raw.customFocusMinutes, state.settings))
        } else raw.accumulatedFocusMillis

        val newBreak = if (phase == TimerPhase.BREAK) {
            (raw.accumulatedBreakMillis + segElapsed).coerceAtMost(breakTargetMillis(mode, raw.customBreakMinutes))
        } else raw.accumulatedBreakMillis

        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    status = TimerStatus.PAUSED.code,
                    accumulatedFocusMillis = newFocus,
                    accumulatedBreakMillis = newBreak,
                    currentSegmentStartedAtMillis = null
                )
            )
        }
    }

    fun switchTimerPhase(targetPhase: TimerPhase) {
        val state = _uiState.value
        val raw = state.rawTimerState
        val mode = TimerMode.fromCode(raw.mode)
        if (mode == TimerMode.STOPWATCH) return
        val now = System.currentTimeMillis()
        val currentPhase = TimerPhase.fromCode(raw.phase)
        val segElapsed = if (TimerStatus.fromCode(raw.status) == TimerStatus.RUNNING) {
            (now - (raw.currentSegmentStartedAtMillis ?: now)).coerceAtLeast(0L)
        } else 0L
        val updatedFocus = if (currentPhase == TimerPhase.FOCUS) {
            (raw.accumulatedFocusMillis + segElapsed).coerceAtMost(focusTargetMillis(mode, raw.customFocusMinutes, state.settings))
        } else raw.accumulatedFocusMillis

        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    phase = targetPhase.code,
                    status = TimerStatus.PAUSED.code,
                    accumulatedFocusMillis = updatedFocus,
                    accumulatedBreakMillis = if (targetPhase == TimerPhase.BREAK) 0L else raw.accumulatedBreakMillis,
                    currentSegmentStartedAtMillis = null
                )
            )
        }
    }

    fun resetTimer() {
        val raw = _uiState.value.rawTimerState
        viewModelScope.launch {
            repository.saveTimerState(
                raw.copy(
                    phase = TimerPhase.FOCUS.code,
                    status = TimerStatus.IDLE.code,
                    accumulatedFocusMillis = 0L,
                    accumulatedBreakMillis = 0L,
                    currentSegmentStartedAtMillis = null,
                    sessionStartedAtMillis = null
                )
            )
        }
    }

    fun endAndSaveTimerSession() {
        val raw = _uiState.value.rawTimerState
        val now = System.currentTimeMillis()
        val snapshot = _uiState.value.computeTimerSnapshot(now)
        val actualFocusSeconds = snapshot.actualFocusSeconds
        val startedAt = raw.sessionStartedAtMillis ?: now

        viewModelScope.launch {
            if (actualFocusSeconds > 0L) {
                repository.recordFocusSession(
                    FocusSessionEntity(
                        subjectId = raw.selectedSubjectId,
                        taskId = raw.selectedTaskId,
                        mode = raw.mode,
                        actualFocusSeconds = actualFocusSeconds,
                        sessionEpochDay = RescueDateUtils.todayEpochDay(),
                        startedAtMillis = startedAt,
                        endedAtMillis = now
                    )
                )
            }
            repository.saveTimerState(
                raw.copy(
                    phase = TimerPhase.FOCUS.code,
                    status = TimerStatus.IDLE.code,
                    accumulatedFocusMillis = 0L,
                    accumulatedBreakMillis = 0L,
                    currentSegmentStartedAtMillis = null,
                    sessionStartedAtMillis = null
                )
            )
        }
    }

    fun deleteFocusSession(session: FocusSessionEntity) {
        viewModelScope.launch { repository.deleteFocusSession(session) }
    }

    // Journal
    fun saveJournalEntry(dayNumber: Int, wins: String, blockers: String, energyRating: Int, tomorrowStep: String) {
        viewModelScope.launch {
            repository.saveJournalEntry(
                JournalEntryEntity(
                    dayNumber = dayNumber.coerceIn(1, 12),
                    wins = wins,
                    blockers = blockers,
                    energyRating = energyRating.coerceIn(0, 5),
                    tomorrowStep = tomorrowStep,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    private fun focusTargetMillis(mode: TimerMode, customMinutes: Int, settings: AppSettingsEntity): Long = when (mode) {
        TimerMode.POMODORO -> settings.defaultPomodoroMinutes.coerceIn(5, 90) * 60_000L
        TimerMode.DEEP_WORK -> settings.defaultDeepMinutes.coerceIn(15, 180) * 60_000L
        TimerMode.CUSTOM -> customMinutes.coerceIn(1, 180) * 60_000L
        TimerMode.STOPWATCH -> 0L
    }

    private fun breakTargetMillis(mode: TimerMode, customBreakMinutes: Int): Long = when (mode) {
        TimerMode.POMODORO -> 5L * 60_000L
        TimerMode.DEEP_WORK -> 10L * 60_000L
        TimerMode.CUSTOM -> customBreakMinutes.coerceIn(0, 60) * 60_000L
        TimerMode.STOPWATCH -> 0L
    }
}
