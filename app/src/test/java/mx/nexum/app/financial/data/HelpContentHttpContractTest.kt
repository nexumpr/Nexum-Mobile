package mx.nexum.app.financial.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.core.contract.FixtureScenario
import mx.nexum.app.financial.data.dto.EducationTipDto
import mx.nexum.app.financial.data.dto.FaqItemDto
import mx.nexum.app.financial.data.network.FinancialApiService
import mx.nexum.app.financial.ui.HelpEducationIntent
import mx.nexum.app.financial.ui.HelpEducationViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class HelpContentHttpContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun session() = Session(
        accessToken = "help-public-access",
        refreshToken = "help-public-refresh",
        expiresIn = 3600L,
        user = User("u-help", "Sintético Help", "sintetico-help@nexum.test", true),
        sessionId = "help-session"
    )

    private fun repositoryFor(simulator: FixtureHttpSimulator): FinancialRepositoryImpl =
        FinancialRepositoryImpl(
            api = simulator.retrofit().create(FinancialApiService::class.java),
            tokenStorage = InMemoryTokenStorage().apply { save(session()) }
        )

    private fun fakeRepositoryFor(
        faqs: AuthResult<List<FaqItemDto>>,
        tips: AuthResult<List<EducationTipDto>>
    ): FinancialRepository {
        val delegate = FinancialRepositoryImpl(
            FixtureHttpSimulator(emptyMap()).retrofit().create(FinancialApiService::class.java),
            InMemoryTokenStorage()
        )
        return object : FinancialRepository by delegate {
            override suspend fun getFaq(locale: String?) = faqs
            override suspend fun getEducationTips(locale: String?) = tips
        }
    }

    @Test
    fun faqYTipsSonPublicosYUsanSoloCamposDeTexto() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/help/faq") to FixtureScenario(
                    200,
                    "faq_page_success.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/education/tips") to FixtureScenario(
                    200,
                    "tips_page_success.json"
                )
            )
        )
        val repository = repositoryFor(simulator)

        val faqs = repository.getFaq("es-MX")
        val tips = repository.getEducationTips("es-MX")

        assertTrue(faqs is AuthResult.Success)
        assertEquals("faq-01", (faqs as AuthResult.Success).data.single().id)
        assertEquals(
            "¿Cómo registro un movimiento?",
            faqs.data.single().question
        )
        assertTrue(tips is AuthResult.Success)
        assertEquals("tip-01", (tips as AuthResult.Success).data.single().id)
        assertEquals("Revisa tus gastos frecuentes.", (tips as AuthResult.Success).data.single().content)
        assertEquals(2, simulator.recorded.size)
        simulator.recorded.forEach { request ->
            assertNull(request.headers["Authorization"])
            assertEquals(0L, request.contentLength)
        }
    }

    @Test
    fun itemsVaciosLleganVaciosAlViewModelSinContenidoInventado() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/help/faq") to FixtureScenario(
                    200,
                    "faq_page_empty.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/education/tips") to FixtureScenario(
                    200,
                    "tips_page_empty.json"
                )
            )
        )
        val viewModel = HelpEducationViewModel(
            fakeRepositoryFor(
                AuthResult.Success(emptyList<FaqItemDto>()),
                AuthResult.Success(emptyList<EducationTipDto>())
            ),
            UnconfinedTestDispatcher(testScheduler)
        )
        viewModel.onIntent(HelpEducationIntent.RetryHelpData)
        advanceUntilIdle()

        assertTrue(viewModel.currentState.hasLoaded)
        assertFalse(viewModel.currentState.isLoading)
        assertTrue(viewModel.currentState.faqs.isEmpty())
        assertTrue(viewModel.currentState.tips.isEmpty())
        assertNull(viewModel.currentState.errorMessage)
    }

    @Test
    fun error503EsRecuperableYSinLogout() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/help/faq") to FixtureScenario(
                    503,
                    "error_503.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/education/tips") to FixtureScenario(
                    503,
                    "error_503.json"
                )
            )
        )
        val error = AuthError(
            kind = AuthErrorKind.SERVICE_UNAVAILABLE,
            message = "Servicio no disponible.",
            retryable = true,
            statusCode = 503
        )
        val viewModel = HelpEducationViewModel(
            fakeRepositoryFor(
                AuthResult.Failure(error),
                AuthResult.Failure(error)
            ),
            UnconfinedTestDispatcher(testScheduler)
        )
        viewModel.onIntent(HelpEducationIntent.RetryHelpData)
        advanceUntilIdle()

        assertTrue(viewModel.currentState.errorMessage?.contains("conexión") == true)
        assertTrue(viewModel.currentState.faqs.isEmpty())
        assertTrue(viewModel.currentState.tips.isEmpty())

        val failure = repositoryFor(simulator).getFaq()
        assertTrue(failure is AuthResult.Failure)
        assertTrue((failure as AuthResult.Failure).error.retryable)
        assertEquals(503, failure.error.statusCode)
    }

    @Test
    fun error400NoEsRecuperable() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/help/faq") to FixtureScenario(
                    400,
                    "error_400.json"
                )
            )
        )
        val failure = repositoryFor(simulator).getFaq()

        assertTrue(failure is AuthResult.Failure)
        assertFalse((failure as AuthResult.Failure).error.retryable)
    }

    @Test
    fun ayudaYEducacionNoContienenSondasDeSaludNiFallbacksInventados() {
        val viewModelSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/HelpEducationViewModel.kt"
        ).readText()
        val screenSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/HelpEducationScreen.kt"
        ).readText()

        assertFalse(viewModelSource.contains("getHealthLive"))
        assertFalse(viewModelSource.contains("getHealthReady"))
        assertFalse(viewModelSource.contains("HealthDto"))
        assertFalse(screenSource.contains("E072"))
        assertFalse(screenSource.contains("E073"))
        assertFalse(screenSource.contains("ifEmpty"))
        assertFalse(screenSource.contains("50/30/20"))
    }
}
