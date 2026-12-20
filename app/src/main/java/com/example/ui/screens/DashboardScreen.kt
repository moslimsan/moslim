package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.local.TaskEntity
import com.example.core.localization.LocalAppStrings
import com.example.core.model.RescueSection
import com.example.core.model.SprintPhase
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescueExpandableSection
import com.example.ui.components.RescueMetricSlot
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueProgressBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueThemeExtras
import java.util.Locale

@Composable
fun DashboardScreen(
    state: RescueUiState,
    onSelectDay: (Int) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onOpenSubject: (Long) -> Unit,
    onNavigate: (RescueSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens

    val weightedPct = state.weightedUnderstandingPercent
    val focusedHours = RescueDateUtils.formatHoursDecimal(state.totalFocusedSeconds)
    val todayTotal = state.allTodayTasks.size
    val todayDone = state.todayCompletedCount
    val streaks = state.streaks

    var scheduleExpanded by remember { mutableStateOf(false) }
    var subjectsExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        // Minimal Pure-Black Hero Banner with redesigned lime emblem
        RescueCard(
            shape = RoundedCornerShape(22.dp),
            borderColor = RescueLime.copy(alpha = 0.25f),
            contentPadding = 18.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_rescue_badge),
                    contentDescription = strings.brandLogoDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.dashboardHeroTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = strings.dashboardHeroBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.kpiWeightedProgress} · ${strings.dayPrefix} ${state.challengeDay}/12",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${"%.1f".format(Locale.US, weightedPct)}%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RescueLime
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            RescueProgressBar(fraction = (weightedPct / 100.0).toFloat(), height = 8.dp)
        }

        // Focused 2x2 Essential Metrics (zero clutter)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RescueMetricSlot(
                label = strings.kpiFocusedHours,
                value = "$focusedHours ${strings.hoursShort}",
                hint = "${state.focusSessions.size} sessions",
                icon = Icons.Outlined.Timer,
                accentColor = RescueLime,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.dashboardStreakLabel,
                value = "${streaks.currentStreakDays}${strings.dashboardDaysShort}",
                hint = "${strings.dashboardBestStreakLabel}: ${streaks.bestStreakDays}${strings.dashboardDaysShort}",
                icon = Icons.Outlined.LocalFireDepartment,
                accentColor = if (streaks.currentStreakDays > 0) RescueLime else tokens.textMuted,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RescueMetricSlot(
                label = strings.kpiDailyCompletion,
                value = "$todayDone / $todayTotal",
                hint = if (todayTotal > 0) "${((todayDone * 100f) / todayTotal).toInt()}%" else strings.kpiNoTasksToday,
                icon = Icons.Outlined.CheckCircle,
                accentColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.kpiRemainingDays,
                value = "${state.remainingDays}",
                hint = "${strings.dayPrefix} ${state.challengeDay} / 12",
                icon = Icons.Outlined.CalendarMonth,
                accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }

        // Overdue Alert (shown only when real overdue tasks exist)
        if (state.overdueTasks.isNotEmpty()) {
            RescueCard(
                shape = RoundedCornerShape(14.dp),
                borderColor = Color.White.copy(alpha = 0.45f),
                contentPadding = 12.dp,
                onClick = { onNavigate(RescueSection.TASKS) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = RescueLime, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${state.overdueTasks.size} ${strings.dashboardOverdueAlert}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = RescueLime, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Today's Priority Tasks (inline interactive checklist)
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.dashboardTodayFocusTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    onClick = { onNavigate(RescueSection.TASKS) },
                    color = Color.Transparent,
                    modifier = Modifier.testTag("dashboard_open_tasks")
                ) {
                    Text(
                        text = strings.navTasks,
                        style = MaterialTheme.typography.labelLarge,
                        color = RescueLime,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (state.todayTasks.isEmpty()) {
                Text(
                    text = strings.kpiNoTasksToday,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.todayTasks.take(4).forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0B0B0B))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onToggleTask(task) }) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = task.title,
                                    tint = if (task.isCompleted) RescueLime else tokens.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${task.durationMinutes}${strings.minutesShort}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = tokens.textMuted
                            )
                        }
                    }
                }
            }
        }

        // Quick Primary Actions
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = { onNavigate(RescueSection.FOCUS_TIMER) },
                shape = RoundedCornerShape(14.dp),
                color = RescueLime,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("dashboard_quick_timer")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, tint = Color(0xFF0A0F00), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.navFocusTimer, style = MaterialTheme.typography.labelLarge, color = Color(0xFF0A0F00))
                }
            }
            Surface(
                onClick = { onNavigate(RescueSection.GRADE_CALCULATOR) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, tokens.subtleBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("dashboard_quick_grades")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.navGradeCalculator, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        // Expandable 7 Subjects Progress Section
        RescueExpandableSection(
            title = strings.dashboardSubjectsTitle,
            subtitle = strings.dashboardSubjectsSubtitle,
            icon = Icons.Outlined.MenuBook,
            expanded = subjectsExpanded,
            onToggle = { subjectsExpanded = !subjectsExpanded },
            trailingBadge = "${state.subjects.size}"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.subjects.forEach { subject ->
                    val isHighCoef = subject.coefficient >= 4
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0B0B0B))
                            .clickable { onOpenSubject(subject.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isHighCoef) RescueLime else Color(0xFF666666))
                                )
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.coefShort}${subject.coefficient}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = tokens.textMuted
                                )
                            }
                            Text(
                                text = "${subject.understandingPercent}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (subject.understandingPercent >= 50) RescueLime else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        RescueProgressBar(
                            fraction = subject.understandingPercent / 100f,
                            height = 5.dp,
                            activeColor = if (subject.understandingPercent >= 50) RescueLime else Color(0xFFD4D4D4)
                        )
                    }
                }
            }
        }

        // Expandable 12-Day Compact Schedule Strip
        RescueExpandableSection(
            title = strings.dashboardTimelineTitle,
            subtitle = strings.dashboardTimelineSubtitle,
            icon = Icons.Outlined.CalendarMonth,
            expanded = scheduleExpanded,
            onToggle = { scheduleExpanded = !scheduleExpanded },
            trailingBadge = "${state.totalCompletedBlocks}/48"
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items((1..state.missionConfig.totalDays).toList()) { day ->
                    val isToday = day == state.challengeDay
                    val doneBlocks = state.blocksForDay(day).count { it.isCompleted }
                    Surface(
                        onClick = {
                            onSelectDay(day)
                            onNavigate(RescueSection.STUDY_PLAN)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isToday) RescueLime.copy(alpha = 0.16f) else Color(0xFF0B0B0B),
                        border = BorderStroke(
                            1.dp,
                            if (isToday) RescueLime else tokens.subtleBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .width(52.dp)
                                .height(60.dp)
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = day.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isToday) RescueLime else MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "$doneBlocks/4",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (doneBlocks == 4) RescueLime else tokens.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

fun phaseAccentColor(phase: SprintPhase): Color = when (phase) {
    SprintPhase.FOUNDATION -> Color(0xFFA3A3A3)
    SprintPhase.CORE_COVERAGE -> RescueLime
    SprintPhase.PRACTICE -> Color(0xFFFFFFFF)
    SprintPhase.FINAL_REVISION -> RescueLime
}
