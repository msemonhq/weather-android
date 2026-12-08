package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val cachedForecastJson: String? = null,
    val cachedAqiJson: String? = null,
    val lastUpdatedMillis: Long = 0L,
    val sortOrder: Int = 0,
)

@Dao
interface LocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY isCurrentLocation DESC, sortOrder ASC, lastUpdatedMillis DESC")
    fun observeAllLocations(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE id = :id LIMIT 1")
    suspend fun getLocationById(id: String): SavedLocationEntity?

    @Query("SELECT * FROM saved_locations WHERE id = :id LIMIT 1")
    fun observeLocationById(id: String): Flow<SavedLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocation(location: SavedLocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteLocationById(id: String)

    @Query("UPDATE saved_locations SET cachedForecastJson = :forecastJson, cachedAqiJson = :aqiJson, lastUpdatedMillis = :updatedAt WHERE id = :id")
    suspend fun updateCachedWeather(
        id: String,
        forecastJson: String,
        aqiJson: String?,
        updatedAt: Long,
    )
}

@Database(entities = [SavedLocationEntity::class], version = 1, exportSchema = false)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao

    companion object {
        @Volatile
        private var INSTANCE: WeatherDatabase? = null

        fun getInstance(context: Context): WeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WeatherDatabase::class.java,
                    "skyline_weather.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
