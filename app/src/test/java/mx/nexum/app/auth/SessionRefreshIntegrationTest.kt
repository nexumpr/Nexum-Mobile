package mx.nexum.app.auth

import mx.nexum.app.auth.data.AuthRepositoryImpl
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.RetrofitAuthRepositoryApi
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.auth.data.network.AuthApiService
import mx.nexum.app.auth.data.network.NetworkModule
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Integración E003: el cliente productivo (NetworkModule.createAuthenticatedOkHttpClient) + repositorio real
 * contra MockWebServer. No prueba el TokenAuthenticator de forma aislada.
 */
class SessionRefreshIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var storage: InMemoryTokenStorage
    private val refreshCalls = AtomicInteger(0)
    private val protectedCalls = AtomicInteger(0)
    private val refreshStatus = AtomicInteger(200)
    private val seenIdempotencyKeys = java.util.Collections.synchronizedList(mutableListOf<String?>())

    private fun session(access: String = "expired_access", refresh: String = "refresh_1") = Session(
        accessToken = access,
        refreshToken = refresh,
        expiresIn = 900L,
        user = User("u1", "Alex", "alex@nexum.test", true),
        sessionId = "s1"
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path.orEmpty()
                return if (path.endsWith("auth/refresh")) {
                    refreshCalls.incrementAndGet()
                    val status = refreshStatus.get()
                    if (status == 200) {
                        MockResponse().setResponseCode(200).setBodyDelay(300, TimeUnit.MILLISECONDS).setBody(
                            """{"accessToken":"fresh_access","refreshToken":"refresh_2","tokenType":"Bearer","expiresIn":900,"sessionId":"s1"}"""
                        )
                    } else {
                        MockResponse().setResponseCode(status).setBody("""{"code":"ERR","message":"x"}""")
                    }
                } else {
                    protectedCalls.incrementAndGet()
                    seenIdempotencyKeys.add(request.getHeader("Idempotency-Key"))
                    if (request.getHeader("Authorization") == "Bearer fresh_access") {
                        MockResponse().setResponseCode(200).setBody("{}")
                    } else {
                        MockResponse().setResponseCode(401).setBody("""{"code":"UNAUTHORIZED"}""")
                    }
                }
            }
        }
        server.start()
        storage = InMemoryTokenStorage()
        storage.save(session())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun newRepository(): AuthRepositoryImpl {
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/api/v1/"))
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return AuthRepositoryImpl(
            api = RetrofitAuthRepositoryApi(retrofit.create(AuthApiService::class.java)),
            tokenStorage = storage
        )
    }

    private fun productionClient(repository: AuthRepositoryImpl): OkHttpClient =
        NetworkModule.createAuthenticatedOkHttpClient(storage, repository)

    private fun get(client: OkHttpClient) =
        client.newCall(Request.Builder().url(server.url("/api/v1/reminders")).build()).execute()

    @Test
    fun peticionesConcurrentesCon401ProvocanUnaSolaRenovacionYTodasTerminan() {
        val client = productionClient(newRepository())
        val pool = Executors.newFixedThreadPool(6)
        val results = pool.invokeAll(List(6) { Callable { get(client).use { it.code } } })
        pool.shutdown()

        assertTrue(results.all { it.get() == 200 })
        assertEquals("Debe haber exactamente una llamada E003", 1, refreshCalls.get())
        assertEquals("fresh_access", storage.current()?.accessToken)
        assertEquals("refresh_2", storage.current()?.refreshToken)
    }

    @Test
    fun variasInstanciasDeRepositorioComparteUnSoloVueloDeRefresh() {
        val clientA = productionClient(newRepository())
        val clientB = productionClient(newRepository())
        val pool = Executors.newFixedThreadPool(2)
        val results = pool.invokeAll(listOf(
            Callable { get(clientA).use { it.code } },
            Callable { get(clientB).use { it.code } }
        ))
        pool.shutdown()

        assertTrue(results.all { it.get() == 200 })
        assertEquals(1, refreshCalls.get())
    }

    @Test
    fun refreshRechazadoLimpiaSesionYNoEntraEnBucle() {
        refreshStatus.set(401)
        val client = productionClient(newRepository())

        get(client).use { assertEquals(401, it.code) }

        assertEquals("Máximo un intento de renovación", 1, refreshCalls.get())
        assertEquals("Una petición original + un único reintento elegible como máximo", true, protectedCalls.get() <= 2)
        assertNull(storage.current())
    }

    @Test
    fun errorTemporalDeRefreshNoCierraLaSesion() {
        refreshStatus.set(503)
        val client = productionClient(newRepository())

        get(client).use { assertEquals(401, it.code) }

        assertNotNull("Un 5xx temporal no debe borrar la sesión", storage.current())
        assertEquals("refresh_1", storage.current()?.refreshToken)
    }

    @Test
    fun elReintentoConservaLaClaveDeIdempotencia() {
        val client = productionClient(newRepository())
        val request = Request.Builder()
            .url(server.url("/api/v1/transactions"))
            .header("Idempotency-Key", "idem-123")
            .post("{}".toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { assertEquals(200, it.code) }

        assertEquals(2, seenIdempotencyKeys.size)
        assertTrue(seenIdempotencyKeys.all { it == "idem-123" })
    }

    @Test
    fun unaRespuestaDeRefreshDeSesionAnteriorNoSobrescribeUnaSesionNueva() {
        val repository = newRepository()
        val client = productionClient(repository)
        // Mientras el refresh está en vuelo (retardo de 300 ms) otra sesión inicia sesión.
        val pool = Executors.newSingleThreadExecutor()
        val inFlight = pool.submit(Callable { get(client).use { it.code } })
        Thread.sleep(120)
        storage.save(session(access = "other_access", refresh = "other_refresh"))
        inFlight.get(5, TimeUnit.SECONDS)
        pool.shutdown()

        assertEquals("other_refresh", storage.current()?.refreshToken)
    }
}
