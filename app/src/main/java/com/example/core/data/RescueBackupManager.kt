package com.example.core.data

import com.example.core.data.local.AppSettingsEntity
import com.example.core.data.local.FocusSessionEntity
import com.example.core.data.local.JournalEntryEntity
import com.example.core.data.local.MistakeEntity
import com.example.core.data.local.StudyBlockEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.SubjectItemEntity
import com.example.core.data.local.TaskEntity
import com.example.core.data.local.TimerStateEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Complete offline JSON export/import serializer using Android's built-in org.json.
 */
object RescueBackupManager {

    data class BackupPayload(
        val subjects: List<SubjectEntity>,
        val subjectItems: List<SubjectItemEntity>,
        val mistakes: List<MistakeEntity>,
        val studyBlocks: List<StudyBlockEntity>,
        val tasks: List<TaskEntity>,
        val focusSessions: List<FocusSessionEntity>,
        val journalEntries: List<JournalEntryEntity>,
        val timerState: TimerStateEntity?,
        val settings: AppSettingsEntity?
    )

    fun exportToJson(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("app", "12-Day Rescue")
        root.put("exportedAtMillis", System.currentTimeMillis())

        root.put("subjects", JSONArray().apply {
            payload.subjects.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("coefficient", s.coefficient)
                    put("understandingPercent", s.understandingPercent)
                    if (s.tdMark != null) put("tdMark", s.tdMark)
                    if (s.examMark != null) put("examMark", s.examMark)
                    put("examDate", s.examDate)
                    put("targetScore", s.targetScore)
                    put("colorHex", s.colorHex)
                    put("sortOrder", s.sortOrder)
                })
            }
        })

        root.put("subjectItems", JSONArray().apply {
            payload.subjectItems.forEach { i ->
                put(JSONObject().apply {
                    put("id", i.id)
                    put("subjectId", i.subjectId)
                    put("category", i.category)
                    put("title", i.title)
                    put("content", i.content)
                    put("isDone", i.isDone)
                    put("createdAtMillis", i.createdAtMillis)
                })
            }
        })

        root.put("mistakes", JSONArray().apply {
            payload.mistakes.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    if (m.subjectId != null) put("subjectId", m.subjectId)
                    put("question", m.question)
                    put("wrongAnswer", m.wrongAnswer)
                    put("correction", m.correction)
                    put("isReviewed", m.isReviewed)
                    put("createdAtMillis", m.createdAtMillis)
                })
            }
        })

        root.put("studyBlocks", JSONArray().apply {
            payload.studyBlocks.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("dayNumber", b.dayNumber)
                    put("slotIndex", b.slotIndex)
                    put("durationMinutes", b.durationMinutes)
                    if (b.subjectId != null) put("subjectId", b.subjectId)
                    put("title", b.title)
                    put("notes", b.notes)
                    put("isCompleted", b.isCompleted)
                })
            }
        })

        root.put("tasks", JSONArray().apply {
            payload.tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    if (t.subjectId != null) put("subjectId", t.subjectId)
                    put("title", t.title)
                    put("priority", t.priority)
                    put("durationMinutes", t.durationMinutes)
                    put("dueDateEpochDay", t.dueDateEpochDay)
                    put("notes", t.notes)
                    put("isCompleted", t.isCompleted)
                    put("createdAtMillis", t.createdAtMillis)
                    if (t.completedAtMillis != null) put("completedAtMillis", t.completedAtMillis)
                })
            }
        })

        root.put("focusSessions", JSONArray().apply {
            payload.focusSessions.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    if (f.subjectId != null) put("subjectId", f.subjectId)
                    if (f.taskId != null) put("taskId", f.taskId)
                    put("mode", f.mode)
                    put("actualFocusSeconds", f.actualFocusSeconds)
                    put("sessionEpochDay", f.sessionEpochDay)
                    put("startedAtMillis", f.startedAtMillis)
                    put("endedAtMillis", f.endedAtMillis)
                })
            }
        })

        root.put("journalEntries", JSONArray().apply {
            payload.journalEntries.forEach { j ->
                put(JSONObject().apply {
                    put("dayNumber", j.dayNumber)
                    put("wins", j.wins)
                    put("blockers", j.blockers)
                    put("energyRating", j.energyRating)
                    put("tomorrowStep", j.tomorrowStep)
                    put("updatedAtMillis", j.updatedAtMillis)
                })
            }
        })

        payload.settings?.let { st ->
            root.put("settings", JSONObject().apply {
                put("languageCode", st.languageCode)
                put("challengeStartEpochDay", st.challengeStartEpochDay)
                put("themeMode", st.themeMode)
                put("notifyStudySessions", st.notifyStudySessions)
                put("studyReminderHour", st.studyReminderHour)
                put("studyReminderMinute", st.studyReminderMinute)
                put("notifyUnfinishedTasks", st.notifyUnfinishedTasks)
                put("tasksReminderHour", st.tasksReminderHour)
                put("tasksReminderMinute", st.tasksReminderMinute)
                put("notifyBedtime", st.notifyBedtime)
                put("bedtimeHour", st.bedtimeHour)
                put("bedtimeMinute", st.bedtimeMinute)
                put("defaultPomodoroMinutes", st.defaultPomodoroMinutes)
                put("defaultDeepMinutes", st.defaultDeepMinutes)
            })
        }

        return root.toString(2)
    }

    fun parseFromJson(json: String): BackupPayload {
        val root = JSONObject(json)

        val subjects = root.optJSONArray("subjects")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                SubjectEntity(
                    id = o.optLong("id", 0),
                    name = o.getString("name"),
                    coefficient = o.getInt("coefficient"),
                    understandingPercent = o.optInt("understandingPercent", 0).coerceIn(0, 100),
                    tdMark = if (o.has("tdMark") && !o.isNull("tdMark")) o.getDouble("tdMark") else null,
                    examMark = if (o.has("examMark") && !o.isNull("examMark")) o.getDouble("examMark") else null,
                    examDate = o.optString("examDate", ""),
                    targetScore = o.optDouble("targetScore", 12.0),
                    colorHex = o.optLong("colorHex", 0xFF9DE60A),
                    sortOrder = o.optInt("sortOrder", idx)
                )
            }
        } ?: emptyList()

        val subjectItems = root.optJSONArray("subjectItems")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                SubjectItemEntity(
                    id = o.optLong("id", 0),
                    subjectId = o.getLong("subjectId"),
                    category = o.optString("category", "NOTE"),
                    title = o.getString("title"),
                    content = o.optString("content", ""),
                    isDone = o.optBoolean("isDone", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        } ?: emptyList()

        val mistakes = root.optJSONArray("mistakes")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                MistakeEntity(
                    id = o.optLong("id", 0),
                    subjectId = if (o.has("subjectId") && !o.isNull("subjectId")) o.getLong("subjectId") else null,
                    question = o.getString("question"),
                    wrongAnswer = o.optString("wrongAnswer", ""),
                    correction = o.optString("correction", ""),
                    isReviewed = o.optBoolean("isReviewed", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        } ?: emptyList()

        val studyBlocks = root.optJSONArray("studyBlocks")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                StudyBlockEntity(
                    id = o.optLong("id", 0),
                    dayNumber = o.getInt("dayNumber"),
                    slotIndex = o.getInt("slotIndex"),
                    durationMinutes = o.optInt("durationMinutes", 60),
                    subjectId = if (o.has("subjectId") && !o.isNull("subjectId")) o.getLong("subjectId") else null,
                    title = o.optString("title", ""),
                    notes = o.optString("notes", ""),
                    isCompleted = o.optBoolean("isCompleted", false)
                )
            }
        } ?: emptyList()

        val tasks = root.optJSONArray("tasks")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                TaskEntity(
                    id = o.optLong("id", 0),
                    subjectId = if (o.has("subjectId") && !o.isNull("subjectId")) o.getLong("subjectId") else null,
                    title = o.getString("title"),
                    priority = o.optString("priority", "NORMAL"),
                    durationMinutes = o.optInt("durationMinutes", 60),
                    dueDateEpochDay = o.getLong("dueDateEpochDay"),
                    notes = o.optString("notes", ""),
                    isCompleted = o.optBoolean("isCompleted", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    completedAtMillis = if (o.has("completedAtMillis") && !o.isNull("completedAtMillis")) o.getLong("completedAtMillis") else null
                )
            }
        } ?: emptyList()

        val focusSessions = root.optJSONArray("focusSessions")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                FocusSessionEntity(
                    id = o.optLong("id", 0),
                    subjectId = if (o.has("subjectId") && !o.isNull("subjectId")) o.getLong("subjectId") else null,
                    taskId = if (o.has("taskId") && !o.isNull("taskId")) o.getLong("taskId") else null,
                    mode = o.optString("mode", "POMODORO"),
                    actualFocusSeconds = o.getLong("actualFocusSeconds"),
                    sessionEpochDay = o.getLong("sessionEpochDay"),
                    startedAtMillis = o.optLong("startedAtMillis", System.currentTimeMillis()),
                    endedAtMillis = o.optLong("endedAtMillis", System.currentTimeMillis())
                )
            }
        } ?: emptyList()

        val journalEntries = root.optJSONArray("journalEntries")?.let { arr ->
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                JournalEntryEntity(
                    dayNumber = o.getInt("dayNumber"),
                    wins = o.optString("wins", ""),
                    blockers = o.optString("blockers", ""),
                    energyRating = o.optInt("energyRating", 0),
                    tomorrowStep = o.optString("tomorrowStep", ""),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            }
        } ?: emptyList()

        val settings = root.optJSONObject("settings")?.let { o ->
            AppSettingsEntity(
                id = 1,
                languageCode = o.optString("languageCode", "ar"),
                challengeStartEpochDay = o.getLong("challengeStartEpochDay"),
                themeMode = o.optString("themeMode", "BLACK"),
                notifyStudySessions = o.optBoolean("notifyStudySessions", false),
                studyReminderHour = o.optInt("studyReminderHour", 9),
                studyReminderMinute = o.optInt("studyReminderMinute", 0),
                notifyUnfinishedTasks = o.optBoolean("notifyUnfinishedTasks", false),
                tasksReminderHour = o.optInt("tasksReminderHour", 18),
                tasksReminderMinute = o.optInt("tasksReminderMinute", 0),
                notifyBedtime = o.optBoolean("notifyBedtime", false),
                bedtimeHour = o.optInt("bedtimeHour", 22),
                bedtimeMinute = o.optInt("bedtimeMinute", 30),
                defaultPomodoroMinutes = o.optInt("defaultPomodoroMinutes", 25),
                defaultDeepMinutes = o.optInt("defaultDeepMinutes", 50)
            )
        }

        return BackupPayload(
            subjects = subjects,
            subjectItems = subjectItems,
            mistakes = mistakes,
            studyBlocks = studyBlocks,
            tasks = tasks,
            focusSessions = focusSessions,
            journalEntries = journalEntries,
            timerState = null,
            settings = settings
        )
    }
}
