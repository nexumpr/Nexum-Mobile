package mx.nexum.app.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.ConfirmEmailVerificationOutcome
import mx.nexum.app.auth.data.EmailVerificationOutcome

/** Fuente de verdad del servidor sobre el correo (E012: GET users/me → emailVerified). */
sealed interface VerificationStatus {
    data object Verified : VerificationStatus
    data object Pending : VerificationStatus
    /** No se pudo consultar (red, 5xx…): no se asume ni verificado ni pendiente. */
    data class Unknown(val message: String, val sessionExpired: Boolean = false, val offline: Boolean = false) : VerificationStatus
}

/** Indicador de proceso: solo se activa tras confirmar con el servidor; protege tareas como el registro FCM. */
object VerifiedAccess {
    @Volatile var isVerified: Boolean = false
}

enum class AccessPhase { Checking, Verified, Pending, CheckFailed, SignedOut }

data class EmailAccessState(
    val phase: AccessPhase = AccessPhase.Checking,
    val email: String = "",
    val token: String = "",
    val isConfirming: Boolean = false,
    val isResending: Boolean = false,
    val cooldownSeconds: Int = 0,
    val message: String? = null,
    val isError: Boolean = false,
    val tokenRejected: Boolean = false,
    /** Acceso limitado sin conexión: la cuenta fue verificada antes y la política local lo permite. */
    val offlineAccess: Boolean = false
) {
    val canConfirm: Boolean get() = token.trim().length >= MIN_TOKEN && !isConfirming && !tokenRejected
    companion object { const val MIN_TOKEN = 10; const val MAX_TOKEN = 512 }
}

class EmailAccessPorts(
    val checkStatus: suspend () -> VerificationStatus,
    val requestVerification: suspend () -> AuthResult<EmailVerificationOutcome>,
    val confirm: suspend (String) -> AuthResult<ConfirmEmailVerificationOutcome>,
    val currentEmail: () -> String,
    val logout: suspend () -> Unit,
    val cooldownSeconds: Int = 60,
    val offlineAccessAllowed: () -> Boolean = { false },
    val onVerified: () -> Unit = {},
    val onNotVerified: () -> Unit = {}
)

/**
 * Estado centralizado de acceso. El acceso a la app solo se concede cuando E012 devuelve emailVerified=true.
 * E010 nunca se envía por recomposición, apertura de pantalla o renovación de sesión: solo por acción explícita
 * del usuario (Reenviar) o, una única vez, justo después del registro ([markRequestedByRegistration]).
 */
class EmailAccessViewModel(private val ports: EmailAccessPorts) : ViewModel() {
    private val mutable = MutableStateFlow(EmailAccessState(email = ports.currentEmail()))
    val state: StateFlow<EmailAccessState> = mutable.asStateFlow()
    private var cooldownJob: Job? = null
    private var checking = false

    /** El registro ya solicitó el correo (E010): arranca el tiempo de espera sin enviar otro. */
    fun markRequestedByRegistration() {
        mutable.update { it.copy(message = "Te enviamos un código a tu correo. Vence en 30 minutos.", isError = false) }
        startCooldown(ports.cooldownSeconds)
    }

    /** Estado limpio para una nueva entrada (otro registro o inicio de sesión). */
    fun reset() {
        cooldownJob?.cancel()
        checking = false
        VerifiedAccess.isVerified = false
        mutable.value = EmailAccessState(email = ports.currentEmail())
    }

    /** [silent] = comprobación al recuperar conexión: no muestra la pantalla de carga si ya se está dentro. */
    fun check(silent: Boolean = false): kotlinx.coroutines.Job? {
        if (checking) return null
        checking = true
        if (!silent) mutable.update { it.copy(phase = AccessPhase.Checking, message = null, isError = false, email = ports.currentEmail().ifBlank { it.email }) }
        return viewModelScope.launch {
            try {
                when (val status = ports.checkStatus()) {
                    VerificationStatus.Verified -> {
                        VerifiedAccess.isVerified = true
                        ports.onVerified()
                        mutable.update { it.copy(phase = AccessPhase.Verified, offlineAccess = false) }
                    }
                    VerificationStatus.Pending -> {
                        VerifiedAccess.isVerified = false
                        ports.onNotVerified()
                        mutable.update { it.copy(phase = AccessPhase.Pending, offlineAccess = false) }
                    }
                    is VerificationStatus.Unknown -> {
                        VerifiedAccess.isVerified = false
                        mutable.update {
                            when {
                                status.sessionExpired -> { ports.onNotVerified(); it.copy(phase = AccessPhase.SignedOut) }
                                // Sin conexión: solo con verificación previa válida y dentro del límite local.
                                status.offline && ports.offlineAccessAllowed() -> it.copy(phase = AccessPhase.Verified, offlineAccess = true)
                                status.offline -> it.copy(phase = AccessPhase.CheckFailed, isError = true, message = "Necesitas conexión a Internet para comprobar tu cuenta.")
                                // Con acceso offline ya concedido, un fallo temporal no expulsa al usuario.
                                it.offlineAccess && silent -> it
                                else -> it.copy(phase = AccessPhase.CheckFailed, message = status.message, isError = true)
                            }
                        }
                    }
                }
            } finally { checking = false }
        }
    }

    /** Al volver del segundo plano: el límite local se aplica también con la app abierta. */
    fun enforceOfflineLimit() {
        if (mutable.value.offlineAccess && !ports.offlineAccessAllowed()) {
            VerifiedAccess.isVerified = false
            mutable.update { it.copy(phase = AccessPhase.CheckFailed, offlineAccess = false, isError = true, message = "Necesitas conexión a Internet para comprobar tu cuenta.") }
        }
    }

    fun onTokenChanged(value: String) {
        mutable.update { it.copy(token = value.take(EmailAccessState.MAX_TOKEN), tokenRejected = false, message = null, isError = false) }
    }

    fun confirm() {
        val s = mutable.value
        if (!s.canConfirm) return
        mutable.update { it.copy(isConfirming = true, message = null, isError = false) }
        viewModelScope.launch {
            // El token es un secreto sensible a mayúsculas: solo se quitan espacios exteriores del pegado.
            when (val result = ports.confirm(s.token.trim())) {
                is AuthResult.Success -> {
                    mutable.update { it.copy(isConfirming = false, token = "") }
                    // HTTP 200 no basta: el acceso lo decide E012.
                    checking = false
                    check()
                }
                is AuthResult.Failure -> {
                    val e = result.error
                    mutable.update {
                        when {
                            e.statusCode == 409 || e.kind == AuthErrorKind.CONFLICT ->
                                it.copy(isConfirming = false, tokenRejected = true, isError = true, message = "Este código ya fue utilizado. Si tu correo ya está verificado, pulsa Continuar; si no, solicita uno nuevo.")
                            e.statusCode == 400 || e.kind == AuthErrorKind.INVALID_TOKEN || e.kind == AuthErrorKind.VALIDATION ->
                                it.copy(isConfirming = false, tokenRejected = true, isError = true, message = "El código es inválido o ya expiró. Solicita uno nuevo.")
                            e.kind == AuthErrorKind.RATE_LIMITED ->
                                it.copy(isConfirming = false, isError = true, message = "Demasiados intentos. Espera un momento e inténtalo de nuevo.")
                            else -> it.copy(isConfirming = false, isError = true, message = "No pudimos confirmar el código por un problema temporal. Inténtalo de nuevo.")
                        }
                    }
                }
            }
        }
    }

    fun resend() {
        val s = mutable.value
        if (s.isResending || s.cooldownSeconds > 0 || s.isConfirming) return
        mutable.update { it.copy(isResending = true, message = null, isError = false) }
        viewModelScope.launch {
            when (val result = ports.requestVerification()) {
                is AuthResult.Success -> {
                    mutable.update { it.copy(isResending = false, tokenRejected = false, token = "", message = "Te enviamos un nuevo código. Revisa tu bandeja y la carpeta de spam.", isError = false) }
                    startCooldown(ports.cooldownSeconds)
                }
                is AuthResult.Failure -> {
                    val e = result.error
                    when {
                        e.statusCode == 409 || e.kind == AuthErrorKind.CONFLICT -> {
                            mutable.update { it.copy(isResending = false) }
                            checking = false
                            check() // El servidor dice que ya está verificado: se confirma con E012.
                        }
                        e.kind == AuthErrorKind.RATE_LIMITED -> {
                            val wait = e.retryAfterSeconds ?: 60
                            mutable.update { it.copy(isResending = false, isError = true, message = "Alcanzaste el límite de envíos (3 cada 15 minutos). Inténtalo más tarde.") }
                            startCooldown(wait.coerceIn(1, 900))
                        }
                        else -> mutable.update { it.copy(isResending = false, isError = true, message = "No pudimos enviar el correo por un problema temporal. Inténtalo de nuevo.") }
                    }
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            ports.logout()
            ports.onNotVerified()
            VerifiedAccess.isVerified = false
            mutable.update { it.copy(phase = AccessPhase.SignedOut) }
        }
    }

    private fun startCooldown(seconds: Int) {
        cooldownJob?.cancel()
        mutable.update { it.copy(cooldownSeconds = seconds) }
        cooldownJob = viewModelScope.launch {
            while (mutable.value.cooldownSeconds > 0) {
                delay(1000L)
                mutable.update { it.copy(cooldownSeconds = (it.cooldownSeconds - 1).coerceAtLeast(0)) }
            }
        }
    }

    override fun onCleared() { cooldownJob?.cancel() }
}
