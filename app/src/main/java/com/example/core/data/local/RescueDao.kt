package com.example.core.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RescueDao {

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun countSubjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    // Subject Workspace Items (lessons, exercises, notes, formulas)
    @Query("SELECT * FROM subject_items ORDER BY isDone ASC, createdAtMillis DESC")
    fun observeSubjectItems(): Flow<List<SubjectItemEntity>>

    @Query("SELECT * FROM subject_items ORDER BY createdAtMillis ASC")
    suspend fun getAllSubjectItems(): List<SubjectItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectItem(item: SubjectItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectItems(items: List<SubjectItemEntity>)

    @Update
    suspend fun updateSubjectItem(item: SubjectItemEntity)

    @Delete
    suspend fun deleteSubjectItem(item: SubjectItemEntity)

    @Query("DELETE FROM subject_items")
    suspend fun clearSubjectItems()

    // Mistake Notebook
    @Query("SELECT * FROM mistakes ORDER BY isReviewed ASC, createdAtMillis DESC")
    fun observeMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes ORDER BY createdAtMillis ASC")
    suspend fun getAllMistakes(): List<MistakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistakes(mistakes: List<MistakeEntity>)

    @Update
    suspend fun updateMistake(mistake: MistakeEntity)

    @Delete
    suspend fun deleteMistake(mistake: MistakeEntity)

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()

    // Study blocks
    @Query("SELECT * FROM study_blocks ORDER BY dayNumber ASC, slotIndex ASC")
    fun observeStudyBlocks(): Flow<List<StudyBlockEntity>>

    @Query("SELECT * FROM study_blocks ORDER BY dayNumber ASC, slotIndex ASC")
    suspend fun getAllStudyBlocks(): List<StudyBlockEntity>

    @Query("SELECT COUNT(*) FROM study_blocks")
    suspend fun countStudyBlocks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyBlocks(blocks: List<StudyBlockEntity>)

    @Update
    suspend fun updateStudyBlock(block: StudyBlockEntity)

    @Query("DELETE FROM study_blocks")
    suspend fun clearStudyBlocks()

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDateEpochDay ASC, CASE priority WHEN 'CRITICAL' THEN 0 WHEN 'HIGH' THEN 1 ELSE 2 END, createdAtMillis DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAtMillis ASC")
    suspend fun getAllTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Focus sessions
    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMillis DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMillis ASC")
    suspend fun getAllFocusSessions(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSessions(sessions: List<FocusSessionEntity>)

    @Delete
    suspend fun deleteFocusSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearFocusSessions()

    // Timer state
    @Query("SELECT * FROM timer_state WHERE id = 1")
    fun observeTimerState(): Flow<TimerStateEntity?>

    @Query("SELECT * FROM timer_state WHERE id = 1")
    suspend fun getTimerState(): TimerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimerState(state: TimerStateEntity)

    // Journal entries
    @Query("SELECT * FROM journal_entries ORDER BY dayNumber ASC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY dayNumber ASC")
    suspend fun getAllJournalEntries(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntryEntity>)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()

    // App settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}
