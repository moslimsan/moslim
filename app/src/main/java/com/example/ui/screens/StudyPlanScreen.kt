package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.local.StudyBlockEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.localization.LocalAppStrings
import com.example.core.model.DailyBlockSlot
import com.example.core.model.SprintPhase
import com.example.core.state.RescueUiState
import com.example.ui.components.RescueCard
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueAmber
import com.example.ui.theme.RescueIndigo
import com.example.ui.theme.RescueSurface
import com.example.ui.theme.RescueTeal
import com.example.ui.theme.RescueThemeExtras

@Composable
fun StudyPlanScreen(
    state: RescueUiState,
    onSelectDay: (Int) -> Unit,
    onToggleBlockDone: (StudyBlockEntity) -> Unit,
    onSaveBlock: (StudyBlockEntity, Long?, String, Int, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val activeDay = state.selectedPlanDay
    val activePhase = SprintPhase.forDay(activeDay)
    val activeAccent = phaseAccentColor(activePhase)
    val blocks = state.blocksForDay(activeDay)
    val totalMinutes = blocks.sumOf { it.durationMinutes }
    val doneCount = blocks.count { it.isCompleted }
    val subjectMap = state.subjectById

    var editingBlock by remember { mutableStateOf<StudyBlockEntity?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navStudyPlan,
            subtitle = strings.studyPlanSubtitle,
            badge = "${strings.dayPrefix} $activeDay / 12",
            badgeColor = activeAccent
        )

        // Day 1–12 Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items((1..state.missionConfig.totalDays).toList()) { day ->
                val isSelected = day == activeDay
                val dayAccent = phaseAccentColor(SprintPhase.forDay(day))
                val dayDone = state.blocksForDay(day).count { it.isCompleted }
                Surface(
                    onClick = { onSelectDay(day) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) dayAccent.copy(alpha = 0.18f) else Color(0xFF141414),
                    border = BorderStroke(1.dp, if (isSelected) dayAccent else tokens.subtleBorder),
                    modifier = Modifier.testTag("plan_day_chip_$day")
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (dayDone == 4) RescueTeal else dayAccent)
                        )
                        Text(
                            text = "${strings.dayPrefix} $day",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (dayDone > 0) {
                            Text(
                                text = "$dayDone/4",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = RescueTeal
                            )
                        }
                    }
                }
            }
        }

        // Daily summary bar
        RescueSectionHeader(
            title = "${strings.dayPrefix} $activeDay · ${activePhase.title(strings)}",
            subtitle = "${strings.planDailyTotalLabel}: $totalMinutes ${strings.minutesShort} · $doneCount / ${blocks.size} ${strings.dashboardDayBlocksDone}",
            icon = Icons.Outlined.CalendarMonth,
            accentColor = activeAccent
        )

        // Editable 4 Daily Sessions (90, 90, 60, 60 min defaults)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            blocks.forEach { block ->
                val slotMeta = DailyBlockSlot.fromIndex(block.slotIndex)
                val assignedSubject = block.subjectId?.let { subjectMap[it] }
                val blockAccent = if (assignedSubject != null && assignedSubject.coefficient >= 3) RescueTeal else when (block.slotIndex) {
                    0 -> RescueTeal
                    1 -> RescueAmber
                    2 -> RescueIndigo
                    else -> Color(0xFFD4D4D4)
                }

                RescueCard(
                    shape = RoundedCornerShape(20.dp),
                    borderColor = if (block.isCompleted) RescueTeal.copy(alpha = 0.45f) else blockAccent.copy(alpha = 0.25f),
                    contentPadding = 16.dp,
                    onClick = { editingBlock = block },
                    testTag = "study_block_${block.dayNumber}_${block.slotIndex}"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { onToggleBlockDone(block) },
                            modifier = Modifier.testTag("toggle_block_${block.dayNumber}_${block.slotIndex}")
                        ) {
                            Icon(
                                imageVector = if (block.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = strings.planMarkDone,
                                tint = if (block.isCompleted) RescueTeal else tokens.textMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slotMeta.label(strings),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = if (block.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (block.isCompleted) tokens.textMuted else MaterialTheme.colorScheme.onBackground
                                )
                                RescuePill(
                                    text = "${block.durationMinutes} ${strings.minutesShort}",
                                    tint = blockAccent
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
                                    tint = tokens.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = slotMeta.windowLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = tokens.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (assignedSubject != null) {
                                RescuePill(text = assignedSubject.name, tint = blockAccent, dotVisible = true)
                            } else {
                                Text(
                                    text = strings.planBlockUnassigned,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.textMuted
                                )
                            }
                            if (block.title.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = block.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            } else {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.planBlockEmptyDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textMuted
                                )
                            }
                            if (block.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = block.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { editingBlock = block },
                            modifier = Modifier.testTag("edit_block_${block.dayNumber}_${block.slotIndex}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = strings.editLabel,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    editingBlock?.let { block ->
        EditStudyBlockDialog(
            block = block,
            subjects = state.subjects,
            onDismiss = { editingBlock = null },
            onSave = { subjectId, title, duration, notes, completed ->
                onSaveBlock(block, subjectId, title, duration, notes, completed)
                editingBlock = null
            }
        )
    }
}

@Composable
private fun EditStudyBlockDialog(
    block: StudyBlockEntity,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (Long?, String, Int, String, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val slotMeta = DailyBlockSlot.fromIndex(block.slotIndex)

    var selectedSubjectId by remember(block.id) { mutableStateOf(block.subjectId) }
    var title by remember(block.id) { mutableStateOf(block.title) }
    var durationText by remember(block.id) { mutableStateOf(block.durationMinutes.toString()) }
    var notes by remember(block.id) { mutableStateOf(block.notes) }
    var isCompleted by remember(block.id) { mutableStateOf(block.isCompleted) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RescueSurface,
        title = {
            Text(
                text = "${strings.planBlockEditTitle} (${strings.dayPrefix} ${block.dayNumber} · ${slotMeta.label(strings)})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.taskSubjectLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.planBlockTopicLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text(strings.planBlockDurationLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.planBlockNotesLabel) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isCompleted = !isCompleted }
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { isCompleted = it },
                        colors = CheckboxDefaults.colors(checkedColor = RescueTeal)
                    )
                    Text(
                        text = strings.planCompletedLabel,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val minutes = durationText.toIntOrNull() ?: block.durationMinutes
                    onSave(selectedSubjectId, title, minutes, notes, isCompleted)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RescueTeal),
                modifier = Modifier.testTag("save_study_block_button")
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

@Composable
fun SubjectPickerChip(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color.copy(alpha = 0.20f) else Color(0xFF121212),
        border = BorderStroke(1.dp, if (selected) color else RescueThemeExtras.tokens.subtleBorder)
    ) {
        Box(
            modifier = Modifier
                .height(40.dp)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
