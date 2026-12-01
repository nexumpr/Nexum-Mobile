package mx.nexum.app.financial.domain.streak

class GetUserStreakUseCase(
    private val repository: StreakRepository
) {
    suspend fun refresh(activityRecordedNow: Boolean = false): StreakUpdate =
        repository.load(activityRecordedNow)

    fun clear() = repository.clear()
}
