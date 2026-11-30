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
import java.util.Locale
import java.util.UUID

data class GoalsUiState(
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
    val isCommitting: Boolean = false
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
    data class UpdateContributionAmount(val amount: String) : GoalsIntent
    data class UpdateContributionAllocation(val goalId: String, val amount: String) : GoalsIntent
    data object PreviewContribution : GoalsIntent
    data object ConfirmContribution : GoalsIntent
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
    val refreshGoalDetail: suspend (String) -> AuthResult<GoalDto>,
    val refreshFinancialSummary: suspend () -> AuthResult<FinancialSummaryResponse>,
    val now: () -> Instant = { Instant.now() }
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
            refreshGoalDetail = { goalId -> repository.getGoalDetail(goalId) },
            refreshFinancialSummary = { repository.getFinancialSummary() }
        )
    }
}

internal object GoalContributionValidator {
    private val DECIMAL_PATTERN = Regex("^\\d+\\.\\d{2}$")

    fun cents(value: String): Long? {
        val trimmed = value.trim()
        if (!DECIMAL_PATTERN.matches(trimmed)) return null
        return runCatching {
            BigDecimal(trimmed).movePointRight(2).longValueExact()
        }.getOrNull()
    }

    fun validate(amount: String, allocations: List<GoalAllocationDto>): String? {
        val amountCents = cents(amount)
            ?: return "El monto debe ser un decimal exacto con dos cifras (ej. 0.00)."
        if (amountCents <= 0L) return "El monto debe ser mayor a cero."

        if (allocations.isEmpty() || allocations.size > 12) {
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
            is GoalsIntent.UpdateContributionAmount -> updateContributionAmount(intent.amount)
            is GoalsIntent.UpdateContributionAllocation -> updateContributionAllocation(intent.goalId, intent.amount)
            GoalsIntent.PreviewContribution -> previewContribution()
            GoalsIntent.ConfirmContribution -> confirmContribution()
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

    private fun createGoal(name: String, rawTarget: String, rawInitial: String, targetDate: String) {
        val targetVal = rawTarget.replace("$", "").trim().toDoubleOrNull() ?: 0.0
        if (name.isBlank() || targetVal <= 0.0) {
            setState { copy(errorMessage = "Nombre y monto objetivo válidos requeridos.") }
            return
        }

        val formattedTarget = String.format(Locale.US, "%.2f", targetVal)
        val initialVal = rawInitial.replace("$", "").trim().toDoubleOrNull() ?: 0.0
        val formattedInitial = String.format(Locale.US, "%.2f", initialVal)

        viewModelScope.launch {
            setState { copy(isCreating = true, errorMessage = null) }
            val request = CreateGoalOleada2Request(
                name = name,
                targetAmount = formattedTarget,
                currency = "MXN",
                targetDate = targetDate,
                initialSavedAmount = formattedInitial
            )
            val idempotencyKey = "android-goal-" + UUID.randomUUID().toString()
            when (val result = ports.createGoal(request, idempotencyKey)) {
                is AuthResult.Success -> {
                    setState { copy(isCreating = false) }
                    emitEffect(GoalsEffect.ShowToast("Meta creada con éxito."))
                    loadGoals()
                }
                is AuthResult.Failure -> {
                    setState { copy(isCreating = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun openContributionDialog(goalId: String?) {
        contributionIdempotencyKey = null
        val allocations = if (goalId == null) {
            currentState.goals.associate { it.id to "" }
        } else {
            mapOf(goalId to "")
        }
        setState {
            copy(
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
            val amount = currentState.contributionAmount.trim()
            val allocations = currentAllocations()
            val validationError = GoalContributionValidator.validate(amount, allocations)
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

            val amount = currentState.contributionAmount.trim()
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
                            contributionAmount = "",
                            contributionAllocations = emptyMap(),
                            contributionPreview = null,
                            contributionValidationError = null,
                            contributionError = null
                        )
                    }
                    emitEffect(GoalsEffect.ShowToast("Aportación confirmada."))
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
        allocations.map { it.goalId }.distinct().forEach { goalId ->
            ports.refreshGoalDetail(goalId)
        }
        ports.refreshFinancialSummary()
    }

    private fun currentAllocations(): List<GoalAllocationDto> =
        currentState.contributionAllocations
            .filterValues { it.isNotBlank() }
            .map { (goalId, amount) -> GoalAllocationDto(goalId.trim(), amount.trim()) }
}
