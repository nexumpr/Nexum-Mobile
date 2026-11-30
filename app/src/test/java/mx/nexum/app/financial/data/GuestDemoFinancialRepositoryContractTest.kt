package mx.nexum.app.financial.data

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuestDemoFinancialRepositoryContractTest {

    private class CountingRepository(
        base: FinancialRepository
    ) : FinancialRepository by base {
        var bootstrapCalls = 0
        var summaryCalls = 0
        var movementCalls = 0
        var profileCalls = 0
        var reminderCalls = 0

        override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> {
            bootstrapCalls++
            return AuthResult.Success(DemoBootstrapResponse(false, "remote"))
        }

        override suspend fun getFinancialSummary(): AuthResult<FinancialSummaryResponse> {
            summaryCalls++
            return AuthResult.Success(
                FinancialSummaryResponse(
                    income = 1.0,
                    fixedExpenses = 2.0,
                    variableExpenses = 3.0,
                    savings = 4.0,
                    available = 5.0,
                    currency = "MXN"
                )
            )
        }

        override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> {
            movementCalls++
            return AuthResult.Success(emptyList())
        }

        override suspend fun updateProfile(
            displayName: String,
            ifMatch: String?
        ): AuthResult<mx.nexum.app.financial.data.dto.UserProfileDto> {
            profileCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "delegate profile"))
        }

        override suspend fun deleteReminder(reminderId: String): AuthResult<Unit> {
            reminderCalls++
            return AuthResult.Success(Unit)
        }
    }

    private fun countingRepository(): CountingRepository {
        val storage = InMemoryTokenStorage()
        val base = FinancialRepositoryImpl(
            FixtureHttpSimulator(emptyMap()).retrofit().create(FinancialApiService::class.java),
            storage
        )
        return CountingRepository(base)
    }

    private fun repository(
        delegate: CountingRepository,
        gate: DemoModeGate
    ) = GuestDemoFinancialRepository(delegate, gate, GuestDemoData)

    @Test
    fun lecturasDemoSirvenDatosSinteticosSinLlamarRed() = runBlocking {
        val delegate = countingRepository()
        val gate = DemoModeGate().apply { activate() }
        val repository = repository(delegate, gate)

        val summary = repository.getFinancialSummary()
        val movements = repository.getMovements(null, null)
        val bootstrapFull = repository.getBootstrap(null)
        val profile = repository.getUserProfile()

        assertTrue(summary is AuthResult.Success)
        assertEquals(GuestDemoData.summary, (summary as AuthResult.Success).data)
        assertTrue(movements is AuthResult.Success)
        assertEquals(GuestDemoData.movementsLegacy, (movements as AuthResult.Success).data)
        assertTrue(bootstrapFull is AuthResult.Success)
        assertEquals(GuestDemoData.bootstrapFull, (bootstrapFull as AuthResult.Success).data)
        assertTrue(profile is AuthResult.Success)
        assertEquals(GuestDemoData.profile, (profile as AuthResult.Success).data)
        assertEquals(0, delegate.summaryCalls)
        assertEquals(0, delegate.movementCalls)
        assertEquals(0, delegate.bootstrapCalls)
        assertEquals(0, delegate.profileCalls)
    }

    @Test
    fun bootstrapDemoSiempreHabilitadoConScopeSandbox() = runBlocking {
        val delegate = countingRepository()
        val gate = DemoModeGate().apply { activate() }
        val repository = repository(delegate, gate)

        val result = repository.getDemoBootstrap()

        assertTrue(result is AuthResult.Success)
        assertEquals(DemoBootstrapResponse(true, "sandbox"), (result as AuthResult.Success).data)
        assertEquals(0, delegate.bootstrapCalls)
    }

    @Test
    fun mutacionesDemoSeBloqueanSinLlamarRed() = runBlocking {
        val delegate = countingRepository()
        val gate = DemoModeGate().apply { activate() }
        val repository = repository(delegate, gate)

        val profile = repository.updateProfile("Intruso", null)
        val reminder = repository.deleteReminder("synthetic_demo_rem")

        assertTrue(profile is AuthResult.Failure)
        assertEquals("Modo Demo: esta acción no está disponible.", (profile as AuthResult.Failure).error.message)
        assertEquals(false, (profile as AuthResult.Failure).error.retryable)
        assertTrue(reminder is AuthResult.Failure)
        assertEquals("Modo Demo: esta acción no está disponible.", (reminder as AuthResult.Failure).error.message)
        assertEquals(0, delegate.profileCalls)
        assertEquals(0, delegate.reminderCalls)
    }

    @Test
    fun conGateInactivoDelegaLecturasYEscrituras() = runBlocking {
        val delegate = countingRepository()
        val gate = DemoModeGate()
        val repository = repository(delegate, gate)

        val summary = repository.getFinancialSummary()
        val bootstrap = repository.getDemoBootstrap()
        repository.deleteReminder("remote-rem")

        assertTrue(summary is AuthResult.Success)
        assertEquals(1.0, (summary as AuthResult.Success).data.income, 0.0)
        assertTrue(bootstrap is AuthResult.Success)
        assertEquals(false, (bootstrap as AuthResult.Success).data.enabled)
        assertEquals(1, delegate.summaryCalls)
        assertEquals(1, delegate.bootstrapCalls)
        assertEquals(1, delegate.reminderCalls)
    }
}
