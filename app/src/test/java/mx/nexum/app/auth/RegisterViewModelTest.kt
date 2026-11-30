package mx.nexum.app.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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
import mx.nexum.app.auth.ui.AuthEffect
import mx.nexum.app.auth.ui.ExpenseDraft
import mx.nexum.app.auth.ui.RegisterIntent
import mx.nexum.app.auth.ui.RegisterViewModel
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

private const val AUTO_LOGIN_FAILURE_MESSAGE =
    "Registro completado, pero no se pudo iniciar sesión. Intenta entrar con tu correo y contraseña."

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private class FakeAuthApiService : AuthApiService {
        var registerCalls = 0
        var sentIdempotencyKey: String? = null
        var sentRequest: RegisterRequestDto? = null
        var responseToReturn: Response<RegisterResponseDto> = Response.success(201, RegisterResponseDto(userId = "user-123"))
        var exceptionToThrow: Throwable? = null

        override suspend fun register(
            idempotencyKey: String,
            request: RegisterRequestDto
        ): Response<RegisterResponseDto> {
            registerCalls++
            sentIdempotencyKey = idempotencyKey
            sentRequest = request
            exceptionToThrow?.let { throw it }
            return responseToReturn
        }

        override suspend fun login(request: LoginRequestDto): Response<LoginResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun refresh(request: RefreshRequestDto): Response<RefreshResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun logout(authorization: String): Response<Unit> {
            return Response.success(Unit)
        }

        override suspend fun forgotPassword(request: ForgotPasswordRequestDto): Response<ForgotPasswordResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun resetPassword(request: ResetPasswordRequestDto): Response<ResetPasswordResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun changePassword(
            authorization: String,
            request: ChangePasswordRequestDto
        ): Response<ChangePasswordResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun getSessions(
            authorization: String,
            limit: Int?,
            cursor: String?
        ): Response<SessionsPageResponseDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun revokeSession(
            authorization: String,
            sessionId: String
        ): Response<Unit> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun requestEmailVerification(authorization: String): Response<EmailVerificationResponse> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun confirmEmailVerification(
            request: ConfirmEmailVerificationRequest
        ): Response<ConfirmEmailVerificationResponse> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }

        override suspend fun getCurrentPrivacyNotice(
            locale: String?
        ): Response<PrivacyNoticeDto> {
            throw NotImplementedError("Not needed in RegisterViewModelTest")
        }
    }

    private class FakeAutoLoginRepository : AuthRepository {
        val tokenStorage = InMemoryTokenStorage()
        var loginCalls = 0
        var lastLoginRequest: LoginRequest? = null
        var loginFailure = false

        override suspend fun register(request: RegisterRequest): AuthResult<RegisterOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "no usado"))

        override suspend fun login(request: LoginRequest): AuthResult<LoginOutcome> {
            loginCalls++
            lastLoginRequest = request
            if (loginFailure) {
                return AuthResult.Failure(
                    AuthError(AuthErrorKind.NETWORK, "fallo simulado", retryable = true)
                )
            }
            val session = Session(
                accessToken = "post-register-access",
                refreshToken = "post-register-refresh",
                expiresIn = 3600,
                user = User("user-123", "Usuario Prueba", request.email)
            )
            tokenStorage.save(session)
            return AuthResult.Success(LoginOutcome(session))
        }

        override suspend fun refreshSession(): AuthResult<RefreshOutcome> =
            AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "no usado"))
    }

    private lateinit var fakeApi: FakeAuthApiService
    private lateinit var autoLoginRepository: FakeAutoLoginRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fakeApi = FakeAuthApiService()
        autoLoginRepository = FakeAutoLoginRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        api: AuthApiService = fakeApi,
        repository: AuthRepository = autoLoginRepository,
        locale: String = "es-MX",
        timeZone: String = "America/Mexico_City"
    ) = RegisterViewModel(
        repository = repository,
        apiService = api,
        localeProvider = { locale },
        timeZoneProvider = { timeZone },
        privacyNoticeVersionProvider = { "2026-12-v3" }
    )

    private fun RegisterViewModel.fillValidForm(
        password: String = "ExamplePassphrase#2026",
        confirmPassword: String = "ExamplePassphrase#2026",
        withExpenses: Boolean = false
    ) {
        onIntent(RegisterIntent.NameChanged("Usuario Prueba"))
        onIntent(RegisterIntent.EmailChanged("prueba.movil001@example.com"))
        onIntent(RegisterIntent.PasswordChanged(password))
        onIntent(RegisterIntent.ConfirmPasswordChanged(confirmPassword))
        onIntent(RegisterIntent.IncomeAmountChanged("15000.00"))
        if (withExpenses) {
            onIntent(RegisterIntent.AddExpense)
            onIntent(
                RegisterIntent.ExpenseChanged(
                    0,
                    ExpenseDraft(
                        concept = "Internet",
                        amount = "650.00",
                        category = "Servicios",
                        type = "fixed"
                    )
                )
            )
        }
        onIntent(RegisterIntent.TermsAccepted(true))
    }

    @Test
    fun registroExitoso201EmiteNavegacionYFormateaDatos() = runTest {
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm(withExpenses = true)
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(1, fakeApi.registerCalls)
        assertNotNull(fakeApi.sentIdempotencyKey)
        val request = fakeApi.sentRequest!!
        assertEquals("Usuario Prueba", request.name)
        assertEquals("prueba.movil001@example.com", request.email)
        assertEquals("ExamplePassphrase#2026", request.password)
        assertEquals("15000.00", request.income.amount)
        assertEquals("monthly", request.income.frequency)
        assertEquals(1, request.recurringExpenses.size)
        assertEquals("Internet", request.recurringExpenses[0].concept)
        assertEquals("650.00", request.recurringExpenses[0].amount)
        assertEquals("Servicios", request.recurringExpenses[0].category)
        assertEquals("fixed", request.recurringExpenses[0].type)
        assertEquals(true, request.privacy.accepted)
        assertEquals("2026-12-v3", request.privacy.noticeVersion)
        assertEquals("es-MX", request.client.locale)
        assertEquals("America/Mexico_City", request.client.timeZone)

        assertTrue(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.formError)
        assertEquals(listOf(AuthEffect.NavigateToApp), effects)
    }

    @Test
    fun registroExitoso200TambienNavega() = runTest {
        fakeApi.responseToReturn = Response.success(200, RegisterResponseDto(userId = "user-200"))
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.formError)
        assertEquals(listOf(AuthEffect.NavigateToApp), effects)
    }

    @Test
    fun registroExitosoDejaAccessTokenEnMemoriaAntesDeNavegar() = runTest {
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(1, autoLoginRepository.loginCalls)
        assertEquals("prueba.movil001@example.com", autoLoginRepository.lastLoginRequest?.email)
        assertEquals("post-register-access", autoLoginRepository.tokenStorage.current()?.accessToken)
        assertEquals("post-register-refresh", autoLoginRepository.tokenStorage.current()?.refreshToken)
        assertEquals(listOf(AuthEffect.NavigateToApp), effects)
    }

    @Test
    fun falloAutoLoginTrasRegistroMuestraSnackbarSeguroYNavegaALogin() = runTest {
        autoLoginRepository.loginFailure = true
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(1, autoLoginRepository.loginCalls)
        assertNull(autoLoginRepository.tokenStorage.current())
        assertTrue(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(
            listOf(
                AuthEffect.ShowSnackbar(AUTO_LOGIN_FAILURE_MESSAGE, retry = false),
                AuthEffect.NavigateToLogin
            ),
            effects
        )
    }

    @Test
    fun gastoAgregadoUsaCategoriaViviendaPorDefecto() = runTest {
        val viewModel = createViewModel()
        viewModel.onIntent(RegisterIntent.AddExpense)

        assertEquals("Vivienda", viewModel.state.value.expenses.single().category)
        assertEquals("Vivienda", viewModel.state.value.expenses.single().categoryId)
    }

    @Test
    fun categoriaInvalidaHogarBloqueaEnvio() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm(withExpenses = true)
        viewModel.onIntent(
            RegisterIntent.ExpenseChanged(
                0,
                ExpenseDraft(
                    concept = "Internet",
                    amount = "650.00",
                    category = "Hogar",
                    type = "fixed"
                )
            )
        )
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(0, fakeApi.registerCalls)
        assertEquals(
            "Selecciona una categoría válida para todos los gastos",
            viewModel.state.value.expensesError
        )
    }

    @Test
    fun gastosRecurrentesVaciosEnviaArregloVacio() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm(withExpenses = false)
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(1, fakeApi.registerCalls)
        val request = fakeApi.sentRequest!!
        assertTrue(request.recurringExpenses.isEmpty())
    }

    @Test
    fun idempotencyKeySeReutilizaEnReintentoTrasFallo() = runTest {
        fakeApi.responseToReturn = Response.error(400, "".toResponseBody())
        val viewModel = createViewModel()
        viewModel.fillValidForm()

        // Primer intento (falla con 400)
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()
        assertEquals(1, fakeApi.registerCalls)
        val firstKey = fakeApi.sentIdempotencyKey
        assertNotNull(firstKey)

        // Reintento sin modificar campos
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()
        assertEquals(2, fakeApi.registerCalls)
        val secondKey = fakeApi.sentIdempotencyKey

        assertEquals("El UUID de idempotencia debe ser idéntico en un reintento", firstKey, secondKey)
    }

    @Test
    fun idempotencyKeySeRegeneraSiElUsuarioModificaFormulario() = runTest {
        fakeApi.responseToReturn = Response.error(400, "".toResponseBody())
        val viewModel = createViewModel()
        viewModel.fillValidForm()

        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()
        val firstKey = fakeApi.sentIdempotencyKey

        // Modifica un campo
        viewModel.onIntent(RegisterIntent.EmailChanged("otro.correo@example.com"))

        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()
        val secondKey = fakeApi.sentIdempotencyKey

        assertTrue("El UUID debe cambiar si se edita el formulario", firstKey != secondKey)
    }

    @Test
    fun error400SinDetalleUsaMensajeGenerico() = runTest {
        fakeApi.responseToReturn = Response.error(400, "".toResponseBody())
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals("Datos o JSON inválidos. Revisa el formulario.", viewModel.state.value.formError)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(effects.any { it is AuthEffect.ShowSnackbar && it.message.contains("inválidos") && !it.retry })
    }

    @Test
    fun error400ConDetalleMuestraCampoSaneado() = runTest {
        val errorJson = """{"error":{"code":"INVALID_FORMAT","message":"Revisa el correo","details":[{"field":"email","reason":"formato inválido"}],"traceId":"tr_secreto_12345678901234567890"}}"""
        fakeApi.responseToReturn = Response.error(
            400,
            errorJson.toResponseBody("application/json".toMediaTypeOrNull())
        )
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        val expected = "correo: formato inválido · Revisa el correo"
        assertEquals(expected, viewModel.state.value.formError)
        assertFalse(viewModel.state.value.formError!!.contains("tr_secreto"))
        val snackbar = effects.filterIsInstance<AuthEffect.ShowSnackbar>().single()
        assertEquals(expected, snackbar.message)
        assertFalse(snackbar.retry)
    }

    @Test
    fun error422ConErrorsTopLevelMuestraCampoSaneado() = runTest {
        val errorJson = """{"message":"Revisa los datos","errors":[{"field":"recurringExpenses[0].category","reason":"categoría requerida"}]}"""
        fakeApi.responseToReturn = Response.error(
            422,
            errorJson.toResponseBody("application/json".toMediaTypeOrNull())
        )
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        val expected = "categoría del gasto: categoría requerida · Revisa los datos"
        assertEquals(expected, viewModel.state.value.formError)
        val snackbar = effects.filterIsInstance<AuthEffect.ShowSnackbar>().single()
        assertEquals(expected, snackbar.message)
        assertFalse(snackbar.retry)
    }

    @Test
    fun error409CorreoDuplicadoMuestraMensajeEspecifico() = runTest {
        fakeApi.responseToReturn = Response.error(409, "".toResponseBody())
        val viewModel = createViewModel()
        val effects = mutableListOf<AuthEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals("El correo ya está registrado", viewModel.state.value.emailError)
        assertEquals("El correo ya está registrado", viewModel.state.value.formError)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(effects.any { it is AuthEffect.ShowSnackbar && it.message.contains("ya está registrado") })
    }

    @Test
    fun error422IncumplimientoReglasMuestraMensaje() = runTest {
        fakeApi.responseToReturn = Response.error(422, "".toResponseBody())
        val viewModel = createViewModel()
        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals("Incumplimiento de una regla del registro. Por favor revisa los datos.", viewModel.state.value.formError)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun error429DemasiadasSolicitudesLeeHeaderRetryAfter() = runTest {
        fakeApi.responseToReturn = Response.error<RegisterResponseDto>(
            "".toResponseBody(),
            okhttp3.Response.Builder()
                .code(429)
                .message("Too Many Requests")
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .request(okhttp3.Request.Builder().url("https://d2lpmqy5w6x9es.cloudfront.net/api/v1/auth/register").build())
                .headers(Headers.headersOf("Retry-After", "30"))
                .build()
        )

        val viewModel = createViewModel()
        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals("30", viewModel.state.value.retryAfterSeconds)
        assertTrue(viewModel.state.value.formError?.contains("30 segundos") == true)
    }

    @Test
    fun validacionLocalPasswordMenorA12CaracteresBloqueaEnvio() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm(password = "Pass#123", confirmPassword = "Pass#123")
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(0, fakeApi.registerCalls)
        assertEquals("La contraseña debe tener entre 12 y 128 caracteres", viewModel.state.value.passwordError)
    }

    @Test
    fun validacionLocalConfirmacionNoCoincidenteBloqueaEnvio() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm(password = "ExamplePassphrase#2026", confirmPassword = "DifferentPassphrase#2026")
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(0, fakeApi.registerCalls)
        assertEquals("Las contraseñas no coinciden", viewModel.state.value.confirmPasswordError)
    }

    @Test
    fun validacionLocalAvisoPrivacidadSinAceptarBloqueaEnvio() = runTest {
        val viewModel = createViewModel()
        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.TermsAccepted(false))
        viewModel.onIntent(RegisterIntent.Submit)
        advanceUntilIdle()

        assertEquals(0, fakeApi.registerCalls)
        assertEquals("Debes aceptar el aviso de privacidad", viewModel.state.value.termsError)
    }
}
