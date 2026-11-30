package mx.nexum.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import mx.nexum.app.auth.data.SecureSessionPreferences
import mx.nexum.app.auth.data.Session as AuthSession
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.dto.User
import mx.nexum.app.core.session.InMemoryCredentialStorage
import mx.nexum.app.core.session.Session as CredentialSession
import mx.nexum.app.core.session.SharedCredentialStorage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class V603KeystoreHardwareInstrumentedTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun clearSyntheticState() {
        SharedTokenStorage.instance.clear()
        runBlocking { SharedCredentialStorage.clear() }
    }

    @After
    fun restoreInMemoryDelegates() {
        SharedTokenStorage.instance.clear()
        SharedTokenStorage.install(mx.nexum.app.auth.data.InMemoryTokenStorage())
        runBlocking {
            SharedCredentialStorage.clear()
            SharedCredentialStorage.install(InMemoryCredentialStorage())
        }
    }

    @Test
    fun sharedTokenStorageUsesEncryptedPreferencesForSyntheticSession() {
        SharedTokenStorage.install(context)
        val storage = SharedTokenStorage.instance
        storage.clear()

        storage.save(
            AuthSession(
                accessToken = SYNTHETIC_ACCESS_TOKEN,
                refreshToken = SYNTHETIC_REFRESH_TOKEN,
                expiresIn = 3600L,
                user = User(
                    id = "synthetic-user-id",
                    name = "Usuario Sintético",
                    email = "sintetico@example.test"
                ),
                sessionId = "synthetic-session-id"
            )
        )
        storage.saveDeviceRegistrationId(SYNTHETIC_REGISTRATION_ID)

        val loaded = storage.current()
        assertEquals(SYNTHETIC_ACCESS_TOKEN, loaded?.accessToken)
        assertEquals(SYNTHETIC_REFRESH_TOKEN, loaded?.refreshToken)
        assertEquals(SYNTHETIC_REGISTRATION_ID, storage.deviceRegistrationId())

        val rawValues = context
            .getSharedPreferences(SecureSessionPreferences.FILE_NAME, android.content.Context.MODE_PRIVATE)
            .all
            .values
        assertFalse(rawValues.any { it == SYNTHETIC_ACCESS_TOKEN })
        assertFalse(rawValues.any { it == SYNTHETIC_REFRESH_TOKEN })
        assertFalse(rawValues.any { it == SYNTHETIC_REGISTRATION_ID })

        storage.clear()
        assertNull(storage.current())
        assertNull(storage.deviceRegistrationId())
    }

    @Test
    fun sharedCredentialStorageUsesEncryptedPreferencesForSyntheticCredential() = runBlocking {
        SharedCredentialStorage.install(context)
        SharedCredentialStorage.clear()

        SharedCredentialStorage.save(
            CredentialSession(
                accessToken = SYNTHETIC_CREDENTIAL_ACCESS,
                refreshToken = SYNTHETIC_CREDENTIAL_REFRESH,
                expiresAt = Instant.parse("2026-11-30T00:00:00Z")
            )
        )

        val loaded = SharedCredentialStorage.load()
        assertEquals(SYNTHETIC_CREDENTIAL_ACCESS, loaded?.accessToken)
        assertEquals(SYNTHETIC_CREDENTIAL_REFRESH, loaded?.refreshToken)

        val rawValues = context
            .getSharedPreferences(SecureSessionPreferences.FILE_NAME, android.content.Context.MODE_PRIVATE)
            .all
            .values
        assertFalse(rawValues.any { it == SYNTHETIC_CREDENTIAL_ACCESS })
        assertFalse(rawValues.any { it == SYNTHETIC_CREDENTIAL_REFRESH })

        SharedCredentialStorage.clear()
        assertNull(SharedCredentialStorage.load())
    }

    private companion object {
        const val SYNTHETIC_ACCESS_TOKEN = "synthetic-access-token"
        const val SYNTHETIC_REFRESH_TOKEN = "synthetic-refresh-token"
        const val SYNTHETIC_REGISTRATION_ID = "synthetic-registration-id"
        const val SYNTHETIC_CREDENTIAL_ACCESS = "synthetic-credential-access"
        const val SYNTHETIC_CREDENTIAL_REFRESH = "synthetic-credential-refresh"
    }
}
