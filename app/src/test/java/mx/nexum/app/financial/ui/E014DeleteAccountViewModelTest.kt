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
import mx.nexum.app.financial.data.dto.DeleteAccountResponse
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class E014DeleteAccountViewModelTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun session() = Session(
        accessToken = "e014-vm-access",
        refreshToken = "e014-vm-refresh",
        expiresIn = 3600L,
        user = User("u-e014-vm", "Sintético VM", "sintetico-vm@nexum.test", true),
        sessionId = "e014-vm-session"
    )

    private fun repositoryFor(
        storage: InMemoryTokenStorage,
        result: AuthResult<DeleteAccountResponse>,
        onDelete: () -> Unit = {}
    ): FinancialRepository {
        val delegate = FinancialRepositoryImpl(
            FixtureHttpSimulator(emptyMap()).retrofit().create(FinancialApiService::class.java),
            storage
        )
        return object : FinancialRepository by delegate {
            override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> =
                AuthResult.Success(DemoBootstrapResponse(false, "sandbox"))

            override suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse> {
                onDelete()
                return result
            }
        }
    }

    private fun successResult() = AuthResult.Success(
        DeleteAccountResponse("del-synthetic", "scheduled", "2026-11-28T00:00:00Z", true)
    )

    private fun failureResult() = AuthResult.Failure(
        AuthError(
            kind = AuthErrorKind.VALIDATION,
            message = "Contraseña actual inválida · currentPassword: does_not_match"
        )
    )

    @Test
    fun confirmacionExitosaMuestraMensajeNavegaYPurgaSecretos() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val storage = InMemoryTokenStorage().apply { save(session()) }
        var cleanupCalls = 0
        val repository = repositoryFor(storage, successResult()) { cleanupCalls++ }
        val viewModel = SettingsViewModel(tokenStorage = storage, financialRepository = repository)
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }

        viewModel.onIntent(SettingsIntent.ShowDeleteAccountDialog)
        viewModel.onIntent(SettingsIntent.DeleteAccountPasswordChanged("synthetic-password"))
        viewModel.onIntent(SettingsIntent.DeleteAccountConfirmationTextChanged("DELETE_MY_ACCOUNT"))
        viewModel.onIntent(SettingsIntent.ConfirmDeleteAccount)
        advanceUntilIdle()

        assertTrue(effects.any {
            it is SettingsEffect.ShowToast && it.message == "Solicitud de eliminación programada. Tus sesiones han sido revocadas."
        })
        assertTrue(effects.contains(SettingsEffect.NavigateToLogin))
        assertEquals(1, cleanupCalls)
        assertEquals("", viewModel.currentState.deleteAccountPassword)
        assertEquals("", viewModel.currentState.deleteAccountConfirmationText)
        assertFalse(viewModel.currentState.showDeleteAccountDialog)
        assertTrue(viewModel.currentState.isLoggedOut)
    }

    @Test
    fun errorConDetailsConservaSesionYPurgaSecretos() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val storage = InMemoryTokenStorage().apply { save(session()) }
        val repository = repositoryFor(storage, failureResult())
        val viewModel = SettingsViewModel(tokenStorage = storage, financialRepository = repository)
        val effects = mutableListOf<SettingsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }

        viewModel.onIntent(SettingsIntent.ShowDeleteAccountDialog)
        viewModel.onIntent(SettingsIntent.DeleteAccountPasswordChanged("wrong-password"))
        viewModel.onIntent(SettingsIntent.DeleteAccountConfirmationTextChanged("DELETE_MY_ACCOUNT"))
        viewModel.onIntent(SettingsIntent.ConfirmDeleteAccount)
        advanceUntilIdle()

        val error = viewModel.currentState.deleteAccountError
        assertTrue(error.orEmpty(), error?.contains("currentPassword: does_not_match") == true)
        assertEquals("", viewModel.currentState.deleteAccountPassword)
        assertEquals("", viewModel.currentState.deleteAccountConfirmationText)
        assertTrue(viewModel.currentState.showDeleteAccountDialog)
        assertFalse(effects.contains(SettingsEffect.NavigateToLogin))
        assertTrue(storage.current()?.accessToken == "e014-vm-access")
    }

    @Test
    fun cancelarDialogoPurgaCamposDeMemoria() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val storage = InMemoryTokenStorage().apply { save(session()) }
        val repository = repositoryFor(storage, successResult())
        val viewModel = SettingsViewModel(tokenStorage = storage, financialRepository = repository)

        viewModel.onIntent(SettingsIntent.ShowDeleteAccountDialog)
        viewModel.onIntent(SettingsIntent.DeleteAccountPasswordChanged("synthetic-password"))
        viewModel.onIntent(SettingsIntent.DeleteAccountConfirmationTextChanged("DELETE_MY_ACCOUNT"))
        viewModel.onIntent(SettingsIntent.DismissDeleteAccountDialog)

        assertFalse(viewModel.currentState.showDeleteAccountDialog)
        assertEquals("", viewModel.currentState.deleteAccountPassword)
        assertEquals("", viewModel.currentState.deleteAccountConfirmationText)
        assertTrue(viewModel.currentState.deleteAccountError == null)
    }
}
