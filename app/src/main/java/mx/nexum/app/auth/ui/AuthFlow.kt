package mx.nexum.app.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthRepositoryImpl
import mx.nexum.app.auth.data.SharedTokenStorage
import androidx.compose.ui.tooling.preview.Preview
import mx.nexum.app.financial.session.DemoExitTarget
import mx.nexum.app.financial.session.rememberDemoSession
import mx.nexum.app.financial.ui.MainAppShell
import mx.nexum.app.ui.theme.NexumTheme

enum class AuthScreen { Login, Register, ForgotPassword, ResetPassword, Gate, App }

class AuthFlowViewModel : ViewModel() {
    val repository: AuthRepository = AuthRepositoryImpl(
        mx.nexum.app.auth.data.RetrofitAuthRepositoryApi(),
        SharedTokenStorage.instance
    ).also { mx.nexum.app.auth.data.network.NetworkModule.sessionRepository = it }
}

/** E012: GET users/me con renovación E003 ante token ausente/vencido. Solo `emailVerified` del servidor decide. */
private fun emailChecker(repository: AuthRepository) = ServerEmailStatusChecker(
    tokenStorage = SharedTokenStorage.instance,
    fetchProfile = { bearer ->
        val api = mx.nexum.app.auth.data.network.NetworkModule.retrofit
            .create(mx.nexum.app.financial.data.network.FinancialApiService::class.java)
        val r = api.getUserProfile(bearer)
        ProfileReply(r.code(), if (r.isSuccessful) r.body()?.emailVerified else null)
    },
    refresh = { repository.refreshSession() }
)

@Composable
fun AuthFlow(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val flowViewModel: AuthFlowViewModel = viewModel()
    val repository = flowViewModel.repository
    val registerViewModel: RegisterViewModel = viewModel {
        RegisterViewModel(
            repository,
            frequenciesProvider = {
                mx.nexum.app.auth.data.network.NetworkModule.retrofit
                    .create(mx.nexum.app.financial.data.network.FinancialApiService::class.java)
                    .getFrequencies().items
            }
        )
    }
    val loginViewModel: LoginViewModel = viewModel { LoginViewModel(repository) }
    val accessViewModel: EmailAccessViewModel = viewModel {
        EmailAccessViewModel(
            EmailAccessPorts(
                checkStatus = emailChecker(repository)::check,
                requestVerification = { repository.requestEmailVerification() },
                confirm = { repository.confirmEmailVerification(it) },
                currentEmail = { SharedTokenStorage.instance.current()?.user?.email.orEmpty() },
                logout = { repository.logout() },
                offlineAccessAllowed = {
                    val t = SharedTokenStorage.instance.current()
                    mx.nexum.app.core.offline.OfflineAccessPolicy.allows(
                        mx.nexum.app.core.offline.OfflineRuntime.access?.load(), t?.user?.id, t?.sessionId, System.currentTimeMillis()
                    ).also { if (it) mx.nexum.app.core.offline.OfflineRuntime.writesLocked = true }
                },
                onVerified = {
                    mx.nexum.app.core.offline.OfflineRuntime.writesLocked = false
                    val t = SharedTokenStorage.instance.current()
                    val uid = t?.user?.id
                    if (uid != null) {
                        mx.nexum.app.core.offline.OfflineRuntime.blobs?.purgeExcept(uid)
                        mx.nexum.app.core.offline.OfflineRuntime.access?.save(
                            mx.nexum.app.core.offline.VerifiedRecord(uid, t.sessionId, System.currentTimeMillis())
                        )
                    }
                },
                onNotVerified = { mx.nexum.app.core.offline.OfflineRuntime.access?.clear() }
            )
        )
    }
    val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel { ForgotPasswordViewModel(repository) }
    val resetPasswordViewModel: ResetPasswordViewModel = viewModel { ResetPasswordViewModel(repository) }

    // Restaura la sesión persistida (almacenamiento cifrado) al iniciar en frío.
    var screenName by rememberSaveable {
        mutableStateOf(if (SharedTokenStorage.instance.current() != null) AuthScreen.Gate.name else AuthScreen.Login.name)
    }
    var guestDemo by rememberSaveable { mutableStateOf(false) }
    val rawScreen = remember(screenName) { runCatching { AuthScreen.valueOf(screenName) }.getOrDefault(AuthScreen.Login) }
    val context = LocalContext.current
    val demoSession = rememberDemoSession(context)
    // Valida la sesión restaurada: si el refresh es rechazado de forma definitiva, se vuelve a Login.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (screenName == AuthScreen.Gate.name && !guestDemo && SharedTokenStorage.instance.current() != null) {
            val result = repository.refreshSession()
            if (result is mx.nexum.app.auth.data.AuthResult.Failure && !result.error.retryable) {
                SharedTokenStorage.instance.clear()
                screenName = AuthScreen.Login.name
            }
        }
    }

    fun exitGuestDemo(target: DemoExitTarget) {
        demoSession.exit(target)
        guestDemo = false
        screenName = when (target) {
            DemoExitTarget.LOGIN -> AuthScreen.Login.name
            DemoExitTarget.REGISTER -> AuthScreen.Register.name
        }
    }

    val accessState by accessViewModel.state.collectAsState()
    // Nada privado se compone sin verificación vigente: tampoco tras restaurar la actividad o el proceso.
    val screen = if (rawScreen == AuthScreen.App && !guestDemo && accessState.phase != AccessPhase.Verified) AuthScreen.Gate else rawScreen
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) accessViewModel.enforceOfflineLimit()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    // Cada entrada a la comprobación consulta E012; nada privado se compone hasta que el servidor confirme.
    LaunchedEffect(screen) {
        if (screen == AuthScreen.Gate) accessViewModel.check()
        if (screen == AuthScreen.Login) {
            mx.nexum.app.auth.ui.VerifiedAccess.isVerified = false
            mx.nexum.app.core.offline.OfflineRuntime.clearPrivateData() // sesión terminada o inválida: sin restos privados
            mx.nexum.app.core.offline.OfflineRuntime.access?.clear()
        }
    }
    LaunchedEffect(repository) {
        // Si la sesión se invalida durante la verificación (refresh rechazado), se vuelve a Login.
        repository.sessionEffects.collect { effect ->
            if (effect == AuthEffect.NavigateToLogin && screenName == AuthScreen.Gate.name) screenName = AuthScreen.Login.name
        }
    }
    LaunchedEffect(accessState.phase, screen) {
        if (screen == AuthScreen.Gate && accessState.phase == AccessPhase.Verified) screenName = AuthScreen.App.name
        if (accessState.phase == AccessPhase.SignedOut && screen != AuthScreen.Login && !guestDemo) screenName = AuthScreen.Login.name
        // El servidor dejó de confirmar la verificación: se restringe de inmediato.
        if (screen == AuthScreen.App && !guestDemo && accessState.phase == AccessPhase.Pending) screenName = AuthScreen.Gate.name
    }
    // Único orquestador de recuperación de conexión: sin reintentos en bucle ni solicitudes duplicadas.
    LaunchedEffect(Unit) {
        var last = 0L
        mx.nexum.app.core.offline.OfflineRuntime.connectivityRestored.collect {
            val now = System.currentTimeMillis()
            if (now - last < 3_000 || guestDemo || SharedTokenStorage.instance.current() == null) return@collect
            last = now
            mx.nexum.app.core.offline.OfflineRuntime.writesLocked = true
            if (screenName == AuthScreen.App.name) {
                accessViewModel.check(silent = true)?.join() // E003 si hace falta + E012
                if (accessViewModel.state.value.phase == AccessPhase.Verified && !accessViewModel.state.value.offlineAccess) {
                    mx.nexum.app.financial.ui.FinancialMutationBus.publish(mx.nexum.app.financial.ui.MutationKind.CONNECTIVITY, "connectivity")
                    mx.nexum.app.core.push.PushSync.request(context, "connectivity")
                }
            }
        }
    }

    val registerState by registerViewModel.state.collectAsState()
    val loginState by loginViewModel.state.collectAsState()
    val forgotPasswordState by forgotPasswordViewModel.state.collectAsState()
    val resetPasswordState by resetPasswordViewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = screen != AuthScreen.Login && screen != AuthScreen.Gate) {
        if (screen == AuthScreen.App && guestDemo) {
            exitGuestDemo(DemoExitTarget.LOGIN)
        } else if (screen != AuthScreen.Login && screen != AuthScreen.App && screen != AuthScreen.Gate) {
            screenName = AuthScreen.Login.name
        }
    }

    LaunchedEffect(loginViewModel, registerViewModel, forgotPasswordViewModel, resetPasswordViewModel, snackbarHostState) {
        launch {
            loginViewModel.effects.collect { effect ->
                when (effect) {
                    AuthEffect.NavigateToLogin -> screenName = AuthScreen.Login.name
                    AuthEffect.NavigateToRegister -> screenName = AuthScreen.Register.name
                    AuthEffect.NavigateToForgotPassword -> screenName = AuthScreen.ForgotPassword.name
                    is AuthEffect.NavigateToResetPassword -> screenName = AuthScreen.ResetPassword.name
                    AuthEffect.NavigateToApp -> {
                        accessViewModel.reset()
                        screenName = AuthScreen.Gate.name
                    }
                    AuthEffect.NavigateToGuestDemo -> {
                        demoSession.startGuestDemo()
                        guestDemo = true
                        screenName = AuthScreen.App.name
                    }
                    is AuthEffect.ShowSnackbar -> {
                        val result = snackbarHostState.showSnackbar(
                            message = effect.message,
                            actionLabel = if (effect.retry) "Reintentar" else null,
                            withDismissAction = true
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            loginViewModel.onIntent(LoginIntent.Submit)
                        }
                    }
                    else -> {}
                }
            }
        }
        launch {
            registerViewModel.effects.collect { effect ->
                when (effect) {
                    AuthEffect.NavigateToLogin -> screenName = AuthScreen.Login.name
                    AuthEffect.NavigateToRegister -> screenName = AuthScreen.Register.name
                    AuthEffect.NavigateToForgotPassword -> screenName = AuthScreen.ForgotPassword.name
                    is AuthEffect.NavigateToResetPassword -> screenName = AuthScreen.ResetPassword.name
                    AuthEffect.NavigateToApp -> {
                        accessViewModel.reset()
                        if (registerViewModel.state.value.verificationRequested) accessViewModel.markRequestedByRegistration()
                        screenName = AuthScreen.Gate.name
                    }
                    is AuthEffect.ShowSnackbar -> {
                        val result = snackbarHostState.showSnackbar(
                            message = effect.message,
                            actionLabel = if (effect.retry) "Reintentar" else null,
                            withDismissAction = true
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            registerViewModel.onIntent(RegisterIntent.Submit)
                        }
                    }
                    else -> {}
                }
            }
        }
        launch {
            forgotPasswordViewModel.effects.collect { effect ->
                when (effect) {
                    AuthEffect.NavigateToLogin -> screenName = AuthScreen.Login.name
                    is AuthEffect.NavigateToResetPassword -> screenName = AuthScreen.ResetPassword.name
                    is AuthEffect.ShowSnackbar -> {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                    else -> {}
                }
            }
        }
        launch {
            resetPasswordViewModel.effects.collect { effect ->
                when (effect) {
                    AuthEffect.NavigateToLogin -> screenName = AuthScreen.Login.name
                    AuthEffect.NavigateToForgotPassword -> screenName = AuthScreen.ForgotPassword.name
                    is AuthEffect.ShowSnackbar -> {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                    else -> {}
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (screen) {
                AuthScreen.Login -> LoginScreen(
                    state = loginState,
                    onIntent = loginViewModel::onIntent
                )

                AuthScreen.Register -> RegisterScreen(
                    state = registerState,
                    onIntent = registerViewModel::onIntent
                )

                AuthScreen.ForgotPassword -> ForgotPasswordScreen(
                    state = forgotPasswordState,
                    onIntent = forgotPasswordViewModel::onIntent
                )

                AuthScreen.ResetPassword -> ResetPasswordScreen(
                    state = resetPasswordState,
                    onIntent = resetPasswordViewModel::onIntent
                )

                AuthScreen.Gate -> when (accessState.phase) {
                    AccessPhase.Pending -> VerifyEmailScreen(
                        state = accessState,
                        onTokenChanged = accessViewModel::onTokenChanged,
                        onConfirm = accessViewModel::confirm,
                        onResend = accessViewModel::resend,
                        onRecheck = accessViewModel::check,
                        onSignOut = accessViewModel::signOut
                    )
                    AccessPhase.CheckFailed -> AccessCheckFailedScreen(
                        message = accessState.message,
                        onRetry = accessViewModel::check,
                        onSignOut = accessViewModel::signOut
                    )
                    else -> AccessCheckingScreen()
                }

                AuthScreen.App -> SessionScopedViewModels {
                    MainAppShell(
                    isDarkTheme = isDarkTheme,
                    onThemeChanged = onThemeChanged,
                    onLogout = { screenName = AuthScreen.Login.name },
                    demoSession = demoSession,
                    guestDemo = guestDemo,
                    onExitDemo = ::exitGuestDemo
                )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthFlowPreview() {
    NexumTheme {
        AuthFlow()
    }
}

/** Los ViewModels de la sesion autenticada se descartan al salir (logout) para no filtrar datos entre cuentas. */
@Composable
private fun SessionScopedViewModels(content: @Composable () -> Unit) {
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { content() }
}
