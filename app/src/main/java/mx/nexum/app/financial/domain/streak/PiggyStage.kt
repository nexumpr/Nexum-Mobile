package mx.nexum.app.financial.domain.streak

enum class PiggyStage(
    val minDays: Int,
    val title: String,
    val description: String
) {
    SLEEPING(0, "Puerquito Dormido", "Registra un movimiento hoy para despertarlo."),
    BABY(1, "Alcancía Bebé", "Cada día cuenta; sigue así."),
    SAVING(4, "Ahorrador Constante", "La constancia empieza a notarse."),
    BRONZE(8, "Puerquito de Bronce", "Tu racha ya tiene fuerza."),
    GOLD(15, "Puerquito Dorado", "Dos semanas de disciplina."),
    DIAMOND(30, "Puerquito Legendario", "Un mes completo de racha.");

    fun next(): PiggyStage? = entries.getOrNull(ordinal + 1)

    companion object {
        fun forDays(days: Int): PiggyStage = when {
            days >= DIAMOND.minDays -> DIAMOND
            days >= GOLD.minDays -> GOLD
            days >= BRONZE.minDays -> BRONZE
            days >= SAVING.minDays -> SAVING
            days >= BABY.minDays -> BABY
            else -> SLEEPING
        }
    }
}
