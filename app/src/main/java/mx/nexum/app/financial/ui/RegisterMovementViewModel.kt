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
import mx.nexum.app.financial.data.dto.VoiceParseResponse
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

internal object VoiceTextValidator {
    const val MAX_LENGTH = 500

    fun validate(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Escribe el texto transcrito antes de interpretarlo."
            trimmed.length > MAX_LENGTH -> "El texto no puede superar $MAX_LENGTH caracteres."
            else -> null
        }
    }
}

internal object MovementInputValidator {
    private val DECIMAL_PATTERN = Regex("^\\d+\\.\\d{2}$")
    private val RFC3339_PATTERN = Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?Z$")
    private val ALLOWED_TYPES = setOf("expense", "income", "saving")

    fun cents(value: String): Long? = if (DECIMAL_PATTERN.matches(value.trim())) {
        runCatching { BigDecimal(value.trim()).movePointRight(2).longValueExact() }.getOrNull()
    } else {
        null
    }

    fun validateAmount(value: String): String? {
        val amount = cents(value) ?: return "El monto debe tener exactamente dos decimales."
        return if (amount > 0L) null else "El monto debe ser mayor que cero."
    }

    fun validateDescription(value: String): String? {
        val length = value.trim().length
        return when {
            length !in 1..120 -> "La descripción debe tener entre 1 y 120 caracteres."
            else -> null
        }
    }

    fun validateCategory(categoryId: String, categories: List<CategoryDto>): String? {
        val trimmed = categoryId.trim()
        if (trimmed.isBlank()) return "Selecciona una categoría del catálogo."
        if (trimmed.equals("otro", ignoreCase = true) && categories.any { it.id == "cat-1" }) {
            return "La categoría seleccionada no está activa en el catálogo."
        }
        if (categories.isNotEmpty() && categories.none { it.id.equals(trimmed, ignoreCase = true) }) {
            return "Selecciona una categoría del catálogo."
        }
        val inactiveMatched = categories.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) && !it.isActive
        }
        if (inactiveMatched != null) {
            return "La categoría seleccionada no está activa en el catálogo."
        }
        return null
    }

    fun validateType(type: String): String? =
        if (type in ALLOWED_TYPES) null else "El tipo debe ser expense, income o saving."

    fun validateOccurredAt(value: String): String? =
        if (RFC3339_PATTERN.matches(value.trim())) null else "La fecha debe estar en formato RFC3339 UTC."

    fun validateAll(
        description: String,
        amount: String,
        categoryId: String,
        type: String,
        occurredAt: String,
        categories: List<CategoryDto>
    ): Map<MovementField, String> = buildMap {
        validateDescription(description)?.let { error -> put(MovementField.DESCRIPTION, error) }
        validateAmount(amount)?.let { error -> put(MovementField.AMOUNT, error) }
        validateCategory(categoryId, categories)?.let { error -> put(MovementField.CATEGORY, error) }
        validateType(type)?.let { error -> put(MovementField.TYPE, error) }
        validateOccurredAt(occurredAt)?.let { error -> put(MovementField.OCCURRED_AT, error) }
    }
}

enum class MovementField {
    DESCRIPTION, AMOUNT, CATEGORY, TYPE, OCCURRED_AT
}

internal data class MovementDraft(
    val description: String,
    val amount: String,
    val categoryId: String,
    val type: String,
    val occurredAt: String
)

data class RegisterMovementUiState(
    val description: String = "",
    val amount: String = "",
    val categoryId: String = "",
    val type: String = "expense",
    val occurredAt: String = "",
    val categories: List<CategoryDto> = emptyList(),
    val isVoiceDraft: Boolean = false,
    val voiceNotice: String? = null,
    val requiresManualCorrection: Boolean = false,
    val isSaving: Boolean = false,
    val success: Boolean = false,
    val registeredMovementId: String? = null,
    val fieldErrors: Map<MovementField, String> = emptyMap(),
    val errorMessage: String? = null
) : UiState {
    val canConfirmMovement: Boolean
        get() = !isSaving && !requiresManualCorrection && MovementInputValidator.validateAll(
            description,
            amount,
            categoryId,
            type,
            occurredAt,
            categories
        ).isEmpty()
}

sealed interface RegisterMovementIntent : UiIntent {
    data object LoadCategories : RegisterMovementIntent
    data class CategoriesLoaded(val categories: List<CategoryDto>) : RegisterMovementIntent
    data class DescriptionChanged(val value: String) : RegisterMovementIntent
    data class AmountChanged(val value: String) : RegisterMovementIntent
    data class CategoryChanged(val value: String) : RegisterMovementIntent
    data class TypeChanged(val value: String) : RegisterMovementIntent
    data class OccurredAtChanged(val value: String) : RegisterMovementIntent
    data class ApplyVoiceDraft(val response: VoiceParseResponse, val sourceText: String, val occurredAt: String? = null) : RegisterMovementIntent
    data object Save : RegisterMovementIntent
    data object Retry : RegisterMovementIntent
    data object RetrySave : RegisterMovementIntent
    data object Reset : RegisterMovementIntent
}

sealed interface RegisterMovementEffect : UiEffect {
    data class ShowToast(val message: String) : RegisterMovementEffect
    data class MovementCreated(val id: String) : RegisterMovementEffect
    data class MovementRegistered(val id: String) : RegisterMovementEffect
    data object CloseReview : RegisterMovementEffect
}

internal data class RegisterMovementPorts(
    val loadCategories: suspend () -> AuthResult<List<CategoryDto>> = { AuthResult.Success(emptyList()) },
    val createMovement: suspend (CreateMovementOleada2Request, String) -> AuthResult<MovementOleada2Dto>,
    val refreshMovements: suspend () -> AuthResult<List<MovementOleada2Dto>> = { AuthResult.Success(emptyList()) },
    val refreshSummary: suspend () -> AuthResult<FinancialSummaryOleada3Dto>,
    val refreshInsights: suspend () -> AuthResult<PageOfInsightResponse>,
    val refreshDashboard: suspend () -> AuthResult<DashboardResponse>,
    val now: () -> Instant = { Instant.now() },
    val newIdempotencyKey: () -> String = { "android-mov-" + UUID.randomUUID().toString() }
) {
    companion object {
        fun from(repository: FinancialRepository): RegisterMovementPorts = RegisterMovementPorts(
            loadCategories = { repository.getCategories() },
            createMovement = { request, key -> repository.createMovementOleada2(request, key) },
            refreshMovements = { repository.getMovementsOleada2() },
            refreshSummary = { repository.getFinancialSummaryOleada3(null) },
            refreshInsights = { repository.getInsights(null) },
            refreshDashboard = { repository.getDashboard(null) }
        )
    }
}

class RegisterMovementViewModel internal constructor(
    private val ports: RegisterMovementPorts
) : MviViewModel<RegisterMovementUiState, RegisterMovementIntent, RegisterMovementEffect>(RegisterMovementUiState()) {

    constructor(repository: FinancialRepository) : this(RegisterMovementPorts.from(repository))

    private var idempotencyKey: String? = null

    init {
        onIntent(RegisterMovementIntent.LoadCategories)
    }

    override fun onIntent(intent: RegisterMovementIntent) {
        when (intent) {
            RegisterMovementIntent.LoadCategories -> loadCategories()
            is RegisterMovementIntent.CategoriesLoaded -> updateDraft { copy(categories = intent.categories) }
            is RegisterMovementIntent.DescriptionChanged -> updateDraft { copy(description = intent.value) }
            is RegisterMovementIntent.AmountChanged -> updateDraft { copy(amount = intent.value) }
            is RegisterMovementIntent.CategoryChanged -> updateDraft { copy(categoryId = intent.value) }
            is RegisterMovementIntent.TypeChanged -> updateDraft { copy(type = intent.value) }
            is RegisterMovementIntent.OccurredAtChanged -> updateDraft { copy(occurredAt = intent.value) }
            is RegisterMovementIntent.ApplyVoiceDraft -> applyVoiceDraft(intent)
            RegisterMovementIntent.Save -> save()
            RegisterMovementIntent.Retry -> save(retry = true)
            RegisterMovementIntent.RetrySave -> save(retry = true)
            RegisterMovementIntent.Reset -> reset()
        }
    }

    private fun loadCategories() {
        launchSafely(
            onError = {
                setState { copy(errorMessage = "No fue posible consultar el catálogo de categorías.") }
            }
        ) {
            when (val result = ports.loadCategories()) {
                is AuthResult.Success -> {
                    val activeCategories = result.data.filter { it.isActive }
                    setState {
                        copy(
                            categories = activeCategories,
                            categoryId = categoryId.ifBlank { activeCategories.firstOrNull()?.id.orEmpty() },
                            occurredAt = occurredAt.ifBlank { ports.now().toString() }
                        )
                    }
                }

                is AuthResult.Failure -> {
                    setState { copy(errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun updateDraft(reducer: RegisterMovementUiState.() -> RegisterMovementUiState) {
        idempotencyKey = null
        setState {
            reducer().copy(
                success = false,
                registeredMovementId = null,
                errorMessage = null,
                voiceNotice = null,
                requiresManualCorrection = false
            )
        }
    }

    private fun applyVoiceDraft(intent: RegisterMovementIntent.ApplyVoiceDraft) {
        idempotencyKey = null
        val response = intent.response
        val detectedAmount = if (MovementInputValidator.validateAmount(response.parsedAmount) == null) {
            response.parsedAmount.trim()
        } else {
            ""
        }
        val notice = when {
            response.intent != "createMovement" -> "No se reconoció una intención de crear movimiento. Completa o corrige los datos manualmente."
            !response.requiresConfirmation -> "El servicio no marcó confirmación obligatoria. Revisa y confirma manualmente."
            response.currency != "MXN" -> "La moneda propuesta no es MXN. Corrige los datos antes de confirmar."
            detectedAmount.isEmpty() || detectedAmount == "0.00" -> "No se detectó un monto válido. Completa o corrige los datos manualmente."
            else -> "Revisa los datos detectados ($detectedAmount MXN) y confirma manualmente antes de guardar."
        }
        val needsCorrection = response.intent != "createMovement" ||
            !response.requiresConfirmation ||
            response.currency != "MXN" ||
            detectedAmount.isEmpty() ||
            detectedAmount == "0.00"

        val textLower = intent.sourceText.lowercase()
        val inferredCategory = when {
            textLower.contains("pan") || textLower.contains("comida") || textLower.contains("restaurante") || textLower.contains("super") || textLower.contains("alimento") -> "comida"
            textLower.contains("luz") || textLower.contains("agua") || textLower.contains("internet") || textLower.contains("gas") || textLower.contains("servicio") -> "servicios"
            textLower.contains("gasolina") || textLower.contains("camion") || textLower.contains("uber") || textLower.contains("pasaje") || textLower.contains("transporte") -> "transporte"
            textLower.contains("renta") || textLower.contains("casa") || textLower.contains("depa") || textLower.contains("vivienda") -> "vivienda"
            textLower.contains("medicina") || textLower.contains("farmacia") || textLower.contains("doctor") || textLower.contains("salud") -> "salud"
            else -> "comida"
        }
        val targetCategory = currentState.categories.firstOrNull {
            it.id.equals(inferredCategory, ignoreCase = true) ||
                CategoryNormalizer.normalize(it.id) == CategoryNormalizer.normalize(inferredCategory) ||
                it.name.lowercase().contains(inferredCategory) ||
                inferredCategory.contains(it.name.lowercase())
        }?.id
            ?: currentState.categories.firstOrNull { it.isActive }?.id
            ?: CategoryNormalizer.normalize(inferredCategory)

        val inferredType = when {
            textLower.contains("ingreso") || textLower.contains("cobro") || textLower.contains("pago que me hicieron") || textLower.contains("ganancia") -> "income"
            textLower.contains("ahorro") || textLower.contains("guarde") || textLower.contains("reserva") -> "saving"
            else -> "expense"
        }

        setState {
            copy(
                description = intent.sourceText.trim().take(120),
                amount = detectedAmount,
                categoryId = targetCategory,
                type = inferredType,
                occurredAt = intent.occurredAt?.takeIf {
                    MovementInputValidator.validateOccurredAt(it) == null
                } ?: ports.now().toString(),
                isVoiceDraft = true,
                voiceNotice = notice,
                requiresManualCorrection = needsCorrection,
                fieldErrors = emptyMap(),
                errorMessage = null,
                success = false,
                registeredMovementId = null
            )
        }
        emitEffect(RegisterMovementEffect.ShowToast("Propuesta de voz cargada; requiere confirmación manual."))
    }

    private fun save(retry: Boolean = false) {
        if (currentState.isSaving) return
        val errors = MovementInputValidator.validateAll(
            currentState.description,
            currentState.amount,
            currentState.categoryId,
            currentState.type,
            currentState.occurredAt,
            currentState.categories
        )
        if (errors.isNotEmpty()) {
            setState { copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        val draft = MovementDraft(
            description = currentState.description.trim(),
            amount = currentState.amount.trim(),
            categoryId = CategoryNormalizer.normalize(currentState.categoryId),
            type = currentState.type,
            occurredAt = currentState.occurredAt.trim()
        )
        if (idempotencyKey == null || (!retry && currentState.success)) {
            idempotencyKey = ports.newIdempotencyKey()
        }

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
                    val createdId = result.data.id
                    setState {
                        copy(
                            isSaving = false,
                            success = true,
                            registeredMovementId = createdId,
                            isVoiceDraft = false,
                            fieldErrors = emptyMap()
                        )
                    }
                    emitEffect(RegisterMovementEffect.ShowToast("Movimiento guardado con éxito."))
                    emitEffect(RegisterMovementEffect.MovementCreated(createdId))
                    FinancialMutationBus.publish(MutationKind.MOVEMENT, "register")
                    emitEffect(RegisterMovementEffect.MovementRegistered(createdId))
                    emitEffect(RegisterMovementEffect.CloseReview)
                    ports.refreshMovements()
                    ports.refreshSummary()
                    ports.refreshInsights()
                    ports.refreshDashboard()
                }

                is AuthResult.Failure -> {
                    setState {
                        copy(
                            isSaving = false,
                            errorMessage = result.error.message
                        )
                    }
                }
            }
        }
    }

    private fun reset() {
        idempotencyKey = null
        setState {
            RegisterMovementUiState(
                categories = categories,
                categoryId = categories.firstOrNull { it.isActive }?.id.orEmpty(),
                occurredAt = ports.now().toString()
            )
        }
    }
}
