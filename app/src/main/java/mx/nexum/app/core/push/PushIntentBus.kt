package mx.nexum.app.core.push

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/** Puente entre el toque de una notificación push (Intent) y la navegación de la app. */
object PushIntentBus {
    const val EXTRA_OPEN_NOTIFICATIONS = "nexum_open_notifications"
    const val EXTRA_EVENT_ID = "eventId"

    /** true mientras haya un toque de notificación pendiente de atender por la interfaz. */
    val pendingOpen = MutableStateFlow(false)

    fun fromIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_NOTIFICATIONS, false) || intent.hasExtra(EXTRA_EVENT_ID)) {
            pendingOpen.value = true
        }
    }
}
