package mx.nexum.app.financial.data.streak

import java.time.LocalDate

data class StreakSnapshot(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActivityDate: LocalDate? = null,
    val lastCelebratedStreak: Int = 0
) {
    fun markActivity(date: LocalDate): StreakSnapshot {
        val updatedCurrent = when {
            lastActivityDate == date -> maxOf(currentStreak, 1)
            lastActivityDate == date.minusDays(1) -> currentStreak + 1
            else -> 1
        }
        return copy(
            currentStreak = updatedCurrent,
            longestStreak = maxOf(longestStreak, updatedCurrent),
            lastActivityDate = date
        )
    }
}

interface StreakStore {
    suspend fun read(): StreakSnapshot
    suspend fun write(snapshot: StreakSnapshot)
    fun clear()
}
