package com.example.data.repository

import com.example.data.local.LocationDao
import com.example.data.local.SavedLocationEntity
import com.example.data.location.LocationTracker
import com.example.data.remote.AirQualityApiService
import com.example.data.remote.AirQualityResponseDto
import com.example.data.remote.ForecastResponseDto
import com.example.data.remote.GeocodingApiService
import com.example.data.remote.NetworkModule
import com.example.data.remote.WeatherApiService
import com.example.domain.model.AirQualitySnapshot
import com.example.domain.model.CitySearchResult
import com.example.domain.model.DailyAdvice
import com.example.domain.model.DailyForecast
import com.example.domain.model.HourlyForecast
import com.example.domain.model.SavedLocation
import com.example.domain.model.WeatherFormatters
import com.example.domain.model.WeatherSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class WeatherRepository(
    private val locationDao: LocationDao,
    private val locationTracker: LocationTracker,
    private val weatherApi: WeatherApiService = NetworkModule.weatherApi,
    private val airQualityApi: AirQualityApiService = NetworkModule.airQualityApi,
    private val geocodingApi: GeocodingApiService = NetworkModule.geocodingApi,
) {
    private val forecastAdapter = NetworkModule.moshi.adapter(ForecastResponseDto::class.java)
    private val aqiAdapter = NetworkModule.moshi.adapter(AirQualityResponseDto::class.java)

    val savedLocations: Flow<List<SavedLocation>> = locationDao.observeAllLocations().map { entities ->
        entities.map { entity ->
            val cachedForecast = entity.cachedForecastJson?.let {
                runCatching { forecastAdapter.fromJson(it) }.getOrNull()
            }
            SavedLocation(
                id = entity.id,
                name = entity.name,
                region = entity.region,
                country = entity.country,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isCurrentLocation = entity.isCurrentLocation,
                lastUpdatedMillis = entity.lastUpdatedMillis,
                previewTempC = cachedForecast?.current?.temperature2m,
                previewConditionCode = cachedForecast?.current?.weatherCode,
                previewIsDay = (cachedForecast?.current?.isDay ?: 1) == 1,
            )
        }
    }

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext Result.success(emptyList())
        runCatching {
            val response = geocodingApi.searchLocations(trimmed)
            response.results.orEmpty().map { dto ->
                CitySearchResult(
                    id = "city_${dto.id}",
                    name = dto.name,
                    region = dto.admin1.orEmpty(),
                    country = dto.country.orEmpty(),
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                )
            }
        }
    }

    suspend fun saveAndSelectCity(city: CitySearchResult): SavedLocation = withContext(Dispatchers.IO) {
        val existing = locationDao.getLocationById(city.id)
        val entity = existing?.copy(
            name = city.name,
            region = city.region,
            country = city.country,
            latitude = city.latitude,
            longitude = city.longitude,
        ) ?: SavedLocationEntity(
            id = city.id,
            name = city.name,
            region = city.region,
            country = city.country,
            latitude = city.latitude,
            longitude = city.longitude,
            isCurrentLocation = false,
            sortOrder = 1,
        )
        locationDao.upsertLocation(entity)
        SavedLocation(
            id = entity.id,
            name = entity.name,
            region = entity.region,
            country = entity.country,
            latitude = entity.latitude,
            longitude = entity.longitude,
            isCurrentLocation = entity.isCurrentLocation,
            lastUpdatedMillis = entity.lastUpdatedMillis,
        )
    }

    suspend fun resolveAndSaveCurrentLocation(): Result<SavedLocation> = withContext(Dispatchers.IO) {
        val resolved = locationTracker.getCurrentLocation()
            ?: return@withContext Result.failure(IllegalStateException("Unable to detect GPS location. Try searching for your city."))
        val existing = locationDao.getLocationById(GPS_LOCATION_ID)
        val entity = SavedLocationEntity(
            id = GPS_LOCATION_ID,
            name = resolved.cityName,
            region = resolved.region,
            country = resolved.country,
            latitude = resolved.latitude,
            longitude = resolved.longitude,
            isCurrentLocation = true,
            cachedForecastJson = existing?.cachedForecastJson,
            cachedAqiJson = existing?.cachedAqiJson,
            lastUpdatedMillis = existing?.lastUpdatedMillis ?: 0L,
            sortOrder = 0,
        )
        locationDao.upsertLocation(entity)
        Result.success(
            SavedLocation(
                id = entity.id,
                name = entity.name,
                region = entity.region,
                country = entity.country,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isCurrentLocation = true,
                lastUpdatedMillis = entity.lastUpdatedMillis,
            )
        )
    }

    suspend fun deleteLocation(id: String) = withContext(Dispatchers.IO) {
        locationDao.deleteLocationById(id)
    }

    suspend fun getCachedSnapshot(locationId: String): WeatherSnapshot? = withContext(Dispatchers.IO) {
        val entity = locationDao.getLocationById(locationId) ?: return@withContext null
        val forecastJson = entity.cachedForecastJson ?: return@withContext null
        val forecastDto = runCatching { forecastAdapter.fromJson(forecastJson) }.getOrNull()
            ?: return@withContext null
        val aqiDto = entity.cachedAqiJson?.let { runCatching { aqiAdapter.fromJson(it) }.getOrNull() }
        mapToSnapshot(entity, forecastDto, aqiDto, isCached = true)
    }

    suspend fun refreshWeather(locationId: String): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        val entity = locationDao.getLocationById(locationId)
            ?: return@withContext Result.failure(IllegalStateException("Location not found"))

        try {
            val (forecastDto, aqiDto) = coroutineScope {
                val forecastDeferred = async {
                    weatherApi.getForecast(
                        latitude = entity.latitude,
                        longitude = entity.longitude,
                    )
                }
                val aqiDeferred = async {
                    runCatching {
                        airQualityApi.getAirQuality(
                            latitude = entity.latitude,
                            longitude = entity.longitude,
                        )
                    }.getOrNull()
                }
                forecastDeferred.await() to aqiDeferred.await()
            }

            val now = System.currentTimeMillis()
            val forecastJson = forecastAdapter.toJson(forecastDto)
            val aqiJson = aqiDto?.let { aqiAdapter.toJson(it) }
            locationDao.updateCachedWeather(
                id = entity.id,
                forecastJson = forecastJson,
                aqiJson = aqiJson,
                updatedAt = now,
            )
            val updatedEntity = entity.copy(
                cachedForecastJson = forecastJson,
                cachedAqiJson = aqiJson,
                lastUpdatedMillis = now,
            )
            val snapshot = mapToSnapshot(updatedEntity, forecastDto, aqiDto, isCached = false)
                ?: return@withContext Result.failure(IllegalStateException("Incomplete weather response"))
            Result.success(snapshot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = getCachedSnapshot(locationId)
            if (cached != null) {
                Result.success(cached.copy(isCached = true))
            } else {
                Result.failure(e)
            }
        }
    }

    private fun mapToSnapshot(
        entity: SavedLocationEntity,
        forecast: ForecastResponseDto,
        aqi: AirQualityResponseDto?,
        isCached: Boolean,
    ): WeatherSnapshot? {
        val current = forecast.current ?: return null
        val isDay = current.isDay == 1
        val condition = WeatherFormatters.mapWmoCode(current.weatherCode, isDay)

        val hourlyDto = forecast.hourly
        val hourlyList = mutableListOf<HourlyForecast>()
        if (hourlyDto != null && hourlyDto.time.isNotEmpty()) {
            val currentHourPrefix = current.time.take(13) // "YYYY-MM-DDTHH"
            val startIndex = hourlyDto.time.indexOfFirst { it.startsWith(currentHourPrefix) }
                .let { if (it >= 0) it else 0 }
            val endIndex = (startIndex + 24).coerceAtMost(hourlyDto.time.size)
            for (i in startIndex until endIndex) {
                val iso = hourlyDto.time[i]
                val isNow = i == startIndex
                hourlyList.add(
                    HourlyForecast(
                        isoTime = iso,
                        hourLabel = if (isNow) "Now" else formatHourLabel(iso),
                        tempC = hourlyDto.temperature2m.getOrElse(i) { current.temperature2m },
                        apparentTempC = hourlyDto.apparentTemperature.getOrElse(i) { current.apparentTemperature },
                        precipitationProbability = hourlyDto.precipitationProbability.getOrNull(i) ?: 0,
                        precipitationMm = hourlyDto.precipitation.getOrElse(i) { 0.0 },
                        weatherCode = hourlyDto.weatherCode.getOrElse(i) { current.weatherCode },
                        windSpeedKmh = hourlyDto.windSpeed10m.getOrElse(i) { current.windSpeed10m },
                        uvIndex = hourlyDto.uvIndex.getOrNull(i) ?: 0.0,
                        isDay = hourlyDto.isDay.getOrElse(i) { current.isDay } == 1,
                        isNow = isNow,
                        visibilityMeters = hourlyDto.visibility.getOrNull(i),
                    )
                )
            }
        }

        val dailyDto = forecast.daily
        val dailyList = mutableListOf<DailyForecast>()
        if (dailyDto != null && dailyDto.time.isNotEmpty()) {
            for (i in dailyDto.time.indices) {
                val isoDate = dailyDto.time[i]
                val sunriseIso = dailyDto.sunrise.getOrElse(i) { "" }
                val sunsetIso = dailyDto.sunset.getOrElse(i) { "" }
                dailyList.add(
                    DailyForecast(
                        isoDate = isoDate,
                        dayLabel = if (i == 0) "Today" else formatDayName(isoDate),
                        dateLabel = formatShortDate(isoDate),
                        weatherCode = dailyDto.weatherCode.getOrElse(i) { current.weatherCode },
                        maxTempC = dailyDto.temperature2mMax.getOrElse(i) { current.temperature2m },
                        minTempC = dailyDto.temperature2mMin.getOrElse(i) { current.temperature2m },
                        sunriseIso = sunriseIso,
                        sunsetIso = sunsetIso,
                        sunriseLabel = formatTimeOnly(sunriseIso),
                        sunsetLabel = formatTimeOnly(sunsetIso),
                        uvIndexMax = dailyDto.uvIndexMax.getOrNull(i) ?: 0.0,
                        precipitationSumMm = dailyDto.precipitationSum.getOrNull(i) ?: 0.0,
                        precipitationProbabilityMax = dailyDto.precipitationProbabilityMax.getOrNull(i) ?: 0,
                        windSpeedMaxKmh = dailyDto.windSpeed10mMax.getOrElse(i) { current.windSpeed10m },
                    )
                )
            }
        }

        val currentUv = hourlyList.firstOrNull()?.uvIndex ?: (dailyList.firstOrNull()?.uvIndexMax ?: 0.0)
        val aqiSnapshot = aqi?.current?.let { c ->
            val usAqi = c.usAqi ?: return@let null
            val (label, advice) = WeatherFormatters.aqiCategoryAndAdvice(usAqi)
            AirQualitySnapshot(
                usAqi = usAqi,
                europeanAqi = c.europeanAqi,
                pm25 = c.pm25,
                pm10 = c.pm10,
                ozone = c.ozone,
                nitrogenDioxide = c.nitrogenDioxide,
                categoryLabel = label,
                advice = advice,
            )
        }

        val todayHigh = dailyList.firstOrNull()?.maxTempC ?: current.temperature2m
        val todayLow = dailyList.firstOrNull()?.minTempC ?: current.temperature2m
        val advice = buildDailyAdvice(
            tempC = current.temperature2m,
            apparentC = current.apparentTemperature,
            windKmh = current.windSpeed10m,
            currentUv = currentUv,
            hourly = hourlyList,
            aqi = aqiSnapshot,
        )

        val savedLoc = SavedLocation(
            id = entity.id,
            name = entity.name,
            region = entity.region,
            country = entity.country,
            latitude = entity.latitude,
            longitude = entity.longitude,
            isCurrentLocation = entity.isCurrentLocation,
            lastUpdatedMillis = entity.lastUpdatedMillis,
            previewTempC = current.temperature2m,
            previewConditionCode = current.weatherCode,
            previewIsDay = isDay,
        )

        return WeatherSnapshot(
            location = savedLoc,
            timezone = forecast.timezone ?: "Local",
            currentTimeIso = current.time,
            tempC = current.temperature2m,
            apparentTempC = current.apparentTemperature,
            humidityPercent = current.relativeHumidity2m,
            dewPointC = WeatherFormatters.calculateDewPointC(current.temperature2m, current.relativeHumidity2m),
            isDay = isDay,
            precipitationMm = current.precipitation,
            weatherCode = current.weatherCode,
            condition = condition,
            cloudCoverPercent = current.cloudCover,
            pressureHpa = current.surfacePressure,
            windSpeedKmh = current.windSpeed10m,
            windDirectionDeg = current.windDirection10m,
            windGustsKmh = current.windGusts10m,
            currentUvIndex = currentUv,
            visibilityMeters = hourlyList.firstOrNull()?.visibilityMeters,
            todayHighC = todayHigh,
            todayLowC = todayLow,
            hourly = hourlyList,
            daily = dailyList,
            airQuality = aqiSnapshot,
            advice = advice,
            isCached = isCached,
            lastUpdatedMillis = entity.lastUpdatedMillis,
        )
    }

    private fun buildDailyAdvice(
        tempC: Double,
        apparentC: Double,
        windKmh: Double,
        currentUv: Double,
        hourly: List<HourlyForecast>,
        aqi: AirQualitySnapshot?,
    ): DailyAdvice {
        val nextWetHour = hourly.take(12).firstOrNull { it.precipitationProbability >= 50 || it.precipitationMm >= 0.4 }
        if (nextWetHour != null) {
            return DailyAdvice(
                headline = "Carry an umbrella",
                detail = "${nextWetHour.precipitationProbability}% rain chance around ${nextWetHour.hourLabel}.",
            )
        }
        if (currentUv >= 6.0) {
            return DailyAdvice(
                headline = "Strong UV outside",
                detail = "UV index is ${currentUv.toInt()} (${WeatherFormatters.uvCategory(currentUv)}). Wear sunscreen & shades.",
            )
        }
        if (aqi != null && aqi.usAqi > 100) {
            return DailyAdvice(
                headline = "Air quality is ${aqi.categoryLabel}",
                detail = aqi.advice,
            )
        }
        if (windKmh >= 32.0) {
            return DailyAdvice(
                headline = "Breezy conditions",
                detail = "Gusty winds today — a windbreaker will keep you comfortable.",
            )
        }
        if (apparentC - tempC >= 3.5) {
            return DailyAdvice(
                headline = "Feels warmer than actual",
                detail = "Humidity raises the feels-like temperature. Stay hydrated.",
            )
        }
        return when {
            tempC >= 32.0 -> DailyAdvice("Warm weather ahead", "Light breathable clothing and water recommended.")
            tempC <= 12.0 -> DailyAdvice("Chilly air outside", "Layer up with a warm jacket before heading out.")
            else -> DailyAdvice("Pleasant conditions", "Great visibility and comfortable weather for heading out.")
        }
    }

    private fun formatHourLabel(iso: String): String {
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val formatter = SimpleDateFormat("h a", Locale.US)
            val date = parser.parse(iso) ?: return@runCatching iso.takeLast(5)
            formatter.format(date)
        }.getOrElse { iso.takeLast(5) }
    }

    private fun formatTimeOnly(iso: String): String {
        if (iso.isBlank()) return "--:--"
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val formatter = SimpleDateFormat("h:mm a", Locale.US)
            val date = parser.parse(iso) ?: return@runCatching iso.takeLast(5)
            formatter.format(date)
        }.getOrElse { iso.takeLast(5) }
    }

    private fun formatDayName(isoDate: String): String {
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatter = SimpleDateFormat("EEE", Locale.US)
            val date = parser.parse(isoDate) ?: return@runCatching isoDate
            formatter.format(date)
        }.getOrElse { isoDate }
    }

    private fun formatShortDate(isoDate: String): String {
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatter = SimpleDateFormat("MMM d", Locale.US)
            val date = parser.parse(isoDate) ?: return@runCatching isoDate
            formatter.format(date)
        }.getOrElse { isoDate }
    }

    companion object {
        const val GPS_LOCATION_ID = "gps_current_location"

        val QUICK_START_CITIES = listOf(
            CitySearchResult("city_1185241", "Dhaka", "Dhaka", "Bangladesh", 23.7104, 90.4074),
            CitySearchResult("city_2643743", "London", "England", "United Kingdom", 51.5085, -0.1257),
            CitySearchResult("city_1850147", "Tokyo", "Tokyo", "Japan", 35.6895, 139.6917),
            CitySearchResult("city_5128581", "New York", "New York", "United States", 40.7143, -74.0060),
            CitySearchResult("city_1880252", "Singapore", "Central Singapore", "Singapore", 1.2897, 103.8501),
        )

        val BANGLADESH_CITIES = listOf(
            CitySearchResult("city_1185241", "Dhaka", "Dhaka", "Bangladesh", 23.7104, 90.4074),
            CitySearchResult("city_1205733", "Chattogram", "Chattogram", "Bangladesh", 22.3384, 91.8317),
            CitySearchResult("city_1336138", "Khulna", "Khulna", "Bangladesh", 22.8206, 89.5500),
            CitySearchResult("city_1185129", "Rajshahi", "Rajshahi", "Bangladesh", 24.3745, 88.6042),
            CitySearchResult("city_1186311", "Sylhet", "Sylhet", "Bangladesh", 24.8949, 91.8687),
            CitySearchResult("city_1337170", "Barishal", "Barishal", "Bangladesh", 22.7010, 90.3535),
            CitySearchResult("city_1185895", "Rangpur", "Rangpur", "Bangladesh", 25.7439, 89.2752),
            CitySearchResult("city_1185246", "Mymensingh", "Mymensingh", "Bangladesh", 24.7471, 90.4203),
            CitySearchResult("city_1204973", "Cox's Bazar", "Chattogram", "Bangladesh", 21.4272, 92.0058),
            CitySearchResult("city_1336132", "Cumilla", "Chattogram", "Bangladesh", 23.4607, 91.1809),
        )
    }
}
