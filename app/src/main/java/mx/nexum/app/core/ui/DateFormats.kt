package mx.nexum.app.core.ui

import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Formateador central de fechas. Distingue dos tipos de dato:
 * - instantes (occurredAt, RFC 3339): se convierten a la zona horaria del usuario;
 * - fechas de calendario (startDate, nextDueDate, targetDate, "AAAA-MM-DD"): no se desplazan por zona.
 */
object DateFormats {
    private val ES_MX = Locale.forLanguageTag("es-MX")
    private val dayFormatter = DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy", ES_MX)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", ES_MX)

    fun parseInstant(value: String?): Instant? {
        val v = value?.trim().orEmpty()
        if (v.isEmpty()) return null
        return try { OffsetDateTime.parse(v).toInstant() } catch (_: DateTimeParseException) {
            try { Instant.parse(v) } catch (_: DateTimeParseException) { null }
        }
    }

    /** Fecha local de un instante RFC 3339 (null si el texto no es un instante válido). */
    fun localDateOf(instant: String?, zone: ZoneId = ZoneId.systemDefault()): LocalDate? =
        parseInstant(instant)?.atZone(zone)?.toLocalDate()

    fun formatCalendarDate(date: LocalDate): String = dayFormatter.format(date).replace(".", "")

    /** "2026-12-25" → "25 de dic de 2026"; si no es una fecha de calendario devuelve el texto original. */
    fun formatCalendarDate(value: String?, fallback: String = "—"): String {
        val v = value?.trim().orEmpty()
        if (v.isEmpty()) return fallback
        val date = try { LocalDate.parse(v.take(10)) } catch (_: DateTimeParseException) { return v }
        return formatCalendarDate(date)
    }

    /** Instante → fecha legible en la zona del usuario. Si no es un instante, se trata como fecha de calendario. */
    fun formatInstantDate(value: String?, zone: ZoneId = ZoneId.systemDefault(), fallback: String = "—"): String {
        val local = localDateOf(value, zone) ?: return formatCalendarDate(value, fallback)
        return formatCalendarDate(local)
    }

    fun formatInstantDateTime(value: String?, zone: ZoneId = ZoneId.systemDefault(), fallback: String = "—"): String {
        val instant = parseInstant(value) ?: return formatCalendarDate(value, fallback)
        val z = instant.atZone(zone)
        return formatCalendarDate(z.toLocalDate()) + ", " + timeFormatter.format(z)
    }

    /** Inicio del día local como instante (para el parámetro `from`). */
    fun startOfDay(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Instant = date.atStartOfDay(zone).toInstant()

    /** Último milisegundo del día local (el backend trunca a milisegundos y trata `to` como inclusivo). */
    fun endOfDay(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Instant =
        date.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1)

    /** Los DatePicker de Material entregan medianoche UTC: se interpreta como fecha de calendario, nunca como instante local. */
    fun pickerMillisToDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(java.time.ZoneOffset.UTC).toLocalDate()

    fun dateToPickerMillis(date: LocalDate): Long = date.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
}
