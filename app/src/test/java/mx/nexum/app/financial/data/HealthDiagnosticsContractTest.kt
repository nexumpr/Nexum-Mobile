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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HealthDiagnosticsContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun session() = Session(
        accessToken = "health-access",
        refreshToken = "health-refresh",
        expiresIn = 3600L,
        user = User("u-health", "Sintético Health", "sintetico-health@nexum.test", true),
        sessionId = "health-session"
    )

    private fun repositoryFor(simulator: FixtureHttpSimulator): FinancialRepositoryImpl =
        FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            InMemoryTokenStorage().apply { save(session()) }
        )

    @Test
    fun liveYReadySonPublicosYDevuelvenEstadoSintetico() = runBlocking {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/health/live") to FixtureScenario(
                    200,
                    "health_success.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/health/ready") to FixtureScenario(
                    200,
                    "health_success.json"
                )
            )
        )
        val repository = repositoryFor(simulator)

        val live = repository.getHealthLive()
        val ready = repository.getHealthReady()

        assertTrue(live is AuthResult.Success)
        assertEquals("ok", (live as AuthResult.Success).data.status)
        assertTrue(ready is AuthResult.Success)
        assertEquals("ok", (ready as AuthResult.Success).data.status)
        assertEquals(2, simulator.recorded.size)
        simulator.recorded.forEach { request ->
            assertNull(request.headers["Authorization"])
            assertEquals(0L, request.contentLength)
        }
    }

    @Test
    fun error503NoCierraSesionNiBorraToken() = runBlocking {
        val storage = InMemoryTokenStorage().apply { save(session()) }
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/health/live") to FixtureScenario(
                    503,
                    "health_live_503.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/health/ready") to FixtureScenario(
                    503,
                    "health_ready_503.json"
                )
            )
        )
        val repository = FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            storage
        )

        val results = listOf(repository.getHealthLive(), repository.getHealthReady())

        results.forEach { result ->
            assertTrue(result is AuthResult.Failure)
            val error = (result as AuthResult.Failure).error
            assertTrue(error.retryable)
            assertEquals(503, error.statusCode)
        }
        assertEquals("health-access", storage.current()?.accessToken)
    }

    @Test
    fun uiNoContieneSondasDeDiagnostico() {
        val uiDir = File(projectRoot, "app/src/main/java/mx/nexum/app/financial/ui")
        val offenders = uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter {
                val source = it.readText()
                source.contains("getHealthLive") || source.contains("getHealthReady")
            }
            .map { it.name }
            .toList()

        assertTrue(offenders.toString(), offenders.isEmpty())
    }
}
