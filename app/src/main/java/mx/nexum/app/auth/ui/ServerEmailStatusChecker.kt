package mx.nexum.app.auth.ui

import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.RefreshOutcome
import mx.nexum.app.auth.data.TokenStorage

/** Respuesta HTTP de E012 (GET users/me). */
data class ProfileReply(val code: Int, val emailVerified: Boolean?)

/**
 * Consulta E012 con la sesión vigente. Garantías:
 * - Nunca se envía una cabecera Bearer vacía: sin access token se renueva primero (E003).
 * - Un 401 renueva una sola vez y reintenta; la expiración del access token no es la de la sesión.
 * - Solo un rechazo definitivo del refresh token cierra la sesión; red o 5xx son "desconocido/sin conexión".
 */
class ServerEmailStatusChecker(
    private val tokenStorage: TokenStorage,
    private val fetchProfile: suspend (bearer: String) -> ProfileReply,
    private val refresh: suspend () -> AuthResult<RefreshOutcome>
) {
    suspend fun check(): VerificationStatus {
        var token = tokenStorage.current()?.accessToken
            ?: return VerificationStatus.Unknown("Tu sesión expiró.", sessionExpired = true)
        if (token.isBlank()) {
            token = renew() ?: return lastRenewFailure
        }
        var reply = call(token) ?: return VerificationStatus.Unknown("Sin conexión.", offline = true)
        if (reply.code == 401) {
            token = renew() ?: return lastRenewFailure
            reply = call(token) ?: return VerificationStatus.Unknown("Sin conexión.", offline = true)
        }
        return when {
            reply.code == 200 -> when (reply.emailVerified) {
                true -> VerificationStatus.Verified
                false -> VerificationStatus.Pending
                null -> VerificationStatus.Unknown("No pudimos comprobar el estado de tu correo. Inténtalo de nuevo.")
            }
            reply.code == 401 -> VerificationStatus.Unknown("No pudimos validar tu sesión. Inténtalo de nuevo.")
            reply.code in setOf(502, 503, 504) -> VerificationStatus.Unknown("El servicio no está disponible por ahora.", offline = true)
            else -> VerificationStatus.Unknown("No pudimos comprobar tu cuenta por un problema temporal. Inténtalo de nuevo.")
        }
    }

    private var lastRenewFailure: VerificationStatus = VerificationStatus.Unknown("Tu sesión expiró.", sessionExpired = true)

    private suspend fun call(token: String): ProfileReply? =
        try { fetchProfile("Bearer $token") } catch (_: java.io.IOException) { null }

    /** Renueva con E003. Devuelve el nuevo access token o null dejando el motivo en [lastRenewFailure]. */
    private suspend fun renew(): String? = when (val r = refresh()) {
        is AuthResult.Success -> r.data.session.accessToken.takeIf { it.isNotBlank() }
            ?: run { lastRenewFailure = VerificationStatus.Unknown("No pudimos validar tu sesión. Inténtalo de nuevo."); null }
        is AuthResult.Failure -> {
            lastRenewFailure = if (r.error.retryable) VerificationStatus.Unknown("Sin conexión.", offline = true)
            else { tokenStorage.clear(); VerificationStatus.Unknown("Tu sesión expiró.", sessionExpired = true) }
            null
        }
    }
}
