package mx.nexum.app.financial.data

import kotlinx.coroutines.test.runTest
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.core.contract.FixtureScenario
import mx.nexum.app.core.testing.FakeTokenStorage
import mx.nexum.app.financial.data.dto.CreateRecurringPaymentOleada2Request
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialRepositoryE033ErrorTest {

    @Test
    fun errorE033ExponeFieldReasonEnAuthError() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("POST", "/api/v1/recurring-payments") to FixtureScenario(
                    statusCode = 400,
                    fixture = "error_e033_invalid_request.json"
                )
            )
        )
        val repository = FinancialRepositoryImpl(
            simulator.retrofit().create(FinancialApiService::class.java),
            FakeTokenStorage()
        )

        val result = repository.createRecurringPaymentOleada2(
            CreateRecurringPaymentOleada2Request(
                name = "Renta",
                amount = "3500.00",
                currency = "MXN",
                frequency = "monthly",
                nextDueDate = "2026-12-28",
                type = "expense",
                startDate = "2026-11-28",
                dueDay = 28
            ),
            "synthetic-idempotency-e033"
        )

        assertTrue(result is AuthResult.Failure)
        val error = (result as AuthResult.Failure).error
        assertEquals(AuthErrorKind.VALIDATION, error.kind)
        assertEquals(400, error.statusCode)
        assertTrue(error.message.contains("startDate: debe tener formato YYYY-MM-DD"))
    }
}
