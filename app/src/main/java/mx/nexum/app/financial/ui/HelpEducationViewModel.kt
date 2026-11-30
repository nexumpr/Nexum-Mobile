package mx.nexum.app.financial.ui

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.EducationTipDto
import mx.nexum.app.financial.data.dto.FaqItemDto

data class HelpEducationUiState(
    val faqs: List<FaqItemDto> = emptyList(),
    val tips: List<EducationTipDto> = emptyList(),
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed interface HelpEducationIntent : UiIntent {
    data object LoadHelpData : HelpEducationIntent
    data object RetryHelpData : HelpEducationIntent
}

sealed interface HelpEducationEffect : UiEffect

class HelpEducationViewModel(
    private val financialRepository: FinancialRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate
) : MviViewModel<HelpEducationUiState, HelpEducationIntent, HelpEducationEffect>(HelpEducationUiState()) {

    override fun launchDispatcher(): CoroutineDispatcher = dispatcher

    init {
        onIntent(HelpEducationIntent.LoadHelpData)
    }

    override fun onIntent(intent: HelpEducationIntent) {
        when (intent) {
            HelpEducationIntent.LoadHelpData,
            HelpEducationIntent.RetryHelpData -> loadData()
        }
    }

    private fun loadData() {
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        hasLoaded = true,
                        errorMessage = "No fue posible cargar la ayuda. Revisa tu conexión e inténtalo de nuevo."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            val faqResult = financialRepository.getFaq()
            val tipsResult = financialRepository.getEducationTips()
            val failures = listOf(faqResult, tipsResult).filterIsInstance<AuthResult.Failure>()
            val retryable = failures.any { it.error.retryable }
            val message = when {
                failures.isEmpty() -> null
                retryable -> "No fue posible cargar la ayuda. Revisa tu conexión e inténtalo de nuevo."
                else -> "No fue posible cargar la ayuda. Inténtalo más tarde."
            }

            setState {
                copy(
                    isLoading = false,
                    hasLoaded = true,
                    faqs = (faqResult as? AuthResult.Success)?.data ?: emptyList(),
                    tips = (tipsResult as? AuthResult.Success)?.data ?: emptyList(),
                    errorMessage = message
                )
            }
        }
    }
}
