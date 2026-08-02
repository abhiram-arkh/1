package com.fusion.provideo.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fusion.provideo.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for app settings
 */
@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 0")
    fun getSettings(): Flow<AppSettings?>
    
    @Query("SELECT * FROM app_settings WHERE id = 0")
    suspend fun getSettingsOnce(): AppSettings?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettings)
    
    @Query("DELETE FROM app_settings")
    suspend fun clearSettings()
}
