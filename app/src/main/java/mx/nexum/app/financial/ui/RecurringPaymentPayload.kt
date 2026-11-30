package mx.nexum.app.financial.ui

import mx.nexum.app.financial.data.dto.CreateRecurringPaymentOleada2Request
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private const val RECURRING_CURRENCY = "MXN"
private val RECURRING_FREQUENCIES = setOf(
    "weekly",
    "fortnightly",
    "monthly",
    "bimonthly",
    "quarterly",
    "semiannual",
    "annual"
)
private val RECURRING_TYPES = setOf("income", "expense", "saving")
private val RECURRING_AMOUNT_PATTERN = Regex("^(0|[1-9][0-9]{0,11})\\.[0-9]{2}$")
private val ISO_RECURRING_DATE = DateTimeFormatter.ISO_LOCAL_DATE

internal fun datePickerMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

internal fun formatRecurringDate(date: LocalDate): String = ISO_RECURRING_DATE.format(date)

internal fun parseRecurringDate(value: String): LocalDate? = try {
    LocalDate.parse(value, ISO_RECURRING_DATE)
} catch (_: DateTimeParseException) {
    null
}

internal fun normalizeRecurringAmount(raw: String): String? {
    val value = raw.trim()
    if (!RECURRING_AMOUNT_PATTERN.matches(value)) return null
    val amount = BigDecimal(value)
    return if (amount > BigDecimal.ZERO) amount.toPlainString() else null
}

internal fun recurringDueDay(frequency: String, nextDueDate: LocalDate): Int? {
    if (frequency == "weekly" || frequency == "fortnightly") return null
    val day = nextDueDate.dayOfMonth
    return if (day in 1..28) day else null
}

internal fun isValidRecurringDueDay(
    frequency: String,
    nextDueDate: LocalDate,
    dueDay: Int?
): Boolean = dueDay == recurringDueDay(frequency, nextDueDate)

internal sealed interface RecurringValidationResult {
    data class Valid(val request: CreateRecurringPaymentOleada2Request) : RecurringValidationResult
    data class Invalid(val message: String) : RecurringValidationResult
}

internal fun validateRecurringCreate(
    name: String,
    rawAmount: String,
    currency: String,
    frequency: String,
    startDate: String,
    nextDueDate: String,
    type: String
): RecurringValidationResult {
    val trimmedName = name.trim()
    if (trimmedName.length !in 1..120) {
        return RecurringValidationResult.Invalid("name: debe tener entre 1 y 120 caracteres")
    }
    val amount = normalizeRecurringAmount(rawAmount)
        ?: return RecurringValidationResult.Invalid("amount: debe ser un decimal exacto mayor que 0.00")
    if (currency != RECURRING_CURRENCY) {
        return RecurringValidationResult.Invalid("currency: debe ser MXN")
    }
    if (frequency !in RECURRING_FREQUENCIES) {
        return RecurringValidationResult.Invalid("frequency: debe ser una frecuencia canónica")
    }
    if (type !in RECURRING_TYPES) {
        return RecurringValidationResult.Invalid("type: debe ser income, expense o saving")
    }
    val start = parseRecurringDate(startDate.trim())
        ?: return RecurringValidationResult.Invalid("startDate: debe tener formato YYYY-MM-DD")
    val next = parseRecurringDate(nextDueDate.trim())
        ?: return RecurringValidationResult.Invalid("nextDueDate: debe tener formato YYYY-MM-DD")
    if (next.isBefore(start)) {
        return RecurringValidationResult.Invalid("nextDueDate: debe ser igual o posterior a startDate")
    }
    return RecurringValidationResult.Valid(
        CreateRecurringPaymentOleada2Request(
            name = trimmedName,
            amount = amount,
            currency = RECURRING_CURRENCY,
            frequency = frequency,
            startDate = formatRecurringDate(start),
            nextDueDate = formatRecurringDate(next),
            type = type,
            dueDay = recurringDueDay(frequency, next)
        )
    )
}
