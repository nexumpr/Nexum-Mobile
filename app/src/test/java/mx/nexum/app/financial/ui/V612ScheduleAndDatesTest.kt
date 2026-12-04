package mx.nexum.app.financial.ui

import mx.nexum.app.core.ui.DateFormats
import mx.nexum.app.financial.data.dto.GoalOleada2Dto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class V612ScheduleAndDatesTest {
    private fun d(s: String) = LocalDate.parse(s)

    @Test
    fun casoReportadoSemanalConVencimientoACatorceMasOchoDiasEsIncoherente() {
        assertFalse(RecurringSchedule.isCoherent(d("2026-12-03"), d("2026-12-25"), "weekly"))
        val result = validateRecurringCreate("Agua", "50.00", "MXN", "weekly", "2026-12-03", "2026-12-25", "expense")
        assertTrue(result is RecurringValidationResult.Invalid)
        assertTrue((result as RecurringValidationResult.Invalid).message.contains("incoherent_schedule"))
        assertTrue(RecurringSchedule.isCoherent(d("2026-12-03"), d("2026-12-24"), "weekly"))
        assertTrue(validateRecurringCreate("Agua", "50.00", "MXN", "weekly", "2026-12-03", "2026-12-24", "expense") is RecurringValidationResult.Valid)
    }

    @Test
    fun todasLasFrecuenciasValidanSusOcurrencias() {
        val start = d("2026-01-15")
        val cases = mapOf("weekly" to "2026-01-22", "fortnightly" to "2026-01-29", "monthly" to "2026-02-15",
            "bimonthly" to "2026-03-15", "quarterly" to "2026-04-15", "semiannual" to "2026-07-15", "annual" to "2027-01-15")
        cases.forEach { (f, next) ->
            assertTrue("$f $next", RecurringSchedule.isCoherent(start, d(next), f))
            assertTrue(RecurringSchedule.isCoherent(start, start, f))
            assertFalse("$f invalida", RecurringSchedule.isCoherent(start, d(next).plusDays(1), f))
        }
        assertFalse(RecurringSchedule.isCoherent(start, d("2026-01-14"), "monthly"))
        assertFalse(RecurringSchedule.isCoherent(start, d("2026-02-15"), "daily"))
    }

    @Test
    fun finDeMesYBisiestoRecortanDesdeElInicio() {
        assertTrue(RecurringSchedule.isCoherent(d("2027-01-31"), d("2027-02-28"), "monthly"))
        assertTrue(RecurringSchedule.isCoherent(d("2027-01-31"), d("2027-03-31"), "monthly"))
        assertFalse(RecurringSchedule.isCoherent(d("2027-01-31"), d("2027-03-28"), "monthly"))
        assertTrue(RecurringSchedule.isCoherent(d("2028-01-31"), d("2028-02-29"), "monthly"))
        assertTrue(RecurringSchedule.isCoherent(d("2028-02-29"), d("2029-02-28"), "annual"))
    }

    @Test
    fun cambioDeFrecuenciaOInicioRecalculaLaSugerencia() {
        val today = d("2026-12-10")
        assertEquals(d("2026-12-10"), RecurringSchedule.suggestNext(d("2026-12-03"), "weekly", today))
        assertEquals(d("2026-12-17"), RecurringSchedule.suggestNext(d("2026-12-03"), "fortnightly", today))
        assertEquals(d("2027-01-03"), RecurringSchedule.suggestNext(d("2026-12-03"), "monthly", today))
        assertEquals(d("2026-12-20"), RecurringSchedule.suggestNext(d("2026-12-20"), "weekly", today))
        // La sugerencia siempre es coherente con la regla.
        listOf("weekly", "fortnightly", "monthly", "bimonthly", "quarterly", "semiannual", "annual").forEach { f ->
            val n = RecurringSchedule.suggestNext(d("2026-12-03"), f, today)!!
            assertTrue(RecurringSchedule.isCoherent(d("2026-12-03"), n, f))
        }
    }

    @Test
    fun montosEnterosYDecimalesSeAceptan() {
        listOf("50", "50.5", "50.50", "1,250.00").forEach {
            assertTrue(it, validateRecurringCreate("Agua", canonicalMoney(it)!!, "MXN", "weekly", "2026-12-03", "2026-12-10", "expense") is RecurringValidationResult.Valid)
        }
    }

    @Test
    fun instanteUtcNocturnoSeMuestraEnFechaLocal() {
        val mx = ZoneId.of("America/Mexico_City")
        // 3 dic 21:30 hora de México = 4 dic 03:30 UTC
        val instant = "2026-12-04T03:30:00Z"
        assertEquals(d("2026-12-03"), DateFormats.localDateOf(instant, mx))
        assertEquals(d("2026-12-04"), DateFormats.localDateOf(instant, ZoneId.of("UTC")))
        assertTrue(DateFormats.formatInstantDate(instant, mx).startsWith("3 de dic"))
        assertTrue(DateFormats.formatInstantDateTime(instant, mx).endsWith("21:30"))
    }

    @Test
    fun fechasDeCalendarioNoSeDesplazan() {
        assertEquals("25 de dic de 2026", DateFormats.formatCalendarDate("2026-12-25"))
        assertEquals("25 de dic de 2026", DateFormats.formatCalendarDate("2026-12-25T00:00:00Z"))
        assertEquals("—", DateFormats.formatCalendarDate(""))
    }

    @Test
    fun rangoIncluyeElUltimoDiaYUsaZonaLocal() {
        val mx = ZoneId.of("America/Mexico_City")
        val day = d("2026-12-03")
        val from = DateFormats.startOfDay(day, mx)
        val to = DateFormats.endOfDay(day, mx)
        assertEquals("2026-12-03T06:00:00Z", from.toString())
        assertEquals("2026-12-04T05:59:59.999Z", to.toString())
        // Movimiento de las 21:30 locales (04:30 UTC del día siguiente) queda dentro del día 3.
        val inside = DateFormats.parseInstant("2026-12-04T03:30:00Z")!!
        assertTrue(!inside.isBefore(from) && !inside.isAfter(to))
        val next = DateFormats.parseInstant("2026-12-04T06:00:00Z")!!
        assertTrue(next.isAfter(to))
    }

    @Test
    fun datePickerEntregaMedianocheUtcComoFechaDeCalendario() {
        val millis = DateFormats.dateToPickerMillis(d("2026-12-03"))
        assertEquals(d("2026-12-03"), DateFormats.pickerMillisToDate(millis))
        val prev = java.util.TimeZone.getDefault()
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/Mexico_City"))
            assertEquals(d("2026-12-03"), DateFormats.pickerMillisToDate(millis))
        } finally { java.util.TimeZone.setDefault(prev) }
    }

    @Test
    fun metaHistoricaSinDatosNoInventaNombre() {
        val goals = listOf(GoalOleada2Dto("g1", "Viaje", "1000.00", "0.00", "MXN", "2027-12-31", "active", 1))
        assertEquals("Viaje", contributionGoalName(goals, "g1"))
        assertEquals("Meta no disponible", contributionGoalName(goals, "borrada"))
        assertNull(DateFormats.localDateOf("no-fecha"))
    }
}
