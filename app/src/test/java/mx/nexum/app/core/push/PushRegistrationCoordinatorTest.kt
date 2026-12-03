package mx.nexum.app.core.push

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import mx.nexum.app.auth.data.AuthError
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.PushDeviceResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushRegistrationCoordinatorTest {

    private class Env {
        var account: String? = null
        var token: String? = "tok-1"
        var permission = true
        var registrationId: String? = null
        var stored: PushSyncState? = null
        var registerCalls = 0
        val revoked = mutableListOf<String>()
        var failures = mutableListOf<AuthResult<PushDeviceResponse>>()
        var gate: suspend () -> Unit = {}
        var now = 1_000L
        val keys = mutableListOf<String>()
        var keyCounter = 0

        val coordinator = PushRegistrationCoordinator(
            accountIdProvider = { account },
            permissionGranted = { permission },
            tokenProvider = { token },
            register = { _, key ->
                keys += key
                registerCalls++
                gate()
                if (failures.isNotEmpty()) failures.removeAt(0)
                else AuthResult.Success(PushDeviceResponse("dev-$registerCalls", "fcm", "Android", "now"))
            },
            revoke = { revoked += it; true },
            registrationIdProvider = { registrationId },
            onRegistered = { registrationId = it },
            store = object : PushSyncStore {
                override fun read() = stored
                override fun write(state: PushSyncState?) { stored = state }
            },
            retryDelaysMs = listOf(0L, 1L, 1L),
            pause = {},
            clock = { now },
            newIdempotencyKey = { "key-${++keyCounter}" }
        )
    }

    private fun fail(status: Int?) = AuthResult.Failure(AuthError(AuthErrorKind.SERVER_UNAVAILABLE, "x", statusCode = status))

    @Test fun tokenBeforeLogin_noRegistration_thenRegistersAfterLogin() = runTest {
        val e = Env()
        assertEquals(PushSyncOutcome.NO_SESSION, e.coordinator.sync("onNewToken"))
        assertEquals(0, e.registerCalls)
        e.account = "u1"
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("login"))
        assertEquals("dev-1", e.registrationId)
    }

    @Test fun restoredSession_registersOnce_andDeduplicates() = runTest {
        val e = Env().apply { account = "u1" }
        e.coordinator.sync("app-start")
        assertEquals(PushSyncOutcome.ALREADY_SYNCED, e.coordinator.sync("app-start"))
        assertEquals(1, e.registerCalls)
    }

    @Test fun tokenRotation_registersNewAndRevokesOld() = runTest {
        val e = Env().apply { account = "u1" }
        e.coordinator.sync("a")
        e.token = "tok-2"
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("onNewToken"))
        assertEquals(listOf("dev-1"), e.revoked)
        assertEquals("dev-2", e.registrationId)
    }

    @Test fun reinstall_withoutLocalState_registersFresh() = runTest {
        val e = Env().apply { account = "u1"; registrationId = null; stored = null }
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("first-run"))
        assertEquals(0, e.revoked.size)
    }

    @Test fun temporaryErrors_retryThenSucceed() = runTest {
        val e = Env().apply { account = "u1"; failures = mutableListOf(fail(503), fail(null)) }
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("a"))
        assertEquals(3, e.registerCalls)
    }

    @Test fun persistentTemporaryError_staysPending_andRetriesLater() = runTest {
        val e = Env().apply { account = "u1"; failures = mutableListOf(fail(503), fail(503), fail(503)) }
        assertEquals(PushSyncOutcome.FAILED, e.coordinator.sync("a"))
        assertEquals(true, e.coordinator.isPending)
        assertNull(e.stored)
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("network"))
    }

    @Test fun permanentRejection_doesNotRetry() = runTest {
        val e = Env().apply { account = "u1"; failures = mutableListOf(fail(400)) }
        assertEquals(PushSyncOutcome.REJECTED, e.coordinator.sync("a"))
        assertEquals(1, e.registerCalls)
    }

    @Test fun sessionRefreshDuring401Failure_isRetried() = runTest {
        // El autenticador renueva el access token; un 401 residual se trata como rechazo y se reintenta en el próximo disparo.
        val e = Env().apply { account = "u1"; failures = mutableListOf(fail(401)) }
        assertEquals(PushSyncOutcome.REJECTED, e.coordinator.sync("a"))
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("app-start"))
    }

    @Test fun concurrentSyncs_registerOnlyOnce() = runTest {
        val e = Env().apply { account = "u1"; gate = { delay(10) } }
        val results = (1..5).map { async { e.coordinator.sync("c$it") } }.awaitAll()
        assertEquals(1, e.registerCalls)
        assertEquals(1, results.count { it == PushSyncOutcome.REGISTERED })
    }

    @Test fun accountSwitch_doesNotReuseOtherAccountRegistration() = runTest {
        val e = Env().apply { account = "u1" }
        e.coordinator.sync("a")
        e.account = "u2"
        e.registrationId = null // logout limpia el id local
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("login"))
        assertEquals(2, e.registerCalls)
        assertEquals(0, e.revoked.size)
    }

    @Test fun accountChangesDuringRequest_resultDiscarded() = runTest {
        val e = Env().apply { account = "u1" }
        e.gate = { e.account = null }
        assertEquals(PushSyncOutcome.NO_SESSION, e.coordinator.sync("a"))
        assertNull(e.registrationId)
    }

    @Test fun withoutPermission_orToken_doesNothing() = runTest {
        val e = Env().apply { account = "u1"; permission = false }
        assertEquals(PushSyncOutcome.NO_PERMISSION, e.coordinator.sync("a"))
        e.permission = true; e.token = null
        assertEquals(PushSyncOutcome.NO_TOKEN, e.coordinator.sync("a"))
        assertEquals(0, e.registerCalls)
    }

    @Test fun retries_reuseSameIdempotencyKey_andNewOperationUsesNewKey() = runTest {
        val e = Env().apply { account = "u1"; failures = mutableListOf(fail(503), fail(null)) }
        e.coordinator.sync("a")
        assertEquals(listOf("key-1", "key-1", "key-1"), e.keys)
        e.token = "tok-2"
        e.coordinator.sync("rotation")
        assertEquals("key-2", e.keys.last())
    }

    @Test fun backendInvalidatedRegistration_isRecoveredAfterRevalidationWindow() = runTest {
        val e = Env().apply { account = "u1" }
        e.coordinator.sync("a")
        assertEquals(PushSyncOutcome.ALREADY_SYNCED, e.coordinator.sync("b"))
        e.now += 7L * 60 * 60 * 1000 // hashes iguales, ventana vencida
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("c"))
        assertEquals(2, e.registerCalls)
    }

    @Test fun exclusive_waitsForInFlightRegistration() = runTest {
        val e = Env().apply { account = "u1"; gate = { delay(50) } }
        val sync = async { e.coordinator.sync("a") }
        kotlinx.coroutines.yield()
        var registeredWhenLogoutRan: String? = "unset"
        e.coordinator.exclusive { registeredWhenLogoutRan = e.registrationId }
        sync.await()
        assertEquals("dev-1", registeredWhenLogoutRan)
    }

    @Test fun exclusive_blockRunsOnlyAfterSlowSyncIsBoundedByItsTimeout() = runTest {
        val e = Env().apply { account = "u1"; gate = { delay(120_000) } }
        val slow = async { e.coordinator.sync("slow") }
        kotlinx.coroutines.yield()
        var ranWhileSyncing = false
        e.coordinator.exclusive { ranWhileSyncing = slow.isActive }
        assertEquals(false, ranWhileSyncing) // el bloque corrió con el candado: la sincronización ya había terminado
        assertEquals(PushSyncOutcome.FAILED, slow.await())
        e.gate = {}
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("after")) // sin candado colgado
    }

    @Test fun legacyRegistrationWithoutState_isReplacedAndRevoked() = runTest {
        val e = Env().apply { account = "u1"; registrationId = "legacy-id"; stored = null }
        assertEquals(PushSyncOutcome.REGISTERED, e.coordinator.sync("upgrade"))
        assertEquals(listOf("legacy-id"), e.revoked)
        assertEquals("dev-1", e.registrationId)
    }

    @Test fun tokenFailureDescription_redactsLongIdentifiersAndEmails() {
        val text = PushTokenRegistrar.describe(RuntimeException("bad abcdefghijklmnopqrstuvwxyz0123456789 a@b.com"))
        assertEquals(false, text.contains("abcdefghijklmnopqrstuvwxyz"))
        assertEquals(false, text.contains("a@b.com"))
    }
}
