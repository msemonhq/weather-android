package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.example.domain.model.WeatherCategory
import com.example.ui.theme.SkyPalette
import kotlin.math.PI
import kotlin.math.sin

private data class SkyParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float,
)

@Composable
fun AtmosphericBackground(
    palette: SkyPalette,
    category: WeatherCategory,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val topColor by animateColorAsState(palette.topColor, tween(700), label = "topColor")
    val midColor by animateColorAsState(palette.middleColor, tween(700), label = "midColor")
    val bottomColor by animateColorAsState(palette.bottomColor, tween(700), label = "bottomColor")
    val glowColor by animateColorAsState(palette.accentGlow, tween(700), label = "glowColor")

    val infiniteTransition = rememberInfiniteTransition(label = "skyAnimation")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skyPhase",
    )

    val particles = remember {
        List(38) { idx ->
            val seed1 = ((idx * 37 + 13) % 100) / 100f
            val seed2 = ((idx * 61 + 29) % 100) / 100f
            val seed3 = ((idx * 17 + 7) % 10) / 10f
            SkyParticle(
                xFraction = seed1,
                yFraction = seed2,
                radiusDp = 1.2f + seed3 * 1.8f,
                speedFactor = 0.7f + seed3 * 0.9f,
                phase = seed1 * 2f * PI.toFloat(),
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )

            // Soft celestial halo in upper right
            val haloCenter = Offset(size.width * 0.82f, size.height * 0.16f)
            val haloRadius = size.minDimension * 0.65f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (isDay) 0.34f else 0.22f),
                        glowColor.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = haloCenter,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = haloCenter,
            )

            // Soft drifting cloud bands for overcast / partly cloudy / fog
            if (category == WeatherCategory.PARTLY_CLOUDY ||
                category == WeatherCategory.OVERCAST ||
                category == WeatherCategory.FOG
            ) {
                val drift = sin(phase * 2f * PI.toFloat()) * size.width * 0.06f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (category == WeatherCategory.FOG) 0.18f else 0.11f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.25f + drift, size.height * 0.22f),
                        radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.25f + drift, size.height * 0.22f),
                )
            }

            // Starfield on clear or partly cloudy nights
            if (!isDay && (category == WeatherCategory.CLEAR || category == WeatherCategory.PARTLY_CLOUDY)) {
                particles.forEach { star ->
                    val twinkle = 0.25f + 0.55f * ((sin(phase * 2f * PI.toFloat() * 2f + star.phase) + 1f) / 2f)
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle),
                        radius = star.radiusDp * density * 0.75f,
                        center = Offset(star.xFraction * size.width, star.yFraction * size.height * 0.6f),
                    )
                }
            }

            // Rain streaks for rain / drizzle / thunderstorm
            if (category == WeatherCategory.RAIN ||
                category == WeatherCategory.DRIZZLE ||
                category == WeatherCategory.THUNDERSTORM
            ) {
                val dropLength = if (category == WeatherCategory.DRIZZLE) 14f * density else 24f * density
                val alpha = if (category == WeatherCategory.DRIZZLE) 0.18f else 0.28f
                particles.forEach { drop ->
                    val yProgress = (drop.yFraction + phase * 6f * drop.speedFactor) % 1f
                    val x = drop.xFraction * size.width
                    val y = yProgress * size.height
                    drawLine(
                        color = Color.White.copy(alpha = alpha),
                        start = Offset(x, y),
                        end = Offset(x - 4f * density, y + dropLength),
                        strokeWidth = 1.4f * density,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Snowflakes
            if (category == WeatherCategory.SNOW) {
                particles.forEach { flake ->
                    val yProgress = (flake.yFraction + phase * 2f * flake.speedFactor) % 1f
                    val sway = sin(phase * 2f * PI.toFloat() * 2f + flake.phase) * 14f * density
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = flake.radiusDp * density * 1.1f,
                        center = Offset(flake.xFraction * size.width + sway, yProgress * size.height),
                    )
                }
            }
        }
        content()
    }
}
