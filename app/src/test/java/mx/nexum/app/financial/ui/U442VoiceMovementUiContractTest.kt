package mx.nexum.app.financial.ui

import mx.nexum.app.financial.data.dto.CategoryDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class U442VoiceMovementUiContractTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun read(path: String): String = File(projectRoot, path).readText()

    private fun ui(file: String): String = read("app/src/main/java/mx/nexum/app/financial/ui/$file")

    @Test
    fun dialogoVozSinFilaDeTiposYConfirmacionIntacta() {
        val voice = ui("VoiceAssistantDialog.kt")

        assertFalse(voice.contains("listOf(\"expense\", \"income\", \"saving\")"))
        assertFalse(voice.contains("\"Ahorro\" ->"))
        assertFalse(voice.contains("\"Ingreso\" ->"))
        assertTrue(voice.contains("RegisterMovementIntent.Save"))
        assertTrue(voice.contains("enabled = state.canConfirmMovement"))
        assertTrue(voice.contains("Confirmar y guardar"))
    }

    @Test
    fun menuDeCategoriasDisparaTipoDerivado() {
        val voice = ui("VoiceAssistantDialog.kt")

        assertTrue(voice.contains("RegisterMovementIntent.CategoryChanged(category.id)"))
        assertTrue(voice.contains("RegisterMovementIntent.TypeChanged("))
        assertTrue(voice.contains("movementTypeForCategory(category)"))
    }

    @Test
    fun movementTypeForCategoryDerivaLosTresTipos() {
        assertEquals(
            "income",
            movementTypeForCategory(CategoryDto("cat-income", "Ingresos", "income"))
        )
        assertEquals(
            "income",
            movementTypeForCategory(CategoryDto("cat-x", "Ingreso", null))
        )
        assertEquals(
            "saving",
            movementTypeForCategory(CategoryDto("cat-x", "Ahorro", null))
        )
        assertEquals(
            "saving",
            movementTypeForCategory(CategoryDto("saving_cat", "Otros", "saving"))
        )
        assertEquals(
            "expense",
            movementTypeForCategory(CategoryDto("cat-food", "Comida", "expense"))
        )
        assertEquals(
            "expense",
            movementTypeForCategory(CategoryDto("cat-x", "Vivienda", null))
        )
    }

    @Test
    fun historialDiferenciaLosTresTipos() {
        val movements = ui("MovementsScreen.kt")

        assertTrue(movements.contains("MovementAmountStyle(MaterialTheme.colorScheme.tertiary, \"+\")"))
        assertTrue(movements.contains("MovementAmountStyle(MaterialTheme.colorScheme.error, \"-\")"))
        assertTrue(movements.contains("MovementAmountStyle(MaterialTheme.colorScheme.secondary, \"\")"))
        assertTrue(movements.contains("MovementAmountStyle(MaterialTheme.colorScheme.onSurfaceVariant, \"\")"))
        assertTrue(movements.contains("SkeuomorphicCard(accentColor = style.accent, onClick = onOpen)"))
        assertTrue(movements.contains("style.prefix"))
        assertTrue(movements.contains("color = style.accent"))
        assertFalse(movements.contains("if (movement.type == \"income\")"))
    }

    @Test
    fun savingUsaElMismoTokenQueAhorrosDeHome() {
        val movements = ui("MovementsScreen.kt")
        val home = ui("FinancialSummaryScreen.kt")

        assertTrue(home.contains("title = \"AHORROS\""))
        assertTrue(home.contains("accentColor = MaterialTheme.colorScheme.secondary"))
        assertTrue(movements.contains("\"saving\" -> MovementAmountStyle(MaterialTheme.colorScheme.secondary"))
    }
}
