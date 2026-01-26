package co.id.rezha.professional.data.di

import co.id.rezha.professional.data.network.RetrofitBuilder
import co.id.rezha.professional.data.network.api.ApiService
import co.id.rezha.professional.data.repositories.LastLocationRepository
import co.id.rezha.professional.data.repositories.UserRepository
import co.id.rezha.professional.data.repositories.UserRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiService(): ApiService = RetrofitBuilder.apiService

    @Provides
    @Singleton
    fun provideUserRepository(apiService: ApiService): UserRepository {
        return UserRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideLastLocationRepository(): LastLocationRepository {
        return LastLocationRepository()
    }


}