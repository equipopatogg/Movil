package com.pactogg.app.core.di

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.pactogg.app.BuildConfig
import com.pactogg.app.core.network.ApiClientFactory
import com.pactogg.app.core.network.PactoApi
import com.pactogg.app.core.offline.OfflineCache
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.feature.auth.data.EncryptedSessionStore
import com.pactogg.app.feature.auth.data.GoogleSignOutStore
import com.pactogg.app.feature.auth.domain.SessionStore
import com.pactogg.app.feature.connected.data.ApiProductRepository
import com.pactogg.app.feature.connected.domain.ProductRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Module
@InstallIn(SingletonComponent::class)
object ConnectedModule {
    private val credentialScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun api(factory: ApiClientFactory, offline: OfflineCache): PactoApi {
        val client = ApiClientFactory.defaultClient().newBuilder().retryOnConnectionFailure(false)
            .addInterceptor(offline).build()
        return factory.create(BuildConfig.API_BASE_URL, client).create(PactoApi::class.java)
    }

    @Provides
    @Singleton
    fun playApi(factory: ApiClientFactory, offline: OfflineCache): com.pactogg.app.feature.play.data.PlayApi {
        val client = ApiClientFactory.defaultClient().newBuilder().retryOnConnectionFailure(false)
            .addInterceptor(offline).build()
        return factory.create(BuildConfig.API_BASE_URL, client)
            .create(com.pactogg.app.feature.play.data.PlayApi::class.java)
    }

    @Provides
    @Singleton
    fun play(api: com.pactogg.app.feature.play.data.PlayApi, sessions: SessionManager):
        com.pactogg.app.feature.play.domain.PlayRepository =
        com.pactogg.app.feature.play.data.ApiPlayRepository(api, sessions)

    @Provides
    @Singleton
    fun store(@ApplicationContext context: Context): SessionStore =
        GoogleSignOutStore(EncryptedSessionStore(context)) {
            credentialScope.launch {
                runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
            }
        }

    @Provides
    @Singleton
    fun sessions(api: PactoApi, store: SessionStore): SessionManager = SessionManager(api, store)

    @Provides
    @Singleton
    fun socials(api: PactoApi, sessions: SessionManager):
        com.pactogg.app.feature.connected.domain.SocialRepository =
        com.pactogg.app.feature.connected.data.ApiSocialRepository(api, sessions)

    @Provides
    @Singleton
    fun products(api: PactoApi, sessions: SessionManager): ProductRepository = ApiProductRepository(api, sessions)
}
