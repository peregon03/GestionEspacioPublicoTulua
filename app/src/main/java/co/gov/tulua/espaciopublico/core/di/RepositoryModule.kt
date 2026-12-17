package co.gov.tulua.espaciopublico.core.di

import co.gov.tulua.espaciopublico.BuildConfig
import co.gov.tulua.espaciopublico.data.firebase.FirebaseAuthRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreDashboardRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreEventRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreModuleRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreRequestRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreSectorRepository
import co.gov.tulua.espaciopublico.data.firebase.FirestoreVendorRepository
import co.gov.tulua.espaciopublico.data.mock.MockAuthRepository
import co.gov.tulua.espaciopublico.data.mock.MockDashboardRepository
import co.gov.tulua.espaciopublico.data.mock.MockEventRepository
import co.gov.tulua.espaciopublico.data.mock.MockModuleRepository
import co.gov.tulua.espaciopublico.data.mock.MockRequestRepository
import co.gov.tulua.espaciopublico.data.mock.MockSectorRepository
import co.gov.tulua.espaciopublico.data.mock.MockVendorRepository
import co.gov.tulua.espaciopublico.domain.repository.AuthRepository
import co.gov.tulua.espaciopublico.domain.repository.DashboardRepository
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import co.gov.tulua.espaciopublico.domain.repository.ModuleRepository
import co.gov.tulua.espaciopublico.domain.repository.RequestRepository
import co.gov.tulua.espaciopublico.domain.repository.SectorRepository
import co.gov.tulua.espaciopublico.domain.repository.VendorRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        mock: MockAuthRepository,
        firebase: FirebaseAuthRepository,
    ): AuthRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideSectorRepository(
        mock: MockSectorRepository,
        firebase: FirestoreSectorRepository,
    ): SectorRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideVendorRepository(
        mock: MockVendorRepository,
        firebase: FirestoreVendorRepository,
    ): VendorRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideModuleRepository(
        mock: MockModuleRepository,
        firebase: FirestoreModuleRepository,
    ): ModuleRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideEventRepository(
        mock: MockEventRepository,
        firebase: FirestoreEventRepository,
    ): EventRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideRequestRepository(
        mock: MockRequestRepository,
        firebase: FirestoreRequestRepository,
    ): RequestRepository = if (BuildConfig.USE_MOCK) mock else firebase

    @Provides
    @Singleton
    fun provideDashboardRepository(
        mock: MockDashboardRepository,
        firebase: FirestoreDashboardRepository,
    ): DashboardRepository = if (BuildConfig.USE_MOCK) mock else firebase
}
