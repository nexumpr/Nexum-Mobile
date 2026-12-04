package mx.nexum.app.financial.domain.voice

import java.math.BigDecimal

/**
 * Sugiere el concepto de un movimiento a partir de la transcripción dictada, sin tocar el importe:
 * el monto sigue viniendo de E075. Solo elimina expresiones monetarias y palabras introductorias
 * identificables con seguridad; los números que forman parte del concepto ("iPhone 15") se conservan.
 * Es una sugerencia editable: ante ambigüedad devuelve una descripción genérica según el tipo.
 */
object MovementDescriptionExtractor {
    const val MAX_LENGTH = 120

    fun genericFor(type: String): String = when (type.lowercase()) {
        "income" -> "Ingreso"
        "saving" -> "Ahorro"
        else -> "Gasto"
    }

    private const val NUMBER_WORD =
        "(?:cero|un|uno|una|dos|tres|cuatro|cinco|seis|siete|ocho|nueve|diez|once|doce|trece|catorce|quince|" +
            "diecis[eé]is|diecisiete|dieciocho|diecinueve|veinte|veinti[uú]n|veintiuno|veintid[oó]s|veintitr[eé]s|" +
            "veinticuatro|veinticinco|veintis[eé]is|veintisiete|veintiocho|veintinueve|treinta|cuarenta|cincuenta|" +
            "sesenta|setenta|ochenta|noventa|cien|ciento|doscientos|doscientas|trescientos|trescientas|cuatrocientos|" +
            "cuatrocientas|quinientos|quinientas|seiscientos|seiscientas|setecientos|setecientas|ochocientos|ochocientas|" +
            "novecientos|novecientas|mil|mill[oó]n|millones|medio|media|y)"
    private const val CURRENCY = "(?:pesos?(?:\\s+mexicanos)?|mxn|m\\.n\\.|varos|baros|lanas)"

    private val symbolAmount = Regex("""\$\s*\d[\d,]*(?:\.\d+)?(?:\s*(?:mil|millones|mill[oó]n))?(?:\s*(?:$CURRENCY))?(?![\p{L}\d])""", RegexOption.IGNORE_CASE)
    private val numericWithCurrency = Regex("""(?<![\p{L}\d.,])\d[\d,]*(?:\.\d+)?(?:\s+(?:mil|millones|mill[oó]n))?\s*$CURRENCY(?![\p{L}])""", RegexOption.IGNORE_CASE)
    private val wordsWithCurrency = Regex("""(?<![\p{L}])(?:$NUMBER_WORD)(?:\s+$NUMBER_WORD)*\s+$CURRENCY(?![\p{L}])""", RegexOption.IGNORE_CASE)
    private val bareNumber = Regex("""(?<![\p{L}\d.,])\d[\d,]*(?:\.\d+)?(?![\p{L}\d])""")

    private val leadingFiller = Regex("""^(?:hoy|ayer|anoche|ya|acabo\s+de|esta\s+(?:ma[ñn]ana|tarde|noche))\s+""", RegexOption.IGNORE_CASE)
    private val leadingVerb = Regex(
        """^(?:me\s+gast[eé]|se\s+me\s+fueron|me\s+cost[oó]|me\s+pagaron|me\s+depositaron|me\s+transfirieron|me\s+dieron|""" +
            """gast[eé]|pagu[eé]|compr[eé]|recib[ií]|ahorr[eé]|cobr[eé]|deposit[eé]|invert[ií]|aport[eé]|transfer[ií]|ingres[eé]|apart[eé]|guard[eé]|""" +
            """fueron|fue|son|es)(?![\p{L}\d])\s*""",
        RegexOption.IGNORE_CASE
    )
    private val leadingConnector = Regex("""^(?:en|de|del|por|para|a|al|con|que|la|el|los|las|un|una|unos|unas)\s+""", RegexOption.IGNORE_CASE)
    private val trailingConnector = Regex("""\s+(?:por|de|en|a|con|para|que|y)$""", RegexOption.IGNORE_CASE)
    private val vague = setOf("mucho", "poco", "bastante", "demasiado", "algo", "todo", "nada", "esto", "eso", "cosas", "varias", "varios")

    /**
     * @param knownAmount importe interpretado por E075; permite quitar un número suelto ("por 500") solo si
     * coincide numéricamente con él. No se usa para calcular ningún importe.
     */
    fun suggest(transcript: String, type: String, knownAmount: String? = null): String {
        var text = transcript.trim().trim('"', '\'', '«', '»', '“', '”').replace(Regex("\\s+"), " ")
        if (text.isEmpty()) return genericFor(type)

        text = symbolAmount.replace(text, " ")
        text = numericWithCurrency.replace(text, " ")
        text = wordsWithCurrency.replace(text, " ")
        val known = knownAmount?.trim()?.toBigDecimalOrNull()
        if (known != null) {
            text = bareNumber.replace(text) { m ->
                val value = m.value.replace(",", "").toBigDecimalOrNull()
                val before = text.substring(0, m.range.first).trimEnd().split(' ').lastOrNull()?.lowercase()
                if (value != null && value.compareTo(known) == 0 && before in setOf("por", "de", "en", "a", "con")) " " else m.value
            }
        }
        text = text.replace(Regex("\\s+"), " ").trim()

        text = leadingFiller.replace(text, "")
        text = leadingVerb.replace(text, "")
        // Conectores y artículos iniciales y finales (en, de, por, para, un…): se eliminan en bucle.
        var changed = true
        while (changed) {
            changed = false
            val a = leadingConnector.replace(text, "")
            val b = trailingConnector.replace(a, "")
            if (b != text) { text = b.trim(); changed = true }
        }
        text = text.trim(' ', ',', '.', ';', ':', '-', '¡', '!', '¿', '?')

        if (text.length < 2 || text.lowercase() in vague || text.lowercase().substringBefore(' ') in vague) return genericFor(type)
        return capitalize(text).take(MAX_LENGTH).trim()
    }

    /** "comida" → "Comida"; conserva marcas con mayúsculas internas ("iPhone 15"). */
    private fun capitalize(text: String): String {
        val first = text.substringBefore(' ')
        if (first.drop(1).any { it.isUpperCase() }) return text
        return text.replaceFirstChar { it.uppercase() }
    }
}
