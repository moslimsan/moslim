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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EmojiObjects
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppStrings
import com.example.core.state.RescueUiState
import com.example.ui.components.RescueCard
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
fun DailyJournalScreen(
    state: RescueUiState,
    onSelectDay: (Int) -> Unit,
    onSaveEntry: (Int, String, String, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val day = state.selectedJournalDay
    val saved = state.journalEntries[day]

    var wins by remember(day, saved?.updatedAtMillis) { mutableStateOf(saved?.wins ?: "") }
    var blockers by remember(day, saved?.updatedAtMillis) { mutableStateOf(saved?.blockers ?: "") }
    var energy by remember(day, saved?.updatedAtMillis) { mutableIntStateOf(saved?.energyRating ?: 0) }
    var tomorrowStep by remember(day, saved?.updatedAtMillis) { mutableStateOf(saved?.tomorrowStep ?: "") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navDailyJournal,
            subtitle = strings.journalSubtitle,
            badge = "${strings.dayPrefix} $day / 12",
            badgeColor = RescueAmber
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items((1..12).toList()) { d ->
                val isSelected = d == day
                val hasSaved = state.journalEntries[d] != null
                Surface(
                    onClick = { onSelectDay(d) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) RescueTeal.copy(alpha = 0.16f) else Color(0xFF141414),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) RescueAmber else if (hasSaved) RescueTeal.copy(alpha = 0.45f) else tokens.subtleBorder
                    ),
                    modifier = Modifier.testTag("journal_day_chip_$d")
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${strings.dayPrefix} $d",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) RescueAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        RescueSectionHeader(
            title = "${strings.journalDayLabel} · ${strings.dayPrefix} $day",
            icon = Icons.Outlined.Book,
            accentColor = RescueAmber,
            trailing = if (saved != null) {
                { RescuePill(text = strings.journalSavedBadge, tint = RescueTeal, dotVisible = true) }
            } else null
        )

        RescueCard(shape = RoundedCornerShape(20.dp), borderColor = RescueTeal.copy(alpha = 0.22f)) {
            RescueSectionHeader(title = strings.journalPromptWinsTitle, icon = Icons.Outlined.EmojiObjects, accentColor = RescueTeal)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = wins,
                onValueChange = { wins = it },
                placeholder = { Text(strings.journalPromptWinsHint) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        RescueCard(shape = RoundedCornerShape(20.dp), borderColor = RescueCoral.copy(alpha = 0.22f)) {
            RescueSectionHeader(title = strings.journalPromptBlockersTitle, icon = Icons.Outlined.Psychology, accentColor = RescueCoral)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = blockers,
                onValueChange = { blockers = it },
                placeholder = { Text(strings.journalPromptBlockersHint) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        RescueCard(shape = RoundedCornerShape(20.dp), borderColor = RescueIndigo.copy(alpha = 0.22f)) {
            RescueSectionHeader(
                title = strings.journalPromptEnergyTitle,
                subtitle = strings.journalPromptEnergyHint,
                icon = Icons.Outlined.Bolt,
                accentColor = RescueIndigo
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { level ->
                    val selected = energy == level
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) RescueTeal.copy(alpha = 0.20f) else Color(0xFF0A0A0A))
                            .border(1.dp, if (selected) RescueIndigo else tokens.subtleBorder, RoundedCornerShape(12.dp))
                            .clickable { energy = level },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = level.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) RescueIndigo else tokens.textMuted
                        )
                    }
                }
            }
        }

        RescueCard(shape = RoundedCornerShape(20.dp), borderColor = RescueAmber.copy(alpha = 0.22f)) {
            RescueSectionHeader(title = strings.journalPromptTomorrowTitle, icon = Icons.Outlined.RocketLaunch, accentColor = RescueAmber)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = tomorrowStep,
                onValueChange = { tomorrowStep = it },
                placeholder = { Text(strings.journalPromptTomorrowHint) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = { onSaveEntry(day, wins, blockers, energy, tomorrowStep) },
            colors = ButtonDefaults.buttonColors(containerColor = RescueTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_journal_button")
        ) {
            Text(strings.saveLabel, style = MaterialTheme.typography.titleSmall)
        }
    }
}
