package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.BudgetDto
import mx.nexum.app.financial.data.dto.BudgetReplaceItemDto
import mx.nexum.app.financial.data.dto.BudgetUsageDto

data class BudgetsUiState(
    val period: String = "2026-11",
    val budgetItems: List<BudgetDto> = emptyList(),
    val budgetUsageItems: List<BudgetUsageDto> = emptyList(),
    val etag: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val conflictMessage: String? = null
) : UiState

sealed interface BudgetsIntent : UiIntent {
    data object LoadBudgets : BudgetsIntent
    data class PeriodChanged(val period: String) : BudgetsIntent
    data class SaveBudget(val categoryId: String, val limitAmount: String) : BudgetsIntent
}

@Suppress("unused")
sealed interface BudgetsEffect : UiEffect {
    data class ShowToast(val message: String) : BudgetsEffect
}

@Suppress("unused")
class BudgetsViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<BudgetsUiState, BudgetsIntent, BudgetsEffect>(BudgetsUiState()) {

    var isLoaded = false
        private set

    override fun onIntent(intent: BudgetsIntent) {
        when (intent) {
            BudgetsIntent.LoadBudgets -> loadBudgets()
            is BudgetsIntent.PeriodChanged -> {
                if (!isValidPeriod(intent.period)) {
                    setState { copy(errorMessage = "El periodo debe tener formato YYYY-MM.") }
                    return
                }
                setState {
                    copy(
                        period = intent.period,
                        budgetItems = emptyList(),
                        budgetUsageItems = emptyList(),
                        etag = null,
                        conflictMessage = null
                    )
                }
                loadBudgets()
            }
            is BudgetsIntent.SaveBudget -> saveBudget(intent.categoryId, intent.limitAmount)
        }
    }

    fun loadBudgets() {
        isLoaded = true
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            val usageResult = financialRepository.getBudgetUsage(currentState.period)
            val usageItems = (usageResult as? AuthResult.Success)?.data?.items ?: emptyList()
            val items = mutableListOf<BudgetDto>()
            var etag: String? = null
            var cursor: String? = null
            val visited = mutableSetOf<String>()
            var loadError: String? = (usageResult as? AuthResult.Failure)?.error?.message

            while (loadError == null) {
                when (val result = financialRepository.getBudgets(limit = 100, cursor = cursor, period = currentState.period)) {
                    is AuthResult.Success -> {
                        items.addAll(result.data.first.items)
                        if (etag == null) etag = result.data.second?.takeIf { it.isNotBlank() }
                        val next = result.data.first.nextCursor
                        if (next == null || !visited.add(next)) break
                        cursor = next
                    }
                    is AuthResult.Failure -> loadError = result.error.message
                }
            }

            setState {
                copy(
                    isLoading = false,
                    budgetItems = items,
                    budgetUsageItems = usageItems,
                    etag = etag,
                    errorMessage = loadError
                )
            }
        }
    }

    private fun saveBudget(categoryId: String, limitAmount: String) {
        viewModelScope.launch {
            val currentEtag = currentState.etag
            if (currentEtag.isNullOrBlank()) {
                loadBudgets()
                setState { copy(conflictMessage = "Se cargó la versión vigente. Confirma tu edición para guardar.") }
                return@launch
            }

            setState { copy(isLoading = true, errorMessage = null) }
            val normalizedCategory = categoryId.ifBlank { "otros" }
            val updatedItems = currentState.budgetItems.toMutableList()
            val index = updatedItems.indexOfFirst { it.categoryId == normalizedCategory }
            val replacementItem = if (index >= 0) {
                val previous = updatedItems[index]
                previous.copy(limitAmount = limitAmount)
            } else {
                BudgetDto(
                    categoryId = normalizedCategory,
                    period = currentState.period,
                    limitAmount = limitAmount,
                    currency = "MXN",
                    version = 1
                )
            }
            if (index >= 0) updatedItems[index] = replacementItem else updatedItems.add(replacementItem)
            val budgets = updatedItems.map { BudgetReplaceItemDto(it.categoryId, it.limitAmount) }

            when (val result = financialRepository.replaceBudgets(currentState.period, "MXN", budgets, currentEtag)) {
                is AuthResult.Success -> {
                    setState { copy(isLoading = false, successMessage = "Presupuesto guardado en servidor.") }
                    emitEffect(BudgetsEffect.ShowToast("Presupuesto guardado en servidor."))
                    loadBudgets()
                }
                is AuthResult.Failure -> {
                    if (result.error.kind == AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                        loadBudgets()
                        setState {
                            copy(
                                isLoading = false,
                                errorMessage = null,
                                conflictMessage = "El presupuesto fue modificado en el servidor. Se cargó la versión actual; confirma tu edición sobre esa versión."
                            )
                        }
                        emitEffect(BudgetsEffect.ShowToast("El presupuesto cambió en el servidor. Revisa la versión actual y confirma tu edición."))
                    } else {
                        setState { copy(isLoading = false, errorMessage = result.error.message) }
                    }
                }
            }
        }
    }

    private fun isValidPeriod(period: String): Boolean =
        period.matches(Regex("^\\d{4}-(0[1-9]|1[0-2])$"))
}
