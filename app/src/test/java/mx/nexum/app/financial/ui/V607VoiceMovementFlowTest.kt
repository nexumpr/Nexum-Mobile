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
class V607VoiceMovementFlowTest {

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

    private fun category(id: String = "cat-1", active: Boolean = true) = CategoryDto(
        id = id,
        name = "Comida",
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

    @Test
    fun voiceParseDeserializaContratoE075() {
        val json = "{\"intent\":\"createMovement\",\"requiresConfirmation\":true,\"parsedAmount\":\"45.00\",\"currency\":\"MXN\"}"
        val parsed = Gson().fromJson(json, VoiceParseResponse::class.java)

        assertEquals("createMovement", parsed.intent)
        assertTrue(parsed.requiresConfirmation)
        assertEquals("45.00", parsed.parsedAmount)
        assertEquals("MXN", parsed.currency)
    }

    @Test
    fun textoDeVozSeValidaRecortadoYHasta500Caracteres() {
        assertNotNull(VoiceTextValidator.validate("   "))
        assertNull(VoiceTextValidator.validate("  café  "))
        assertNull(VoiceTextValidator.validate("a".repeat(500)))
        assertNotNull(VoiceTextValidator.validate("a".repeat(501)))
        assertEquals(500, VoiceTextValidator.MAX_LENGTH)
    }

    @Test
    fun movementInputValidatorAplicaDecimalExactoTipoCatalogoYFecha() {
        assertNull(MovementInputValidator.validateAmount("10.00"))
        assertNull(MovementInputValidator.validateAmount("10.5"))
        assertNull(MovementInputValidator.validateAmount("10"))
        assertNotNull(MovementInputValidator.validateAmount("10.555"))
        assertNotNull(MovementInputValidator.validateAmount("0.00"))
        assertNotNull(MovementInputValidator.validateAmount("-5.00"))
        assertNull(MovementInputValidator.validateDescription("Gomitas"))
        assertNotNull(MovementInputValidator.validateDescription(""))
        assertNotNull(MovementInputValidator.validateDescription("a".repeat(121)))
        assertNull(MovementInputValidator.validateCategory("cat-1", listOf(category())))
        assertNotNull(MovementInputValidator.validateCategory("cat-1", listOf(category(active = false))))
        assertNotNull(MovementInputValidator.validateCategory("otro", listOf(category())))
        assertNull(MovementInputValidator.validateType("saving"))
        assertNotNull(MovementInputValidator.validateType("ant"))
        assertNull(MovementInputValidator.validateOccurredAt(occurredAt))
        assertNotNull(MovementInputValidator.validateOccurredAt("28/11/2026"))
        assertEquals(1000L, MovementInputValidator.cents("10.00"))
    }

    @Test
    fun applyVoiceDraftPrecargaFormularioSinDispararE028() = runTest {
        val createCalls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        val viewModel = RegisterMovementViewModel(registerPorts(createCalls = createCalls))
        testDispatcher.scheduler.advanceUntilIdle()

        prepareVoiceDraft(viewModel)

        assertTrue(createCalls.isEmpty())
        assertTrue(viewModel.currentState.isVoiceDraft)
        assertEquals("Café con leche", viewModel.currentState.description)
        assertEquals("45.00", viewModel.currentState.amount)
        assertNotNull(viewModel.currentState.voiceNotice)
        // E075 no devuelve categoría: sin coincidencia exacta con el catálogo se exige selección explícita.
        assertEquals("", viewModel.currentState.categoryId)
        assertFalse(viewModel.currentState.canConfirmMovement)
        viewModel.onIntent(RegisterMovementIntent.CategoryChanged("cat-1"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("cat-1", viewModel.currentState.categoryId)
        assertEquals("expense", viewModel.currentState.type)
        assertEquals(occurredAt, viewModel.currentState.occurredAt)
        assertFalse(viewModel.currentState.requiresManualCorrection)
        assertTrue(viewModel.currentState.canConfirmMovement)
    }

    @Test
    fun categoriaSoloSeProponeSiElTextoNombraExactamenteUnaDelCatalogoReal() = runTest {
        val named = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        named.onIntent(RegisterMovementIntent.CategoriesLoaded(listOf(category())))
        named.onIntent(RegisterMovementIntent.ApplyVoiceDraft(voice(), "Gasté 45 en comida", occurredAt))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("cat-1", named.currentState.categoryId)

        val ambiguous = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        ambiguous.onIntent(RegisterMovementIntent.CategoriesLoaded(listOf(category(), category("cat-2"))))
        ambiguous.onIntent(RegisterMovementIntent.ApplyVoiceDraft(voice(), "Gasté 45 en comida", occurredAt))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("", ambiguous.currentState.categoryId)
    }

    @Test
    fun intencionDesconocidaOMontoCeroPideCorreccionManual() = runTest {
        val unknown = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()

        prepareVoiceDraft(unknown, voice(intent = "unknown"))
        assertFalse(unknown.currentState.canConfirmMovement)
        assertTrue(unknown.currentState.requiresManualCorrection)
        assertTrue(unknown.currentState.voiceNotice!!.contains("No se reconoció"))

        unknown.onIntent(RegisterMovementIntent.CategoryChanged("cat-1"))
        unknown.onIntent(RegisterMovementIntent.DescriptionChanged("Compra corregida"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(unknown.currentState.requiresManualCorrection)
        assertTrue(unknown.currentState.canConfirmMovement)

        val zero = RegisterMovementViewModel(registerPorts())
        testDispatcher.scheduler.advanceUntilIdle()
        prepareVoiceDraft(zero, voice(parsedAmount = "0.00"))
        assertFalse(zero.currentState.canConfirmMovement)
        assertTrue(zero.currentState.voiceNotice!!.contains("monto válido"))
    }

    @Test
    fun confirmacionExplicitaReutilizaClaveYGeneraOtraTrasExito() = runTest {
        val createCalls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        var attempts = 0
        var keyCounter = 0
        val viewModel = RegisterMovementViewModel(
            registerPorts(
                createCalls = createCalls,
                createResult = { request, key ->
                    attempts++
                    if (attempts == 1) {
                        AuthResult.Failure(AuthError(AuthErrorKind.NETWORK, "Sin conexión", retryable = true))
                    } else {
                        AuthResult.Success(movement(request))
                    }
                },
                newKey = { "stable-key-${++keyCounter}" }
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()
        prepareVoiceDraft(viewModel)
        viewModel.onIntent(RegisterMovementIntent.CategoryChanged("cat-1"))
        assertTrue(createCalls.isEmpty())

        viewModel.onIntent(RegisterMovementIntent.Save)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, createCalls.size)
        assertNotNull(viewModel.currentState.errorMessage)

        viewModel.onIntent(RegisterMovementIntent.Retry)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, createCalls.size)
        assertEquals("stable-key-1", createCalls[0].second)
        assertEquals(createCalls[0].second, createCalls[1].second)
        assertEquals("MXN", createCalls[1].first.currency)
        assertEquals("45.00", createCalls[1].first.amount)
        assertTrue(viewModel.currentState.success)

        viewModel.onIntent(RegisterMovementIntent.AmountChanged("50.00"))
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onIntent(RegisterMovementIntent.Save)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(3, createCalls.size)
        assertNotEquals(createCalls[1].second, createCalls[2].second)
    }

    @Test
    fun confirmacionExitosaRefrescaListadosYAgregadosYEmiteEfectos() = runTest {
        val createCalls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        val counters = RefreshCounters()
        val effects = mutableListOf<RegisterMovementEffect>()
        val viewModel = RegisterMovementViewModel(
            registerPorts(createCalls = createCalls, counters = counters)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects.add(it) }
        }
        testDispatcher.scheduler.advanceUntilIdle()
        prepareVoiceDraft(viewModel)
        viewModel.onIntent(RegisterMovementIntent.CategoryChanged("cat-1"))

        viewModel.onIntent(RegisterMovementIntent.Save)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, createCalls.size)
        assertEquals(occurredAt, createCalls.single().first.occurredAt)
        assertTrue(effects.any { it is RegisterMovementEffect.MovementRegistered })
        assertTrue(effects.contains(RegisterMovementEffect.CloseReview))
        assertEquals(1, counters.movements)
        assertEquals(1, counters.summary)
        assertEquals(1, counters.insights)
        assertEquals(1, counters.dashboard)
    }

    @Test
    fun movimientosRegistraEnLaFechaElegidaYSinFechaUsaAhora() = runTest {
        val createCalls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        val viewModel = MovementsListViewModel(
            movementsPorts(createCalls = createCalls, createResult = { request, _ -> AuthResult.Success(movement(request)) }, newKey = { "k-${createCalls.size}" })
        )
        testDispatcher.scheduler.advanceUntilIdle()
        val past = java.time.LocalDate.now().minusDays(20)
        viewModel.onIntent(MovementsListIntent.CreateMovement("Café", "45.00", "cat-1", "expense", past))
        testDispatcher.scheduler.advanceUntilIdle()
        val expected = past.atTime(12, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toString()
        assertEquals(expected, createCalls.last().first.occurredAt)

        viewModel.onIntent(MovementsListIntent.CreateMovement("Café", "46.00", "cat-1", "expense"))
        testDispatcher.scheduler.advanceUntilIdle()
        val sent = java.time.Instant.parse(createCalls.last().first.occurredAt)
        assertTrue(java.time.Duration.between(sent, java.time.Instant.now()).abs().seconds < 60)

        // un día futuro nunca se envía como futuro
        viewModel.onIntent(MovementsListIntent.CreateMovement("Café", "47.00", "cat-1", "expense", java.time.LocalDate.now().plusDays(5)))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(java.time.Instant.parse(createCalls.last().first.occurredAt).isBefore(java.time.Instant.now().plusSeconds(60)))
    }

    @Test
    fun movimientosValidaDecimalYCategoriaYReutilizaClaveEnReintentos() = runTest {
        val createCalls = mutableListOf<Pair<CreateMovementOleada2Request, String>>()
        var attempts = 0
        val viewModel = MovementsListViewModel(
            movementsPorts(
                createCalls = createCalls,
                createResult = { request, key ->
                    attempts++
                    if (attempts == 1) {
                        AuthResult.Failure(AuthError(AuthErrorKind.NETWORK, "Sin conexión", retryable = true))
                    } else {
                        AuthResult.Success(movement(request))
                    }
                },
                newKey = { "list-key-${attempts}" }
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onIntent(
            MovementsListIntent.CreateMovement("Café", "10.567", "cat-1", "expense")
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(createCalls.isEmpty())
        assertNotNull(viewModel.currentState.errorMessage)

        viewModel.onIntent(
            MovementsListIntent.CreateMovement("Café", "10.00", "cat-1", "expense")
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, createCalls.size)

        viewModel.onIntent(MovementsListIntent.RetryCreateMovement)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, createCalls.size)
        assertEquals(createCalls[0].second, createCalls[1].second)
    }

    @Test
    fun fuentesGarantizanTextoLocalSinMultipartYConfirmacionHumana() {
        val voiceSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/VoiceAssistantDialog.kt"
        ).readText()
        val apiSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/data/network/FinancialApiService.kt"
        ).readText()
        val shellSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt"
        ).readText()
        val vmSource = File(
            projectRoot,
            "app/src/main/java/mx/nexum/app/financial/ui/RegisterMovementViewModel.kt"
        ).readText()
        val manifest = File(projectRoot, "app/src/main/AndroidManifest.xml").readText()

        assertTrue(voiceSource.contains("RecognizerIntent.ACTION_RECOGNIZE_SPEECH"))
        assertTrue(voiceSource.contains("resolveActivity(context.packageManager)"))
        assertTrue(voiceSource.contains("Presiona 'Hablar ahora' para dictar en es-MX"))
        assertTrue(voiceSource.contains("Micrófono no disponible o permiso denegado"))
        assertFalse(voiceSource.contains("Manifest.permission.RECORD_AUDIO"))
        assertTrue(manifest.contains("<queries>"))
        assertTrue(manifest.contains("android.speech.action.RECOGNIZE_SPEECH"))
        assertTrue(voiceSource.contains("enabled = !isParsing && !state.isSaving"))
        assertTrue(voiceSource.contains("enabled = state.canConfirmMovement"))
        assertTrue(voiceSource.contains("Confirmar y guardar"))
        assertTrue(voiceSource.contains("VoiceTextValidator.validate(voiceText)"))
        assertTrue(voiceSource.contains("VoiceTextModerator.moderate(voiceText)"))
        assertTrue(apiSource.contains("@POST(\"voice/parse\")"))
        assertTrue(apiSource.contains("@Body request: VoiceParseRequest"))
        assertFalse(apiSource.contains("@Multipart"))
        assertTrue(shellSource.contains("parseVoice(text, \"es-MX\")"))
        assertTrue(shellSource.contains("RegisterMovementIntent.CategoriesLoaded"))
        assertTrue(shellSource.contains("RegisterMovementEffect.MovementRegistered"))
        assertTrue(vmSource.contains("ports.createMovement(request, key)"))
        assertTrue(vmSource.contains("ports.refreshMovements()"))
        assertTrue(vmSource.contains("ports.refreshSummary()"))
        assertTrue(vmSource.contains("ports.refreshInsights()"))
        assertTrue(vmSource.contains("ports.refreshDashboard()"))
        assertFalse(manifest.contains("RECORD_AUDIO"))
    }
}
