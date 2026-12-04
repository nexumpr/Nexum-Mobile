package mx.nexum.app.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.ConfirmEmailVerificationOutcome
import mx.nexum.app.auth.data.EmailVerificationOutcome
import mx.nexum.app.auth.ui.AccessPhase
import mx.nexum.app.auth.ui.EmailAccessPorts
import mx.nexum.app.auth.ui.EmailAccessViewModel
import mx.nexum.app.auth.ui.VerificationStatus
import mx.nexum.app.auth.ui.VerifiedAccess
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class EmailAccessViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher); VerifiedAccess.isVerified = false }
    @After fun tearDown() { Dispatchers.resetMain() }

    private class Fake {
        var statuses = ArrayDeque<VerificationStatus>()
        var status: VerificationStatus = VerificationStatus.Pending
        var requestResult: AuthResult<EmailVerificationOutcome> = AuthResult.Success(EmailVerificationOutcome("accepted", "r1"))
        var confirmResult: AuthResult<ConfirmEmailVerificationOutcome> = AuthResult.Success(ConfirmEmailVerificationOutcome("verified", "r2"))
        var checks = 0; var requests = 0; var confirms = 0; var logouts = 0
        val confirmedTokens = mutableListOf<String>()
    }

    private fun vm(f: Fake) = EmailAccessViewModel(
        EmailAccessPorts(
            checkStatus = { f.checks++; f.statuses.removeFirstOrNull() ?: f.status },
            requestVerification = { f.requests++; f.requestResult },
            confirm = { f.confirms++; f.confirmedTokens.add(it); f.confirmResult },
            currentEmail = { "persona@example.com" },
            logout = { f.logouts++ },
            cooldownSeconds = 60
        )
    )

    private fun fail(kind: AuthErrorKind, code: Int?, retryAfter: Int? = null) =
        AuthResult.Failure(AuthError(kind, "x", statusCode = code, retryAfterSeconds = retryAfter))

    private val validToken = "A1b2C3d4E5f6G7h8I9j0-_kLmNoPqRsTuVwXyZ01234"

    @Test fun cuentaNoVerificadaVaAVerificacionYNoEnviaCorreoSola() = runTest {
        val f = Fake(); val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.Pending, v.state.value.phase)
        assertEquals("persona@example.com", v.state.value.email)
        assertEquals(0, f.requests) // abrir la pantalla o comprobar nunca dispara E010
        assertFalse(VerifiedAccess.isVerified)
    }

    @Test fun cuentaVerificadaEntraSoloTrasConfirmarElServidor() = runTest {
        val f = Fake().apply { status = VerificationStatus.Verified }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.Verified, v.state.value.phase)
        assertTrue(VerifiedAccess.isVerified)
    }

    @Test fun fallaTemporalDeE012PermiteReintentarSinCerrarSesion() = runTest {
        val f = Fake().apply { statuses.add(VerificationStatus.Unknown("sin red")); status = VerificationStatus.Verified }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.CheckFailed, v.state.value.phase)
        assertFalse(VerifiedAccess.isVerified)
        assertEquals(0, f.logouts)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.Verified, v.state.value.phase)
    }

    @Test fun sesionExpiradaTerminaEnSignedOut() = runTest {
        val f = Fake().apply { status = VerificationStatus.Unknown("expiró", sessionExpired = true) }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.SignedOut, v.state.value.phase)
    }

    @Test fun tokenValidoConfirmaYE012DecideElAcceso() = runTest {
        val f = Fake().apply { statuses.add(VerificationStatus.Pending); status = VerificationStatus.Verified }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        v.onTokenChanged("  $validToken ")
        v.confirm(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf(validToken), f.confirmedTokens) // sin normalizar, solo recorte exterior
        assertEquals(2, f.checks)
        assertEquals(AccessPhase.Verified, v.state.value.phase)
    }

    @Test fun http200DeE011NoBastaSiE012SigueEnPendiente() = runTest {
        val f = Fake(); val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        v.onTokenChanged(validToken); v.confirm(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.Pending, v.state.value.phase)
        assertFalse(VerifiedAccess.isVerified)
    }

    @Test fun tokenInvalidoExpiradoOUsadoSeExplican() = runTest {
        val f = Fake().apply { confirmResult = fail(AuthErrorKind.INVALID_TOKEN, 400) }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        v.onTokenChanged(validToken); v.confirm(); dispatcher.scheduler.advanceUntilIdle()
        assertTrue(v.state.value.tokenRejected); assertTrue(v.state.value.message!!.contains("inválido"))
        assertFalse(v.state.value.canConfirm)
        v.onTokenChanged(validToken + "x") // editar el código rehabilita
        assertTrue(v.state.value.canConfirm)
        f.confirmResult = fail(AuthErrorKind.CONFLICT, 409)
        v.confirm(); dispatcher.scheduler.advanceUntilIdle()
        assertTrue(v.state.value.message!!.contains("utilizado"))
        assertEquals(AccessPhase.Pending, v.state.value.phase)
    }

    @Test fun tokenCortoNoSeEnvia() = runTest {
        val f = Fake(); val v = vm(f)
        v.onTokenChanged("corto"); v.confirm(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, f.confirms)
    }

    @Test fun reenvioUnaSolaVezConEsperaYSinDuplicados() = runTest {
        val f = Fake(); val v = vm(f)
        v.check(); dispatcher.scheduler.runCurrent()
        v.resend(); v.resend(); dispatcher.scheduler.runCurrent()
        assertEquals(1, f.requests)
        assertEquals(60, v.state.value.cooldownSeconds)
        v.resend(); dispatcher.scheduler.runCurrent()
        assertEquals(1, f.requests) // dentro de la espera
        dispatcher.scheduler.advanceTimeBy(61_000); dispatcher.scheduler.runCurrent()
        assertEquals(0, v.state.value.cooldownSeconds)
        v.resend(); dispatcher.scheduler.runCurrent()
        assertEquals(2, f.requests)
    }

    @Test fun limite429YFallaTemporalDeE010() = runTest {
        val f = Fake().apply { requestResult = fail(AuthErrorKind.RATE_LIMITED, 429, 120) }; val v = vm(f)
        v.resend(); dispatcher.scheduler.runCurrent()
        assertTrue(v.state.value.isError); assertEquals(120, v.state.value.cooldownSeconds)
        val g = Fake().apply { requestResult = fail(AuthErrorKind.SERVICE_UNAVAILABLE, 503) }; val w = vm(g)
        w.resend(); dispatcher.scheduler.runCurrent()
        assertTrue(w.state.value.isError); assertEquals(0, w.state.value.cooldownSeconds)
        g.requestResult = AuthResult.Success(EmailVerificationOutcome("accepted", "r"))
        w.resend(); dispatcher.scheduler.runCurrent()
        assertEquals(2, g.requests)
    }

    @Test fun conflicto409AlReenviarSeConfirmaConE012() = runTest {
        val f = Fake().apply { requestResult = fail(AuthErrorKind.CONFLICT, 409); status = VerificationStatus.Verified }; val v = vm(f)
        v.resend(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(AccessPhase.Verified, v.state.value.phase)
    }

    @Test fun registroMarcaEsperaSinEnviarOtroCorreo() = runTest {
        val f = Fake(); val v = vm(f)
        v.markRequestedByRegistration(); dispatcher.scheduler.runCurrent()
        assertEquals(0, f.requests); assertEquals(60, v.state.value.cooldownSeconds)
    }

    @Test fun cerrarSesionLimpiaElAcceso() = runTest {
        val f = Fake().apply { status = VerificationStatus.Verified }; val v = vm(f)
        v.check(); dispatcher.scheduler.advanceUntilIdle()
        v.signOut(); dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, f.logouts); assertEquals(AccessPhase.SignedOut, v.state.value.phase); assertFalse(VerifiedAccess.isVerified)
    }

    // ---- Navegación: la app privada solo se alcanza desde la comprobación E012.
    private val root: File = run {
        var c: File? = File(System.getProperty("user.dir") ?: ".")
        while (c != null && !File(c, "settings.gradle.kts").exists()) c = c.parentFile
        c ?: File(".")
    }
    private fun src(rel: String) = File(root, "app/src/main/java/mx/nexum/app/$rel").readText()

    @Test fun lasUnicasRutasAlAppPasanPorLaComprobacion() {
        val flow = src("auth/ui/AuthFlow.kt")
        // Restauración de sesión y login/registro entran por Gate.
        assertTrue(flow.contains("AuthScreen.Gate.name else AuthScreen.Login.name"))
        assertEquals(0, Regex("NavigateToApp -> screenName = AuthScreen\\.App\\.name").findAll(flow).count())
        // Única asignación a App: tras fase Verified.
        val assignments = Regex("screenName = AuthScreen\\.App\\.name").findAll(flow).count()
        assertEquals(2, assignments) // demo de invitado + fase Verified
        assertTrue(flow.contains("accessState.phase == AccessPhase.Verified) screenName = AuthScreen.App.name"))
        // Atrás no puede saltar la verificación.
        assertTrue(flow.contains("screen != AuthScreen.Gate"))
        // FCM no se registra con verificación pendiente.
        assertTrue(src("NexumFirebaseMessagingService.kt").contains("VerifiedAccess.isVerified"))
    }

    @Test fun registroSolicitaE010UnaVezTrasObtenerSesion() {
        val reg = src("auth/ui/RegisterViewModel.kt")
        assertEquals(1, Regex("requestEmailVerification\\(\\)").findAll(reg).count())
        assertTrue(reg.indexOf("repository.login(") < reg.indexOf("requestEmailVerification()"))
        assertTrue(reg.indexOf("requestEmailVerification()") < reg.indexOf("AuthEffect.NavigateToApp"))
    }
}
