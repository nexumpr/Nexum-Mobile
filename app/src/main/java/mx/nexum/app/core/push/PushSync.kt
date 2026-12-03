package mx.nexum.app.core.push

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import mx.nexum.app.auth.data.AuthResult
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.network.NetworkModule
import mx.nexum.app.financial.data.FinancialRepository
import mx.nexum.app.financial.data.network.FinancialApiService

/** Punto de entrada único del registro push: UI, servicio FCM y red usan el mismo coordinador. */
object PushSync {
    private const val TAG = "NexumPushSync"
    private const val PREFS = "nexum_push_sync"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile private var coordinator: PushRegistrationCoordinator? = null
    @Volatile private var networkCallbackRegistered = false

    @Suppress("DEPRECATION")
    private fun get(context: Context): PushRegistrationCoordinator =
        coordinator ?: synchronized(this) {
            coordinator ?: run {
                val app = context.applicationContext
                val tokenStorage = SharedTokenStorage.instance
                val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val repository by lazy {
                    FinancialRepository.create(
                        NetworkModule.financialRetrofit.create(FinancialApiService::class.java),
                        tokenStorage
                    )
                }
                PushRegistrationCoordinator(
                    accountIdProvider = { tokenStorage.current()?.user?.id },
                    permissionGranted = {
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) ==
                            PackageManager.PERMISSION_GRANTED
                    },
                    tokenProvider = { PushTokenRegistrar.currentToken() },
                    register = { token, key -> repository.registerPushToken(token, deviceLabel = deviceLabel(), idempotencyKey = key) },
                    revoke = { id ->
                        when (val r = repository.deletePushToken(id)) {
                            is AuthResult.Success -> true
                            is AuthResult.Failure -> r.error.statusCode == 404
                        }
                    },
                    registrationIdProvider = { tokenStorage.deviceRegistrationId() },
                    onRegistered = { tokenStorage.saveDeviceRegistrationId(it) },
                    store = object : PushSyncStore {
                        override fun read(): PushSyncState? {
                            val a = prefs.getString("account", null) ?: return null
                            val t = prefs.getString("token", null) ?: return null
                            return PushSyncState(a, t, prefs.getLong("at", 0L))
                        }

                        override fun write(state: PushSyncState?) {
                            prefs.edit().apply {
                                if (state == null) clear() else putString("account", state.accountHash).putString("token", state.tokenHash).putLong("at", state.syncedAtMs)
                            }.apply()
                        }
                    },
                    diagnostics = { Log.i(TAG, it) }
                ).also { coordinator = it }
            }
        }

    /** Etiqueta por modelo: evita que instalaciones de distintos equipos se sobrescriban entre sí (máx. 80). */
    internal fun deviceLabel(): String = "Android ${Build.MODEL.orEmpty()}".trim().take(80)

    /** Dispara una sincronización en segundo plano; seguro de invocar repetidamente. */
    fun request(context: Context, reason: String) {
        val c = get(context)
        scope.launch { c.sync(reason) }
        registerNetworkRecovery(context.applicationContext)
    }

    fun reset(context: Context) = get(context).reset()

    /** Pausa los registros mientras se ejecuta [block] (cierre de sesión). */
    suspend fun <T> exclusive(context: Context, block: suspend () -> T): T = get(context).exclusive(block = block)

    private fun registerNetworkRecovery(app: Context) {
        if (networkCallbackRegistered) return
        synchronized(this) {
            if (networkCallbackRegistered) return
            val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            try {
                cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        val c = coordinator ?: return
                        if (c.isPending) scope.launch { c.sync("network") }
                    }
                })
                networkCallbackRegistered = true
            } catch (e: SecurityException) {
                Log.w(TAG, "push-sync network-callback unavailable: permission")
            } catch (e: RuntimeException) {
                Log.w(TAG, "push-sync network-callback unavailable")
            }
        }
    }
}
