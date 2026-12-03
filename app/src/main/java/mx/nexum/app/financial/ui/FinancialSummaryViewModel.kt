package mx.nexum.app.financial.ui

import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.toSummaryResponse
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.domain.streak.GetUserStreakUseCase
import mx.nexum.app.financial.domain.streak.PiggyStage
import mx.nexum.app.financial.domain.streak.UserStreak

data class FinancialSummaryUiState(
    val summary: FinancialSummaryResponse? = null,
    val recentMovements: List<MovementOleada2Dto> = emptyList(),
    val streak: UserStreak? = null,
    val goals: List<GoalOleada2Dto> = emptyList(),
    val period: String? = null,
    val asOf: String? = null,
    /** Ingreso habitual configurado; distinto de los ingresos reales del periodo. */
    val configuredIncome: String? = null,
    val configuredFrequency: String? = null,
    /** Pagos recurrentes programados: son compromisos futuros, no gastos pagados. */
    val scheduledPaymentsCount: Int? = null,
    val scheduledPaymentsTotal: String? = null,
    val scheduledPreview: List<mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto> = emptyList(),
    /** distribución real del gasto; null mientras no se haya podido consultar. */
    /** Previsión del periodo (ingreso habitual, compromisos y movimientos); null mientras no se haya podido calcular. */
    val forecast: mx.nexum.app.financial.domain.forecast.PeriodForecast? = null,
    val categoryShares: List<mx.nexum.app.financial.data.dto.CategoryAnalyticDto>? = null,
    /** primera recomendación real del servidor; nunca se genera en el dispositivo. */
    val tip: mx.nexum.app.financial.data.dto.RecommendationDto? = null,
    val isLoading: Boolean = false,
    val streakLoading: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed interface FinancialSummaryIntent : UiIntent {
    data object LoadSummary : FinancialSummaryIntent
    data class RefreshStreak(val activityRecordedNow: Boolean = false) : FinancialSummaryIntent
}

@Suppress("unused")
sealed interface FinancialSummaryEffect : UiEffect {
    data class ShowToast(val message: String) : FinancialSummaryEffect
    data class StreakLevelUp(val stage: PiggyStage) : FinancialSummaryEffect
}

@Suppress("unused")
class FinancialSummaryViewModel(
    private val loadSummaryData: suspend () -> AuthResult<FinancialSummaryResponse>,
    private val getUserStreakUseCase: GetUserStreakUseCase? = null,
    private val loadRecentMovementsData: (suspend () -> AuthResult<List<MovementOleada2Dto>>)? = null,
    private val loadDashboardData: (suspend () -> AuthResult<DashboardResponse>)? = null,
    private val loadConfiguredIncome: (suspend () -> AuthResult<mx.nexum.app.financial.data.dto.IncomeDto>)? = null,
    private val loadScheduledPayments: (suspend () -> AuthResult<List<mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto>>)? = null,
    private val loadCategoryShares: (suspend () -> AuthResult<mx.nexum.app.financial.data.dto.PageOfCategoryAnalyticResponse>)? = null,
    private val loadTip: (suspend () -> AuthResult<mx.nexum.app.financial.data.dto.PageOfRecommendationResponse>)? = null,
    private val loadForecast: (suspend (java.time.YearMonth, java.time.ZoneId, String?, String?) -> AuthResult<mx.nexum.app.financial.domain.forecast.PeriodForecast>)? = null
) : MviViewModel<FinancialSummaryUiState, FinancialSummaryIntent, FinancialSummaryEffect>(FinancialSummaryUiState()) {

    constructor(repository: FinancialRepository) : this(
        loadSummaryData = repository::getFinancialSummary,
        loadRecentMovementsData = { repository.getMovementsOleada2(limit = 5) },
        loadDashboardData = { repository.getDashboard() },
        loadConfiguredIncome = { repository.getIncome() },
        loadScheduledPayments = { repository.getAllRecurringPaymentsOleada2() },
        loadForecast = { p, z, a, f -> mx.nexum.app.financial.domain.forecast.PeriodForecastEngine.load(repository, p, z, a, f) }
    )

    constructor(
        repository: FinancialRepository,
        getUserStreakUseCase: GetUserStreakUseCase
    ) : this(
        loadSummaryData = repository::getFinancialSummary,
        getUserStreakUseCase = getUserStreakUseCase,
        loadRecentMovementsData = { repository.getMovementsOleada2(limit = 5) },
        loadDashboardData = { repository.getDashboard() },
        loadConfiguredIncome = { repository.getIncome() },
        loadScheduledPayments = { repository.getAllRecurringPaymentsOleada2() },
        loadCategoryShares = { repository.getCategoryAnalytics() },
        loadTip = { repository.getRecommendations() },
        loadForecast = { p, z, a, f -> mx.nexum.app.financial.domain.forecast.PeriodForecastEngine.load(repository, p, z, a, f) }
    )

    init {
        onIntent(FinancialSummaryIntent.LoadSummary)
        onIntent(FinancialSummaryIntent.RefreshStreak())
    }

    override fun onIntent(intent: FinancialSummaryIntent) {
        when (intent) {
            FinancialSummaryIntent.LoadSummary -> loadSummary()
            is FinancialSummaryIntent.RefreshStreak -> refreshStreak(intent.activityRecordedNow)
        }
    }

    private fun loadSummary() {
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = "No fue posible cargar el resumen financiero."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            // una sola respuesta alimenta resumen, metas y movimientos recientes.
            val dashboard = loadDashboardData?.let { runCatching { it() }.getOrNull() } as? AuthResult.Success
            if (dashboard != null) {
                val d = dashboard.data
                setState {
                    copy(
                        isLoading = false,
                        summary = d.summary.toSummaryResponse(),
                        goals = d.goals,
                        recentMovements = d.latestMovements,
                        period = d.period,
                        asOf = d.asOf
                    )
                }
            } else {
                when (val result = loadSummaryData()) {
                    is AuthResult.Success -> {
                        setState { copy(isLoading = false, summary = result.data, period = result.data.period, asOf = result.data.asOf) }
                    }
                    is AuthResult.Failure -> {
                        setState { copy(isLoading = false, errorMessage = result.error.message) }
                    }
                }
                loadRecentMovementsData?.let { fetchMovements ->
                    when (val movementsResult = fetchMovements()) {
                        is AuthResult.Success -> setState { copy(recentMovements = movementsResult.data) }
                        else -> {}
                    }
                }
            }
            loadConfiguredIncome?.let { fetch ->
                (runCatching { fetch() }.getOrNull() as? AuthResult.Success)?.let { r ->
                    setState { copy(configuredIncome = r.data.amount, configuredFrequency = r.data.frequency) }
                }
            }
            loadScheduledPayments?.let { fetch ->
                (runCatching { fetch() }.getOrNull() as? AuthResult.Success)?.let { r ->
                    val active = r.data.filter { it.active }
                    val amounts = active.map { it.amount.toBigDecimalOrNull() }
                    // Un monto inválido deja el total como no disponible (nunca se sustituye por 0).
                    val total = if (amounts.any { it == null }) null else amounts.filterNotNull().fold(java.math.BigDecimal.ZERO) { acc, v -> acc + v }
                    setState { copy(scheduledPaymentsCount = active.size, scheduledPaymentsTotal = total?.setScale(2)?.toPlainString(), scheduledPreview = active.sortedBy { it.nextDueDate }.take(3)) }
                }
            }
            loadForecast?.let { fetch ->
                val zone = java.time.ZoneId.systemDefault()
                val period = currentState.period?.let { runCatching { java.time.YearMonth.parse(it) }.getOrNull() } ?: java.time.YearMonth.now(zone)
                (runCatching { fetch(period, zone, currentState.configuredIncome, currentState.configuredFrequency) }.getOrNull() as? AuthResult.Success)?.let { r ->
                    setState { copy(forecast = r.data) }
                }
            }
            loadCategoryShares?.let { fetch ->
                (runCatching { fetch() }.getOrNull() as? AuthResult.Success)?.let { r ->
                    setState { copy(categoryShares = r.data.items.sortedByDescending { it.percentage }.take(5)) }
                }
            }
            loadTip?.let { fetch ->
                (runCatching { fetch() }.getOrNull() as? AuthResult.Success)?.let { r ->
                    setState { copy(tip = r.data.items.firstOrNull()) }
                }
            }
        }
    }

    /** Siembra el estado con el resumen sin solicitud adicional; el detalle lo reemplaza al cargar. */
    fun seedFromBootstrap(summary: mx.nexum.app.financial.data.dto.BootstrapSummaryDto) {
        if (currentState.summary != null) return
        setState {
            copy(
                summary = FinancialSummaryResponse(
                    currency = summary.currency, period = summary.period, asOf = summary.asOf,
                    incomeExact = summary.income, expensesExact = summary.expenses,
                    savingsExact = summary.savings, netExact = summary.net
                ),
                period = summary.period, asOf = summary.asOf
            )
        }
    }

    private fun refreshStreak(activityRecordedNow: Boolean) {
        val useCase = getUserStreakUseCase ?: return
        launchSafely(
            onError = {
                setState { copy(streakLoading = false) }
            }
        ) {
            setState { copy(streakLoading = true) }
            val update = useCase.refresh(activityRecordedNow)
            setState { copy(streakLoading = false, streak = update.streak) }
            if (update.shouldCelebrate) {
                emitEffect(FinancialSummaryEffect.StreakLevelUp(update.streak.stage))
            }
        }
    }
}
