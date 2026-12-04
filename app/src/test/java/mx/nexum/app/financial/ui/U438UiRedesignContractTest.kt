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
        val tabsBlock = shell.substringAfter("bottomBar = {").substringBefore("innerPadding")
        val homeCall = shell
            .substringAfter("MainTab.Summary -> FinancialSummaryScreen(")
            .substringBefore("MainTab.Movements")

        assertFalse(tabsBlock.contains("MainTab.Settings"))
        assertTrue(shell.contains("onNotifications = {"))
        assertTrue(ui("NexumTopBar.kt").contains("\"Notificaciones\""))
        assertTrue(shell.contains("Icons.Default.Mic"))
        assertTrue(shell.contains("contentDescription = \"Registrar por voz\""))
        assertTrue(tabsBlock.indexOf("MainTab.Movements") < tabsBlock.indexOf("Icons.Default.Mic") && tabsBlock.indexOf("Icons.Default.Mic") < tabsBlock.indexOf("MainTab.Goals"))
        assertFalse(shell.contains("Text(\"🎙️\""))
        assertTrue(shell.contains("onOpenSettings = { selectedTab = MainTab.Settings }"))
        assertTrue(homeCall.contains("displayName = if (guestDemo) \"Invitado\" else profileState.displayName"))
        assertTrue(homeCall.contains("accountStatus = if (profileState.emailVerified)"))
        assertTrue(homeCall.contains("demoScope = settingsState.demoScope"))
        assertTrue(homeCall.contains("demoActive = settingsState.demoActive"))
        assertTrue(homeCall.contains("streakCelebrationKey = homeStreakCelebrationKey"))
        assertTrue(homeCall.contains("onOpenVoice = ::openVoiceOverlay"))
        assertFalse(homeCall.contains("onOpenManualMovement"))
        assertTrue(homeCall.contains("onOpenSettings = { selectedTab = MainTab.Settings }"))
    }

    @Test
    fun homeMuestraCabeceraYEstadosSinCodigosTecnicos() {
        val home = ui("FinancialSummaryScreen.kt")

        assertTrue(ui("NexumTopBar.kt").contains("Hola, "))
        assertTrue(home.contains("overflow = TextOverflow.Ellipsis"))
        assertTrue(home.contains("Disponible estimado"))
        assertTrue(home.contains("Ver saldo neto real"))
        assertTrue(home.contains("verticalScroll(rememberScrollState())"))
        assertFalse(home.contains("\"V6\""))
        assertTrue(home.contains("Registrar por voz"))
        assertTrue(home.contains("Agregar gasto"))
        assertFalse(home.contains("LCD_VIEWFINDER"))
        assertFalse(home.contains("CAM_VIEWFINDER"))
        assertFalse(home.contains("PANEL FINANCIERO ESQUEUMÓRFICO"))
        assertFalse(home.contains("text = demoScope.uppercase()"))
    }

    @Test
    fun analyticsUsaSelectorDePeriodoYNoMuestraRacha() {
        val analytics = ui("AnalyticsScreen.kt")

        assertFalse(analytics.contains("🔥 Racha de Ahorro"))
        assertTrue(analytics.contains("AnalyticsIntent.PeriodChanged(periods[it])"))
        assertTrue(analytics.contains("recentPeriods()"))
        assertTrue(analytics.contains("MonthPickerDialog"))
        assertFalse(analytics.contains("recentPeriods(state.period)"))
        assertTrue(analytics.contains("Distribución de Gastos por Categoría"))
        assertTrue(analytics.contains("Recomendaciones financieras"))
        assertFalse(analytics.contains("E053"))
        assertFalse(analytics.contains("E055"))
    }

    @Test
    fun recurrentesReservaEspacioYRepartePesosSinPartirPalabras() {
        val recurring = ui("RecurringPaymentsScreen.kt")

        assertFalse(recurring.contains("padding(end = 56.dp)"))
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
