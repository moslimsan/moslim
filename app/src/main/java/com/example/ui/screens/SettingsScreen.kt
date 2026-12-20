package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.state.RescueUiState
import com.example.core.util.RescueDateUtils
import com.example.ui.components.RescueCard
import com.example.ui.components.RescuePageIntro
import com.example.ui.components.RescuePill
import com.example.ui.components.RescueSectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueThemeExtras

@Composable
fun SettingsScreen(
    state: RescueUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (String) -> Unit,
    onShiftStartDate: (Long) -> Unit,
    onResetStartToday: () -> Unit,
    onUpdateTimerDefaults: (Int, Int) -> Unit,
    onUpdateReminders: (Boolean?, Boolean?, Boolean?) -> Unit,
    onExportJson: (Uri, String, String) -> Unit,
    onImportJson: (Uri, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val context = LocalContext.current
    val settings = state.settings

    var pomodoroText by remember(settings.defaultPomodoroMinutes) { mutableStateOf(settings.defaultPomodoroMinutes.toString()) }
    var deepText by remember(settings.defaultDeepMinutes) { mutableStateOf(settings.defaultDeepMinutes.toString()) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportJson(uri, strings.settingsExportSuccess, strings.settingsBackupError)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportJson(uri, strings.settingsImportSuccess, strings.settingsBackupError)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.sectionGap)
    ) {
        RescuePageIntro(
            title = strings.navSettings,
            subtitle = strings.settingsSubtitle,
            badge = strings.activeStorageBadge,
            badgeColor = RescueLime
        )

        // Language & Surface Theme
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(title = strings.settingsLanguageTitle, icon = Icons.Outlined.Language, accentColor = RescueLime)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val selected = state.language == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RescueLime else Color(0xFF1A1A1A),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_lang_${lang.code}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(lang.nativeLabel, style = MaterialTheme.typography.labelLarge, color = if (selected) Color(0xFF0A0F00) else MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            RescueSectionHeader(title = strings.settingsThemeTitle, icon = Icons.Outlined.DarkMode, accentColor = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("BLACK" to strings.settingsThemePureBlack, "CHARCOAL" to strings.settingsThemeCharcoal).forEach { (mode, label) ->
                    val selected = settings.themeMode == mode
                    Surface(
                        onClick = { onSelectTheme(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RescueLime else Color(0xFF1A1A1A),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color(0xFF0A0F00) else MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
        }

        // Challenge Start Date
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(title = strings.settingsMissionTitle, icon = Icons.Outlined.Flag, accentColor = RescueLime)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.settingsMissionStartDate, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(RescueDateUtils.formatShortDate(settings.challengeStartEpochDay), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold), color = RescueLime)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onShiftStartDate(-1L) }, modifier = Modifier.weight(1f).height(48.dp)) { Text(strings.settingsPrevDay) }
                OutlinedButton(onClick = onResetStartToday, modifier = Modifier.weight(1.2f).height(48.dp)) { Text(strings.settingsResetStartToday, color = RescueLime) }
                OutlinedButton(onClick = { onShiftStartDate(1L) }, modifier = Modifier.weight(1f).height(48.dp)) { Text(strings.settingsNextDay) }
            }
        }

        // Timer Defaults
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(title = strings.settingsTimersTitle, icon = Icons.Outlined.Timer, accentColor = RescueLime)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pomodoroText,
                    onValueChange = { raw ->
                        pomodoroText = raw
                        raw.toIntOrNull()?.let { p -> onUpdateTimerDefaults(p, settings.defaultDeepMinutes) }
                    },
                    label = { Text(strings.settingsPomodoroMin) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = deepText,
                    onValueChange = { raw ->
                        deepText = raw
                        raw.toIntOrNull()?.let { d -> onUpdateTimerDefaults(settings.defaultPomodoroMinutes, d) }
                    },
                    label = { Text(strings.settingsDeepMin) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Notifications & Reminders
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(title = strings.settingsRemindersTitle, icon = Icons.Outlined.Notifications, accentColor = RescueLime)
            Spacer(modifier = Modifier.height(8.dp))
            ReminderToggleRow(
                label = strings.settingsRemindStudy,
                timeLabel = "%02d:%02d".format(settings.studyReminderHour, settings.studyReminderMinute),
                checked = settings.notifyStudySessions,
                onCheckedChange = { enabled ->
                    if (enabled) ensureNotificationPermission()
                    onUpdateReminders(enabled, null, null)
                }
            )
            HorizontalDivider(color = tokens.subtleBorder, thickness = 0.6.dp)
            ReminderToggleRow(
                label = strings.settingsRemindTasks,
                timeLabel = "%02d:%02d".format(settings.tasksReminderHour, settings.tasksReminderMinute),
                checked = settings.notifyUnfinishedTasks,
                onCheckedChange = { enabled ->
                    if (enabled) ensureNotificationPermission()
                    onUpdateReminders(null, enabled, null)
                }
            )
            HorizontalDivider(color = tokens.subtleBorder, thickness = 0.6.dp)
            ReminderToggleRow(
                label = strings.settingsRemindBedtime,
                timeLabel = "%02d:%02d".format(settings.bedtimeHour, settings.bedtimeMinute),
                checked = settings.notifyBedtime,
                onCheckedChange = { enabled ->
                    if (enabled) ensureNotificationPermission()
                    onUpdateReminders(null, null, enabled)
                }
            )
        }

        // Complete JSON Export / Import
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(title = strings.settingsBackupTitle, icon = Icons.Outlined.Storage, accentColor = RescueLime)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { exportLauncher.launch("12_day_rescue_backup.json") },
                    colors = ButtonDefaults.buttonColors(containerColor = RescueLime),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("export_json_button")
                ) {
                    Icon(Icons.Outlined.Upload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.settingsExportJson, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    border = BorderStroke(1.dp, tokens.activeBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("import_json_button")
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.settingsImportJson, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            RescuePill(strings.settingsStorageStatus, RescueLime, dotVisible = true)
        }

        // About
        RescueCard(shape = RoundedCornerShape(18.dp)) {
            RescueSectionHeader(
                title = strings.settingsAboutTitle,
                subtitle = strings.settingsAboutVersion,
                icon = Icons.Outlined.Info,
                accentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(strings.appTagline, style = MaterialTheme.typography.bodySmall, color = RescueLime)
        }
    }
}

@Composable
private fun ReminderToggleRow(
    label: String,
    timeLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(timeLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = RescueThemeExtras.tokens.textMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0F00),
                checkedTrackColor = RescueLime
            )
        )
    }
}
