package mx.nexum.app.financial.data

import com.google.gson.JsonParser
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class E014AccountDeletionContractTest {
    private val deleteKey = FixtureHttpSimulator.key("DELETE", "/api/v1/users/me")

    private fun session() = Session(
        accessToken = "e014-access",
        refreshToken = "e014-refresh",
        expiresIn = 3600L,
        user = User("u-e014", "Sintético", "sintetico@nexum.test", true),
        sessionId = "e014-session"
    )

    private fun storage() = InMemoryTokenStorage().apply {
        save(session())
        saveDeviceRegistrationId("e014-device")
    }

    @Test
    fun payloadV602YPurgaEnFinallySinReintentar() = runBlocking {
        val simulator = FixtureHttpSimulator(
            mapOf(
                deleteKey to FixtureScenario(202, "delete_account_202_scheduled.json")
            )
        )
        val storage = storage()
        var cleanupCalls = 0
        val repository = FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            storage,
            suspend { cleanupCalls++; Unit }
        )

        val result = repository.deleteAccount("synthetic-current-password")

        assertTrue(result is AuthResult.Success)
        assertEquals("scheduled", (result as AuthResult.Success).data.status)
        assertEquals(1, cleanupCalls)
        assertNull(storage.current())
        assertNull(storage.deviceRegistrationId())
        assertEquals(1, simulator.recorded.size)

        val request = simulator.recorded.single()
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/users/me", request.path)
        assertEquals("Bearer e014-access", request.headers["Authorization"])
        assertNull(request.headers["Idempotency-Key"])
        val body = JsonParser.parseString(request.body).asJsonObject
        assertEquals("DELETE_MY_ACCOUNT", body.get("confirmation").asString)
        assertEquals("synthetic-current-password", body.get("currentPassword").asString)
        assertFalse(body.has("password"))
    }

    @Test
    fun erroresDeValidacionYCredencialesConservanLaSesion() = runBlocking {
        listOf(
            "error_e014_invalid_current_password.json" to "currentPassword: does_not_match",
            "error_401.json" to null
        ).forEach { (fixture, detail) ->
            val simulator = FixtureHttpSimulator(mapOf(deleteKey to FixtureScenario(422, fixture)))
            val storage = storage()
            var cleanupCalls = 0
            val repository = FinancialRepositoryImpl(
                simulator.retrofit().create(FinancialApiService::class.java),
                storage,
                suspend { cleanupCalls++; Unit }
            )

            val result = repository.deleteAccount("wrong-synthetic-password")

            assertTrue(fixture, result is AuthResult.Failure)
            val error = (result as AuthResult.Failure).error
            if (detail != null) assertTrue(error.message, error.message.contains(detail))
            assertEquals(0, cleanupCalls)
            assertNotNullSynthetic(storage)
            assertEquals(1, simulator.recorded.size)
        }
    }

    @Test
    fun timeoutAmbiguoPurgaSinReintentar() = runBlocking {
        val simulator = FixtureHttpSimulator(
            mapOf(deleteKey to FixtureScenario(statusCode = 408, timeout = true))
        )
        val storage = storage()
        var cleanupCalls = 0
        val repository = FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            storage,
            suspend { cleanupCalls++; Unit }
        )

        val result = repository.deleteAccount("synthetic-current-password")

        assertTrue(result is AuthResult.Failure)
        assertTrue((result as AuthResult.Failure).error.retryable)
        assertEquals(1, cleanupCalls)
        assertNull(storage.current())
        assertNull(storage.deviceRegistrationId())
        assertEquals(1, simulator.recorded.size)
    }

    private fun assertNotNullSynthetic(storage: InMemoryTokenStorage) {
        assertTrue(storage.current()?.accessToken == "e014-access")
        assertTrue(storage.deviceRegistrationId() == "e014-device")
    }
}
