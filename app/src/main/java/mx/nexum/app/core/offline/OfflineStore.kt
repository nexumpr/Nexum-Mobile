package mx.nexum.app.core.offline

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File
import java.security.MessageDigest

/** Almacén de respuestas de solo lectura, aislado por usuario. */
interface OfflineBlobStore {
    fun put(userId: String, key: String, bytes: ByteArray)
    fun get(userId: String, key: String): ByteArray?
    fun clearUser(userId: String)
    fun clearAll()
    /** Elimina los datos de cualquier cuenta distinta de [userId] (cambio de cuenta). */
    fun purgeExcept(userId: String)
}

internal fun sha256Hex(value: String): String =
    MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

/**
 * Cifrado con Android Keystore (clave maestra AES-256-GCM de androidx.security, la misma tecnología que
 * el almacén de tokens). Los nombres de archivo son hashes: ni usuario ni URL aparecen en claro.
 */
class EncryptedFileBlobStore(context: Context) : OfflineBlobStore {
    private val appContext = context.applicationContext
    private val root = File(appContext.filesDir, "offline_cache")
    private val masterKey by lazy { MasterKey.Builder(appContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build() }
    private val lock = Any()

    private fun userDir(userId: String) = File(root, sha256Hex(userId).take(32))

    override fun put(userId: String, key: String, bytes: ByteArray) = synchronized(lock) {
        runCatching {
            val dir = userDir(userId).apply { mkdirs() }
            val file = File(dir, sha256Hex(key))
            if (file.exists()) file.delete() // EncryptedFile no sobrescribe
            EncryptedFile.Builder(appContext, file, masterKey, EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB)
                .build().openFileOutput().use { it.write(bytes) }
        }.let { }
    }

    override fun get(userId: String, key: String): ByteArray? = synchronized(lock) {
        val file = File(userDir(userId), sha256Hex(key))
        if (!file.exists()) return null
        runCatching {
            EncryptedFile.Builder(appContext, file, masterKey, EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB)
                .build().openFileInput().use { it.readBytes() }
        }.getOrElse { file.delete(); null }
    }

    override fun clearUser(userId: String) { synchronized(lock) { userDir(userId).deleteRecursively() } }
    override fun clearAll() { synchronized(lock) { root.deleteRecursively() } }
    override fun purgeExcept(userId: String) = synchronized(lock) {
        val keep = userDir(userId).name
        root.listFiles()?.filter { it.name != keep }?.forEach { it.deleteRecursively() }
        Unit
    }
}
