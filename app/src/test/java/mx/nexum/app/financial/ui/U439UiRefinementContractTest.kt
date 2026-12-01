package mx.nexum.app.financial.ui

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class U439UiRefinementContractTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun read(path: String): String = File(projectRoot, path).readText()

    private fun ui(file: String): String = read("app/src/main/java/mx/nexum/app/financial/ui/$file")

    private val uiFiles: List<File> = File(
        projectRoot,
        "app/src/main/java/mx/nexum/app/financial/ui"
    ).listFiles { file -> file.isFile && file.extension == "kt" }?.toList().orEmpty()

    @Test
    fun pantallasYViewModelsNoExponenCodigosE0XX() {
        val pattern = Regex("E0\\d{2}")
        val offenders = uiFiles
            .filter { pattern.containsMatchIn(it.readText()) }
            .map { it.name }

        assertTrue(offenders.toString(), offenders.isEmpty())
    }

    @Test
    fun vozEstaEnNavigationBarEntreRecurrentesYMetas() {
        val shell = ui("MainAppShell.kt")
        val tabsStart = shell.indexOf("val tabs = listOf(")
        val recurring = shell.indexOf("MainTab.Recurring", tabsStart)
        val goals = shell.indexOf("MainTab.Goals", tabsStart)
        val voiceInsert = shell
            .substringAfter("if (index == 2) {")
            .substringBefore("innerPadding")

        assertTrue(recurring >= 0)
        assertTrue(goals > recurring)
        assertTrue(shell.contains("tabs.forEachIndexed { index, tab ->"))
        assertTrue(voiceInsert.contains("Icons.Default.Mic"))
        assertTrue(voiceInsert.contains("contentDescription = \"Registrar por voz\""))
        assertTrue(voiceInsert.contains("onClick = ::openVoiceOverlay"))
        assertFalse(shell.contains("Text(\"🎙️\""))
        assertTrue(shell.contains("contentDescription = \"Bandeja de Notificaciones\""))
    }

    @Test
    fun homeEliminaDuplicadosTecnicosYCabeceraSeLeeCompleta() {
        val home = ui("FinancialSummaryScreen.kt")

        assertTrue(home.contains("maxLines = 2"))
        assertTrue(home.contains("overflow = TextOverflow.Clip"))
        assertTrue(home.contains("text = \"SALDO LÍQUIDO\""))
        assertTrue(home.contains("text = title"))
        assertTrue(home.contains("labelSmall.copy(fontWeight = FontWeight.Bold)"))
        assertFalse(home.contains("\"V6\""))
        assertFalse(home.contains("LCD_VIEWFINDER"))
        assertTrue(home.contains("DailyStreakPiggyCard(streak = state.streak)"))
        assertFalse(home.contains("QuickActionCard"))
    }

    @Test
    fun ajustesDeSesionesNoRecortanTextoVerticalmente() {
        val settings = ui("SettingsScreen.kt")
        val sessionsButton = settings
            .substringAfter("SettingsIntent.NavigateToActiveSessions")
            .substringBefore("OutlinedButton")

        assertTrue(settings.contains("📱 Dispositivos y Sesiones Activas"))
        assertTrue(sessionsButton.contains("defaultMinSize(minHeight = 52.dp)"))
        assertTrue(sessionsButton.contains("Modifier.padding(vertical = 12.dp)"))
        assertTrue(sessionsButton.contains("textAlign = TextAlign.Start"))
        assertTrue(sessionsButton.contains("maxLines = 2"))
        assertFalse(sessionsButton.contains("height(48.dp)"))
    }

    @Test
    fun perfilSeparaMetadatosYTerminaConExportacionLimpia() {
        val profile = ui("ProfileScreen.kt")
        val preferences = profile.indexOf("Configuración y Preferencias")
        val export = profile.indexOf("Exportar Mis Datos")

        assertTrue(profile.contains("PERFIL DE USUARIO"))
        assertFalse(profile.contains("// METADATA"))
        assertTrue(profile.contains("Arrangement.SpaceBetween"))
        assertTrue(profile.contains("Spacer(modifier = Modifier.width(12.dp))"))
        assertTrue(preferences >= 0)
        assertTrue(export > preferences)
    }

    @Test
    fun mensajesDeViewModelsNoMuestranCodigosNiEstadosHttp() {
        val viewModels = listOf(
            "NotificationsViewModel.kt",
            "RemindersViewModel.kt",
            "RecurringPaymentsViewModel.kt",
            "BudgetsViewModel.kt"
        )

        viewModels.forEach { file ->
            val source = ui(file)
            assertFalse(file, Regex("E0\\d{2}").containsMatchIn(source))
            assertFalse(file, source.contains("200 OK"))
        }
    }

    @Test
    fun instrumentacionDeVozUsaBotonSinCodigoDeEspecificacion() {
        val instrumented = read("app/src/androidTest/java/mx/nexum/app/V607VoiceMovementComposeTest.kt")

        assertTrue(instrumented.contains("onAllNodesWithText(\"Interpretar\")"))
        assertTrue(instrumented.contains("onNodeWithText(\"Interpretar\")"))
        assertFalse(instrumented.contains("Interpretar (E075)"))
    }
}
