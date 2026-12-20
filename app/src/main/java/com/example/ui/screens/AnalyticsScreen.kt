package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.domain.GradeCalculatorEngine
import com.example.core.localization.LocalAppStrings
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescueMetricSlot
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueProgressBar
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueThemeExtras
import java.util.Locale

@Composable
fun AnalyticsScreen(
    state: RescueUiState,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens

    val dailySeconds = (1..12).map { state.focusedSecondsForChallengeDay(it) }
    val maxDaySeconds = (dailySeconds.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val gradesList = state.subjects.map { it to GradeCalculatorEngine.computeFinalGrade(it.tdMark, it.examMark) }
    val hasAnyGrade = gradesList.any { it.second != null }
    val streaks = state.streaks
    val milestones = state.milestones
    val unlockedCount = milestones.count { it.unlocked }
    val taskRatio = if (state.tasks.isNotEmpty()) state.totalCompletedTasks.toFloat() / state.tasks.size else 0f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navAnalytics,
            subtitle = strings.analyticsSubtitle,
            badge = "${RescueDateUtils.formatHoursDecimal(state.totalFocusedSeconds)} ${strings.hoursShort}",
            badgeColor = RescueLime
        )

        // Streaks & Task Completion
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RescueMetricSlot(
                label = strings.dashboardStreakLabel,
                value = "${streaks.currentStreakDays}${strings.dashboardDaysShort}",
                hint = "${strings.dashboardBestStreakLabel}: ${streaks.bestStreakDays}${strings.dashboardDaysShort}",
                icon = Icons.Outlined.LocalFireDepartment,
                accentColor = RescueLime,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.analyticsTasksTitle,
                value = "${state.totalCompletedTasks}/${state.tasks.size}",
                hint = "${(taskRatio * 100).toInt()}%",
                icon = Icons.Outlined.CheckCircle,
                accentColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }

        // Daily Focused Hours
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.analyticsHoursTitle,
                subtitle = strings.analyticsHoursBody,
                icon = Icons.Outlined.BarChart,
                accentColor = RescueLime
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                dailySeconds.forEachIndexed { idx, secs ->
                    val frac = if (state.totalFocusedSeconds > 0L) (secs.toFloat() / maxDaySeconds).coerceIn(0f, 1f) else 0f
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((frac * 80f).dp.coerceAtLeast(5.dp))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (secs > 0L) RescueLime else Color(0xFF222222))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = tokens.textMuted
                        )
                    }
                }
            }
            if (state.totalFocusedSeconds == 0L) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.analyticsNoDataYet, style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
            }
        }

        // Subject Performance Bars
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.analyticsMasteryTitle,
                subtitle = strings.analyticsMasteryBody,
                icon = Icons.Outlined.PieChartOutline,
                accentColor = RescueLime,
                trailing = { RescuePill("${"%.1f".format(Locale.US, state.weightedUnderstandingPercent)}%", RescueLime) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.subjects.forEach { subject ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1.4f)
                        )
                        RescueProgressBar(
                            fraction = subject.understandingPercent / 100f,
                            height = 7.dp,
                            activeColor = if (subject.understandingPercent >= 50) RescueLime else Color(0xFFD4D4D4),
                            modifier = Modifier.weight(2f)
                        )
                        Text(
                            text = "${subject.understandingPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (subject.understandingPercent >= 50) RescueLime else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                }
            }
        }

        // Final Grades vs 10 & 12
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.analyticsGapTitle,
                subtitle = strings.analyticsGapBody,
                icon = Icons.Outlined.ShowChart,
                accentColor = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A0A0A))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dashed = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    val passY = size.height * (1f - 10f / 20f)
                    val goalY = size.height * (1f - 12f / 20f)
                    drawLine(Color(0xFF737373), Offset(0f, passY), Offset(size.width, passY), 1.dp.toPx(), pathEffect = dashed)
                    drawLine(RescueLime.copy(alpha = 0.8f), Offset(0f, goalY), Offset(size.width, goalY), 1.2.dp.toPx(), pathEffect = dashed)
                }
                if (!hasAnyGrade) {
                    Text(strings.analyticsNoDataYet, style = MaterialTheme.typography.bodySmall, color = tokens.textMuted, modifier = Modifier.align(Alignment.BottomCenter))
                } else {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        gradesList.forEach { (_, finalGrade) ->
                            val frac = ((finalGrade ?: 0.0) / 20.0).toFloat().coerceIn(0f, 1f)
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                if (finalGrade != null) {
                                    Text("%.1f".format(Locale.US, finalGrade), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (finalGrade >= 10.0) RescueLime else Color.White)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((frac * 105f).dp.coerceAtLeast(4.dp))
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if ((finalGrade ?: 0.0) >= 10.0) RescueLime else Color(0xFF525252))
                                )
                            }
                        }
                    }
                }
            }
        }

        // 12-Day Activity Grid
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.analyticsHeatmapTitle,
                subtitle = strings.analyticsHeatmapBody,
                icon = Icons.Outlined.GridOn,
                accentColor = RescueLime
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..6).forEach { day -> ActivityDayCell(day, state.isDayActive(day), Modifier.weight(1f)) }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (7..12).forEach { day -> ActivityDayCell(day, state.isDayActive(day), Modifier.weight(1f)) }
            }
        }

        // Real Milestones & Achievements (zero fake unlocks)
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.achievementsTitle,
                icon = Icons.Outlined.EmojiEvents,
                accentColor = RescueLime,
                trailing = { RescuePill("$unlockedCount / ${milestones.size}", RescueLime) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                milestones.forEach { m ->
                    val label = milestoneLabel(m.id, strings.languageSwitchShort == "EN")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (m.unlocked) RescueLime.copy(alpha = 0.12f) else Color(0xFF0A0A0A))
                            .border(1.dp, if (m.unlocked) RescueLime.copy(alpha = 0.45f) else tokens.subtleBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = if (m.unlocked) RescueLime else tokens.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (m.unlocked) RescueLime else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text(
                            text = "${m.currentValue}/${m.targetValue}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                            color = if (m.unlocked) RescueLime else tokens.textMuted
                        )
                    }
                }
            }
        }
    }
}

private fun milestoneLabel(id: String, isArabic: Boolean): String = when (id) {
    "first_focus" -> if (isArabic) "أول دقيقة تركيز" else "First focus session"
    "five_hours" -> if (isArabic) "5 ساعات تركيز فعلي" else "5 focused hours"
    "five_tasks" -> if (isArabic) "إنجاز 5 مهام" else "5 completed tasks"
    "full_day_plan" -> if (isArabic) "إتمام 4 جلسات دراسية" else "4 study blocks done"
    "streak_3" -> if (isArabic) "سلسلة 3 أيام متتالية" else "3-day streak"
    "mistakes_3" -> if (isArabic) "مراجعة 3 أخطاء" else "3 mistakes reviewed"
    "journal_3" -> if (isArabic) "تدوين 3 يوميات" else "3 journal entries"
    "weighted_60" -> if (isArabic) "تقدّم مرجّح 60%" else "60% weighted progress"
    "avg_pass_10" -> if (isArabic) "تحقيق معدل 10/20" else "Reach 10/20 average"
    "avg_goal_12" -> if (isArabic) "تحقيق هدف 12/20" else "Reach 12/20 goal"
    else -> id
}

@Composable
private fun ActivityDayCell(day: Int, isActive: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) RescueLime else Color(0xFF141414)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = if (isActive) Color(0xFF0A0F00) else RescueThemeExtras.tokens.textMuted
        )
    }
}
