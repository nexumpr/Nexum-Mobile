package mx.nexum.app.financial.domain.streak

import java.time.LocalDate

data class UserStreak(
    val currentStreak: Int,
    val longestStreak: Int,
    val completedToday: Boolean,
    val lastActivityDate: LocalDate?,
    val stage: PiggyStage,
    val daysToNextStage: Int?,
    val progressFraction: Float
) {
    companion object {
        fun from(
            currentStreak: Int,
            longestStreak: Int,
            completedToday: Boolean,
            lastActivityDate: LocalDate?
        ): UserStreak {
            val safeCurrent = currentStreak.coerceAtLeast(0)
            val stage = PiggyStage.forDays(safeCurrent)
            val next = stage.next()
            val daysToNext = next?.let { (it.minDays - safeCurrent).coerceAtLeast(0) }
            val progress = when {
                next == null -> 1f
                stage == PiggyStage.SLEEPING -> 0f
                else -> ((safeCurrent - stage.minDays + 1).toFloat() / (next.minDays - stage.minDays))
                    .coerceIn(0f, 1f)
            }
            return UserStreak(
                currentStreak = safeCurrent,
                longestStreak = longestStreak.coerceAtLeast(safeCurrent),
                completedToday = completedToday,
                lastActivityDate = lastActivityDate,
                stage = stage,
                daysToNextStage = daysToNext,
                progressFraction = progress
            )
        }
    }
}
