package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.TaskEntity
import com.example.core.localization.LocalAppStrings
import com.example.core.model.TaskFilter
import com.example.core.model.TaskPriority
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescueEmptyStateCard
import com.example.ui.components.RescueMetricSlot
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueAmber
import com.example.ui.theme.RescueCoral
import com.example.ui.theme.RescueIndigo
import com.example.ui.theme.RescueSurface
import com.example.ui.theme.RescueTeal
import com.example.ui.theme.RescueThemeExtras

@Composable
fun TasksScreen(
    state: RescueUiState,
    onSelectFilter: (TaskFilter) -> Unit,
    onSaveTask: (TaskEntity?, Long?, String, TaskPriority, Int, Long, String) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onReschedule: (TaskEntity, Long) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val today = state.todayEpochDay
    val subjectMap = state.subjectById

    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val filteredTasks = when (state.selectedTaskFilter) {
        TaskFilter.ALL -> state.tasks
        TaskFilter.TODAY -> state.tasks.filter { it.dueDateEpochDay == today && !it.isCompleted }
        TaskFilter.OVERDUE -> state.overdueTasks
        TaskFilter.CRITICAL -> state.tasks.filter { it.priority == TaskPriority.CRITICAL.code && !it.isCompleted }
        TaskFilter.DONE -> state.tasks.filter { it.isCompleted }
    }

    val overdueInView = filteredTasks.filter { !it.isCompleted && it.dueDateEpochDay < today }
    val todayInView = filteredTasks.filter { !it.isCompleted && it.dueDateEpochDay == today }
    val upcomingInView = filteredTasks.filter { !it.isCompleted && it.dueDateEpochDay > today }
    val completedInView = filteredTasks.filter { it.isCompleted }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navTasks,
            subtitle = strings.tasksSubtitle,
            badge = "${state.totalCompletedTasks} / ${state.tasks.size}",
            badgeColor = RescueTeal
        )

        // Add Task Action Button
        Button(
            onClick = { showAddDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = RescueTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("add_task_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = strings.taskAddButton, style = MaterialTheme.typography.titleSmall)
        }

        // Real Task Counts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RescueMetricSlot(
                label = strings.tasksSummaryTotal,
                value = state.tasks.size.toString(),
                hint = strings.filterAll,
                icon = Icons.Outlined.Layers,
                accentColor = RescueIndigo,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.tasksSummaryToday,
                value = state.todayTasks.size.toString(),
                hint = RescueDateUtils.formatShortDate(today),
                icon = Icons.Outlined.Today,
                accentColor = RescueTeal,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.tasksSummaryOverdue,
                value = state.overdueTasks.size.toString(),
                hint = strings.taskOverdueBadge,
                icon = Icons.Outlined.PriorityHigh,
                accentColor = if (state.overdueTasks.isNotEmpty()) RescueCoral else tokens.textMuted,
                modifier = Modifier.weight(1f)
            )
        }

        // Filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(TaskFilter.entries) { filter ->
                val isSelected = filter == state.selectedTaskFilter
                val accent = if (filter == TaskFilter.OVERDUE && state.overdueTasks.isNotEmpty()) RescueCoral else RescueTeal
                Surface(
                    onClick = { onSelectFilter(filter) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.16f) else Color(0xFF141414),
                    border = BorderStroke(1.dp, if (isSelected) accent else tokens.subtleBorder),
                    modifier = Modifier.testTag(filter.testTag)
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter.label(strings),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (filteredTasks.isEmpty()) {
            RescueEmptyStateCard(
                icon = Icons.Outlined.Inbox,
                title = strings.tasksEmptyTitle,
                body = strings.tasksEmptyBody,
                badgeText = state.selectedTaskFilter.label(strings),
                accentColor = RescueTeal
            )
        } else {
            if (overdueInView.isNotEmpty()) {
                TaskGroupBlock(
                    title = "${strings.tasksOverdueSection} (${overdueInView.size})",
                    accent = RescueCoral,
                    tasks = overdueInView,
                    subjectMap = subjectMap,
                    todayEpochDay = today,
                    onToggleComplete = onToggleComplete,
                    onEdit = { editingTask = it },
                    onReschedule = onReschedule,
                    onDelete = onDeleteTask
                )
            }
            if (todayInView.isNotEmpty()) {
                TaskGroupBlock(
                    title = "${strings.tasksTodaySection} (${todayInView.size})",
                    accent = RescueTeal,
                    tasks = todayInView,
                    subjectMap = subjectMap,
                    todayEpochDay = today,
                    onToggleComplete = onToggleComplete,
                    onEdit = { editingTask = it },
                    onReschedule = onReschedule,
                    onDelete = onDeleteTask
                )
            }
            if (upcomingInView.isNotEmpty()) {
                TaskGroupBlock(
                    title = "${strings.tasksUpcomingSection} (${upcomingInView.size})",
                    accent = RescueAmber,
                    tasks = upcomingInView,
                    subjectMap = subjectMap,
                    todayEpochDay = today,
                    onToggleComplete = onToggleComplete,
                    onEdit = { editingTask = it },
                    onReschedule = onReschedule,
                    onDelete = onDeleteTask
                )
            }
            if (completedInView.isNotEmpty()) {
                TaskGroupBlock(
                    title = "${strings.tasksCompletedSection} (${completedInView.size})",
                    accent = RescueIndigo,
                    tasks = completedInView,
                    subjectMap = subjectMap,
                    todayEpochDay = today,
                    onToggleComplete = onToggleComplete,
                    onEdit = { editingTask = it },
                    onReschedule = onReschedule,
                    onDelete = onDeleteTask
                )
            }
        }
    }

    if (showAddDialog || editingTask != null) {
        TaskEditorDialog(
            existing = editingTask,
            subjects = state.subjects,
            todayEpochDay = today,
            onDismiss = {
                showAddDialog = false
                editingTask = null
            },
            onSave = { subjectId, title, priority, duration, dueDate, notes ->
                onSaveTask(editingTask, subjectId, title, priority, duration, dueDate, notes)
                showAddDialog = false
                editingTask = null
            }
        )
    }
}

@Composable
private fun TaskGroupBlock(
    title: String,
    accent: Color,
    tasks: List<TaskEntity>,
    subjectMap: Map<Long, SubjectEntity>,
    todayEpochDay: Long,
    onToggleComplete: (TaskEntity) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onReschedule: (TaskEntity, Long) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RescueSectionHeader(
            title = title,
            accentColor = accent
        )
        tasks.forEach { task ->
            TaskItemCard(
                task = task,
                subject = task.subjectId?.let { subjectMap[it] },
                todayEpochDay = todayEpochDay,
                onToggleComplete = { onToggleComplete(task) },
                onEdit = { onEdit(task) },
                onReschedule = { day -> onReschedule(task, day) },
                onDelete = { onDelete(task) }
            )
        }
    }
}

@Composable
private fun TaskItemCard(
    task: TaskEntity,
    subject: SubjectEntity?,
    todayEpochDay: Long,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onReschedule: (Long) -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val priority = TaskPriority.fromCode(task.priority)
    val priorityColor = when (priority) {
        TaskPriority.CRITICAL -> RescueCoral
        TaskPriority.HIGH -> RescueAmber
        TaskPriority.NORMAL -> RescueTeal
    }
    val isOverdue = !task.isCompleted && task.dueDateEpochDay < todayEpochDay

    RescueCard(
        shape = RoundedCornerShape(18.dp),
        borderColor = when {
            task.isCompleted -> tokens.subtleBorder
            isOverdue -> RescueCoral.copy(alpha = 0.45f)
            else -> priorityColor.copy(alpha = 0.25f)
        },
        contentPadding = 14.dp,
        testTag = "task_item_${task.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.testTag("toggle_task_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = task.title,
                    tint = if (task.isCompleted) RescueTeal else priorityColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (task.isCompleted) tokens.textMuted else MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RescuePill(text = priority.label(strings), tint = priorityColor)
                    if (subject != null) {
                        RescuePill(text = subject.name, tint = if (subject.coefficient >= 3) RescueTeal else Color(0xFFD4D4D4))
                    }
                    Text(
                        text = "${task.durationMinutes}${strings.minutesShort}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = tokens.textMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = if (isOverdue) RescueCoral else tokens.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = RescueDateUtils.formatShortDate(task.dueDateEpochDay) +
                            if (isOverdue) " · ${strings.taskOverdueBadge}"
                            else if (task.dueDateEpochDay == todayEpochDay) " · ${strings.taskTodayBadge}"
                            else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) RescueCoral else tokens.textMuted
                    )
                }
                if (task.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_task_${task.id}")) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.editLabel, tint = tokens.textMuted, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_task_${task.id}")) {
                    Icon(Icons.Outlined.Delete, contentDescription = strings.deleteLabel, tint = RescueCoral.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
            }
        }

        // Quick reschedule buttons for incomplete tasks
        if (!task.isCompleted) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A0A0A))
                    .border(1.dp, tokens.subtleBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventRepeat,
                    contentDescription = null,
                    tint = tokens.textMuted,
                    modifier = Modifier.size(15.dp)
                )
                TextButton(onClick = { onReschedule(todayEpochDay) }) {
                    Text(strings.taskRescheduleToday, style = MaterialTheme.typography.labelMedium, color = RescueTeal)
                }
                TextButton(onClick = { onReschedule(todayEpochDay + 1) }) {
                    Text(strings.taskRescheduleTomorrow, style = MaterialTheme.typography.labelMedium, color = RescueAmber)
                }
                TextButton(onClick = { onReschedule(todayEpochDay + 2) }) {
                    Text(strings.taskReschedulePlusTwo, style = MaterialTheme.typography.labelMedium, color = RescueIndigo)
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    existing: TaskEntity?,
    subjects: List<SubjectEntity>,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (Long?, String, TaskPriority, Int, Long, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var selectedSubjectId by remember(existing?.id) { mutableStateOf(existing?.subjectId) }
    var selectedPriority by remember(existing?.id) {
        mutableStateOf(existing?.let { TaskPriority.fromCode(it.priority) } ?: TaskPriority.HIGH)
    }
    var durationText by remember(existing?.id) { mutableStateOf((existing?.durationMinutes ?: 60).toString()) }
    var selectedEpochDay by remember(existing?.id) { mutableLongStateOf(existing?.dueDateEpochDay ?: todayEpochDay) }
    var notes by remember(existing?.id) { mutableStateOf(existing?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RescueSurface,
        title = {
            Text(
                text = if (existing == null) strings.taskNewTitle else strings.taskEditTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.taskTitleLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )

                Text(strings.taskSubjectLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        SubjectPickerChip(
                            label = strings.taskNoSubject,
                            color = RescueThemeExtras.tokens.textMuted,
                            selected = selectedSubjectId == null,
                            onClick = { selectedSubjectId = null }
                        )
                    }
                    items(subjects) { subject ->
                        SubjectPickerChip(
                            label = subject.name,
                            color = if (subject.coefficient >= 3) RescueTeal else Color(0xFFD4D4D4),
                            selected = selectedSubjectId == subject.id,
                            onClick = { selectedSubjectId = subject.id }
                        )
                    }
                }

                Text(strings.taskPriorityLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { priority ->
                        val color = when (priority) {
                            TaskPriority.CRITICAL -> RescueCoral
                            TaskPriority.HIGH -> RescueAmber
                            TaskPriority.NORMAL -> RescueTeal
                        }
                        SubjectPickerChip(
                            label = priority.label(strings),
                            color = color,
                            selected = selectedPriority == priority,
                            onClick = { selectedPriority = priority }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it },
                        label = { Text(strings.taskDurationLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "${strings.taskDateLabel}: ${RescueDateUtils.formatShortDate(selectedEpochDay)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((0..11).toList()) { offset ->
                        val dayEpoch = todayEpochDay + offset
                        SubjectPickerChip(
                            label = when (offset) {
                                0 -> strings.taskRescheduleToday
                                1 -> strings.taskRescheduleTomorrow
                                else -> RescueDateUtils.formatShortDate(dayEpoch)
                            },
                            color = RescueTeal,
                            selected = selectedEpochDay == dayEpoch,
                            onClick = { selectedEpochDay = dayEpoch }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.taskNotesLabel) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val duration = durationText.toIntOrNull() ?: 60
                    onSave(selectedSubjectId, title, selectedPriority, duration, selectedEpochDay, notes)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RescueTeal),
                modifier = Modifier.testTag("save_task_button")
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelLabel)
            }
        }
    )
}
