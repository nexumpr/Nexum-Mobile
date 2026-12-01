package mx.nexum.app.financial.ui

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.FinancialSummaryResponse
import mx.nexum.app.financial.domain.streak.GetUserStreakUseCase
import mx.nexum.app.financial.domain.streak.StreakRepository
import mx.nexum.app.financial.domain.streak.StreakUpdate
import mx.nexum.app.financial.domain.streak.UserStreak
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class FinancialSummaryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val today: LocalDate = LocalDate.of(2026, 11, 30)

    private class FakeStreakRepository(
        private val updates: MutableList<StreakUpdate>
    ) : StreakRepository {
        var cleared: Boolean = false

        override suspend fun load(activityRecordedNow: Boolean): StreakUpdate =
            updates.removeAt(0)

        override fun clear() {
            cleared = true
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repository: StreakRepository): FinancialSummaryViewModel =
        FinancialSummaryViewModel(
            loadSummaryData = {
                AuthResult.Success(FinancialSummaryResponse(income = 1500.0, available = 900.0))
            },
            getUserStreakUseCase = GetUserStreakUseCase(repository)
        )

    @Test
    fun cargaResumenYRachaAlIniciar() = runTest(testDispatcher) {
        val repository = FakeStreakRepository(
            mutableListOf(
                StreakUpdate(UserStreak.from(3, 3, true, today), shouldCelebrate = false)
            )
        )

        val vm = viewModel(repository)
        advanceUntilIdle()

        assertEquals(1500.0, vm.uiState.value.summary?.income ?: 0.0, 0.0)
        assertEquals(3, vm.uiState.value.streak?.currentStreak)
        assertTrue(vm.uiState.value.streak?.completedToday == true)
    }

    @Test
    fun refrescarRachaEmiteEfectoDeSubida() = runTest(testDispatcher) {
        val repository = FakeStreakRepository(
            mutableListOf(
                StreakUpdate(UserStreak.from(1, 1, true, today), shouldCelebrate = false),
                StreakUpdate(UserStreak.from(2, 2, true, today), shouldCelebrate = true)
            )
        )
        val vm = viewModel(repository)
        advanceUntilIdle()

        var effect: FinancialSummaryEffect? = null
        val collector = launch(start = CoroutineStart.UNDISPATCHED) {
            effect = vm.effects.first()
        }

        vm.onIntent(FinancialSummaryIntent.RefreshStreak(activityRecordedNow = true))
        advanceUntilIdle()

        assertTrue(effect is FinancialSummaryEffect.StreakLevelUp)
        assertEquals(2, vm.uiState.value.streak?.currentStreak)
        collector.cancel()
    }
}
