package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.ContributionDto
import mx.nexum.app.financial.data.dto.ContributionPreviewResponse
import mx.nexum.app.financial.data.dto.CreateGoalOleada2Request
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.data.dto.GoalAllocationDto
import mx.nexum.app.financial.data.dto.GoalDto
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import mx.nexum.app.financial.data.dto.GoalTotalsDto
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/** Fila del formulario de aportación a varias metas (goalId vacío = aún sin meta elegida). */
data class ContributionRow(val rowId: Int, val goalId: String = "", val amount: String = "")

data class GoalsUiState(
    val multiContribution: Boolean = false,
    val contributionRows: List<ContributionRow> = emptyList(),
    val goals: List<GoalOleada2Dto> = emptyList(),
    val totals: GoalTotalsDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isCreating: Boolean = false,
    val showContributionDialog: Boolean = false,
    val contributionAmount: String = "",
    val contributionAllocations: Map<String, String> = emptyMap(),
    val contributionPreview: ContributionPreviewResponse? = null,
    val contributionValidationError: String? = null,
    val contributionError: String? = null,
    val isPreviewing: Boolean = false,
    val isCommitting: Boolean = false,
    val isSubmitting: Boolean = false,
    val successCount: Int = 0,
    val formError: String? = null,
    val showHistory: Boolean = false,
    val historyLoading: Boolean = false,
    val historyError: String? = null,
    val contributions: List<ContributionDto> = emptyList(),
    val goalActionError: String? = null,
    val historyGoalId: String? = null,
    val historyNextCursor: String? = null,
    val historyLoadingMore: Boolean = false,
    val detailGoal: GoalOleada2Dto? = null,
    val goalDetailLoading: Boolean = false,
    val goalDetailError: String? = null,
    val contributionDetail: ContributionDto? = null,
    val contributionDetailLoading: Boolean = false,
    val contributionDetailError: String? = null
) : UiState {
    val canConfirmContribution: Boolean
        get() = contributionPreview?.canCommit == true &&
            contributionValidationError == null &&
            contributionError == null &&
            !isPreviewing &&
            !isCommitting
}

sealed interface GoalsIntent : UiIntent {
    data object LoadGoals : GoalsIntent
    data class CreateGoal(val name: String, val targetAmount: String, val initialSaved: String, val targetDate: String) : GoalsIntent
    data class OpenContributionDialog(val goalId: String? = null) : GoalsIntent
    data object CloseContributionDialog : GoalsIntent
    data object OpenMultiContributionDialog : GoalsIntent
    data object AddContributionRow : GoalsIntent
    data class RemoveContributionRow(val rowId: Int) : GoalsIntent
    data class SelectRowGoal(val rowId: Int, val goalId: String) : GoalsIntent
    data class UpdateRowAmount(val rowId: Int, val amount: String) : GoalsIntent
    data class UpdateContributionAmount(val amount: String) : GoalsIntent
    data class SelectContributionGoal(val goalId: String) : GoalsIntent
    data class UpdateContributionAllocation(val goalId: String, val amount: String) : GoalsIntent
    data object PreviewContribution : GoalsIntent
    data object ConfirmContribution : GoalsIntent
    data class DeleteGoal(val goalId: String) : GoalsIntent
    data class EditGoal(val goalId: String, val name: String, val targetAmount: String, val targetDate: String) : GoalsIntent
    data object OpenHistory : GoalsIntent
    data class OpenGoalDetail(val goalId: String) : GoalsIntent
    data class OpenGoalHistory(val goalId: String) : GoalsIntent
    data object CloseGoalDetail : GoalsIntent
    data object LoadMoreHistory : GoalsIntent
    data class OpenContributionDetail(val contributionId: String) : GoalsIntent
    data object CloseContributionDetail : GoalsIntent
    data object CloseHistory : GoalsIntent
    data class ReverseContribution(val contributionId: String, val reason: String) : GoalsIntent
}

@Suppress("unused")
sealed interface GoalsEffect : UiEffect {
    data class ShowToast(val message: String) : GoalsEffect
    data object ContributionCommitted : GoalsEffect
}

internal data class GoalsViewModelPorts(
    val loadGoals: suspend () -> AuthResult<List<GoalOleada2Dto>>,
    val createGoal: suspend (CreateGoalOleada2Request, String?) -> AuthResult<GoalOleada2Dto>,
    val previewContribution: suspend (String, String, List<GoalAllocationDto>) -> AuthResult<ContributionPreviewResponse>,
    val createContribution: suspend (String, String, List<GoalAllocationDto>, String, String?) -> AuthResult<ContributionDto>,
    val refreshGoalDetail: suspend (String) -> AuthResult<*>,
    val refreshFinancialSummary: suspend () -> AuthResult<FinancialSummaryResponse>,
    val now: () -> Instant = { Instant.now() },
    val deleteGoal: (suspend (String) -> AuthResult<Unit>)? = null,
    val updateGoal: (suspend (String, mx.nexum.app.financial.data.dto.GoalPatch, String?) -> AuthResult<GoalOleada2Dto>)? = null,
    val loadContributions: (suspend () -> AuthResult<mx.nexum.app.financial.data.dto.PageOfContributionResponse>)? = null,
    val loadContributionsPage: (suspend (goalId: String?, cursor: String?) -> AuthResult<mx.nexum.app.financial.data.dto.PageOfContributionResponse>)? = null,
    val loadGoalDetail: (suspend (String) -> AuthResult<GoalOleada2Dto>)? = null,
    val loadContributionDetail: (suspend (String) -> AuthResult<ContributionDto>)? = null,
    val reverseContribution: (suspend (String, String, String?) -> AuthResult<ContributionDto>)? = null
) {
    companion object {
        fun from(repository: FinancialRepository) = GoalsViewModelPorts(
            loadGoals = { repository.getGoalsOleada2() },
            createGoal = { request, key -> repository.createGoalOleada2(request, key) },
            previewContribution = { amount, currency, allocations ->
                repository.previewGoalContribution(amount, currency, allocations)
            },
            createContribution = { amount, currency, allocations, occurredAt, key ->
                repository.createGoalContribution(amount, currency, allocations, occurredAt, key)
            },
            refreshGoalDetail = { goalId -> repository.getGoalDetailOleada2(goalId) },
            refreshFinancialSummary = { repository.getFinancialSummary() },
            deleteGoal = { repository.deleteGoalOleada3(it) },
            updateGoal = { id, patch, ifMatch -> repository.updateGoal(id, patch, ifMatch) },
            loadContributions = { repository.getGoalContributions(limit = 50) },
            loadContributionsPage = { goalId, cursor -> repository.getGoalContributions(limit = 50, cursor = cursor, goalId = goalId) },
            loadGoalDetail = { repository.getGoalDetailOleada2(it) },
            loadContributionDetail = { repository.getGoalContributionDetail(it) },
            reverseContribution = { id, reason, key -> repository.reverseGoalContribution(id, reason, key) }
        )
    }
}

internal const val MAX_ALLOCATIONS = 12

internal object GoalContributionValidator {
    /** Importe ya normalizado: o un importe escrito por el usuario, que se interpreta con [MoneyInput]. */
    fun cents(value: String): Long? {
        val canonical = canonicalMoney(value) ?: return null
        return runCatching { BigDecimal(canonical).movePointRight(2).longValueExact() }.getOrNull()
    }

    fun validate(amount: String, allocations: List<GoalAllocationDto>): String? {
        val amountCents = cents(amount)
            ?: return (mx.nexum.app.core.ui.MoneyInput.parse(amount) as? mx.nexum.app.core.ui.MoneyParse.Invalid)?.message
                ?: "El monto no es válido."
        if (amountCents <= 0L) return "El monto debe ser mayor a cero."

        if (allocations.isEmpty()) return "Selecciona la meta de destino."
        if (allocations.size > 12) {
            return "Debes asignar entre 1 y 12 metas distintas."
        }
        if (allocations.any { it.goalId.isBlank() }) {
            return "Todas las asignaciones requieren una meta válida."
        }
        if (allocations.distinctBy { it.goalId }.size != allocations.size) {
            return "No se pueden repetir metas en una aportación."
        }

        var totalCents = 0L
        for (allocation in allocations) {
            val allocationCents = cents(allocation.amount)
                ?: return "Cada asignación debe ser un decimal exacto con dos cifras."
            if (allocationCents <= 0L) return "Cada asignación debe ser mayor a cero."
            totalCents += allocationCents
        }
        if (totalCents != amountCents) {
            return "La suma de asignaciones debe coincidir exactamente con el monto."
        }
        return null
    }
}

@Suppress("unused")
class GoalsViewModel internal constructor(
    private val ports: GoalsViewModelPorts
) : MviViewModel<GoalsUiState, GoalsIntent, GoalsEffect>(GoalsUiState()) {

    private var contributionIdempotencyKey: String? = null

    constructor(repository: FinancialRepository) : this(GoalsViewModelPorts.from(repository))

    init {
        onIntent(GoalsIntent.LoadGoals)
    }

    override fun onIntent(intent: GoalsIntent) {
        when (intent) {
            GoalsIntent.LoadGoals -> loadGoals()
            is GoalsIntent.CreateGoal -> createGoal(intent.name, intent.targetAmount, intent.initialSaved, intent.targetDate)
            is GoalsIntent.OpenContributionDialog -> openContributionDialog(intent.goalId)
            GoalsIntent.CloseContributionDialog -> closeContributionDialog()
            GoalsIntent.OpenMultiContributionDialog -> openContributionDialog(null, multi = true)
            GoalsIntent.AddContributionRow -> editRows { if (it.size < MAX_ALLOCATIONS) it + ContributionRow(nextRowId()) else it }
            is GoalsIntent.RemoveContributionRow -> editRows { rows -> rows.filterNot { it.rowId == intent.rowId } }
            is GoalsIntent.SelectRowGoal -> editRows { rows ->
                if (rows.any { it.rowId != intent.rowId && it.goalId == intent.goalId }) rows
                else rows.map { if (it.rowId == intent.rowId) it.copy(goalId = intent.goalId) else it }
            }
            is GoalsIntent.UpdateRowAmount -> editRows { rows -> rows.map { if (it.rowId == intent.rowId) it.copy(amount = intent.amount) else it } }
            is GoalsIntent.UpdateContributionAmount -> updateContributionAmount(intent.amount)
            is GoalsIntent.SelectContributionGoal -> selectContributionGoal(intent.goalId)
            is GoalsIntent.UpdateContributionAllocation -> updateContributionAllocation(intent.goalId, intent.amount)
            GoalsIntent.PreviewContribution -> previewContribution()
            GoalsIntent.ConfirmContribution -> confirmContribution()
            is GoalsIntent.DeleteGoal -> deleteGoal(intent.goalId)
            is GoalsIntent.EditGoal -> editGoal(intent.goalId, intent.name, intent.targetAmount, intent.targetDate)
            GoalsIntent.OpenHistory -> openHistory()
            is GoalsIntent.OpenGoalHistory -> openHistory(intent.goalId)
            GoalsIntent.CloseHistory -> setState { copy(showHistory = false, historyError = null, historyGoalId = null, historyNextCursor = null) }
            is GoalsIntent.OpenGoalDetail -> openGoalDetail(intent.goalId)
            GoalsIntent.CloseGoalDetail -> setState { copy(detailGoal = null, goalDetailError = null) }
            GoalsIntent.LoadMoreHistory -> loadMoreHistory()
            is GoalsIntent.OpenContributionDetail -> openContributionDetail(intent.contributionId)
            GoalsIntent.CloseContributionDetail -> setState { copy(contributionDetail = null, contributionDetailError = null) }
            is GoalsIntent.ReverseContribution -> reverseContribution(intent.contributionId, intent.reason)
        }
    }

    private fun loadGoals() {
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = "No fue posible cargar las metas."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            when (val result = ports.loadGoals()) {
                is AuthResult.Success -> {
                    setState { copy(isLoading = false, goals = result.data, totals = null) }
                }
                is AuthResult.Failure -> {
                    setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private val goalKeys = mutableMapOf<String, String>()
    private val reverseKeys = mutableMapOf<String, String>()

    /** Valida y normaliza la fecha objetivo sin sustituirla silenciosamente. */
    private fun validateTargetDate(raw: String): Pair<String?, String?> {
        val date = runCatching { java.time.LocalDate.parse(raw.trim()) }.getOrNull()
            ?: return null to "La fecha objetivo debe tener formato AAAA-MM-DD."
        if (date.isBefore(java.time.LocalDate.now())) return null to "La fecha objetivo no puede estar en el pasado."
        return date.toString() to null
    }

    private fun createGoal(name: String, rawTarget: String, rawInitial: String, targetDate: String) {
        if (currentState.isCreating) return
        val cleanName = name.trim()
        val target = canonicalMoney(rawTarget)
        val initial = if (rawInitial.isBlank()) "0.00" else canonicalMoney(rawInitial)
        val (date, dateError) = validateTargetDate(targetDate)
        val error = when {
            cleanName.isEmpty() || cleanName.length > 120 -> "El nombre debe tener entre 1 y 120 caracteres."
            target == null || target.toBigDecimal().signum() <= 0 -> "Ingresa un monto objetivo mayor a 0 con hasta dos decimales."
            initial == null -> "El ahorro inicial debe ser un monto válido con hasta dos decimales."
            initial.toBigDecimal() > target.toBigDecimal() -> "El ahorro inicial no puede superar el monto objetivo."
            dateError != null -> dateError
            else -> null
        }
        if (error != null) {
            setState { copy(formError = error) }
            return
        }

        viewModelScope.launch {
            setState { copy(isCreating = true, formError = null) }
            val request = CreateGoalOleada2Request(
                name = cleanName,
                targetAmount = target!!,
                currency = "MXN",
                targetDate = date!!,
                initialSavedAmount = initial!!
            )
            val signature = request.toString()
            val idempotencyKey = goalKeys.getOrPut(signature) { "android-goal-" + UUID.randomUUID().toString() }
            when (val result = ports.createGoal(request, idempotencyKey)) {
                is AuthResult.Success -> {
                    goalKeys.remove(signature)
                    setState { copy(isCreating = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.GOAL, "goals")
                    emitEffect(GoalsEffect.ShowToast("Meta creada."))
                    loadGoals()
                }
                is AuthResult.Failure -> {
                    setState { copy(isCreating = false, formError = result.error.message) }
                }
            }
        }
    }

    private fun editGoal(goalId: String, name: String, rawTarget: String, targetDate: String) {
        val update = ports.updateGoal ?: return
        if (currentState.isSubmitting) return
        val goal = currentState.goals.firstOrNull { it.id == goalId } ?: return
        val target = canonicalMoney(rawTarget)
        val dateText = targetDate.trim()
        val dateChanged = dateText != goal.targetDate.take(10)
        val (date, dateError) = if (dateChanged) validateTargetDate(dateText) else goal.targetDate.take(10) to null
        val error = when {
            name.isBlank() || name.trim().length > 120 -> "El nombre debe tener entre 1 y 120 caracteres."
            target == null || target.toBigDecimal().signum() <= 0 -> "Ingresa un monto objetivo mayor a 0 con hasta dos decimales."
            dateError != null -> dateError
            else -> null
        }
        if (error != null) {
            setState { copy(formError = error) }
            return
        }
        viewModelScope.launch {
            setState { copy(isSubmitting = true, formError = null) }
            val patch = mx.nexum.app.financial.data.dto.GoalPatch(
                name = name.trim(),
                targetAmount = target,
                targetDate = date
            )
            when (val result = update(goalId, patch, "\"v${goal.version}\"")) {
                is AuthResult.Success -> {
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.GOAL, "goals")
                    emitEffect(GoalsEffect.ShowToast("Meta actualizada."))
                    loadGoals()
                }
                is AuthResult.Failure -> {
                    setState { copy(isSubmitting = false, formError = result.error.message) }
                    loadGoals()
                }
            }
        }
    }

    private fun deleteGoal(goalId: String) {
        val delete = ports.deleteGoal ?: return
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true, formError = null) }
            when (val result = delete(goalId)) {
                is AuthResult.Success -> {
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.GOAL, "goals")
                    emitEffect(GoalsEffect.ShowToast("Meta eliminada."))
                    loadGoals()
                    ports.refreshFinancialSummary()
                }
                is AuthResult.Failure -> setState { copy(isSubmitting = false, formError = result.error.message) }
            }
        }
    }

    private fun openHistory(goalId: String? = null) {
        val pager = ports.loadContributionsPage
        val loader = ports.loadContributions
        if (pager == null && loader == null) return
        setState { copy(showHistory = true, historyLoading = true, historyError = null, historyGoalId = goalId, historyNextCursor = null, contributions = emptyList()) }
        viewModelScope.launch {
            val result = if (pager != null) pager(goalId, null) else loader!!.invoke()
            when (result) {
                is AuthResult.Success -> setState { copy(historyLoading = false, contributions = result.data.items, historyNextCursor = result.data.nextCursor) }
                is AuthResult.Failure -> setState { copy(historyLoading = false, historyError = result.error.message) }
            }
        }
    }

    private fun loadMoreHistory() {
        val pager = ports.loadContributionsPage ?: return
        val cursor = currentState.historyNextCursor ?: return
        if (currentState.historyLoadingMore || currentState.historyLoading) return
        val goalId = currentState.historyGoalId
        viewModelScope.launch {
            setState { copy(historyLoadingMore = true) }
            when (val result = pager(goalId, cursor)) {
                is AuthResult.Success -> if (currentState.historyGoalId == goalId) {
                    setState { copy(historyLoadingMore = false, contributions = (contributions + result.data.items).distinctBy { it.id }, historyNextCursor = result.data.nextCursor) }
                } else setState { copy(historyLoadingMore = false) }
                is AuthResult.Failure -> setState { copy(historyLoadingMore = false, historyError = result.error.message) }
            }
        }
    }

    /** detalle vigente de la meta; desde aquí se abre el historial filtrado por esa meta. */
    private fun openGoalDetail(goalId: String) {
        val loader = ports.loadGoalDetail ?: return
        if (currentState.goalDetailLoading) return
        viewModelScope.launch {
            setState { copy(goalDetailLoading = true, goalDetailError = null, detailGoal = goals.firstOrNull { it.id == goalId }) }
            when (val result = loader(goalId)) {
                is AuthResult.Success -> setState { copy(goalDetailLoading = false, detailGoal = result.data) }
                is AuthResult.Failure -> { setState { copy(goalDetailLoading = false, goalDetailError = result.error.message) } }
            }
        }
    }

    /** detalle de una aportación del historial. */
    private fun openContributionDetail(contributionId: String) {
        val loader = ports.loadContributionDetail ?: return
        if (currentState.contributionDetailLoading) return
        viewModelScope.launch {
            setState { copy(contributionDetailLoading = true, contributionDetailError = null, contributionDetail = contributions.firstOrNull { it.id == contributionId }) }
            when (val result = loader(contributionId)) {
                is AuthResult.Success -> setState { copy(contributionDetailLoading = false, contributionDetail = result.data) }
                is AuthResult.Failure -> setState { copy(contributionDetailLoading = false, contributionDetailError = result.error.message) }
            }
        }
    }

    private fun reverseContribution(contributionId: String, reason: String) {
        val reverse = ports.reverseContribution ?: return
        if (currentState.isSubmitting) return
        val cleanReason = reason.trim()
        if (cleanReason.length !in 3..200) {
            setState { copy(formError = "Indica un motivo de entre 3 y 200 caracteres.") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSubmitting = true, formError = null) }
            val signature = "$contributionId|$cleanReason"
            val key = reverseKeys.getOrPut(signature) { "android-rev-" + UUID.randomUUID().toString() }
            when (val result = reverse(contributionId, cleanReason, key)) {
                is AuthResult.Success -> {
                    reverseKeys.remove(signature)
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.GOAL, "goals")
                    emitEffect(GoalsEffect.ShowToast("Aportación revertida."))
                    (ports.loadContributionsPage?.invoke(currentState.historyGoalId, null) ?: ports.loadContributions?.invoke())?.let { r ->
                        if (r is AuthResult.Success) setState { copy(contributions = r.data.items, historyNextCursor = r.data.nextCursor, contributionDetail = null) }
                    }
                    loadGoals()
                    ports.refreshFinancialSummary()
                }
                is AuthResult.Failure -> setState { copy(isSubmitting = false, formError = result.error.message) }
            }
        }
    }

    private fun openContributionDialog(goalId: String?, multi: Boolean = false) {
        contributionIdempotencyKey = null
        val allocations = if (goalId == null) emptyMap() else mapOf(goalId to "")
        rowCounter = 0
        setState {
            copy(
                multiContribution = multi,
                contributionRows = if (multi) listOf(ContributionRow(nextRowId()), ContributionRow(nextRowId())) else emptyList(),
                showContributionDialog = true,
                contributionAmount = "",
                contributionAllocations = allocations,
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null,
                isPreviewing = false,
                isCommitting = false
            )
        }
    }

    private fun closeContributionDialog() {
        contributionIdempotencyKey = null
        setState {
            copy(
                multiContribution = false,
                contributionRows = emptyList(),
                showContributionDialog = false,
                contributionAmount = "",
                contributionAllocations = emptyMap(),
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null,
                isPreviewing = false,
                isCommitting = false
            )
        }
    }

    private fun updateContributionAmount(amount: String) {
        contributionIdempotencyKey = null
        setState {
            copy(
                contributionAmount = amount,
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null
            )
        }
    }

    private var rowCounter = 0
    private fun nextRowId(): Int = rowCounter++

    /** Edita las filas y deriva monto total y asignaciones; cualquier cambio invalida la vista previa y la clave. */
    private fun editRows(transform: (List<ContributionRow>) -> List<ContributionRow>) {
        contributionIdempotencyKey = null
        setState {
            val rows = transform(contributionRows)
            val filled = rows.filter { it.goalId.isNotBlank() && it.amount.isNotBlank() }
            val cents = filled.map { GoalContributionValidator.cents(it.amount) }
            val total = if (cents.isNotEmpty() && cents.all { it != null && it > 0 }) {
                java.math.BigDecimal.valueOf(cents.sumOf { it!! }, 2).toPlainString()
            } else ""
            copy(
                contributionRows = rows,
                contributionAmount = total,
                contributionAllocations = filled.associate { it.goalId to it.amount },
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null
            )
        }
    }

    private fun selectContributionGoal(goalId: String) {
        contributionIdempotencyKey = null
        setState {
            copy(
                contributionAllocations = mapOf(goalId to ""),
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null
            )
        }
    }

    private fun updateContributionAllocation(goalId: String, amount: String) {
        contributionIdempotencyKey = null
        setState {
            copy(
                contributionAllocations = contributionAllocations + (goalId to amount),
                contributionPreview = null,
                contributionValidationError = null,
                contributionError = null
            )
        }
    }

    private fun previewContribution() {
        if (currentState.isPreviewing || currentState.isCommitting) return
        launchSafely(
            onError = {
                setState {
                    copy(
                        isPreviewing = false,
                        contributionPreview = null,
                        contributionError = "No fue posible previsualizar la aportación."
                    )
                }
            }
        ) {
            val amount = canonicalMoney(currentState.contributionAmount) ?: currentState.contributionAmount.trim()
            val allocations = currentAllocations()
            val rowsError = if (currentState.multiContribution && currentState.contributionRows.any {
                    it.goalId.isBlank() || GoalContributionValidator.cents(it.amount).let { c -> c == null || c <= 0L }
                }) "Cada fila necesita una meta y un importe válido mayor a cero (o quita la fila)." else null
            val validationError = rowsError ?: GoalContributionValidator.validate(amount, allocations)
            if (validationError != null) {
                setState {
                    copy(
                        contributionPreview = null,
                        contributionValidationError = validationError,
                        contributionError = null,
                        isPreviewing = false
                    )
                }
                return@launchSafely
            }

            if (contributionIdempotencyKey == null) {
                contributionIdempotencyKey = UUID.randomUUID().toString()
            }
            setState { copy(isPreviewing = true, contributionValidationError = null, contributionError = null) }
            when (val result = ports.previewContribution(amount, "MXN", allocations)) {
                is AuthResult.Success -> {
                    setState { copy(isPreviewing = false, contributionPreview = result.data) }
                }
                is AuthResult.Failure -> {
                    setState {
                        copy(
                            isPreviewing = false,
                            contributionPreview = null,
                            contributionError = result.error.message
                        )
                    }
                }
            }
        }
    }

    private fun confirmContribution() {
        if (currentState.isCommitting) return // doble pulsación: una sola aportación en vuelo
        launchSafely(
            onError = {
                setState {
                    copy(
                        isCommitting = false,
                        contributionError = "No fue posible confirmar la aportación."
                    )
                }
            }
        ) {
            val preview = currentState.contributionPreview
            val idempotencyKey = contributionIdempotencyKey
            if (preview?.canCommit != true || idempotencyKey == null || currentState.contributionValidationError != null) {
                setState { copy(contributionError = "La aportación requiere una previsualización válida.") }
                return@launchSafely
            }

            val amount = canonicalMoney(currentState.contributionAmount) ?: currentState.contributionAmount.trim()
            val allocations = currentAllocations()
            setState { copy(isCommitting = true, contributionError = null) }
            when (
                val result = ports.createContribution(
                    amount,
                    "MXN",
                    allocations,
                    ports.now().toString(),
                    idempotencyKey
                )
            ) {
                is AuthResult.Success -> {
                    contributionIdempotencyKey = null
                    setState {
                        copy(
                            isCommitting = false,
                            showContributionDialog = false,
                            multiContribution = false,
                            contributionRows = emptyList(),
                            contributionAmount = "",
                            contributionAllocations = emptyMap(),
                            contributionPreview = null,
                            contributionValidationError = null,
                            contributionError = null
                        )
                    }
                    emitEffect(GoalsEffect.ShowToast("Aportación confirmada."))
                    FinancialMutationBus.publish(MutationKind.CONTRIBUTION, "goals")
                    emitEffect(GoalsEffect.ContributionCommitted)
                    refreshAfterCommit(allocations)
                }
                is AuthResult.Failure -> {
                    setState {
                        copy(
                            isCommitting = false,
                            contributionError = result.error.message
                        )
                    }
                }
            }
        }
    }

    private suspend fun refreshAfterCommit(allocations: List<GoalAllocationDto>) {
        when (val goals = ports.loadGoals()) {
            is AuthResult.Success -> setState { copy(goals = goals.data, isLoading = false) }
            is AuthResult.Failure -> Unit
        }
        allocations.map { it.goalId }.distinct().forEach { goalId -> ports.refreshGoalDetail(goalId) }
        ports.refreshFinancialSummary()
    }

    private fun currentAllocations(): List<GoalAllocationDto> {
        val selected = currentState.contributionAllocations
        val total = canonicalMoney(currentState.contributionAmount)
        // Una sola meta sin asignación explícita recibe el monto total (flujo con selector de meta).
        if (selected.size == 1 && selected.values.single().isBlank()) {
            val goalId = selected.keys.single().trim()
            return listOf(GoalAllocationDto(goalId, total ?: currentState.contributionAmount.trim()))
        }
        return selected
            .filterValues { it.isNotBlank() }
            .map { (goalId, amount) -> GoalAllocationDto(goalId.trim(), canonicalMoney(amount) ?: amount.trim()) }
    }
}
