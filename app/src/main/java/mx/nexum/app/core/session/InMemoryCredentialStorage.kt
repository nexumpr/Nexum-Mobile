package mx.nexum.app.core.session

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.nexum.app.auth.data.SecureSessionPreferences
import java.time.Instant

/**
 * Almacén volátil usado en pruebas unitarias.
 * No persiste entre ejecuciones de la app.
 */
class InMemoryCredentialStorage : CredentialStorage {
    private var session: Session? = null
    private val lock = Mutex()

    override suspend fun save(session: Session) = lock.withLock { this.session = session }
    override suspend fun load(): Session? = lock.withLock { session }
    override suspend fun clear() = lock.withLock { session = null }
}

class EncryptedCredentialStorage(context: Context) : CredentialStorage {
    private val preferences = SecureSessionPreferences.create(context.applicationContext)
    private val lock = Mutex()

    override suspend fun save(session: Session) = withContext(Dispatchers.IO) {
        lock.withLock {
            val committed = preferences.edit()
                .putString(SecureSessionPreferences.CRED_ACCESS_TOKEN, session.accessToken)
                .putString(SecureSessionPreferences.CRED_REFRESH_TOKEN, session.refreshToken)
                .putLong(SecureSessionPreferences.CRED_EXPIRES_AT, session.expiresAt.toEpochMilli())
                .commit()
            check(committed) { "No se pudo guardar la credencial cifrada" }
        }
    }

    override suspend fun load(): Session? = withContext(Dispatchers.IO) {
        lock.withLock {
            val accessToken = preferences.getString(SecureSessionPreferences.CRED_ACCESS_TOKEN, null)
            val refreshToken = preferences.getString(SecureSessionPreferences.CRED_REFRESH_TOKEN, null)
            val expiresAtMillis = preferences.getLong(SecureSessionPreferences.CRED_EXPIRES_AT, 0L)

            if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank() || expiresAtMillis <= 0L) {
                null
            } else {
                Session(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresAt = Instant.ofEpochMilli(expiresAtMillis)
                )
            }
        }
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        lock.withLock {
            check(preferences.edit().clear().commit()) { "No se pudo limpiar la credencial cifrada" }
        }
    }
}

object SharedCredentialStorage : CredentialStorage {
    @Volatile
    private var delegate: CredentialStorage = InMemoryCredentialStorage()
    private val lock = Mutex()

    fun install(context: Context) {
        delegate = EncryptedCredentialStorage(context)
    }

    fun install(storage: CredentialStorage) {
        delegate = storage
    }

    override suspend fun save(session: Session) = lock.withLock { delegate.save(session) }

    override suspend fun load(): Session? = lock.withLock { delegate.load() }

    override suspend fun clear() = lock.withLock { delegate.clear() }
}
