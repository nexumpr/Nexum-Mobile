package mx.nexum.app.integration

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.testing.FakeTokenStorage
import mx.nexum.app.financial.data.FinancialRepositoryImpl
import mx.nexum.app.financial.data.dto.ConsentPurpose
import mx.nexum.app.financial.data.dto.MovementPatchRequest
import mx.nexum.app.financial.data.dto.QuietHours
import mx.nexum.app.financial.data.dto.UpdateNotificationPreferencesRequest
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
import java.math.BigDecimal
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Paso 4B: pruebas HTTP reales (repositorio real → Retrofit/OkHttp → MockWebServer) de los contratos
 * corregidos. El servidor es simulado: no constituye evidencia productiva.
 */
class Paso4bHttpContractTest {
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

    // ---- A01 (E016/E017)
    @Test
    fun consentimientosPaginanPorCursorYE017EnviaCuerpoExactoSinIdempotencyKeyYLuegoSeLee() = runBlocking {
        val store = mutableListOf<String>()
        route("POST", "users/me/consents") { req ->
            store.add(req.body.readUtf8())
            json("""{"id":"c1","noticeVersion":"2026-11","purpose":"analytics","granted":false,"recordedAt":"2026-12-02T10:00:00Z"}""", 201)
        }
        route("GET", "users/me/consents") { req ->
            if (req.requestUrl?.queryParameter("cursor") == null)
                json("""{"items":[{"id":"c0","noticeVersion":"2026-11","purpose":"privacyNotice","granted":true,"recordedAt":"2026-12-01T10:00:00Z"}],"nextCursor":"n2"}""")
            else json("""{"items":[{"id":"c1","noticeVersion":"2026-11","purpose":"analytics","granted":false,"recordedAt":"2026-12-02T10:00:00Z"}],"nextCursor":null}""")
        }
        val created = repo.recordConsentDecision("2026-11", ConsentPurpose.ANALYTICS, false) as AuthResult.Success
        val body = obj(store.single())
        assertEquals(setOf("noticeVersion", "purpose", "granted"), body.keys())
        assertEquals("2026-11", body.getString("noticeVersion")); assertEquals("analytics", body.getString("purpose")); assertEquals(false, body.getBoolean("granted"))
        assertNull(sent("POST", "users/me/consents").single().getHeader("Idempotency-Key"))
        assertEquals(false, created.data.granted)
        val all = (repo.getUserConsents() as AuthResult.Success).data
        assertEquals(listOf("c0", "c1"), all.map { it.id })
        assertEquals(listOf("privacyNotice", "analytics"), all.map { it.purpose })
        assertEquals("n2", sent("GET", "users/me/consents")[1].requestUrl?.queryParameter("cursor"))
    }

    @Test
    fun consentimientoRechazadoPorServidorSeInformaYNoSeSimulaAceptacion() = runBlocking {
        route("POST", "users/me/consents") { json("""{"error":{"code":"NOTICE_VERSION_UNKNOWN","message":"Versión desconocida"}}""", 422) }
        assertTrue(repo.recordConsentDecision("0", ConsentPurpose.PRIVACY_NOTICE, true) is AuthResult.Failure)
    }

    // ---- A03 (E018/E019)
    @Test
    fun onboardingPatchEnviaSoloCamposContractualesSinIdempotencyKey() = runBlocking {
        route("PATCH", "users/me/onboarding") { json("""{"completedSteps":["profile","income"],"done":false,"version":2,"microphone":false,"notifications":null,"configured":true,"completedAt":null}""") }
        val r = repo.completeOnboarding(listOf("profile", "income", "profile"), microphone = false, notifications = null, configured = true) as AuthResult.Success
        val req = sent("PATCH", "users/me/onboarding").single()
        val body = obj(req.body.readUtf8())
        assertEquals(listOf("profile", "income"), body.getAsJsonArray("completedSteps").map { it.asString })
        assertTrue(!body.has("completed") && !body.has("limitedMode") && !body.has("notifications"))
        assertEquals(false, body.getBoolean("microphone")); assertEquals(true, body.getBoolean("configured"))
        assertNull(req.getHeader("Idempotency-Key"))
        assertEquals(false, r.data.done); assertEquals(2, r.data.version)
    }

    // ---- A04 (E021)
    @Test
    fun bootstrapLeePerfilResumenYVersionDeCatalogoSinParametrosInventados() = runBlocking {
        route("GET", "bootstrap") {
            json("""{"profile":{"id":"u1","email":"a@example.test","displayName":"Ana","emailVerified":true},"financialSummary":{"period":"2026-12","currency":"MXN","income":"0.00","expenses":"10.50","savings":"0.00","net":"-10.50","asOf":"2026-12-02T10:00:00Z"},"catalogVersion":"cat-7"}""")
        }
        val r = (repo.getBootstrap() as AuthResult.Success).data
        assertEquals("Ana", r.profile?.displayName); assertEquals("cat-7", r.catalogVersion); assertEquals("-10.50", r.financialSummary?.net)
        assertNull(sent("GET", "bootstrap").single().requestUrl?.queryParameter("include"))
    }

    // ---- B01 (E026)
    @Test
    fun resumenE026ConservaNetoNegativoDecimalesYNoReconstruyeConOtrasConsultas() = runBlocking {
        route("GET", "financial-summary") {
            json("""{"period":"2026-12","currency":"MXN","income":"0.00","expenses":"1234.56","savings":"100.10","net":"-1334.66","asOf":"2026-12-02T10:00:00Z"}""")
        }
        val s = (repo.getFinancialSummary() as AuthResult.Success).data
        assertEquals(BigDecimal("0.00"), s.incomeAmount)
        assertEquals(BigDecimal("1234.56"), s.expensesAmount)
        assertEquals(BigDecimal("-1334.66"), s.netAmount)
        assertEquals("2026-12", s.period)
        assertEquals("solo debe existir una solicitud E026", 1, requests.size)
    }

    @Test
    fun resumenE026ConErrorDelServidorNoFabricaCeros() = runBlocking {
        route("GET", "financial-summary") { json("""{"error":{"code":"INTERNAL","message":"fallo"}}""", 500) }
        assertTrue(repo.getFinancialSummary() is AuthResult.Failure)
    }

    // ---- B03 (E029/E030)
    @Test
    fun detalleDeMovimientoTraeEtagYPatchEnviaSoloTresCamposConIfMatch() = runBlocking {
        val mv = """{"id":"m1","type":"expense","amount":"99.99","currency":"MXN","categoryId":"food","description":"Cena","occurredAt":"2026-12-02T10:00:00Z","version":3}"""
        route("GET", "movements/m1") { json(mv, etag = "\"m1-v3\"") }
        route("PATCH", "movements/m1") { json(mv.replace("Cena", "Cena editada").replace("\"version\":3", "\"version\":4"), etag = "\"m1-v4\"") }
        val detail = (repo.getMovementDetailOleada2("m1") as AuthResult.Success).data
        assertEquals("\"m1-v3\"", detail.etag)
        val updated = repo.updateMovementOleada2("m1", detail.etag!!, MovementPatchRequest(description = "Cena editada")) as AuthResult.Success
        val req = sent("PATCH", "movements/m1").single()
        assertEquals("\"m1-v3\"", req.getHeader("If-Match"))
        assertEquals(setOf("description"), obj(req.body.readUtf8()).keys())
        assertEquals("Cena editada", updated.data.description)
        assertTrue(sent("DELETE", "movements/m1").isEmpty() && sent("POST", "movements").isEmpty())
    }

    @Test
    fun patchDeMovimientoConEtagViejoDevuelve412ComoFalloSinReintentoAutomatico() = runBlocking {
        route("PATCH", "movements/m1") { json("""{"error":{"code":"PRECONDITION_FAILED","message":"Versión desactualizada"}}""", 412) }
        assertTrue(repo.updateMovementOleada2("m1", "\"old\"", MovementPatchRequest(description = "x")) is AuthResult.Failure)
        assertEquals(1, sent("PATCH", "movements/m1").size)
    }

    // ---- B05 (E040)
    @Test
    fun detalleDeMetaUsaGetPorId() = runBlocking {
        route("GET", "goals/g1") { json("""{"id":"g1","name":"Viaje","targetAmount":"1000.00","savedAmount":"250.25","currency":"MXN","targetDate":"2027-01-31","status":"active","version":2}""") }
        val g = (repo.getGoalDetailOleada2("g1") as AuthResult.Success).data
        assertEquals("250.25", g.savedAmount); assertEquals(1, sent("GET", "goals/g1").size)
    }

    // ---- C02 (E057/E058)
    @Test
    fun preferenciasDeNotificacionEnviaTodosLosCamposSinIfMatch() = runBlocking {
        route("GET", "notification-preferences") { json("""{"pushEnabled":true,"emailEnabled":false,"reminderEnabled":true}""") }
        route("PUT", "notification-preferences") { json("""{"pushEnabled":false,"emailEnabled":true,"reminderEnabled":true}""") }
        val req = UpdateNotificationPreferencesRequest(
            pushEnabled = false, emailEnabled = true, reminderEnabled = true, budgetAlerts = false, goalUpdates = true,
            recurringReminders = false, streakReminders = true, timeZone = "America/Mexico_City",
            quietHours = QuietHours(true, "22:00", "07:00")
        )
        assertTrue(repo.updateNotificationPreferences(req) is AuthResult.Success)
        val put = sent("PUT", "notification-preferences").single()
        assertNull(put.getHeader("If-Match"))
        val b = obj(put.body.readUtf8())
        assertEquals(setOf("pushEnabled", "emailEnabled", "reminderEnabled", "budgetAlerts", "goalUpdates", "recurringReminders", "streakReminders", "timeZone", "quietHours"), b.keys())
        assertEquals("America/Mexico_City", b.getString("timeZone")); assertEquals("22:00", b.getobj("quietHours").getString("start"))
        assertTrue(sent("GET", "notification-preferences").isEmpty())
    }

    // ---- C04 (E066)
    @Test
    fun editarRecordatorioUsaIfMatchYEnviaFechaRfc3339YFrecuencia() = runBlocking {
        route("PATCH", "reminders/r1") { json("""{"id":"r1","title":"Pagar luz","dueAt":"2026-12-10T15:30:00Z","active":true,"version":3,"frequency":"weekly","timezone":"America/Mexico_City"}""") }
        val r = repo.updateReminder("r1", "\"r1-v2\"", "Pagar luz", "2026-12-10T15:30:00Z", true, "weekly")
        assertTrue(r is AuthResult.Success)
        val req = sent("PATCH", "reminders/r1").single()
        assertEquals("\"r1-v2\"", req.getHeader("If-Match"))
        val b = obj(req.body.readUtf8())
        assertEquals("2026-12-10T15:30:00Z", b.getString("dueAt")); assertEquals("weekly", b.getString("frequency")); assertEquals(true, b.getBoolean("active"))
    }
}
