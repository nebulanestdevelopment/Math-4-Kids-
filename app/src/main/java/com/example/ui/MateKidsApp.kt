package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.TopicCode
import com.example.ui.screens.DiagnosticScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StudyPlanScreen
import com.example.ui.screens.TopicLessonsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MateBlue
import com.example.ui.theme.MateBlueSoft

object MateKidsRoutes {
    const val WELCOME = "welcome"
    const val EDIT_PROFILE = "edit_profile"
    const val HOME = "home"
    const val PROGRESS = "progress"
    const val PLAN = "plan"
    const val DIAGNOSTIC = "diagnostic"
    const val TOPIC = "topic/{topicCode}"
    const val PRACTICE = "practice"
    const val PARENT = "parent"

    fun topic(code: TopicCode): String = "topic/${code.code}"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

private val mainTabs = listOf(
    BottomTab(MateKidsRoutes.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(MateKidsRoutes.PROGRESS, "Progreso", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomTab(MateKidsRoutes.PLAN, "Plan", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
)

@Composable
fun MateKidsApp(
    viewModel: MateKidsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val topicLessons by viewModel.selectedTopicLessons.collectAsStateWithLifecycle()
    val topicRecommendation by viewModel.topicRecommendation.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MateBlue)
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (uiState.student == null) {
        MateKidsRoutes.WELCOME
    } else {
        MateKidsRoutes.HOME
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showMainNav = currentRoute in setOf(
        MateKidsRoutes.HOME,
        MateKidsRoutes.PROGRESS,
        MateKidsRoutes.PLAN
    )

    val avatarId = uiState.student?.avatar ?: "robot_azul"

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (showMainNav) WindowInsets.safeDrawing else WindowInsets(0),
            bottomBar = {
                if (showMainNav && !useRail) {
                    NavigationBar(
                        containerColor = Color.White,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(MateKidsRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MateBlue,
                                    selectedTextColor = MateBlue,
                                    indicatorColor = MateBlueSoft
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showMainNav && useRail) {
                    NavigationRail(containerColor = Color.White) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(MateKidsRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MateKidsRoutes.WELCOME) {
                        WelcomeScreen(
                            onStartAdventure = { name, avatar ->
                                viewModel.saveStudentProfile(name, avatar) {
                                    navController.navigate(MateKidsRoutes.HOME) {
                                        popUpTo(MateKidsRoutes.WELCOME) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(MateKidsRoutes.EDIT_PROFILE) {
                        WelcomeScreen(
                            initialName = uiState.student?.name.orEmpty(),
                            initialAvatar = avatarId,
                            isEditingProfile = true,
                            onStartAdventure = { name, avatar ->
                                viewModel.saveStudentProfile(name, avatar) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable(MateKidsRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onOpenTopic = { code ->
                                navController.navigate(MateKidsRoutes.topic(code))
                            },
                            onStartDiagnostic = {
                                viewModel.startDiagnostic40()
                                navController.navigate(MateKidsRoutes.DIAGNOSTIC)
                            },
                            onStartDailyMix = {
                                viewModel.startDailyAdaptiveMix()
                                navController.navigate(MateKidsRoutes.PRACTICE)
                            },
                            onOpenParentSection = {
                                navController.navigate(MateKidsRoutes.PARENT)
                            },
                            onEditProfile = {
                                navController.navigate(MateKidsRoutes.EDIT_PROFILE)
                            },
                            onToggleReadingToday = { done ->
                                viewModel.setReadingCompletedToday(done)
                            }
                        )
                    }

                    composable(MateKidsRoutes.PROGRESS) {
                        ProgressScreen(uiState = uiState)
                    }

                    composable(MateKidsRoutes.PLAN) {
                        StudyPlanScreen(
                            uiState = uiState,
                            onOpenTopic = { code ->
                                navController.navigate(MateKidsRoutes.topic(code))
                            },
                            onStartWeeklyEval = { code, count ->
                                viewModel.startTopicPractice(code, count, "EVALUACION")
                                navController.navigate(MateKidsRoutes.PRACTICE)
                            }
                        )
                    }

                    composable(MateKidsRoutes.DIAGNOSTIC) {
                        DiagnosticScreen(
                            practiceState = practiceState,
                            avatarId = avatarId,
                            onSelectOption = viewModel::selectOption,
                            onToggleHint = viewModel::toggleHint,
                            onCheckAnswer = viewModel::checkCurrentAnswer,
                            onNextQuestion = viewModel::nextQuestionOrFinish,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = MateKidsRoutes.TOPIC,
                        arguments = listOf(navArgument("topicCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val rawCode = backStackEntry.arguments?.getString("topicCode") ?: "TABLES"
                        val topicCode = TopicCode.fromCode(rawCode)

                        LaunchedEffect(topicCode) {
                            viewModel.loadTopicContent(topicCode)
                        }

                        TopicLessonsScreen(
                            topicCode = topicCode,
                            lessons = topicLessons,
                            recommendation = topicRecommendation,
                            avatarId = avatarId,
                            onStartPractice = { count ->
                                viewModel.startTopicPractice(topicCode, count, "PRACTICA")
                                navController.navigate(MateKidsRoutes.PRACTICE)
                            },
                            onStartEvaluation = {
                                val count = if (topicCode == TopicCode.TABLES) 20 else 15
                                viewModel.startTopicPractice(topicCode, count, "EVALUACION")
                                navController.navigate(MateKidsRoutes.PRACTICE)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(MateKidsRoutes.PRACTICE) {
                        PracticeScreen(
                            practiceState = practiceState,
                            avatarId = avatarId,
                            onSelectOption = viewModel::selectOption,
                            onUpdateTypedAnswer = viewModel::updateTypedAnswer,
                            onToggleStepItem = viewModel::toggleStepOrderItem,
                            onToggleHint = viewModel::toggleHint,
                            onCheckAnswer = viewModel::checkCurrentAnswer,
                            onNextQuestion = viewModel::nextQuestionOrFinish,
                            onFinishAndExit = { navController.popBackStack() }
                        )
                    }

                    composable(MateKidsRoutes.PARENT) {
                        ParentScreen(
                            uiState = uiState,
                            onSetDailyGoal = viewModel::setDailyGoalMinutes,
                            onSetReadingReminder = viewModel::setReadingReminderEnabled,
                            onResetProgress = viewModel::resetProgress,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
