package com.example

import com.example.domain.model.HourlyForecast
import com.example.domain.model.SavedLocation
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.UserUnits
import com.example.domain.model.WeatherFormatters
import com.example.domain.model.WeatherSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherEnhancementsTest {

    private fun hour(
        label: String,
        prob: Int,
        mm: Double,
        isNow: Boolean = false,
    ) = HourlyForecast(
        isoTime = "2026-12-08T12:00",
        hourLabel = label,
        tempC = 28.0,
        apparentTempC = 30.0,
        precipitationProbability = prob,
        precipitationMm = mm,
        weatherCode = 61,
        windSpeedKmh = 10.0,
        uvIndex = 5.0,
        isDay = true,
        isNow = isNow,
    )

    @Test
    fun `rain outlook reports dry window`() {
        val outlook = WeatherFormatters.rainOutlook(
            listOf(hour("Now", 5, 0.0, isNow = true), hour("1 PM", 10, 0.0))
        )
        assertEquals(10, outlook.maxProbabilityPercent)
        assertEquals(0, outlook.wetHourCount)
        assertTrue(outlook.summary.startsWith("Dry"))
    }

    @Test
    fun `rain outlook reports starting hour and amount`() {
        val outlook = WeatherFormatters.rainOutlook(
            listOf(
                hour("Now", 10, 0.0, isNow = true),
                hour("3 PM", 80, 1.2),
                hour("4 PM", 60, 0.8),
            )
        )
        assertEquals(80, outlook.maxProbabilityPercent)
        assertEquals(2, outlook.wetHourCount)
        assertEquals(2.0, outlook.expectedMm, 0.001)
        assertTrue(outlook.summary.contains("3 PM"))
    }

    @Test
    fun `rain outlook handles empty hourly data`() {
        val outlook = WeatherFormatters.rainOutlook(emptyList())
        assertEquals(0, outlook.maxProbabilityPercent)
        assertTrue(outlook.summary.contains("No hourly"))
    }

    @Test
    fun `visibility formatting and labels`() {
        assertEquals("--", WeatherFormatters.formatVisibility(null))
        assertEquals("800 m", WeatherFormatters.formatVisibility(800.0))
        assertEquals("12.5 km", WeatherFormatters.formatVisibility(12_500.0))
        assertEquals("Very poor", WeatherFormatters.visibilityLabel(500.0))
        assertEquals("Clear", WeatherFormatters.visibilityLabel(15_000.0))
    }

    @Test
    fun `share summary contains place temp and rain outlook`() {
        val location = SavedLocation(
            id = "city_1185241",
            name = "Dhaka",
            region = "Dhaka",
            country = "Bangladesh",
            latitude = 23.7104,
            longitude = 90.4074,
            isCurrentLocation = false,
            lastUpdatedMillis = 0L,
        )
        val snapshot = WeatherSnapshot(
            location = location,
            timezone = "Asia/Dhaka",
            currentTimeIso = "2026-12-08T12:00",
            tempC = 28.4,
            apparentTempC = 31.0,
            humidityPercent = 70,
            dewPointC = 22.0,
            isDay = true,
            precipitationMm = 0.0,
            weatherCode = 2,
            condition = WeatherFormatters.mapWmoCode(2, isDay = true),
            cloudCoverPercent = 40,
            pressureHpa = 1012.0,
            windSpeedKmh = 12.0,
            windDirectionDeg = 90,
            windGustsKmh = 20.0,
            currentUvIndex = 6.0,
            todayHighC = 31.0,
            todayLowC = 22.0,
            hourly = listOf(hour("Now", 10, 0.0, isNow = true)),
            daily = emptyList(),
            airQuality = null,
            advice = com.example.domain.model.DailyAdvice("Pleasant", "Enjoy"),
        )
        val text = WeatherFormatters.shareSummary(
            snapshot,
            UserUnits(temperature = TemperatureUnit.CELSIUS),
        )
        assertTrue(text.contains("Dhaka, Bangladesh"))
        assertTrue(text.contains("28°C"))
        assertTrue(text.contains("Partly Cloudy"))
        assertTrue(text.contains("Skyline"))
    }
}
