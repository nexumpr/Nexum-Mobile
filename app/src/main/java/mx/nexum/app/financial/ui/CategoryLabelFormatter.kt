package mx.nexum.app.financial.ui

import java.util.Locale

internal object CategoryLabelFormatter {
    private const val DEMO_PREFIX = "SYNTHETIC_DEMO_CAT_"

    private val KNOWN_LABELS = mapOf(
        "FOOD" to "Comida",
        "SYNTHETIC_DEMO_CAT_FOOD" to "Comida",
        "HOUSING" to "Vivienda",
        "SYNTHETIC_DEMO_CAT_HOUSING" to "Vivienda",
        "TRANSPORT" to "Transporte",
        "SYNTHETIC_DEMO_CAT_TRANSPORT" to "Transporte",
        "SERVICES" to "Servicios",
        "SYNTHETIC_DEMO_CAT_SERVICES" to "Servicios",
        "INCOME" to "Ingresos",
        "SYNTHETIC_DEMO_CAT_INCOME" to "Ingresos"
    )

    fun format(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return value
        val key = value.uppercase(Locale.ROOT)
        KNOWN_LABELS[key]?.let { return it }

        val cleaned = if (key.startsWith(DEMO_PREFIX)) {
            value.substring(DEMO_PREFIX.length)
        } else {
            value
        }
        return cleaned
            .replace('_', ' ')
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                word.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase(Locale.ROOT) }
            }
    }
}
