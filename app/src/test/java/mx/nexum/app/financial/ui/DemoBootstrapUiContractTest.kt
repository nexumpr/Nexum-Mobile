package mx.nexum.app.financial.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DemoBootstrapUiContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun source(path: String) = File(projectRoot, path).readText()

    @Test
    fun ajustesMuestraDemoSoloSiBootstrapHabilitado() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/SettingsScreen.kt")

        assertTrue(code.contains("if (state.demoBootstrapEnabled)"))
        assertTrue(code.contains("SettingsIntent.OpenDemo"))
        assertTrue(code.contains("Text(\"Demo\")"))
    }

    @Test
    fun shellDemoUsaDatosSinteticosYBotonDeSalida() {
        val shell = source("app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt")
        val home = source("app/src/main/java/mx/nexum/app/financial/ui/FinancialSummaryScreen.kt")

        assertTrue(shell.contains("GuestDemoFinancialRepository(gatedFinancialRepository, demoModeGate, GuestDemoData)"))
        assertTrue(shell.contains("onCreateAccount = { exitDemo(DemoExitTarget.REGISTER) }"))
        assertTrue(shell.contains("onExitDemo = { exitDemo(DemoExitTarget.LOGIN) }"))
        assertFalse(shell.contains("DemoBootstrapScreen(onExit"))
        assertFalse(shell.contains("activeOverlay == \"demo\""))

        assertTrue(home.contains("DATOS DEMOSTRATIVOS"))
        assertTrue(home.contains("Explora cifras sintéticas sin mover dinero real."))
        assertTrue(home.contains("Text(text = \"Crear cuenta\""))
        assertTrue(home.contains("Text(text = \"Salir de Demo\""))
        assertFalse(home.contains("logout"))
        assertFalse(home.contains("tokenStorage"))
    }

    @Test
    fun shellActivaGateSoloAlEntrarYLoDesactivaAlSalir() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt")

        assertTrue(code.contains("SettingsEffect.NavigateToDemo ->"))
        assertTrue(code.contains("activeDemoSession.startSettingsDemo()"))
        assertTrue(code.contains("demoModeGate.activate()"))
        assertTrue(code.contains("settingsViewModel.onIntent(SettingsIntent.SetDemoActive(true))"))
        assertTrue(code.contains("selectedTab = MainTab.Summary"))
        assertTrue(code.contains("fun exitDemo("))
        assertTrue(code.contains("activeDemoSession.exit("))
        assertTrue(code.contains("onExitDemo(exitTarget)"))
        assertTrue(code.contains("demoModeGate.deactivate()"))
        assertTrue(code.contains("settingsViewModel.onIntent(SettingsIntent.SetDemoActive(false))"))
        assertTrue(code.contains("activeDemoSession.startGuestDemo()"))
        assertTrue(code.contains("demoActive = settingsState.demoActive"))
        assertFalse(code.contains("activeOverlay == \"demo\""))
        assertFalse(code.contains("DemoBootstrapScreen(onExit"))
    }

    @Test
    fun homeMuestraBadgeDemoSoloSiEstaActivo() {
        val code = source("app/src/main/java/mx/nexum/app/financial/ui/FinancialSummaryScreen.kt")

        assertTrue(code.contains("val demoBadgeText = if (demoActive)"))
        assertTrue(code.contains("\"CUENTA ACTIVA\""))
        assertTrue(code.contains("text = demoBadgeText"))
        assertTrue(code.contains("if (demoActive) MaterialTheme.neonMagenta else MaterialTheme.colorScheme.tertiary"))
        assertFalse(code.contains("text = demoScope.uppercase()"))
    }
}
