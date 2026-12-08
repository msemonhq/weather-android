package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.domain.model.WeatherCategory

val SkyDeepBlue = Color(0xFF0E4DA4)
val SkyCerulean = Color(0xFF2196F3)
val SunGold = Color(0xFFFFC107)
val SunAmber = Color(0xFFFF9800)
val MidnightIndigo = Color(0xFF0A1128)
val TwilightBlue = Color(0xFF1A2A5E)
val StormSlate = Color(0xFF1D3557)
val MistSilver = Color(0xFFB8C9D9)

val AqiGood = Color(0xFF4ADE80)
val AqiModerate = Color(0xFFFACC15)
val AqiSensitive = Color(0xFFFB923C)
val AqiUnhealthy = Color(0xFFF87171)
val AqiVeryUnhealthy = Color(0xFFC084FC)
val AqiHazardous = Color(0xFFEF4444)

data class SkyPalette(
    val topColor: Color,
    val middleColor: Color,
    val bottomColor: Color,
    val accentGlow: Color,
    val cardContainer: Color,
    val cardBorder: Color,
    val onSkyPrimary: Color,
    val onSkySecondary: Color,
    val chipContainer: Color,
)

fun skyPaletteFor(category: WeatherCategory, isDay: Boolean): SkyPalette {
    if (!isDay) {
        return when (category) {
            WeatherCategory.CLEAR -> SkyPalette(
                topColor = Color(0xFF070B1E),
                middleColor = Color(0xFF111C44),
                bottomColor = Color(0xFF1F326E),
                accentGlow = Color(0xFF7FA8FF),
                cardContainer = Color(0x24FFFFFF),
                cardBorder = Color(0x38FFFFFF),
                onSkyPrimary = Color(0xFFFFFFFF),
                onSkySecondary = Color(0xFFD0DEFF),
                chipContainer = Color(0x30FFFFFF),
            )
            WeatherCategory.THUNDERSTORM -> SkyPalette(
                topColor = Color(0xFF110D24),
                middleColor = Color(0xFF221B42),
                bottomColor = Color(0xFF342A5E),
                accentGlow = Color(0xFFB388FF),
                cardContainer = Color(0x22FFFFFF),
                cardBorder = Color(0x33FFFFFF),
                onSkyPrimary = Color(0xFFFFFFFF),
                onSkySecondary = Color(0xFFDAD4F5),
                chipContainer = Color(0x2EFFFFFF),
            )
            else -> SkyPalette(
                topColor = Color(0xFF10192B),
                middleColor = Color(0xFF1B2B44),
                bottomColor = Color(0xFF2C4263),
                accentGlow = Color(0xFF8FB8E8),
                cardContainer = Color(0x22FFFFFF),
                cardBorder = Color(0x33FFFFFF),
                onSkyPrimary = Color(0xFFFFFFFF),
                onSkySecondary = Color(0xFFD2E2F5),
                chipContainer = Color(0x2EFFFFFF),
            )
        }
    }

    return when (category) {
        WeatherCategory.CLEAR -> SkyPalette(
            topColor = Color(0xFF0E53B8),
            middleColor = Color(0xFF2386E8),
            bottomColor = Color(0xFF56B7FA),
            accentGlow = Color(0xFFFFD86F),
            cardContainer = Color(0x26FFFFFF),
            cardBorder = Color(0x42FFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFE7F3FF),
            chipContainer = Color(0x32FFFFFF),
        )
        WeatherCategory.PARTLY_CLOUDY -> SkyPalette(
            topColor = Color(0xFF1A5B9C),
            middleColor = Color(0xFF3A7EBF),
            bottomColor = Color(0xFF72ABD9),
            accentGlow = Color(0xFFFFDF8A),
            cardContainer = Color(0x26FFFFFF),
            cardBorder = Color(0x40FFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFE6F1FC),
            chipContainer = Color(0x30FFFFFF),
        )
        WeatherCategory.OVERCAST -> SkyPalette(
            topColor = Color(0xFF34495E),
            middleColor = Color(0xFF4C6680),
            bottomColor = Color(0xFF748DA6),
            accentGlow = Color(0xFFC5D8EA),
            cardContainer = Color(0x26FFFFFF),
            cardBorder = Color(0x3DFFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFE3ECF5),
            chipContainer = Color(0x30FFFFFF),
        )
        WeatherCategory.FOG -> SkyPalette(
            topColor = Color(0xFF475766),
            middleColor = Color(0xFF637687),
            bottomColor = Color(0xFF8EA1B2),
            accentGlow = Color(0xFFE2ECF2),
            cardContainer = Color(0x29FFFFFF),
            cardBorder = Color(0x42FFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFEAF1F7),
            chipContainer = Color(0x33FFFFFF),
        )
        WeatherCategory.DRIZZLE, WeatherCategory.RAIN -> SkyPalette(
            topColor = Color(0xFF173152),
            middleColor = Color(0xFF264D78),
            bottomColor = Color(0xFF3B6E9C),
            accentGlow = Color(0xFF7CC6FE),
            cardContainer = Color(0x24FFFFFF),
            cardBorder = Color(0x3BFFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFD8EBFA),
            chipContainer = Color(0x30FFFFFF),
        )
        WeatherCategory.SNOW -> SkyPalette(
            topColor = Color(0xFF2F5573),
            middleColor = Color(0xFF4E7A9C),
            bottomColor = Color(0xFF83ABC7),
            accentGlow = Color(0xFFE8F6FF),
            cardContainer = Color(0x2BFFFFFF),
            cardBorder = Color(0x47FFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFEDF7FF),
            chipContainer = Color(0x36FFFFFF),
        )
        WeatherCategory.THUNDERSTORM -> SkyPalette(
            topColor = Color(0xFF191636),
            middleColor = Color(0xFF2C2657),
            bottomColor = Color(0xFF443B7A),
            accentGlow = Color(0xFFFFD54F),
            cardContainer = Color(0x24FFFFFF),
            cardBorder = Color(0x3BFFFFFF),
            onSkyPrimary = Color(0xFFFFFFFF),
            onSkySecondary = Color(0xFFE2DDFB),
            chipContainer = Color(0x30FFFFFF),
        )
    }
}
