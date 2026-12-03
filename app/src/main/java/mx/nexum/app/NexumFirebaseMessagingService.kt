package mx.nexum.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.network.NetworkModule
import mx.nexum.app.core.push.PushIntentBus
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.network.FinancialApiService

internal object NexumPushChannel {
    const val ID = "nexum_push_general"
    const val NAME = "Notificaciones de Nexum"

    /** Crea el canal si no existe; si el usuario ya lo configuró, Android conserva sus preferencias. */
    fun ensure(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(ID, NAME, NotificationManager.IMPORTANCE_HIGH))
    }
}

class NexumFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Suppress("DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val tokenStorage = SharedTokenStorage.instance
        if (tokenStorage.current() == null) return

        serviceScope.launch {
            val repository = FinancialRepository.create(
                NetworkModule.financialRetrofit.create(FinancialApiService::class.java),
                tokenStorage
            )
            when (val result = repository.registerPushToken(token)) {
                is AuthResult.Success -> tokenStorage.saveDeviceRegistrationId(result.data.id)
                is AuthResult.Failure -> Log.w(TAG, "No se pudo registrar el token push.")
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["body"] ?: return
        showNotification(title, body, message.data["eventId"])
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun showNotification(title: String, body: String, eventId: String?) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        NexumPushChannel.ensure(this)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(PushIntentBus.EXTRA_OPEN_NOTIFICATIONS, true)
        }
        // Un id estable por evento evita duplicados si el mismo mensaje llega dos veces.
        val notificationId = eventId?.hashCode() ?: NOTIFICATION_ID
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        // En pantalla bloqueada solo se muestra un aviso genérico; el detalle queda oculto.
        val publicVersion = NotificationCompat.Builder(this, NexumPushChannel.ID)
            .setSmallIcon(R.drawable.ic_stat_nexum)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Tienes una notificación nueva")
            .build()
        val notification = NotificationCompat.Builder(this, NexumPushChannel.ID)
            .setSmallIcon(R.drawable.ic_stat_nexum)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        notificationManager.notify(notificationId, notification)
    }

    private companion object {
        const val TAG = "NexumFCM"
        const val NOTIFICATION_ID = 1001
    }
}
