package mx.nexum.app.financial.domain.streak

data class StreakUpdate(
    val streak: UserStreak,
    val shouldCelebrate: Boolean
)

interface StreakRepository {
    suspend fun load(activityRecordedNow: Boolean = false): StreakUpdate
    fun clear()
}
