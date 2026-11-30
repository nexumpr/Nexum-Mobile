package mx.nexum.app.core.push

import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PushTokenRegistrar {
    suspend fun currentToken(): String? = withContext(Dispatchers.IO) {
        runCatching { Tasks.await(FirebaseMessaging.getInstance().token) }.getOrNull()
    }
}
