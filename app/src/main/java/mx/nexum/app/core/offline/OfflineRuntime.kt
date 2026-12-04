package mx.nexum.app.core.offline

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Punto único de acceso al estado sin conexión del proceso. Se inicializa en MainActivity. */
object OfflineRuntime {
    val state = OfflineStateHolder()
    @Volatile var blobs: OfflineBlobStore? = null
    @Volatile var access: VerifiedAccessStore? = null
    /** Escrituras financieras bloqueadas hasta que el servidor revalide sesión y correo (E003/E012). */
    @Volatile var writesLocked: Boolean = false
    @Volatile var generation: Int = 0
    @Volatile private var manager: ConnectivityManager? = null
    private val restoredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    /** Un evento por cada vez que el sistema reporta una red utilizable. */
    val connectivityRestored: SharedFlow<Unit> = restoredFlow.asSharedFlow()
    private var started = false

    @Synchronized
    fun init(context: Context) {
        val app = context.applicationContext
        if (blobs == null) blobs = EncryptedFileBlobStore(app)
        if (access == null) access = EncryptedVerifiedAccessStore(app)
        if (!started) {
            started = true
            manager = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            runCatching {
                manager?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) { restoredFlow.tryEmit(Unit) }
                })
            }
        }
    }

    fun isNetworkAvailable(): Boolean = try {
        val m = manager ?: return true
        val caps = m.getNetworkCapabilities(m.activeNetwork ?: return false) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: SecurityException) { true }

    /** Cierre de sesión, cambio o eliminación de cuenta: se descartan datos privados y el acceso local. */
    fun clearPrivateData() {
        generation++
        writesLocked = false
        blobs?.clearAll()
        access?.clear()
        state.reset()
    }
}
