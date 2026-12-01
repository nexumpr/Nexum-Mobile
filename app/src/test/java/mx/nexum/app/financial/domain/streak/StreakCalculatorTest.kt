package mx.nexum.app.financial.domain.streak

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val today: LocalDate = LocalDate.of(2026, 11, 30)

    private fun dates(vararg daysAgo: Long): Set<LocalDate> =
        daysAgo.map { today.minusDays(it) }.toSet()

    @Test
    fun sinActividadDevuelvePuerquitoDormido() {
        val result = StreakCalculator.calculate(emptySet(), today, persistedLongestStreak = 0)

        assertEquals(0, result.userStreak.currentStreak)
        assertEquals(PiggyStage.SLEEPING, result.userStreak.stage)
        assertFalse(result.userStreak.completedToday)
        assertNull(result.userStreak.lastActivityDate)
        assertEquals(0, result.longestStreak)
    }

    @Test
    fun actividadDeHoyCompletaLaRachaDelDia() {
        val result = StreakCalculator.calculate(dates(0), today, persistedLongestStreak = 0)

        assertEquals(1, result.userStreak.currentStreak)
        assertTrue(result.userStreak.completedToday)
        assertEquals(PiggyStage.BABY, result.userStreak.stage)
        assertEquals(today, result.userStreak.lastActivityDate)
        assertEquals(3, result.userStreak.daysToNextStage)
    }

    @Test
    fun tresDiasConsecutivosPermanecenEnEtapaBebe() {
        val result = StreakCalculator.calculate(dates(0, 1, 2), today, persistedLongestStreak = 0)

        assertEquals(3, result.userStreak.currentStreak)
        assertEquals(PiggyStage.BABY, result.userStreak.stage)
        assertEquals(1.0f, result.userStreak.progressFraction, 0.0001f)
    }

    @Test
    fun soloAyerMantieneLaRachaPeroNoCompletaHoy() {
        val result = StreakCalculator.calculate(dates(1), today, persistedLongestStreak = 0)

        assertEquals(1, result.userStreak.currentStreak)
        assertFalse(result.userStreak.completedToday)
        assertEquals(today.minusDays(1), result.userStreak.lastActivityDate)
    }

    @Test
    fun actividadAnteriorAAyerReiniciaLaRacha() {
        val result = StreakCalculator.calculate(dates(2), today, persistedLongestStreak = 7)

        assertEquals(0, result.userStreak.currentStreak)
        assertFalse(result.userStreak.completedToday)
        assertEquals(PiggyStage.SLEEPING, result.userStreak.stage)
        assertEquals(7, result.userStreak.longestStreak)
    }

    @Test
    fun unHuecoCortaLaRachaHaciaAtras() {
        val result = StreakCalculator.calculate(dates(0, 1, 3), today, persistedLongestStreak = 0)

        assertEquals(2, result.userStreak.currentStreak)
        assertTrue(result.userStreak.completedToday)
    }

    @Test
    fun elRecordPersistidoNuncaDisminuye() {
        val result = StreakCalculator.calculate(dates(0, 1), today, persistedLongestStreak = 12)

        assertEquals(2, result.userStreak.currentStreak)
        assertEquals(12, result.userStreak.longestStreak)
        assertEquals(12, result.longestStreak)
    }

    @Test
    fun elDiaDeHoyNoSeCuentaSiEstaEnElFuturo() {
        val result = StreakCalculator.calculate(
            dates(0) + today.plusDays(1),
            today,
            persistedLongestStreak = 0
        )

        assertEquals(1, result.userStreak.currentStreak)
        assertTrue(result.userStreak.completedToday)
        assertEquals(today, result.userStreak.lastActivityDate)
    }

    @Test
    fun umbralesDeEtapaCoincidenConLaEspecificacion() {
        val expected = mapOf(
            0 to PiggyStage.SLEEPING,
            1 to PiggyStage.BABY,
            3 to PiggyStage.BABY,
            4 to PiggyStage.SAVING,
            7 to PiggyStage.SAVING,
            8 to PiggyStage.BRONZE,
            14 to PiggyStage.BRONZE,
            15 to PiggyStage.GOLD,
            29 to PiggyStage.GOLD,
            30 to PiggyStage.DIAMOND,
            60 to PiggyStage.DIAMOND
        )

        expected.forEach { (days, stage) ->
            assertEquals("días=$days", stage, UserStreak.from(days, days, true, today).stage)
        }
    }

    @Test
    fun etapaDiamanteNoTieneSiguienteNivel() {
        val streak = UserStreak.from(30, 30, true, today)

        assertNull(streak.daysToNextStage)
        assertEquals(1.0f, streak.progressFraction, 0.0001f)
        assertNull(PiggyStage.DIAMOND.next())
    }
}
