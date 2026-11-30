package mx.nexum.app.auth

import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.LoginOutcome
import mx.nexum.app.auth.data.RefreshOutcome
import mx.nexum.app.auth.data.RegisterOutcome
import mx.nexum.app.auth.data.dto.LoginRequest
import mx.nexum.app.auth.data.dto.RegisterRequest
import mx.nexum.app.auth.data.network.NetworkModule
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class V604HttpLoggingTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    @Test
    fun buildConfigIsEnabled() {
        assertTrue(source("app/build.gradle.kts").contains("buildConfig = true"))
    }

    @Test
    fun loggingIsBasicOnlyInDebugAndNeverHeadersOrBody() {
        val source = source("app/src/main/java/mx/nexum/app/auth/data/network/NetworkModule.kt")
        assertTrue(source.contains("import mx.nexum.app.BuildConfig"))
        assertTrue(source.contains("if (BuildConfig.DEBUG)"))
        assertTrue(
            Regex("if \\(BuildConfig\\.DEBUG\\) \\{\\s*addInterceptor\\(HttpLoggingInterceptor")
                .containsMatchIn(source)
        )
        assertTrue(source.contains("HttpLoggingInterceptor.Level.BASIC"))
        assertFalse(source.contains("HttpLoggingInterceptor.Level.BODY"))
        assertFalse(source.contains("HttpLoggingInterceptor.Level.HEADERS"))
        assertTrue(source.contains("java.util.concurrent.TimeUnit"))
    }

    @Test
    fun bothHttpClientsUseTheSameSecureBuilder() {
        val source = source("app/src/main/java/mx/nexum/app/auth/data/network/NetworkModule.kt")
        assertTrue(Regex("newSecureClientBuilder\\(\\)").findAll(source).count() >= 3)
        assertFalse(source.contains("sslSocketFactory"))
        assertFalse(source.contains("hostnameVerifier"))
        assertFalse(source.contains("CertificatePinner"))
        assertTrue(source.contains("connectTimeout("))
        assertTrue(source.contains("readTimeout("))
        assertTrue(source.contains("writeTimeout("))
        assertTrue(source.contains("callTimeout("))
    }

    @Test
    fun debugClientsExposeBasicLoggingInterceptor() {
        val authLogging = NetworkModule.authOkHttpClient.interceptors
            .filterIsInstance<HttpLoggingInterceptor>()
        assertEquals(1, authLogging.size)
        assertEquals(HttpLoggingInterceptor.Level.BASIC, authLogging.single().level)

        val authenticated = NetworkModule.createAuthenticatedOkHttpClient(
            InMemoryTokenStorage(),
            StubAuthRepository()
        )
        val authenticatedLogging = authenticated.interceptors
            .filterIsInstance<HttpLoggingInterceptor>()
        assertEquals(1, authenticatedLogging.size)
        assertEquals(HttpLoggingInterceptor.Level.BASIC, authenticatedLogging.single().level)
    }

    private fun source(relativePath: String): String = File(projectRoot, relativePath).readText()

    private class StubAuthRepository : AuthRepository {
        override suspend fun register(request: RegisterRequest): AuthResult<RegisterOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "stub"))

        override suspend fun login(request: LoginRequest): AuthResult<LoginOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "stub"))

        override suspend fun refreshSession(): AuthResult<RefreshOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "stub"))
    }
}
