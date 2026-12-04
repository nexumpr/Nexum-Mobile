package mx.nexum.app.auth.data.network

import mx.nexum.app.BuildConfig
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.TokenStorage
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val BASE_URL = "https://d2lpmqy5w6x9es.cloudfront.net/api/v1/"
    private const val CONNECT_TIMEOUT_SECONDS = 10L
    private const val READ_TIMEOUT_SECONDS = 15L
    private const val WRITE_TIMEOUT_SECONDS = 15L
    private const val CALL_TIMEOUT_SECONDS = 30L

    private fun newSecureClientBuilder(): OkHttpClient.Builder = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
            }
        }

    /**
     * Cliente OkHttp aislado exclusivamente para endpoints públicos de autenticación
     * (registro, login, refresh). No contiene Authorization interceptor ni TokenAuthenticator
     * para evitar recursión infinita.
     */
    val authOkHttpClient: OkHttpClient = newSecureClientBuilder()
        .build()

    // Compatibilidad regresiva con referencias existentes
    val okHttpClient: OkHttpClient = authOkHttpClient

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(authOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)

    /**
     * Construye un cliente OkHttp autenticado para endpoints protegidos,
     * inyectando el token Bearer vigente y delegando la renovación a [TokenAuthenticator].
     */
    fun createAuthenticatedOkHttpClient(
        tokenStorage: TokenStorage,
        authRepository: AuthRepository
    ): OkHttpClient = createAuthenticatedOkHttpClient(tokenStorage) { authRepository }

    /**
     * Repositorio de sesión único del proceso: todas las renovaciones (E003) pasan por su mutex,
     * de modo que nunca se consume el mismo refresh token dos veces.
     */
    @Volatile
    var sessionRepository: AuthRepository? = null

    /**
     * Respaldo para cuando el proceso arranca sin UI (p. ej. FirebaseMessagingService antes que AuthFlow).
     * La coordinación de refresh es compartida por proceso, así que cualquier instancia es equivalente.
     */
    private val fallbackSessionRepository: AuthRepository by lazy {
        mx.nexum.app.auth.data.AuthRepositoryImpl(
            api = mx.nexum.app.auth.data.RetrofitAuthRepositoryApi(),
            tokenStorage = mx.nexum.app.auth.data.SharedTokenStorage.instance
        )
    }

    /** Cliente de los endpoints protegidos: Bearer vigente + renovación reactiva ante 401. */
    val authenticatedOkHttpClient: OkHttpClient by lazy {
        createAuthenticatedOkHttpClient(mx.nexum.app.auth.data.SharedTokenStorage.instance) { sessionRepository ?: fallbackSessionRepository }
    }

    val financialRetrofit: Retrofit by lazy { retrofit.newBuilder().client(authenticatedOkHttpClient).build() }

    fun createAuthenticatedOkHttpClient(
        tokenStorage: TokenStorage,
        repositoryProvider: () -> AuthRepository?
    ): OkHttpClient = newSecureClientBuilder()
        .addInterceptor { chain ->
            val original = chain.request()
            val session = tokenStorage.current()
            val request = if (session != null && !session.accessToken.isBlank()) {
                original.newBuilder()
                    .header("Authorization", "Bearer ${session.accessToken}")
                    .build()
            } else {
                original
            }
            chain.proceed(request)
        }
        .addInterceptor(
            mx.nexum.app.core.offline.OfflineCacheInterceptor(
                store = { mx.nexum.app.core.offline.OfflineRuntime.blobs },
                userId = { tokenStorage.current()?.user?.id },
                networkAvailable = { mx.nexum.app.core.offline.OfflineRuntime.isNetworkAvailable() },
                state = mx.nexum.app.core.offline.OfflineRuntime.state,
                writesLocked = { mx.nexum.app.core.offline.OfflineRuntime.writesLocked },
                generation = { mx.nexum.app.core.offline.OfflineRuntime.generation }
            )
        )
        .authenticator(TokenAuthenticator(tokenStorage, repositoryProvider))
        .build()
}
