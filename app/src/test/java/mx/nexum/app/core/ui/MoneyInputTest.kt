package mx.nexum.app.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyInputTest {
    private fun ok(raw: String, dec: Char = '.', grp: Char = ',') =
        (MoneyInput.parse(raw, dec, grp) as MoneyParse.Valid).canonical

    private fun err(raw: String, dec: Char = '.', grp: Char = ',') =
        (MoneyInput.parse(raw, dec, grp) as MoneyParse.Invalid).message

    @Test fun integersAreNormalizedToTwoDecimals() {
        assertEquals("1.00", ok("1")); assertEquals("100.00", ok("100")); assertEquals("500.00", ok("500"))
        assertEquals("1500.00", ok("1500")); assertEquals("1500.00", ok("1,500"))
    }

    @Test fun oneOrTwoDecimals() {
        assertEquals("100.50", ok("100.5")); assertEquals("100.50", ok("100.50")); assertEquals("0.50", ok("0.50"))
        assertEquals("0.50", ok(".5")); assertEquals("100.00", ok("100."))
    }

    @Test fun localeWithCommaDecimal() {
        assertEquals("100.50", ok("100,5", ',', '.')); assertEquals("1500.25", ok("1.500,25", ',', '.'))
        assertEquals("1500.00", ok("1.500", ',', '.'))
    }

    @Test fun ambiguousOrMalformedSeparatorsAreRejected() {
        assertTrue(err("1,5").contains("Formato")); assertTrue(err("1,50").contains("Formato"))
        assertTrue(err("1,2345").contains("Formato")); assertTrue(err("1.2.3").contains("un separador"))
    }

    @Test fun invalidValuesAreRejectedWithoutRounding() {
        assertEquals("El monto no puede ser negativo.", err("-5"))
        assertEquals("El monto debe ser mayor que cero.", err("0")); assertEquals("El monto debe ser mayor que cero.", err("0.00"))
        assertEquals("El monto admite como máximo dos decimales.", err("10.999"))
        assertEquals("Ingresa el monto.", err("  ")); assertTrue(err("abc").startsWith("Escribe solo números"))
        assertEquals("El monto supera el máximo permitido.", err("1000000000000"))
        assertEquals("999999999999.00", ok("999999999999"))
    }

    @Test fun canonicalMatchesContractPattern() {
        val pattern = Regex("""^(0|[1-9][0-9]{0,11})\.[0-9]{2}$""")
        listOf("007", "0.5", "12345.6", "1,234,567.89").forEach { assertTrue(pattern.matches(ok(it))) }
    }
}
