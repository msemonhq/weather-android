package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.UserUnits
import com.example.domain.model.WindUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "skyline_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val PRESSURE_UNIT = stringPreferencesKey("pressure_unit")
        val SELECTED_LOCATION_ID = stringPreferencesKey("selected_location_id")
    }

    val userUnits: Flow<UserUnits> = context.dataStore.data.map { prefs ->
        val temp = prefs[Keys.TEMP_UNIT]?.let { runCatching { TemperatureUnit.valueOf(it) }.getOrNull() }
            ?: TemperatureUnit.CELSIUS
        val wind = prefs[Keys.WIND_UNIT]?.let { runCatching { WindUnit.valueOf(it) }.getOrNull() }
            ?: WindUnit.KMH
        val pressure = prefs[Keys.PRESSURE_UNIT]?.let { runCatching { PressureUnit.valueOf(it) }.getOrNull() }
            ?: PressureUnit.HPA
        UserUnits(temp, wind, pressure)
    }

    val selectedLocationId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_LOCATION_ID]
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setWindUnit(unit: WindUnit) {
        context.dataStore.edit { it[Keys.WIND_UNIT] = unit.name }
    }

    suspend fun setPressureUnit(unit: PressureUnit) {
        context.dataStore.edit { it[Keys.PRESSURE_UNIT] = unit.name }
    }

    suspend fun setSelectedLocationId(id: String) {
        context.dataStore.edit { it[Keys.SELECTED_LOCATION_ID] = id }
    }

    suspend fun clearSelectedLocationId() {
        context.dataStore.edit { it.remove(Keys.SELECTED_LOCATION_ID) }
    }
}
