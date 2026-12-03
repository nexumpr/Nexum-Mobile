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

enum class AuthScreen { Login, Register, ForgotPassword, ResetPassword, App }

class AuthFlowViewModel : ViewModel() {
    val repository: AuthRepository = AuthRepositoryImpl(
        mx.nexum.app.auth.data.RetrofitAuthRepositoryApi(),
        SharedTokenStorage.instance
    ).also { mx.nexum.app.auth.data.network.NetworkModule.sessionRepository = it }
}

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
    val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel { ForgotPasswordViewModel(repository) }
    val resetPasswordViewModel: ResetPasswordViewModel = viewModel { ResetPasswordViewModel(repository) }

    // Restaura la sesión persistida (almacenamiento cifrado) al iniciar en frío.
    var screenName by rememberSaveable {
        mutableStateOf(if (SharedTokenStorage.instance.current() != null) AuthScreen.App.name else AuthScreen.Login.name)
    }
    var guestDemo by rememberSaveable { mutableStateOf(false) }
    val screen = remember(screenName) { runCatching { AuthScreen.valueOf(screenName) }.getOrDefault(AuthScreen.Login) }
    val demoSession = rememberDemoSession(LocalContext.current)
    // Valida la sesión restaurada: si el refresh es rechazado de forma definitiva, se vuelve a Login.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (screenName == AuthScreen.App.name && !guestDemo && SharedTokenStorage.instance.current() != null) {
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

    val registerState by registerViewModel.state.collectAsState()
    val loginState by loginViewModel.state.collectAsState()
    val forgotPasswordState by forgotPasswordViewModel.state.collectAsState()
    val resetPasswordState by resetPasswordViewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = screen != AuthScreen.Login) {
        if (screen == AuthScreen.App && guestDemo) {
            exitGuestDemo(DemoExitTarget.LOGIN)
        } else if (screen != AuthScreen.Login && screen != AuthScreen.App) {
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
                    AuthEffect.NavigateToApp -> screenName = AuthScreen.App.name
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
                    AuthEffect.NavigateToApp -> screenName = AuthScreen.App.name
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
