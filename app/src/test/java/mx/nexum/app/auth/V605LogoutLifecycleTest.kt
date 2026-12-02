package mx.nexum.app.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthApi
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthRepositoryImpl
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.LoginOutcome
import mx.nexum.app.auth.data.RefreshOutcome
import mx.nexum.app.auth.data.RegisterOutcome
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.LoginRequest
import mx.nexum.app.auth.data.dto.LoginResponse
import mx.nexum.app.auth.data.dto.RefreshRequest
import mx.nexum.app.auth.data.dto.RefreshResponse
import mx.nexum.app.auth.data.dto.RegisterRequest
import mx.nexum.app.auth.data.dto.RegisterResponse
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.auth.ui.AuthEffect
import mx.nexum.app.financial.ui.SettingsEffect
import mx.nexum.app.financial.ui.SettingsIntent
import mx.nexum.app.financial.ui.SettingsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class V605LogoutLifecycleTest {

    private val testDispatcher = StandardTestDispatcher()
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleSession() = Session(
        accessToken = "v605-access",
        refreshToken = "v605-refresh",
        expiresIn = 3600L,
        user = User("u1", "Usuario", "usuario@nexum.test", true),
        sessionId = "v605-session"
    )

    private fun fakeApi(onLogout: (String) -> Unit) = object : AuthApi {
        override suspend fun register(request: RegisterRequest): RegisterResponse = error("no")
        override suspend fun login(request: LoginRequest): LoginResponse = error("no")
        override suspend fun refresh(request: RefreshRequest): RefreshResponse = error("no")
        override suspend fun logout(accessToken: String) = onLogout(accessToken)
    }

    private fun source(path: String): String =
        File(projectRoot, path).readText()

    @Test
    fun logoutRevocaDispositivoAntesDeCerrarSesionYPurgaTodo() = runTest {
        val storage = InMemoryTokenStorage()
        storage.save(sampleSession())
        storage.saveDeviceRegistrationId("dev-v605")
        val order = mutableListOf<String>()

        val repository = AuthRepositoryImpl(
            api = fakeApi { order.add("logout") },
            tokenStorage = storage,
            revokePushToken = { deviceRegistrationId ->
                order.add("revoke:$deviceRegistrationId")
                true
            },
            hasNetwork = { true },
            onLocalCleanup = { order.add("cleanup") }
        )
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.sessionEffects.collect { effects.add(it) }
        }

        val result = repository.logout()

        assertTrue(result is AuthResult.Success)
        assertEquals(listOf("revoke:dev-v605", "logout", "cleanup"), order)
        assertNull(storage.current())
        assertNull(storage.deviceRegistrationId())
        assertTrue(effects.contains(AuthEffect.NavigateToLogin))
    }

    @Test
    fun logoutConRevocacionFallidaContinuaYPurgaDispositivo() = runTest {
        val storage = InMemoryTokenStorage()
        storage.save(sampleSession())
        storage.saveDeviceRegistrationId("dev-v605")
        val order = mutableListOf<String>()

        val repository = AuthRepositoryImpl(
            api = fakeApi { order.add("logout") },
            tokenStorage = storage,
            revokePushToken = { order.add("revoke"); false },
            hasNetwork = { true },
            onLocalCleanup = { order.add("cleanup") }
        )

        val result = repository.logout()

        assertTrue(result is AuthResult.Success)
        assertEquals(listOf("revoke", "logout", "cleanup"), order)
        assertNull(storage.deviceRegistrationId())
        assertNull(storage.current())
    }

    @Test
    fun logoutSinConectividadNoIntentaRevocacionYPurgaDispositivo() = runTest {
        val storage = InMemoryTokenStorage()
        storage.save(sampleSession())
        storage.saveDeviceRegistrationId("dev-v605")
        val order = mutableListOf<String>()

        val repository = AuthRepositoryImpl(
            api = fakeApi { order.add("logout") },
            tokenStorage = storage,
            revokePushToken = { order.add("revoke"); true },
            hasNetwork = { false },
            onLocalCleanup = { order.add("cleanup") }
        )

        val result = repository.logout()

        assertTrue(result is AuthResult.Success)
        assertEquals(listOf("logout", "cleanup"), order)
        assertNull(storage.deviceRegistrationId())
        assertNull(storage.current())
    }

    @Test
    fun logoutSinSesionActivaPurgaDispositivoYNoLlamaApi() = runTest {
        val storage = InMemoryTokenStorage()
        storage.saveDeviceRegistrationId("dev-v605")
        val order = mutableListOf<String>()

        val repository = AuthRepositoryImpl(
            api = fakeApi { order.add("logout") },
            tokenStorage = storage,
            onLocalCleanup = { order.add("cleanup") }
        )

        val result = repository.logout()

        assertTrue(result is AuthResult.Success)
        assertEquals(listOf("cleanup"), order)
        assertNull(storage.deviceRegistrationId())
    }

    @Test
    fun ajustesConfirmaLogoutRealYMuestraDialogo() = runTest {
        val storage = InMemoryTokenStorage()
        var logoutCalls = 0
        val authRepository = object : AuthRepository {
            override suspend fun register(request: RegisterRequest): AuthResult<RegisterOutcome> =
                AuthResult.Success(RegisterOutcome("u1", "onboarding_complete", false))

            override suspend fun login(request: LoginRequest): AuthResult<LoginOutcome> =
                AuthResult.Success(LoginOutcome(sampleSession()))

            override suspend fun refreshSession(): AuthResult<RefreshOutcome> =
                AuthResult.Success(RefreshOutcome(sampleSession()))

            override suspend fun logout(): AuthResult<Unit> {
                logoutCalls++
                return AuthResult.Success(Unit)
            }
        }
        val viewModel = SettingsViewModel(tokenStorage = storage, authRepository = authRepository)
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }

        viewModel.onIntent(SettingsIntent.RequestLogout)
        assertTrue(viewModel.currentState.showLogoutDialog)
        viewModel.onIntent(SettingsIntent.DismissLogoutDialog)
        assertFalse(viewModel.currentState.showLogoutDialog)

        viewModel.onIntent(SettingsIntent.RequestLogout)
        viewModel.onIntent(SettingsIntent.ConfirmLogout)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, logoutCalls)
        assertTrue(viewModel.currentState.isLoggedOut)
        assertFalse(viewModel.currentState.showLogoutDialog)
        assertTrue(effects.contains(SettingsEffect.NavigateToLogin))
        assertTrue(
            effects.any {
                it is SettingsEffect.ShowToast && it.message == "Sesión cerrada localmente."
            }
        )
    }

    @Test
    fun notificacionesPersistenIdDelDispositivoRegistrado() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/NotificationsViewModel.kt")
        assertTrue(code.contains("saveDeviceRegistrationId(result.data.id)"))
        assertFalse(code.contains("saveDeviceRegistrationId(token)"))
    }

    @Test
    fun fuentesDelCicloDeLogoutNoRegistranTokensNiIdentificadoresEnLogs() {
        val files = listOf(
            "app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt",
            "app/src/main/java/mx/nexum/app/financial/ui/NotificationsViewModel.kt",
            "app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt"
        )
        files.forEach { path ->
            val code = source(path)
            assertFalse(code.contains("android.util.Log"))
            assertFalse(code.contains("Log.d("))
            assertFalse(code.contains("Log.e("))
            assertFalse(code.contains("Log.i("))
        }
    }

    @Test
    fun mainAppShellCableaRevocacionConectividadLimpiezaYCancelacionDeExportacion() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt")
        assertTrue(code.contains("deletePushToken(deviceRegistrationId)"))
        assertTrue(code.contains("result.error.statusCode == 404"))
        assertTrue(code.contains("hasActiveNetwork(context)"))
        assertTrue(code.contains("cacheManager?.clearAll()"))
        assertTrue(code.contains("onCancel = {"))
        assertTrue(code.contains("ProfileIntent.CancelExport"))
    }

    @Test
    fun settingsScreenUsaDialogoDeConfirmacionDeLogout() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/SettingsScreen.kt")
        assertTrue(code.contains("SettingsIntent.RequestLogout"))
        assertTrue(code.contains("SettingsIntent.ConfirmLogout"))
        assertTrue(code.contains("state.showLogoutDialog"))
    }

    @Test
    fun salirDeDemoNoCierraSesionNiPurgaTokens() {
        val shell = source("app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt")
        val demoScreen = source("app/src/main/java/mx/nexum/app/financial/ui/DemoBootstrapScreen.kt")
        val exitBody = shell.substringAfter("fun exitDemo(").substringBefore("\n    }")

        assertTrue(shell.contains("demoModeGate.deactivate()"))
        assertTrue(exitBody.contains("activeDemoSession.exit("))
        assertTrue(exitBody.contains("onExitDemo(exitTarget)"))
        assertTrue(demoScreen.contains("text = \"Salir de la demo\""))
        assertFalse(exitBody.contains("logout"))
        assertFalse(exitBody.contains("purgeLocalState"))
        assertFalse(exitBody.contains("tokenStorage.clear"))
        assertFalse(demoScreen.contains("logout"))
        assertFalse(demoScreen.contains("tokenStorage"))
    }
}
