package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.HourlyForecast
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherCategory
import com.example.domain.model.WeatherFormatters
import com.example.ui.theme.SkyPalette
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassWeatherCard(
    palette: SkyPalette,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = palette.cardContainer,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun WeatherArtIcon(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
) {
    val condition = WeatherFormatters.mapWmoCode(weatherCode, isDay)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        fun drawSun(center: Offset, radius: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEA75), SunAmber),
                    center = center,
                    radius = radius * 1.4f,
                ),
                radius = radius,
                center = center,
            )
        }

        fun drawMoon(center: Offset, radius: Float) {
            drawCircle(
                color = Color(0xFFF6E7B4),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = Color(0xFF1A2A5E).copy(alpha = 0.85f),
                radius = radius * 0.82f,
                center = Offset(center.x + radius * 0.42f, center.y - radius * 0.25f),
            )
        }

        fun drawCloud(offsetY: Float = 0f, scale: Float = 1f, tint: Color = Color.White) {
            val baseY = cy + h * 0.14f * scale + offsetY
            drawCircle(
                color = tint.copy(alpha = 0.95f),
                radius = w * 0.19f * scale,
                center = Offset(cx - w * 0.16f * scale, baseY - h * 0.08f * scale),
            )
            drawCircle(
                color = tint,
                radius = w * 0.24f * scale,
                center = Offset(cx + w * 0.02f * scale, baseY - h * 0.14f * scale),
            )
            drawCircle(
                color = tint.copy(alpha = 0.95f),
                radius = w * 0.17f * scale,
                center = Offset(cx + w * 0.21f * scale, baseY - h * 0.05f * scale),
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(cx - w * 0.34f * scale, baseY - h * 0.06f * scale),
                size = Size(w * 0.68f * scale, h * 0.22f * scale),
                cornerRadius = CornerRadius(h * 0.11f * scale),
            )
        }

        when (condition.category) {
            WeatherCategory.CLEAR -> {
                if (isDay) {
                    drawCircle(
                        color = SunGold.copy(alpha = 0.24f),
                        radius = w * 0.44f,
                        center = Offset(cx, cy),
                    )
                    drawSun(Offset(cx, cy), w * 0.30f)
                } else {
                    drawMoon(Offset(cx, cy), w * 0.28f)
                }
            }
            WeatherCategory.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawSun(Offset(cx + w * 0.16f, cy - h * 0.16f), w * 0.20f)
                } else {
                    drawMoon(Offset(cx + w * 0.16f, cy - h * 0.16f), w * 0.18f)
                }
                drawCloud(offsetY = h * 0.04f, scale = 0.92f)
            }
            WeatherCategory.OVERCAST -> {
                drawCloud(offsetY = -h * 0.06f, scale = 0.85f, tint = Color(0xFFDCE6F2))
                drawCloud(offsetY = h * 0.06f, scale = 0.95f, tint = Color.White)
            }
            WeatherCategory.FOG -> {
                drawCloud(offsetY = -h * 0.08f, scale = 0.88f, tint = Color(0xFFE5EEF5))
                for (i in 0..2) {
                    val y = cy + h * (0.14f + i * 0.11f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.78f),
                        start = Offset(w * 0.2f, y),
                        end = Offset(w * 0.8f, y),
                        strokeWidth = h * 0.055f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            WeatherCategory.DRIZZLE, WeatherCategory.RAIN -> {
                drawCloud(offsetY = -h * 0.08f, scale = 0.92f, tint = Color(0xFFEAF3FA))
                val dropColor = Color(0xFF7CC6FE)
                val drops = listOf(-0.18f, 0f, 0.18f)
                drops.forEachIndexed { index, dx ->
                    val startX = cx + w * dx
                    val startY = cy + h * 0.18f + (index % 2) * h * 0.04f
                    drawLine(
                        color = dropColor,
                        start = Offset(startX, startY),
                        end = Offset(startX - w * 0.05f, startY + h * 0.16f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            WeatherCategory.SNOW -> {
                drawCloud(offsetY = -h * 0.08f, scale = 0.92f, tint = Color.White)
                val flakes = listOf(-0.18f, 0f, 0.18f)
                flakes.forEachIndexed { index, dx ->
                    drawCircle(
                        color = Color(0xFFE6F6FF),
                        radius = w * 0.045f,
                        center = Offset(cx + w * dx, cy + h * 0.24f + (index % 2) * h * 0.08f),
                    )
                }
            }
            WeatherCategory.THUNDERSTORM -> {
                drawCloud(offsetY = -h * 0.10f, scale = 0.92f, tint = Color(0xFFD2DCE8))
                val bolt = Path().apply {
                    moveTo(cx + w * 0.03f, cy + h * 0.10f)
                    lineTo(cx - w * 0.08f, cy + h * 0.26f)
                    lineTo(cx + w * 0.01f, cy + h * 0.26f)
                    lineTo(cx - w * 0.06f, cy + h * 0.42f)
                    lineTo(cx + w * 0.11f, cy + h * 0.21f)
                    lineTo(cx + w * 0.02f, cy + h * 0.21f)
                    close()
                }
                drawPath(bolt, color = SunGold)
            }
        }
    }
}

@Composable
fun HourlyTemperatureChart(
    hourly: List<HourlyForecast>,
    tempUnit: TemperatureUnit,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    if (hourly.size < 2) return
    val slice = hourly.take(12)
    val temps = slice.map { WeatherFormatters.convertTempValue(it.tempC, tempUnit) }
    val minTemp = (temps.minOrNull() ?: 0f) - 1.5f
    val maxTemp = (temps.maxOrNull() ?: 1f) + 1.5f
    val range = (maxTemp - minTemp).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val stepX = size.width / (temps.size - 1).coerceAtLeast(1)
            val points = temps.mapIndexed { idx, value ->
                val x = idx * stepX
                val normY = (value - minTemp) / range
                val y = size.height - normY * (size.height * 0.85f) - size.height * 0.08f
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val ctrlX = (p0.x + p1.x) / 2f
                    cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.accentGlow.copy(alpha = 0.35f),
                        Color.Transparent,
                    )
                )
            )

            drawPath(
                path = linePath,
                color = palette.accentGlow,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )

            points.forEachIndexed { idx, pt ->
                val radius = if (idx == 0) 4.5.dp.toPx() else 2.5.dp.toPx()
                drawCircle(
                    color = if (idx == 0) Color.White else palette.accentGlow,
                    radius = radius,
                    center = pt,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf(0, 3, 6, 9, slice.lastIndex).distinct().forEach { idx ->
                val item = slice[idx]
                Text(
                    text = "${item.hourLabel} • ${WeatherFormatters.formatTemp(item.tempC, tempUnit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onSkySecondary,
                )
            }
        }
    }
}

@Composable
fun DailyRangeBar(
    dayMinC: Double,
    dayMaxC: Double,
    weekMinC: Double,
    weekMaxC: Double,
    modifier: Modifier = Modifier,
) {
    val span = (weekMaxC - weekMinC).coerceAtLeast(1.0)
    val startFraction = ((dayMinC - weekMinC) / span).toFloat().coerceIn(0f, 0.92f)
    val endFraction = ((dayMaxC - weekMinC) / span).toFloat().coerceIn(startFraction + 0.08f, 1f)

    Canvas(
        modifier = modifier
            .height(6.dp)
    ) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            cornerRadius = CornerRadius(size.height / 2f),
        )
        val barLeft = size.width * startFraction
        val barWidth = (size.width * (endFraction - startFraction)).coerceAtLeast(size.height)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF64D2FF), SunGold, Color(0xFFFF7A59)),
                startX = 0f,
                endX = size.width,
            ),
            topLeft = Offset(barLeft, 0f),
            size = Size(barWidth, size.height),
            cornerRadius = CornerRadius(size.height / 2f),
        )
    }
}

@Composable
fun SolarArcGauge(
    sunriseIso: String,
    sunsetIso: String,
    currentTimeIso: String,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    val progress = computeDaylightProgress(sunriseIso, sunsetIso, currentTimeIso)
    val daylightText = computeDaylightDuration(sunriseIso, sunsetIso)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            val horizonY = size.height * 0.82f
            val arcLeft = size.width * 0.08f
            val arcRight = size.width * 0.92f
            val arcWidth = arcRight - arcLeft
            val arcRadius = arcWidth / 2f
            val arcCenter = Offset(size.width / 2f, horizonY)

            // Horizon line
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(0f, horizonY),
                end = Offset(size.width, horizonY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )

            // Background arc
            drawArc(
                color = Color.White.copy(alpha = 0.22f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(arcCenter.x - arcRadius, horizonY - arcRadius * 0.72f),
                size = Size(arcWidth, arcRadius * 1.44f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            // Progressed solar arc
            val clamped = progress.coerceIn(0f, 1f)
            if (clamped > 0f) {
                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFFB74D), SunGold)
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f * clamped,
                    useCenter = false,
                    topLeft = Offset(arcCenter.x - arcRadius, horizonY - arcRadius * 0.72f),
                    size = Size(arcWidth, arcRadius * 1.44f),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Sun marker on the arc
            val angleRad = PI * (1.0 - clamped)
            val sunX = arcCenter.x + (arcRadius * cos(angleRad)).toFloat()
            val sunY = horizonY - ((arcRadius * 0.72f) * sin(angleRad)).toFloat()
            drawCircle(
                color = SunGold.copy(alpha = 0.32f),
                radius = 10.dp.toPx(),
                center = Offset(sunX, sunY),
            )
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = Offset(sunX, sunY),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Daylight: $daylightText",
            style = MaterialTheme.typography.labelMedium,
            color = palette.onSkySecondary,
        )
    }
}

@Composable
fun WindCompassDial(
    degrees: Int,
    speedText: String,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(76.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 4.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
            val rad = (degrees - 90) * PI / 180.0
            val tip = Offset(
                x = center.x + (radius * 0.78f * cos(rad)).toFloat(),
                y = center.y + (radius * 0.78f * sin(rad)).toFloat(),
            )
            val tail = Offset(
                x = center.x - (radius * 0.52f * cos(rad)).toFloat(),
                y = center.y - (radius * 0.52f * sin(rad)).toFloat(),
            )
            drawLine(
                color = palette.accentGlow,
                start = tail,
                end = tip,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White,
                radius = 3.5.dp.toPx(),
                center = tip,
            )
        }
        Text(
            text = WeatherFormatters.windCompassDirection(degrees),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.onSkyPrimary,
        )
    }
}

private fun parseIsoMinutes(iso: String): Int? {
    if (iso.isBlank()) return null
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        val date = parser.parse(iso) ?: return null
        (date.time / 60_000L).toInt()
    }.getOrNull()
}

private fun computeDaylightProgress(sunriseIso: String, sunsetIso: String, currentIso: String): Float {
    val rise = parseIsoMinutes(sunriseIso) ?: return 0.5f
    val set = parseIsoMinutes(sunsetIso) ?: return 0.5f
    val now = parseIsoMinutes(currentIso) ?: return 0.5f
    if (set <= rise) return 0.5f
    return ((now - rise).toFloat() / (set - rise).toFloat()).coerceIn(0f, 1f)
}

private fun computeDaylightDuration(sunriseIso: String, sunsetIso: String): String {
    val rise = parseIsoMinutes(sunriseIso) ?: return "--"
    val set = parseIsoMinutes(sunsetIso) ?: return "--"
    val diff = (set - rise).coerceAtLeast(0)
    val hrs = diff / 60
    val mins = (diff % 60).toFloat().roundToInt()
    return "${hrs}h ${mins}m"
}
