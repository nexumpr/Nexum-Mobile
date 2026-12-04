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
import mx.nexum.app.financial.data.dto.RecurringPaymentOleada2Dto
import mx.nexum.app.financial.data.dto.UpdateRecurringPaymentOleada2Request
import java.util.UUID

data class RecurringPaymentsUiState(
    val payments: List<RecurringPaymentOleada2Dto> = emptyList(),
    val etags: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val frequencies: List<mx.nexum.app.financial.data.dto.FrequencyDto> = emptyList(),
    val successCount: Int = 0,
    val errorMessage: String? = null,
    /** Error de creación/edición: vive dentro del formulario y no contamina la lista. */
    val formError: String? = null,
    val conflictMessage: String? = null,
    val detail: RecurringPaymentOleada2Dto? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null
) : UiState

sealed interface RecurringPaymentsIntent : UiIntent {
    data object LoadPayments : RecurringPaymentsIntent
    data class CreatePayment(
        val name: String,
        val amount: String,
        val startDate: String,
        val nextDueDate: String,
        val type: String = "expense",
        val frequency: String = "monthly"
    ) : RecurringPaymentsIntent
    data class EditPayment(
        val paymentId: String,
        val name: String,
        val amount: String,
        val nextDueDate: String,
        val version: Int
    ) : RecurringPaymentsIntent
    data class RecordPayment(val paymentId: String, val amount: String) : RecurringPaymentsIntent
    data class DeletePayment(val paymentId: String) : RecurringPaymentsIntent
    data class OpenDetail(val paymentId: String) : RecurringPaymentsIntent
    data object CloseDetail : RecurringPaymentsIntent
    data object ClearFormError : RecurringPaymentsIntent
}

@Suppress("unused")
sealed interface RecurringPaymentsEffect : UiEffect {
    data class ShowToast(val message: String) : RecurringPaymentsEffect
}

@Suppress("unused")
class RecurringPaymentsViewModel(
    private val financialRepository: FinancialRepository
) : MviViewModel<RecurringPaymentsUiState, RecurringPaymentsIntent, RecurringPaymentsEffect>(RecurringPaymentsUiState()) {

    init {
        onIntent(RecurringPaymentsIntent.LoadPayments)
    }

    override fun onIntent(intent: RecurringPaymentsIntent) {
        when (intent) {
            RecurringPaymentsIntent.LoadPayments -> loadPayments()
            is RecurringPaymentsIntent.CreatePayment -> createPayment(
                intent.name,
                intent.amount,
                intent.startDate,
                intent.nextDueDate,
                intent.type,
                intent.frequency
            )
            is RecurringPaymentsIntent.EditPayment -> editPayment(
                intent.paymentId,
                intent.name,
                intent.amount,
                intent.nextDueDate
            )
            is RecurringPaymentsIntent.RecordPayment -> recordPayment(intent.paymentId, intent.amount)
            is RecurringPaymentsIntent.DeletePayment -> deletePayment(intent.paymentId)
            is RecurringPaymentsIntent.OpenDetail -> openDetail(intent.paymentId)
            RecurringPaymentsIntent.ClearFormError -> setState { copy(formError = null) }
            RecurringPaymentsIntent.CloseDetail -> setState { copy(detail = null, detailError = null, detailLoading = false) }
        }
    }

    private var detailRequest = 0

    /** muestra el detalle de inmediato con lo conocido y lo reemplaza por la versión vigente del servidor. */
    private fun openDetail(paymentId: String) {
        val known = currentState.payments.firstOrNull { it.id == paymentId }
        val ticket = ++detailRequest
        setState { copy(detail = known, detailLoading = true, detailError = null) }
        launchSafely(onError = { setState { copy(detailLoading = false, detailError = "No fue posible consultar el detalle.") } }) {
            when (val result = financialRepository.getRecurringPaymentDetailOleada2(paymentId)) {
                is AuthResult.Success -> if (ticket == detailRequest) setState {
                    copy(
                        detail = result.data.payment,
                        detailLoading = false,
                        payments = payments.map { if (it.id == paymentId) result.data.payment else it },
                        etags = result.data.etag?.let { etags + (paymentId to it) } ?: etags
                    )
                }
                is AuthResult.Failure -> if (ticket == detailRequest) setState { copy(detailLoading = false, detailError = result.error.message) }
            }
        }
    }

    fun loadPayments() {
        launchSafely(
            onError = {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = "No fue posible cargar los pagos recurrentes."
                    )
                }
            }
        ) {
            setState { copy(isLoading = true, errorMessage = null) }
            (runCatching { financialRepository.getFrequencies() }.getOrNull() as? AuthResult.Success)?.let { r -> setState { copy(frequencies = r.data) } }
            when (val result = financialRepository.getAllRecurringPaymentsOleada2()) {
                is AuthResult.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            payments = result.data,
                            etags = result.data.associate { it.id to "\"v${it.version}\"" }
                        )
                    }
                }
                is AuthResult.Failure -> {
                    setState { copy(isLoading = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    /** Claves de idempotencia por intención: se reutilizan en reintentos con la misma carga y se liberan al confirmar. */
    private val pendingKeys = mutableMapOf<String, String>()

    private fun keyFor(payloadSignature: String, prefix: String): String =
        pendingKeys.getOrPut(payloadSignature) { prefix + UUID.randomUUID().toString() }

    private fun createPayment(
        name: String,
        rawAmount: String,
        startDate: String,
        nextDueDate: String,
        type: String,
        frequency: String
    ) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true, formError = null) }
            when (
                val validation = validateRecurringCreate(
                    name = name,
                    rawAmount = canonicalMoney(rawAmount) ?: rawAmount,
                    currency = "MXN",
                    frequency = frequency,
                    startDate = startDate,
                    nextDueDate = nextDueDate,
                    type = type
                )
            ) {
                is RecurringValidationResult.Invalid -> {
                    setState { copy(isSubmitting = false, formError = friendlyValidation(validation.message)) }
                }
                is RecurringValidationResult.Valid -> {
                    val request = validation.request
                    val signature = "create|" + request.toString()
                    val idempotencyKey = keyFor(signature, "android-rec-")
                    when (val result = financialRepository.createRecurringPaymentOleada2(request, idempotencyKey)) {
                        is AuthResult.Success -> {
                            pendingKeys.remove(signature)
                            setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.RECURRING, "recurring")
                            emitEffect(RecurringPaymentsEffect.ShowToast("Pago recurrente creado."))
                            loadPayments()
                        }
                        is AuthResult.Failure -> {
                            setState { copy(isSubmitting = false, formError = friendlyValidation(result.error.message)) }
                        }
                    }
                }
            }
        }
    }

    private fun editPayment(
        paymentId: String,
        name: String,
        rawAmount: String,
        nextDueDate: String
    ) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            val amount = canonicalMoney(rawAmount)
            val due = parseRecurringDate(nextDueDate.trim())
            when {
                name.isBlank() || name.trim().length > 120 ->
                    setState { copy(formError = "El nombre debe tener entre 1 y 120 caracteres.") }
                amount == null || amount.toBigDecimal().signum() <= 0 ->
                    setState { copy(formError = "Ingresa un monto mayor a 0 con hasta dos decimales.") }
                due == null ->
                    setState { copy(formError = "Elige una fecha de vencimiento válida.") }
                currentState.payments.firstOrNull { it.id == paymentId }?.let { p ->
                    val start = parseRecurringDate(p.startDate.take(10))
                    start != null && !RecurringSchedule.isCoherent(start, due, p.frequency)
                } == true ->
                    setState { copy(formError = RECURRING_INCOHERENT_MESSAGE) }
                else -> doEdit(paymentId, name.trim(), amount, formatRecurringDate(due))
            }
        }
    }

    private suspend fun doEdit(paymentId: String, name: String, amount: String, dueDate: String) {
        setState { copy(isSubmitting = true, formError = null) }
        val ifMatch = resolveRecurringEtag(paymentId)
        if (ifMatch.isNullOrBlank()) {
            loadPayments()
            setState { copy(isSubmitting = false, formError = "No fue posible obtener la versión vigente del pago. Intenta de nuevo.") }
            return
        }
        val request = UpdateRecurringPaymentOleada2Request(name = name, amount = amount, nextDueDate = dueDate)
        when (val result = financialRepository.updateRecurringPaymentOleada2(paymentId, ifMatch, request)) {
            is AuthResult.Success -> {
                setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.RECURRING, "recurring")
                emitEffect(RecurringPaymentsEffect.ShowToast("Pago recurrente actualizado."))
                loadPayments()
            }
            is AuthResult.Failure -> {
                if (result.error.kind == AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                    loadPayments()
                    setState {
                        copy(
                            isSubmitting = false,
                            formError = "El pago fue modificado desde otro lugar. Se cargó la versión actual; revisa y vuelve a guardar."
                        )
                    }
                } else {
                    setState { copy(isSubmitting = false, formError = result.error.message) }
                }
            }
        }
    }

    private suspend fun resolveRecurringEtag(paymentId: String): String? {
        currentState.etags[paymentId]?.takeIf { it.isNotBlank() }?.let { return it }
        return when (val result = financialRepository.getRecurringPaymentDetail(paymentId)) {
            is AuthResult.Success -> result.data.version?.let { "\"v$it\"" }
            is AuthResult.Failure -> null
        }
    }

    private fun recordPayment(paymentId: String, amountStr: String) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            val amount = canonicalMoney(amountStr)
            if (amount == null || amount.toBigDecimal().signum() <= 0) {
                setState { copy(errorMessage = "El monto del pago no es válido.") }
                return@launch
            }
            setState { copy(isSubmitting = true, errorMessage = null) }
            val paidAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString()
            val signature = "pay|$paymentId|$amount"
            val key = keyFor(signature, "android-pay-")
            // Registra la ocurrencia de la regla (un único movimiento y avance de nextDueDate).
            when (val result = financialRepository.recordRecurringPaymentPaymentOleada3(paymentId, paidAt, amount, "MXN", key)) {
                is AuthResult.Success -> {
                    pendingKeys.remove(signature)
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    emitEffect(RecurringPaymentsEffect.ShowToast("Pago registrado en tus movimientos."))
                    FinancialMutationBus.publish(MutationKind.RECURRING_PAYMENT, "recurring")
                    loadPayments()
                }
                is AuthResult.Failure -> {
                    setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun deletePayment(paymentId: String) {
        if (currentState.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true, errorMessage = null) }
            if (paymentId.length < 36 || !paymentId.contains("-")) {
                setState { copy(isSubmitting = false, payments = payments.filter { it.id != paymentId }) }
                emitEffect(RecurringPaymentsEffect.ShowToast("Programación desactivada."))
                return@launch
            }
            when (val result = financialRepository.deleteRecurringPaymentOleada2(paymentId)) {
                is AuthResult.Success -> {
                    setState { copy(isSubmitting = false, successCount = successCount + 1) }
                    FinancialMutationBus.publish(MutationKind.RECURRING, "recurring")
                    emitEffect(RecurringPaymentsEffect.ShowToast("Programación desactivada."))
                    loadPayments()
                }
                is AuthResult.Failure -> {
                    setState { copy(isSubmitting = false, errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun friendlyValidation(raw: String): String = when {
        raw.startsWith("name") -> "El nombre debe tener entre 1 y 120 caracteres."
        raw.startsWith("amount") -> "Ingresa un monto mayor a 0 con hasta dos decimales."
        raw.startsWith("startDate") -> "La fecha de inicio no es válida."
        raw.contains("incoherent_schedule") -> if (raw.startsWith("dueDay")) "El día de vencimiento no coincide con la fecha elegida." else RECURRING_INCOHERENT_MESSAGE
        raw.startsWith("nextDueDate") -> "El próximo vencimiento debe ser igual o posterior al inicio."
        else -> "Revisa los datos del pago."
    }
}

/**
 * Normaliza un importe escrito por el usuario a decimal exacto de dos posiciones (sin pasar por Double).
 * Admite cero (p. ej. ahorro inicial 0.00); quien exige positivos lo valida aparte.
 */
internal fun canonicalMoney(raw: String): String? =
    (mx.nexum.app.core.ui.MoneyInput.parse(raw, allowZero = true) as? mx.nexum.app.core.ui.MoneyParse.Valid)?.canonical
