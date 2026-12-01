package mx.nexum.app.financial.data.streak

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.domain.streak.StreakCalculator
import mx.nexum.app.financial.domain.streak.StreakRepository
import mx.nexum.app.financial.domain.streak.StreakUpdate
import mx.nexum.app.financial.domain.streak.UserStreak
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

class StreakRepositoryImpl(
    private val store: StreakStore,
    private val fetchMovements: suspend () -> AuthResult<List<MovementOleada2Dto>>,
    private val isDemoActive: suspend () -> Boolean = { false },
    private val clock: Clock = Clock.systemDefaultZone()
) : StreakRepository {

    private val mutex = Mutex()

    override suspend fun load(activityRecordedNow: Boolean): StreakUpdate = mutex.withLock {
        val today = LocalDate.now(clock)
        val before = store.read()
        val demo = isDemoActive()
        val marked = if (activityRecordedNow) before.markActivity(today) else before
        if (!demo && marked != before) {
            store.write(marked)
        }

        val movementDates = fetchMovementDates() ?: return@withLock fallback(marked, today)

        val dates = movementDates.toMutableSet()
        marked.lastActivityDate?.let { date ->
            if (!date.isAfter(today)) dates.add(date)
        }

        val calculation = StreakCalculator.calculate(dates, today, before.longestStreak)
        var effective = calculation.userStreak
        if (activityRecordedNow && marked.lastActivityDate == today) {
            val optimistic = maxOf(effective.currentStreak, marked.currentStreak)
            if (optimistic > effective.currentStreak) {
                effective = UserStreak.from(
                    currentStreak = optimistic,
                    longestStreak = maxOf(calculation.longestStreak, optimistic),
                    completedToday = true,
                    lastActivityDate = today
                )
            }
        }

        val shouldCelebrate = before.lastActivityDate != today &&
            effective.completedToday &&
            effective.currentStreak > before.lastCelebratedStreak
        val celebrated = when {
            effective.currentStreak == 0 -> 0
            shouldCelebrate -> effective.currentStreak
            else -> before.lastCelebratedStreak
        }

        if (!demo) {
            store.write(
                StreakSnapshot(
                    currentStreak = effective.currentStreak,
                    longestStreak = maxOf(calculation.longestStreak, effective.longestStreak),
                    lastActivityDate = effective.lastActivityDate,
                    lastCelebratedStreak = celebrated
                )
            )
        }

        StreakUpdate(streak = effective, shouldCelebrate = shouldCelebrate)
    }

    private suspend fun fetchMovementDates(): Set<LocalDate>? {
        val result = try {
            fetchMovements()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Throwable) {
            return null
        }
        return when (result) {
            is AuthResult.Success -> result.data
                .mapNotNull { movement -> movement.occurredAt.toLocalDateOrNull(clock.zone) }
                .toSet()

            is AuthResult.Failure -> null
        }
    }

    private fun fallback(snapshot: StreakSnapshot, today: LocalDate): StreakUpdate {
        val last = snapshot.lastActivityDate
        val alive = last != null && !last.isAfter(today) && !last.isBefore(today.minusDays(1))
        val current = if (alive) maxOf(snapshot.currentStreak, 1) else 0
        val completedToday = last == today
        val streak = UserStreak.from(
            currentStreak = current,
            longestStreak = maxOf(snapshot.longestStreak, current),
            completedToday = completedToday,
            lastActivityDate = last?.takeIf { !it.isAfter(today) }
        )
        return StreakUpdate(streak = streak, shouldCelebrate = false)
    }

    override fun clear() {
        store.clear()
    }
}

internal fun String.toLocalDateOrNull(zone: ZoneId): LocalDate? {
    if (isBlank()) return null
    return runCatching { OffsetDateTime.parse(this).atZoneSameInstant(zone).toLocalDate() }
        .recoverCatching { Instant.parse(this).atZone(zone).toLocalDate() }
        .recoverCatching { LocalDate.parse(this) }
        .getOrNull()
}
