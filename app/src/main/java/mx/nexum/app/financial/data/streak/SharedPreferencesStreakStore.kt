package mx.nexum.app.financial.data.streak

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

class SharedPreferencesStreakStore(
    private val preferences: SharedPreferences
) : StreakStore {

    override suspend fun read(): StreakSnapshot = withContext(Dispatchers.IO) {
        StreakSnapshot(
            currentStreak = preferences.getInt(KEY_CURRENT_STREAK, 0),
            longestStreak = preferences.getInt(KEY_LONGEST_STREAK, 0),
            lastActivityDate = preferences.getString(KEY_LAST_ACTIVITY_DATE, null)
                ?.let { value -> runCatching { LocalDate.parse(value) }.getOrNull() },
            lastCelebratedStreak = preferences.getInt(KEY_LAST_CELEBRATED_STREAK, 0)
        )
    }

    override suspend fun write(snapshot: StreakSnapshot) = withContext(Dispatchers.IO) {
        preferences.edit()
            .putInt(KEY_CURRENT_STREAK, snapshot.currentStreak)
            .putInt(KEY_LONGEST_STREAK, snapshot.longestStreak)
            .putString(KEY_LAST_ACTIVITY_DATE, snapshot.lastActivityDate?.toString())
            .putInt(KEY_LAST_CELEBRATED_STREAK, snapshot.lastCelebratedStreak)
            .commit()
        Unit
    }

    override fun clear() {
        preferences.edit().clear().commit()
    }

    companion object {
        const val FILE_NAME = "streak_prefs"
        const val KEY_CURRENT_STREAK = "current_streak"
        const val KEY_LONGEST_STREAK = "longest_streak"
        const val KEY_LAST_ACTIVITY_DATE = "last_activity_date"
        const val KEY_LAST_CELEBRATED_STREAK = "last_celebrated_streak"
    }
}
