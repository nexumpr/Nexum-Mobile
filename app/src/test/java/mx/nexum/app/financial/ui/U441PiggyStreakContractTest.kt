package mx.nexum.app.financial.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class U441PiggyStreakContractTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun read(path: String): String = File(projectRoot, path).readText()

    private fun ui(file: String): String = read("app/src/main/java/mx/nexum/app/financial/ui/$file")

    private fun source(path: String): String = read("app/src/main/java/mx/nexum/app/$path")

    @Test
    fun homeMuestraTarjetaDeRachaSinDuplicarSaldo() {
        val home = ui("FinancialSummaryScreen.kt")
        val card = ui("DailyStreakPiggyCard.kt")

        assertTrue(home.contains("DailyStreakPiggyCard(streak = state.streak)"))
        assertTrue(home.contains("streakCelebrationKey"))
        assertTrue(home.contains("Racha actualizada"))
        assertTrue(card.contains("RACHA DIARIA"))
        assertTrue(card.contains("rememberInfiniteTransition"))
        assertTrue(card.contains("daysToNextStage"))
        assertTrue(card.contains("Récord: "))
        assertFalse(home.contains("streakDays"))
    }

    @Test
    fun etapasYCalculoRespetanUmbralesAprobados() {
        val stage = source("financial/domain/streak/PiggyStage.kt")
        val calculator = source("financial/domain/streak/StreakCalculator.kt")

        assertTrue(stage.contains("SLEEPING(0"))
        assertTrue(stage.contains("BABY(1"))
        assertTrue(stage.contains("SAVING(4"))
        assertTrue(stage.contains("BRONZE(8"))
        assertTrue(stage.contains("GOLD(15"))
        assertTrue(stage.contains("DIAMOND(30"))
        assertTrue(calculator.contains("today.minusDays(1)"))
        assertTrue(calculator.contains("while (dates.contains(cursor))"))
    }

    @Test
    fun persistenciaLocalUsaSharedPreferencesConClavesAprobadas() {
        val store = source("financial/data/streak/SharedPreferencesStreakStore.kt")
        val build = read("app/build.gradle.kts")

        assertTrue(store.contains("FILE_NAME = \"streak_prefs\""))
        assertTrue(store.contains("KEY_CURRENT_STREAK = \"current_streak\""))
        assertTrue(store.contains("KEY_LONGEST_STREAK = \"longest_streak\""))
        assertTrue(store.contains("KEY_LAST_ACTIVITY_DATE = \"last_activity_date\""))
        assertTrue(store.contains("KEY_LAST_CELEBRATED_STREAK = \"last_celebrated_streak\""))
        assertTrue(store.contains("commit()"))
        assertFalse(build.contains("datastore"))
    }

    @Test
    fun rachaSeRefrescaTrasRegistroVozManualYContribucion() {
        val shell = ui("MainAppShell.kt")
        val viewModel = ui("FinancialSummaryViewModel.kt")
        val repository = source("financial/data/FinancialRepository.kt")
        val demo = source("financial/data/GuestDemoFinancialRepository.kt")

        assertTrue(shell.contains("FinancialSummaryIntent.RefreshStreak(activityRecordedNow = true)"))
        assertTrue(shell.contains("is RegisterMovementEffect.MovementRegistered"))
        assertTrue(shell.contains("is GoalsEffect.ContributionCommitted"))
        assertTrue(shell.contains("streakStore.clear()"))
        assertTrue(viewModel.contains("StreakLevelUp"))
        assertTrue(repository.contains("getMovementsForStreak"))
        assertTrue(repository.contains("response.nextCursor"))
        assertTrue(demo.contains("getMovementsForStreak"))
    }

    @Test
    fun etapasTienenArteVectorialPropio() {
        val drawables = listOf(
            "piggy_sleeping.xml",
            "piggy_baby.xml",
            "piggy_saving.xml",
            "piggy_bronze.xml",
            "piggy_gold.xml",
            "piggy_diamond.xml"
        )

        drawables.forEach { name ->
            val file = File(projectRoot, "app/src/main/res/drawable/$name")
            assertTrue(name, file.exists())
            assertTrue(name, file.readText().contains("<vector"))
        }
    }
}
