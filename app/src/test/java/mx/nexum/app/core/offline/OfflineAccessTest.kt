package mx.nexum.app.core.offline

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.RefreshOutcome
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.auth.ui.AccessPhase
import mx.nexum.app.auth.ui.EmailAccessPorts
import mx.nexum.app.auth.ui.EmailAccessViewModel
import mx.nexum.app.auth.ui.ProfileReply
import mx.nexum.app.auth.ui.ServerEmailStatusChecker
import mx.nexum.app.auth.ui.VerificationStatus
import mx.nexum.app.auth.ui.VerifiedAccess
import mx.nexum.app.core.testing.FakeTokenStorage
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException

class MemBlobs : OfflineBlobStore {
    val map = mutableMapOf<Pair<String, String>, ByteArray>()
    override fun put(userId: String, key: String, bytes: ByteArray) { map[userId to key] = bytes }
    override fun get(userId: String, key: String) = map[userId to key]
    override fun clearUser(userId: String) { map.keys.removeAll { it.first == userId } }
    override fun clearAll() = map.clear()
    override fun purgeExcept(userId: String) { map.keys.removeAll { it.first != userId } }
}

class OfflineCacheTest {
    private lateinit var server: MockWebServer
    private val blobs = MemBlobs()
    private val state = OfflineStateHolder()
    private var user: String? = "u1"
    private var net = true
    private var clock = 1_000L

    @Before fun up() { server = MockWebServer(); server.start() }
    @After fun down() { runCatching { server.shutdown() } }

    private fun client() = OkHttpClient.Builder()
        .addInterceptor(OfflineCacheInterceptor({ blobs }, { user }, { net }, state, { clock })).build()

    private fun get(path: String) = Request.Builder().url(server.url(path)).build()

    @Test fun getExitosoSeGuardaYSeSirveSinConexion() {
        server.enqueue(MockResponse().setBody("""{"v":1}"""))
        assertEquals("""{"v":1}""", client().newCall(get("/movements")).execute().body!!.string())
        server.shutdown()
        val r = client().newCall(get("/movements")).execute()
        assertEquals(200, r.code); assertEquals("""{"v":1}""", r.body!!.string())
        assertTrue(state.status.value.isOffline); assertFalse(state.status.value.hasMissingData)
        assertEquals(1_000L, state.status.value.lastLiveSyncMillis)
    }

    @Test fun sinDatosPrevios_noInventaNadaYMarcaFaltante() {
        server.shutdown()
        try { client().newCall(get("/goals")).execute(); throw AssertionError("debía fallar") } catch (_: IOException) {}
        assertTrue(state.status.value.hasMissingData)
        assertTrue(blobs.map.isEmpty())
    }

    @Test fun datosSeparadosPorCuenta() {
        server.enqueue(MockResponse().setBody("A"))
        client().newCall(get("/movements")).execute().close()
        server.shutdown(); user = "u2"
        try { client().newCall(get("/movements")).execute(); throw AssertionError("u2 no debe ver datos de u1") } catch (_: IOException) {}
    }

    @Test fun rutasDeAuthExportYSesionesNoSeCachean() {
        for (p in listOf("/auth/login", "/users/me/export", "/auth/sessions")) {
            server.enqueue(MockResponse().setBody("secreto"))
            client().newCall(get(p)).execute().close()
        }
        assertTrue(blobs.map.isEmpty())
    }

    @Test fun errorTemporal5xxSirveCacheYNoCierraSesion() {
        server.enqueue(MockResponse().setBody("ok"))
        server.enqueue(MockResponse().setResponseCode(503))
        client().newCall(get("/budgets")).execute().close()
        val r = client().newCall(get("/budgets")).execute()
        assertEquals("ok", r.body!!.string()); assertTrue(state.status.value.isOffline)
    }

    @Test fun escriturasSinRedSeBloqueanSinEncolarNiSimular() {
        net = false
        var notified = 0
        val job = Thread { }; job.run()
        try {
            client().newCall(Request.Builder().url(server.url("/movements")).post("{}".toRequestBody()).build()).execute()
            throw AssertionError("debía bloquearse")
        } catch (e: OfflineWriteBlockedException) {
            assertEquals("Necesitas conexión a Internet para realizar esta operación.", e.message); notified++
        }
        assertEquals(1, notified)
        assertEquals(0, server.requestCount)
    }

    @Test fun escrituraConRedSiViaja() {
        server.enqueue(MockResponse().setResponseCode(201).setBody("{}"))
        val r = client().newCall(Request.Builder().url(server.url("/movements")).post("{}".toRequestBody()).build()).execute()
        assertEquals(201, r.code)
    }

    @Test fun recuperarConexionQuitaElAviso() {
        server.enqueue(MockResponse().setBody("x"))
        state.markOffline()
        client().newCall(get("/summary")).execute().close()
        assertFalse(state.status.value.isOffline)
    }

    @Test fun peticionDeCuentaAnteriorNoRepueblaLaCacheTrasLogout() {
        var gen = 0
        server.enqueue(MockResponse().setBody("A").setBodyDelay(0, java.util.concurrent.TimeUnit.MILLISECONDS))
        val c = OkHttpClient.Builder()
            .addInterceptor(OfflineCacheInterceptor({ blobs }, { user }, { net }, state, { clock }, generation = { gen }))
            .addInterceptor(object : okhttp3.Interceptor {
                override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
                    val r = chain.proceed(chain.request()); gen++; user = "u2" // logout/cambio de cuenta durante la petición
                    return r
                }
            }).build()
        c.newCall(get("/movements")).execute().close()
        assertTrue(blobs.map.isEmpty())
    }

    @Test fun escriturasBloqueadasHastaRevalidar() {
        var locked = true
        val c = OkHttpClient.Builder().addInterceptor(OfflineCacheInterceptor({ blobs }, { user }, { true }, state, { clock }, writesLocked = { locked })).build()
        try { c.newCall(Request.Builder().url(server.url("/goals")).post("{}".toRequestBody()).build()).execute(); throw AssertionError() } catch (_: OfflineWriteBlockedException) {}
        assertEquals(0, server.requestCount)
        locked = false; server.enqueue(MockResponse().setResponseCode(201))
        assertEquals(201, c.newCall(Request.Builder().url(server.url("/goals")).post("{}".toRequestBody()).build()).execute().code)
    }

    @Test fun cierreDeSesionBorraSoloLoDeEsaCuenta() {
        blobs.put("u1", "k", byteArrayOf(1)); blobs.put("u2", "k", byteArrayOf(2))
        blobs.clearUser("u1")
        assertNull(blobs.get("u1", "k")); assertNotNull(blobs.get("u2", "k"))
        blobs.purgeExcept("u2"); blobs.put("u3", "k", byteArrayOf(3)); blobs.purgeExcept("u2")
        assertNull(blobs.get("u3", "k"))
    }
}

class OfflinePolicyTest {
    private val day = 24L * 60 * 60 * 1000
    private val rec = VerifiedRecord("u1", "s1", 0)
    @Test fun permiteDentroDelLimite() = assertTrue(OfflineAccessPolicy.allows(rec, "u1", "s1", 6 * day))
    @Test fun expiraPasadosSieteDias() = assertFalse(OfflineAccessPolicy.allows(rec, "u1", "s1", 7 * day + 1))
    @Test fun sinRegistroNoPermite() = assertFalse(OfflineAccessPolicy.allows(null, "u1", "s1", 1))
    @Test fun otraCuentaOSesionNoPermite() {
        assertFalse(OfflineAccessPolicy.allows(rec, "u2", "s1", 1)); assertFalse(OfflineAccessPolicy.allows(rec, "u1", "s2", 1))
        assertFalse(OfflineAccessPolicy.allows(rec, null, "s1", 1))
    }
    @Test fun relojHaciaAtrasNoPermite() = assertFalse(OfflineAccessPolicy.allows(VerifiedRecord("u1", "s1", 100), "u1", "s1", 50))
    @Test fun sinIdDeSesionNoPermite() { assertFalse(OfflineAccessPolicy.allows(VerifiedRecord("u1", null, 0), "u1", null, 1)); assertFalse(OfflineAccessPolicy.allows(rec, "u1", null, 1)) }
    @Test fun limiteMenorQueElRefreshToken() = assertTrue(OfflineAccessPolicy.MAX_OFFLINE_ACCESS_MILLIS < 30 * day)
}

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineGateTest {
    private val d = StandardTestDispatcher()
    @Before fun up() { Dispatchers.setMain(d); VerifiedAccess.isVerified = false }
    @After fun down() { Dispatchers.resetMain() }

    private class F(var status: VerificationStatus, var allowed: Boolean = false) {
        var checks = 0; var verified = 0; var notVerified = 0
    }
    private fun vm(f: F) = EmailAccessViewModel(EmailAccessPorts(
        checkStatus = { f.checks++; f.status }, requestVerification = { TODO() }, confirm = { TODO() },
        currentEmail = { "a@b.c" }, logout = {}, offlineAccessAllowed = { f.allowed },
        onVerified = { f.verified++ }, onNotVerified = { f.notVerified++ }
    ))
    private val off = VerificationStatus.Unknown("x", offline = true)

    @Test fun inicioSinRedConVerificacionPreviaEntraLimitado() = runTest(d) {
        val f = F(off, allowed = true); val v = vm(f); v.check(); advanceUntilIdle()
        assertEquals(AccessPhase.Verified, v.state.value.phase); assertTrue(v.state.value.offlineAccess)
    }
    @Test fun inicioSinRedSinVerificacionPrevia_noEntra() = runTest(d) {
        val f = F(off, allowed = false); val v = vm(f); v.check(); advanceUntilIdle()
        assertEquals(AccessPhase.CheckFailed, v.state.value.phase); assertFalse(v.state.value.offlineAccess)
    }
    @Test fun accesoLocalVencidoNoEntra() = runTest(d) {
        val f = F(off, allowed = false); val v = vm(f); v.check(); advanceUntilIdle()
        assertFalse(VerifiedAccess.isVerified)
    }
    @Test fun cuentaPendienteNoSeSaltaDesconectando() = runTest(d) {
        val f = F(VerificationStatus.Pending, allowed = true); val v = vm(f); v.check(); advanceUntilIdle()
        assertEquals(AccessPhase.Pending, v.state.value.phase); assertEquals(1, f.notVerified); assertEquals(0, f.verified)
    }
    @Test fun alRecuperarRedElServidorConfirmaYSeQuitaElModoLimitado() = runTest(d) {
        val f = F(off, allowed = true); val v = vm(f); v.check(); advanceUntilIdle()
        f.status = VerificationStatus.Verified; v.check(silent = true); advanceUntilIdle()
        assertFalse(v.state.value.offlineAccess); assertEquals(1, f.verified)
    }
    @Test fun alRecuperarRedUnaRevocacionRestringeDeInmediato() = runTest(d) {
        val f = F(off, allowed = true); val v = vm(f); v.check(); advanceUntilIdle()
        f.status = VerificationStatus.Pending; v.check(silent = true); advanceUntilIdle()
        assertEquals(AccessPhase.Pending, v.state.value.phase)
        f.status = VerificationStatus.Unknown("e", sessionExpired = true); v.check(silent = true); advanceUntilIdle()
        assertEquals(AccessPhase.SignedOut, v.state.value.phase)
    }
    @Test fun errorTemporalConAccesoOfflineNoExpulsa() = runTest(d) {
        val f = F(off, allowed = true); val v = vm(f); v.check(); advanceUntilIdle()
        f.status = VerificationStatus.Unknown("503"); v.check(silent = true); advanceUntilIdle()
        assertEquals(AccessPhase.Verified, v.state.value.phase); assertTrue(v.state.value.offlineAccess)
    }
    @Test fun noHaySolicitudesDuplicadasMientrasSeComprueba() = runTest(d) {
        val f = F(VerificationStatus.Verified); val v = vm(f)
        val a = v.check(); val b = v.check(silent = true); advanceUntilIdle()
        assertNotNull(a); assertNull(b); assertEquals(1, f.checks)
    }
}

class SessionRenewalCheckerTest {
    private fun session(a: String, r: String = "r") = Session(a, r, 900, User("u1", "n", "a@b.c", true), "s1")
    private fun fail(retry: Boolean) = AuthResult.Failure(AuthError(if (retry) AuthErrorKind.NETWORK else AuthErrorKind.INVALID_TOKEN, "x", retryable = retry))

    @Test fun tokenVencido401_renuevaYReintentaConElTokenNuevo() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("old")); val seen = mutableListOf<String>()
        val c = ServerEmailStatusChecker(st, { b -> seen.add(b); if (b == "Bearer old") ProfileReply(401, null) else ProfileReply(200, true) },
            { st.save(session("new", "r2")); AuthResult.Success(RefreshOutcome(session("new", "r2"))) })
        assertEquals(VerificationStatus.Verified, c.check())
        assertEquals(listOf("Bearer old", "Bearer new"), seen)
    }
    @Test fun tokenAusente_renuevaSinEnviarBearerVacio() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("")); val seen = mutableListOf<String>()
        val c = ServerEmailStatusChecker(st, { b -> seen.add(b); ProfileReply(200, true) },
            { AuthResult.Success(RefreshOutcome(session("fresh"))) })
        assertEquals(VerificationStatus.Verified, c.check())
        assertEquals(listOf("Bearer fresh"), seen)
        assertTrue(seen.none { it.isBlank() || it == "Bearer " || it == "Bearer null" })
    }
    @Test fun recuperacionTrasMasDe15MinutosSinConexion() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("expired")); var refreshes = 0
        val c = ServerEmailStatusChecker(st, { b -> if (b.endsWith("expired")) ProfileReply(401, null) else ProfileReply(200, true) },
            { refreshes++; AuthResult.Success(RefreshOutcome(session("n$refreshes"))).also { st.save(session("n$refreshes")) } })
        assertEquals(VerificationStatus.Verified, c.check()); assertEquals(1, refreshes)
    }
    @Test fun dosRenovacionesConsecutivasRotanAccessYRefreshToken() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("t0", "rt0")); var valid = "none"; var n = 0
        val bearers = mutableListOf<String>(); val refreshUsed = mutableListOf<String>()
        val c = ServerEmailStatusChecker(st,
            { b -> bearers.add(b); if (b == "Bearer $valid") ProfileReply(200, true) else ProfileReply(401, null) },
            { refreshUsed.add(st.current()!!.refreshToken); n++; valid = "t$n"; st.save(session("t$n", "rt$n")); AuthResult.Success(RefreshOutcome(session("t$n", "rt$n"))) })
        assertEquals(VerificationStatus.Verified, c.check())
        valid = "expired-again"   // vuelve a vencer el access token
        assertEquals(VerificationStatus.Verified, c.check())
        assertEquals(2, n)
        assertEquals(listOf("rt0", "rt1"), refreshUsed)
        assertEquals(listOf("Bearer t0", "Bearer t1", "Bearer t1", "Bearer t2"), bearers)
        assertEquals("rt2", st.current()!!.refreshToken)
    }
    @Test fun errorTemporalDeRenovacionNoCierraSesion() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("old"))
        val c = ServerEmailStatusChecker(st, { ProfileReply(401, null) }, { fail(retry = true) })
        val r = c.check()
        assertTrue(r is VerificationStatus.Unknown && r.offline && !r.sessionExpired)
        assertNotNull(st.current()); assertEquals(0, st.clearCount)
    }
    @Test fun refreshInvalidoDefinitivoVaALogin() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("old"))
        val c = ServerEmailStatusChecker(st, { ProfileReply(401, null) }, { fail(retry = false) })
        val r = c.check()
        assertTrue(r is VerificationStatus.Unknown && r.sessionExpired); assertNull(st.current())
    }
    @Test fun sinConexionYServicioCaidoNoSonCredencialesInvalidas() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("t"))
        val io = ServerEmailStatusChecker(st, { throw IOException("x") }, { error("no") }).check()
        val down = ServerEmailStatusChecker(st, { ProfileReply(503, null) }, { error("no") }).check()
        assertTrue(io is VerificationStatus.Unknown && io.offline && !io.sessionExpired)
        assertTrue(down is VerificationStatus.Unknown && down.offline && !down.sessionExpired)
        assertNotNull(st.current())
    }
    @Test fun solicitudesConcurrentesNoRompenElEstado() = kotlinx.coroutines.runBlocking {
        val st = FakeTokenStorage(session("t"))
        val c = ServerEmailStatusChecker(st, { ProfileReply(200, true) }, { error("no") })
        val rs = kotlinx.coroutines.coroutineScope { (1..8).map { async { c.check() } }.map { it.await() } }
        assertTrue(rs.all { it == VerificationStatus.Verified })
    }
}

class OfflineWiringContractTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").exists() }
    private fun src(p: String) = File(root, "app/src/main/java/mx/nexum/app/$p").readText()

    @Test fun interceptorInstaladoEnClienteAutenticado() = assertTrue(src("auth/data/network/NetworkModule.kt").contains("OfflineCacheInterceptor"))
    @Test fun cierreDeSesionLimpiaLaCacheOffline() = assertTrue(src("financial/ui/MainAppShell.kt").contains("OfflineRuntime.clearPrivateData()"))
    @Test fun fcmSigueProtegidoPorVerificacion() = assertTrue(src("NexumFirebaseMessagingService.kt").contains("VerifiedAccess.isVerified"))
    @Test fun restauracionDeActividadNoSaltaLaVerificacion() = assertTrue(src("auth/ui/AuthFlow.kt").contains("accessState.phase != AccessPhase.Verified) AuthScreen.Gate"))
    @Test fun limiteOfflineSeAplicaAlVolverDeSegundoPlano() = assertTrue(src("auth/ui/AuthFlow.kt").contains("enforceOfflineLimit"))
    @Test fun verificacionDeCorreoNuncaUsaCache() = assertFalse(src("auth/ui/AuthFlow.kt").contains("authenticatedOkHttpClient") || src("auth/ui/AuthFlow.kt").contains("financialRetrofit"))
    @Test fun bearerNuncaSeEnviaVacio() = assertTrue(src("auth/data/network/NetworkModule.kt").contains("!session.accessToken.isBlank()"))
    @Test fun unSoloOrquestadorDeRecuperacion() =
        assertEquals(1, Regex("connectivityRestored\\.collect").findAll(File(root, "app/src/main/java").walkTopDown().filter { it.extension == "kt" }.joinToString("") { it.readText() }).count())
}
