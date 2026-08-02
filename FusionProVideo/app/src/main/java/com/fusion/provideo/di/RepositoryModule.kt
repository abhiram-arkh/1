package com.fusion.provideo.di

import android.content.Context
import com.fusion.provideo.data.repository.SettingsRepositoryImpl
import com.fusion.provideo.database.AppDatabase
import com.fusion.provideo.domain.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(database: AppDatabase): SettingsRepository {
        return SettingsRepositoryImpl(database.settingsDao())
    }
}
