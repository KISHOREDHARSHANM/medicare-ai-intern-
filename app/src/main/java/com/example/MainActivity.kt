package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.MedicareDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.MedicareRepository
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DiabetesPredictionScreen
import com.example.ui.screens.HeartPredictionScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PredictionResultScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardBackground
import com.example.ui.theme.LightTeal
import com.example.ui.theme.MedicareAiTheme
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SecondaryText
import com.example.ui.viewmodel.MedicareViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val ANALYTICS = "analytics"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val DIABETES_FORM = "diabetes_form"
    const val HEART_FORM = "heart_form"
    const val RESULT_BASE = "result"
    const val RESULT_WITH_ARG = "result/{assessmentId}"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(Routes.DASHBOARD, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TopLevelDestination(Routes.ANALYTICS, "Analytics", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    TopLevelDestination(Routes.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History),
    TopLevelDestination(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = MedicareDatabase.getInstance(applicationContext)
        val prefs = SessionPreferences(applicationContext)
        val repository = MedicareRepository(db.userDao(), db.assessmentDao(), prefs)

        setContent {
            MedicareAiTheme {
                val vm: MedicareViewModel = viewModel(
                    factory = MedicareViewModel.Factory(repository)
                )
                MedicareAppRoot(vm)
            }
        }
    }
}

@Composable
fun MedicareAppRoot(viewModel: MedicareViewModel) {
    val sessionReady by viewModel.sessionInitialized.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    when {
        !sessionReady -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryTeal)
            }
        }
        !preferences.splashSeen -> {
            SplashScreen(
                isSessionReady = sessionReady,
                onGetStarted = { viewModel.completeSplash() }
            )
        }
        preferences.activeUserId == null || currentUser == null -> {
            AuthScreen(
                isBusy = authBusy,
                authError = authError,
                onClearError = { viewModel.clearAuthError() },
                onLogin = { email, pwd -> viewModel.login(email, pwd) },
                onSignUp = { email, pwd, confirm, q, a -> viewModel.signUp(email, pwd, confirm, q, a) },
                onLookupRecoveryQuestion = { email -> viewModel.lookupRecoveryQuestion(email) },
                onResetPassword = { email, ans, newPwd -> viewModel.resetPassword(email, ans, newPwd) }
            )
        }
        !currentUser!!.onboardingCompleted -> {
            OnboardingScreen(
                user = currentUser!!,
                onSaveOnboarding = { name, age, gender, h, w, cond, consent ->
                    viewModel.saveOnboarding(name, age, gender, h, w, cond, consent)
                },
                onLogout = { viewModel.logout() }
            )
        }
        else -> {
            AuthenticatedMedicareShell(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@Composable
private fun AuthenticatedMedicareShell(
    viewModel: MedicareViewModel,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val assessments by viewModel.assessments.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val backendState by viewModel.backendState.collectAsStateWithLifecycle()
    val diabetesForm by viewModel.diabetesForm.collectAsStateWithLifecycle()
    val diabetesErrors by viewModel.diabetesErrors.collectAsStateWithLifecycle()
    val heartForm by viewModel.heartForm.collectAsStateWithLifecycle()
    val heartErrors by viewModel.heartErrors.collectAsStateWithLifecycle()
    val predictionUiState by viewModel.predictionUiState.collectAsStateWithLifecycle()

    LaunchedEffect(predictionUiState.completedAssessmentId) {
        val id = predictionUiState.completedAssessmentId
        if (id != null) {
            viewModel.clearPredictionNavigation()
            navController.navigate("${Routes.RESULT_BASE}/$id") {
                popUpTo(Routes.DASHBOARD)
            }
        }
    }

    val user = currentUser ?: return
    val showTopLevelNav = currentRoute in TOP_DESTINATIONS.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = AppBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = CardBackground,
                        tonalElevation = 2.dp
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrimaryNavy,
                                    selectedTextColor = PrimaryNavy,
                                    indicatorColor = LightTeal,
                                    unselectedIconColor = SecondaryText,
                                    unselectedTextColor = SecondaryText
                                )
                            )
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = CardBackground
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PrimaryNavy,
                                    selectedTextColor = PrimaryNavy,
                                    indicatorColor = LightTeal,
                                    unselectedIconColor = SecondaryText,
                                    unselectedTextColor = SecondaryText
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.DASHBOARD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            user = user,
                            assessments = assessments,
                            preferences = preferences,
                            isMlConnected = backendState.isConnected,
                            onStartDiabetes = {
                                viewModel.clearPredictionNavigation()
                                navController.navigate(Routes.DIABETES_FORM)
                            },
                            onStartHeart = {
                                viewModel.clearPredictionNavigation()
                                navController.navigate(Routes.HEART_FORM)
                            },
                            onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                            onOpenHistory = { navController.navigate(Routes.HISTORY) },
                            onOpenSettings = { navController.navigate(Routes.PROFILE) },
                            onOpenAssessmentDetail = { id ->
                                navController.navigate("${Routes.RESULT_BASE}/$id")
                            }
                        )
                    }

                    composable(Routes.ANALYTICS) {
                        AnalyticsScreen(assessments = assessments)
                    }

                    composable(Routes.HISTORY) {
                        HistoryScreen(
                            assessments = assessments,
                            onViewDetails = { id -> navController.navigate("${Routes.RESULT_BASE}/$id") },
                            onDeleteAssessment = { id -> viewModel.deleteAssessment(id) }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileSettingsScreen(
                            user = user,
                            preferences = preferences,
                            backendState = backendState,
                            onUpdateProfile = { name, age, gender, h, w, cond, consent ->
                                viewModel.updateProfileDetails(name, age, gender, h, w, cond, consent)
                            },
                            onUpdateConsent = { viewModel.updateConsent(it) },
                            onSaveAndTestBackend = { url, demo -> viewModel.saveAndTestMlBackend(url, demo) },
                            onToggleDemoMode = { viewModel.setDemoModeEnabled(it) },
                            onChangePassword = { cur, next, cb -> viewModel.changePassword(cur, next, cb) },
                            onExportJson = { viewModel.exportJsonForCurrentUser() },
                            onLogout = { viewModel.logout() },
                            onDeleteAccount = { viewModel.deleteAccount {} },
                            onShowMessage = { viewModel.showMessage(it) }
                        )
                    }

                    composable(Routes.DIABETES_FORM) {
                        DiabetesPredictionScreen(
                            form = diabetesForm,
                            errors = diabetesErrors,
                            uiState = predictionUiState,
                            onUpdateForm = { viewModel.updateDiabetesForm(it) },
                            onPrefillFromProfile = { viewModel.prefillDiabetesFromProfile() },
                            onReset = { viewModel.resetDiabetesForm() },
                            onPredict = { viewModel.submitDiabetesForm() },
                            onOpenSettings = {
                                viewModel.clearPredictionNavigation()
                                navController.navigate(Routes.PROFILE)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.HEART_FORM) {
                        HeartPredictionScreen(
                            form = heartForm,
                            errors = heartErrors,
                            uiState = predictionUiState,
                            onUpdateForm = { viewModel.updateHeartForm(it) },
                            onPrefillFromProfile = { viewModel.prefillHeartFromProfile() },
                            onReset = { viewModel.resetHeartForm() },
                            onPredict = { viewModel.submitHeartForm() },
                            onOpenSettings = {
                                viewModel.clearPredictionNavigation()
                                navController.navigate(Routes.PROFILE)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.RESULT_WITH_ARG,
                        arguments = listOf(navArgument("assessmentId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val assessmentId = backStackEntry.arguments?.getString("assessmentId")
                        val assessment = assessments.firstOrNull { it.id == assessmentId }
                        PredictionResultScreen(
                            assessment = assessment,
                            patientName = user.fullName,
                            onRetake = { type ->
                                val target = if (type == "DIABETES") Routes.DIABETES_FORM else Routes.HEART_FORM
                                navController.navigate(target) {
                                    popUpTo(Routes.DASHBOARD)
                                }
                            },
                            onBack = { navController.popBackStack() },
                            onShowMessage = { viewModel.showMessage(it) }
                        )
                    }
                }
            }
        }
    }
}
