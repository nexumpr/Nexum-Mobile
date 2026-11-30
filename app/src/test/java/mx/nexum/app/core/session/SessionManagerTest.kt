
package mx.nexum.app.core.session

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import mx.nexum.app.core.network.AuthApi
import mx.nexum.app.core.network.RefreshResponse
import mx.nexum.app.core.network.RefreshTokenRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class SessionManagerTest {

    private class DelayedStaleCredentialStorage(initial: Session?) : CredentialStorage {
        @Volatile
        private var stored = initial

        override suspend fun save(session: Session) {
            stored = session
        }

        override suspend fun load(): Session? {
            val snapshot = stored
            delay(1_000)
            return snapshot
        }

        override suspend fun clear() {
            stored = null
        }
    }

    private val fakeApi = object : AuthApi {
        override suspend fun refreshToken(request: RefreshTokenRequest): RefreshResponse {
            return RefreshResponse(
                accessToken = "newAccess",
                refreshToken = "newRefresh",
                expiresIn = 3600
            )
        }
        override suspend fun logout(authHeader: String) {
            // No op for test
        }
    }

    @Test
    fun `save and load session`() = runTest {
        val storage = InMemoryCredentialStorage()
        val manager = SessionManager(storage, fakeApi)
        val session = Session(
            accessToken = "abc",
            refreshToken = "def",
            expiresAt = Instant.now().plusSeconds(300)
        )
        manager.setSession(session)
        assertEquals(session, storage.load())
        assertEquals(session, manager.sessionFlow.value)
    }

    @Test
    fun setSessionNoEsSobrescritoPorCargaAsincronaAnterior() = runTest {
        val stale = Session(
            accessToken = "stale",
            refreshToken = "stale-refresh",
            expiresAt = Instant.now().minusSeconds(10)
        )
        val storage = DelayedStaleCredentialStorage(stale)
        val manager = SessionManager(storage, fakeApi)
        val fresh = Session(
            accessToken = "fresh",
            refreshToken = "fresh-refresh",
            expiresAt = Instant.now().plusSeconds(300)
        )

        manager.setSession(fresh)
        assertEquals(fresh, manager.sessionFlow.value)
        advanceUntilIdle()

        assertEquals(fresh, manager.sessionFlow.value)
    }

    @Test
    fun `refresh updates tokens`() = runTest {
        val storage = InMemoryCredentialStorage()
        val manager = SessionManager(storage, fakeApi)
        val old = Session(
            accessToken = "old",
            refreshToken = "ref",
            expiresAt = Instant.now().minusSeconds(10)
        )
        manager.setSession(old)
        manager.refresh()
        val updated = manager.sessionFlow.value!!
        assertEquals("newAccess", updated.accessToken)
        assertEquals("newRefresh", updated.refreshToken)
        assertTrue(!updated.isExpired)
    }

    @Test
    fun `logout clears session even on network error`() = runTest {
        val failingApi = object : AuthApi {
            override suspend fun refreshToken(request: RefreshTokenRequest): RefreshResponse {
                throw IllegalStateException("should not be called")
            }
            override suspend fun logout(authHeader: String) {
                throw RuntimeException("network failure")
            }
        }
        val storage = InMemoryCredentialStorage()
        val manager = SessionManager(storage, failingApi)
        val session = Session(
            accessToken = "token",
            refreshToken = "refresh",
            expiresAt = Instant.now().plusSeconds(300)
        )
        manager.setSession(session)
        manager.logout()
        assertNull(storage.load())
        assertNull(manager.sessionFlow.value)
    }
}
