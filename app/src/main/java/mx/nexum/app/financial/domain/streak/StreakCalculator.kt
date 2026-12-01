package mx.nexum.app.financial.domain.streak

import java.time.LocalDate

data class StreakCalculation(
    val userStreak: UserStreak,
    val longestStreak: Int
)

object StreakCalculator {

    fun calculate(
        activityDates: Set<LocalDate>,
        today: LocalDate,
        persistedLongestStreak: Int
    ): StreakCalculation {
        val validDates = activityDates.filterTo(mutableSetOf()) { !it.isAfter(today) }
        val completedToday = validDates.contains(today)
        val current = countBackwards(validDates, today)
        val lastActivity = validDates.maxOrNull()
        val longest = maxOf(persistedLongestStreak, current)
        val streak = UserStreak.from(
            currentStreak = current,
            longestStreak = longest,
            completedToday = completedToday,
            lastActivityDate = lastActivity
        )
        return StreakCalculation(userStreak = streak, longestStreak = longest)
    }

    private fun countBackwards(dates: Set<LocalDate>, today: LocalDate): Int {
        val anchor = when {
            dates.contains(today) -> today
            dates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> return 0
        }
        var cursor = anchor
        var count = 0
        while (dates.contains(cursor)) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }
}
