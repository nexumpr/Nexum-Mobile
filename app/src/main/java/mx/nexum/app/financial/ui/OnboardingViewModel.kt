package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.ConsentPurpose
import mx.nexum.app.financial.data.dto.OnboardingSteps

data class OnboardingUiState(
    val completedSteps: List<String> = emptyList(),
    val done: Boolean = false,
    val version: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    /** El estado remoto fue consultado: la UI solo se muestra cuando el onboarding no está terminado. */
    val loaded: Boolean = false
) : UiState {
    val isCompleted: Boolean get() = done
}

sealed interface OnboardingIntent : UiIntent {
    data object CheckStatus : OnboardingIntent
    /** El usuario terminó los pasos; [notificationsGranted] es el estado real del permiso Android (null = no consultado). */
    data class Complete(val notificationsGranted: Boolean?) : OnboardingIntent
    /** Salir sin registrar la decisión de permisos; no bloquea el acceso. */
    data object Skip : OnboardingIntent
}

@Suppress("unused")
sealed interface OnboardingEffect : UiEffect {
    data object NavigateToHome : OnboardingEffect
    data class ShowToast(val message: String) : OnboardingEffect
}

@Suppress("unused")
class OnboardingViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<OnboardingUiState, OnboardingIntent, OnboardingEffect>(OnboardingUiState()) {

    init {
        onIntent(OnboardingIntent.CheckStatus)
    }

    override fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.CheckStatus -> checkStatus()
            is OnboardingIntent.Complete -> complete(intent.notificationsGranted)
            OnboardingIntent.Skip -> viewModelScope.launch { emitEffect(OnboardingEffect.NavigateToHome) }
        }
    }

    private fun checkStatus() {
        if (currentState.isLoading) return
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            when (val result = financialRepository.getOnboardingStatus()) {
                is AuthResult.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            loaded = true,
                            completedSteps = result.data.completedSteps,
                            done = result.data.done,
                            version = result.data.version
                        )
                    }
                    if (result.data.done) emitEffect(OnboardingEffect.NavigateToHome)
                }
                is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
            }
        }
    }

    /** Solo se marcan los pasos que el estado real de la cuenta respalda. */
    private suspend fun verifiedSteps(previous: List<String>, permissionsDecided: Boolean): List<String> {
        val steps = linkedSetOf<String>()
        steps += previous.filter { it in OnboardingSteps.ALL }
        val profile = financialRepository.getUserProfile()
        if (profile is AuthResult.Success && !profile.data.displayName.isNullOrBlank()) steps += OnboardingSteps.PROFILE
        val income = financialRepository.getIncome()
        if (income is AuthResult.Success && income.data.amount.isNotBlank()) steps += OnboardingSteps.INCOME
        val consents = financialRepository.getUserConsents()
        if (consents is AuthResult.Success) {
            val latest = consents.data.filter { it.purpose == ConsentPurpose.PRIVACY_NOTICE }.maxByOrNull { it.recordedAt }
            if (latest?.granted == true) steps += OnboardingSteps.PRIVACY
        }
        if (permissionsDecided) steps += OnboardingSteps.PERMISSIONS
        return OnboardingSteps.ALL.filter { it in steps }
    }

    private fun complete(notificationsGranted: Boolean?) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null) }
            val steps = verifiedSteps(currentState.completedSteps, permissionsDecided = notificationsGranted != null)
            when (val result = financialRepository.completeOnboarding(steps, null, notificationsGranted, null)) {
                is AuthResult.Success -> {
                    setState {
                        copy(
                            isSubmitting = false,
                            completedSteps = result.data.completedSteps,
                            done = result.data.done,
                            version = result.data.version
                        )
                    }
                    emitEffect(OnboardingEffect.NavigateToHome)
                }
                is AuthResult.Failure -> setState { copy(isSubmitting = false, errorMessage = result.error.message) }
            }
        }
    }
}
