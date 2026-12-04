package mx.nexum.app.core.push

import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PushTokenRegistrar {
    private const val TAG = "NexumPushSync"
    private const val TOKEN_TIMEOUT_SECONDS = 20L

    suspend fun currentToken(): String? = withContext(Dispatchers.IO) {
        try {
            Tasks.await(FirebaseMessaging.getInstance().token, TOKEN_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } catch (e: Exception) {
            // Solo clase y mensaje saneado: nunca el token, claves ni identificadores largos.
            Log.w(TAG, "push-sync token-failure ${describe(e)}")
            null
        }
    }

    internal fun describe(e: Throwable): String {
        val root = generateSequence(e) { it.cause }.last()
        val message = (root.message ?: e.message).orEmpty()
            .replace(Regex("""[A-Za-z0-9_:.-]{24,}"""), "<redacted>")
            .replace(Regex("""[\w.+-]+@[\w-]+\.[\w.]+"""), "<redacted>")
            .take(160)
        return "class=${root.javaClass.simpleName} message=$message"
    }
}
