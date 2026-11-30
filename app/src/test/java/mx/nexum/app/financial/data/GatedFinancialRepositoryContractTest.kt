package mx.nexum.app.financial.data

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.core.contract.FixtureHttpSimulator
import mx.nexum.app.financial.data.dto.DeleteAccountResponse
import mx.nexum.app.financial.data.dto.DemoBootstrapResponse
import mx.nexum.app.financial.data.dto.FaqItemDto
import mx.nexum.app.financial.data.dto.HealthDto
import mx.nexum.app.financial.data.dto.MovementDto
import mx.nexum.app.financial.data.dto.PageOfNotificationResponse
import mx.nexum.app.financial.data.dto.PageOfReminderResponse
import mx.nexum.app.financial.data.dto.PushDeviceResponse
import mx.nexum.app.financial.data.dto.UserExportResponse
import mx.nexum.app.financial.data.dto.UserProfileDto
import mx.nexum.app.financial.data.network.FinancialApiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GatedFinancialRepositoryContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private class CountingRepository(
        base: FinancialRepository,
        private val bootstrapResult: AuthResult<DemoBootstrapResponse>
    ) : FinancialRepository by base {
        var bootstrapCalls = 0
        var movementCalls = 0
        var exportCalls = 0
        var deleteCalls = 0
        var profileCalls = 0
        var faqCalls = 0
        var healthCalls = 0
        var notificationCalls = 0
        var reminderCalls = 0
        var pushCalls = 0

        override suspend fun getDemoBootstrap(): AuthResult<DemoBootstrapResponse> {
            bootstrapCalls++
            return bootstrapResult
        }

        override suspend fun getMovements(page: Int?, limit: Int?): AuthResult<List<MovementDto>> {
            movementCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate movements."))
        }

        override suspend fun getUserExport(limit: Int?, cursor: String?): AuthResult<UserExportResponse> {
            exportCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate export."))
        }

        override suspend fun deleteAccount(currentPassword: String): AuthResult<DeleteAccountResponse> {
            deleteCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate delete."))
        }

        override suspend fun getUserProfile(): AuthResult<UserProfileDto> {
            profileCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate profile."))
        }

        override suspend fun getFaq(locale: String?): AuthResult<List<FaqItemDto>> {
            faqCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate faq."))
        }

        override suspend fun getHealthLive(): AuthResult<HealthDto> {
            healthCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate health."))
        }

        override suspend fun getNotifications(
            limit: Int?,
            cursor: String?,
            isRead: Boolean?,
            type: String?
        ): AuthResult<PageOfNotificationResponse> {
            notificationCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate notifications."))
        }

        override suspend fun getReminders(
            limit: Int?,
            cursor: String?,
            active: Boolean?
        ): AuthResult<PageOfReminderResponse> {
            reminderCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate reminders."))
        }

        override suspend fun registerPushToken(
            token: String,
            deviceLabel: String,
            idempotencyKey: String?
        ): AuthResult<PushDeviceResponse> {
            pushCalls++
            return AuthResult.Failure(AuthError(AuthErrorKind.UNKNOWN, "Delegate push."))
        }
    }

    private fun countingRepository(
        enabled: Boolean
    ): CountingRepository {
        val storage = InMemoryTokenStorage()
        val base = FinancialRepositoryImpl(
            FixtureHttpSimulator(emptyMap()).retrofit().create(FinancialApiService::class.java),
            storage
        )
        return CountingRepository(
            base,
            AuthResult.Success(DemoBootstrapResponse(enabled, "financial"))
        )
    }

    @Test
    fun demoActivaBloqueaFinanzasExportYBorradoPeroNoExcluidos() = runBlocking {
        val delegate = countingRepository(true)
        val gate = DemoModeGate().apply { activate() }
        val gated = GatedFinancialRepository(delegate, gate)

        val movement = gated.getMovements()
        val export = gated.getUserExport()
        val deletion = gated.deleteAccount("synthetic-password")
        gated.getUserProfile()
        gated.getFaq()
        gated.getHealthLive()
        gated.getNotifications()
        gated.getReminders()
        gated.registerPushToken("synthetic-token")

        listOf(movement, export, deletion).forEach { result ->
            assertTrue(result is AuthResult.Failure)
            val error = (result as AuthResult.Failure).error
            assertTrue(error.message.contains("Modo demostración"))
            assertFalse(error.retryable)
        }
        assertEquals(0, delegate.movementCalls)
        assertEquals(0, delegate.exportCalls)
        assertEquals(0, delegate.deleteCalls)
        assertEquals(1, delegate.profileCalls)
        assertEquals(1, delegate.faqCalls)
        assertEquals(1, delegate.healthCalls)
        assertEquals(1, delegate.notificationCalls)
        assertEquals(1, delegate.reminderCalls)
        assertEquals(1, delegate.pushCalls)
    }

    @Test
    fun gateInactivoDelegaOperacionesFinancieras() = runBlocking {
        val delegate = countingRepository(false)
        val gated = GatedFinancialRepository(delegate, DemoModeGate())

        val result = gated.getMovements()

        assertEquals(0, delegate.bootstrapCalls)
        assertEquals(1, delegate.movementCalls)
        assertTrue(result is AuthResult.Failure)
        assertEquals("Delegate movements.", (result as AuthResult.Failure).error.message)
    }

    @Test
    fun uiNoConoceElGateDirectamenteYSoloMainAppShellLoIntegra() {
        val uiDir = File(projectRoot, "app/src/main/java/mx/nexum/app/financial/ui")
        val offenders = uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.name != "MainAppShell.kt" }
            .filter {
                val source = it.readText()
                source.contains("DemoModeGate") || source.contains("GatedFinancialRepository")
            }
            .map { it.name }
            .toList()
        val shell = File(uiDir, "MainAppShell.kt").readText()
        val settings = File(uiDir, "SettingsScreen.kt").readText()

        assertTrue(offenders.toString(), offenders.isEmpty())
        assertTrue(shell.contains("DemoModeGate("))
        assertTrue(shell.contains("GatedFinancialRepository("))
        assertTrue(shell.contains("GuestDemoFinancialRepository("))
        assertTrue(settings.contains("SettingsIntent.OpenDemo"))
    }
}
