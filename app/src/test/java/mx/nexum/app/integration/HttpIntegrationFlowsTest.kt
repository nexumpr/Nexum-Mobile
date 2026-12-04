package mx.nexum.app.integration

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.testing.FakeTokenStorage
import mx.nexum.app.financial.data.FinancialRepositoryImpl
import mx.nexum.app.financial.data.network.FinancialApiService
import mx.nexum.app.financial.ui.BudgetsIntent
import mx.nexum.app.financial.ui.BudgetsViewModel
import mx.nexum.app.financial.ui.GoalsIntent
import mx.nexum.app.financial.ui.GoalsViewModel
import mx.nexum.app.financial.ui.MovementsListIntent
import mx.nexum.app.financial.ui.MovementsListViewModel
import mx.nexum.app.financial.ui.PrivacyNoticeViewModel
import mx.nexum.app.financial.ui.RecurringPaymentsIntent
import mx.nexum.app.financial.ui.RecurringPaymentsViewModel
import mx.nexum.app.financial.ui.RemindersIntent
import mx.nexum.app.financial.ui.RemindersViewModel
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Pruebas de integración local: ViewModel → Repository real → Retrofit/OkHttp → MockWebServer.
 * Verifican solicitud HTTP real (método, ruta, cabeceras, cuerpo), deserialización y estado MVI.
 * NO constituyen validación productiva: el servidor es simulado.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HttpIntegrationFlowsTest {

    private lateinit var server: MockWebServer
    private val requests = CopyOnWriteArrayList<RecordedRequest>()
    private val routes = mutableMapOf<String, (RecordedRequest) -> MockResponse>()
    private lateinit var repository: FinancialRepositoryImpl

    private val recurringJson = """{"id":"11111111-1111-1111-1111-111111111111","name":"Renta","amount":"3500.00","currency":"MXN","frequency":"monthly","nextDueDate":"2026-12-28","active":true,"version":2,"type":"expense","startDate":"2026-01-28","dueDay":28}"""
    private val movementJson = """{"id":"m-1","type":"expense","amount":"3500.00","currency":"MXN","categoryId":"housing","description":"Renta","occurredAt":"2026-12-02T10:00:00Z","version":1}"""

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                requests.add(request)
                val key = "${request.method} ${request.requestUrl?.encodedPath}"
                return routes[key]?.invoke(request)
                    ?: MockResponse().setResponseCode(404).setBody("""{"error":{"code":"NOT_FOUND","message":"Recurso no encontrado"}}""")
            }
        }
        server.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/api/v1/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        repository = FinancialRepositoryImpl(
            retrofit.create(FinancialApiService::class.java),
            FakeTokenStorage(mx.nexum.app.core.testing.TestFixtures.syntheticSession.copy(accessToken = "synthetic-access"))
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
        Dispatchers.resetMain()
    }

    private fun route(method: String, path: String, handler: (RecordedRequest) -> MockResponse) {
        routes["$method /api/v1/$path"] = handler
    }

    private fun json(body: String, code: Int = 200, etag: String? = null, delayMs: Long = 0): MockResponse =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body).also {
            if (etag != null) it.setHeader("ETag", etag)
            if (delayMs > 0) it.setBodyDelay(delayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        }

    private fun awaitUntil(timeoutMs: Long = 5000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("Condición no alcanzada a tiempo")
            Thread.sleep(15)
        }
    }

    private fun count(method: String, path: String) =
        requests.count { it.method == method && it.requestUrl?.encodedPath == "/api/v1/$path" }

    // ---------------------------------------------------------------- Pagos recurrentes (E032–E037)

    @Test
    fun registrarPagoRecurrenteUsaE037ConIdempotenciaYRefrescaLaLista() {
        val id = "11111111-1111-1111-1111-111111111111"
        route("GET", "recurring-payments") { json("""{"items":[$recurringJson]}""") }
        route("POST", "recurring-payments/$id/payments") { json(movementJson) }
        val vm = RecurringPaymentsViewModel(repository)
        awaitUntil { vm.currentState.payments.isNotEmpty() }

        vm.onIntent(RecurringPaymentsIntent.RecordPayment(id, "3500.00"))
        awaitUntil { vm.currentState.successCount == 1 }

        val post = requests.first { it.method == "POST" }
        assertEquals("/api/v1/recurring-payments/$id/payments", post.requestUrl?.encodedPath)
        assertEquals("Bearer synthetic-access", post.getHeader("Authorization"))
        val key = post.getHeader("Idempotency-Key")
        assertNotNull(key)
        assertTrue(key!!.length in 16..128)
        val body = post.body.readUtf8()
        assertTrue(body, body.contains("\"amount\":\"3500.00\"") && body.contains("\"currency\":\"MXN\"") && body.contains("\"paidAt\""))
        // No se crea un movimiento aparte (E028): E037 ya lo genera.
        assertEquals(0, count("POST", "movements"))
        // Refresco automático tras el éxito (carga inicial + recarga).
        awaitUntil { count("GET", "recurring-payments") >= 2 }
        assertFalse(vm.currentState.isSubmitting)
    }

    @Test
    fun registrarPagoDosVecesSeguidasEnviaUnaSolaSolicitud() {
        val id = "11111111-1111-1111-1111-111111111111"
        route("GET", "recurring-payments") { json("""{"items":[$recurringJson]}""") }
        route("POST", "recurring-payments/$id/payments") { json(movementJson, delayMs = 400) }
        val vm = RecurringPaymentsViewModel(repository)
        awaitUntil { vm.currentState.payments.isNotEmpty() }

        vm.onIntent(RecurringPaymentsIntent.RecordPayment(id, "3500.00"))
        vm.onIntent(RecurringPaymentsIntent.RecordPayment(id, "3500.00"))
        awaitUntil { vm.currentState.successCount == 1 }

        assertEquals(1, count("POST", "recurring-payments/$id/payments"))
    }

    @Test
    fun errorDelServidorConservaElFormularioSinReportarExito() {
        val id = "11111111-1111-1111-1111-111111111111"
        route("GET", "recurring-payments") { json("""{"items":[$recurringJson]}""") }
        route("POST", "recurring-payments/$id/payments") {
            json("""{"error":{"code":"BUSINESS_RULE_VIOLATION","message":"Regla de negocio no cumplida"}}""", code = 422)
        }
        val vm = RecurringPaymentsViewModel(repository)
        awaitUntil { vm.currentState.payments.isNotEmpty() }

        vm.onIntent(RecurringPaymentsIntent.RecordPayment(id, "3500.00"))
        awaitUntil { vm.currentState.errorMessage != null }

        assertEquals(0, vm.currentState.successCount)
        assertFalse(vm.currentState.isSubmitting)
    }

    @Test
    fun crearPagoRecurrenteValidaFechaAntesDeEnviar() {
        route("GET", "recurring-payments") { json("""{"items":[]}""") }
        val vm = RecurringPaymentsViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(
            RecurringPaymentsIntent.CreatePayment("Renta", "3500", "2026-12-10", "2026-12-01")
        )
        // El error de validación vive en el formulario (formError) y no contamina la lista.
        awaitUntil { vm.currentState.formError != null }

        assertNull(vm.currentState.errorMessage)
        assertEquals(0, count("POST", "recurring-payments"))
        assertEquals(0, vm.currentState.successCount)
    }

    // ---------------------------------------------------------------- Presupuestos (E048–E050)

    private fun budgetsRoutes(etag: String?) {
        route("GET", "budgets") {
            json(
                """{"items":[{"categoryId":"food","period":"${YearMonth.now()}","limitAmount":"100.00","currency":"MXN","version":1}]}""",
                etag = etag
            )
        }
        route("GET", "budgets/usage") { json("""{"items":[{"categoryId":"food","period":"${YearMonth.now()}","usedAmount":"20.00","limitAmount":"100.00","currency":"MXN"}]}""") }
        route("GET", "catalogs/categories") { json("""{"items":[{"id":"food","name":"Alimentación","type":"expense"},{"id":"health","name":"Salud","type":"expense"}]}""") }
    }

    @Test
    fun presupuestoReemplazaElConjuntoCompletoConIfMatchYPeriodoActual() {
        budgetsRoutes("\"b${YearMonth.now()}-3\"")
        route("PUT", "budgets") { json("""{"items":[]}""", etag = "\"b${YearMonth.now()}-4\"") }
        val vm = BudgetsViewModel(repository)
        vm.onIntent(BudgetsIntent.LoadBudgets)
        awaitUntil { vm.currentState.budgetItems.isNotEmpty() && vm.currentState.categories.isNotEmpty() }

        vm.onIntent(BudgetsIntent.SaveBudget("health", "300"))
        awaitUntil { vm.currentState.successCount == 1 }

        val put = requests.first { it.method == "PUT" }
        assertEquals("\"b${YearMonth.now()}-3\"", put.getHeader("If-Match"))
        val body = put.body.readUtf8()
        assertTrue(body, body.contains("\"period\":\"${YearMonth.now()}\""))
        assertTrue(body, body.contains("\"categoryId\":\"food\"") && body.contains("\"categoryId\":\"health\""))
        assertTrue(body, body.contains("\"limitAmount\":\"300.00\""))
    }

    @Test
    fun presupuestoSinEtagNoInventaVersionNiEnviaPut() {
        budgetsRoutes(null)
        val vm = BudgetsViewModel(repository)
        vm.onIntent(BudgetsIntent.LoadBudgets)
        awaitUntil { vm.currentState.budgetItems.isNotEmpty() }

        vm.onIntent(BudgetsIntent.SaveBudget("health", "300.00"))
        awaitUntil { vm.currentState.errorMessage != null }

        assertEquals(0, count("PUT", "budgets"))
        assertEquals(0, vm.currentState.successCount)
    }

    @Test
    fun presupuestoFallidoNoSeReportaComoGuardado() {
        budgetsRoutes("\"b${YearMonth.now()}-3\"")
        route("PUT", "budgets") { json("""{"error":{"code":"INVALID_REQUEST","message":"Categoría inválida"}}""", code = 400) }
        val vm = BudgetsViewModel(repository)
        vm.onIntent(BudgetsIntent.LoadBudgets)
        awaitUntil { vm.currentState.budgetItems.isNotEmpty() }

        vm.onIntent(BudgetsIntent.SaveBudget("health", "300.00"))
        awaitUntil { vm.currentState.errorMessage != null }

        assertEquals(0, vm.currentState.successCount)
        assertNull(vm.currentState.successMessage)
    }

    // ---------------------------------------------------------------- Metas y aportaciones (E038–E047)

    @Test
    fun metaConFechaInvalidaNoSustituyeLaFechaNiEnviaSolicitud() {
        route("GET", "goals") { json("""{"items":[]}""") }
        val vm = GoalsViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(GoalsIntent.CreateGoal("Viaje", "12000.00", "0.00", "31/12/2030"))
        awaitUntil { vm.currentState.formError != null }

        assertEquals(0, count("POST", "goals"))
        assertTrue(vm.currentState.formError!!.contains("AAAA-MM-DD"))
    }

    @Test
    fun metaConFechaPasadaSeRechazaConValidacionClara() {
        route("GET", "goals") { json("""{"items":[]}""") }
        val vm = GoalsViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(GoalsIntent.CreateGoal("Viaje", "12000.00", "0.00", LocalDate.now().minusDays(1).toString()))
        awaitUntil { vm.currentState.formError != null }

        assertEquals(0, count("POST", "goals"))
    }

    @Test
    fun crearMetaEnviaDecimalesExactosIdempotenciaYRefrescaTrasConfirmacion() {
        val date = LocalDate.now().plusMonths(6).toString()
        route("GET", "goals") { json("""{"items":[]}""") }
        route("POST", "goals") {
            json("""{"id":"g-1","name":"Viaje","targetAmount":"12000.50","savedAmount":"0.00","currency":"MXN","targetDate":"$date","status":"active","version":1}""", code = 201)
        }
        val vm = GoalsViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(GoalsIntent.CreateGoal("Viaje", "12000.5", "", date))
        awaitUntil { vm.currentState.successCount == 1 }

        val post = requests.first { it.method == "POST" }
        val body = post.body.readUtf8()
        assertTrue(body, body.contains("\"targetAmount\":\"12000.50\"") && body.contains("\"initialSavedAmount\":\"0.00\""))
        assertTrue(body, body.contains("\"targetDate\":\"$date\""))
        assertNotNull(post.getHeader("Idempotency-Key"))
        awaitUntil { count("GET", "goals") >= 2 }
    }

    @Test
    fun revertirAportacionEnviaMotivoEIdempotency() {
        route("GET", "goals") { json("""{"items":[]}""") }
        route("GET", "goal-contributions") {
            json("""{"items":[{"id":"c-1","amount":"100.00","currency":"MXN","allocations":[{"goalId":"g-1","amount":"100.00"}],"occurredAt":"2026-12-01T10:00:00Z","status":"applied","version":1}]}""")
        }
        route("POST", "goal-contributions/c-1/reverse") {
            json("""{"id":"c-1","amount":"100.00","currency":"MXN","allocations":[{"goalId":"g-1","amount":"100.00"}],"occurredAt":"2026-12-01T10:00:00Z","status":"reversed","version":2}""")
        }
        route("GET", "financial-summary") { json("""{}""") }
        val vm = GoalsViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(GoalsIntent.OpenHistory)
        awaitUntil { vm.currentState.contributions.isNotEmpty() }
        vm.onIntent(GoalsIntent.ReverseContribution("c-1", "Corrección autorizada"))
        awaitUntil { vm.currentState.successCount == 1 }

        val post = requests.first { it.method == "POST" }
        assertEquals("/api/v1/goal-contributions/c-1/reverse", post.requestUrl?.encodedPath)
        assertTrue(post.body.readUtf8().contains("\"reason\":\"Corrección autorizada\""))
        assertNotNull(post.getHeader("Idempotency-Key"))
    }

    // ---------------------------------------------------------------- Movimientos (E027–E031)

    @Test
    fun movimientosUsanFiltroDeServidorYCursorReal() {
        route("GET", "catalogs/categories") { json("""{"items":[{"id":"food","name":"Alimentación","type":"expense"}]}""") }
        route("GET", "movements") { req ->
            val cursor = req.requestUrl?.queryParameter("cursor")
            if (cursor == null) {
                json("""{"items":[{"id":"m-1","type":"expense","amount":"10.00","currency":"MXN","categoryId":"food","description":"Café","occurredAt":"2026-12-01T10:00:00Z","version":1}],"nextCursor":"c2"}""")
            } else {
                json("""{"items":[{"id":"m-2","type":"expense","amount":"20.00","currency":"MXN","categoryId":"food","description":"Comida","occurredAt":"2026-11-30T10:00:00Z","version":1}]}""")
            }
        }
        val vm = MovementsListViewModel(repository)
        awaitUntil { vm.currentState.movements.isNotEmpty() }

        vm.onIntent(MovementsListIntent.FilterChanged("expense"))
        awaitUntil { requests.any { it.requestUrl?.queryParameter("type") == "expense" } }
        awaitUntil { vm.currentState.nextCursor == "c2" }
        vm.onIntent(MovementsListIntent.LoadMore)
        awaitUntil { vm.currentState.movements.size == 2 }

        assertTrue(requests.any { it.requestUrl?.queryParameter("cursor") == "c2" && it.requestUrl?.queryParameter("type") == "expense" })
        assertNull(vm.currentState.nextCursor)
    }

    @Test
    fun movimientoUsaCategoriaDelCatalogoYMontoDecimalExacto() {
        route("GET", "catalogs/categories") { json("""{"items":[{"id":"food","name":"Alimentación","type":"expense"}]}""") }
        route("GET", "movements") { json("""{"items":[]}""") }
        route("POST", "movements") {
            json("""{"id":"m-9","type":"expense","amount":"10.50","currency":"MXN","categoryId":"food","description":"Café","occurredAt":"2026-12-02T10:00:00Z","version":1}""", code = 201)
        }
        route("GET", "financial-summary") { json("""{}""") }
        route("GET", "analytics/insights") { json("""{"items":[]}""") }
        route("GET", "dashboard") { json("""{}""") }
        val vm = MovementsListViewModel(repository)
        awaitUntil { vm.currentState.categories.isNotEmpty() }

        // "comida" es una etiqueta visible, no un ID del catálogo: se rechaza sin llegar al servidor.
        vm.onIntent(MovementsListIntent.CreateMovement("Café", "10.5", "comida", "expense"))
        awaitUntil { vm.currentState.errorMessage != null }
        assertEquals(0, count("POST", "movements"))

        vm.onIntent(MovementsListIntent.CreateMovement("Café", "10.5", "food", "expense"))
        awaitUntil { vm.currentState.successCount == 1 }
        val post = requests.first { it.method == "POST" }
        val body = post.body.readUtf8()
        assertTrue(body, body.contains("\"amount\":\"10.50\"") && body.contains("\"categoryId\":\"food\""))
        assertNotNull(post.getHeader("Idempotency-Key"))
    }

    // ---------------------------------------------------------------- Recordatorios (E064–E067)

    @Test
    fun recordatorioNoCierraFormularioSiElServidorFalla() {
        route("GET", "reminders") { json("""{"items":[]}""") }
        route("POST", "reminders") { json("""{"error":{"code":"INTERNAL_ERROR","message":"Error interno"}}""", code = 500) }
        val vm = RemindersViewModel(repository)
        vm.onIntent(RemindersIntent.LoadReminders)
        awaitUntil { !vm.currentState.isLoading }

        vm.onIntent(RemindersIntent.CreateReminder("Pagar luz", java.time.Instant.now().plusSeconds(86_400).toString()))
        awaitUntil { vm.currentState.errorMessage != null }

        assertEquals(0, vm.currentState.successCount)
        assertFalse(vm.currentState.isSubmitting)
        val post = requests.first { it.method == "POST" }
        assertNotNull(post.getHeader("Idempotency-Key"))
        assertTrue(post.body.readUtf8().contains("\"timezone\""))
    }

    // ---------------------------------------------------------------- Ingreso (E024/E025) y privacidad (E015)

    @Test
    fun ingresoSeEnviaComoDecimalExactoConIfMatchDelServidor() = runTest {
        route("GET", "income") { json("""{"amount":"1000.00","frequency":"monthly","version":3}""", etag = "\"v3\"") }
        route("PUT", "income") { json("""{"amount":"1234.50","frequency":"monthly","version":4}""") }

        val result = repository.updateIncomeExact("1234.50", "monthly")

        assertTrue(result is AuthResult.Success)
        val put = requests.first { it.method == "PUT" }
        assertEquals("\"v3\"", put.getHeader("If-Match"))
        assertTrue(put.body.readUtf8().contains("\"amount\":\"1234.50\""))
    }

    @Test
    fun avisoDePrivacidadNoSeInventaCuandoElServidorFalla() {
        route("GET", "privacy/notices/current") { json("""{"error":{"code":"DEPENDENCY_UNAVAILABLE","message":"Servicio no disponible"}}""", code = 503) }
        route("GET", "users/me/consents") { json("""{"items":[]}""") }
        val vm = PrivacyNoticeViewModel(repository)
        awaitUntil { !vm.currentState.isLoading }

        assertNull(vm.currentState.notice)
        assertNotNull(vm.currentState.errorMessage)
        vm.onIntent(mx.nexum.app.financial.ui.PrivacyNoticeIntent.AcceptConsent("v1.0"))
        Thread.sleep(150)
        assertEquals(0, count("POST", "users/me/consents"))
    }
}
