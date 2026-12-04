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
    private val RFC3339_PATTERN = Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?Z$")
    private val ALLOWED_TYPES = setOf("expense", "income", "saving")

    fun cents(value: String): Long? = canonicalMoney(value)?.let {
        runCatching { BigDecimal(it).movePointRight(2).longValueExact() }.getOrNull()
    }

    fun validateAmount(value: String): String? {
        return (mx.nexum.app.core.ui.MoneyInput.parse(value) as? mx.nexum.app.core.ui.MoneyParse.Invalid)?.message
    }

    fun validateDescription(value: String): String? {
        val length = value.trim().length
        return when {
            length !in 1..120 -> "La descripción debe tener entre 1 y 120 caracteres."
            else -> null
        }
    }

    /** Exige una categoría activa del catálogo real, con identificador exacto y compatible con el tipo (si se indica). */
    fun validateCategory(categoryId: String, categories: List<CategoryDto>, type: String? = null): String? {
        val trimmed = categoryId.trim()
        if (trimmed.isBlank()) return "Selecciona una categoría del catálogo."
        if (categories.isEmpty()) return "El catálogo de categorías no está disponible. Reintenta más tarde."
        val match = categories.firstOrNull { it.id == trimmed } ?: return "Selecciona una categoría del catálogo."
        if (!match.isActive) return "La categoría seleccionada no está activa en el catálogo."
        if (type != null && match.type != null && !match.type.equals(type, ignoreCase = true)) {
            return "La categoría seleccionada no corresponde al tipo de movimiento."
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
        validateCategory(categoryId, categories, type)?.let { error -> put(MovementField.CATEGORY, error) }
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
    val sourceText: String = "",
    val descriptionEdited: Boolean = false,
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
    data class VoiceTextChanged(val text: String) : RegisterMovementIntent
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
            is RegisterMovementIntent.DescriptionChanged -> updateDraft { copy(description = intent.value, descriptionEdited = true) }
            is RegisterMovementIntent.VoiceTextChanged -> invalidateVoiceDraftIfSourceChanged(intent.text)
            is RegisterMovementIntent.AmountChanged -> updateDraft { copy(amount = intent.value) }
            is RegisterMovementIntent.CategoryChanged -> updateDraft { copy(categoryId = intent.value) }
            is RegisterMovementIntent.TypeChanged -> updateDraft {
                val current = categories.firstOrNull { it.id == categoryId }
                val compatible = current == null || current.type == null || current.type.equals(intent.value, ignoreCase = true)
                // Una descripción genérica no editada acompaña al tipo; una editada por el usuario nunca se sobrescribe.
                val generic = !descriptionEdited && isVoiceDraft &&
                    description == mx.nexum.app.financial.domain.voice.MovementDescriptionExtractor.genericFor(type)
                copy(
                    type = intent.value,
                    categoryId = if (compatible) categoryId else "",
                    description = if (generic) mx.nexum.app.financial.domain.voice.MovementDescriptionExtractor.genericFor(intent.value) else description
                )
            }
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
                            categoryId = categoryId.takeIf { id -> activeCategories.any { it.id == id } }.orEmpty(),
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
            else -> "Revisa los datos detectados ($detectedAmount MXN), elige la categoría si falta y confirma manualmente antes de guardar."
        }
        val needsCorrection = response.intent != "createMovement" ||
            !response.requiresConfirmation ||
            response.currency != "MXN" ||
            detectedAmount.isEmpty() ||
            detectedAmount == "0.00"

        val textLower = intent.sourceText.lowercase()
        //  no devuelve categoría: solo se propone una si el texto nombra exactamente una del catálogo real.
        val mentioned = currentState.categories.filter { c ->
            c.isActive && c.name.isNotBlank() && Regex("(?<![\\p{L}])" + Regex.escape(c.name.trim().lowercase()) + "(?![\\p{L}])").containsMatchIn(textLower)
        }
        val targetCategory = mentioned.singleOrNull()?.id.orEmpty()

        val inferredType = when {
            textLower.contains("ingreso") || textLower.contains("cobro") || textLower.contains("pago que me hicieron") || textLower.contains("ganancia") -> "income"
            textLower.contains("ahorro") || textLower.contains("guarde") || textLower.contains("reserva") -> "saving"
            else -> "expense"
        }

        setState {
            copy(
                description = mx.nexum.app.financial.domain.voice.MovementDescriptionExtractor.suggest(
                    intent.sourceText, inferredType, response.parsedAmount
                ),
                sourceText = intent.sourceText.trim(),
                descriptionEdited = false,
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

    /** Si cambia el texto transcrito, la interpretación anterior deja de valer: hay que interpretar de nuevo. */
    private fun invalidateVoiceDraftIfSourceChanged(text: String) {
        if (!currentState.isVoiceDraft || text.trim() == currentState.sourceText) return
        idempotencyKey = null
        setState {
            copy(
                isVoiceDraft = false,
                voiceNotice = null,
                requiresManualCorrection = false,
                description = "",
                amount = "",
                categoryId = "",
                sourceText = "",
                descriptionEdited = false,
                fieldErrors = emptyMap(),
                errorMessage = null,
                success = false,
                registeredMovementId = null
            )
        }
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
            amount = canonicalMoney(currentState.amount) ?: currentState.amount.trim(),
            categoryId = currentState.categoryId.trim(),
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

        setState { copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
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
