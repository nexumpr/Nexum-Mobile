package mx.nexum.app.core.push

import java.security.MessageDigest
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.financial.data.dto.PushDeviceResponse

/** Estado persistido (solo hashes, nunca el token FCM ni el identificador de cuenta en claro). */
data class PushSyncState(val accountHash: String, val tokenHash: String)

interface PushSyncStore {
    fun read(): PushSyncState?
    fun write(state: PushSyncState?)
}

enum class PushSyncOutcome { REGISTERED, ALREADY_SYNCED, NO_SESSION, NO_PERMISSION, NO_TOKEN, REJECTED, FAILED }

/**
 * Coordinador único del ciclo de vida del registro FCM (E059/E060).
 * - Serializa las sincronizaciones (sin registros concurrentes) y deduplica por (cuenta, token).
 * - Reintenta de forma limitada ante errores temporales.
 * - No depende de onNewToken: siempre consulta el token vigente a FirebaseMessaging.
 * - Aísla cuentas: el registro previo se considera válido solo para la misma cuenta y el mismo token.
 */
class PushRegistrationCoordinator(
    private val accountIdProvider: () -> String?,
    private val permissionGranted: () -> Boolean,
    private val tokenProvider: suspend () -> String?,
    private val register: suspend (String) -> AuthResult<PushDeviceResponse>,
    private val revoke: suspend (String) -> Boolean,
    private val registrationIdProvider: () -> String?,
    private val onRegistered: (String) -> Unit,
    private val store: PushSyncStore,
    private val diagnostics: (String) -> Unit = {},
    private val retryDelaysMs: List<Long> = listOf(0L, 2_000L, 8_000L),
    private val pause: suspend (Long) -> Unit = { delay(it) }
) {
    private val mutex = Mutex()

    @Volatile
    var lastOutcome: PushSyncOutcome? = null
        private set

    /** true si la última sincronización quedó pendiente por una causa recuperable. */
    val isPending: Boolean
        get() = lastOutcome == PushSyncOutcome.FAILED || lastOutcome == PushSyncOutcome.NO_TOKEN

    suspend fun sync(reason: String): PushSyncOutcome = mutex.withLock {
        val outcome = syncLocked(reason)
        lastOutcome = outcome
        diagnostics("push-sync reason=$reason outcome=$outcome")
        outcome
    }

    private suspend fun syncLocked(reason: String): PushSyncOutcome {
        val accountId = accountIdProvider() ?: return PushSyncOutcome.NO_SESSION
        if (!permissionGranted()) return PushSyncOutcome.NO_PERMISSION
        val token = tokenProvider()?.takeIf { it.isNotBlank() } ?: return PushSyncOutcome.NO_TOKEN

        val accountHash = sha256(accountId)
        val tokenHash = sha256(token)
        val previous = store.read()
        val currentRegistrationId = registrationIdProvider()
        if (previous == PushSyncState(accountHash, tokenHash) && !currentRegistrationId.isNullOrBlank()) {
            return PushSyncOutcome.ALREADY_SYNCED
        }
        // Registro previo del mismo usuario con otro token (rotación): se revoca tras registrar el nuevo.
        val staleRegistrationId = currentRegistrationId.takeIf {
            !it.isNullOrBlank() && previous?.accountHash == accountHash && previous.tokenHash != tokenHash
        }

        var last: AuthResult.Failure? = null
        for (waitMs in retryDelaysMs) {
            if (waitMs > 0) pause(waitMs)
            if (accountIdProvider() != accountId) return PushSyncOutcome.NO_SESSION
            when (val result = register(token)) {
                is AuthResult.Success -> {
                    if (accountIdProvider() != accountId) return PushSyncOutcome.NO_SESSION
                    onRegistered(result.data.id)
                    store.write(PushSyncState(accountHash, tokenHash))
                    if (staleRegistrationId != null && staleRegistrationId != result.data.id) {
                        runCatching { revoke(staleRegistrationId) }
                    }
                    return PushSyncOutcome.REGISTERED
                }
                is AuthResult.Failure -> {
                    last = result
                    val status = result.error.statusCode
                    diagnostics("push-sync e059 failure status=$status kind=${result.error.kind}")
                    val permanent = status != null && status in 400..499 && status != 408 && status != 429
                    if (permanent) return PushSyncOutcome.REJECTED
                }
            }
        }
        return if (last != null) PushSyncOutcome.FAILED else PushSyncOutcome.NO_TOKEN
    }

    /** Limpia el estado local (cierre de sesión / cambio de cuenta). */
    fun reset() = store.write(null)

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
