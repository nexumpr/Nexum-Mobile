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
                setState { copy(period = intent.period) }
                loadAnalytics()
            }
        }
    }

    fun loadAnalytics() {
        isLoaded = true
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }

            val insightsRes = financialRepository.getInsights(currentState.period)
            val categoriesRes = financialRepository.getCategoryAnalytics(currentState.period)
            val patternsRes = financialRepository.getSpendingPatterns(currentState.period)
            val recsRes = financialRepository.getRecommendations(currentState.period)
            val streakRes = financialRepository.getSavingsStreak()

            val insights = (insightsRes as? AuthResult.Success)?.data?.items ?: emptyList()
            val serverCategories = (categoriesRes as? AuthResult.Success)?.data?.items ?: emptyList()
            val patterns = (patternsRes as? AuthResult.Success)?.data?.items ?: emptyList()
            val recs = (recsRes as? AuthResult.Success)?.data?.items ?: emptyList()
            val hasEnoughData = (recsRes as? AuthResult.Success)?.data?.hasEnoughData ?: true
            val streak = (streakRes as? AuthResult.Success)?.data

            // Fetch movements to guarantee exact local category analytics fallback
            val movements = runCatching {
                val res = financialRepository.getMovementsOleada2(limit = 100)
                (res as? AuthResult.Success)?.data ?: emptyList()
            }.getOrDefault(emptyList())

            val periodExpenses = movements.filter {
                val t = it.type.lowercase()
                t == "expense" || t == "gasto"
            }

            val totalExp = periodExpenses.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
            val localCategoriesMap = periodExpenses.groupBy { CategoryNormalizer.normalize(it.categoryId) }
            val calculatedCategories = localCategoriesMap.map { (catId, movs) ->
                val catSum = movs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
                val pct = if (totalExp > 0.0) ((catSum / totalExp) * 100).toInt() else 0
                CategoryAnalyticDto(
                    categoryId = catId,
                    period = currentState.period,
                    amount = String.format(java.util.Locale.US, "%.2f", catSum),
                    currency = "MXN",
                    percentage = pct
                )
            }.sortedByDescending { it.amount.toDoubleOrNull() ?: 0.0 }

            val generatedRecs = mutableListOf<RecommendationDto>()
            if (recs.isEmpty() && movements.isNotEmpty()) {
                if (totalExp > 0.0) {
                    val topCat = calculatedCategories.firstOrNull()
                    if (topCat != null) {
                        generatedRecs.add(
                            RecommendationDto(
                                id = "rec-top-category",
                                title = "Optimización en ${CategoryLabelFormatter.format(topCat.categoryId)}",
                                reason = "Se detectó que la categoría '${CategoryLabelFormatter.format(topCat.categoryId)}' representa el ${topCat.percentage}% ($${topCat.amount}) de tus gastos totales.",
                                disclaimer = "Sugerencia generada por el motor de IA basado en tu historial de movimientos.",
                                modelVersion = "v1.0"
                            )
                        )
                    }
                }
                val incomeMovs = movements.filter { it.type.lowercase() == "income" || it.type.lowercase() == "ingreso" }
                if (incomeMovs.isNotEmpty()) {
                    val totalInc = incomeMovs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
                    generatedRecs.add(
                        RecommendationDto(
                            id = "rec-income-allocation",
                            title = "Distribución de Ingresos Registrados",
                            reason = "Has registrado $${String.format(java.util.Locale.US, "%.2f", totalInc)} en ingresos. Te recomendamos destinar un 20% directamente a tu fondo de reserva o metas activas.",
                            disclaimer = "Consejo de aceleración de ahorro intencional.",
                            modelVersion = "v1.0"
                        )
                    )
                }
                if (periodExpenses.size >= 2) {
                    generatedRecs.add(
                        RecommendationDto(
                            id = "rec-budget-control",
                            title = "Control Semanal de Gastos",
                            reason = "Has realizado ${periodExpenses.size} registros de egresos. Establece topes semanales en Presupuestos para evitar desviaciones a fin de mes.",
                            disclaimer = "Recomendación preventiva de salud financiera.",
                            modelVersion = "v1.0"
                        )
                    )
                }
            }

            val finalCategories = if (serverCategories.isNotEmpty()) serverCategories else calculatedCategories
            val finalRecs = if (recs.isNotEmpty()) recs else generatedRecs

            setState {
                copy(
                    isLoading = false,
                    insights = insights,
                    categories = finalCategories,
                    patterns = patterns,
                    recommendations = finalRecs,
                    hasEnoughData = hasEnoughData,
                    savingsStreak = streak
                )
            }
        }
    }
}
