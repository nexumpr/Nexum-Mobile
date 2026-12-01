package mx.nexum.app.financial.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryLabelFormatterTest {

    @Test
    fun mapeaCategoriasConocidasEnAmbosCasings() {
        val casos = mapOf(
            "SYNTHETIC_DEMO_CAT_FOOD" to "Comida",
            "synthetic_demo_cat_food" to "Comida",
            "food" to "Comida",
            "SYNTHETIC_DEMO_CAT_HOUSING" to "Vivienda",
            "synthetic_demo_cat_housing" to "Vivienda",
            "housing" to "Vivienda",
            "SYNTHETIC_DEMO_CAT_TRANSPORT" to "Transporte",
            "synthetic_demo_cat_transport" to "Transporte",
            "transport" to "Transporte",
            "SYNTHETIC_DEMO_CAT_SERVICES" to "Servicios",
            "synthetic_demo_cat_services" to "Servicios",
            "services" to "Servicios",
            "SYNTHETIC_DEMO_CAT_INCOME" to "Ingresos",
            "synthetic_demo_cat_income" to "Ingresos",
            "income" to "Ingresos",
            "  food  " to "Comida"
        )

        casos.forEach { (raw, esperado) ->
            assertEquals(raw, esperado, CategoryLabelFormatter.format(raw))
        }
    }

    @Test
    fun limpiaPrefijoDesconocidoYCapitalizaCadaPalabra() {
        val casos = mapOf(
            "SYNTHETIC_DEMO_CAT_EDUCATION" to "Education",
            "synthetic_demo_cat_education" to "Education",
            "SYNTHETIC_DEMO_CAT_HOME_OFFICE" to "Home Office",
            "synthetic_demo_cat_home_office" to "Home Office",
            "SYNTHETIC_DEMO_CAT_health" to "Health"
        )

        casos.forEach { (raw, esperado) ->
            assertEquals(raw, esperado, CategoryLabelFormatter.format(raw))
        }
    }

    @Test
    fun conservaTextoPlanoRecortadoYDevuelveVacio() {
        assertEquals("Otros", CategoryLabelFormatter.format("otros"))
        assertEquals("Home Office", CategoryLabelFormatter.format("  home   office  "))
        assertEquals("", CategoryLabelFormatter.format(""))
        assertEquals("", CategoryLabelFormatter.format("   "))
    }
}
