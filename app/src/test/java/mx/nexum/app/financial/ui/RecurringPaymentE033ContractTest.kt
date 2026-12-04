package mx.nexum.app.financial.ui

import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.TimeZone

class RecurringPaymentE033ContractTest {

    @Test
    fun payloadE033SerializaFechasLocalesYDueDay() {
        val result = validateRecurringCreate(
            name = "Renta",
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-28",
            type = "expense"
        )

        assertTrue(result is RecurringValidationResult.Valid)
        val request = (result as RecurringValidationResult.Valid).request
        val json = Gson().toJson(request)
        val payload = JsonParser.parseString(json).asJsonObject

        assertEquals("Renta", payload.get("name").asString)
        assertEquals("3500.00", payload.get("amount").asString)
        assertEquals("MXN", payload.get("currency").asString)
        assertEquals("monthly", payload.get("frequency").asString)
        assertEquals("2026-11-28", payload.get("startDate").asString)
        assertEquals("2026-12-28", payload.get("nextDueDate").asString)
        assertEquals("expense", payload.get("type").asString)
        assertEquals(28, payload.get("dueDay").asInt)
        assertFalse(payload.toString().contains("T00:00"))
        assertFalse(payload.has("categoryId"))
    }

    @Test
    fun payloadE033AplicaReglaDeDueDay() {
        val weekly = validateRecurringCreate(
            name = "Gimnasio",
            rawAmount = "500.00",
            currency = "MXN",
            frequency = "weekly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-26",
            type = "expense"
        )
        assertTrue(weekly is RecurringValidationResult.Valid)
        assertEquals(null, (weekly as RecurringValidationResult.Valid).request.dueDay)

        val day31 = validateRecurringCreate(
            name = "Seguro",
            rawAmount = "900.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-10-31",
            nextDueDate = "2026-12-31",
            type = "expense"
        )
        assertTrue(day31 is RecurringValidationResult.Valid)
        assertEquals(null, (day31 as RecurringValidationResult.Valid).request.dueDay)

        val nextDate = LocalDate.of(2026, 12, 28)
        assertTrue(isValidRecurringDueDay("monthly", nextDate, 28))
        assertTrue(isValidRecurringDueDay("weekly", nextDate, null))
        assertFalse(isValidRecurringDueDay("monthly", nextDate, 1))
    }

    @Test
    fun datePickerMillisSeConvierteEnUTCSinDesplazamiento() {
        val previous = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Mexico_City"))
            val millis = Instant.parse("2026-11-28T00:00:00Z").toEpochMilli()

            val date = datePickerMillisToLocalDate(millis)

            assertEquals("2026-11-28", formatRecurringDate(date))
        } finally {
            TimeZone.setDefault(previous)
        }
    }

    @Test
    fun validacionE033RechazaCamposInvalidos() {
        val reversed = validateRecurringCreate(
            name = "Renta",
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-12-01",
            nextDueDate = "2026-11-01",
            type = "expense"
        )
        assertTrue(reversed is RecurringValidationResult.Invalid)
        assertTrue((reversed as RecurringValidationResult.Invalid).message.contains("nextDueDate"))

        val timestamp = validateRecurringCreate(
            name = "Renta",
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-11-28T00:00:00Z",
            nextDueDate = "2026-12-28",
            type = "expense"
        )
        assertTrue(timestamp is RecurringValidationResult.Invalid)
        assertTrue((timestamp as RecurringValidationResult.Invalid).message.contains("startDate"))

        val zeroAmount = validateRecurringCreate(
            name = "Renta",
            rawAmount = "0.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-28",
            type = "expense"
        )
        assertTrue(zeroAmount is RecurringValidationResult.Invalid)
        assertTrue((zeroAmount as RecurringValidationResult.Invalid).message.contains("amount"))

        val aliasFrequency = validateRecurringCreate(
            name = "Renta",
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "biweekly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-28",
            type = "expense"
        )
        assertTrue(aliasFrequency is RecurringValidationResult.Invalid)
        assertTrue((aliasFrequency as RecurringValidationResult.Invalid).message.contains("frequency"))

        val invalidType = validateRecurringCreate(
            name = "Renta",
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-28",
            type = "ingreso"
        )
        assertTrue(invalidType is RecurringValidationResult.Invalid)
        assertTrue((invalidType as RecurringValidationResult.Invalid).message.contains("type"))

        val longName = "N".repeat(121)
        val invalidName = validateRecurringCreate(
            name = longName,
            rawAmount = "3500.00",
            currency = "MXN",
            frequency = "monthly",
            startDate = "2026-11-28",
            nextDueDate = "2026-12-28",
            type = "expense"
        )
        assertTrue(invalidName is RecurringValidationResult.Invalid)
        assertTrue((invalidName as RecurringValidationResult.Invalid).message.contains("name"))

        assertEquals(null, normalizeRecurringAmount("3500"))
        assertEquals(null, normalizeRecurringAmount("3500,00"))
        assertEquals("3500.00", normalizeRecurringAmount("3500.00"))
    }
}
