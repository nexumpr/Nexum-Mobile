package mx.nexum.app.financial.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class U443CategoryCardsContractTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun ui(file: String): String = File(
        projectRoot,
        "app/src/main/java/mx/nexum/app/financial/ui/$file"
    ).readText()

    @Test
    fun analyticsUsaFormatterYDireccionDerechaSinDesbordamiento() {
        val analytics = ui("AnalyticsScreen.kt")

        assertTrue(analytics.contains("CategoryLabelFormatter.format(category.categoryId)"))
        assertFalse(analytics.contains("category.categoryId.uppercase()"))
        assertTrue(analytics.contains("modifier = Modifier.weight(1f)"))
        assertTrue(analytics.contains("maxLines = 1"))
        assertTrue(analytics.contains("overflow = TextOverflow.Ellipsis"))
        assertTrue(analytics.contains("Spacer(modifier = Modifier.width(12.dp))"))
        assertTrue(analytics.contains("Column(horizontalAlignment = Alignment.End)"))
        assertTrue(analytics.contains("softWrap = false"))
        assertTrue(analytics.contains("category.percentage"))
        assertTrue(analytics.contains("category.amount"))
    }

    @Test
    fun budgetsUsaFormatterYPorcentajeDeUnaSolaLinea() {
        val budgets = ui("BudgetsScreen.kt")

        assertTrue(budgets.contains("CategoryLabelFormatter.format(usage.categoryId)"))
        assertFalse(budgets.contains("usage.categoryId.uppercase()"))
        assertTrue(budgets.contains("modifier = Modifier.weight(1f)"))
        assertTrue(budgets.contains("overflow = TextOverflow.Ellipsis"))
        assertTrue(budgets.contains("maxLines = 1"))
        assertTrue(budgets.contains("softWrap = false"))
        assertTrue(budgets.contains("\"${'$'}displayPercent%\""))
    }

    @Test
    fun importsComposeNecesariosEstanPresentes() {
        val analytics = ui("AnalyticsScreen.kt")
        val budgets = ui("BudgetsScreen.kt")

        assertTrue(analytics.contains("import androidx.compose.foundation.layout.width"))
        assertTrue(analytics.contains("import androidx.compose.ui.text.style.TextOverflow"))
        assertTrue(budgets.contains("import androidx.compose.ui.text.style.TextOverflow"))
    }
}
