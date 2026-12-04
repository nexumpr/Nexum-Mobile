package mx.nexum.app.financial.ui

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.CreateMovementOleada2Request
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.PageOfInsightResponse
import mx.nexum.app.financial.data.dto.VoiceParseResponse
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class V610VoiceReviewFormTest {

    private val testDispatcher = StandardTestDispatcher()
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }
    private val occurredAt = "2026-11-28T12:34:56Z"

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class RefreshCounters {
        var movements = 0
        var summary = 0
        var insights = 0
        var dashboard = 0
    }

    private fun category(id: String = "cat-1", active: Boolean = true, name: String = "Comida") = CategoryDto(
        id = id,
        name = name,
        icon = "food",
        active = active
    )

    private fun summary() = FinancialSummaryOleada3Dto(
        period = "2026-11",
        income = "0.00",
        expenses = "0.00",
        savings = "0.00",
        net = "0.00",
        asOf = occurredAt
    )

    private fun movement(request: CreateMovementOleada2Request) = MovementOleada2Dto(
        id = "movement-1",
        type = request.type,
        amount = request.amount,
        currency = request.currency,
        categoryId = request.categoryId,
        description = request.description,
        occurredAt = request.occurredAt,
        version = 1
    )

    private fun registerPorts(
        createCalls: MutableList<Pair<CreateMovementOleada2Request, String>> = mutableListOf(),
        createResult: (CreateMovementOleada2Request, String) -> AuthResult<MovementOleada2Dto> = { request, _ ->
            AuthResult.Success(movement(request))
        },
        counters: RefreshCounters = RefreshCounters(),
        newKey: () -> String = { "key-${createCalls.size + 1}" }
    ): RegisterMovementPorts = RegisterMovementPorts(
        createMovement = { request, key ->
            createCalls.add(request to key)
            createResult(request, key)
        },
        refreshMovements = {
            counters.movements++
            AuthResult.Success(emptyList())
        },
        refreshSummary = {
            counters.summary++
            AuthResult.Success(summary())
        },
        refreshInsights = {
            counters.insights++
            AuthResult.Success(PageOfInsightResponse(items = emptyList()))
        },
        refreshDashboard = {
            counters.dashboard++
            AuthResult.Success(
                DashboardResponse(
                    period = "2026-11",
                    summary = summary(),
                    goals = emptyList(),
                    latestMovements = emptyList(),
                    asOf = occurredAt
                )
            )
        },
        now = { Instant.parse(occurredAt) },
        newIdempotencyKey = newKey
    )

    private fun movementsPorts(
        createCalls: MutableList<Pair<CreateMovementOleada2Request, String>> = mutableListOf(),
        createResult: (CreateMovementOleada2Request, String) -> AuthResult<MovementOleada2Dto> = { request, _ ->
            AuthResult.Success(movement(request))
        },
        counters: RefreshCounters = RefreshCounters(),
        newKey: () -> String = { "list-key-${createCalls.size + 1}" }
    ): MovementsListPorts = MovementsListPorts(
        loadMovements = { AuthResult.Success(emptyList()) },
        loadCategories = { AuthResult.Success(listOf(category())) },
        createMovement = { request, key ->
            createCalls.add(request to key)
            createResult(request, key)
        },
        deleteMovement = { AuthResult.Success(Unit) },
        refreshSummary = {
            counters.summary++
            AuthResult.Success(summary())
        },
        refreshInsights = {
            counters.insights++
            AuthResult.Success(PageOfInsightResponse(items = emptyList()))
        },
        refreshDashboard = {
            counters.dashboard++
            AuthResult.Success(
                DashboardResponse(
                    period = "2026-11",
                    summary = summary(),
                    goals = emptyList(),
                    latestMovements = emptyList(),
                    asOf = occurredAt
                )
            )
        },
        newIdempotencyKey = newKey
    )

    private fun voice(
        intent: String = "createMovement",
        parsedAmount: String = "45.00",
        requiresConfirmation: Boolean = true,
        currency: String = "MXN"
    ) = VoiceParseResponse(
        intent = intent,
        requiresConfirmation = requiresConfirmation,
        parsedAmount = parsedAmount,
        currency = currency
    )

    private fun prepareVoiceDraft(
        viewModel: RegisterMovementViewModel,
        response: VoiceParseResponse = voice()
    ) {
        viewModel.onIntent(RegisterMovementIntent.CategoriesLoaded(listOf(category())))
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(
            RegisterMovementIntent.ApplyVoiceDraft(
                response = response,
                sourceText = "Café con leche",
                occurredAt = occurredAt
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()
    }

    private fun apply(vm: RegisterMovementViewModel, text: String, amount: String, cats: List<CategoryDto> = listOf(category())) {
        vm.onIntent(RegisterMovementIntent.CategoriesLoaded(cats))
        testDispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(RegisterMovementIntent.ApplyVoiceDraft(voice(parsedAmount = amount), text, occurredAt))
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun descripcionSugeridaNoCopiaLaTranscripcionNiElMonto() = runTest {
        val vm = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        apply(vm, "Pagué 600 pesos de internet", "600.00", listOf(category(name = "Servicios")))
        assertEquals("Internet", vm.currentState.description)
        assertEquals("600.00", vm.currentState.amount)
        assertEquals("Pagué 600 pesos de internet", vm.currentState.sourceText)
    }

    @Test
    fun descripcionEditadaNoSeSobrescribeAlCambiarTipoCategoriaOMonto() = runTest {
        val vm = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        apply(vm, "Gasté $50", "50.00")
        assertEquals("Gasto", vm.currentState.description)
        vm.onIntent(RegisterMovementIntent.DescriptionChanged("Taxi al aeropuerto"))
        vm.onIntent(RegisterMovementIntent.TypeChanged("income"))
        vm.onIntent(RegisterMovementIntent.AmountChanged("75.5"))
        vm.onIntent(RegisterMovementIntent.CategoryChanged("cat-1"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Taxi al aeropuerto", vm.currentState.description)
    }

    @Test
    fun descripcionGenericaAcompanaAlTipoSiNoFueEditada() = runTest {
        val vm = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        apply(vm, "Gasté $50", "50.00")
        vm.onIntent(RegisterMovementIntent.TypeChanged("income"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Ingreso", vm.currentState.description)
    }

    @Test
    fun cambiarElTextoInvalidaLaInterpretacionPrevia() = runTest {
        val calls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        val vm = RegisterMovementViewModel(registerPorts(calls))
        testDispatcher.scheduler.advanceUntilIdle()
        apply(vm, "Gasté 50 pesos en comida", "50.00")
        assertTrue(vm.currentState.isVoiceDraft)
        vm.onIntent(RegisterMovementIntent.VoiceTextChanged("Gasté 80 pesos en comida"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(vm.currentState.isVoiceDraft)
        assertEquals("", vm.currentState.amount)
        assertEquals("", vm.currentState.description)
        assertFalse(vm.currentState.canConfirmMovement)
        vm.onIntent(RegisterMovementIntent.Save)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(calls.isEmpty())
    }

    @Test
    fun cambiarTipoLimpiaCategoriaIncompatibleYPayloadFinalUsaConceptoRevisado() = runTest {
        val calls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        val vm = RegisterMovementViewModel(registerPorts(calls))
        testDispatcher.scheduler.advanceUntilIdle()
        val cats = listOf(
            CategoryDto(id = "c-exp", name = "Comida", icon = "x", active = true, type = "expense"),
            CategoryDto(id = "c-inc", name = "Trabajo", icon = "x", active = true, type = "income")
        )
        apply(vm, "Recibí 2000 pesos de un trabajo", "2000.00", cats)
        assertEquals("Trabajo", vm.currentState.description)
        vm.onIntent(RegisterMovementIntent.TypeChanged("expense"))
        vm.onIntent(RegisterMovementIntent.CategoryChanged("c-exp"))
        vm.onIntent(RegisterMovementIntent.TypeChanged("income"))
        assertEquals("", vm.currentState.categoryId)
        vm.onIntent(RegisterMovementIntent.CategoryChanged("c-inc"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(calls.isEmpty())
        vm.onIntent(RegisterMovementIntent.Save)
        vm.onIntent(RegisterMovementIntent.Save)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, calls.size)
        val req = calls[0].first
        assertEquals("2000.00", req.amount)
        assertEquals("Trabajo", req.description)
        assertEquals("c-inc", req.categoryId)
        assertEquals("income", req.type)
    }

}
