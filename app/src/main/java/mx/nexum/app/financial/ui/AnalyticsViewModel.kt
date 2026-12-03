package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.CategoryAnalyticDto
import mx.nexum.app.financial.data.dto.InsightDto
import mx.nexum.app.financial.data.dto.RecommendationDto
import mx.nexum.app.financial.data.dto.SavingsStreakDto
import mx.nexum.app.financial.data.dto.SpendingPatternDto

private fun currentPeriodString(): String {
    val now = java.time.LocalDate.now()
    return String.format(java.util.Locale.US, "%d-%02d", now.year, now.monthValue)
}

data class AnalyticsUiState(
    val period: String = currentPeriodString(),
    val insights: List<InsightDto> = emptyList(),
    val categories: List<CategoryAnalyticDto> = emptyList(),
    val patterns: List<SpendingPatternDto> = emptyList(),
    val recommendations: List<RecommendationDto> = emptyList(),
    val savingsStreak: SavingsStreakDto? = null,
    val hasEnoughData: Boolean = true,
    val insightsEnoughData: Boolean = true,
    val insightsError: String? = null,
    val categoriesError: String? = null,
    val patternsError: String? = null,
    val recommendationsError: String? = null,
    val streakError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed interface AnalyticsIntent : UiIntent {
    data object LoadAnalytics : AnalyticsIntent
    data class PeriodChanged(val period: String) : AnalyticsIntent
}

sealed interface AnalyticsEffect : UiEffect {
    data class ShowToast(val message: String) : AnalyticsEffect
}

@Suppress("unused")
class AnalyticsViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<AnalyticsUiState, AnalyticsIntent, AnalyticsEffect>(AnalyticsUiState()) {

    var isLoaded = false
        private set

    override fun onIntent(intent: AnalyticsIntent) {
        when (intent) {
            AnalyticsIntent.LoadAnalytics -> loadAnalytics()
            is AnalyticsIntent.PeriodChanged -> {
                if (intent.period == currentState.period) return
                setState { copy(period = intent.period, insights = emptyList(), categories = emptyList(), patterns = emptyList(), recommendations = emptyList(), insightsError = null, categoriesError = null, patternsError = null, recommendationsError = null) }
                loadAnalytics()
            }
        }
    }

    /** Cada consulta captura el periodo; una respuesta de un periodo anterior se descarta. */
    private var generation = 0

    fun loadAnalytics() {
        isLoaded = true
        val gen = ++generation
        val period = currentState.period
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }

            val insightsRes = financialRepository.getInsights(period)
            val categoriesRes = financialRepository.getCategoryAnalytics(period)
            val patternsRes = financialRepository.getSpendingPatterns(period)
            val recsRes = financialRepository.getRecommendations(period)
            val streakRes = financialRepository.getSavingsStreak()

            if (gen != generation || currentState.period != period) return@launch

            fun errorOf(r: AuthResult<*>) = (r as? AuthResult.Failure)?.error?.message
            val insightsPage = (insightsRes as? AuthResult.Success)?.data
            val recsPage = (recsRes as? AuthResult.Success)?.data
            val blockErrors = listOfNotNull(errorOf(insightsRes), errorOf(categoriesRes), errorOf(patternsRes), errorOf(recsRes), errorOf(streakRes))

            // Solo información del servidor: un fallo no se presenta como datos en cero.
            setState {
                copy(
                    isLoading = false,
                    insights = insightsPage?.items ?: emptyList(),
                    categories = (categoriesRes as? AuthResult.Success)?.data?.items ?: emptyList(),
                    patterns = (patternsRes as? AuthResult.Success)?.data?.items ?: emptyList(),
                    recommendations = recsPage?.items ?: emptyList(),
                    hasEnoughData = recsPage?.hasEnoughData ?: hasEnoughData,
                    insightsEnoughData = insightsPage?.enoughData ?: insightsEnoughData,
                    savingsStreak = (streakRes as? AuthResult.Success)?.data,
                    insightsError = errorOf(insightsRes),
                    categoriesError = errorOf(categoriesRes),
                    patternsError = errorOf(patternsRes),
                    recommendationsError = errorOf(recsRes),
                    streakError = errorOf(streakRes),
                    errorMessage = blockErrors.firstOrNull()
                )
            }
        }
    }
}
