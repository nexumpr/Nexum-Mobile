package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.CategoryDto
import mx.nexum.app.financial.data.dto.CreateMovementOleada2Request
import mx.nexum.app.financial.data.dto.DashboardResponse
import mx.nexum.app.financial.data.dto.FinancialSummaryOleada3Dto
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.data.dto.PageOfInsightResponse
import java.util.UUID

data class MovementsListUiState(
    val movements: List<MovementOleada2Dto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) : UiState

sealed interface MovementsListIntent : UiIntent {
    data object LoadMovements : MovementsListIntent
    data class CreateMovement(
        val description: String,
        val amount: String,
        val categoryId: String,
        val type: String
    ) : MovementsListIntent

    data object RetryCreateMovement : MovementsListIntent
    data class DeleteMovement(val movementId: String) : MovementsListIntent
}

@Suppress("unused")
sealed interface MovementsListEffect : UiEffect {
    data class ShowToast(val message: String) : MovementsListEffect
}

internal data class MovementsListPorts(
    val loadMovements: suspend () -> AuthResult<List<MovementOleada2Dto>>,
    val loadCategories: suspend () -> AuthResult<List<CategoryDto>>,
    val createMovement: suspend (CreateMovementOleada2Request, String) -> AuthResult<MovementOleada2Dto>,
    val deleteMovement: suspend (String) -> AuthResult<Unit>,
    val refreshSummary: suspend () -> AuthResult<FinancialSummaryOleada3Dto>,
    val refreshInsights: suspend () -> AuthResult<PageOfInsightResponse>,
    val refreshDashboard: suspend () -> AuthResult<DashboardResponse>,
    val newIdempotencyKey: () -> String = { "android-mov-" + UUID.randomUUID().toString() }
) {
    companion object {
        fun from(repository: FinancialRepository): MovementsListPorts = MovementsListPorts(
            loadMovements = { repository.getMovementsOleada2() },
            loadCategories = { repository.getCategories() },
            createMovement = { request, key -> repository.createMovementOleada2(request, key) },
            deleteMovement = { repository.deleteMovementOleada2(it) },
            refreshSummary = { repository.getFinancialSummaryOleada3(null) },
            refreshInsights = { repository.getInsights(null) },
            refreshDashboard = { repository.getDashboard(null) },
            newIdempotencyKey = { "android-mov-" + UUID.randomUUID().toString() }
        )
    }
}

@Suppress("unused")
class MovementsListViewModel internal constructor(
    private val ports: MovementsListPorts
) : MviViewModel<MovementsListUiState, MovementsListIntent, MovementsListEffect>(MovementsListUiState()) {

    constructor(repository: FinancialRepository) : this(MovementsListPorts.from(repository))

    private var pendingDraft: MovementDraft? = null
    private var idempotencyKey: String? = null

    init {
        onIntent(MovementsListIntent.LoadMovements)
    }

    override fun onIntent(intent: MovementsListIntent) {
        when (intent) {
            MovementsListIntent.LoadMovements -> loadMovements()
            is MovementsListIntent.CreateMovement -> createMovement(intent)
            MovementsListIntent.RetryCreateMovement -> pendingDraft?.let { createMovement(it) }
            is MovementsListIntent.DeleteMovement -> deleteMovement(intent.movementId)
        }
    }

    private fun loadMovements() {
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = "No fue posible cargar los movimientos."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            when (val result = ports.loadMovements()) {
                is AuthResult.Success -> setState { copy(isLoading = false, movements = result.data) }
                is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
            }
            when (val result = ports.loadCategories()) {
                is AuthResult.Success -> setState { copy(categories = result.data.filter { it.isActive }) }
                is AuthResult.Failure -> setState { copy(errorMessage = result.error.message) }
            }
        }
    }

    private fun createMovement(intent: MovementsListIntent.CreateMovement) {
        createMovement(
            MovementDraft(
                description = intent.description.trim(),
                amount = intent.amount.trim(),
                categoryId = intent.categoryId,
                type = intent.type,
                occurredAt = java.time.Instant.now().toString()
            )
        )
    }

    private fun createMovement(draft: MovementDraft) {
        if (currentState.isSaving) return
        val errors = MovementInputValidator.validateAll(
            draft.description,
            draft.amount,
            draft.categoryId,
            draft.type,
            draft.occurredAt,
            currentState.categories
        )
        if (errors.isNotEmpty()) {
            setState { copy(errorMessage = errors.values.first()) }
            return
        }

        pendingDraft = draft
        if (idempotencyKey == null) idempotencyKey = ports.newIdempotencyKey()
        val key = idempotencyKey.orEmpty()
        val request = CreateMovementOleada2Request(
            type = draft.type,
            amount = draft.amount,
            currency = "MXN",
            categoryId = draft.categoryId,
            description = draft.description,
            occurredAt = draft.occurredAt
        )

        viewModelScope.launch {
            setState { copy(isSaving = true, errorMessage = null) }
            when (val result = ports.createMovement(request, key)) {
                is AuthResult.Success -> {
                    idempotencyKey = null
                    pendingDraft = null
                    setState { copy(isSaving = false) }
                    emitEffect(MovementsListEffect.ShowToast("Movimiento registrado en servidor."))
                    loadMovements()
                    ports.refreshSummary()
                    ports.refreshInsights()
                    ports.refreshDashboard()
                }

                is AuthResult.Failure -> {
                    setState { copy(isSaving = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun deleteMovement(movementId: String) {
        viewModelScope.launch {
            when (val result = ports.deleteMovement(movementId)) {
                is AuthResult.Success -> {
                    emitEffect(MovementsListEffect.ShowToast("Movimiento eliminado exitosamente."))
                    loadMovements()
                }

                is AuthResult.Failure -> {
                    setState { copy(errorMessage = result.error.message) }
                }
            }
        }
    }
}
