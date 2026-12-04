package mx.nexum.app.auth.ui

data class ExpenseDraft(
    val concept: String = "",
    val amount: String = "",
    val category: String = "Vivienda",
    val frequency: String = "monthly",
    val type: String = "fixed",
    val categoryId: String = "Vivienda"
)

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val incomeAmount: String = "",
    val incomeFrequency: String = "monthly",
    val expenses: List<ExpenseDraft> = emptyList(),
    val termsAccepted: Boolean = false,
    val privacyNoticeVersion: String = "",
    val frequencies: List<mx.nexum.app.financial.data.dto.FrequencyDto> = emptyList(),
    val noticeVisible: Boolean = false,
    val noticeLoading: Boolean = false,
    val noticeTitle: String = "",
    val noticeBody: String = "",
    val noticeError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    /** E010 aceptó la solicitud de correo tras el registro (no implica correo verificado). */
    val verificationRequested: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val incomeError: String? = null,
    val expensesError: String? = null,
    val termsError: String? = null,
    val formError: String? = null,
    val retryAfterSeconds: String? = null
)

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
    val attemptsRemaining: Int? = null
)
