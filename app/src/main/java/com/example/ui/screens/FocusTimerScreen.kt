package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.local.FocusSessionEntity
import com.example.core.localization.LocalAppStrings
import com.example.core.model.TimerMode
import com.example.core.model.TimerPhase
import com.example.core.model.TimerStatus
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescueFoundationNotice
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueAmber
import com.example.ui.theme.RescueCoral
import com.example.ui.theme.RescueIndigo
import com.example.ui.theme.RescueTeal
import com.example.ui.theme.RescueThemeExtras
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusTimerScreen(
    state: RescueUiState,
    onSelectMode: (TimerMode) -> Unit,
    onUpdateCustomDurations: (Int, Int) -> Unit,
    onSelectSubject: (Long?) -> Unit,
    onSelectTask: (Long?) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onEndAndSave: () -> Unit,
    onSwitchPhase: (TimerPhase) -> Unit,
    onDeleteSession: (FocusSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val snapshot = state.computeTimerSnapshot()
    val subjectMap = state.subjectById
    val taskMap = state.taskById

    val modeAccent = when {
        snapshot.phase == TimerPhase.BREAK -> Color(0xFFD4D4D4)
        snapshot.mode == TimerMode.POMODORO -> RescueTeal
        snapshot.mode == TimerMode.DEEP_WORK -> RescueTeal
        snapshot.mode == TimerMode.CUSTOM -> Color(0xFFFFFFFF)
        else -> RescueTeal
    }

    val statusText = when (snapshot.status) {
        TimerStatus.IDLE -> strings.timerStatusIdle
        TimerStatus.RUNNING -> strings.timerStatusRunning
        TimerStatus.PAUSED -> strings.timerStatusPaused
    }

    var customFocusText by remember(snapshot.customFocusMinutes) {
        mutableStateOf(snapshot.customFocusMinutes.toString())
    }
    var customBreakText by remember(snapshot.customBreakMinutes) {
        mutableStateOf(snapshot.customBreakMinutes.toString())
    }

    val incompleteTasks = state.tasks.filter { !it.isCompleted }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navFocusTimer,
            subtitle = strings.timerSubtitle,
            badge = statusText,
            badgeColor = modeAccent
        )

        // Mode Tabs (Pomodoro, Deep Work, Custom, Stopwatch)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(TimerMode.entries) { mode ->
                val isSelected = mode == snapshot.mode
                Surface(
                    onClick = { onSelectMode(mode) },
                    enabled = snapshot.status != TimerStatus.RUNNING || isSelected,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) modeAccent.copy(alpha = 0.16f) else Color(0xFF141414),
                    border = BorderStroke(1.dp, if (isSelected) modeAccent else tokens.subtleBorder),
                    modifier = Modifier.testTag(mode.testTag)
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label(strings),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) modeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Custom timer duration editors when Custom mode is selected and idle
        if (snapshot.mode == TimerMode.CUSTOM && snapshot.status == TimerStatus.IDLE) {
            RescueCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = customFocusText,
                        onValueChange = { raw ->
                            customFocusText = raw
                            raw.toIntOrNull()?.let { f ->
                                val b = customBreakText.toIntOrNull() ?: snapshot.customBreakMinutes
                                onUpdateCustomDurations(f, b)
                            }
                        },
                        label = { Text(strings.timerCustomFocusMin) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customBreakText,
                        onValueChange = { raw ->
                            customBreakText = raw
                            raw.toIntOrNull()?.let { b ->
                                val f = customFocusText.toIntOrNull() ?: snapshot.customFocusMinutes
                                onUpdateCustomDurations(f, b)
                            }
                        },
                        label = { Text(strings.timerCustomBreakMin) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Centerpiece Live Timer Dial
        RescueCard(
            shape = RoundedCornerShape(26.dp),
            borderColor = modeAccent.copy(alpha = 0.28f),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF141414), Color(0xFF0A0A0A))
            ),
            contentPadding = 24.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 12.dp.toPx()
                        val inset = strokePx + 14.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = (size.minDimension / 2f) - 4.dp.toPx()

                        for (i in 0 until 12) {
                            val angleRad = Math.toRadians((i * 30.0) - 90.0)
                            drawLine(
                                color = modeAccent.copy(alpha = if (i % 3 == 0) 0.72f else 0.28f),
                                start = Offset(
                                    center.x + (outerRadius - 10.dp.toPx()) * cos(angleRad).toFloat(),
                                    center.y + (outerRadius - 10.dp.toPx()) * sin(angleRad).toFloat()
                                ),
                                end = Offset(
                                    center.x + outerRadius * cos(angleRad).toFloat(),
                                    center.y + outerRadius * sin(angleRad).toFloat()
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        drawArc(
                            color = Color(0xFF242424),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        drawArc(
                            color = modeAccent,
                            startAngle = -90f,
                            sweepAngle = 360f * snapshot.progressFraction.coerceIn(0f, 1f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RescuePill(
                            text = if (snapshot.phase == TimerPhase.BREAK) strings.timerPhaseBreak else strings.timerPhaseFocus,
                            tint = modeAccent,
                            dotVisible = snapshot.status == TimerStatus.RUNNING
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = RescueDateUtils.formatClock(snapshot.displaySeconds),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("timer_clock_text")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.timerAccumulatedFocus}: ${RescueDateUtils.formatClock(snapshot.actualFocusSeconds)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = RescueTeal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Primary Controls: Start/Resume/Pause + Reset + End & Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (snapshot.status == TimerStatus.RUNNING) {
                        Button(
                            onClick = onPause,
                            colors = ButtonDefaults.buttonColors(containerColor = RescueAmber),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(50.dp)
                                .testTag("timer_pause_button")
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.timerPause)
                        }
                    } else {
                        Button(
                            onClick = onStartOrResume,
                            colors = ButtonDefaults.buttonColors(containerColor = modeAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(50.dp)
                                .testTag("timer_start_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (snapshot.status == TimerStatus.PAUSED) strings.timerResume else strings.timerStart)
                        }
                    }

                    OutlinedButton(
                        onClick = onReset,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, tokens.subtleBorder),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .testTag("timer_reset_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.timerReset, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onEndAndSave,
                        enabled = snapshot.actualFocusSeconds > 0L || snapshot.status != TimerStatus.IDLE,
                        colors = ButtonDefaults.buttonColors(containerColor = RescueTeal.copy(alpha = 0.22f), contentColor = RescueTeal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("timer_end_save_button")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.timerEndSave)
                    }

                    if (snapshot.mode != TimerMode.STOPWATCH) {
                        val nextPhase = if (snapshot.phase == TimerPhase.FOCUS) TimerPhase.BREAK else TimerPhase.FOCUS
                        OutlinedButton(
                            onClick = { onSwitchPhase(nextPhase) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, tokens.subtleBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("timer_switch_phase_button")
                        ) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (nextPhase == TimerPhase.BREAK) strings.timerSkipToBreak else strings.timerSkipToFocus,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Subject & Task selectors
        RescueCard(shape = RoundedCornerShape(20.dp), contentPadding = 16.dp) {
            Text(
                text = strings.timerLinkedSubjectLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SubjectPickerChip(
                        label = strings.timerNotLinked,
                        color = tokens.textMuted,
                        selected = snapshot.selectedSubjectId == null,
                        onClick = { onSelectSubject(null) }
                    )
                }
                items(state.subjects) { subject ->
                    SubjectPickerChip(
                        label = subject.name,
                        color = if (subject.coefficient >= 3) RescueTeal else Color(0xFFD4D4D4),
                        selected = snapshot.selectedSubjectId == subject.id,
                        onClick = { onSelectSubject(subject.id) }
                    )
                }
            }

            if (incompleteTasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = strings.timerLinkedTaskLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        SubjectPickerChip(
                            label = strings.timerNotLinked,
                            color = tokens.textMuted,
                            selected = snapshot.selectedTaskId == null,
                            onClick = { onSelectTask(null) }
                        )
                    }
                    items(incompleteTasks) { task ->
                        SubjectPickerChip(
                            label = task.title,
                            color = RescueAmber,
                            selected = snapshot.selectedTaskId == task.id,
                            onClick = { onSelectTask(task.id) }
                        )
                    }
                }
            }
        }

        // Session History
        RescueCard(shape = RoundedCornerShape(22.dp)) {
            RescueSectionHeader(
                title = "${strings.timerSessionsTitle} (${state.focusSessions.size})",
                icon = Icons.Outlined.History,
                accentColor = RescueAmber,
                trailing = {
                    RescuePill(
                        text = "${RescueDateUtils.formatHoursDecimal(state.totalFocusedSeconds)} ${strings.hoursShort}",
                        tint = RescueTeal
                    )
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (state.focusSessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0A0A))
                        .border(1.dp, tokens.subtleBorder, RoundedCornerShape(14.dp))
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.timerSessionsEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.focusSessions.take(20).forEach { session ->
                        val subject = session.subjectId?.let { subjectMap[it] }
                        val task = session.taskId?.let { taskMap[it] }
                        val modeLabel = TimerMode.fromCode(session.mode).label(strings)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0A0A0A))
                                .border(1.dp, tokens.subtleBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject?.name ?: modeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (subject != null && subject.coefficient >= 3) RescueTeal else MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOfNotNull(
                                        modeLabel,
                                        task?.title,
                                        RescueDateUtils.formatShortDate(session.sessionEpochDay) + " " + RescueDateUtils.formatTimeOfDay(session.endedAtMillis)
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            RescuePill(
                                text = RescueDateUtils.formatClock(session.actualFocusSeconds),
                                tint = RescueTeal
                            )
                            IconButton(
                                onClick = { onDeleteSession(session) },
                                modifier = Modifier.testTag("delete_session_${session.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = strings.deleteLabel,
                                    tint = RescueCoral.copy(alpha = 0.75f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        RescueFoundationNotice(
            text = strings.timerPersistedHint,
            icon = Icons.Outlined.Info
        )
    }
}
