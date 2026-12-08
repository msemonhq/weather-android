package com.example

import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherCategory
import com.example.domain.model.WeatherFormatters
import com.example.domain.model.WindUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherFormattersTest {
    @Test
    fun `temperature conversion formats Celsius and Fahrenheit accurately`() {
        assertEquals("25°", WeatherFormatters.formatTemp(25.2, TemperatureUnit.CELSIUS))
        assertEquals("77°F", WeatherFormatters.formatTemp(25.0, TemperatureUnit.FAHRENHEIT, withUnit = true))
    }

    @Test
    fun `wind formatting and compass directions map properly`() {
        assertEquals("N", WeatherFormatters.windCompassDirection(358))
        assertEquals("E", WeatherFormatters.windCompassDirection(90))
        assertEquals("SW", WeatherFormatters.windCompassDirection(225))
        assertEquals("36 km/h", WeatherFormatters.formatWind(36.0, WindUnit.KMH))
        assertEquals("10.0 m/s", WeatherFormatters.formatWind(36.0, WindUnit.MS))
    }

    @Test
    fun `pressure and WMO code mappers return expected labels`() {
        assertEquals("1013 hPa", WeatherFormatters.formatPressure(1013.2, PressureUnit.HPA))
        val storm = WeatherFormatters.mapWmoCode(95, isDay = true)
        assertEquals(WeatherCategory.THUNDERSTORM, storm.category)
        assertEquals("Thunderstorm", storm.title)
        val clearNight = WeatherFormatters.mapWmoCode(0, isDay = false)
        assertEquals("Clear Night", clearNight.title)
    }

    @Test
    fun `aqi categories classify standard ranges`() {
        assertEquals("Good", WeatherFormatters.aqiCategoryAndAdvice(32).first)
        assertEquals("Moderate", WeatherFormatters.aqiCategoryAndAdvice(78).first)
        assertEquals("Unhealthy", WeatherFormatters.aqiCategoryAndAdvice(165).first)
    }
}
