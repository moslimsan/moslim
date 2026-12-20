package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.local.SubjectEntity
import com.example.core.domain.GradeCalculatorEngine
import com.example.core.domain.GradeCalculatorEngine.TargetRequirement
import com.example.core.localization.LocalAppStrings
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescueMetricSlot
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueAmber
import com.example.ui.theme.RescueCoral
import com.example.ui.theme.RescueIndigo
import com.example.ui.theme.RescueTeal
import com.example.ui.theme.RescueThemeExtras

@Composable
fun GradeCalculatorScreen(
    state: RescueUiState,
    onUpdateSubjectMarks: (SubjectEntity, Double?, Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val summary = state.semesterSummary

    val avgDisplay = summary.completeSemesterAverage?.let { "${RescueDateUtils.formatScore(it)} / 20" }
        ?: summary.partialKnownAverage?.let { "${RescueDateUtils.formatScore(it)}*" }
        ?: "${strings.noDataYetDash} / 20"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navGradeCalculator,
            subtitle = strings.gradesSubtitle,
            badge = strings.totalCoefLabel,
            badgeColor = RescueTeal
        )

        // Semester Summary KPIs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RescueMetricSlot(
                label = if (summary.completeSemesterAverage != null) strings.gradesSemesterAvgLabel else strings.gradesPartialAvgLabel,
                value = avgDisplay,
                hint = if (summary.completeSemesterAverage != null) strings.totalCoefLabel else "${summary.completedCoefficients.toInt()} / ${summary.totalCoefficients.toInt()}",
                icon = Icons.Outlined.Calculate,
                accentColor = when {
                    (summary.completeSemesterAverage ?: 0.0) >= 12.0 -> RescueAmber
                    (summary.completeSemesterAverage ?: 0.0) >= 10.0 -> RescueTeal
                    summary.completeSemesterAverage != null -> RescueCoral
                    else -> RescueIndigo
                },
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.gradesEarnedPointsLabel,
                value = RescueDateUtils.formatScore(summary.earnedWeightedPoints),
                hint = "/ ${RescueDateUtils.formatScore(10.0 * summary.totalCoefficients)}",
                icon = Icons.Outlined.Functions,
                accentColor = RescueTeal,
                modifier = Modifier.weight(1f)
            )
            RescueMetricSlot(
                label = strings.gradesMissingCoefLabel,
                value = summary.remainingCoefficients.toInt().toString(),
                hint = "${summary.subjectsWithMissingMarks} ${strings.subjectsCountLabel}",
                icon = Icons.Outlined.EmojiEvents,
                accentColor = RescueAmber,
                modifier = Modifier.weight(1f)
            )
        }

        // Target Requirement Cards for 10/20 and 12/20
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TargetRequirementCard(
                title = strings.gradesReqPassTitle,
                remainingAvgReq = summary.passRequirementByRemainingFinal,
                uniformExamReq = summary.passUniformExamRequirement,
                accent = RescueTeal,
                modifier = Modifier.weight(1f)
            )
            TargetRequirementCard(
                title = strings.gradesReqGoalTitle,
                remainingAvgReq = summary.goalRequirementByRemainingFinal,
                uniformExamReq = summary.goalUniformExamRequirement,
                accent = RescueAmber,
                modifier = Modifier.weight(1f)
            )
        }

        // Formula Reminder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0A0A))
                .border(BorderStroke(1.dp, tokens.subtleBorder), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.gradesFormulaText,
                style = MaterialTheme.typography.labelLarge,
                color = RescueIndigo,
                textAlign = TextAlign.Center
            )
        }

        // Interactive 7-Subject Grade Input Cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.subjects.forEach { subject ->
                SubjectGradeInputCard(
                    subject = subject,
                    onMarksChanged = { td, exam -> onUpdateSubjectMarks(subject, td, exam) }
                )
            }
        }
    }
}

@Composable
private fun TargetRequirementCard(
    title: String,
    remainingAvgReq: TargetRequirement,
    uniformExamReq: TargetRequirement?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens

    val statusColor = when (remainingAvgReq.status) {
        TargetRequirement.Status.ALREADY_ACHIEVED -> RescueTeal
        TargetRequirement.Status.IMPOSSIBLE -> RescueCoral
        TargetRequirement.Status.ACHIEVABLE -> accent
        TargetRequirement.Status.MISSING_TD_INPUT -> tokens.textMuted
    }

    val remainingValueText = when (remainingAvgReq.status) {
        TargetRequirement.Status.ALREADY_ACHIEVED -> strings.gradesStatusAchieved
        TargetRequirement.Status.IMPOSSIBLE -> {
            val req = remainingAvgReq.requiredValue
            if (req != null) "${RescueDateUtils.formatScore(req)} (>20)" else strings.gradesStatusImpossible
        }
        TargetRequirement.Status.ACHIEVABLE ->
            "${RescueDateUtils.formatScore(remainingAvgReq.requiredValue ?: 0.0)} / 20"
        TargetRequirement.Status.MISSING_TD_INPUT -> strings.noDataYetDash
    }

    RescueCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        borderColor = statusColor.copy(alpha = 0.30f),
        contentPadding = 14.dp
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.gradesReqRemainingAvg,
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textMuted,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = remainingValueText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = statusColor
        )

        if (uniformExamReq != null) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = tokens.subtleBorder, thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.gradesReqUniformExam,
                style = MaterialTheme.typography.labelMedium,
                color = tokens.textMuted,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(3.dp))
            val examReqText = when (uniformExamReq.status) {
                TargetRequirement.Status.ALREADY_ACHIEVED -> strings.gradesStatusAchieved
                TargetRequirement.Status.MISSING_TD_INPUT -> strings.gradesStatusMissingTd
                TargetRequirement.Status.IMPOSSIBLE -> "${RescueDateUtils.formatScore(uniformExamReq.requiredValue ?: 0.0)} (>20)"
                TargetRequirement.Status.ACHIEVABLE -> "${RescueDateUtils.formatScore(uniformExamReq.requiredValue ?: 0.0)} / 20"
            }
            val examReqColor = when (uniformExamReq.status) {
                TargetRequirement.Status.IMPOSSIBLE -> RescueCoral
                TargetRequirement.Status.ALREADY_ACHIEVED -> RescueTeal
                TargetRequirement.Status.MISSING_TD_INPUT -> tokens.textMuted
                TargetRequirement.Status.ACHIEVABLE -> MaterialTheme.colorScheme.onBackground
            }
            Text(
                text = examReqText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = examReqColor
            )
        }
    }
}

@Composable
private fun SubjectGradeInputCard(
    subject: SubjectEntity,
    onMarksChanged: (Double?, Double?) -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val subjectColor = if (subject.coefficient >= 4) RescueTeal else Color(0xFFD4D4D4)

    var tdText by remember(subject.id) {
        mutableStateOf(subject.tdMark?.let { formatCleanInput(it) } ?: "")
    }
    var examText by remember(subject.id) {
        mutableStateOf(subject.examMark?.let { formatCleanInput(it) } ?: "")
    }

    val tdVal = GradeCalculatorEngine.parseScoreOrNull(tdText)
    val examVal = GradeCalculatorEngine.parseScoreOrNull(examText)
    val tdInvalid = tdText.isNotBlank() && tdVal == null
    val examInvalid = examText.isNotBlank() && examVal == null

    val finalGrade = GradeCalculatorEngine.computeFinalGrade(subject.tdMark, subject.examMark)
    val neededExam10 = GradeCalculatorEngine.requiredExamForSubject(subject.tdMark, 10.0)
    val neededExam12 = GradeCalculatorEngine.requiredExamForSubject(subject.tdMark, 12.0)

    RescueCard(
        shape = RoundedCornerShape(20.dp),
        borderColor = subjectColor.copy(alpha = 0.24f),
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.coefShort} ${subject.coefficient}",
                    style = MaterialTheme.typography.labelMedium,
                    color = subjectColor
                )
            }
            RescuePill(
                text = finalGrade?.let { "${RescueDateUtils.formatScore(it)} / 20" } ?: strings.noDataYetDash,
                tint = when {
                    finalGrade == null -> tokens.textMuted
                    finalGrade >= 12.0 -> RescueAmber
                    finalGrade >= 10.0 -> RescueTeal
                    else -> RescueCoral
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = tdText,
                onValueChange = { raw ->
                    tdText = raw
                    val parsed = GradeCalculatorEngine.parseScoreOrNull(raw)
                    if (raw.isBlank() || parsed != null) {
                        onMarksChanged(parsed, subject.examMark)
                    }
                },
                label = { Text("${strings.subjectTdLabel} (40%)") },
                placeholder = { Text("0–20") },
                isError = tdInvalid,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = subjectColor,
                    unfocusedBorderColor = tokens.subtleBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("grade_td_${subject.sortOrder}")
            )

            OutlinedTextField(
                value = examText,
                onValueChange = { raw ->
                    examText = raw
                    val parsed = GradeCalculatorEngine.parseScoreOrNull(raw)
                    if (raw.isBlank() || parsed != null) {
                        onMarksChanged(subject.tdMark, parsed)
                    }
                },
                label = { Text("${strings.subjectExamLabel} (60%)") },
                placeholder = { Text("0–20") },
                isError = examInvalid,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = subjectColor,
                    unfocusedBorderColor = tokens.subtleBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("grade_exam_${subject.sortOrder}")
            )
        }

        // Show exact per-subject Exam mark needed for 10 and 12 when TD is entered
        if (neededExam10 != null && neededExam12 != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeededBadge(
                    label = strings.gradesNeededExamPass,
                    required = neededExam10,
                    securedText = strings.gradesSecuredShort,
                    impossibleText = strings.gradesImpossibleShort,
                    accent = RescueTeal,
                    modifier = Modifier.weight(1f)
                )
                NeededBadge(
                    label = strings.gradesNeededExamGoal,
                    required = neededExam12,
                    securedText = strings.gradesSecuredShort,
                    impossibleText = strings.gradesImpossibleShort,
                    accent = RescueAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NeededBadge(
    label: String,
    required: Double,
    securedText: String,
    impossibleText: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val text = when {
        required <= 0.0 -> securedText
        required > 20.0 -> "$impossibleText (${RescueDateUtils.formatScore(required)})"
        else -> "${RescueDateUtils.formatScore(required)} / 20"
    }
    val tint = when {
        required <= 0.0 -> RescueTeal
        required > 20.0 -> RescueCoral
        else -> accent
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.10f))
            .border(BorderStroke(1.dp, tint.copy(alpha = 0.25f)), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${LocalAppStrings.current.subjectExamLabel} $label",
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = tint
        )
    }
}

private fun formatCleanInput(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(java.util.Locale.US, value)
}
