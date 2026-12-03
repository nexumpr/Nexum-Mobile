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
import mx.nexum.app.financial.data.dto.MovementPatchRequest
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
    /** Filtros de rango (AAAA-MM-DD, zona del dispositivo) que se envían como from/to RFC3339. */
    val fromDate: String = "",
    val toDate: String = "",
    val rangeError: String? = null,
    /** Compromisos recurrentes del periodo actual, con su estado Programado/Registrado. */
    val commitments: List<mx.nexum.app.financial.domain.forecast.Commitment> = emptyList(),
    val payingRuleId: String? = null,
    val detail: MovementOleada2Dto? = null,
    val detailEtag: String? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null,
    val editConflict: String? = null,
    val successCount: Int = 0,
    val errorMessage: String? = null
) : UiState

sealed interface MovementsListIntent : UiIntent {
    data object LoadMovements : MovementsListIntent
    data class CreateMovement(
        val description: String,
        val amount: String,
        val categoryId: String,
        val type: String,
        /** Día del movimiento; null = ahora. Nunca futuro. */
        val date: java.time.LocalDate? = null
    ) : MovementsListIntent

    data object RetryCreateMovement : MovementsListIntent
    data object LoadMore : MovementsListIntent
    data class FilterChanged(val type: String?) : MovementsListIntent
    data class DeleteMovement(val movementId: String) : MovementsListIntent
    data class RangeChanged(val from: String, val to: String) : MovementsListIntent
    data class OpenDetail(val movementId: String) : MovementsListIntent
    data object CloseDetail : MovementsListIntent
    /** Registro de pago tras confirmación humana: el monto lo confirma la persona. */
    data class PayCommitment(val ruleId: String, val dueDate: String, val amount: String) : MovementsListIntent
    data class EditMovement(val categoryId: String, val description: String, val occurredDate: String) : MovementsListIntent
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
    val loadMovementsPage: (suspend (type: String?, cursor: String?, from: String?, to: String?) -> AuthResult<mx.nexum.app.financial.data.MovementsPage>)? = null,
    val loadDetail: (suspend (String) -> AuthResult<mx.nexum.app.financial.data.MovementDetail>)? = null,
    val updateMovement: (suspend (String, String, MovementPatchRequest) -> AuthResult<MovementOleada2Dto>)? = null,
    val loadCommitments: (suspend () -> AuthResult<mx.nexum.app.financial.domain.forecast.PeriodForecast>)? = null,
    val payCommitment: (suspend (ruleId: String, paidAt: String, amount: String, key: String) -> AuthResult<MovementOleada2Dto>)? = null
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
            loadMovementsPage = { type, cursor, from, to -> repository.getMovementsPage(limit = 50, cursor = cursor, type = type, from = from, to = to) },
            loadDetail = { repository.getMovementDetailOleada2(it) },
            updateMovement = { id, ifMatch, patch -> repository.updateMovementOleada2(id, ifMatch, patch) },
            loadCommitments = {
                mx.nexum.app.financial.domain.forecast.PeriodForecastEngine.load(
                    repository, java.time.YearMonth.now(java.time.ZoneId.systemDefault()), java.time.ZoneId.systemDefault(), null, null
                )
            },
            payCommitment = { ruleId, paidAt, amount, key -> repository.recordRecurringPaymentPaymentOleada3(ruleId, paidAt, amount, "MXN", key) }
        )
    }
}

@Suppress("unused")
class MovementsListViewModel internal constructor(
    private val ports: MovementsListPorts
) : MviViewModel<MovementsListUiState, MovementsListIntent, MovementsListEffect>(MovementsListUiState()) {

    constructor(repository: FinancialRepository) : this(MovementsListPorts.from(repository))

    private var pendingDraft: MovementDraft? = null
    /** Se incrementa con cada cambio de filtro: las respuestas de un filtro anterior se descartan. */
    private var generation = 0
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
                generation++
                setState { copy(typeFilter = intent.type, movements = emptyList(), nextCursor = null) }
                loadMovements()
            }
            is MovementsListIntent.RangeChanged -> applyRange(intent.from, intent.to)
            is MovementsListIntent.OpenDetail -> openDetail(intent.movementId)
            is MovementsListIntent.PayCommitment -> payCommitment(intent)
            MovementsListIntent.CloseDetail -> setState { copy(detail = null, detailEtag = null, detailError = null, editConflict = null) }
            is MovementsListIntent.EditMovement -> editMovement(intent)
        }
    }

    private fun rangeToRfc3339(date: String, endOfDay: Boolean): String? {
        if (date.isBlank()) return null
        val day = runCatching { java.time.LocalDate.parse(date.trim()) }.getOrNull() ?: return null
        val zone = java.time.ZoneId.systemDefault()
        val instant = if (endOfDay) day.plusDays(1).atStartOfDay(zone).toInstant().minusSeconds(1) else day.atStartOfDay(zone).toInstant()
        return instant.toString()
    }

    private fun applyRange(from: String, to: String) {
        val fromOk = from.isBlank() || rangeToRfc3339(from, false) != null
        val toOk = to.isBlank() || rangeToRfc3339(to, true) != null
        val error = when {
            !fromOk || !toOk -> "Usa fechas con formato AAAA-MM-DD."
            from.isNotBlank() && to.isNotBlank() && from.trim() > to.trim() -> "La fecha inicial no puede ser posterior a la final."
            else -> null
        }
        generation++
        setState { copy(fromDate = from, toDate = to, rangeError = error, movements = if (error == null) emptyList() else movements, nextCursor = if (error == null) null else nextCursor) }
        if (error == null) loadMovements()
    }

    private fun loadMovements() {
        val gen = generation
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
                val from = rangeToRfc3339(currentState.fromDate, false)
                val to = rangeToRfc3339(currentState.toDate, true)
                when (val result = pager(filter, null, from, to)) {
                    is AuthResult.Success -> if (gen == generation) {
                        setState { copy(isLoading = false, movements = result.data.items, nextCursor = result.data.nextCursor) }
                    }
                    is AuthResult.Failure -> if (gen == generation) setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            } else when (val result = ports.loadMovements()) {
                is AuthResult.Success -> setState { copy(isLoading = false, movements = result.data, nextCursor = null) }
                is AuthResult.Failure -> setState { copy(isLoading = false, errorMessage = result.error.message) }
            }
            ports.loadCommitments?.let { fetch ->
                (runCatching { fetch() }.getOrNull() as? AuthResult.Success)?.let { r -> setState { copy(commitments = r.data.commitments) } }
            }
            when (val result = ports.loadCategories()) {
                is AuthResult.Success -> setState { copy(categories = result.data.filter { it.isActive }) }
                is AuthResult.Failure -> setState { copy(errorMessage = result.error.message) }
            }
        }
    }

    private val payKeys = mutableMapOf<String, String>()

    private fun payCommitment(intent: MovementsListIntent.PayCommitment) {
        val pay = ports.payCommitment ?: return
        if (currentState.payingRuleId != null) return
        val amount = canonicalMoney(intent.amount)
        if (amount == null || amount.toBigDecimal().signum() <= 0) {
            setState { copy(errorMessage = "El monto del pago no es válido.") }
            return
        }
        val signature = "${intent.ruleId}|${intent.dueDate}|$amount"
        val key = payKeys.getOrPut(signature) { "android-commit-" + UUID.randomUUID().toString() }
        viewModelScope.launch {
            setState { copy(payingRuleId = intent.ruleId, errorMessage = null) }
            val zone = java.time.ZoneId.systemDefault()
            val paidAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString()
            when (val result = pay(intent.ruleId, paidAt, amount, key)) {
                is AuthResult.Success -> {
                    payKeys.remove(signature)
                    setState { copy(payingRuleId = null) }
                    emitEffect(MovementsListEffect.ShowToast("Pago registrado."))
                    FinancialMutationBus.publish(MutationKind.RECURRING_PAYMENT, "movements")
                    loadMovements()
                }
                is AuthResult.Failure -> setState { copy(payingRuleId = null, errorMessage = result.error.message) }
            }
        }
    }

    private fun loadMore() {
        val cursor = currentState.nextCursor ?: return
        val pager = ports.loadMovementsPage ?: return
        if (currentState.isLoadingMore || currentState.isLoading) return
        val gen = generation
        val filter = currentState.typeFilter
        val from = rangeToRfc3339(currentState.fromDate, false)
        val to = rangeToRfc3339(currentState.toDate, true)
        viewModelScope.launch {
            setState { copy(isLoadingMore = true) }
            when (val result = pager(filter, cursor, from, to)) {
                is AuthResult.Success -> if (gen == generation) {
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

    private fun openDetail(movementId: String) {
        val loader = ports.loadDetail ?: return
        if (currentState.detailLoading) return
        viewModelScope.launch {
            setState { copy(detailLoading = true, detailError = null, editConflict = null, detail = movements.firstOrNull { it.id == movementId }, detailEtag = null) }
            when (val result = loader(movementId)) {
                is AuthResult.Success -> setState { copy(detailLoading = false, detail = result.data.movement, detailEtag = result.data.etag) }
                is AuthResult.Failure -> setState { copy(detailLoading = false, detailError = result.error.message) }
            }
        }
    }

    /** solo categoryId, description y occurredAt; If-Match con el ETag del detalle; 412 recarga y exige confirmación. */
    private fun editMovement(intent: MovementsListIntent.EditMovement) {
        val updater = ports.updateMovement ?: return
        val current = currentState.detail ?: return
        if (currentState.isSaving) return
        val description = intent.description.trim()
        val etag = currentState.detailEtag
        val occurred = if (intent.occurredDate.isBlank() || intent.occurredDate.trim() == current.occurredAt.take(10)) current.occurredAt
        else rangeToRfc3339(intent.occurredDate, false)
        val error = when {
            description.isEmpty() || description.length > 120 -> "La descripción debe tener entre 1 y 120 caracteres."
            currentState.categories.isNotEmpty() && currentState.categories.none { it.id == intent.categoryId } -> "Elige una categoría del catálogo."
            occurred == null -> "Usa una fecha con formato AAAA-MM-DD."
            etag.isNullOrBlank() -> "No fue posible obtener la versión vigente del movimiento. Cierra y vuelve a abrirlo."
            else -> null
        }
        if (error != null) {
            setState { copy(detailError = error) }
            return
        }
        val patch = MovementPatchRequest(
            categoryId = intent.categoryId.takeIf { it != current.categoryId },
            description = description.takeIf { it != current.description },
            occurredAt = occurred.takeIf { it != current.occurredAt }
        )
        if (patch.categoryId == null && patch.description == null && patch.occurredAt == null) {
            setState { copy(detailError = "No hay cambios que guardar.") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSaving = true, detailError = null, editConflict = null) }
            when (val result = updater(current.id, etag!!, patch)) {
                is AuthResult.Success -> {
                    setState { copy(isSaving = false, detail = result.data, detailEtag = "\"v${result.data.version}\"", successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.MOVEMENT, "movements")
                    emitEffect(MovementsListEffect.ShowToast("Movimiento actualizado."))
                    loadMovements()
                }
                is AuthResult.Failure -> {
                    if (result.error.kind == mx.nexum.app.auth.data.AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                        setState { copy(isSaving = false) }
                        val reload = ports.loadDetail?.invoke(current.id)
                        if (reload is AuthResult.Success) {
                            setState { copy(detail = reload.data.movement, detailEtag = reload.data.etag, editConflict = "El movimiento cambió en el servidor. Se cargó la versión actual; revisa los datos y confirma de nuevo.") }
                        } else {
                            setState { copy(detailError = result.error.message) }
                        }
                    } else {
                        setState { copy(isSaving = false, detailError = result.error.message) }
                    }
                }
            }
        }
    }

    /** Hoy o sin fecha: instante actual; día pasado: mediodía local de ese día, en UTC (RFC 3339). */
    private fun occurredAtFor(date: java.time.LocalDate?): String {
        val now = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
        val zone = java.time.ZoneId.systemDefault()
        if (date == null || !date.isBefore(java.time.LocalDate.now(zone))) return now.toString()
        return date.atTime(12, 0).atZone(zone).toInstant().toString()
    }

    private fun createMovement(intent: MovementsListIntent.CreateMovement) {
        val draft = MovementDraft(
            description = intent.description.trim(),
            amount = canonicalMoney(intent.amount) ?: intent.amount.trim(),
            categoryId = intent.categoryId,
            type = intent.type,
            occurredAt = occurredAtFor(intent.date)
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
                    FinancialMutationBus.publish(MutationKind.MOVEMENT, "movements")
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
                    FinancialMutationBus.publish(MutationKind.MOVEMENT, "movements")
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
