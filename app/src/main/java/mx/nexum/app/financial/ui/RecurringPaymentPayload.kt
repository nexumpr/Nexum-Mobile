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

/** Calendario de recurrentes: replica la regla del backend (ocurrencias ancladas en startDate, con recorte a fin de mes). */
internal object RecurringSchedule {
    private val MONTHS = mapOf("monthly" to 1, "bimonthly" to 2, "quarterly" to 3, "semiannual" to 6, "annual" to 12)

    private fun stepDays(frequency: String): Int? = when (frequency) { "weekly" -> 7; "fortnightly" -> 14; else -> null }

    /** Ocurrencia número [n] (0 = la fecha de inicio) o null si la frecuencia no es válida. */
    fun occurrence(start: LocalDate, frequency: String, n: Int): LocalDate? {
        stepDays(frequency)?.let { return start.plusDays((it * n).toLong()) }
        val months = MONTHS[frequency] ?: return null
        // plusMonths recorta al último día del mes destino (28/29 feb) y se calcula siempre desde el inicio.
        return start.plusMonths((months * n).toLong())
    }

    fun isCoherent(start: LocalDate, next: LocalDate, frequency: String): Boolean {
        if (next.isBefore(start)) return false
        stepDays(frequency)?.let { return java.time.temporal.ChronoUnit.DAYS.between(start, next) % it == 0L }
        val months = MONTHS[frequency] ?: return false
        val estimated = ((next.year - start.year) * 12 + next.monthValue - start.monthValue) / months
        return (estimated - 1..estimated + 1).any { it >= 0 && occurrence(start, frequency, it) == next }
    }

    /** Primera ocurrencia que no sea anterior a [from] (o la fecha de inicio si aún no llega). */
    fun suggestNext(start: LocalDate, frequency: String, from: LocalDate): LocalDate? {
        if (!from.isAfter(start)) return start
        var n = 0
        while (n < 5000) {
            val d = occurrence(start, frequency, n) ?: return null
            if (!d.isBefore(from)) return d
            n++
        }
        return null
    }

    /** Explicación breve de la regla, en español, para el usuario. */
    fun ruleHint(frequency: String): String = when (frequency) {
        "weekly" -> "Debe caer cada 7 días a partir de la fecha de inicio."
        "fortnightly" -> "Debe caer cada 14 días a partir de la fecha de inicio."
        "monthly" -> "Debe caer el mismo día de cada mes a partir del inicio."
        "bimonthly" -> "Debe caer el mismo día cada 2 meses a partir del inicio."
        "quarterly" -> "Debe caer el mismo día cada 3 meses a partir del inicio."
        "semiannual" -> "Debe caer el mismo día cada 6 meses a partir del inicio."
        "annual" -> "Debe caer el mismo día cada año a partir del inicio."
        else -> ""
    }
}

internal const val RECURRING_INCOHERENT_MESSAGE =
    "El próximo vencimiento no coincide con la frecuencia seleccionada. Elige una fecha válida."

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
    if (!RecurringSchedule.isCoherent(start, next, frequency)) {
        return RecurringValidationResult.Invalid("nextDueDate: incoherent_schedule")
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
