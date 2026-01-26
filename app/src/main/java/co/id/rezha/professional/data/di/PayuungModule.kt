package co.id.rezha.professional.data.di

import co.id.rezha.professional.data.network.api.PayuungService
import co.id.rezha.professional.data.repositories.PayuungRepository
import co.id.rezha.professional.data.repositories.PayuungRepositoryImpl
import co.id.rezha.professional.helpers.Constant
import co.id.rezha.professional.utils.DebugInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object PayuungModule {
    @Provides
    @Singleton
    fun provideDebugInterceptor(): DebugInterceptor {
        return DebugInterceptor()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(debugInterceptor: DebugInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(debugInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constant.BASE_URL_DEV)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun providePayuungRepository(payuungService: PayuungService): PayuungRepository {
        return PayuungRepositoryImpl(payuungService)
    }

    @Provides
    @Singleton
    fun providePayuungService(retrofit: Retrofit): PayuungService {
        return retrofit.create(PayuungService::class.java)
    }
}