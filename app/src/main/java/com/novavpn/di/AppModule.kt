package com.novavpn.di

import com.novavpn.core.common.ConnectivityObserver
import com.novavpn.core.di.ApplicationScope
import com.novavpn.core.di.IoDispatcher
import com.novavpn.core.network.AndroidConnectivityObserver
import com.novavpn.data.apps.AndroidInstalledAppsRepository
import com.novavpn.data.auth.FirebaseAuthRepository
import com.novavpn.data.billing.UnconfiguredBillingRepository
import com.novavpn.data.device.LocalDeviceRepository
import com.novavpn.data.preferences.PreferencesRepositoryImpl
import com.novavpn.data.profile.FirestoreUserProfileRepository
import com.novavpn.data.provider.UnconfiguredVpnProvider
import com.novavpn.domain.repositories.AuthRepository
import com.novavpn.domain.repositories.BillingRepository
import com.novavpn.domain.repositories.DeviceRepository
import com.novavpn.domain.repositories.InstalledAppsRepository
import com.novavpn.domain.repositories.PreferencesRepository
import com.novavpn.domain.repositories.UserProfileRepository
import com.novavpn.domain.repositories.VpnProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    /**
     * Shared HTTP client. Retrofit services are added once the backend contract
     * and base URL exist; no endpoint is invented here.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindConnectivityObserver(impl: AndroidConnectivityObserver): ConnectivityObserver

    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(impl: AndroidInstalledAppsRepository): InstalledAppsRepository

    // Every binding below is a real implementation or an honest "not configured"
    // placeholder. No mock/demo data is shipped in the app.
    @Binds
    @Singleton
    abstract fun bindVpnProvider(impl: UnconfiguredVpnProvider): VpnProvider

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(impl: FirestoreUserProfileRepository): UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindBillingRepository(impl: UnconfiguredBillingRepository): BillingRepository

    @Binds
    @Singleton
    abstract fun bindDeviceRepository(impl: LocalDeviceRepository): DeviceRepository
}
