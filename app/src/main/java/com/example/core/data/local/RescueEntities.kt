package com.example.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val coefficient: Int,
    val understandingPercent: Int,
    val tdMark: Double? = null,
    val examMark: Double? = null,
    val examDate: String = "",
    val targetScore: Double = 12.0,
    val colorHex: Long,
    val sortOrder: Int
)

@Entity(
    tableName = "subject_items",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("category")]
)
data class SubjectItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val category: String, // LESSON, EXERCISE, NOTE, FORMULA
    val title: String,
    val content: String = "",
    val isDone: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mistakes",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId")]
)
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val question: String,
    val wrongAnswer: String = "",
    val correction: String = "",
    val isReviewed: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_blocks",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId"), Index(value = ["dayNumber", "slotIndex"], unique = true)]
)
data class StudyBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayNumber: Int,
    val slotIndex: Int, // 0..3
    val durationMinutes: Int, // 90, 90, 60, 60
    val subjectId: Long? = null,
    val title: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId"), Index("dueDateEpochDay")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val title: String,
    val priority: String, // CRITICAL, HIGH, NORMAL
    val durationMinutes: Int = 60,
    val dueDateEpochDay: Long,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

@Entity(
    tableName = "focus_sessions",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId"), Index("taskId"), Index("sessionEpochDay")]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val taskId: Long? = null,
    val mode: String, // POMODORO, DEEP_WORK, CUSTOM, STOPWATCH
    val actualFocusSeconds: Long,
    val sessionEpochDay: Long,
    val startedAtMillis: Long,
    val endedAtMillis: Long
)

@Entity(tableName = "timer_state")
data class TimerStateEntity(
    @PrimaryKey val id: Int = 1,
    val mode: String = "POMODORO",
    val phase: String = "FOCUS",
    val status: String = "IDLE",
    val customFocusMinutes: Int = 40,
    val customBreakMinutes: Int = 10,
    val accumulatedFocusMillis: Long = 0L,
    val accumulatedBreakMillis: Long = 0L,
    val currentSegmentStartedAtMillis: Long? = null,
    val sessionStartedAtMillis: Long? = null,
    val selectedSubjectId: Long? = null,
    val selectedTaskId: Long? = null
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val dayNumber: Int,
    val wins: String = "",
    val blockers: String = "",
    val energyRating: Int = 0, // 0 = unset, 1..5
    val tomorrowStep: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "ar",
    val challengeStartEpochDay: Long,
    val themeMode: String = "BLACK", // BLACK, CHARCOAL
    val notifyStudySessions: Boolean = false,
    val studyReminderHour: Int = 9,
    val studyReminderMinute: Int = 0,
    val notifyUnfinishedTasks: Boolean = false,
    val tasksReminderHour: Int = 18,
    val tasksReminderMinute: Int = 0,
    val notifyBedtime: Boolean = false,
    val bedtimeHour: Int = 22,
    val bedtimeMinute: Int = 30,
    val defaultPomodoroMinutes: Int = 25,
    val defaultDeepMinutes: Int = 50
)
