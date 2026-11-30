package mx.nexum.app.auth

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.LoginOutcome
import mx.nexum.app.auth.data.dto.LoginRequest
import mx.nexum.app.auth.data.RefreshOutcome
import mx.nexum.app.auth.data.RegisterOutcome
import mx.nexum.app.auth.data.dto.RegisterRequest
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.auth.data.dto.ChangePasswordRequestDto
import mx.nexum.app.auth.data.dto.ChangePasswordResponseDto
import mx.nexum.app.auth.data.dto.ConfirmEmailVerificationRequest
import mx.nexum.app.auth.data.dto.ConfirmEmailVerificationResponse
import mx.nexum.app.auth.data.dto.EmailVerificationResponse
import mx.nexum.app.auth.data.dto.ForgotPasswordRequestDto
import mx.nexum.app.auth.data.dto.ForgotPasswordResponseDto
import mx.nexum.app.auth.data.dto.LoginRequestDto
import mx.nexum.app.auth.data.dto.LoginResponseDto
import mx.nexum.app.auth.data.dto.RefreshRequestDto
import mx.nexum.app.auth.data.dto.RefreshResponseDto
import mx.nexum.app.auth.data.dto.RegisterRequestDto
import mx.nexum.app.auth.data.dto.RegisterResponseDto
import mx.nexum.app.auth.data.dto.ResetPasswordRequestDto
import mx.nexum.app.auth.data.dto.ResetPasswordResponseDto
import mx.nexum.app.auth.data.dto.SessionsPageResponseDto
import mx.nexum.app.auth.data.network.AuthApiService
import mx.nexum.app.auth.ui.ExpenseDraft
import mx.nexum.app.auth.ui.RegisterIntent
import mx.nexum.app.auth.ui.RegisterViewModel
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PrivacyVersionV3ForwardCompatibilityTest {

    private class FakeAuthApiService : AuthApiService {
        var sentRequest: RegisterRequestDto? = null

        override suspend fun register(
            idempotencyKey: String,
            request: RegisterRequestDto
        ): Response<RegisterResponseDto> {
            sentRequest = request
            return Response.success(201, RegisterResponseDto(userId = "user-v3"))
        }

        override suspend fun login(request: LoginRequestDto): Response<LoginResponseDto> = throw NotImplementedError()
        override suspend fun refresh(request: RefreshRequestDto): Response<RefreshResponseDto> = throw NotImplementedError()
        override suspend fun logout(authorization: String): Response<Unit> = Response.success(Unit)
        override suspend fun forgotPassword(request: ForgotPasswordRequestDto): Response<ForgotPasswordResponseDto> = throw NotImplementedError()
        override suspend fun resetPassword(request: ResetPasswordRequestDto): Response<ResetPasswordResponseDto> = throw NotImplementedError()
        override suspend fun changePassword(
            authorization: String,
            request: ChangePasswordRequestDto
        ): Response<ChangePasswordResponseDto> = throw NotImplementedError()
        override suspend fun getSessions(
            authorization: String,
            limit: Int?,
            cursor: String?
        ): Response<SessionsPageResponseDto> = throw NotImplementedError()
        override suspend fun revokeSession(authorization: String, sessionId: String): Response<Unit> = throw NotImplementedError()
        override suspend fun requestEmailVerification(authorization: String): Response<EmailVerificationResponse> = throw NotImplementedError()
        override suspend fun confirmEmailVerification(
            request: ConfirmEmailVerificationRequest
        ): Response<ConfirmEmailVerificationResponse> = throw NotImplementedError()
        override suspend fun getCurrentPrivacyNotice(locale: String?): Response<PrivacyNoticeDto> = throw NotImplementedError()
    }

    private class FakeAutoLoginRepository : AuthRepository {
        val tokenStorage = InMemoryTokenStorage()

        override suspend fun register(request: RegisterRequest): AuthResult<RegisterOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "no usado"))

        override suspend fun login(request: LoginRequest): AuthResult<LoginOutcome> {
            val session = Session(
                accessToken = "post-register-v3-access",
                refreshToken = "post-register-v3-refresh",
                expiresIn = 3600,
                user = User("user-v3", "Usuario V3", request.email)
            )
            tokenStorage.save(session)
            return AuthResult.Success(LoginOutcome(session))
        }

        override suspend fun refreshSession(): AuthResult<RefreshOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "no usado"))
    }

    private val e015V3Json = """
        {
          "version": "2026-12-v3",
          "title": "Aviso de Privacidad Integral de Nexum",
          "body": "Texto sintético de prueba.",
          "publishedAt": "2026-12-01T00:00:00Z"
        }
    """.trimIndent()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun e015V3SeDeserializaDinamicamente() {
        val notice = Gson().fromJson(e015V3Json, PrivacyNoticeDto::class.java)
        assertEquals("2026-12-v3", notice.version)
        assertEquals("2026-12-01T00:00:00Z", notice.publishedAt)
    }

    @Test
    fun registroPropagaVersionV3SinHardcode() = runTest {
        val api = FakeAuthApiService()
        val noticeVersion = Gson().fromJson(e015V3Json, PrivacyNoticeDto::class.java).version
        val viewModel = RegisterViewModel(
            repository = FakeAutoLoginRepository(),
            apiService = api,
            localeProvider = { "es-MX" },
            timeZoneProvider = { "America/Mexico_City" },
            privacyNoticeVersionProvider = { noticeVersion }
        )

        viewModel.onIntent(RegisterIntent.NameChanged("Usuario V3"))
        viewModel.onIntent(RegisterIntent.EmailChanged("usuario.v3@example.com"))
        viewModel.onIntent(RegisterIntent.PasswordChanged("ExamplePassphrase#2026"))
        viewModel.onIntent(RegisterIntent.ConfirmPasswordChanged("ExamplePassphrase#2026"))
        viewModel.onIntent(RegisterIntent.IncomeAmountChanged("15000.00"))
        viewModel.onIntent(RegisterIntent.TermsAccepted(true))
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertNotNull(api.sentRequest)
        assertEquals("2026-12-v3", api.sentRequest!!.privacy.noticeVersion)
        assertTrue(viewModel.state.value.isSuccess)
    }

    @Test
    fun authApiServiceExponeE015ComoEndpointPublico() {
        val method = AuthApiService::class.java.declaredMethods.first {
            it.name == "getCurrentPrivacyNotice"
        }
        val get = method.getAnnotation(GET::class.java)
        val headers = method.getAnnotation(Headers::class.java)
        val query = method.parameters[0].getAnnotation(Query::class.java)

        assertNotNull(get)
        assertEquals("privacy/notices/current", get!!.value)
        assertNotNull(headers)
        assertTrue(headers!!.value.any { it.equals("Accept: application/json", ignoreCase = true) })
        assertFalse(headers.value.any { it.contains("Authorization", ignoreCase = true) })
        assertNotNull(query)
        assertEquals("locale", query!!.value)
    }

    @Test
    fun produccionNoHardcodeaVersionesDeAviso() {
        val root = run {
            var current: File? = File(System.getProperty("user.dir") ?: ".")
            while (current != null && !File(current, "settings.gradle.kts").exists()) {
                current = current.parentFile
            }
            current ?: File(".")
        }
        val sources = File(root, "app/src/main").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .joinToString("\n") { it.readText() }
        val versionLiteral = Regex(""""20\d{2}-\d{2}-v\d+"""")
        val legacyLiteral = Regex("""noticeVersion\s*=\s*"2026-11"""")

        assertFalse(versionLiteral.containsMatchIn(sources))
        assertFalse(legacyLiteral.containsMatchIn(sources))
    }
}
