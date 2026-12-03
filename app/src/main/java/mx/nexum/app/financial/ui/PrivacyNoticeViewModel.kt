package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.ConsentItemDto
import mx.nexum.app.financial.data.dto.PrivacyNoticeDto

data class PrivacyNoticeUiState(
    val notice: PrivacyNoticeDto? = null,
    val consents: List<ConsentItemDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val pendingPurpose: String? = null
) : UiState {
    /** Última decisión registrada por finalidad (el historial es inmutable y se ordena por recordedAt). */
    fun latestConsent(purpose: String): ConsentItemDto? =
        consents.filter { it.purpose == purpose }.maxByOrNull { it.recordedAt }
}

sealed interface PrivacyNoticeIntent : UiIntent {
    data object LoadData : PrivacyNoticeIntent
    data class AcceptConsent(val noticeVersion: String) : PrivacyNoticeIntent
    data class SetConsent(val purpose: String, val granted: Boolean) : PrivacyNoticeIntent
}

@Suppress("unused")
sealed interface PrivacyNoticeEffect : UiEffect {
    data class ShowToast(val message: String) : PrivacyNoticeEffect
}

@Suppress("unused")
class PrivacyNoticeViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<PrivacyNoticeUiState, PrivacyNoticeIntent, PrivacyNoticeEffect>(PrivacyNoticeUiState()) {

    var isLoaded = false
        private set

    init {
        onIntent(PrivacyNoticeIntent.LoadData)
    }

    override fun onIntent(intent: PrivacyNoticeIntent) {
        when (intent) {
            PrivacyNoticeIntent.LoadData -> loadData()
            is PrivacyNoticeIntent.AcceptConsent -> acceptConsent(intent.noticeVersion)
            is PrivacyNoticeIntent.SetConsent -> setConsent(intent.purpose, intent.granted)
        }
    }

    fun loadData() {
        isLoaded = true
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = "No fue posible cargar el aviso de privacidad."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            val noticeResult = financialRepository.getCurrentPrivacyNotice()
            val consentsResult = financialRepository.getUserConsents()

            val notice = (noticeResult as? AuthResult.Success)?.data
            val consents = (consentsResult as? AuthResult.Success)?.data ?: emptyList()

            val noticeError = (noticeResult as? AuthResult.Failure)?.error?.message
            setState {
                copy(
                    isLoading = false,
                    notice = notice ?: this.notice,
                    consents = consents,
                    errorMessage = if (notice == null && this.notice == null) {
                        noticeError ?: "No fue posible cargar el aviso de privacidad vigente."
                    } else null
                )
            }
        }
    }

    private fun acceptConsent(noticeVersion: String) {
        if (currentState.isLoading || currentState.notice?.version != noticeVersion) return
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            when (val result = financialRepository.recordConsent(noticeVersion)) {
                is AuthResult.Success -> {
                    setState { copy(isLoading = false, successMessage = "Consentimiento registrado exitosamente.") }
                    emitEffect(PrivacyNoticeEffect.ShowToast("Consentimiento registrado exitosamente."))
                    loadData()
                }
                is AuthResult.Failure -> {
                    setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    /** decisión explícita por finalidad con la versión realmente consultada del aviso vigente. */
    private fun setConsent(purpose: String, granted: Boolean) {
        val version = currentState.notice?.version
        if (currentState.isLoading || currentState.pendingPurpose != null) return
        if (version == null) {
            setState { copy(errorMessage = "No hay un aviso vigente cargado. Reintenta para registrar tu decisión.") }
            return
        }
        viewModelScope.launch {
            setState { copy(pendingPurpose = purpose, errorMessage = null, successMessage = null) }
            when (val result = financialRepository.recordConsentDecision(version, purpose, granted)) {
                is AuthResult.Success -> {
                    setState { copy(pendingPurpose = null) }
                    emitEffect(PrivacyNoticeEffect.ShowToast("Decisión registrada."))
                    loadData()
                }
                is AuthResult.Failure -> setState { copy(pendingPurpose = null, errorMessage = result.error.message) }
            }
        }
    }
}
