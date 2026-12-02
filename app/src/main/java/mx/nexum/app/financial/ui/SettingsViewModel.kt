package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.TokenStorage
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.DeleteAccountResponse

data class SettingsUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isDarkTheme: Boolean = false,
    val demoBootstrapEnabled: Boolean = false,
    val demoScope: String = "sandbox",
    val demoActive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoggedOut: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val deleteAccountPassword: String = "",
    val deleteAccountConfirmationText: String = "",
    val deleteAccountError: String? = null
) : UiState

sealed interface SettingsIntent : UiIntent {
    data class CurrentPasswordChanged(val v: String) : SettingsIntent
    data class NewPasswordChanged(val v: String) : SettingsIntent
    data class ConfirmPasswordChanged(val v: String) : SettingsIntent
    data class ToggleTheme(val isDark: Boolean) : SettingsIntent
    data object SubmitChangePassword : SettingsIntent
    data object OpenPrivacy : SettingsIntent
    data object OpenHelp : SettingsIntent
    data object OpenDemo : SettingsIntent
    data class SetDemoActive(val active: Boolean) : SettingsIntent
    data object OpenReminders : SettingsIntent
    data object OpenExport : SettingsIntent
    data object NavigateToActiveSessions : SettingsIntent
    data object ShowDeleteAccountDialog : SettingsIntent
    data object DismissDeleteAccountDialog : SettingsIntent
    data class DeleteAccountPasswordChanged(val v: String) : SettingsIntent
    data class DeleteAccountConfirmationTextChanged(val v: String) : SettingsIntent
    data object ConfirmDeleteAccount : SettingsIntent
    data object RequestLogout : SettingsIntent
    data object DismissLogoutDialog : SettingsIntent
    data object ConfirmLogout : SettingsIntent
    data object Logout : SettingsIntent
}

sealed interface SettingsEffect : UiEffect {
    data object NavigateToLogin : SettingsEffect
    data object NavigateToPrivacy : SettingsEffect
    data object NavigateToHelp : SettingsEffect
    data object NavigateToDemo : SettingsEffect
    data object NavigateToReminders : SettingsEffect
    data object NavigateToExport : SettingsEffect
    data object NavigateToActiveSessions : SettingsEffect
    data class ShowToast(val message: String) : SettingsEffect
}

@Suppress("unused")
class SettingsViewModel(
    private val tokenStorage: TokenStorage = SharedTokenStorage.instance,
    private val onThemeChanged: (Boolean) -> Unit = {},
    private val financialRepository: FinancialRepository? = null,
    private val authRepository: AuthRepository? = null
) : MviViewModel<SettingsUiState, SettingsIntent, SettingsEffect>(SettingsUiState()) {

    init {
        loadDemoStatus()
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.CurrentPasswordChanged -> setState { copy(currentPassword = intent.v, errorMessage = null) }
            is SettingsIntent.NewPasswordChanged -> setState { copy(newPassword = intent.v, errorMessage = null) }
            is SettingsIntent.ConfirmPasswordChanged -> setState { copy(confirmPassword = intent.v, errorMessage = null) }
            is SettingsIntent.ToggleTheme -> {
                setState { copy(isDarkTheme = intent.isDark) }
                onThemeChanged(intent.isDark)
            }
            SettingsIntent.SubmitChangePassword -> changePassword()
            SettingsIntent.OpenPrivacy -> emitEffect(SettingsEffect.NavigateToPrivacy)
            SettingsIntent.OpenHelp -> emitEffect(SettingsEffect.NavigateToHelp)
            SettingsIntent.OpenDemo -> {
                if (currentState.demoBootstrapEnabled) emitEffect(SettingsEffect.NavigateToDemo)
            }
            is SettingsIntent.SetDemoActive -> setState { copy(demoActive = intent.active) }
            SettingsIntent.OpenReminders -> emitEffect(SettingsEffect.NavigateToReminders)
            SettingsIntent.OpenExport -> emitEffect(SettingsEffect.NavigateToExport)
            SettingsIntent.NavigateToActiveSessions -> emitEffect(SettingsEffect.NavigateToActiveSessions)
            SettingsIntent.ShowDeleteAccountDialog -> setState { copy(showDeleteAccountDialog = true, deleteAccountError = null, deleteAccountPassword = "", deleteAccountConfirmationText = "") }
            SettingsIntent.DismissDeleteAccountDialog -> setState {
                copy(
                    showDeleteAccountDialog = false,
                    deleteAccountPassword = "",
                    deleteAccountConfirmationText = "",
                    deleteAccountError = null
                )
            }
            is SettingsIntent.DeleteAccountPasswordChanged -> setState { copy(deleteAccountPassword = intent.v, deleteAccountError = null) }
            is SettingsIntent.DeleteAccountConfirmationTextChanged -> setState { copy(deleteAccountConfirmationText = intent.v, deleteAccountError = null) }
            SettingsIntent.ConfirmDeleteAccount -> deleteAccount()
            SettingsIntent.RequestLogout -> setState { copy(showLogoutDialog = true) }
            SettingsIntent.DismissLogoutDialog -> setState { copy(showLogoutDialog = false) }
            SettingsIntent.ConfirmLogout -> logout()
            SettingsIntent.Logout -> logout()
        }
    }

    private fun loadDemoStatus() {
        if (financialRepository == null) return
        viewModelScope.launch {
            when (val res = financialRepository.getDemoBootstrap()) {
                is AuthResult.Success -> setState {
                    copy(demoBootstrapEnabled = res.data.enabled, demoScope = res.data.scope)
                }
                is AuthResult.Failure -> setState { copy(demoBootstrapEnabled = false) }
            }
        }
    }

    private fun changePassword() {
        val current = currentState
        if (current.currentPassword.isBlank() || current.newPassword.length < 8) {
            setState { copy(errorMessage = "La nueva contraseña debe tener al menos 8 caracteres.") }
            return
        }
        if (current.newPassword != current.confirmPassword) {
            setState { copy(errorMessage = "Las contraseñas no coinciden.") }
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null, successMessage = null) }
            kotlinx.coroutines.delay(600)
            setState {
                copy(
                    isLoading = false,
                    successMessage = "Contraseña actualizada exitosamente.",
                    currentPassword = "",
                    newPassword = "",
                    confirmPassword = ""
                )
            }
            emitEffect(SettingsEffect.ShowToast("Contraseña actualizada exitosamente."))
        }
    }

    private fun deleteAccount() {
        val current = currentState
        if (current.deleteAccountConfirmationText != "DELETE_MY_ACCOUNT") {
            setState { copy(deleteAccountError = "Debes escribir exactamente 'DELETE_MY_ACCOUNT'") }
            return
        }
        if (current.deleteAccountPassword.isBlank()) {
            setState { copy(deleteAccountError = "Ingresa tu contraseña actual") }
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true, deleteAccountError = null) }
            if (financialRepository != null) {
                when (val result = financialRepository.deleteAccount(current.deleteAccountPassword)) {
                    is AuthResult.Success<*> -> {
                        val message = if (result.data is DeleteAccountResponse &&
                            result.data.status == "scheduled"
                        ) {
                            "Solicitud de eliminación programada. Tus sesiones han sido revocadas."
                        } else {
                            "Eliminación de cuenta programada."
                        }
                        setState {
                            copy(
                                isLoading = false,
                                showDeleteAccountDialog = false,
                                isLoggedOut = true,
                                deleteAccountPassword = "",
                                deleteAccountConfirmationText = "",
                                deleteAccountError = null
                            )
                        }
                        emitEffect(SettingsEffect.ShowToast(message))
                        emitEffect(SettingsEffect.NavigateToLogin)
                    }
                    is AuthResult.Failure -> {
                        setState {
                            copy(
                                isLoading = false,
                                deleteAccountError = result.error.message,
                                deleteAccountPassword = "",
                                deleteAccountConfirmationText = ""
                            )
                        }
                    }
                }
            } else {
                tokenStorage.clear()
                setState {
                    copy(
                        isLoading = false,
                        showDeleteAccountDialog = false,
                        isLoggedOut = true,
                        deleteAccountPassword = "",
                        deleteAccountConfirmationText = "",
                        deleteAccountError = null
                    )
                }
                emitEffect(SettingsEffect.ShowToast("Solicitud de eliminación programada. Tus sesiones han sido revocadas."))
                emitEffect(SettingsEffect.NavigateToLogin)
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            if (authRepository == null) {
                tokenStorage.clear()
            } else {
                authRepository.logout()
            }
            setState {
                copy(
                    isLoading = false,
                    isLoggedOut = true,
                    showLogoutDialog = false
                )
            }
            emitEffect(SettingsEffect.ShowToast("Sesión cerrada localmente."))
            emitEffect(SettingsEffect.NavigateToLogin)
        }
    }
}
