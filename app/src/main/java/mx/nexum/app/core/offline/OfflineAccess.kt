package mx.nexum.app.core.offline

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Última confirmación del servidor (E012) de emailVerified=true, atada a usuario y sesión reales. */
data class VerifiedRecord(val userId: String, val sessionId: String?, val verifiedAtMillis: Long)

interface VerifiedAccessStore {
    fun save(record: VerifiedRecord)
    fun load(): VerifiedRecord?
    fun clear()
}

/**
 * Política de acceso limitado sin conexión.
 * Decisión: 7 días desde la última verificación exitosa del servidor. El refresh token vive 30 días
 * (RefreshTokenTTL del backend), así que el acceso local siempre termina antes que la sesión; pasado el
 * límite hay que volver a conectarse y confirmar con E012. El registro solo permite entrar si coincide
 * con el usuario Y la sesión persistidos; una cuenta pendiente nunca genera registro.
 */
object OfflineAccessPolicy {
    const val MAX_OFFLINE_ACCESS_MILLIS = 7L * 24 * 60 * 60 * 1000

    fun allows(record: VerifiedRecord?, sessionUserId: String?, sessionId: String?, nowMillis: Long): Boolean {
        if (record == null || sessionUserId.isNullOrBlank() || sessionId.isNullOrBlank() || record.sessionId.isNullOrBlank()) return false
        if (record.userId != sessionUserId || record.sessionId != sessionId) return false
        val age = nowMillis - record.verifiedAtMillis
        return age in 0..MAX_OFFLINE_ACCESS_MILLIS
    }
}

class EncryptedVerifiedAccessStore(context: Context) : VerifiedAccessStore {
    private val prefs: SharedPreferences by lazy {
        val app = context.applicationContext
        EncryptedSharedPreferences.create(
            app, "nexum_offline_access",
            MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    override fun save(record: VerifiedRecord) {
        prefs.edit().putString("uid", record.userId).putString("sid", record.sessionId).putLong("at", record.verifiedAtMillis).apply()
    }
    override fun load(): VerifiedRecord? {
        val uid = prefs.getString("uid", null) ?: return null
        return VerifiedRecord(uid, prefs.getString("sid", null), prefs.getLong("at", 0L))
    }
    override fun clear() { prefs.edit().clear().apply() }
}
