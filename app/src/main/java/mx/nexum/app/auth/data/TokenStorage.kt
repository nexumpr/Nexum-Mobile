package mx.nexum.app.auth.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import mx.nexum.app.auth.data.dto.User

interface TokenStorage {
    fun save(session: Session)

    fun current(): Session?

    fun clear()

    fun saveDeviceRegistrationId(id: String?) = Unit

    fun deviceRegistrationId(): String? = null
}

object SecureSessionPreferences {
    const val FILE_NAME = "nexum_secure_session"
    const val AUTH_ACCESS_TOKEN = "auth_accessToken"
    const val AUTH_REFRESH_TOKEN = "auth_refreshToken"
    const val AUTH_SESSION_ID = "auth_sessionId"
    const val AUTH_EXPIRES_IN = "auth_expiresIn"
    const val AUTH_USER = "auth_user"
    const val DEVICE_REGISTRATION_ID = "auth_deviceRegistrationId"
    const val CRED_ACCESS_TOKEN = "cred_accessToken"
    const val CRED_REFRESH_TOKEN = "cred_refreshToken"
    const val CRED_EXPIRES_AT = "cred_expiresAt"

    fun create(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
}

class EncryptedTokenStorage(context: Context) : TokenStorage {
    private val preferences: SharedPreferences = SecureSessionPreferences.create(context.applicationContext)
    private val gson = Gson()
    private val lock = Any()

    override fun save(session: Session) = synchronized(lock) {
        val userJson = gson.toJson(session.user)
        val committed = preferences.edit()
            .putString(SecureSessionPreferences.AUTH_ACCESS_TOKEN, session.accessToken)
            .putString(SecureSessionPreferences.AUTH_REFRESH_TOKEN, session.refreshToken)
            .putString(SecureSessionPreferences.AUTH_SESSION_ID, session.sessionId)
            .putLong(SecureSessionPreferences.AUTH_EXPIRES_IN, session.expiresIn)
            .putString(SecureSessionPreferences.AUTH_USER, userJson)
            .commit()
        check(committed) { "No se pudo guardar la sesión cifrada" }
    }

    override fun current(): Session? = synchronized(lock) {
        val accessToken = preferences.getString(SecureSessionPreferences.AUTH_ACCESS_TOKEN, null)
        val refreshToken = preferences.getString(SecureSessionPreferences.AUTH_REFRESH_TOKEN, null)
        val sessionId = preferences.getString(SecureSessionPreferences.AUTH_SESSION_ID, null)
        val expiresIn = preferences.getLong(SecureSessionPreferences.AUTH_EXPIRES_IN, 0L)
        val userJson = preferences.getString(SecureSessionPreferences.AUTH_USER, null)

        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank() || userJson.isNullOrBlank() || expiresIn <= 0L) {
            null
        } else {
            val user = runCatching { gson.fromJson(userJson, User::class.java) }.getOrNull()
            if (user == null) {
                null
            } else {
                Session(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresIn = expiresIn,
                    user = user,
                    sessionId = sessionId
                )
            }
        }
    }

    override fun clear() = synchronized(lock) {
        check(preferences.edit().clear().commit()) { "No se pudo limpiar la sesión cifrada" }
    }

    override fun saveDeviceRegistrationId(id: String?) = synchronized(lock) {
        val editor = preferences.edit()
        if (id.isNullOrBlank()) {
            editor.remove(SecureSessionPreferences.DEVICE_REGISTRATION_ID)
        } else {
            editor.putString(SecureSessionPreferences.DEVICE_REGISTRATION_ID, id)
        }
        check(editor.commit()) { "No se pudo guardar el dispositivo push" }
    }

    override fun deviceRegistrationId(): String? = synchronized(lock) {
        preferences.getString(SecureSessionPreferences.DEVICE_REGISTRATION_ID, null)
            ?.takeIf { it.isNotBlank() }
    }
}

class InMemoryTokenStorage : TokenStorage {

    private val lock = Any()
    private var session: Session? = null
    private var deviceRegistrationId: String? = null

    override fun save(session: Session) {
        synchronized(lock) {
            this.session = session
        }
    }

    override fun current(): Session? = synchronized(lock) { session }

    override fun clear() {
        synchronized(lock) {
            session = null
            deviceRegistrationId = null
        }
    }

    override fun saveDeviceRegistrationId(id: String?) {
        synchronized(lock) {
            deviceRegistrationId = id?.takeIf { it.isNotBlank() }
        }
    }

    override fun deviceRegistrationId(): String? = synchronized(lock) { deviceRegistrationId }
}

private class DelegatingTokenStorage : TokenStorage {
    @Volatile
    private var delegate: TokenStorage = InMemoryTokenStorage()
    private val lock = Any()

    fun install(context: Context) {
        synchronized(lock) {
            delegate = EncryptedTokenStorage(context.applicationContext)
        }
    }

    fun install(storage: TokenStorage) {
        synchronized(lock) {
            delegate = storage
        }
    }

    override fun save(session: Session) = synchronized(lock) { delegate.save(session) }

    override fun current(): Session? = synchronized(lock) { delegate.current() }

    override fun clear() = synchronized(lock) { delegate.clear() }

    override fun saveDeviceRegistrationId(id: String?) = synchronized(lock) {
        delegate.saveDeviceRegistrationId(id)
    }

    override fun deviceRegistrationId(): String? = synchronized(lock) { delegate.deviceRegistrationId() }
}

object SharedTokenStorage {
    private val storage = DelegatingTokenStorage()
    val instance: TokenStorage = storage

    fun install(context: Context) = storage.install(context)

    fun install(storage: TokenStorage) = this.storage.install(storage)
}
