package com.example.ui.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WeatherDatabase
import com.example.data.location.LocationTracker
import com.example.data.repository.WeatherRepository
import com.example.domain.model.CitySearchResult
import com.example.domain.model.PressureUnit
import com.example.domain.model.SavedLocation
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.UserUnits
import com.example.domain.model.WeatherSnapshot
import com.example.domain.model.WindUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val activeSnapshot: WeatherSnapshot? = null,
    val savedLocations: List<SavedLocation> = emptyList(),
    val units: UserUnits = UserUnits(),
    val searchQuery: String = "",
    val searchResults: List<CitySearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val isLoadingInitial: Boolean = true,
    val isRefreshing: Boolean = false,
    val isDetectingGps: Boolean = false,
    val errorMessage: String? = null,
    val searchError: String? = null,
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val database = WeatherDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val locationTracker = LocationTracker(application)
    private val repository = WeatherRepository(
        locationDao = database.locationDao(),
        locationTracker = locationTracker,
    )

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        observePreferences()
        observeSavedLocations()
        bootstrapInitialWeather()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefs.userUnits.collect { units ->
                _uiState.update { it.copy(units = units) }
            }
        }
    }

    private fun observeSavedLocations() {
        viewModelScope.launch {
            repository.savedLocations.collect { list ->
                _uiState.update { it.copy(savedLocations = list) }
            }
        }
    }

    private fun bootstrapInitialWeather() {
        viewModelScope.launch {
            val saved = repository.savedLocations.first()
            val selectedId = prefs.selectedLocationId.first()
            val targetId = when {
                selectedId != null && saved.any { it.id == selectedId } -> selectedId
                saved.isNotEmpty() -> saved.first().id
                else -> null
            }

            if (targetId != null) {
                launchLoad(targetId)
            } else if (hasCoarseLocationPermission()) {
                _uiState.update { it.copy(isLoadingInitial = false) }
                detectCurrentLocation()
            } else {
                _uiState.update { it.copy(isLoadingInitial = false) }
            }
        }
    }

    private fun hasCoarseLocationPermission(): Boolean {
        val ctx = getApplication<Application>()
        return ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun detectCurrentLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingGps = true, errorMessage = null) }
            val result = repository.resolveAndSaveCurrentLocation()
            result.onSuccess { loc ->
                prefs.setSelectedLocationId(loc.id)
                launchLoad(loc.id)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.message ?: "Could not detect current location.")
                }
            }
            _uiState.update { it.copy(isDetectingGps = false) }
        }
    }

    fun refreshActiveWeather() {
        val activeId = _uiState.value.activeSnapshot?.location?.id
            ?: _uiState.value.savedLocations.firstOrNull()?.id
            ?: return
        launchLoad(activeId)
    }

    private fun launchLoad(locationId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadLocationWeather(locationId) }
    }

    /** Called when the app returns to the foreground; refreshes only if stale. */
    fun refreshIfStale(maxAgeMillis: Long = 30 * 60 * 1000L) {
        val snapshot = _uiState.value.activeSnapshot ?: return
        if (_uiState.value.isRefreshing) return
        if (System.currentTimeMillis() - snapshot.lastUpdatedMillis >= maxAgeMillis) {
            launchLoad(snapshot.location.id)
        }
    }

    private suspend fun loadLocationWeather(locationId: String) {
        val cached = repository.getCachedSnapshot(locationId)
        if (cached != null) {
            _uiState.update { it.copy(activeSnapshot = cached, errorMessage = null) }
        }
        _uiState.update { it.copy(isRefreshing = true) }
        val result = repository.refreshWeather(locationId)
        result.onSuccess { snapshot ->
            _uiState.update {
                it.copy(
                    activeSnapshot = snapshot,
                    isRefreshing = false,
                    isLoadingInitial = false,
                    errorMessage = null,
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    isLoadingInitial = false,
                    errorMessage = err.localizedMessage ?: "Unable to fetch forecast. Check internet connection.",
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchError = null) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            delay(320)
            val result = repository.searchCities(query)
            // Ignore responses for a query the user has already moved past.
            if (_uiState.value.searchQuery != query) return@launch
            result.onSuccess { results ->
                _uiState.update { it.copy(searchResults = results, isSearching = false, searchError = null) }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchResults = emptyList(),
                        searchError = "City search failed. Check your connection and try again.",
                    )
                }
            }
        }
    }

    fun retrySearch() {
        val query = _uiState.value.searchQuery
        if (query.trim().length >= 2) onSearchQueryChanged(query)
    }

    fun selectCityFromSearch(city: CitySearchResult, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val saved = repository.saveAndSelectCity(city)
            prefs.setSelectedLocationId(saved.id)
            _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
            onDone()
            launchLoad(saved.id)
        }
    }

    fun selectSavedLocation(location: SavedLocation, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            prefs.setSelectedLocationId(location.id)
            onDone()
            launchLoad(location.id)
        }
    }

    fun deleteSavedLocation(locationId: String) {
        viewModelScope.launch {
            repository.deleteLocation(locationId)
            val remaining = repository.savedLocations.first()
            if (_uiState.value.activeSnapshot?.location?.id == locationId) {
                val next = remaining.firstOrNull()
                if (next != null) {
                    prefs.setSelectedLocationId(next.id)
                    launchLoad(next.id)
                } else {
                    prefs.clearSelectedLocationId()
                    _uiState.update { it.copy(activeSnapshot = null) }
                }
            }
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { prefs.setTemperatureUnit(unit) }
    }

    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch { prefs.setWindUnit(unit) }
    }

    fun setPressureUnit(unit: PressureUnit) {
        viewModelScope.launch { prefs.setPressureUnit(unit) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
