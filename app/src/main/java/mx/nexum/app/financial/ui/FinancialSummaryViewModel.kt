package mx.nexum.app.financial.ui

import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.domain.streak.GetUserStreakUseCase
import mx.nexum.app.financial.domain.streak.PiggyStage
import mx.nexum.app.financial.domain.streak.UserStreak

data class FinancialSummaryUiState(
    val summary: FinancialSummaryResponse? = null,
    val recentMovements: List<MovementOleada2Dto> = emptyList(),
    val streak: UserStreak? = null,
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
    private val loadRecentMovementsData: (suspend () -> AuthResult<List<MovementOleada2Dto>>)? = null
) : MviViewModel<FinancialSummaryUiState, FinancialSummaryIntent, FinancialSummaryEffect>(FinancialSummaryUiState()) {

    constructor(repository: FinancialRepository) : this(
        loadSummaryData = repository::getFinancialSummary,
        loadRecentMovementsData = { repository.getMovementsOleada2(limit = 5) }
    )

    constructor(
        repository: FinancialRepository,
        getUserStreakUseCase: GetUserStreakUseCase
    ) : this(
        loadSummaryData = repository::getFinancialSummary,
        getUserStreakUseCase = getUserStreakUseCase,
        loadRecentMovementsData = { repository.getMovementsOleada2(limit = 5) }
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
            when (val result = loadSummaryData()) {
                is AuthResult.Success -> {
                    setState { copy(isLoading = false, summary = result.data) }
                }
                is AuthResult.Failure -> {
                    setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            }

            loadRecentMovementsData?.let { fetchMovements ->
                when (val movementsResult = fetchMovements()) {
                    is AuthResult.Success -> {
                        setState { copy(recentMovements = movementsResult.data) }
                    }
                    else -> {}
                }
            }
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
