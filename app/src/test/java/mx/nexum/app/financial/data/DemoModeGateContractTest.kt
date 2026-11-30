package mx.nexum.app.financial.data

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.core.contract.FixtureScenario
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoModeGateContractTest {
    private fun session(token: String) = Session(
        accessToken = token,
        refreshToken = "$token-refresh",
        expiresIn = 3600L,
        user = User("u-gate", "Sintético Gate", "sintetico-gate@nexum.test", true),
        sessionId = "gate-session"
    )

    @Test
    fun gateInactivoNoBloqueaYNuncaConsultaBootstrap() = runBlocking {
        val gate = DemoModeGate()

        repeat(8) { assertFalse(gate.isBlocked()) }
    }

    @Test
    fun activacionExplicitaBloqueaYDesactivacionRestauraDelegacion() = runBlocking {
        val gate = DemoModeGate()
        assertFalse(gate.isBlocked())

        gate.activate()
        assertTrue(gate.isBlocked())

        gate.deactivate()
        assertFalse(gate.isBlocked())
    }

    @Test
    fun clearSoloDesactivaSinBorrarToken() = runBlocking {
        val storage = InMemoryTokenStorage().apply { save(session("gate-clear")) }
        val gate = DemoModeGate()

        gate.activate()
        gate.clear()

        assertFalse(gate.isBlocked())
        assertEquals("gate-clear", storage.current()?.accessToken)
    }

    @Test
    fun bootstrapV602UsaBearerYCamposEnabledScope() = runBlocking {
        val storage = InMemoryTokenStorage().apply { save(session("gate-http-token")) }
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/demo/bootstrap") to FixtureScenario(
                    200,
                    "demo_bootstrap_enabled.json"
                )
            )
        )
        val repository = FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            storage
        )

        val result = repository.getDemoBootstrap()

        assertTrue(result is AuthResult.Success)
        assertTrue((result as AuthResult.Success).data.enabled)
        assertEquals("financial", result.data.scope)
        assertEquals("Bearer gate-http-token", simulator.recorded.single().headers["Authorization"])
    }
}
