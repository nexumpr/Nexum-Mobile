package mx.nexum.app.financial.ui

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
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.CreateGoalOleada2Request
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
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
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class V606GoalContributionFlowTest {

    private val testDispatcher = StandardTestDispatcher()
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun goal(id: String = "g1") = GoalOleada2Dto(
        id = id,
        name = "Viaje",
        targetAmount = "1000.00",
        savedAmount = "100.00",
        currency = "MXN",
        targetDate = "2027-12-31",
        status = "active",
        version = 1
    )

    private fun preview(canCommit: Boolean = true) = ContributionPreviewResponse(
        amount = "100.00",
        currency = "MXN",
        allocations = listOf(GoalAllocationDto("g1", "100.00")),
        remaining = "0.00",
        canCommit = canCommit
    )

    private fun contribution(occurredAt: String) = ContributionDto(
        id = "contribution-1",
        amount = "100.00",
        currency = "MXN",
        allocations = listOf(GoalAllocationDto("g1", "100.00")),
        occurredAt = occurredAt,
        status = "confirmed",
        version = 1
    )

    private fun detail(id: String) = GoalDto(
        id = id,
        name = "Viaje",
        targetAmount = 1000.0,
        savedAmount = 200.0,
        initialSaved = 100.0,
        emoji = null,
        targetDate = "2027-12-31",
        status = "active",
        progressPercent = 20.0,
        version = 2
    )

    private fun ports(
        previewResult: AuthResult<ContributionPreviewResponse> = AuthResult.Success(preview()),
        createResult: (String) -> AuthResult<ContributionDto> = { AuthResult.Success(contribution(it)) },
        previewCalls: MutableList<Pair<String, List<GoalAllocationDto>>> = mutableListOf(),
        createCalls: MutableList<Pair<String, String>> = mutableListOf(),
        goalDetailCalls: MutableList<String> = mutableListOf(),
        summaryCalls: MutableList<Int> = mutableListOf(),
        loadCalls: MutableList<Int> = mutableListOf()
    ): GoalsViewModelPorts = GoalsViewModelPorts(
        loadGoals = {
            loadCalls.add(loadCalls.size + 1)
            AuthResult.Success(listOf(goal()))
        },
        createGoal = { _: CreateGoalOleada2Request, _: String? -> AuthResult.Success(goal()) },
        previewContribution = { amount, currency, allocations ->
            previewCalls.add(amount to allocations)
            assertEquals("MXN", currency)
            previewResult
        },
        createContribution = { amount, currency, allocations, occurredAt, key ->
            assertEquals("MXN", currency)
            createCalls.add(occurredAt to (key ?: ""))
            createResult(occurredAt)
        },
        refreshGoalDetail = {
            goalDetailCalls.add(it)
            AuthResult.Success(detail(it))
        },
        refreshFinancialSummary = {
            summaryCalls.add(summaryCalls.size + 1)
            AuthResult.Success(FinancialSummaryResponse())
        },
        now = { Instant.parse("2026-11-28T12:34:56Z") }
    )

    private fun openAndFill(viewModel: GoalsViewModel) {
        viewModel.onIntent(GoalsIntent.OpenContributionDialog("g1"))
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.UpdateContributionAmount("100.00"))
        viewModel.onIntent(GoalsIntent.UpdateContributionAllocation("g1", "100.00"))
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun validacionDecimalExactaYAsignaciones() {
        assertNull(GoalContributionValidator.validate("100.00", listOf(GoalAllocationDto("g1", "100.00"))))
        // Enteros y un decimal se aceptan (se normalizan a dos decimales antes de enviar).
        assertNull(GoalContributionValidator.validate("100", listOf(GoalAllocationDto("g1", "100.00"))))
        assertNull(GoalContributionValidator.validate("100.5", listOf(GoalAllocationDto("g1", "100.50"))))
        assertNotNull(GoalContributionValidator.validate("0", listOf(GoalAllocationDto("g1", "0.00"))))
        assertNotNull(GoalContributionValidator.validate("-5", listOf(GoalAllocationDto("g1", "5.00"))))
        assertNotNull(GoalContributionValidator.validate("100.001", listOf(GoalAllocationDto("g1", "100.001"))))
        assertNotNull(GoalContributionValidator.validate("100.00", emptyList()))
        assertNotNull(
            GoalContributionValidator.validate(
                "100.00",
                listOf(GoalAllocationDto("g1", "50.00"), GoalAllocationDto("g1", "50.00"))
            )
        )
        assertNotNull(GoalContributionValidator.validate("100.00", listOf(GoalAllocationDto("g1", "99.99"))))
        assertNotNull(
            GoalContributionValidator.validate(
                "100.00",
                (1..13).map { GoalAllocationDto("g$it", "1.00") }
            )
        )
        assertEquals(10000L, GoalContributionValidator.cents("100.00"))
        assertEquals(10000L, GoalContributionValidator.cents("100"))
        assertNull(GoalContributionValidator.cents("100.001"))
    }

    @Test
    fun confirmacionRequierePreviewCanCommitTrue() = runTest {
        val createCalls = mutableListOf<Pair<String, String>>()
        val viewModel = GoalsViewModel(ports(createCalls = createCalls))
        testDispatcher.scheduler.advanceUntilIdle()

        openAndFill(viewModel)
        assertFalse(viewModel.currentState.canConfirmContribution)

        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(createCalls.isEmpty())
        assertNotNull(viewModel.currentState.contributionError)
        assertFalse(viewModel.currentState.canConfirmContribution)
    }

    @Test
    fun previewHabilitaConfirmacionYExitoRefrescaMetasDetalleYResumen() = runTest {
        val previewCalls = mutableListOf<Pair<String, List<GoalAllocationDto>>>()
        val createCalls = mutableListOf<Pair<String, String>>()
        val goalDetailCalls = mutableListOf<String>()
        val summaryCalls = mutableListOf<Int>()
        val loadCalls = mutableListOf<Int>()
        val effects = mutableListOf<GoalsEffect>()
        val viewModel = GoalsViewModel(
            ports(
                previewCalls = previewCalls,
                createCalls = createCalls,
                goalDetailCalls = goalDetailCalls,
                summaryCalls = summaryCalls,
                loadCalls = loadCalls
            )
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }
        testDispatcher.scheduler.advanceUntilIdle()

        openAndFill(viewModel)
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("100.00", previewCalls.single().first)
        assertEquals(listOf(GoalAllocationDto("g1", "100.00")), previewCalls.single().second)
        assertTrue(viewModel.currentState.canConfirmContribution)
        assertEquals("0.00", viewModel.currentState.contributionPreview?.remaining)

        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("2026-11-28T12:34:56Z", createCalls.single().first)
        assertTrue(createCalls.single().second.isNotBlank())
        assertFalse(viewModel.currentState.showContributionDialog)
        assertNull(viewModel.currentState.contributionPreview)
        assertNull(viewModel.currentState.contributionError)
        assertTrue(effects.contains(GoalsEffect.ContributionCommitted))
        assertTrue(loadCalls.size >= 2)
        assertEquals(listOf("g1"), goalDetailCalls)
        assertEquals(1, summaryCalls.size)
    }

    @Test
    fun idempotencyKeySeReutilizaAnteFalloYSeRenuevaAlModificarMontos() = runTest {
        val createCalls = mutableListOf<Pair<String, String>>()
        var attempts = 0
        val viewModel = GoalsViewModel(
            ports(
                createResult = {
                    attempts++
                    if (attempts == 1) {
                        AuthResult.Failure(AuthError(AuthErrorKind.NETWORK, "Sin conexión", retryable = true))
                    } else {
                        AuthResult.Success(contribution(it))
                    }
                },
                createCalls = createCalls
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        openAndFill(viewModel)
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.currentState.contributionError)

        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, createCalls.size)
        assertEquals(createCalls[0].second, createCalls[1].second)
        assertNotNull(UUID.fromString(createCalls[0].second))

        viewModel.onIntent(GoalsIntent.UpdateContributionAmount("200.00"))
        viewModel.onIntent(GoalsIntent.UpdateContributionAllocation("g1", "200.00"))
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, createCalls.size)
        assertNotEquals(createCalls[1].second, createCalls[2].second)
    }

    @Test
    fun previewFallidaConCanCommitFalseMantieneConfirmacionDeshabilitada() = runTest {
        val viewModel = GoalsViewModel(
            ports(previewResult = AuthResult.Success(preview(canCommit = false)))
        )
        testDispatcher.scheduler.advanceUntilIdle()

        openAndFill(viewModel)
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.currentState.canConfirmContribution)
        assertEquals("0.00", viewModel.currentState.contributionPreview?.remaining)
        assertFalse(viewModel.currentState.contributionPreview?.canCommit == true)
    }

    @Test
    fun fuentesDelFlujoRespetanContratosE043YE044() {
        val viewModelSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/GoalsViewModel.kt"
        ).readText()
        val screenSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/GoalsScreen.kt"
        ).readText()

        assertTrue(viewModelSource.contains("ports.previewContribution(amount, \"MXN\", allocations)"))
        assertTrue(viewModelSource.contains("ports.createContribution("))
        assertTrue(viewModelSource.contains("ports.refreshGoalDetail(goalId)"))
        assertTrue(viewModelSource.contains("ports.refreshFinancialSummary()"))
        assertTrue(viewModelSource.contains("UUID.randomUUID().toString()"))
        assertTrue(viewModelSource.contains("ports.now().toString()"))
        assertTrue(screenSource.contains("enabled = state.canConfirmContribution"))
        assertTrue(screenSource.contains("GoalsIntent.ConfirmContribution"))
        assertTrue(screenSource.contains("GoalsIntent.PreviewContribution"))
        assertTrue(screenSource.contains("ContributionPreviewCard"))
    }

    private fun selectAndType(viewModel: GoalsViewModel, goalId: String?, amount: String) {
        viewModel.onIntent(GoalsIntent.OpenContributionDialog(goalId))
        testDispatcher.scheduler.advanceUntilIdle()
        if (goalId == null) viewModel.onIntent(GoalsIntent.SelectContributionGoal("g1"))
        viewModel.onIntent(GoalsIntent.UpdateContributionAmount(amount))
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun selectorDeMetaYEnteroSeNormalizanADosDecimalesEnVistaPreviaYConfirmacion() = runTest {
        val previewCalls = mutableListOf<Pair<String, List<GoalAllocationDto>>>()
        val createCalls = mutableListOf<Pair<String, String>>()
        val viewModel = GoalsViewModel(ports(previewCalls = previewCalls, createCalls = createCalls))
        testDispatcher.scheduler.advanceUntilIdle()

        selectAndType(viewModel, null, "500")
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("500.00", previewCalls.single().first)
        assertEquals(listOf(GoalAllocationDto("g1", "500.00")), previewCalls.single().second)
        assertNull(viewModel.currentState.contributionValidationError)
        assertTrue(viewModel.currentState.canConfirmContribution)

        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, createCalls.size)
        assertFalse(viewModel.currentState.showContributionDialog)
    }

    @Test
    fun importeConUnDecimalSeNormalizaYMetaPreseleccionadaSeConserva() = runTest {
        val previewCalls = mutableListOf<Pair<String, List<GoalAllocationDto>>>()
        val viewModel = GoalsViewModel(ports(previewCalls = previewCalls))
        testDispatcher.scheduler.advanceUntilIdle()

        selectAndType(viewModel, "g1", "100.5")
        assertEquals(setOf("g1"), viewModel.currentState.contributionAllocations.keys)
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("100.50", previewCalls.single().first)
    }

    @Test
    fun sinMetaOImporteInvalidoNoLlamaAlBackendYConservaLoEscrito() = runTest {
        val previewCalls = mutableListOf<Pair<String, List<GoalAllocationDto>>>()
        val viewModel = GoalsViewModel(ports(previewCalls = previewCalls))
        testDispatcher.scheduler.advanceUntilIdle()

        selectAndType(viewModel, null, "10.999")
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("El monto admite como máximo dos decimales.", viewModel.currentState.contributionValidationError)
        assertEquals("10.999", viewModel.currentState.contributionAmount)

        viewModel.onIntent(GoalsIntent.OpenContributionDialog(null))
        viewModel.onIntent(GoalsIntent.UpdateContributionAmount("50"))
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Selecciona la meta de destino.", viewModel.currentState.contributionValidationError)
        assertTrue(previewCalls.isEmpty())
    }

    @Test
    fun errorTemporalDeConfirmacionConservaImporteMetaYClaveDeIdempotencia() = runTest {
        val createCalls = mutableListOf<Pair<String, String>>()
        var fail = true
        val viewModel = GoalsViewModel(
            ports(
                createCalls = createCalls,
                createResult = {
                    if (fail) AuthResult.Failure(AuthError(AuthErrorKind.NETWORK, "Sin conexión.", retryable = true))
                    else AuthResult.Success(contribution(it))
                }
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()
        selectAndType(viewModel, "g1", "250")
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.currentState.showContributionDialog)
        assertEquals("250", viewModel.currentState.contributionAmount)
        assertEquals("Sin conexión.", viewModel.currentState.contributionError)
        assertEquals(1, createCalls.size)
        assertFalse(createCalls.single().second.isBlank())
    }

    @Test
    fun dobleConfirmacionSoloCreaUnaAportacion() = runTest {
        val createCalls = mutableListOf<Pair<String, String>>()
        val viewModel = GoalsViewModel(ports(createCalls = createCalls))
        testDispatcher.scheduler.advanceUntilIdle()
        selectAndType(viewModel, "g1", "100")
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        viewModel.onIntent(GoalsIntent.ConfirmContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, createCalls.size)
    }

    @Test
    fun cambiarMontoOMetaInvalidaLaVistaPreviaYExigeNuevaValidacion() = runTest {
        val viewModel = GoalsViewModel(ports())
        testDispatcher.scheduler.advanceUntilIdle()
        selectAndType(viewModel, "g1", "100")
        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.currentState.canConfirmContribution)

        viewModel.onIntent(GoalsIntent.UpdateContributionAmount("120"))
        assertNull(viewModel.currentState.contributionPreview)
        assertFalse(viewModel.currentState.canConfirmContribution)

        viewModel.onIntent(GoalsIntent.PreviewContribution)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.currentState.canConfirmContribution)
        viewModel.onIntent(GoalsIntent.SelectContributionGoal("g1"))
        assertNull(viewModel.currentState.contributionPreview)
        assertFalse(viewModel.currentState.canConfirmContribution)
    }
}
