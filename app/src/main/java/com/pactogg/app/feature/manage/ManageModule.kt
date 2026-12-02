package com.pactogg.app.feature.manage

import com.pactogg.app.BuildConfig
import com.pactogg.app.core.network.ApiClientFactory
import com.pactogg.app.core.offline.OfflineCache
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.feature.manage.data.ApiManageRepository
import com.pactogg.app.feature.manage.data.ManageApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Spec PL-16: mismo cliente que el resto de la API (TLS, caché sin conexión y sin reintentos automáticos). */
@Module
@InstallIn(SingletonComponent::class)
object ManageModule {
    @Provides
    @Singleton
    fun manageApi(factory: ApiClientFactory, offline: OfflineCache): ManageApi {
        val client = ApiClientFactory.defaultClient().newBuilder().retryOnConnectionFailure(false)
            .addInterceptor(offline).build()
        return factory.create(BuildConfig.API_BASE_URL, client).create(ManageApi::class.java)
    }

    @Provides
    @Singleton
    fun manage(api: ManageApi, sessions: SessionManager): ApiManageRepository = ApiManageRepository(api, sessions)
}
