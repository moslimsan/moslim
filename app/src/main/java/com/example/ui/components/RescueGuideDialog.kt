package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.localization.LocalAppStrings
import com.example.core.model.RescueSection
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueTextOnAccent
import com.example.ui.theme.RescueThemeExtras

private data class GuideItem(
    val icon: ImageVector,
    val title: String,
    val description: String
)

/**
 * Clean black-and-lime modal dialog explaining how to use every section of 12-Day Rescue.
 */
@Composable
fun RescueGuideDialog(
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens

    val guideItems = listOf(
        GuideItem(RescueSection.DASHBOARD.selectedIcon, strings.navDashboard, strings.guideDashboard),
        GuideItem(RescueSection.STUDY_PLAN.selectedIcon, strings.navStudyPlan, strings.guideStudyPlan),
        GuideItem(RescueSection.TASKS.selectedIcon, strings.navTasks, strings.guideTasks),
        GuideItem(RescueSection.FOCUS_TIMER.selectedIcon, strings.navFocusTimer, strings.guideFocusTimer),
        GuideItem(RescueSection.SUBJECTS.selectedIcon, strings.navSubjects, strings.guideSubjects),
        GuideItem(RescueSection.GRADE_CALCULATOR.selectedIcon, strings.navGradeCalculator, strings.guideGrades),
        GuideItem(RescueSection.ANALYTICS.selectedIcon, strings.navAnalytics, strings.guideAnalytics),
        GuideItem(RescueSection.DAILY_JOURNAL.selectedIcon, strings.navDailyJournal, strings.guideJournal),
        GuideItem(RescueSection.SETTINGS.selectedIcon, strings.navSettings, strings.guideSettings)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .heightIn(max = 680.dp)
                .testTag("guide_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0E0E0E),
            border = BorderStroke(1.dp, tokens.subtleBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RescueLime.copy(alpha = 0.14f))
                            .border(1.dp, RescueLime.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = RescueLime,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.guideTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.guideSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("guide_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeLabel,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(color = tokens.subtleBorder, thickness = 1.dp)

                // Scrollable guide body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    guideItems.forEachIndexed { index, item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF151515),
                            border = BorderStroke(1.dp, tokens.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (index == 0) RescueLime else Color(0xFF222222)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = if (index == 0) RescueTextOnAccent else RescueLime,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Offline tip footer card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RescueLime.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, RescueLime.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = RescueLime,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.guideTipLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RescueLime
                                )
                                Text(
                                    text = strings.guideTipText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = tokens.subtleBorder, thickness = 1.dp)

                // Footer action
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RescueLime,
                            contentColor = RescueTextOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_dialog_confirm")
                    ) {
                        Text(
                            text = strings.guideGotIt,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
