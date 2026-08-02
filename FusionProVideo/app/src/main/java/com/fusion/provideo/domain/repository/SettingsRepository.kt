package com.fusion.provideo.domain.repository

import com.fusion.provideo.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Interface for settings repository operations
 */
interface SettingsRepository {
    val settingsFlow: Flow<AppSettings?>
    
    suspend fun getSettings(): AppSettings?
    
    suspend fun saveSettings(settings: AppSettings)
    
    suspend fun getOrCreateDefaultSettings(): AppSettings
}
