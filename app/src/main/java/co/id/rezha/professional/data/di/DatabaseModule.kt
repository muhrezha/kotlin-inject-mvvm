package co.id.rezha.professional.data.di

import android.content.Context
import co.id.rezha.professional.data.local.dao.TodoDao
import co.id.rezha.professional.data.local.dao.TokenDao
import co.id.rezha.professional.data.local.database.AppDatabase
import co.id.rezha.professional.data.repositories.TodoRepository
import co.id.rezha.professional.data.repositories.TodoRepositoryImpl
import co.id.rezha.professional.data.repositories.TokenRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideTodoDao(appDatabase: AppDatabase): TodoDao {
        return appDatabase.todoDao()
    }

    @Provides
    @Singleton
    fun provideTodoRepository(todoDao: TodoDao): TodoRepository {
        return TodoRepositoryImpl(todoDao)
    }


    @Provides
    @Singleton
    fun provideTokenDao(appDatabase: AppDatabase): TokenDao {
        return appDatabase.tokenDao()
    }

    @Provides
    @Singleton
    fun provideTokenRepository(tokenDao: TokenDao): TokenRepository {
        return TokenRepository(tokenDao)
    }

}