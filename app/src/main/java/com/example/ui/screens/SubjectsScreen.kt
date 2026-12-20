package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.core.data.local.MistakeEntity
import com.example.core.data.local.SubjectEntity
import com.example.core.data.local.SubjectItemEntity
import com.example.core.domain.GradeCalculatorEngine
import com.example.core.localization.LocalAppStrings
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueProgressBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueSurface
import com.example.ui.theme.RescueThemeExtras
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SubjectsScreen(
    state: RescueUiState,
    onSelectTab: (Int) -> Unit,
    onToggleWorkspace: (Long) -> Unit,
    onUpdateSubjectDetails: (SubjectEntity, Int, String, Double) -> Unit,
    onAddSubjectItem: (Long, String, String, String) -> Unit,
    onToggleItemDone: (SubjectItemEntity) -> Unit,
    onDeleteItem: (SubjectItemEntity) -> Unit,
    onAddMistake: (Long?, String, String, String) -> Unit,
    onToggleMistakeReviewed: (MistakeEntity) -> Unit,
    onDeleteMistake: (MistakeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navSubjects,
            subtitle = strings.subjectsSubtitle,
            badge = "${"%.1f".format(Locale.US, state.weightedUnderstandingPercent)}%",
            badgeColor = RescueLime
        )

        // Clean Inline Segmented Tab Switch: Subjects (7) | Mistakes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF111111))
                .border(1.dp, tokens.subtleBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SegmentTabButton(
                label = strings.subjectsTabWorkspaces,
                selected = state.subjectsTabIndex == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f).testTag("tab_subjects_workspaces")
            )
            SegmentTabButton(
                label = "${strings.subjectsTabMistakes} (${state.mistakesPendingReviewCount})",
                selected = state.subjectsTabIndex == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f).testTag("tab_mistake_notebook")
            )
        }

        if (state.subjectsTabIndex == 0) {
            // Individual expandable Subject Workspaces (lessons, exercises, notes, formulas inline!)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.subjects.forEach { subject ->
                    val expanded = state.selectedSubjectWorkspaceId == subject.id
                    SubjectWorkspaceCard(
                        subject = subject,
                        items = state.itemsForSubject(subject.id),
                        expanded = expanded,
                        onToggleExpand = { onToggleWorkspace(subject.id) },
                        onEditMeta = { editingSubject = subject },
                        onAddItem = { cat, title, content -> onAddSubjectItem(subject.id, cat, title, content) },
                        onToggleItemDone = onToggleItemDone,
                        onDeleteItem = onDeleteItem
                    )
                }
            }
        } else {
            MistakeNotebookPanel(
                state = state,
                onAddMistake = onAddMistake,
                onToggleReviewed = onToggleMistakeReviewed,
                onDelete = onDeleteMistake
            )
        }
    }

    editingSubject?.let { subject ->
        EditSubjectDialog(
            subject = subject,
            onDismiss = { editingSubject = null },
            onSave = { understanding, examDate, target ->
                onUpdateSubjectDetails(subject, understanding, examDate, target)
                editingSubject = null
            }
        )
    }
}

@Composable
private fun SegmentTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) RescueLime else Color.Transparent,
        modifier = modifier.height(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color(0xFF0A0F00) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubjectWorkspaceCard(
    subject: SubjectEntity,
    items: List<SubjectItemEntity>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEditMeta: () -> Unit,
    onAddItem: (String, String, String) -> Unit,
    onToggleItemDone: (SubjectItemEntity) -> Unit,
    onDeleteItem: (SubjectItemEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val finalGrade = GradeCalculatorEngine.computeFinalGrade(subject.tdMark, subject.examMark)
    var selectedCategory by remember(subject.id) { mutableStateOf("LESSON") }
    var newTitle by remember(subject.id) { mutableStateOf("") }
    var newContent by remember(subject.id) { mutableStateOf("") }

    val categories = listOf(
        "LESSON" to strings.workspaceLessons,
        "EXERCISE" to strings.workspaceExercises,
        "NOTE" to strings.workspaceNotes,
        "FORMULA" to strings.workspaceFormulas
    )
    val categoryItems = items.filter { it.category == selectedCategory }

    RescueCard(
        shape = RoundedCornerShape(18.dp),
        borderColor = if (expanded) RescueLime.copy(alpha = 0.45f) else tokens.subtleBorder,
        contentPadding = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RescuePill(
                        text = "${strings.coefShort}${subject.coefficient}",
                        tint = if (subject.coefficient >= 4) RescueLime else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                RescueProgressBar(
                    fraction = subject.understandingPercent / 100f,
                    height = 5.dp,
                    activeColor = if (subject.understandingPercent >= 50) RescueLime else Color(0xFFD4D4D4)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${subject.understandingPercent}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                    color = if (subject.understandingPercent >= 50) RescueLime else MaterialTheme.colorScheme.onBackground
                )
                if (finalGrade != null) {
                    Text(
                        text = RescueDateUtils.formatScore(finalGrade),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = tokens.textMuted
                    )
                }
            }
            IconButton(onClick = onEditMeta) {
                Icon(Icons.Outlined.Edit, contentDescription = strings.editLabel, tint = tokens.textMuted, modifier = Modifier.size(18.dp))
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = if (expanded) RescueLime else tokens.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Workspace category tabs (Lessons, Exercises, Notes, Formulas)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { (key, label) ->
                        val active = key == selectedCategory
                        val count = items.count { it.category == key }
                        Surface(
                            onClick = { selectedCategory = key },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) RescueLime else Color(0xFF161616)
                        ) {
                            Text(
                                text = "$label ($count)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color(0xFF0A0F00) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Inline Add Item Form (no extra dialog!)
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = { Text(strings.workspaceItemTitleHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newContent,
                    onValueChange = { newContent = it },
                    placeholder = { Text(strings.workspaceItemContentHint) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddItem(selectedCategory, newTitle, newContent)
                        newTitle = ""
                        newContent = ""
                    },
                    enabled = newTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = RescueLime),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.workspaceAddItem)
                }

                if (categoryItems.isEmpty()) {
                    Text(
                        text = strings.workspaceEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categoryItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF141414))
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleItemDone(item) }) {
                                    Icon(
                                        imageVector = if (item.isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = item.title,
                                        tint = if (item.isDone) RescueLime else tokens.textMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (item.isDone) tokens.textMuted else MaterialTheme.colorScheme.onBackground
                                    )
                                    if (item.content.isNotBlank()) {
                                        Text(
                                            text = item.content,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = strings.deleteLabel, tint = tokens.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeNotebookPanel(
    state: RescueUiState,
    onAddMistake: (Long?, String, String, String) -> Unit,
    onToggleReviewed: (MistakeEntity) -> Unit,
    onDelete: (MistakeEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    var question by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf("") }
    var correction by remember { mutableStateOf("") }
    var subjectId by remember { mutableStateOf<Long?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            Text(strings.mistakesTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(strings.mistakesSubtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SubjectPickerChip(strings.taskNoSubject, tokens.textMuted, subjectId == null) { subjectId = null }
                }
                items(state.subjects) { sub ->
                    SubjectPickerChip(sub.name, RescueLime, subjectId == sub.id) { subjectId = sub.id }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text(strings.mistakeQuestionLabel) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = wrong, onValueChange = { wrong = it }, label = { Text(strings.mistakeWrongLabel) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = correction, onValueChange = { correction = it }, label = { Text(strings.mistakeCorrectionLabel) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    onAddMistake(subjectId, question, wrong, correction)
                    question = ""
                    wrong = ""
                    correction = ""
                },
                enabled = question.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RescueLime),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.mistakesAddButton)
            }
        }

        if (state.mistakes.isEmpty()) {
            Text(strings.mistakesEmpty, style = MaterialTheme.typography.bodyMedium, color = tokens.textMuted)
        } else {
            val subjectMap = state.subjectById
            state.mistakes.forEach { mistake ->
                val sub = mistake.subjectId?.let { subjectMap[it] }
                RescueCard(
                    shape = RoundedCornerShape(16.dp),
                    borderColor = if (mistake.isReviewed) RescueLime.copy(alpha = 0.35f) else tokens.subtleBorder,
                    contentPadding = 14.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleReviewed(mistake) }) {
                            Icon(
                                imageVector = if (mistake.isReviewed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (mistake.isReviewed) RescueLime else tokens.textMuted
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mistake.question, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (sub != null) RescuePill(sub.name, MaterialTheme.colorScheme.onSurfaceVariant)
                                RescuePill(
                                    if (mistake.isReviewed) strings.mistakeReviewedLabel else strings.mistakeNeedsReviewLabel,
                                    if (mistake.isReviewed) RescueLime else Color(0xFFD4D4D4)
                                )
                            }
                        }
                        IconButton(onClick = { onDelete(mistake) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = strings.deleteLabel, tint = tokens.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (mistake.wrongAnswer.isNotBlank() || mistake.correction.isNotBlank()) {
                        HorizontalDivider(color = tokens.subtleBorder, modifier = Modifier.padding(vertical = 8.dp))
                        if (mistake.wrongAnswer.isNotBlank()) {
                            Text("${strings.mistakeWrongLabel}: ${mistake.wrongAnswer}", style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
                        }
                        if (mistake.correction.isNotBlank()) {
                            Text("${strings.mistakeCorrectionLabel}: ${mistake.correction}", style = MaterialTheme.typography.bodySmall, color = RescueLime)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditSubjectDialog(
    subject: SubjectEntity,
    onDismiss: () -> Unit,
    onSave: (Int, String, Double) -> Unit
) {
    val strings = LocalAppStrings.current
    var sliderValue by remember(subject.id) { mutableFloatStateOf(subject.understandingPercent.toFloat()) }
    var examDate by remember(subject.id) { mutableStateOf(subject.examDate) }
    var targetText by remember(subject.id) { mutableStateOf(RescueDateUtils.formatScore(subject.targetScore)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RescueSurface,
        title = { Text("${strings.subjectEditTitle}: ${subject.name}", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.subjectUnderstandingLabel, style = MaterialTheme.typography.labelLarge)
                    Text("${sliderValue.roundToInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = RescueLime)
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = RescueLime, activeTrackColor = RescueLime)
                )
                OutlinedTextField(value = examDate, onValueChange = { examDate = it }, label = { Text(strings.subjectExamDateLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetText, onValueChange = { targetText = it }, label = { Text(strings.subjectTargetLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = GradeCalculatorEngine.parseScoreOrNull(targetText) ?: subject.targetScore
                    onSave(sliderValue.roundToInt(), examDate, parsed)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RescueLime)
            ) { Text(strings.saveLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelLabel) } }
    )
}
