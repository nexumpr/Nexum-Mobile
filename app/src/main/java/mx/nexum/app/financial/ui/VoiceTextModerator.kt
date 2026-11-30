package mx.nexum.app.financial.ui

internal object VoiceTextModerator {
    private const val REJECTION_MESSAGE = "El texto contiene lenguaje no permitido. Usa palabras neutras."

    private val BLOCKED_TERMS = listOf(
        "idiota",
        "estupido",
        "imbecil",
        "tonto",
        "basura",
        "odio",
        "matar",
        "asesinar",
        "violar",
        "golpear",
        "atacar",
        "amenazar"
    )

    private val BLOCKED_PATTERNS = BLOCKED_TERMS.map { term ->
        Regex("\\b${Regex.escape(term)}\\b")
    }

    fun moderate(raw: String): String? {
        val normalized = normalize(raw)
        return if (BLOCKED_PATTERNS.any { it.containsMatchIn(normalized) }) REJECTION_MESSAGE else null
    }

    private fun normalize(raw: String): String = raw
        .lowercase()
        .replace('á', 'a')
        .replace('é', 'e')
        .replace('í', 'i')
        .replace('ó', 'o')
        .replace('ú', 'u')
        .replace('ñ', 'n')
        .replace(Regex("[^a-z0-9\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}
