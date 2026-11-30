package mx.nexum.app.core.di

import android.app.Application
import android.content.Context
import mx.nexum.app.core.network.AuthApi as CoreAuthApi
import mx.nexum.app.auth.data.RetrofitAuthApi
import mx.nexum.app.auth.data.AuthRepository
import mx.nexum.app.auth.data.AuthRepositoryImpl
import mx.nexum.app.auth.data.RetrofitAuthRepositoryApi
import mx.nexum.app.auth.data.SharedTokenStorage
import mx.nexum.app.auth.data.TokenStorage
import mx.nexum.app.auth.data.AuthApi as DataAuthApi
import mx.nexum.app.core.cache.OfflineCacheManager
import mx.nexum.app.core.session.CredentialStorage
import mx.nexum.app.core.session.SessionManager
import mx.nexum.app.core.session.SharedCredentialStorage
import mx.nexum.app.financial.session.DemoSessionController

interface AppContainer {
    val credentialStorage: CredentialStorage
    val sessionManager: SessionManager
    val authRepository: AuthRepository
    val tokenStorage: TokenStorage
    val cacheManager: OfflineCacheManager
}

class DefaultAppContainer private constructor(
    override val tokenStorage: TokenStorage,
    override val credentialStorage: CredentialStorage,
    private val installOnCreate: Boolean
) : Application(), AppContainer {
    constructor() : this(SharedTokenStorage.instance, SharedCredentialStorage, true)

    constructor(context: Context) : this(
        SharedTokenStorage.instance.also { SharedTokenStorage.install(context) },
        SharedCredentialStorage.also { it.install(context) },
        true
    )

    constructor(
        tokenStorage: TokenStorage,
        credentialStorage: CredentialStorage
    ) : this(tokenStorage, credentialStorage, false)

    private val coreAuthApi: CoreAuthApi = RetrofitAuthApi()
    private val dataAuthApi: DataAuthApi = RetrofitAuthRepositoryApi()

    override val sessionManager: SessionManager by lazy { SessionManager(credentialStorage, coreAuthApi) }
    override val authRepository: AuthRepository by lazy { AuthRepositoryImpl(api = dataAuthApi, tokenStorage = tokenStorage) }
    override val cacheManager: OfflineCacheManager by lazy { OfflineCacheManager() }
    val demoSession: DemoSessionController by lazy { DemoSessionController() }

    override fun onCreate() {
        super.onCreate()
        if (installOnCreate) {
            SharedTokenStorage.install(this)
            SharedCredentialStorage.install(this)
        }
    }
}
