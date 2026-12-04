package mx.nexum.app.auth.ui

import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.dto.LoginRequest
import mx.nexum.app.auth.data.dto.ClientDto
import mx.nexum.app.auth.data.dto.IncomeDto
import mx.nexum.app.auth.data.dto.PrivacyDto
import mx.nexum.app.auth.data.dto.RecurringExpenseDto
import mx.nexum.app.auth.data.dto.RegisterRequestDto
import mx.nexum.app.auth.data.network.AuthApiService
import mx.nexum.app.auth.data.network.ClientInfoProvider
import mx.nexum.app.auth.data.network.NetworkModule
import mx.nexum.app.auth.domain.AuthValidator
import mx.nexum.app.core.network.formatUserFacingApiError
import java.util.UUID

private val VALID_EXPENSE_CATEGORIES = setOf(
    "Vivienda",
    "Servicios",
    "Transporte",
    "Comida",
    "Otros"
)

class RegisterViewModel(
    private val repository: AuthRepository,
    private val apiService: AuthApiService = NetworkModule.authApiService,
    private val localeProvider: () -> String = { ClientInfoProvider.getLocale() },
    private val timeZoneProvider: () -> String = { ClientInfoProvider.getTimeZone() },
    private val idempotencyKeyGenerator: () -> String = { UUID.randomUUID().toString() },
    private val privacyNoticeVersionProvider: suspend () -> String = {
        val response = apiService.getCurrentPrivacyNotice()
        val version = response.body()?.version
        if (!response.isSuccessful || version.isNullOrBlank()) {
            error("No fue posible cargar la versión vigente del aviso de privacidad.")
        }
        version
    },
    /** Catálogo público de frecuencias (E023); null en pruebas que no lo requieren. */
    private val frequenciesProvider: (suspend () -> List<mx.nexum.app.financial.data.dto.FrequencyDto>)? = null,
    /** Contenido real del aviso vigente (E015): versión, título y cuerpo. Solo se consulta cuando el usuario lo abre. */
    private val privacyNoticeContentProvider: suspend () -> Triple<String, String, String> = {
        val response = apiService.getCurrentPrivacyNotice()
        val body = response.body()
        if (!response.isSuccessful || body == null || body.version.isBlank()) {
            error("No fue posible cargar el aviso de privacidad vigente.")
        }
        Triple(
            body.version,
            body.title?.takeIf { it.isNotBlank() } ?: "Aviso de privacidad",
            (body.body?.takeIf { it.isNotBlank() } ?: body.text).orEmpty()
        )
    }
) : ViewModel() {

    private val errorBodyGson = Gson()
    private val mutableState = MutableStateFlow(RegisterUiState())

    init {
        loadPrivacyNoticeVersion()
        loadFrequencies()
    }

    private fun loadFrequencies() {
        val provider = frequenciesProvider ?: return
        viewModelScope.launch {
            runCatching { provider() }.onSuccess { list -> mutableState.update { it.copy(frequencies = list) } }
        }
    }
    val state: StateFlow<RegisterUiState> = mutableState.asStateFlow()

    private val mutableEffects = MutableSharedFlow<AuthEffect>(
        replay = 0,
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effects: SharedFlow<AuthEffect> = mutableEffects.asSharedFlow()

    private var currentIdempotencyKey: String? = null

    val lastIdempotencyKey: String?
        get() = currentIdempotencyKey

    private fun loadPrivacyNoticeVersion() {
        viewModelScope.launch {
            val version = runCatching { privacyNoticeVersionProvider() }
            if (version.isFailure) {
                mutableState.update {
                    it.copy(formError = "No fue posible cargar el aviso de privacidad vigente.")
                }
                return@launch
            }
            mutableState.update { it.copy(privacyNoticeVersion = version.getOrThrow()) }
        }
    }

    private fun openNotice() {
        if (mutableState.value.noticeLoading) return
        mutableState.update { it.copy(noticeVisible = true, noticeLoading = true, noticeError = null) }
        viewModelScope.launch {
            val result = runCatching { privacyNoticeContentProvider() }
            result.onSuccess { (version, title, body) ->
                currentIdempotencyKey = null
                mutableState.update {
                    it.copy(
                        noticeLoading = false,
                        noticeTitle = title,
                        noticeBody = body,
                        // El usuario acepta exactamente la versión que está leyendo.
                        privacyNoticeVersion = version,
                        noticeError = null
                    )
                }
            }.onFailure {
                mutableState.update {
                    it.copy(noticeLoading = false, noticeError = "No fue posible cargar el aviso de privacidad vigente. Intenta de nuevo.")
                }
            }
        }
    }

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(name = intent.v, nameError = null, formError = null) }
            }

            is RegisterIntent.EmailChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(email = intent.v, emailError = null, formError = null) }
            }

            is RegisterIntent.PasswordChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(password = intent.v, passwordError = null, formError = null) }
            }

            is RegisterIntent.ConfirmPasswordChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(confirmPassword = intent.v, confirmPasswordError = null, formError = null) }
            }

            RegisterIntent.TogglePasswordVisibility -> mutableState.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }

            is RegisterIntent.IncomeAmountChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(incomeAmount = intent.v, incomeError = null, formError = null) }
            }

            is RegisterIntent.ExpenseChanged -> {
                currentIdempotencyKey = null
                mutableState.update { state ->
                    state.copy(
                        expenses = state.expenses.mapIndexed { index, draft ->
                            if (index == intent.index) intent.draft else draft
                        },
                        expensesError = null,
                        formError = null
                    )
                }
            }

            RegisterIntent.AddExpense -> {
                currentIdempotencyKey = null
                mutableState.update {
                    it.copy(expenses = it.expenses + ExpenseDraft(), expensesError = null)
                }
            }

            is RegisterIntent.RemoveExpense -> {
                currentIdempotencyKey = null
                mutableState.update { state ->
                    state.copy(expenses = state.expenses.filterIndexed { index, _ -> index != intent.index })
                }
            }

            is RegisterIntent.TermsAccepted -> {
                currentIdempotencyKey = null
                mutableState.update {
                    it.copy(termsAccepted = intent.v, termsError = null)
                }
            }

            is RegisterIntent.IncomeFrequencyChanged -> {
                currentIdempotencyKey = null
                mutableState.update { it.copy(incomeFrequency = intent.v, formError = null) }
            }
            RegisterIntent.OpenNotice -> openNotice()
            RegisterIntent.CloseNotice -> mutableState.update { it.copy(noticeVisible = false) }
            RegisterIntent.Submit -> submit()
        }
    }

    /** Credenciales (solo en memoria) de una cuenta ya creada cuyo inicio de sesión posterior falló. */
    private var accountCreatedFor: Pair<String, String>? = null

    private fun submit() {
        val current = mutableState.value
        if (current.isLoading) return
        if (current.privacyNoticeVersion.isBlank()) {
            mutableState.update {
                it.copy(formError = "No fue posible cargar el aviso de privacidad vigente.")
            }
            return
        }

        val nameError = AuthValidator.nameError(current.name)
        val emailError = AuthValidator.emailError(current.email)
        val passwordError = AuthValidator.passwordError(current.password)
        val confirmPasswordError = AuthValidator.confirmationError(current.password, current.confirmPassword)
        val incomeError = AuthValidator.amountError(current.incomeAmount)
        val expensesError = validateExpenses(current.expenses)
        val termsError = AuthValidator.privacyAcceptedError(current.termsAccepted)

        val hasErrors = listOf(
            nameError, emailError, passwordError, confirmPasswordError,
            incomeError, expensesError, termsError
        ).any { it != null }

        if (hasErrors) {
            mutableState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    incomeError = incomeError,
                    expensesError = expensesError,
                    termsError = termsError,
                    formError = null
                )
            }
            return
        }

        // Generate Idempotency-Key if not already set; reuse on retry after failure
        val idempotencyKey = currentIdempotencyKey ?: idempotencyKeyGenerator().also {
            currentIdempotencyKey = it
        }

        mutableState.update {
            it.copy(
                isLoading = true,
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                incomeError = null,
                expensesError = null,
                termsError = null,
                formError = null,
                retryAfterSeconds = null
            )
        }

        val request = buildRequest(current)

        viewModelScope.launch {
            try {
                // Si la cuenta ya se creó (E001 correcto) y falló un paso posterior, no se repite E001.
                val created = accountCreatedFor
                val sameAccount = created != null && created.first == current.email.trim().lowercase() && created.second == current.password
                val response = if (sameAccount) null else apiService.register(idempotencyKey, request)
                when (response?.code() ?: 201) {
                    200, 201 -> {
                        currentIdempotencyKey = null
                        accountCreatedFor = current.email.trim().lowercase() to current.password
                        val loginResult = repository.login(
                            LoginRequest(
                                email = current.email.trim().lowercase(),
                                password = current.password,
                                deviceId = "installation-" + UUID.randomUUID().toString(),
                                deviceName = android.os.Build.MODEL,
                                platform = "android"
                            )
                        )
                        when (loginResult) {
                            is AuthResult.Success -> {
                                accountCreatedFor = null // la contraseña no se conserva más de lo necesario
                                // E010 una única vez, con la sesión recién obtenida. Un fallo no bloquea: la pantalla de verificación permite reenviar.
                                val requested = repository.requestEmailVerification() is AuthResult.Success
                                mutableState.update {
                                    it.copy(isLoading = false, isSuccess = true, formError = null, verificationRequested = requested, password = "", confirmPassword = "")
                                }
                                mutableEffects.tryEmit(AuthEffect.NavigateToApp)
                            }

                            is AuthResult.Failure -> {
                                val message = "Registro completado, pero no se pudo iniciar sesión. Intenta entrar con tu correo y contraseña."
                                mutableState.update {
                                    it.copy(isLoading = false, isSuccess = true, formError = null)
                                }
                                mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = false))
                                mutableEffects.tryEmit(AuthEffect.NavigateToLogin)
                            }
                        }
                    }

                    400 -> {
                        val message = formatUserFacingApiError(errorBodyGson, response?.errorBody()?.string())
                            ?: "Datos o JSON inválidos. Revisa el formulario."
                        mutableState.update {
                            it.copy(isLoading = false, formError = message)
                        }
                        mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = false))
                    }

                    409 -> {
                        val message = "El correo ya está registrado"
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                emailError = message,
                                formError = message
                            )
                        }
                        mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = false))
                    }

                    422 -> {
                        val message = formatUserFacingApiError(errorBodyGson, response?.errorBody()?.string())
                            ?: "Incumplimiento de una regla del registro. Por favor revisa los datos."
                        mutableState.update {
                            it.copy(isLoading = false, formError = message)
                        }
                        mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = false))
                    }

                    429 -> {
                        val retryAfter = response?.headers()?.get("Retry-After")
                        val message = if (!retryAfter.isNullOrBlank()) {
                            "Demasiadas solicitudes. Intenta más tarde en $retryAfter segundos."
                        } else {
                            "Demasiadas solicitudes. Intenta más tarde."
                        }
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                formError = message,
                                retryAfterSeconds = retryAfter
                            )
                        }
                        mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = false))
                    }

                    else -> {
                        val message = "Error inesperado (${response?.code()}). Intenta más tarde."
                        mutableState.update {
                            it.copy(isLoading = false, formError = message)
                        }
                        mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = true))
                    }
                }
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                val message = "Error de conexión con el servidor. Verifica tu red e intenta de nuevo."
                mutableState.update {
                    it.copy(isLoading = false, formError = message)
                }
                mutableEffects.tryEmit(AuthEffect.ShowSnackbar(message, retry = true))
            }
        }
    }

    private fun validateExpenses(expenses: List<ExpenseDraft>): String? {
        if (expenses.isEmpty()) return null
        for (expense in expenses) {
            if (AuthValidator.conceptError(expense.concept) != null) {
                return "Completa el concepto de todos los gastos"
            }
            if (AuthValidator.amountError(expense.amount) != null) {
                return "Revisa los montos de tus gastos"
            }
            if (expense.category.trim() !in VALID_EXPENSE_CATEGORIES) {
                return "Selecciona una categoría válida para todos los gastos"
            }
        }
        return null
    }

    private fun buildRequest(state: RegisterUiState): RegisterRequestDto {
        val incomeAmountFormatted = AuthValidator.formatDecimal(state.incomeAmount)
        val formattedExpenses = state.expenses.map { draft ->
            RecurringExpenseDto(
                concept = draft.concept.trim(),
                amount = AuthValidator.formatDecimal(draft.amount),
                frequency = draft.frequency.ifBlank { "monthly" },
                category = draft.category.trim(),
                type = draft.type.ifBlank { "fixed" }
            )
        }

        return RegisterRequestDto(
            name = state.name.trim(),
            email = state.email.trim().lowercase(),
            password = state.password,
            income = IncomeDto(
                amount = incomeAmountFormatted,
                frequency = state.incomeFrequency.ifBlank { "monthly" }
            ),
            recurringExpenses = formattedExpenses,
            privacy = PrivacyDto(
                accepted = state.termsAccepted,
                noticeVersion = state.privacyNoticeVersion
            ),
            client = ClientDto(
                locale = localeProvider(),
                timeZone = timeZoneProvider()
            )
        )
    }
}
