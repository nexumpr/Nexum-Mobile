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
    val isLoadingMore: Boolean = false,
    val nextCursor: String? = null,
    val typeFilter: String? = null,
    val successCount: Int = 0,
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
    data object LoadMore : MovementsListIntent
    data class FilterChanged(val type: String?) : MovementsListIntent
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
    val newIdempotencyKey: () -> String = { "android-mov-" + UUID.randomUUID().toString() },
    val loadMovementsPage: (suspend (type: String?, cursor: String?) -> AuthResult<mx.nexum.app.financial.data.MovementsPage>)? = null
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
            newIdempotencyKey = { "android-mov-" + UUID.randomUUID().toString() },
            loadMovementsPage = { type, cursor -> repository.getMovementsPage(limit = 50, cursor = cursor, type = type) }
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
            MovementsListIntent.LoadMore -> loadMore()
            is MovementsListIntent.FilterChanged -> {
                setState { copy(typeFilter = intent.type, movements = emptyList(), nextCursor = null) }
                loadMovements()
            }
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
            val pager = ports.loadMovementsPage
            if (pager != null) {
                val filter = currentState.typeFilter
                when (val result = pager(filter, null)) {
                    is AuthResult.Success -> if (currentState.typeFilter == filter) {
                        setState { copy(isLoading = false, movements = result.data.items, nextCursor = result.data.nextCursor) }
                    }
                    is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            } else when (val result = ports.loadMovements()) {
                is AuthResult.Success -> setState { copy(isLoading = false, movements = result.data, nextCursor = null) }
                is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
            }
            when (val result = ports.loadCategories()) {
                is AuthResult.Success -> setState { copy(categories = result.data.filter { it.isActive }) }
                is AuthResult.Failure -> setState { copy(errorMessage = result.error.message) }
            }
        }
    }

    private fun loadMore() {
        val cursor = currentState.nextCursor ?: return
        val pager = ports.loadMovementsPage ?: return
        if (currentState.isLoadingMore || currentState.isLoading) return
        val filter = currentState.typeFilter
        viewModelScope.launch {
            setState { copy(isLoadingMore = true) }
            when (val result = pager(filter, cursor)) {
                is AuthResult.Success -> if (currentState.typeFilter == filter) {
                    setState {
                        copy(
                            isLoadingMore = false,
                            movements = (movements + result.data.items).distinctBy { it.id },
                            nextCursor = result.data.nextCursor
                        )
                    }
                } else setState { copy(isLoadingMore = false) }
                is AuthResult.Failure -> setState { copy(isLoadingMore = false, errorMessage = result.error.message) }
            }
        }
    }

    private fun createMovement(intent: MovementsListIntent.CreateMovement) {
        val draft = MovementDraft(
            description = intent.description.trim(),
            amount = canonicalMoney(intent.amount) ?: intent.amount.trim(),
            categoryId = intent.categoryId,
            type = intent.type,
            occurredAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString()
        )
        // Reintento de la misma intención: conserva fecha y clave para que el servidor lo trate como replay.
        val previous = pendingDraft
        createMovement(if (previous != null && previous.copy(occurredAt = draft.occurredAt) == draft) previous else draft)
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

        // Misma intención (mismo payload) => misma clave; una intención distinta exige clave nueva.
        if (pendingDraft?.copy(occurredAt = draft.occurredAt) != draft) idempotencyKey = null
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
                    setState { copy(isSaving = false, successCount = successCount + 1) }
                    emitEffect(MovementsListEffect.ShowToast("Movimiento registrado."))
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
        if (currentState.isSaving) return
        viewModelScope.launch {
            setState { copy(isSaving = true, errorMessage = null) }
            when (val result = ports.deleteMovement(movementId)) {
                is AuthResult.Success -> {
                    setState { copy(isSaving = false, successCount = successCount + 1) }
                    emitEffect(MovementsListEffect.ShowToast("Movimiento eliminado."))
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
}
