package mx.nexum.app.financial.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowsLeftRight
import compose.icons.tablericons.BuildingBank
import compose.icons.tablericons.ChartBar
import compose.icons.tablericons.CircleCheck
import compose.icons.tablericons.Home
import compose.icons.tablericons.Settings
import compose.icons.tablericons.Target
import compose.icons.tablericons.User
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthRepositoryImpl
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.RetrofitAuthRepositoryApi
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.TokenStorage
import mx.nexum.app.auth.data.network.NetworkModule
import mx.nexum.app.auth.ui.ActiveSessionsScreen
import mx.nexum.app.auth.ui.AuthEffect
import mx.nexum.app.auth.ui.ChangePasswordScreen
import mx.nexum.app.auth.ui.ChangePasswordViewModel
import mx.nexum.app.auth.ui.ConfirmEmailVerificationIntent
import mx.nexum.app.auth.ui.ConfirmEmailVerificationScreen
import mx.nexum.app.auth.ui.ConfirmEmailVerificationViewModel
import mx.nexum.app.auth.ui.EmailVerificationViewModel
import mx.nexum.app.auth.ui.SessionsIntent
import mx.nexum.app.auth.ui.SessionsViewModel
import mx.nexum.app.core.di.DefaultAppContainer
import mx.nexum.app.financial.data.DemoModeGate
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.GatedFinancialRepository
import mx.nexum.app.financial.data.GuestDemoData
import mx.nexum.app.financial.data.GuestDemoFinancialRepository
import mx.nexum.app.financial.data.network.FinancialApiService
import mx.nexum.app.financial.data.streak.SharedPreferencesStreakStore
import mx.nexum.app.financial.data.streak.StreakRepositoryImpl
import mx.nexum.app.financial.domain.streak.GetUserStreakUseCase
import mx.nexum.app.financial.session.DemoExitTarget
import mx.nexum.app.financial.session.DemoSessionController
import mx.nexum.app.financial.session.rememberDemoSession

sealed class MainTab(val title: String, val icon: ImageVector) {
    object Summary : MainTab("Resumen", TablerIcons.Home)
    object Movements : MainTab("Movimientos", TablerIcons.ArrowsLeftRight)
    object Recurring : MainTab("Pagos", TablerIcons.CircleCheck)
    object Goals : MainTab("Metas", TablerIcons.Target)
    object Budgets : MainTab("Presupuestos", TablerIcons.BuildingBank)
    object Analytics : MainTab("Analítica", TablerIcons.ChartBar)
    object Profile : MainTab("Perfil", TablerIcons.User)
    object Settings : MainTab("Ajustes", TablerIcons.Settings)
}

class FinancialViewModelFactory(
    private val financialRepository: FinancialRepository,
    private val bootstrapRepository: FinancialRepository = financialRepository,
    private val tokenStorage: TokenStorage,
    private val authRepository: AuthRepository,
    private val onThemeChanged: (Boolean) -> Unit,
    private val getUserStreakUseCase: GetUserStreakUseCase? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(FinancialSummaryViewModel::class.java) -> {
                val viewModel = if (getUserStreakUseCase != null) {
                    FinancialSummaryViewModel(financialRepository, getUserStreakUseCase)
                } else {
                    FinancialSummaryViewModel(financialRepository)
                }
                viewModel as T
            }
            modelClass.isAssignableFrom(MovementsListViewModel::class.java) -> MovementsListViewModel(financialRepository) as T
            modelClass.isAssignableFrom(RegisterMovementViewModel::class.java) -> RegisterMovementViewModel(financialRepository) as T
            modelClass.isAssignableFrom(RecurringPaymentsViewModel::class.java) -> RecurringPaymentsViewModel(financialRepository) as T
            modelClass.isAssignableFrom(GoalsViewModel::class.java) -> GoalsViewModel(financialRepository) as T
            modelClass.isAssignableFrom(BudgetsViewModel::class.java) -> BudgetsViewModel(financialRepository) as T
            modelClass.isAssignableFrom(IncomeViewModel::class.java) -> IncomeViewModel(financialRepository) as T
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> OnboardingViewModel(financialRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(financialRepository) as T
            modelClass.isAssignableFrom(PrivacyNoticeViewModel::class.java) -> PrivacyNoticeViewModel(financialRepository) as T
            modelClass.isAssignableFrom(HelpEducationViewModel::class.java) -> HelpEducationViewModel(financialRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(tokenStorage, onThemeChanged, bootstrapRepository, authRepository) as T
            modelClass.isAssignableFrom(AnalyticsViewModel::class.java) -> AnalyticsViewModel(financialRepository) as T
            modelClass.isAssignableFrom(NotificationsViewModel::class.java) -> NotificationsViewModel(financialRepository, tokenStorage) as T
            modelClass.isAssignableFrom(RemindersViewModel::class.java) -> RemindersViewModel(financialRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

private class AccountDeletionCleanup {
    var delegate: suspend () -> Unit = {}
    suspend fun run() = delegate()
}

@SuppressLint("MissingPermission")
private fun hasActiveNetwork(context: Context): Boolean = try {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
} catch (_: SecurityException) {
    true
}

@Composable
fun MainAppShell(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    onLogout: () -> Unit = {},
    demoSession: DemoSessionController? = null,
    guestDemo: Boolean = false,
    onExitDemo: (DemoExitTarget) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf<MainTab>(MainTab.Summary) }
    var activeOverlay by remember { mutableStateOf<String?>(null) } // "privacy", "help", "sessions", "confirm_email", "notifications", "reminders", "voice", "export"
    var openManualMovementDialog by remember { mutableStateOf(false) }
    var piggyCelebrationKey by remember { mutableStateOf(0) }
    var homeStreakCelebrationKey by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val fallbackDemoSession = rememberDemoSession(context)
    val activeDemoSession = demoSession ?: fallbackDemoSession
    val accountDeletionCleanup = remember { AccountDeletionCleanup() }

    val tokenStorage = SharedTokenStorage.instance
    val baseFinancialRepository = remember {
        FinancialRepository.create(
            NetworkModule.financialRetrofit.create(FinancialApiService::class.java),
            tokenStorage
        ) { accountDeletionCleanup.run() }
    }
    val demoModeGate = remember(activeDemoSession) {
        DemoModeGate().also { activeDemoSession.bindGate(it) }
    }
    val gatedFinancialRepository = remember(baseFinancialRepository, demoModeGate) {
        GatedFinancialRepository(baseFinancialRepository, demoModeGate)
    }
    val financialRepository = remember(gatedFinancialRepository, demoModeGate) {
        GuestDemoFinancialRepository(gatedFinancialRepository, demoModeGate, GuestDemoData)
    }

    val streakStore = remember(context.applicationContext) {
        SharedPreferencesStreakStore(
            context.applicationContext.getSharedPreferences(
                SharedPreferencesStreakStore.FILE_NAME,
                Context.MODE_PRIVATE
            )
        )
    }
    val streakRepository = remember(financialRepository, streakStore, demoModeGate) {
        StreakRepositoryImpl(
            store = streakStore,
            fetchMovements = { financialRepository.getMovementsForStreak() },
            isDemoActive = { demoModeGate.isBlocked() }
        )
    }
    val getUserStreakUseCase = remember(streakRepository) {
        GetUserStreakUseCase(streakRepository)
    }

    val authRepository = remember {
        AuthRepositoryImpl(
            api = RetrofitAuthRepositoryApi(),
            tokenStorage = SharedTokenStorage.instance,
            revokePushToken = { deviceRegistrationId ->
                when (val result = financialRepository.deletePushToken(deviceRegistrationId)) {
                    is AuthResult.Success -> true
                    is AuthResult.Failure -> result.error.statusCode == 404
                }
            },
            hasNetwork = { hasActiveNetwork(context) },
            onLocalCleanup = {
                (context.applicationContext as? DefaultAppContainer)?.cacheManager?.clearAll()
                streakStore.clear()
                mx.nexum.app.core.offline.OfflineRuntime.clearPrivateData()
                mx.nexum.app.core.push.PushSync.reset(context)
            },
            pausePushSync = { block -> mx.nexum.app.core.push.PushSync.exclusive(context, block) }
        )
    }

    LaunchedEffect(authRepository) {
        accountDeletionCleanup.delegate = { authRepository.purgeLocalState() }
    }

    val factory = remember(financialRepository, baseFinancialRepository, authRepository, getUserStreakUseCase) {
        FinancialViewModelFactory(
            financialRepository,
            baseFinancialRepository,
            SharedTokenStorage.instance,
            authRepository,
            onThemeChanged,
            getUserStreakUseCase
        )
    }

    val summaryViewModel: FinancialSummaryViewModel = viewModel(factory = factory)
    val movementsViewModel: MovementsListViewModel = viewModel(factory = factory)
    val registerViewModel: RegisterMovementViewModel = viewModel(factory = factory)
    val recurringViewModel: RecurringPaymentsViewModel = viewModel(factory = factory)
    val goalsViewModel: GoalsViewModel = viewModel(factory = factory)
    val budgetsViewModel: BudgetsViewModel = viewModel(factory = factory)
    val analyticsViewModel: AnalyticsViewModel = viewModel(factory = factory)
    val notificationsViewModel: NotificationsViewModel = viewModel(factory = factory)
    val remindersViewModel: RemindersViewModel = viewModel(factory = factory)
    val incomeViewModel: IncomeViewModel = viewModel(factory = factory)
    val onboardingViewModel: OnboardingViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
    val privacyViewModel: PrivacyNoticeViewModel = viewModel(factory = factory)
    val helpViewModel: HelpEducationViewModel = viewModel(factory = factory)

    fun exitDemo(target: DemoExitTarget? = null) {
        val exitTarget = activeDemoSession.exit(target ?: DemoExitTarget.LOGIN)
        demoModeGate.deactivate()
        settingsViewModel.onIntent(SettingsIntent.SetDemoActive(false))
        activeOverlay = null
        if (exitTarget != null) onExitDemo(exitTarget)
    }

    BackHandler(enabled = activeOverlay != null || selectedTab != MainTab.Summary) {
        if (activeOverlay != null) {
            activeOverlay = null
        } else if (selectedTab != MainTab.Summary) {
            selectedTab = MainTab.Summary
        }
    }

    val sessionsViewModel: SessionsViewModel = viewModel { SessionsViewModel(authRepository) }
    val changePasswordViewModel: ChangePasswordViewModel = viewModel { ChangePasswordViewModel(authRepository) }
    val changePasswordState by changePasswordViewModel.state.collectAsState()
    val emailVerificationViewModel: EmailVerificationViewModel = viewModel { EmailVerificationViewModel(authRepository, SharedTokenStorage.instance) }
    val confirmEmailVerificationViewModel: ConfirmEmailVerificationViewModel = viewModel { ConfirmEmailVerificationViewModel(authRepository, SharedTokenStorage.instance) }

    fun openVoiceOverlay() {
        registerViewModel.onIntent(RegisterMovementIntent.Reset)
        scope.launch {
            budgetsViewModel.loadBudgets()
            when (val result = financialRepository.getCategories()) {
                is AuthResult.Success -> registerViewModel.onIntent(
                    RegisterMovementIntent.CategoriesLoaded(result.data.filter { it.isActive })
                )

                is AuthResult.Failure -> registerViewModel.onIntent(
                    RegisterMovementIntent.CategoriesLoaded(emptyList())
                )
            }
        }
        activeOverlay = "voice"
    }

    fun openManualMovement() {
        selectedTab = MainTab.Movements
        movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
        budgetsViewModel.loadBudgets()
        openManualMovementDialog = true
    }

    fun registerPushToken(reason: String) {
        mx.nexum.app.core.push.PushSync.request(context, reason)
    }

    // Reconcilia el registro push cada vez que la app vuelve a primer plano (idempotente y deduplicado).
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START && tokenStorage.current() != null) {
                registerPushToken("app-start")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestNotificationPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) registerPushToken("permission-granted")
    }

    LaunchedEffect(Unit) {
        budgetsViewModel.loadBudgets()
        if (tokenStorage.current() == null) return@LaunchedEffect
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (permissionGranted) {
            registerPushToken("session-start")
        } else {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val summaryState by summaryViewModel.uiState.collectAsState()
    val movementsState by movementsViewModel.uiState.collectAsState()
    val registerState by registerViewModel.uiState.collectAsState()
    val recurringState by recurringViewModel.uiState.collectAsState()
    val goalsState by goalsViewModel.uiState.collectAsState()
    val budgetsState by budgetsViewModel.uiState.collectAsState()
    val analyticsState by analyticsViewModel.uiState.collectAsState()
    val notificationsState by notificationsViewModel.uiState.collectAsState()
    // Toque en una notificación push: abre la bandeja interna.
    LaunchedEffect(Unit) {
        mx.nexum.app.core.push.PushIntentBus.pendingOpen.collect { pending ->
            if (pending) {
                activeOverlay = "notifications"
                notificationsViewModel.loadNotifications()
                mx.nexum.app.core.push.PushIntentBus.pendingOpen.value = false
            }
        }
    }
    val remindersState by remindersViewModel.uiState.collectAsState()
    val incomeState by incomeViewModel.uiState.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val privacyState by privacyViewModel.uiState.collectAsState()
    val helpState by helpViewModel.uiState.collectAsState()

    val sessionsState by sessionsViewModel.state.collectAsState()
    val emailVerificationState by emailVerificationViewModel.uiState.collectAsState()
    val confirmEmailState by confirmEmailVerificationViewModel.state.collectAsState()

    // Refresh data whenever tab changes
    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            MainTab.Summary -> {
                summaryViewModel.onIntent(FinancialSummaryIntent.RefreshStreak())
                if (!analyticsViewModel.isLoaded) analyticsViewModel.onIntent(AnalyticsIntent.LoadAnalytics)
            }
            MainTab.Movements -> movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
            MainTab.Recurring -> recurringViewModel.onIntent(RecurringPaymentsIntent.LoadPayments)
            MainTab.Goals -> goalsViewModel.onIntent(GoalsIntent.LoadGoals)
            MainTab.Budgets -> budgetsViewModel.loadBudgets()
            MainTab.Analytics -> analyticsViewModel.loadAnalytics()
            MainTab.Profile -> profileViewModel.loadProfile()
            MainTab.Settings -> {}
        }
    }

    // Initialize switch state
    LaunchedEffect(isDarkTheme) {
        settingsViewModel.onIntent(SettingsIntent.ToggleTheme(isDarkTheme))
    }

    LaunchedEffect(guestDemo, activeDemoSession) {
        if (guestDemo) {
            activeDemoSession.startGuestDemo()
            settingsViewModel.onIntent(SettingsIntent.SetDemoActive(true))
        }
    }

    // arranque autenticado. Siembra el resumen sin tratar un fallo como sesión inválida.
    var catalogVersion by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(financialRepository, guestDemo) {
        if (guestDemo || tokenStorage.current() == null) return@LaunchedEffect
        val boot = runCatching { financialRepository.getBootstrap() }.getOrNull()
        if (boot is AuthResult.Success) {
            catalogVersion = boot.data.catalogVersion
            boot.data.financialSummary?.let { summaryViewModel.seedFromBootstrap(it) }
        }
    }

    // onboarding guiado, descartable (no bloquea el acceso).
    val onboardingState by onboardingViewModel.uiState.collectAsState()
    LaunchedEffect(onboardingState.loaded, onboardingState.done) {
        if (!guestDemo && onboardingState.loaded && !onboardingState.done && activeOverlay == null) {
            activeOverlay = "onboarding"
        }
    }
    LaunchedEffect(onboardingViewModel) {
        onboardingViewModel.effects.collect { effect ->
            if (effect is OnboardingEffect.NavigateToHome && activeOverlay == "onboarding") activeOverlay = null
        }
    }

    // Propagación centralizada: solo mutaciones confirmadas por el backend; sin polling.
    LaunchedEffect(Unit) {
        FinancialMutationBus.events.collect { m ->
            summaryViewModel.onIntent(FinancialSummaryIntent.LoadSummary)
            when (m.kind) {
                MutationKind.MOVEMENT, MutationKind.RECURRING_PAYMENT -> {
                    analyticsViewModel.onIntent(AnalyticsIntent.LoadAnalytics)
                    budgetsViewModel.loadBudgets()
                    if (m.source != "movements") movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
                    if (m.kind == MutationKind.RECURRING_PAYMENT) recurringViewModel.onIntent(RecurringPaymentsIntent.LoadPayments)
                }
                MutationKind.INCOME -> analyticsViewModel.onIntent(AnalyticsIntent.LoadAnalytics)
                MutationKind.CONTRIBUTION, MutationKind.GOAL -> {
                    if (m.source != "goals") goalsViewModel.onIntent(GoalsIntent.LoadGoals)
                    if (m.kind == MutationKind.CONTRIBUTION) movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
                }
                MutationKind.CONNECTIVITY -> {
                    analyticsViewModel.onIntent(AnalyticsIntent.LoadAnalytics)
                    budgetsViewModel.loadBudgets()
                    movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
                    goalsViewModel.onIntent(GoalsIntent.LoadGoals)
                    recurringViewModel.onIntent(RecurringPaymentsIntent.LoadPayments)
                    remindersViewModel.loadReminders()
                }
                MutationKind.BUDGETS, MutationKind.RECURRING -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        mx.nexum.app.core.offline.OfflineRuntime.state.writeBlocked.collect {
            Toast.makeText(context, mx.nexum.app.core.offline.OFFLINE_WRITE_MESSAGE, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(incomeViewModel) {
        incomeViewModel.effects.collect { effect ->
            if (effect is IncomeEffect.ShowToast) {
                Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                summaryViewModel.onIntent(FinancialSummaryIntent.LoadSummary)
            }
        }
    }

    LaunchedEffect(changePasswordViewModel) {
        changePasswordViewModel.effects.collect { effect ->
            when (effect) {
                is AuthEffect.NavigateToApp -> activeOverlay = null
                is AuthEffect.NavigateToLogin -> {
                    activeOverlay = null
                    streakStore.clear()
                    exitDemo()
                    onLogout()
                }
                is AuthEffect.ShowSnackbar -> Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()
                else -> Unit
            }
        }
    }

    LaunchedEffect(settingsViewModel) {
        settingsViewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.NavigateToLogin -> {
                    FinancialMutationBus.reset()
                    streakStore.clear()
                    exitDemo()
                    onLogout()
                }
                SettingsEffect.NavigateToPrivacy -> activeOverlay = "privacy"
                SettingsEffect.NavigateToHelp -> activeOverlay = "help"
                SettingsEffect.NavigateToDemo -> {
                    activeDemoSession.startSettingsDemo()
                    demoModeGate.activate()
                    settingsViewModel.onIntent(SettingsIntent.SetDemoActive(true))
                    selectedTab = MainTab.Summary
                    activeOverlay = null
                }
                SettingsEffect.NavigateToReminders -> {
                    remindersViewModel.loadReminders()
                    activeOverlay = "reminders"
                }
                SettingsEffect.NavigateToExport -> {
                    profileViewModel.onIntent(ProfileIntent.OpenExport)
                    activeOverlay = "export"
                }
                SettingsEffect.NavigateToChangePassword -> activeOverlay = "change_password"
                SettingsEffect.NavigateToIncome -> {
                    incomeViewModel.onIntent(IncomeIntent.LoadIncome)
                    activeOverlay = "income"
                }
                SettingsEffect.NavigateToActiveSessions -> {
                    sessionsViewModel.onIntent(SessionsIntent.LoadSessions)
                    activeOverlay = "sessions"
                }
                is SettingsEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(profileViewModel) {
        profileViewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.OpenExportOverlay -> activeOverlay = "export"
                else -> {}
            }
        }
    }

    LaunchedEffect(registerViewModel) {
        registerViewModel.effects.collect { effect ->
            when (effect) {
                is RegisterMovementEffect.MovementRegistered -> {
                    movementsViewModel.onIntent(MovementsListIntent.LoadMovements)
                    summaryViewModel.onIntent(FinancialSummaryIntent.LoadSummary)
                    summaryViewModel.onIntent(FinancialSummaryIntent.RefreshStreak(activityRecordedNow = true))
                    analyticsViewModel.onIntent(AnalyticsIntent.LoadAnalytics)
                }

                RegisterMovementEffect.CloseReview -> {
                    activeOverlay = null
                    registerViewModel.onIntent(RegisterMovementIntent.Reset)
                }

                else -> {}
            }
        }
    }

    // Al cerrar la verificación de correo se recarga el perfil para reflejar el estado real del servidor.
    var previousOverlay by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(activeOverlay) {
        if (previousOverlay == "confirm_email" && activeOverlay == null) profileViewModel.loadProfile()
        previousOverlay = activeOverlay
    }

    LaunchedEffect(goalsViewModel) {
        goalsViewModel.effects.collect { effect ->
            if (effect is GoalsEffect.ContributionCommitted) {
                piggyCelebrationKey++
                summaryViewModel.onIntent(FinancialSummaryIntent.RefreshStreak(activityRecordedNow = true))
                delay(1600)
            }
        }
    }

    LaunchedEffect(summaryViewModel) {
        summaryViewModel.effects.collect { effect ->
            when (effect) {
                is FinancialSummaryEffect.StreakLevelUp -> {
                    homeStreakCelebrationKey++
                    delay(1600)
                }

                is FinancialSummaryEffect.ShowToast ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
          Column {
            OfflineNotice()
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 16.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexumNavItem(MainTab.Summary, selectedTab == MainTab.Summary, { selectedTab = MainTab.Summary }, Modifier.weight(1f))
                    NexumNavItem(MainTab.Movements, selectedTab == MainTab.Movements, { selectedTab = MainTab.Movements }, Modifier.weight(1f))
                    Box(modifier = Modifier.weight(1.1f), contentAlignment = Alignment.Center) {
                        Surface(
                            onClick = ::openVoiceOverlay,
                            modifier = Modifier.offset(y = (-14).dp).size(58.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shadowElevation = 10.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Mic, contentDescription = "Registrar por voz", modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                    NexumNavItem(MainTab.Goals, selectedTab == MainTab.Goals || selectedTab == MainTab.Budgets, { if (selectedTab != MainTab.Budgets) selectedTab = MainTab.Goals }, Modifier.weight(1f))
                    NexumNavItem(MainTab.Analytics, selectedTab == MainTab.Analytics, { selectedTab = MainTab.Analytics }, Modifier.weight(1f))
                }
            }
          }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(Modifier.fillMaxSize()) {
            NexumTopBar(
                title = when (selectedTab) {
                    MainTab.Recurring -> "Pagos recurrentes"
                    MainTab.Profile -> "Perfil"
                    MainTab.Settings -> "Ajustes"
                    else -> null
                },
                greeting = if (guestDemo) "Invitado" else profileState.displayName,
                onBack = if (selectedTab in listOf(MainTab.Recurring, MainTab.Profile, MainTab.Settings)) ({ selectedTab = MainTab.Summary }) else null,
                onNotifications = {
                    notificationsViewModel.loadNotifications()
                    activeOverlay = "notifications"
                },
                onProfile = { selectedTab = MainTab.Profile },
                onSettings = { selectedTab = MainTab.Settings }
            )
            if (selectedTab == MainTab.Goals || selectedTab == MainTab.Budgets) {
                NexumSegmentedSwitch(
                    options = listOf("Metas", "Presupuestos"),
                    selectedIndex = if (selectedTab == MainTab.Goals) 0 else 1,
                    onSelect = { selectedTab = if (it == 0) MainTab.Goals else MainTab.Budgets }
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    MainTab.Summary -> FinancialSummaryScreen(
                        state = summaryState,
                        displayName = if (guestDemo) "Invitado" else profileState.displayName,
                        accountStatus = if (profileState.emailVerified) "Cuenta verificada" else "Verificación pendiente",
                        demoActive = settingsState.demoActive,
                        demoScope = settingsState.demoScope,
                        guestDemo = guestDemo,
                        streakCelebrationKey = homeStreakCelebrationKey,
                        onOpenSettings = { selectedTab = MainTab.Settings },
                        onOpenVoice = ::openVoiceOverlay,
                        onAddExpense = { openManualMovementDialog = true; selectedTab = MainTab.Movements },
                        onOpenRecurring = { selectedTab = MainTab.Recurring },
                        onOpenAnalytics = { selectedTab = MainTab.Analytics },
                        onOpenMovements = { selectedTab = MainTab.Movements },
                        onCreateAccount = { exitDemo(DemoExitTarget.REGISTER) },
                        onExitDemo = { exitDemo(DemoExitTarget.LOGIN) },
                        onRetry = { summaryViewModel.onIntent(FinancialSummaryIntent.LoadSummary) }
                    )
                    MainTab.Movements -> {
                        val userBudgetCategories = (budgetsState.budgetItems.map { it.categoryId } + budgetsState.budgetUsageItems.map { it.categoryId })
                            .filter { it.isNotBlank() }
                            .distinct()
                        MovementsScreen(
                            state = movementsState,
                            configuredBudgets = userBudgetCategories,
                            onIntent = movementsViewModel::onIntent,
                            requestAddMovement = openManualMovementDialog,
                            onAddMovementConsumed = { openManualMovementDialog = false }
                        )
                    }
                    MainTab.Recurring -> RecurringPaymentsScreen(state = recurringState, onIntent = recurringViewModel::onIntent)
                    MainTab.Goals -> GoalsScreen(
                        state = goalsState,
                        onIntent = goalsViewModel::onIntent,
                        celebrationKey = piggyCelebrationKey
                    )
                    MainTab.Budgets -> BudgetsScreen(
                        state = budgetsState,
                        onIntent = budgetsViewModel::onIntent,
                        onCreateMovement = { catId, desc, amt ->
                            movementsViewModel.onIntent(
                                MovementsListIntent.CreateMovement(
                                    description = desc,
                                    amount = amt,
                                    categoryId = catId,
                                    type = "expense"
                                )
                            )
                        },
                        expenseSaving = movementsState.isSaving,
                        expenseSuccessCount = movementsState.successCount,
                        expenseError = movementsState.errorMessage
                    )
                    MainTab.Analytics -> AnalyticsScreen(state = analyticsState, onIntent = analyticsViewModel::onIntent)
                    MainTab.Profile -> ProfileScreen(
                        state = profileState,
                        onIntent = profileViewModel::onIntent,
                        emailVerificationState = emailVerificationState,
                        onEmailVerificationIntent = emailVerificationViewModel::onIntent,
                        onNavigateToConfirmEmail = { activeOverlay = "confirm_email" }
                    )
                    MainTab.Settings -> SettingsScreen(state = settingsState, onIntent = settingsViewModel::onIntent)
                }
            }

            }
            }

            if (activeOverlay == "voice") {
                            val userBudgetCategories = (budgetsState.budgetItems.map { it.categoryId } + budgetsState.budgetUsageItems.map { it.categoryId })
                                .filter { it.isNotBlank() }
                                .distinct()
                            VoiceAssistantDialog(
                                state = registerState,
                                onDismiss = { activeOverlay = null },
                                onParseVoice = { text, callback ->
                                    scope.launch {
                                        when (val res = financialRepository.parseVoice(text, "es-MX")) {
                                            is AuthResult.Success -> callback(res.data, null)
                                            is AuthResult.Failure -> callback(null, res.error.message)
                                        }
                                    }
                                },
                                onIntent = registerViewModel::onIntent,
                                configuredBudgets = userBudgetCategories
                            )
            }

            if (activeOverlay != null && activeOverlay != "voice") {
                Dialog(
                    onDismissRequest = { activeOverlay = null },
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 24.dp)
                            .fillMaxHeight(0.9f)
                            .imePadding(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(1f)) {
                                when (activeOverlay) {
                                    "onboarding" -> OnboardingScreen(state = onboardingState, onIntent = onboardingViewModel::onIntent)
                                    "privacy" -> PrivacyNoticeScreen(state = privacyState, onIntent = privacyViewModel::onIntent)
                                    "help" -> HelpEducationScreen(
                                        state = helpState,
                                        onIntent = { helpViewModel.onIntent(it) }
                                    )
                                    "notifications" -> NotificationsScreen(state = notificationsState, onIntent = notificationsViewModel::onIntent)
                                    "reminders" -> RemindersScreen(state = remindersState, onIntent = remindersViewModel::onIntent)
                                    "export" -> ExportDataDialog(
                                        onDismiss = { activeOverlay = null },
                                        onCancel = {
                                            profileViewModel.onIntent(ProfileIntent.CancelExport)
                                            activeOverlay = null
                                        },
                                        exportData = profileState.exportData,
                                        isLoading = profileState.isExportLoading,
                                        errorMessage = profileState.exportError
                                    )
                                    "sessions" -> ActiveSessionsScreen(
                                        state = sessionsState,
                                        onIntent = { intent ->
                                            if (intent is SessionsIntent.NavigateBack) {
                                                activeOverlay = null
                                            } else {
                                                sessionsViewModel.onIntent(intent)
                                            }
                                        }
                                    )
                                    "income" -> IncomeScreen(state = incomeState, onIntent = incomeViewModel::onIntent)
                                    "change_password" -> ChangePasswordScreen(
                                        state = changePasswordState,
                                        onIntent = changePasswordViewModel::onIntent
                                    )
                                    "confirm_email" -> ConfirmEmailVerificationScreen(
                                        state = confirmEmailState,
                                        onIntent = { intent ->
                                            when (intent) {
                                                is ConfirmEmailVerificationIntent.NavigateToLogin -> activeOverlay = null
                                                is ConfirmEmailVerificationIntent.NavigateToRequestVerification -> activeOverlay = null
                                                else -> confirmEmailVerificationViewModel.onIntent(intent)
                                            }
                                        }
                                    )
                                }
                            }
                            if (activeOverlay != "export") {
                                TextButton(
                                    onClick = { activeOverlay = null },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                ) {
                                    Text("Cerrar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun MainTab.shortLabel(): String = when (this) {
    MainTab.Summary -> "Inicio"
    MainTab.Movements -> "Movs."
    MainTab.Recurring -> "Pagos"
    MainTab.Goals -> "Metas"
    MainTab.Budgets -> "Presup."
    MainTab.Analytics -> "Análisis"
    MainTab.Profile -> "Perfil"
    MainTab.Settings -> "Ajustes"
}

@Composable
private fun NexumNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .height(28.dp)
                .fillMaxWidth(0.82f)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.title,
                modifier = Modifier.size(22.dp),
                tint = tint
            )
        }
        Text(
            text = tab.shortLabel(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

/** Aviso discreto de modo sin conexión: solo lectura con los últimos datos disponibles. */
@Composable
private fun OfflineNotice() {
    val status by mx.nexum.app.core.offline.OfflineRuntime.state.status.collectAsState()
    if (!status.isOffline) return
    val last = status.lastLiveSyncMillis?.let {
        mx.nexum.app.core.ui.DateFormats.formatInstantDateTime(java.time.Instant.ofEpochMilli(it).toString())
    }
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text("Sin conexión", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(
                "Estás consultando tus últimos datos disponibles." + (last?.let { " Actualizado: $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            if (status.hasMissingData) {
                Text(mx.nexum.app.core.offline.OFFLINE_NO_DATA_MESSAGE, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}
