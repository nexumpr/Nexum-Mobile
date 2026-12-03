package mx.nexum.app.integration

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.testing.FakeTokenStorage
import mx.nexum.app.financial.data.FinancialRepositoryImpl
import mx.nexum.app.financial.data.network.FinancialApiService
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Paso 5: pruebas HTTP reales de operaciones que carecían de ellas (repositorio real → Retrofit/OkHttp → MockWebServer) de los contratos
 * corregidos. El servidor es simulado: no constituye evidencia productiva.
 */
class Paso5HttpContractTest {
    private lateinit var server: MockWebServer
    private val requests = CopyOnWriteArrayList<RecordedRequest>()
    private val routes = mutableMapOf<String, (RecordedRequest) -> MockResponse>()
    private lateinit var repo: FinancialRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                requests.add(request)
                return routes["${request.method} ${request.requestUrl?.encodedPath}"]?.invoke(request)
                    ?: MockResponse().setResponseCode(404).setBody("""{"error":{"code":"NOT_FOUND","message":"x"}}""")
            }
        }
        server.start()
        val retrofit = Retrofit.Builder().baseUrl(server.url("/api/v1/")).addConverterFactory(GsonConverterFactory.create()).build()
        repo = FinancialRepositoryImpl(
            retrofit.create(FinancialApiService::class.java),
            FakeTokenStorage(mx.nexum.app.core.testing.TestFixtures.syntheticSession.copy(accessToken = "synthetic-access"))
        )
    }

    @After fun tearDown() = server.shutdown()

    private fun route(method: String, path: String, h: (RecordedRequest) -> MockResponse) { routes["$method /api/v1/$path"] = h }
    private fun json(body: String, code: Int = 200, etag: String? = null) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body).also { r -> etag?.let { r.setHeader("ETag", it) } }
    private fun sent(method: String, path: String) = requests.filter { it.method == method && it.requestUrl?.encodedPath == "/api/v1/$path" }

    private fun obj(text: String): JsonObject = JsonParser.parseString(text).asJsonObject
    private fun JsonObject.keys(): Set<String> = keySet()
    private fun JsonObject.getString(k: String) = get(k).asString
    private fun JsonObject.getBoolean(k: String) = get(k).asBoolean
    private fun JsonObject.getobj(k: String) = getAsJsonObject(k)

    // ---- E034
    @Test
    fun detalleDePagoRecurrenteTraeEtagYVersionVigente() = runBlocking {
        route("GET", "recurring-payments/p1") {
            json("""{"id":"p1","name":"Renta","amount":"3500.00","currency":"MXN","frequency":"monthly","nextDueDate":"2026-12-28","active":true,"version":4,"type":"expense","startDate":"2026-01-28","dueDay":28}""", etag = "\"p1-v4\"")
        }
        val d = (repo.getRecurringPaymentDetailOleada2("p1") as AuthResult.Success).data
        assertEquals("\"p1-v4\"", d.etag); assertEquals("3500.00", d.payment.amount); assertEquals(4, d.payment.version)
        assertEquals("Bearer synthetic-access", sent("GET", "recurring-payments/p1").single().getHeader("Authorization"))
    }

    // ---- E041
    @Test
    fun editarMetaEnviaPatchConIfMatchYSoloCamposCambiados() = runBlocking {
        route("PATCH", "goals/g1") { json("""{"id":"g1","name":"Viaje","targetAmount":"1500.00","savedAmount":"0.00","currency":"MXN","targetDate":"2027-02-01","status":"active","version":3}""") }
        val r = repo.updateGoal("g1", mx.nexum.app.financial.data.dto.GoalPatch(targetAmount = "1500.00"), "\"g1-v2\"")
        assertTrue(r is AuthResult.Success)
        val req = sent("PATCH", "goals/g1").single()
        assertEquals("\"g1-v2\"", req.getHeader("If-Match"))
        assertEquals(setOf("targetAmount"), obj(req.body.readUtf8()).keys())
    }

    // ---- E042
    @Test
    fun eliminarMetaUsaDeleteSobreElRecursoYNoDevuelveExitoSiFalla() = runBlocking {
        route("GET", "goals/g1") { json("""{"id":"g1","name":"Viaje","targetAmount":"1000.00","savedAmount":"0.00","currency":"MXN","targetDate":"2027-01-31","status":"active","version":2}""", etag = "\"g1-v2\"") }
        route("DELETE", "goals/g1") { MockResponse().setResponseCode(204) }
        assertTrue(repo.deleteGoalOleada3("g1") is AuthResult.Success)
        assertEquals(1, sent("DELETE", "goals/g1").size)
        routes["DELETE /api/v1/goals/g1"] = { json("""{"error":{"code":"CONFLICT","message":"x"}}""", 409) }
        assertTrue(repo.deleteGoalOleada3("g1") is AuthResult.Failure)
    }

    // ---- E052–E056
    @Test
    fun analiticaConsultaCadaEndpointConElPeriodoIndicado() = runBlocking {
        route("GET", "analytics/insights") { json("""{"items":[],"nextCursor":null,"enoughData":false,"minimumSamples":10}""") }
        route("GET", "analytics/categories") { json("""{"items":[{"categoryId":"food","period":"2026-12","amount":"120.50","currency":"MXN","percentage":60}],"nextCursor":null}""") }
        route("GET", "analytics/spending-patterns") { json("""{"items":[],"nextCursor":null}""") }
        route("GET", "analytics/recommendations") { json("""{"items":[],"nextCursor":null,"hasEnoughData":false}""") }
        route("GET", "analytics/savings-streak") { json("""{"days":3,"timezone":"America/Mexico_City","asOfDate":"2026-12-02"}""") }
        val insights = (repo.getInsights("2026-12") as AuthResult.Success).data
        assertEquals(false, insights.enoughData); assertEquals(10, insights.minimumSamples)
        val cats = (repo.getCategoryAnalytics("2026-12") as AuthResult.Success).data.items.single()
        assertEquals("120.50", cats.amount); assertEquals(60, cats.percentage)
        assertTrue(repo.getSpendingPatterns("2026-12") is AuthResult.Success)
        assertEquals(false, (repo.getRecommendations("2026-12") as AuthResult.Success).data.hasEnoughData)
        assertEquals(3, (repo.getSavingsStreak() as AuthResult.Success).data.days)
        listOf("analytics/insights", "analytics/categories", "analytics/spending-patterns", "analytics/recommendations").forEach {
            assertEquals(it, "2026-12", sent("GET", it).single().requestUrl?.queryParameter("period"))
        }
    }

    @Test
    fun analiticaConErrorDelServidorNoSeReportaComoVacia() = runBlocking {
        route("GET", "analytics/categories") { json("""{"error":{"code":"INTERNAL","message":"x"}}""", 500) }
        assertTrue(repo.getCategoryAnalytics("2026-12") is AuthResult.Failure)
    }

    // ---- E059–E063
    @Test
    fun registroDeDispositivoEnviaProveedorTokenEIdempotencyKey() = runBlocking {
        route("POST", "devices/push-tokens") { json("""{"id":"d1","provider":"fcm","deviceLabel":"Android","registeredAt":"2026-12-02T10:00:00Z"}""", 201) }
        val r = repo.registerPushToken("synthetic-fcm-token", "Android", "key-1") as AuthResult.Success
        val req = sent("POST", "devices/push-tokens").single()
        assertEquals("key-1", req.getHeader("Idempotency-Key"))
        val b = obj(req.body.readUtf8())
        assertEquals("fcm", b.get("provider").asString); assertEquals("synthetic-fcm-token", b.get("token").asString)
        assertEquals("d1", r.data.id)
    }

    @Test
    fun revocarDispositivoUsaDeleteSobreSuRegistro() = runBlocking {
        route("DELETE", "devices/push-tokens/d1") { MockResponse().setResponseCode(204) }
        assertTrue(repo.deletePushToken("d1") is AuthResult.Success)
        assertEquals(1, sent("DELETE", "devices/push-tokens/d1").size)
    }

    @Test
    fun notificacionesPaginanFiltranYSeMarcanComoLeidas() = runBlocking {
        route("GET", "notifications") { req ->
            if (req.requestUrl?.queryParameter("cursor") == null)
                json("""{"items":[{"id":"n1","title":"A","message":"m","isRead":false,"createdAt":"2026-12-02T10:00:00Z"}],"nextCursor":"c2","unreadCount":2}""")
            else json("""{"items":[{"id":"n2","title":"B","message":"m","isRead":false,"createdAt":"2026-12-01T10:00:00Z"}],"nextCursor":null,"unreadCount":2}""")
        }
        route("PATCH", "notifications/n1/read") { json("""{"id":"n1","title":"A","message":"m","isRead":true,"createdAt":"2026-12-02T10:00:00Z","unreadCount":1}""") }
        route("POST", "notifications/read-all") { json("""{"status":"accepted","requestId":"r-1"}""", 202) }
        val p1 = (repo.getNotifications(limit = 1, isRead = false) as AuthResult.Success).data
        assertEquals("c2", p1.nextCursor); assertEquals(2, p1.unreadCount)
        val first = sent("GET", "notifications").single().requestUrl!!
        assertEquals("1", first.queryParameter("limit")); assertEquals("false", first.queryParameter("isRead"))
        val p2 = (repo.getNotifications(limit = 1, cursor = "c2", isRead = false) as AuthResult.Success).data
        assertEquals(listOf("n2"), p2.items.map { it.id })
        assertEquals(true, (repo.markNotificationRead("n1") as AuthResult.Success).data.isRead)
        val accepted = (repo.markAllNotificationsReadAccepted() as AuthResult.Success).data
        assertEquals("accepted", accepted.status)
        assertEquals(1, sent("POST", "notifications/read-all").size)
    }

    // ---- E067
    @Test
    fun eliminarRecordatorioUsaDeleteYUnFalloNoSeInformaComoExito() = runBlocking {
        route("DELETE", "reminders/r1") { MockResponse().setResponseCode(204) }
        assertTrue(repo.deleteReminder("r1") is AuthResult.Success)
        routes["DELETE /api/v1/reminders/r1"] = { json("""{"error":{"code":"NOT_FOUND","message":"x"}}""", 404) }
        assertTrue(repo.deleteReminder("r1") is AuthResult.Failure)
        assertEquals(2, sent("DELETE", "reminders/r1").size)
    }
}
