package mx.nexum.app.financial.data.streak

import kotlinx.coroutines.test.runTest
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.MovementOleada2Dto
import mx.nexum.app.financial.domain.streak.PiggyStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class StreakRepositoryTest {

    private val today: LocalDate = LocalDate.of(2026, 11, 30)
    private val clock: Clock = Clock.fixed(
        Instant.parse("2026-11-30T12:00:00Z"),
        ZoneOffset.UTC
    )

    private class FakeStreakStore(var snapshot: StreakSnapshot = StreakSnapshot()) : StreakStore {
        var writes: Int = 0

        override suspend fun read(): StreakSnapshot = snapshot

        override suspend fun write(snapshot: StreakSnapshot) {
            this.snapshot = snapshot
            writes++
        }

        override fun clear() {
            snapshot = StreakSnapshot()
        }
    }

    private fun movement(occurredAt: String): MovementOleada2Dto = MovementOleada2Dto(
        id = "mov-$occurredAt",
        type = "expense",
        amount = "10.0",
        categoryId = "cat",
        description = "movimiento sintético",
        occurredAt = occurredAt,
        version = 1
    )

    private fun movements(vararg dates: LocalDate): AuthResult<List<MovementOleada2Dto>> =
        AuthResult.Success(dates.map { movement("${it}T12:00:00Z") })

    private fun repository(
        store: StreakStore,
        result: AuthResult<List<MovementOleada2Dto>>,
        demo: Boolean = false
    ): StreakRepositoryImpl = StreakRepositoryImpl(
        store = store,
        fetchMovements = { result },
        isDemoActive = { demo },
        clock = clock
    )

    @Test
    fun calculaRachaDeTresDiasYCompletaHoy() = runTest {
        val store = FakeStreakStore()
        val update = repository(
            store,
            movements(today, today.minusDays(1), today.minusDays(2))
        ).load()

        assertEquals(3, update.streak.currentStreak)
        assertEquals(PiggyStage.BABY, update.streak.stage)
        assertTrue(update.streak.completedToday)
        assertTrue(update.shouldCelebrate)
        assertEquals(today, store.snapshot.lastActivityDate)
        assertEquals(3, store.snapshot.longestStreak)
    }

    @Test
    fun soloAyerMantieneLaRachaSinCompletarHoy() = runTest {
        val store = FakeStreakStore()
        val update = repository(store, movements(today.minusDays(1))).load()

        assertEquals(1, update.streak.currentStreak)
        assertFalse(update.streak.completedToday)
        assertEquals(today.minusDays(1), update.streak.lastActivityDate)
    }

    @Test
    fun actividadViejaReiniciaLaRachaYConservaRecord() = runTest {
        val store = FakeStreakStore(
            StreakSnapshot(
                currentStreak = 5,
                longestStreak = 9,
                lastActivityDate = today.minusDays(2),
                lastCelebratedStreak = 5
            )
        )
        val update = repository(store, AuthResult.Success(emptyList())).load()

        assertEquals(0, update.streak.currentStreak)
        assertEquals(PiggyStage.SLEEPING, update.streak.stage)
        assertEquals(9, update.streak.longestStreak)
        assertEquals(0, store.snapshot.lastCelebratedStreak)
    }

    @Test
    fun celebracionOcurreUnaSolaVez() = runTest {
        val store = FakeStreakStore()
        val repo = repository(store, movements(today, today.minusDays(1)))

        val first = repo.load()
        val second = repo.load()

        assertTrue(first.shouldCelebrate)
        assertFalse(second.shouldCelebrate)
        assertEquals(2, store.snapshot.lastCelebratedStreak)
    }

    @Test
    fun siFallaLaRedUsaLaRachaPersistida() = runTest {
        val store = FakeStreakStore(
            StreakSnapshot(
                currentStreak = 4,
                longestStreak = 6,
                lastActivityDate = today.minusDays(1),
                lastCelebratedStreak = 4
            )
        )
        val update = repository(
            store,
            AuthResult.Failure(AuthError(AuthErrorKind.NETWORK, "sin red", retryable = true))
        ).load()

        assertEquals(4, update.streak.currentStreak)
        assertFalse(update.streak.completedToday)
        assertFalse(update.shouldCelebrate)
        assertEquals(0, store.writes)
    }

    @Test
    fun actividadRecienRegistradaEsOptimistaAntesDeQueLlegueElMovimiento() = runTest {
        val store = FakeStreakStore(
            StreakSnapshot(
                currentStreak = 5,
                longestStreak = 5,
                lastActivityDate = today.minusDays(1),
                lastCelebratedStreak = 5
            )
        )
        val update = repository(store, AuthResult.Success(emptyList())).load(activityRecordedNow = true)

        assertEquals(6, update.streak.currentStreak)
        assertTrue(update.streak.completedToday)
        assertTrue(update.shouldCelebrate)
        assertEquals(6, store.snapshot.currentStreak)
        assertEquals(today, store.snapshot.lastActivityDate)
    }

    @Test
    fun demoNoPersisteLaRacha() = runTest {
        val store = FakeStreakStore()
        val update = repository(store, movements(today), demo = true).load()

        assertEquals(1, update.streak.currentStreak)
        assertTrue(update.streak.completedToday)
        assertEquals(0, store.writes)
    }

    @Test
    fun occurredAtConOffsetSeConvierteALaZonaDelReloj() = runTest {
        val store = FakeStreakStore()
        val update = repository(
            store,
            AuthResult.Success(listOf(movement("2026-11-29T23:30:00-06:00")))
        ).load()

        assertEquals(1, update.streak.currentStreak)
        assertTrue(update.streak.completedToday)
    }
}
