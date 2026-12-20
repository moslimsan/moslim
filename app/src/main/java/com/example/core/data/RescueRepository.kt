package com.example.core.data

import androidx.room.withTransaction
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
import com.example.core.util.RescueDateUtils
import kotlinx.coroutines.flow.Flow

class RescueRepository(private val database: RescueDatabase) {
    private val dao = database.rescueDao()

    val subjects: Flow<List<SubjectEntity>> = dao.observeSubjects()
    val subjectItems: Flow<List<SubjectItemEntity>> = dao.observeSubjectItems()
    val mistakes: Flow<List<MistakeEntity>> = dao.observeMistakes()
    val studyBlocks: Flow<List<StudyBlockEntity>> = dao.observeStudyBlocks()
    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val focusSessions: Flow<List<FocusSessionEntity>> = dao.observeFocusSessions()
    val timerState: Flow<TimerStateEntity?> = dao.observeTimerState()
    val journalEntries: Flow<List<JournalEntryEntity>> = dao.observeJournalEntries()
    val settings: Flow<AppSettingsEntity?> = dao.observeSettings()

    suspend fun ensureInitialized() {
        val today = RescueDateUtils.todayEpochDay()
        if (dao.countSubjects() == 0) {
            dao.insertSubjects(defaultSubjects())
        }
        if (dao.countStudyBlocks() == 0) {
            dao.insertStudyBlocks(defaultStudyBlocks())
        }
        if (dao.getTimerState() == null) {
            dao.upsertTimerState(TimerStateEntity())
        }
        if (dao.getSettings() == null) {
            dao.upsertSettings(
                AppSettingsEntity(
                    id = 1,
                    languageCode = "ar",
                    challengeStartEpochDay = today
                )
            )
        }
    }

    suspend fun updateSubject(subject: SubjectEntity) = dao.updateSubject(subject)

    suspend fun saveSubjectItem(item: SubjectItemEntity): Long = dao.insertSubjectItem(item)
    suspend fun updateSubjectItem(item: SubjectItemEntity) = dao.updateSubjectItem(item)
    suspend fun deleteSubjectItem(item: SubjectItemEntity) = dao.deleteSubjectItem(item)

    suspend fun saveMistake(mistake: MistakeEntity): Long = dao.insertMistake(mistake)
    suspend fun updateMistake(mistake: MistakeEntity) = dao.updateMistake(mistake)
    suspend fun deleteMistake(mistake: MistakeEntity) = dao.deleteMistake(mistake)

    suspend fun updateStudyBlock(block: StudyBlockEntity) = dao.updateStudyBlock(block)

    suspend fun saveTask(task: TaskEntity): Long = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun recordFocusSession(session: FocusSessionEntity): Long = dao.insertFocusSession(session)
    suspend fun deleteFocusSession(session: FocusSessionEntity) = dao.deleteFocusSession(session)

    suspend fun saveTimerState(state: TimerStateEntity) = dao.upsertTimerState(state)
    suspend fun saveJournalEntry(entry: JournalEntryEntity) = dao.upsertJournalEntry(entry)
    suspend fun saveSettings(settings: AppSettingsEntity) = dao.upsertSettings(settings)

    suspend fun exportBackupJson(): String {
        val payload = RescueBackupManager.BackupPayload(
            subjects = dao.getAllSubjects(),
            subjectItems = dao.getAllSubjectItems(),
            mistakes = dao.getAllMistakes(),
            studyBlocks = dao.getAllStudyBlocks(),
            tasks = dao.getAllTasks(),
            focusSessions = dao.getAllFocusSessions(),
            journalEntries = dao.getAllJournalEntries(),
            timerState = dao.getTimerState(),
            settings = dao.getSettings()
        )
        return RescueBackupManager.exportToJson(payload)
    }

    suspend fun importBackupJson(json: String) {
        val payload = RescueBackupManager.parseFromJson(json)
        if (payload.subjects.isEmpty()) {
            throw IllegalArgumentException("Backup must contain subjects.")
        }
        database.withTransaction {
            dao.clearFocusSessions()
            dao.clearTasks()
            dao.clearStudyBlocks()
            dao.clearMistakes()
            dao.clearSubjectItems()
            dao.clearJournalEntries()
            dao.clearSubjects()

            dao.insertSubjects(payload.subjects)
            if (payload.subjectItems.isNotEmpty()) dao.insertSubjectItems(payload.subjectItems)
            if (payload.mistakes.isNotEmpty()) dao.insertMistakes(payload.mistakes)
            if (payload.studyBlocks.isNotEmpty()) dao.insertStudyBlocks(payload.studyBlocks)
            else dao.insertStudyBlocks(defaultStudyBlocks())
            if (payload.tasks.isNotEmpty()) dao.insertTasks(payload.tasks)
            if (payload.focusSessions.isNotEmpty()) dao.insertFocusSessions(payload.focusSessions)
            if (payload.journalEntries.isNotEmpty()) dao.insertJournalEntries(payload.journalEntries)
            payload.settings?.let { dao.upsertSettings(it) }
        }
    }

    companion object {
        val DEFAULT_SLOT_DURATIONS = listOf(90, 90, 60, 60)

        /**
         * Exact 7 preloaded subjects (sum of coefficients = 19).
         * Monochrome/lime unified identity accents (pure lime #9DE60A + high-contrast greys/white).
         */
        fun defaultSubjects(): List<SubjectEntity> = listOf(
            SubjectEntity(name = "Algorithmique 1", coefficient = 5, understandingPercent = 75, colorHex = 0xFF9DE60A, sortOrder = 0),
            SubjectEntity(name = "Analyse 1", coefficient = 4, understandingPercent = 5, colorHex = 0xFFFFFFFF, sortOrder = 1),
            SubjectEntity(name = "Algèbre 1", coefficient = 3, understandingPercent = 15, colorHex = 0xFFD4D4D4, sortOrder = 2),
            SubjectEntity(name = "Structure Machine 1", coefficient = 3, understandingPercent = 65, colorHex = 0xFF9DE60A, sortOrder = 3),
            SubjectEntity(name = "Électricité", coefficient = 2, understandingPercent = 30, colorHex = 0xFFA3A3A3, sortOrder = 4),
            SubjectEntity(name = "Open Source", coefficient = 1, understandingPercent = 50, colorHex = 0xFFE5E5E5, sortOrder = 5),
            SubjectEntity(name = "Histoire de l'Algérie", coefficient = 1, understandingPercent = 0, colorHex = 0xFF8C8C8C, sortOrder = 6)
        )

        fun defaultStudyBlocks(): List<StudyBlockEntity> = buildList {
            for (day in 1..12) {
                DEFAULT_SLOT_DURATIONS.forEachIndexed { slotIndex, minutes ->
                    add(
                        StudyBlockEntity(
                            dayNumber = day,
                            slotIndex = slotIndex,
                            durationMinutes = minutes,
                            subjectId = null,
                            title = "",
                            notes = "",
                            isCompleted = false
                        )
                    )
                }
            }
        }
    }
}
