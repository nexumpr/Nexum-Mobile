package mx.nexum.app.financial.domain.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementDescriptionExtractorTest {
    private fun s(text: String, type: String = "expense", amount: String? = null) =
        MovementDescriptionExtractor.suggest(text, type, amount)

    @Test fun acceptanceExamples() {
        assertEquals("Gasto", s("Gasté $50"))
        assertEquals("Comida", s("Gasté 50 pesos en comida"))
        assertEquals("Internet", s("Pagué 600 pesos de internet"))
        assertEquals("Audífonos", s("Compré unos audífonos por 500 pesos"))
        assertEquals("Trabajo", s("Recibí 2000 pesos de un trabajo", "income"))
        assertEquals("Vacaciones", s("Ahorré 300 pesos para vacaciones", "saving"))
        assertEquals("iPhone 15", s("Compré un iPhone 15 por 8000 pesos"))
        assertEquals("Gasolina", s("Gasté 125.50 pesos en gasolina"))
        assertEquals("Café", s("Gasté cincuenta pesos en café"))
        assertEquals("Renta", s("Pagué $1,250.00 de renta"))
    }

    @Test fun moneyExpressionsInMexicanSpanish() {
        assertEquals("Tacos", s("Gasté 200 pesos en tacos"))
        assertEquals("Tacos", s("Gasté $200 MXN en tacos"))
        assertEquals("Tacos", s("Gasté 200 varos en tacos"))
        assertEquals("Viaje", s("Pagué 2 mil pesos del viaje"))
        assertEquals("Mudanza", s("Gasté veinte mil pesos en la mudanza"))
        assertEquals("Mercado", s("Gasté ciento veinticinco pesos en el mercado"))
    }

    @Test fun numbersThatBelongToTheConceptAreKept() {
        assertEquals("Tres tacos", s("Compré tres tacos por cincuenta pesos"))
        assertEquals("Galaxy S24", s("Compré un Galaxy S24 por $15,000"))
        assertEquals("Boletos para 4 personas", s("Pagué 800 pesos por boletos para 4 personas"))
    }

    @Test fun bareNumberIsRemovedOnlyWhenItMatchesE075Amount() {
        assertEquals("Audífonos", s("Compré unos audífonos por 500", amount = "500.00"))
        assertEquals("Audífonos por 500", s("Compré unos audífonos por 500", amount = "300.00"))
        assertEquals("Audífonos por 500", s("Compré unos audífonos por 500"))
    }

    @Test fun ambiguousOrEmptyFallsBackToGenericByType() {
        assertEquals("Gasto", s("Gasté mucho"))
        assertEquals("Ingreso", s("Recibí 500 pesos", "income"))
        assertEquals("Ahorro", s("Ahorré $300", "saving"))
        assertEquals("Gasto", s("   "))
    }

    @Test fun keepsAccentsAndRespectsLimit() {
        assertEquals("Música y películas", s("Gasté 100 pesos en música y películas"))
        val long = s("Gasté 10 pesos en " + "a".repeat(300))
        assertTrue(long.length in 1..120)
    }

    @Test fun plainConceptWithoutMoneyIsKeptAndCapitalized() {
        assertEquals("Comida", s("comida"))
    }
}
