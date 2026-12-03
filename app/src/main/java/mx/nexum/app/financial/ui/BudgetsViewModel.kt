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
    val period: String = java.time.YearMonth.now().toString(),
    val categories: List<mx.nexum.app.financial.data.dto.CategoryDto> = emptyList(),
    val budgetItems: List<BudgetDto> = emptyList(),
    val budgetUsageItems: List<BudgetUsageDto> = emptyList(),
    val etag: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successCount: Int = 0,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val conflictMessage: String? = null
) : UiState

sealed interface BudgetsIntent : UiIntent {
    data object LoadBudgets : BudgetsIntent
    data class PeriodChanged(val period: String) : BudgetsIntent
    data class SaveBudget(val categoryId: String, val limitAmount: String) : BudgetsIntent
    data class DeleteBudget(val categoryId: String) : BudgetsIntent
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
            is BudgetsIntent.DeleteBudget -> deleteBudget(intent.categoryId)
        }
    }

    fun loadBudgets() {
        isLoaded = true
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            val period = currentState.period
            val usageResult = financialRepository.getBudgetUsage(period)
            val serverUsageItems = (usageResult as? AuthResult.Success)?.data?.items ?: emptyList()
            val items = mutableListOf<BudgetDto>()
            var etag: String? = null
            var cursor: String? = null
            val visited = mutableSetOf<String>()
            var loadError: String? = (usageResult as? AuthResult.Failure)?.error?.message

            while (loadError == null) {
                when (val result = financialRepository.getBudgets(limit = 100, cursor = cursor, period = period)) {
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

            // Catálogo real del backend: los presupuestos solo admiten IDs de categoría del backend.
            val catalog = runCatching { financialRepository.getCategories() }.getOrNull()
                ?.let { it as? AuthResult.Success }?.data
                ?.filter { it.isActive && (it.type == null || it.type == "expense") }
                ?: currentState.categories

            if (currentState.period != period) return@launch
            setState {
                copy(
                    isLoading = false,
                    budgetItems = if (loadError == null) items else budgetItems,
                    budgetUsageItems = if (loadError == null) serverUsageItems else budgetUsageItems,
                    categories = catalog,
                    etag = if (loadError == null) etag else this.etag,
                    errorMessage = loadError
                )
            }
        }
    }

    private fun saveBudget(categoryId: String, limitAmount: String) {
        if (currentState.isSubmitting) return
        val amount = canonicalMoney(limitAmount)
        val category = categoryId.trim()
        when {
            category.isEmpty() -> { setState { copy(errorMessage = "Selecciona una categoría.") }; return }
            amount == null || amount.toBigDecimal().signum() <= 0 -> {
                setState { copy(errorMessage = "Ingresa un límite mayor a 0 con hasta dos decimales.") }
                return
            }
        }
        val currentEtag = currentState.etag
        if (currentEtag.isNullOrBlank()) {
            setState { copy(errorMessage = "No se pudo obtener la versión vigente del presupuesto. Recarga e intenta de nuevo.") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null, conflictMessage = null) }
            val updatedItems = currentState.budgetItems.toMutableList()
            val index = updatedItems.indexOfFirst { it.categoryId.equals(category, ignoreCase = true) }
            val replacement = if (index >= 0) {
                updatedItems[index].copy(limitAmount = amount!!)
            } else {
                BudgetDto(categoryId = category, period = currentState.period, limitAmount = amount!!, currency = "MXN", version = 1)
            }
            if (index >= 0) updatedItems[index] = replacement else updatedItems.add(replacement)
            val budgets = updatedItems.map { BudgetReplaceItemDto(it.categoryId, it.limitAmount) }
            submitReplace(budgets, currentEtag, "Presupuesto guardado.")
        }
    }

    private fun deleteBudget(categoryId: String) {
        if (currentState.isSubmitting) return
        val currentEtag = currentState.etag
        if (currentEtag.isNullOrBlank()) {
            setState { copy(errorMessage = "No se pudo obtener la versión vigente del presupuesto. Recarga e intenta de nuevo.") }
            return
        }
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null, conflictMessage = null) }
            val remaining = currentState.budgetItems.filterNot { it.categoryId.equals(categoryId, ignoreCase = true) }
            val budgets = remaining.map { BudgetReplaceItemDto(it.categoryId, it.limitAmount) }
            submitReplace(budgets, currentEtag, "Presupuesto eliminado.")
        }
    }

    private suspend fun submitReplace(budgets: List<BudgetReplaceItemDto>, etag: String, successText: String) {
        when (val result = financialRepository.replaceBudgets(currentState.period, "MXN", budgets, etag)) {
            is AuthResult.Success -> {
                setState { copy(isSubmitting = false, successMessage = successText, successCount = successCount + 1) }
                FinancialMutationBus.publish(MutationKind.BUDGETS, "budgets")
                emitEffect(BudgetsEffect.ShowToast(successText))
                loadBudgets()
            }
            is AuthResult.Failure -> {
                if (result.error.kind == AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                    setState {
                        copy(
                            isSubmitting = false,
                            conflictMessage = "El presupuesto fue modificado desde otro lugar. Se cargó la versión actual; confirma tu edición sobre esa versión."
                        )
                    }
                    loadBudgets()
                } else {
                    setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun isValidPeriod(period: String): Boolean =
        period.matches(Regex("^\\d{4}-(0[1-9]|1[0-2])$"))
}
