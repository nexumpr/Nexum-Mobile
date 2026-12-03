package mx.nexum.app.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class U440RegisterFixContractTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun read(path: String): String = File(projectRoot, path).readText()

    private fun authUi(file: String): String =
        read("app/src/main/java/mx/nexum/app/auth/ui/$file")

    @Test
    fun payloadDeRegistroUsaCamposV602YMontosConDosDecimales() {
        val viewModel = authUi("RegisterViewModel.kt")

        assertTrue(viewModel.contains("200, 201 ->"))
        assertTrue(viewModel.contains("privacy = PrivacyDto("))
        assertTrue(viewModel.contains("noticeVersion = state.privacyNoticeVersion"))
        assertTrue(viewModel.contains("val incomeAmountFormatted = AuthValidator.formatDecimal(state.incomeAmount)"))
        assertTrue(viewModel.contains("amount = incomeAmountFormatted"))
        assertTrue(viewModel.contains("category = draft.category.trim()"))
        val payload = viewModel.substringAfter("return RegisterRequestDto(")
        assertFalse(payload.contains("privacyNoticeVersion ="))
        assertFalse(payload.contains("consentAcceptedAt"))
        assertFalse(payload.contains("ifBlank { \"Servicios\" }"))

        val autoLoginSection = viewModel
            .substringAfter("200, 201 ->")
            .substringBefore("400 ->")
        assertTrue(autoLoginSection.contains("repository.login("))
        assertTrue(autoLoginSection.contains("AuthEffect.NavigateToApp"))
        assertTrue(autoLoginSection.contains("AuthEffect.NavigateToLogin"))
        assertTrue(
            autoLoginSection.indexOf("repository.login(") <
                autoLoginSection.indexOf("AuthEffect.NavigateToApp")
        )
    }

    @Test
    fun selectorDeCategoriaUsaCincoValoresYDefectoVivienda() {
        val screen = authUi("RegisterScreen.kt")
        val state = authUi("AuthUiState.kt")

        assertTrue(screen.contains("ExposedDropdownMenuBox"))
        assertTrue(screen.contains("REGISTER_EXPENSE_CATEGORIES"))
        listOf("Vivienda", "Servicios", "Transporte", "Comida", "Otros").forEach { category ->
            assertTrue(screen.contains("\"$category\""))
        }
        assertTrue(screen.contains("ExposedDropdownMenuAnchorType.PrimaryNotEditable"))
        assertTrue(screen.contains("categoryId = category"))
        assertTrue(state.contains("val category: String = \"Vivienda\""))
        assertFalse(screen.contains("draft.copy(category = it)"))
        assertFalse(screen.contains("Hogar"))

        val expenseCard = screen.substringAfter("private fun ExpenseCard(")
        val amountBlock = expenseCard
            .substringAfter("label = { Text(\"Monto\") }")
            .substringBefore("label = { Text(\"Categoría\") }")
        val categorySection = expenseCard
            .substringAfter("label = { Text(\"Monto\") }")
            .substringBefore("text = { Text(\"Eliminar gasto\") }")

        assertEquals(1, Regex("""\bRow\(""").findAll(expenseCard).count())
        assertEquals(
            3,
            Regex("""Spacer\(modifier = Modifier\.height\(12\.dp\)\)""").findAll(expenseCard).count()
        )
        assertFalse(expenseCard.contains("Modifier.height(8.dp)"))
        assertFalse(expenseCard.contains("Modifier.height(4.dp)"))
        assertFalse(expenseCard.contains("Modifier.weight(1f)"))
        assertTrue(amountBlock.contains("modifier = Modifier.fillMaxWidth()"))
        assertTrue(amountBlock.contains("singleLine = true"))
        assertTrue(amountBlock.contains("KeyboardType.Decimal"))
        assertFalse(amountBlock.contains("Row("))
        assertTrue(categorySection.contains("ExposedDropdownMenuBox("))
        assertTrue(categorySection.contains("modifier = Modifier.fillMaxWidth()"))
        assertTrue(categorySection.contains(".menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled)"))
        assertTrue(categorySection.contains(".fillMaxWidth()"))
        assertTrue(categorySection.contains("ExposedDropdownMenu("))
    }

    @Test
    fun terminosMuestranTextoCompletoYNoRecortan() {
        val screen = authUi("RegisterScreen.kt")

        assertTrue(screen.contains("text = \"Ver Términos y Condiciones en la web (información complementaria)\""))
        // Enlaces como Text clicable con ancho completo: el texto se ajusta en varias lineas sin recortarse por contentPadding.
        assertTrue(screen.contains("Column(modifier = Modifier.weight(1f).padding(top = 4.dp))"))
        assertTrue(screen.contains(".fillMaxWidth()"))
        assertTrue(screen.contains(".padding(vertical = 10.dp)"))
        assertFalse(screen.contains("Modifier.height(32.dp)"))
        assertFalse(screen.contains("maxLines = 1"))
        assertFalse(screen.contains("TextOverflow.Ellipsis"))
        assertFalse(screen.contains("📄 Ver Términos"))
    }

    @Test
    fun botonRegistrarseTieneEspacioInferiorDe24Dp() {
        val screen = authUi("RegisterScreen.kt")
        val afterButton = screen.substringAfter("text = \"Registrarse\"")

        assertTrue(afterButton.contains("Spacer(modifier = Modifier.height(24.dp))"))
    }

    @Test
    fun errores400Y422UsanFormateoSaneadoSinReintento() {
        val viewModel = authUi("RegisterViewModel.kt")
        val safeApiCall = read("app/src/main/java/mx/nexum/app/core/network/SafeApiCall.kt")

        assertEquals(
            2,
            Regex("formatUserFacingApiError\\(errorBodyGson").findAll(viewModel).count()
        )
        assertTrue(viewModel.contains("AuthEffect.ShowSnackbar(message, retry = false)"))
        assertTrue(safeApiCall.contains("internal fun formatUserFacingApiError"))
        assertTrue(safeApiCall.contains("root.get(\"detail\")"))
        assertTrue(safeApiCall.contains("root.get(\"errors\")"))
        assertTrue(safeApiCall.contains("SENSITIVE_EMAIL"))
        assertTrue(safeApiCall.contains("SENSITIVE_CREDENTIAL"))
    }

    @Test
    fun spec130QuedaAlineadaAlContratoV602() {
        val legacy = read("specs/130-Registro-Usuario/spec.md")

        assertTrue(legacy.contains("privacy {accepted, noticeVersion}"))
        assertTrue(legacy.contains("`recurringExpenses` es opcional"))
        assertTrue(legacy.contains("categorías del catálogo exacto"))
        assertTrue(legacy.contains("No se envían `privacyNoticeVersion` ni `consentAcceptedAt` legacy."))
        assertFalse(legacy.contains("al menos un gasto recurrente"))
    }
}
