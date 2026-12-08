package com.example.domain.model

import kotlin.math.ln
import kotlin.math.roundToInt

enum class TemperatureUnit(val symbol: String, val label: String) {
    CELSIUS("°C", "Celsius (°C)"),
    FAHRENHEIT("°F", "Fahrenheit (°F)"),
}

enum class WindUnit(val symbol: String, val label: String) {
    KMH("km/h", "Kilometers per hour (km/h)"),
    MPH("mph", "Miles per hour (mph)"),
    MS("m/s", "Meters per second (m/s)"),
}

enum class PressureUnit(val symbol: String, val label: String) {
    HPA("hPa", "Hectopascals (hPa)"),
    INHG("inHg", "Inches of mercury (inHg)"),
}

data class UserUnits(
    val temperature: TemperatureUnit = TemperatureUnit.CELSIUS,
    val wind: WindUnit = WindUnit.KMH,
    val pressure: PressureUnit = PressureUnit.HPA,
)

enum class WeatherCategory {
    CLEAR,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM,
}

data class WeatherCondition(
    val code: Int,
    val title: String,
    val subtitle: String,
    val category: WeatherCategory,
)

data class CitySearchResult(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
)

data class SavedLocation(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean,
    val lastUpdatedMillis: Long,
    val previewTempC: Double? = null,
    val previewConditionCode: Int? = null,
    val previewIsDay: Boolean = true,
)

data class HourlyForecast(
    val isoTime: String,
    val hourLabel: String,
    val tempC: Double,
    val apparentTempC: Double,
    val precipitationProbability: Int,
    val precipitationMm: Double,
    val weatherCode: Int,
    val windSpeedKmh: Double,
    val uvIndex: Double,
    val isDay: Boolean,
    val isNow: Boolean = false,
    val visibilityMeters: Double? = null,
)

data class DailyForecast(
    val isoDate: String,
    val dayLabel: String,
    val dateLabel: String,
    val weatherCode: Int,
    val maxTempC: Double,
    val minTempC: Double,
    val sunriseIso: String,
    val sunsetIso: String,
    val sunriseLabel: String,
    val sunsetLabel: String,
    val uvIndexMax: Double,
    val precipitationSumMm: Double,
    val precipitationProbabilityMax: Int,
    val windSpeedMaxKmh: Double,
)

data class AirQualitySnapshot(
    val usAqi: Int,
    val europeanAqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val ozone: Double?,
    val nitrogenDioxide: Double?,
    val categoryLabel: String,
    val advice: String,
)

data class DailyAdvice(
    val headline: String,
    val detail: String,
)

data class WeatherSnapshot(
    val location: SavedLocation,
    val timezone: String,
    val currentTimeIso: String,
    val tempC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val dewPointC: Double,
    val isDay: Boolean,
    val precipitationMm: Double,
    val weatherCode: Int,
    val condition: WeatherCondition,
    val cloudCoverPercent: Int,
    val pressureHpa: Double,
    val windSpeedKmh: Double,
    val windDirectionDeg: Int,
    val windGustsKmh: Double,
    val currentUvIndex: Double,
    val visibilityMeters: Double? = null,
    val todayHighC: Double,
    val todayLowC: Double,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val airQuality: AirQualitySnapshot?,
    val advice: DailyAdvice,
    val isCached: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
)

data class RainOutlook(
    val summary: String,
    val maxProbabilityPercent: Int,
    val expectedMm: Double,
    val wetHourCount: Int,
)

object WeatherFormatters {
    fun formatTemp(celsius: Double, unit: TemperatureUnit, withUnit: Boolean = false): String {
        val value = when (unit) {
            TemperatureUnit.CELSIUS -> celsius.roundToInt()
            TemperatureUnit.FAHRENHEIT -> (celsius * 9.0 / 5.0 + 32.0).roundToInt()
        }
        return if (withUnit) "$value${unit.symbol}" else "$value°"
    }

    fun convertTempValue(celsius: Double, unit: TemperatureUnit): Float {
        return when (unit) {
            TemperatureUnit.CELSIUS -> celsius.toFloat()
            TemperatureUnit.FAHRENHEIT -> (celsius * 9.0 / 5.0 + 32.0).toFloat()
        }
    }

    fun formatWind(kmh: Double, unit: WindUnit): String {
        return when (unit) {
            WindUnit.KMH -> "${kmh.roundToInt()} km/h"
            WindUnit.MPH -> "${(kmh * 0.621371).roundToInt()} mph"
            WindUnit.MS -> String.format(java.util.Locale.US, "%.1f m/s", kmh / 3.6)
        }
    }

    fun formatPressure(hpa: Double, unit: PressureUnit): String {
        return when (unit) {
            PressureUnit.HPA -> "${hpa.roundToInt()} hPa"
            PressureUnit.INHG -> String.format(java.util.Locale.US, "%.2f inHg", hpa * 0.02953)
        }
    }

    fun windCompassDirection(degrees: Int): String {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val normalized = ((degrees % 360) + 360) % 360
        return dirs[((normalized + 22.5) / 45.0).toInt() % 8]
    }

    fun calculateDewPointC(tempC: Double, humidityPercent: Int): Double {
        val rh = humidityPercent.coerceIn(1, 100) / 100.0
        val a = 17.625
        val b = 243.04
        val alpha = ln(rh) + (a * tempC) / (b + tempC)
        return (b * alpha) / (a - alpha)
    }

    fun humidityComfortLabel(dewPointC: Double): String = when {
        dewPointC < 10.0 -> "Crisp & dry"
        dewPointC < 16.0 -> "Comfortable"
        dewPointC < 20.0 -> "Slightly humid"
        dewPointC < 24.0 -> "Sticky & muggy"
        else -> "Oppressive humidity"
    }

    fun uvCategory(uv: Double): String = when {
        uv < 3.0 -> "Low"
        uv < 6.0 -> "Moderate"
        uv < 8.0 -> "High"
        uv < 11.0 -> "Very High"
        else -> "Extreme"
    }

    fun uvAdvice(uv: Double): String = when {
        uv < 3.0 -> "No sun protection required"
        uv < 6.0 -> "Wear sunglasses in midday sun"
        uv < 8.0 -> "Apply SPF 30+ and seek shade"
        uv < 11.0 -> "Extra protection needed until 4 PM"
        else -> "Avoid midday sun exposure"
    }

    fun mapWmoCode(code: Int, isDay: Boolean): WeatherCondition = when (code) {
        0 -> WeatherCondition(
            code,
            if (isDay) "Clear Sky" else "Clear Night",
            if (isDay) "Bright sunshine & crisp visibility" else "Starlit sky & calm air",
            WeatherCategory.CLEAR,
        )
        1 -> WeatherCondition(
            code,
            "Mainly Clear",
            "Light passing clouds",
            WeatherCategory.PARTLY_CLOUDY,
        )
        2 -> WeatherCondition(
            code,
            "Partly Cloudy",
            "Balanced sun and cloud cover",
            WeatherCategory.PARTLY_CLOUDY,
        )
        3 -> WeatherCondition(
            code,
            "Overcast",
            "Dense cloud deck overhead",
            WeatherCategory.OVERCAST,
        )
        45, 48 -> WeatherCondition(
            code,
            "Foggy",
            "Reduced visibility near ground",
            WeatherCategory.FOG,
        )
        51, 53, 55 -> WeatherCondition(
            code,
            "Drizzle",
            "Light misty rainfall",
            WeatherCategory.DRIZZLE,
        )
        56, 57 -> WeatherCondition(
            code,
            "Freezing Drizzle",
            "Cold mist with slick surfaces",
            WeatherCategory.DRIZZLE,
        )
        61 -> WeatherCondition(
            code,
            "Light Rain",
            "Gentle steady showers",
            WeatherCategory.RAIN,
        )
        63 -> WeatherCondition(
            code,
            "Moderate Rain",
            "Consistent rain showers",
            WeatherCategory.RAIN,
        )
        65 -> WeatherCondition(
            code,
            "Heavy Rain",
            "Strong downpour expected",
            WeatherCategory.RAIN,
        )
        66, 67 -> WeatherCondition(
            code,
            "Freezing Rain",
            "Icy rainfall on cold surfaces",
            WeatherCategory.RAIN,
        )
        71, 73, 75, 77 -> WeatherCondition(
            code,
            "Snowfall",
            "Wintry flurries & cold air",
            WeatherCategory.SNOW,
        )
        80, 81, 82 -> WeatherCondition(
            code,
            "Rain Showers",
            "Passing rain bands",
            WeatherCategory.RAIN,
        )
        85, 86 -> WeatherCondition(
            code,
            "Snow Showers",
            "Intermittent wintry bursts",
            WeatherCategory.SNOW,
        )
        95, 96, 99 -> WeatherCondition(
            code,
            "Thunderstorm",
            "Active thunder & gusty winds",
            WeatherCategory.THUNDERSTORM,
        )
        else -> WeatherCondition(
            code,
            "Cloudy",
            "Variable sky conditions",
            WeatherCategory.OVERCAST,
        )
    }

    fun aqiCategoryAndAdvice(usAqi: Int): Pair<String, String> = when {
        usAqi <= 50 -> "Good" to "Clean air — ideal for outdoor exercise."
        usAqi <= 100 -> "Moderate" to "Acceptable air; sensitive individuals take note."
        usAqi <= 150 -> "Sensitive" to "Limit prolonged outdoor exertion if sensitive."
        usAqi <= 200 -> "Unhealthy" to "Reduce intense outdoor activities today."
        usAqi <= 300 -> "Very Unhealthy" to "Avoid outdoor exertion; keep windows shut."
        else -> "Hazardous" to "Stay indoors and use air filtration if available."
    }

    /** Next-12-hours rain summary from real hourly probability/amount data. */
    fun rainOutlook(hourly: List<HourlyForecast>): RainOutlook {
        val window = hourly.take(12)
        if (window.isEmpty()) {
            return RainOutlook("No hourly rain data available.", 0, 0.0, 0)
        }
        val maxProb = window.maxOf { it.precipitationProbability }
        val expectedMm = window.sumOf { it.precipitationMm }
        val wet = window.filter { it.precipitationProbability >= 50 || it.precipitationMm >= 0.4 }
        val summary = when {
            wet.isEmpty() && maxProb < 20 ->
                "Dry for the next 12 hours. Rain chance stays below 20%."
            wet.isEmpty() ->
                "Mostly dry next 12 hours, with up to $maxProb% rain chance."
            wet.first().isNow ->
                "Rain likely now, easing later. Up to $maxProb% chance, about " +
                    String.format(java.util.Locale.US, "%.1f", expectedMm) + " mm expected."
            else ->
                "Rain likely from ${wet.first().hourLabel}. Up to $maxProb% chance, about " +
                    String.format(java.util.Locale.US, "%.1f", expectedMm) + " mm expected."
        }
        return RainOutlook(summary, maxProb, expectedMm, wet.size)
    }

    fun formatVisibility(meters: Double?): String {
        if (meters == null) return "--"
        return if (meters >= 1000.0) {
            String.format(java.util.Locale.US, "%.1f km", meters / 1000.0)
        } else {
            "${meters.roundToInt()} m"
        }
    }

    fun visibilityLabel(meters: Double?): String = when {
        meters == null -> "Unavailable"
        meters < 1000.0 -> "Very poor"
        meters < 4000.0 -> "Poor"
        meters < 10000.0 -> "Moderate"
        else -> "Clear"
    }

    fun shareSummary(snapshot: WeatherSnapshot, units: UserUnits): String {
        val place = listOf(snapshot.location.name, snapshot.location.country)
            .filter { it.isNotBlank() }.joinToString(", ")
        val rain = rainOutlook(snapshot.hourly)
        return buildString {
            appendLine("$place: ${formatTemp(snapshot.tempC, units.temperature, withUnit = true)}, ${snapshot.condition.title}")
            appendLine(
                "Feels ${formatTemp(snapshot.apparentTempC, units.temperature)} · " +
                    "H ${formatTemp(snapshot.todayHighC, units.temperature)} / L ${formatTemp(snapshot.todayLowC, units.temperature)}"
            )
            appendLine("Humidity ${snapshot.humidityPercent}% · Wind ${formatWind(snapshot.windSpeedKmh, units.wind)} ${windCompassDirection(snapshot.windDirectionDeg)}")
            snapshot.airQuality?.let { appendLine("Air quality: US AQI ${it.usAqi} (${it.categoryLabel})") }
            append(rain.summary)
            append("\n— via Skyline")
        }
    }

    fun formatRelativeTime(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Just now"
        val diffMinutes = ((System.currentTimeMillis() - timestampMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 1L -> "Updated just now"
            diffMinutes == 1L -> "Updated 1 min ago"
            diffMinutes < 60L -> "Updated $diffMinutes mins ago"
            else -> {
                val hours = diffMinutes / 60L
                if (hours == 1L) "Updated 1 hr ago" else "Updated $hours hrs ago"
            }
        }
    }
}
