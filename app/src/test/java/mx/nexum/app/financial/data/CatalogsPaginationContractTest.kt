package mx.nexum.app.financial.data

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.core.contract.FixtureScenario
import mx.nexum.app.financial.data.dto.PageOfCategoryResponse
import mx.nexum.app.financial.data.network.FinancialApiService
import mx.nexum.app.financial.ui.MovementsListPorts
import mx.nexum.app.financial.ui.MovementsListViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogsPaginationContractTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun catalogosV6SeDeserializanComoPaginasConItems() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/catalogs/categories") to FixtureScenario(
                    statusCode = 200,
                    fixture = "categories_page_success.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/catalogs/frequencies") to FixtureScenario(
                    statusCode = 200,
                    fixture = "frequencies_page_success.json"
                )
            )
        )
        val api = simulator.retrofit().create(FinancialApiService::class.java)

        val categories = api.getCategories("es-MX").items
        val frequencies = api.getFrequencies(null).items

        assertEquals(1, categories.size)
        assertEquals("food", categories.single().id)
        assertEquals("Alimentación", categories.single().name)
        assertEquals("expense", categories.single().type)
        assertEquals("weekly", frequencies.first().code)
        assertEquals("Semanal", frequencies.first().label)
    }

    @Test
    fun faqYTipsV6SeExtraenDeItemsEnRepositorio() = runTest {
        val simulator = FixtureHttpSimulator(
            mapOf(
                FixtureHttpSimulator.key("GET", "/api/v1/help/faq") to FixtureScenario(
                    statusCode = 200,
                    fixture = "faq_page_success.json"
                ),
                FixtureHttpSimulator.key("GET", "/api/v1/education/tips") to FixtureScenario(
                    statusCode = 200,
                    fixture = "tips_page_success.json"
                )
            )
        )
        val repository = FinancialRepositoryImpl(
            api = simulator.retrofit().create(FinancialApiService::class.java),
            tokenStorage = InMemoryTokenStorage()
        )

        val faqs = repository.getFaq("es-MX")
        val tips = repository.getEducationTips("es-MX")

        assertTrue(faqs is AuthResult.Success)
        assertEquals("faq-01", (faqs as AuthResult.Success).data.single().id)
        assertTrue(tips is AuthResult.Success)
        assertEquals("tip-01", (tips as AuthResult.Success).data.single().id)
        assertEquals("Revisa tus gastos frecuentes.", (tips as AuthResult.Success).data.single().content)
    }

    @Test
    fun categoriaE022SinIconoNiActivoLlegaActivaAlViewModel() = runTest {
        val page = Gson().fromJson(
            FixtureHttpSimulator.fixture("categories_page_success.json"),
            PageOfCategoryResponse::class.java
        )
        val viewModel = MovementsListViewModel(
            MovementsListPorts(
                loadMovements = { AuthResult.Success(emptyList()) },
                loadCategories = { AuthResult.Success(page.items) },
                createMovement = { _, _ -> throw NotImplementedError() },
                deleteMovement = { _ -> throw NotImplementedError() },
                refreshSummary = { throw NotImplementedError() },
                refreshInsights = { throw NotImplementedError() },
                refreshDashboard = { throw NotImplementedError() }
            )
        )

        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.currentState.errorMessage)
        assertEquals(
            "error=${viewModel.currentState.errorMessage}, movimientos=${viewModel.currentState.movements.size}, categorias=${viewModel.currentState.categories.size}",
            1,
            viewModel.currentState.categories.size
        )
        val category = viewModel.currentState.categories.single()
        assertEquals("food", category.id)
        assertEquals("Alimentación", category.name)
        assertEquals("expense", category.type)
        assertTrue(category.isActive)
    }
}
