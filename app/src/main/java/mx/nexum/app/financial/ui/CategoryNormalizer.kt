package mx.nexum.app.financial.ui

import java.util.Locale

internal object CategoryNormalizer {
    private val MAPPINGS = mapOf(
        "food" to "comida",
        "synthetic_demo_cat_food" to "comida",
        "alimentacion" to "comida",
        "alimentación" to "comida",
        "comida" to "comida",

        "services" to "servicios",
        "synthetic_demo_cat_services" to "servicios",
        "servicios" to "servicios",

        "housing" to "vivienda",
        "synthetic_demo_cat_housing" to "vivienda",
        "vivienda" to "vivienda",

        "transport" to "transporte",
        "synthetic_demo_cat_transport" to "transporte",
        "transporte" to "transporte",

        "health" to "salud",
        "salud" to "salud"
    )

    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "otros"
        val lower = trimmed.lowercase(Locale.ROOT)
        return MAPPINGS[lower] ?: trimmed
    }
}
