package mx.nexum.app.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LoginDemoAccessContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun source(path: String) = File(projectRoot, path).readText()

    @Test
    fun loginExponeBotonVerDemoSinPedirCredenciales() {
        val screen = source("app/src/main/java/mx/nexum/app/auth/ui/LoginScreen.kt")

        assertTrue(screen.contains("text = \"Ver Demo\""))
        assertTrue(screen.contains("Explora sin cuenta con datos sintéticos."))
        assertTrue(screen.contains("onIntent(LoginIntent.StartGuestDemo)"))
        assertFalse(screen.contains("getDemoBootstrap"))
    }

    @Test
    fun intencionYefectoDemoEstanDefinidosYCableados() {
        val intents = source("app/src/main/java/mx/nexum/app/auth/ui/AuthIntent.kt")
        val viewModel = source("app/src/main/java/mx/nexum/app/auth/ui/LoginViewModel.kt")
        val flow = source("app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt")

        assertTrue(intents.contains("data object StartGuestDemo"))
        assertTrue(intents.contains("data object NavigateToGuestDemo"))
        assertTrue(viewModel.contains("LoginIntent.StartGuestDemo -> mutableEffects.tryEmit(AuthEffect.NavigateToGuestDemo)"))
        assertTrue(flow.contains("AuthEffect.NavigateToGuestDemo ->"))
        assertTrue(flow.contains("demoSession.startGuestDemo()"))
        assertTrue(flow.contains("guestDemo = true"))
    }

    @Test
    fun flujoDemoCierraALoginORegistroSinLogoutNiGateEnLogin() {
        val flow = source("app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt")

        assertTrue(flow.contains("exitGuestDemo(DemoExitTarget.LOGIN)"))
        assertTrue(flow.contains("screenName = AuthScreen.Register.name"))
        assertTrue(flow.contains("demoSession = demoSession"))
        assertTrue(flow.contains("guestDemo = guestDemo"))
        assertTrue(flow.contains("onExitDemo = ::exitGuestDemo"))
        assertFalse(flow.contains("getDemoBootstrap"))
        assertFalse(flow.contains("DemoModeGate"))
        assertFalse(flow.contains("onLogout()"))
    }

    @Test
    fun shellRecibeSalidaDeDemoHaciaRegistroDesdeHome() {
        val shell = source("app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt")

        assertTrue(shell.contains("onCreateAccount = { exitDemo(DemoExitTarget.REGISTER) }"))
        assertTrue(shell.contains("onExitDemo = { exitDemo(DemoExitTarget.LOGIN) }"))
        assertTrue(shell.contains("val exitTarget = activeDemoSession.exit("))
        assertTrue(shell.contains("if (exitTarget != null) onExitDemo(exitTarget)"))
        assertFalse(shell.contains("activeOverlay == \"demo\""))
    }
}
