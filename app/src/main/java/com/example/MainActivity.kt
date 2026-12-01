package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.CourtFuelAiRepository
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.AthleteFirestoreRepository
import com.example.model.AiPromptMode
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.security.configureAppCheck
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.TopReadinessHeader
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.CourtFuelUiState
import com.example.viewmodel.CourtFuelViewModel
import com.example.viewmodel.SessionUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CourtFuelProTheme {
                AppEntryGate()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelIt: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val Destinations = listOf(
    NavDestination(
        tab = AppTab.DASHBOARD,
        labelIt = "Dashboard",
        labelEn = "Dashboard",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    NavDestination(
        tab = AppTab.MATCH_PROTOCOL,
        labelIt = "Match Day",
        labelEn = "Match Day",
        selectedIcon = Icons.Filled.SportsTennis,
        unselectedIcon = Icons.Outlined.SportsTennis
    ),
    NavDestination(
        tab = AppTab.SUPPLEMENT_STACK,
        labelIt = "Stack",
        labelEn = "Stack",
        selectedIcon = Icons.Filled.Medication,
        unselectedIcon = Icons.Outlined.Medication
    ),
    NavDestination(
        tab = AppTab.PROFILE,
        labelIt = "Profilo",
        labelEn = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

@Composable
fun AppEntryGate() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var authLanguage by remember { mutableStateOf(AppLanguage.IT) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = authLanguage,
            onToggleLanguage = {
                authLanguage = if (authLanguage == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT
            },
            onAuthSuccess = { /* authStateFlow updates automatically */ }
        )
    } else {
        key(user.uid) {
            AuthenticatedCourtFuelShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName.orEmpty(),
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedCourtFuelShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CourtFuelViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CourtFuelViewModel(
                    repository = AthleteFirestoreRepository(db),
                    aiRepo = CourtFuelAiRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()

    val performSignOut: () -> Unit = {
        signOutUser(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    when (val s = sessionState) {
        SessionUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianCanvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = OpticLime)
            }
        }
        is SessionUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianCanvas)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CrimsonAlert
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = performSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = OpticLime, contentColor = OnOpticLime)
                    ) {
                        Text("Esci / Riprova")
                    }
                }
            }
        }
        is SessionUiState.NeedsOnboarding -> {
            OnboardingScreen(
                initialDisplayName = userDisplayName,
                language = s.language,
                isSaving = s.isSaving,
                errorMessage = s.errorMessage,
                onToggleLanguage = viewModel::toggleOnboardingLanguage,
                onSignOut = performSignOut,
                onSubmitProfile = viewModel::submitOnboarding
            )
        }
        is SessionUiState.Ready -> {
            CourtFuelReadyScaffold(
                state = s.content,
                userEmail = userEmail,
                viewModel = viewModel,
                onSignOut = performSignOut
            )
        }
    }
}

@Composable
private fun CourtFuelReadyScaffold(
    state: CourtFuelUiState,
    userEmail: String?,
    viewModel: CourtFuelViewModel,
    onSignOut: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearToast()
        }
    }

    BackHandler(enabled = state.currentTab != AppTab.DASHBOARD) {
        viewModel.selectTab(AppTab.DASHBOARD)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianCanvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = GlassCardElevated,
                        contentColor = OpticLime,
                        actionColor = OpticLime
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = GlassCard,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        Destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            val label = if (state.language == AppLanguage.IT) dest.labelIt else dest.labelEn
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnOpticLime,
                                    selectedTextColor = OpticLime,
                                    indicatorColor = OpticLime,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.tab.testTag)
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = GlassCard,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Destinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            val label = if (state.language == AppLanguage.IT) dest.labelIt else dest.labelEn
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(text = label, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnOpticLime,
                                    selectedTextColor = OpticLime,
                                    indicatorColor = OpticLime,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.tab.testTag)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    TopReadinessHeader(
                        readinessPct = state.targets.glycogenReadinessPct,
                        language = state.language,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onOpenAiAssistant = {
                            val defaultMode = when (state.currentTab) {
                                AppTab.DASHBOARD -> AiPromptMode.TRAINING_LOAD_ADJUSTER
                                AppTab.MATCH_PROTOCOL -> AiPromptMode.MATCH_D1_PROTOCOL
                                AppTab.SUPPLEMENT_STACK -> AiPromptMode.SUPPLEMENT_OPTIMIZER
                                AppTab.PROFILE -> AiPromptMode.FREE_CONSULTATION
                            }
                            viewModel.openAiAssistant(defaultMode, autoRun = false)
                        }
                    )

                    Crossfade(
                        targetState = state.currentTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_transition",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 1040.dp)
                    ) { tab ->
                        when (tab) {
                            AppTab.DASHBOARD -> DashboardScreen(
                                state = state,
                                onSelectLoad = viewModel::selectTrainingLoad,
                                onToggleMealCheck = viewModel::toggleMealChecked,
                                onToggleMealSwap = viewModel::toggleMealSwapped,
                                onRegeneratePlanAi = {
                                    viewModel.openAiAssistant(AiPromptMode.TRAINING_LOAD_ADJUSTER, autoRun = true)
                                },
                                onOpenMatchTab = { viewModel.selectTab(AppTab.MATCH_PROTOCOL) }
                            )
                            AppTab.MATCH_PROTOCOL -> MatchProtocolScreen(
                                state = state,
                                onSelectStage = viewModel::selectMatchStage,
                                onSetDelay = viewModel::setDelayMinutes,
                                onAdjustMatchTime = viewModel::adjustMatchTimeBy,
                                onToggleMealCheck = viewModel::toggleMealChecked,
                                onToggleMealSwap = viewModel::toggleMealSwapped,
                                onRegenerateMatchAi = {
                                    viewModel.openAiAssistant(AiPromptMode.MATCH_D1_PROTOCOL, autoRun = true)
                                }
                            )
                            AppTab.SUPPLEMENT_STACK -> SupplementStackScreen(
                                state = state,
                                onToggleSupplementCheck = viewModel::toggleSupplementChecked,
                                onOptimizeStackAi = {
                                    viewModel.openAiAssistant(AiPromptMode.SUPPLEMENT_OPTIMIZER, autoRun = true)
                                }
                            )
                            AppTab.PROFILE -> ProfileScreen(
                                state = state,
                                userEmail = userEmail,
                                onUpdateProfile = viewModel::updateProfile,
                                onSignOut = onSignOut,
                                onDeleteAccountData = {
                                    viewModel.deleteCloudProfile(onDeleted = { /* snapshot emits null -> NeedsOnboarding */ })
                                }
                            )
                        }
                    }
                }
            }
        }

        AiAssistantSheet(
            isOpen = state.isAiSheetOpen,
            activeMode = state.activeAiMode,
            aiState = state.aiState,
            language = state.language,
            onDismiss = viewModel::closeAiAssistant,
            onSelectModeAndRun = { mode ->
                viewModel.runAiGeneration(mode, customQuery = null)
            },
            onSendCustomQuery = { query ->
                viewModel.runAiGeneration(AiPromptMode.FREE_CONSULTATION, customQuery = query)
            }
        )
    }
}
