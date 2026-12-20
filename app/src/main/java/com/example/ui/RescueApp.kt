package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.localization.LocalAppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.stringsFor
import com.example.core.model.RescueSection
import com.example.core.state.RescueUiState
import com.example.core.state.RescueViewModel
import com.example.ui.components.CharcoalAtmosphereBackground
import com.example.ui.components.RescueBottomBar
import com.example.ui.components.RescueGuideDialog
import com.example.ui.components.RescueMobileTopBar
import com.example.ui.components.RescueMoreSectionsSheet
import com.example.ui.components.RescueSidebar
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DailyJournalScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.GradeCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyPlanScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.RescueLime
import com.example.ui.theme.RescueTheme
import com.example.ui.theme.RescueThemeExtras

@Composable
fun RescueApp(
    viewModel: RescueViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(uiState.language)
    val snackbarHostState = remember { SnackbarHostState() }
    var showGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = uiState.selectedSection != RescueSection.DASHBOARD) {
        viewModel.navigateBackToDashboard()
    }

    RescueTheme(themeMode = uiState.settings.themeMode, language = uiState.language) {
        CompositionLocalProvider(
            LocalAppLanguage provides uiState.language,
            LocalAppStrings provides strings,
            LocalLayoutDirection provides uiState.language.layoutDirection
        ) {
            CharcoalAtmosphereBackground(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RescueLime)
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWideLayout = maxWidth >= 700.dp
                        val tokens = RescueThemeExtras.tokens

                        if (isWideLayout) {
                            Scaffold(
                                containerColor = Color.Transparent,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                contentWindowInsets = WindowInsets(0, 0, 0, 0)
                            ) { _ ->
                                Row(modifier = Modifier.fillMaxSize()) {
                                    RescueSidebar(
                                        selectedSection = uiState.selectedSection,
                                        isExpanded = uiState.isSidebarExpanded,
                                        language = uiState.language,
                                        onSelectSection = viewModel::selectSection,
                                        onToggleExpand = viewModel::toggleSidebar,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onOpenGuide = { showGuideDialog = true }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .windowInsetsPadding(WindowInsets.statusBars)
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                            .verticalScroll(rememberScrollState()),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        RescueSectionHost(
                                            state = uiState,
                                            viewModel = viewModel,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .widthIn(max = tokens.maxContentWidth)
                                                .padding(horizontal = tokens.pagePaddingWide, vertical = 24.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Scaffold(
                                containerColor = Color.Transparent,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                topBar = {
                                    RescueMobileTopBar(
                                        selectedSection = uiState.selectedSection,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onOpenGuide = { showGuideDialog = true }
                                    )
                                },
                                bottomBar = {
                                    RescueBottomBar(
                                        selectedSection = uiState.selectedSection,
                                        onSelectSection = viewModel::selectSection,
                                        onOpenMore = viewModel::openMoreSheet
                                    )
                                }
                            ) { innerPadding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = tokens.pagePaddingCompact, vertical = 16.dp)
                                ) {
                                    RescueSectionHost(
                                        state = uiState,
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            if (uiState.isMoreSheetOpen) {
                                RescueMoreSectionsSheet(
                                    selectedSection = uiState.selectedSection,
                                    onSelectSection = viewModel::selectSection,
                                    onDismiss = viewModel::closeMoreSheet
                                )
                            }
                        }

                        if (showGuideDialog) {
                            RescueGuideDialog(
                                onDismiss = { showGuideDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RescueSectionHost(
    state: RescueUiState,
    viewModel: RescueViewModel,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state.selectedSection,
        transitionSpec = {
            (fadeIn(animationSpec = tween(200)) +
                slideInVertically(animationSpec = tween(200)) { it / 32 }) togetherWith
                fadeOut(animationSpec = tween(140))
        },
        label = "section_transition",
        modifier = modifier
    ) { section ->
        when (section) {
            RescueSection.DASHBOARD -> DashboardScreen(
                state = state,
                onSelectDay = { day ->
                    viewModel.selectDashboardDay(day)
                    viewModel.selectPlanDay(day)
                },
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenSubject = viewModel::openSubjectWorkspace,
                onNavigate = viewModel::selectSection
            )
            RescueSection.STUDY_PLAN -> StudyPlanScreen(
                state = state,
                onSelectDay = viewModel::selectPlanDay,
                onToggleBlockDone = viewModel::toggleStudyBlockCompletion,
                onSaveBlock = viewModel::updateStudyBlock
            )
            RescueSection.TASKS -> TasksScreen(
                state = state,
                onSelectFilter = viewModel::selectTaskFilter,
                onSaveTask = viewModel::addOrUpdateTask,
                onToggleComplete = viewModel::toggleTaskCompletion,
                onReschedule = viewModel::rescheduleTask,
                onDeleteTask = viewModel::deleteTask
            )
            RescueSection.FOCUS_TIMER -> FocusTimerScreen(
                state = state,
                onSelectMode = viewModel::selectTimerMode,
                onUpdateCustomDurations = viewModel::updateCustomTimerDurations,
                onSelectSubject = viewModel::selectTimerSubject,
                onSelectTask = viewModel::selectTimerTask,
                onStartOrResume = viewModel::startOrResumeTimer,
                onPause = viewModel::pauseTimer,
                onReset = viewModel::resetTimer,
                onEndAndSave = viewModel::endAndSaveTimerSession,
                onSwitchPhase = viewModel::switchTimerPhase,
                onDeleteSession = viewModel::deleteFocusSession
            )
            RescueSection.SUBJECTS -> SubjectsScreen(
                state = state,
                onSelectTab = viewModel::selectSubjectsTab,
                onToggleWorkspace = viewModel::toggleSubjectWorkspaceExpanded,
                onUpdateSubjectDetails = viewModel::updateSubjectDetails,
                onAddSubjectItem = viewModel::addSubjectItem,
                onToggleItemDone = viewModel::toggleSubjectItemDone,
                onDeleteItem = viewModel::deleteSubjectItem,
                onAddMistake = viewModel::addMistake,
                onToggleMistakeReviewed = viewModel::toggleMistakeReviewed,
                onDeleteMistake = viewModel::deleteMistake
            )
            RescueSection.GRADE_CALCULATOR -> GradeCalculatorScreen(
                state = state,
                onUpdateSubjectMarks = viewModel::updateSubjectMarks
            )
            RescueSection.ANALYTICS -> AnalyticsScreen(state = state)
            RescueSection.DAILY_JOURNAL -> DailyJournalScreen(
                state = state,
                onSelectDay = viewModel::selectJournalDay,
                onSaveEntry = viewModel::saveJournalEntry
            )
            RescueSection.SETTINGS -> SettingsScreen(
                state = state,
                onSelectLanguage = viewModel::setLanguage,
                onSelectTheme = viewModel::setThemeMode,
                onShiftStartDate = viewModel::shiftChallengeStartDate,
                onResetStartToday = viewModel::resetChallengeStartToToday,
                onUpdateTimerDefaults = viewModel::updateTimerDefaults,
                onUpdateReminders = { study, tasks, bed ->
                    viewModel.updateReminderSettings(
                        studyEnabled = study,
                        tasksEnabled = tasks,
                        bedtimeEnabled = bed
                    )
                },
                onExportJson = viewModel::exportJsonToUri,
                onImportJson = viewModel::importJsonFromUri
            )
        }
    }
}
