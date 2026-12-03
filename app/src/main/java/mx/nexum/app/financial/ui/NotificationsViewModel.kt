package mx.nexum.app.financial.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthErrorKind
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.TokenStorage
import mx.nexum.app.core.mvi.MviViewModel
import mx.nexum.app.core.mvi.UiEffect
import mx.nexum.app.core.mvi.UiIntent
import mx.nexum.app.core.mvi.UiState
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.dto.NotificationDto
import mx.nexum.app.financial.data.dto.NotificationPreferencesDto
import mx.nexum.app.financial.data.dto.QuietHours
import mx.nexum.app.financial.data.dto.UpdateNotificationPreferencesRequest
import java.util.TimeZone

data class NotificationsUiState(
    val notifications: List<NotificationDto> = emptyList(),
    val unreadCount: Int = 0,
    val preferences: NotificationPreferencesDto? = null,
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val nextCursor: String? = null,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val conflictMessage: String? = null
) : UiState

sealed interface NotificationsIntent : UiIntent {
    data object LoadNotifications : NotificationsIntent
    data class MarkRead(val notificationId: String) : NotificationsIntent
    data object MarkAllRead : NotificationsIntent
    data object LoadMore : NotificationsIntent
    data class RegisterPushToken(val fcmToken: String) : NotificationsIntent
    data class UpdatePreferences(
        val pushEnabled: Boolean,
        val emailEnabled: Boolean,
        val reminderEnabled: Boolean? = null,
        val budgetAlerts: Boolean? = null,
        val goalUpdates: Boolean? = null,
        val recurringReminders: Boolean? = null,
        val streakReminders: Boolean? = null,
        val quietHours: QuietHours? = null,
        val timeZone: String? = null
    ) : NotificationsIntent
}

sealed interface NotificationsEffect : UiEffect {
    data class ShowToast(val message: String) : NotificationsEffect
}

@Suppress("unused")
class NotificationsViewModel(
    private val financialRepository: FinancialRepository,
    private val tokenStorage: TokenStorage = SharedTokenStorage.instance
) : MviViewModel<NotificationsUiState, NotificationsIntent, NotificationsEffect>(NotificationsUiState()) {

    var isLoaded = false
        private set

    override fun onIntent(intent: NotificationsIntent) {
        when (intent) {
            NotificationsIntent.LoadNotifications -> loadNotifications()
            is NotificationsIntent.MarkRead -> markRead(intent.notificationId)
            NotificationsIntent.MarkAllRead -> markAllRead()
            NotificationsIntent.LoadMore -> loadMore()
            is NotificationsIntent.RegisterPushToken -> registerPushToken(intent.fcmToken)
            is NotificationsIntent.UpdatePreferences -> updatePreferences(
                pushEnabled = intent.pushEnabled,
                emailEnabled = intent.emailEnabled,
                reminderEnabled = intent.reminderEnabled,
                budgetAlerts = intent.budgetAlerts,
                goalUpdates = intent.goalUpdates,
                recurringReminders = intent.recurringReminders,
                streakReminders = intent.streakReminders,
                quietHours = intent.quietHours,
                timeZone = intent.timeZone
            )
        }
    }

    fun loadNotifications() {
        isLoaded = true
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            val notifsRes = financialRepository.getNotifications()
            val prefsRes = financialRepository.getNotificationPreferences()

            val items = (notifsRes as? AuthResult.Success)?.data?.items ?: emptyList()
            val unread = (notifsRes as? AuthResult.Success)?.data?.unreadCount ?: 0
            val prefs = (prefsRes as? AuthResult.Success)?.data

            setState {
                copy(
                    isLoading = false,
                    notifications = items.distinctBy { it.id },
                    nextCursor = (notifsRes as? AuthResult.Success)?.data?.nextCursor,
                    unreadCount = unread,
                    preferences = prefs
                )
            }
        }
    }

    /** Siguiente página por cursor; los ids ya mostrados se descartan (el servidor puede repetirlos entre páginas). */
    private fun loadMore() {
        val cursor = currentState.nextCursor ?: return
        if (currentState.isLoadingMore || currentState.isLoading) return
        viewModelScope.launch {
            setState { copy(isLoadingMore = true) }
            when (val page = financialRepository.getNotifications(cursor = cursor)) {
                is AuthResult.Success -> setState {
                    copy(
                        isLoadingMore = false,
                        notifications = (notifications + page.data.items).distinctBy { it.id },
                        nextCursor = page.data.nextCursor?.takeIf { it != cursor }
                    )
                }
                is AuthResult.Failure -> setState { copy(isLoadingMore = false, nextCursor = null) }
            }
        }
    }

    private fun markRead(notificationId: String) {
        viewModelScope.launch {
            when (financialRepository.markNotificationRead(notificationId)) {
                is AuthResult.Success -> {
                    emitEffect(NotificationsEffect.ShowToast("Notificación leída."))
                    loadNotifications()
                }
                is AuthResult.Failure -> {}
            }
        }
    }

    private fun markAllRead() {
        viewModelScope.launch {
            setState { copy(isSyncing = true, errorMessage = null, conflictMessage = null) }
            when (val accepted = financialRepository.markAllNotificationsReadAccepted()) {
                is AuthResult.Success -> {
                    emitEffect(NotificationsEffect.ShowToast("Solicitud de lectura aceptada. Sincronizando..."))
                    var completed = false
                    val backoffMs = longArrayOf(500L, 1_000L, 2_000L, 3_000L, 4_000L)
                    for (attempt in 0..backoffMs.size) {
                        when (val page = financialRepository.getNotifications(isRead = false)) {
                            is AuthResult.Success -> {
                                setState {
                                    copy(
                                        notifications = page.data.items.distinctBy { it.id },
                                        nextCursor = page.data.nextCursor,
                                        unreadCount = page.data.unreadCount
                                    )
                                }
                                if (page.data.unreadCount == 0) {
                                    completed = true
                                    break
                                }
                            }
                            is AuthResult.Failure -> {
                                setState { copy(errorMessage = page.error.message) }
                                completed = true
                            }
                        }
                        if (completed) break
                        if (attempt < backoffMs.size) delay(backoffMs[attempt])
                    }
                    setState { copy(isSyncing = false) }
                    if (currentState.unreadCount == 0) {
                        emitEffect(NotificationsEffect.ShowToast("Todas las notificaciones leídas."))
                        loadNotifications()
                    } else {
                        emitEffect(NotificationsEffect.ShowToast("El servidor sigue procesando la solicitud. Se actualizará al reabrir."))
                    }
                }
                is AuthResult.Failure -> {
                    if (accepted.error.kind == AuthErrorKind.CONFLICT || accepted.error.statusCode == 412) {
                        loadNotifications()
                        setState { copy(isSyncing = false, conflictMessage = "El estado cambió en el servidor. Se recargaron las notificaciones.") }
                    } else {
                        setState { copy(isSyncing = false, errorMessage = accepted.error.message) }
                    }
                }
            }
        }
    }

    private fun registerPushToken(token: String) {
        viewModelScope.launch {
            when (val result = financialRepository.registerPushToken(token)) {
                is AuthResult.Success -> {
                    tokenStorage.saveDeviceRegistrationId(result.data.id)
                    emitEffect(NotificationsEffect.ShowToast("Dispositivo push registrado."))
                }
                is AuthResult.Failure -> {
                    setState { copy(errorMessage = result.error.message) }
                }
            }
        }
    }

    private fun updatePreferences(
        pushEnabled: Boolean,
        emailEnabled: Boolean,
        reminderEnabled: Boolean?,
        budgetAlerts: Boolean?,
        goalUpdates: Boolean?,
        recurringReminders: Boolean?,
        streakReminders: Boolean?,
        quietHours: QuietHours?,
        timeZone: String?
    ) {
        viewModelScope.launch {
            val base = currentState.preferences
            if (base == null) {
                loadNotifications()
                setState { copy(conflictMessage = "Se cargaron las preferencias vigentes. Confirma tu cambio para guardar.") }
                return@launch
            }
            if (currentState.isLoading) return@launch

            val resolvedTimeZone = timeZone ?: base.timeZone ?: java.util.TimeZone.getDefault().id
            if (!TimeZone.getAvailableIDs().contains(resolvedTimeZone)) {
                setState { copy(errorMessage = "La zona horaria debe ser un identificador IANA válido.") }
                return@launch
            }

            val resolvedQuietHours = quietHours ?: base.quietHours
            if (resolvedQuietHours != null) {
                val start = resolvedQuietHours.start
                val end = resolvedQuietHours.end
                if (start == null || end == null || start == end) {
                    setState { copy(errorMessage = "El horario silencioso debe tener inicio y fin distintos en formato HH:mm.") }
                    return@launch
                }
            }

            setState { copy(isLoading = true, errorMessage = null) }
            val request = UpdateNotificationPreferencesRequest(
                pushEnabled = pushEnabled,
                emailEnabled = emailEnabled,
                reminderEnabled = reminderEnabled ?: base.reminderEnabled,
                budgetAlerts = budgetAlerts ?: base.budgetAlerts,
                goalUpdates = goalUpdates ?: base.goalUpdates,
                recurringReminders = recurringReminders ?: base.recurringReminders,
                streakReminders = streakReminders ?: base.streakReminders,
                timeZone = resolvedTimeZone,
                quietHours = resolvedQuietHours
            )

            when (val result = financialRepository.updateNotificationPreferences(request)) {
                is AuthResult.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            preferences = result.data,
                            conflictMessage = null
                        )
                    }
                    emitEffect(NotificationsEffect.ShowToast("Preferencias de notificación guardadas."))
                }
                is AuthResult.Failure -> {
                    if (result.error.kind == AuthErrorKind.CONFLICT || result.error.statusCode == 412) {
                        loadNotifications()
                        setState {
                            copy(
                                isLoading = false,
                                errorMessage = null,
                                conflictMessage = "Las preferencias fueron modificadas en el servidor. Se cargó la versión actual; confirma tu cambio sobre esa versión."
                            )
                        }
                    } else {
                        setState { copy(isLoading = false, errorMessage = result.error.message) }
                    }
                }
            }
        }
    }
}
