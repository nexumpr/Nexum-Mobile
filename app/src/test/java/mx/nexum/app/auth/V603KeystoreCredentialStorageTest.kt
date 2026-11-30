package mx.nexum.app.auth

import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.InMemoryTokenStorage
import mx.nexum.app.auth.data.Session
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.core.session.CredentialStorage
import mx.nexum.app.core.session.InMemoryCredentialStorage
import mx.nexum.app.core.session.Session as CoreSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant

class V603KeystoreCredentialStorageTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    @Test
    fun securityCryptoDependencyIsDeclared() {
        val catalog = source("gradle/libs.versions.toml")
        assertTrue(catalog.contains("securityCrypto = \"1.1.0\""))
        assertTrue(catalog.contains("androidx-security-crypto"))
        assertTrue(catalog.contains("androidx.security"))

        val gradle = source("app/build.gradle.kts")
        assertTrue(gradle.contains("implementation(libs.androidx.security.crypto)"))
    }

    @Test
    fun tokenStorageUsesKeystoreMasterKeyAndRequiredSchemes() {
        val source = source("app/src/main/java/mx/nexum/app/auth/data/TokenStorage.kt")
        assertTrue(source.contains("MasterKey.Builder"))
        assertTrue(source.contains("MasterKey.KeyScheme.AES256_GCM"))
        assertTrue(source.contains("EncryptedSharedPreferences.create"))
        assertTrue(source.contains("PrefKeyEncryptionScheme.AES256_SIV"))
        assertTrue(source.contains("PrefValueEncryptionScheme.AES256_GCM"))
        assertFalse(source.contains("password", ignoreCase = true))
        assertFalse(source.contains("fcm", ignoreCase = true))
    }

    @Test
    fun sessionWritesAreAtomicAndClearRemovesAllKeys() {
        val tokenSource = source("app/src/main/java/mx/nexum/app/auth/data/TokenStorage.kt")
        val atomicSave = Regex(
            "edit\\(\\)[\\s\\S]*?AUTH_ACCESS_TOKEN[\\s\\S]*?AUTH_REFRESH_TOKEN[\\s\\S]*?AUTH_SESSION_ID[\\s\\S]*?\\.commit\\(\\)"
        ).containsMatchIn(tokenSource)
        assertTrue(atomicSave)
        assertTrue(tokenSource.contains("edit().clear().commit()"))

        val credentialSource = source("app/src/main/java/mx/nexum/app/core/session/InMemoryCredentialStorage.kt")
        assertTrue(credentialSource.contains("class EncryptedCredentialStorage"))
        assertTrue(credentialSource.contains("edit().clear().commit()"))
        assertFalse(credentialSource.contains("password", ignoreCase = true))
    }

    @Test
    fun backupRulesExcludeEncryptedPreferencesFile() {
        val manifest = source("app/src/main/AndroidManifest.xml")
        assertTrue(manifest.contains("android:allowBackup=\"false\""))
        assertTrue(manifest.contains("android:dataExtractionRules=\"@xml/data_extraction_rules\""))
        assertTrue(manifest.contains("android:fullBackupContent=\"@xml/backup_rules\""))
        assertTrue(manifest.contains("android:name=\".core.di.DefaultAppContainer\""))

        val exclusion = "<exclude domain=\"sharedpref\" path=\"nexum_secure_session.xml\" />"
        assertTrue(source("app/src/main/res/xml/backup_rules.xml").contains(exclusion))
        val extraction = source("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue(extraction.contains("<cloud-backup>"))
        assertTrue(extraction.contains("<device-transfer>"))
        assertTrue(Regex(Regex.escape(exclusion)).findAll(extraction).count() == 2)
    }

    @Test
    fun appContainerInstallsEncryptedStorageAndKeepsTestInjection() {
        val source = source("app/src/main/java/mx/nexum/app/core/di/AppContainer.kt")
        assertTrue(source.contains("constructor(context: Context)"))
        assertTrue(source.contains("SharedTokenStorage.install(this)"))
        assertTrue(source.contains("SharedCredentialStorage.install(this)"))
        assertTrue(Regex("constructor\\(\\s+tokenStorage: TokenStorage").containsMatchIn(source))
    }

    @Test
    fun logoutFailSecureKeepsClearingStorage() {
        val source = source("app/src/main/java/mx/nexum/app/core/session/SessionManager.kt")
        assertTrue(source.contains("finally"))
        assertTrue(source.contains("storage.clear()"))
        assertTrue(source.contains("_sessionFlow.value = null"))
    }

    @Test
    fun testDoublesKeepSessionWithoutKeystore() = runBlocking {
        val tokenStorage = InMemoryTokenStorage()
        val session = Session(
            accessToken = "token_abc",
            refreshToken = "refresh_xyz",
            expiresIn = 3600L,
            user = User(id = "user_1", name = "Test User", email = "test@example.com"),
            sessionId = "session_1"
        )
        tokenStorage.save(session)
        assertEquals(session, tokenStorage.current())
        tokenStorage.clear()
        assertNull(tokenStorage.current())

        val credentialStorage: CredentialStorage = InMemoryCredentialStorage()
        val coreSession = CoreSession("token_abc", "refresh_xyz", Instant.now().plusSeconds(60L))
        credentialStorage.save(coreSession)
        assertEquals(coreSession, credentialStorage.load())
        credentialStorage.clear()
        assertNull(credentialStorage.load())
    }

    private fun source(relativePath: String): String = File(projectRoot, relativePath).readText()
}
