package mx.nexum.app.financial.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.FinancialRepositoryImpl
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelDemoBootstrapTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun session() = Session(
        accessToken = "demo-vm-access",
        refreshToken = "demo-vm-refresh",
        expiresIn = 3600L,
        user = User("u-demo-vm", "Sintético Demo VM", "sintetico-demo@nexum.test", true),
        sessionId = "demo-vm-session"
    )

    private fun viewModelFor(
        result: AuthResult<DemoBootstrapResponse>
    ): Pair<SettingsViewModel, InMemoryTokenStorage> {
        val storage = InMemoryTokenStorage().apply { save(session()) }
        val delegate = FinancialRepositoryImpl(
            FixtureHttpSimulator(emptyMap()).retrofit().create(FinancialApiService::class.java),
            storage
        )
        val repository = object : FinancialRepository by delegate {
            override suspend fun getDemoBootstrap() = result
        }
        return SettingsViewModel(tokenStorage = storage, financialRepository = repository) to storage
    }

    @Test
    fun bootstrapHabilitadoPermiteEntradaDemoSinTocarSesion() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val (viewModel, storage) = viewModelFor(
            AuthResult.Success(DemoBootstrapResponse(true, "financial"))
        )
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.demoBootstrapEnabled)
        assertEquals("financial", viewModel.uiState.value.demoScope)

        viewModel.onIntent(SettingsIntent.OpenDemo)
        advanceUntilIdle()

        assertTrue(effects.contains(SettingsEffect.NavigateToDemo))
        assertEquals("demo-vm-access", storage.current()?.accessToken)
    }

    @Test
    fun bootstrapDeshabilitadoOcultaDemoYNoEmiteNavegacion() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val (viewModel, storage) = viewModelFor(
            AuthResult.Success(DemoBootstrapResponse(false, "financial"))
        )
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.demoBootstrapEnabled)

        viewModel.onIntent(SettingsIntent.OpenDemo)
        advanceUntilIdle()

        assertFalse(effects.contains(SettingsEffect.NavigateToDemo))
        assertEquals("demo-vm-access", storage.current()?.accessToken)
    }

    @Test
    fun falloBootstrapOcultaDemoYNuncaCierraSesion() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val failure: AuthResult<DemoBootstrapResponse> = AuthResult.Failure(
            AuthError(
                kind = AuthErrorKind.SERVICE_UNAVAILABLE,
                message = "Servicio sintético no disponible.",
                retryable = true,
                statusCode = 503
            )
        )
        val (viewModel, storage) = viewModelFor(failure)
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.demoBootstrapEnabled)

        viewModel.onIntent(SettingsIntent.OpenDemo)
        advanceUntilIdle()

        assertFalse(effects.contains(SettingsEffect.NavigateToDemo))
        assertEquals("demo-vm-access", storage.current()?.accessToken)
    }

    @Test
    fun demoActiveSoloCambiaConIntentExplicito() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val (viewModel, _) = viewModelFor(
            AuthResult.Success(DemoBootstrapResponse(true, "financial"))
        )
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.demoActive)

        viewModel.onIntent(SettingsIntent.SetDemoActive(true))
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.demoActive)

        viewModel.onIntent(SettingsIntent.SetDemoActive(false))
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.demoActive)
    }
}
