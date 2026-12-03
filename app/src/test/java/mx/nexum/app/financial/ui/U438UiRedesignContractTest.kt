package mx.nexum.app.financial.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class U438UiRedesignContractTest {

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
    fun navegacionMantieneFabsYEnviaEstadoExistenteAHome() {
        val shell = ui("MainAppShell.kt")
        val tabsBlock = shell.substringAfter("val tabs = listOf(").substringBefore(")")
        val homeCall = shell
            .substringAfter("MainTab.Summary -> FinancialSummaryScreen(")
            .substringBefore("MainTab.Movements")

        assertFalse(tabsBlock.contains("MainTab.Settings"))
        assertTrue(shell.contains("contentDescription = \"Bandeja de Notificaciones\""))
        assertTrue(shell.contains("Icons.Default.Mic"))
        assertTrue(shell.contains("contentDescription = \"Registrar por voz\""))
        assertTrue(shell.contains("if (index == 2)"))
        assertFalse(shell.contains("Text(\"🎙️\""))
        assertTrue(shell.contains("onOpenSettings = { selectedTab = MainTab.Settings }"))
        assertTrue(homeCall.contains("displayName = if (guestDemo) \"Invitado\" else profileState.displayName"))
        assertTrue(homeCall.contains("accountStatus = if (profileState.emailVerified)"))
        assertTrue(homeCall.contains("demoScope = settingsState.demoScope"))
        assertTrue(homeCall.contains("demoActive = settingsState.demoActive"))
        assertTrue(homeCall.contains("streakCelebrationKey = homeStreakCelebrationKey"))
        assertFalse(homeCall.contains("onOpenVoice"))
        assertFalse(homeCall.contains("onOpenManualMovement"))
        assertTrue(homeCall.contains("onOpenSettings = { selectedTab = MainTab.Settings }"))
    }

    @Test
    fun homeMuestraCabeceraYEstadosSinCodigosTecnicos() {
        val home = ui("FinancialSummaryScreen.kt")

        assertTrue(home.contains("Hola, ${'$'}{displayName.ifBlank { \"Usuario\" }}"))
        assertTrue(home.contains("maxLines = 2"))
        assertTrue(home.contains("overflow = TextOverflow.Clip"))
        assertTrue(home.contains("text = \"SALDO NETO DEL PERIODO\""))
        assertTrue(home.contains("verticalScroll(rememberScrollState())"))
        assertFalse(home.contains("\"V6\""))
        assertFalse(home.contains("Registrar por voz"))
        assertFalse(home.contains("Agregar gasto"))
        assertFalse(home.contains("LCD_VIEWFINDER"))
        assertFalse(home.contains("CAM_VIEWFINDER"))
        assertFalse(home.contains("PANEL FINANCIERO ESQUEUMÓRFICO"))
        assertFalse(home.contains("text = demoScope.uppercase()"))
        assertTrue(home.contains("\"CUENTA ACTIVA\""))
    }

    @Test
    fun analyticsUsaSelectorDePeriodoYNoMuestraRacha() {
        val analytics = ui("AnalyticsScreen.kt")

        assertFalse(analytics.contains("🔥 Racha de Ahorro"))
        assertTrue(analytics.contains("AnalyticsIntent.PeriodChanged(period)"))
        assertTrue(analytics.contains("recentPeriods(state.period)"))
        assertTrue(analytics.contains("Distribución de Gastos por Categoría"))
        assertTrue(analytics.contains("Recomendaciones financieras"))
        assertFalse(analytics.contains("E053"))
        assertFalse(analytics.contains("E055"))
    }

    @Test
    fun recurrentesReservaEspacioYRepartePesosSinPartirPalabras() {
        val recurring = ui("RecurringPaymentsScreen.kt")

        assertTrue(recurring.contains("padding(end = 56.dp)"))
        assertTrue(recurring.contains("Modifier.weight(0.68f)"))
        assertTrue(recurring.contains("Modifier.weight(0.32f)"))
        assertTrue(recurring.contains("TextOverflow.Ellipsis"))
        assertTrue(recurring.contains("maxLines = 1"))
    }

    @Test
    fun metasCelebranConEffectYaExistenteSinNuevoEstado() {
        val goals = ui("GoalsScreen.kt")
        val shell = ui("MainAppShell.kt")
        val viewModel = ui("GoalsViewModel.kt")

        assertTrue(goals.contains("PiggyBankCelebration(celebrationKey = celebrationKey)"))
        assertTrue(shell.contains("is GoalsEffect.ContributionCommitted"))
        assertTrue(viewModel.contains("emitEffect(GoalsEffect.ContributionCommitted)"))
        assertFalse(viewModel.contains("showPiggy"))
    }

    @Test
    fun perfilOcultaUuidContraePreferenciasYTerminaConExportacion() {
        val profile = ui("ProfileScreen.kt")

        assertFalse(profile.contains("ID de Usuario"))
        assertTrue(profile.contains("preferencesExpanded"))
        assertTrue(profile.contains("mutableStateOf(false)"))
        assertTrue(profile.contains("if (preferencesExpanded)"))
        val accordion = profile.indexOf("Configuración y Preferencias")
        val export = profile.indexOf("Exportar Mis Datos")
        assertTrue(accordion >= 0)
        assertTrue(export > accordion)
    }

    @Test
    fun temaDefineMagentaYComponenteUsaTokensDeColorScheme() {
        val colors = read("app/src/main/java/mx/nexum/app/ui/theme/Color.kt")
        val theme = read("app/src/main/java/mx/nexum/app/ui/theme/Theme.kt")
        val card = ui("SkeuomorphicCard.kt")

        assertTrue(colors.contains("HifiMagenta"))
        assertTrue(colors.contains("AeroMagentaDark"))
        assertTrue(theme.contains("val MaterialTheme.neonMagenta"))
        assertTrue(card.contains("MaterialTheme.colorScheme.surfaceVariant"))
        assertFalse(card.contains("Color(0xFF07090F)"))
    }
}
