package com.fusion.provideo.data.repository

import com.fusion.provideo.database.SettingsDao
import com.fusion.provideo.domain.model.AppSettings
import com.fusion.provideo.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository implementation for managing app settings with persistence
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao
) : SettingsRepository {

    override val settingsFlow: Flow<AppSettings?> = settingsDao.getSettings()
    
    override suspend fun getSettings(): AppSettings? = settingsDao.getSettingsOnce()
    
    override suspend fun saveSettings(settings: AppSettings) {
        settingsDao.saveSettings(settings)
    }
    
    override suspend fun getOrCreateDefaultSettings(): AppSettings {
        return getSettings() ?: AppSettings().also { saveSettings(it) }
    }
}
