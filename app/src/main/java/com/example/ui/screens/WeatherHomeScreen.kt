package com.example.ui.screens

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.WeatherRepository
import com.example.domain.model.AirQualitySnapshot
import com.example.domain.model.CitySearchResult
import com.example.domain.model.DailyForecast
import com.example.domain.model.HourlyForecast
import com.example.domain.model.UserUnits
import com.example.domain.model.WeatherCategory
import com.example.domain.model.WeatherFormatters
import com.example.domain.model.WeatherSnapshot
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.DailyRangeBar
import com.example.ui.components.GlassWeatherCard
import com.example.ui.components.HourlyTemperatureChart
import com.example.ui.components.SolarArcGauge
import com.example.ui.components.WeatherArtIcon
import com.example.ui.components.WindCompassDial
import com.example.ui.theme.AqiGood
import com.example.ui.theme.AqiHazardous
import com.example.ui.theme.AqiModerate
import com.example.ui.theme.AqiSensitive
import com.example.ui.theme.AqiUnhealthy
import com.example.ui.theme.AqiVeryUnhealthy
import com.example.ui.theme.SkyPalette
import com.example.ui.theme.SunGold
import com.example.ui.theme.skyPaletteFor
import com.example.ui.viewmodel.WeatherUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherHomeScreen(
    uiState: WeatherUiState,
    onOpenLocations: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit,
    onRequestGpsLocation: () -> Unit,
    onQuickPickCity: (CitySearchResult) -> Unit,
    onDismissError: () -> Unit,
) {
    val snapshot = uiState.activeSnapshot
    val palette = skyPaletteFor(
        category = snapshot?.condition?.category ?: WeatherCategory.CLEAR,
        isDay = snapshot?.isDay ?: true,
    )

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        val msg = uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onDismissError()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRequestGpsLocation()
        }
    }

    AtmosphericBackground(
        palette = palette,
        category = snapshot?.condition?.category ?: WeatherCategory.CLEAR,
        isDay = snapshot?.isDay ?: true,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                WeatherTopBar(
                    locationTitle = snapshot?.location?.name ?: stringResource(R.string.app_name),
                    isGps = snapshot?.location?.isCurrentLocation == true,
                    isRefreshing = uiState.isRefreshing || uiState.isDetectingGps,
                    palette = palette,
                    onLocationClick = onOpenLocations,
                    onRefreshClick = onRefresh,
                    onSettingsClick = onOpenSettings,
                    onShareClick = if (snapshot != null) {
                        {
                            val shareText = WeatherFormatters.shareSummary(snapshot, uiState.units)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Weather in ${snapshot.location.name}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share weather"))
                        }
                    } else {
                        null
                    },
                )

                when {
                    uiState.isLoadingInitial -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }

                    snapshot == null -> {
                        WelcomeLocationSetup(
                            palette = palette,
                            isDetectingGps = uiState.isDetectingGps,
                            onUseCurrentLocation = {
                                permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            },
                            onOpenSearch = onOpenLocations,
                            onQuickPickCity = onQuickPickCity,
                        )
                    }

                    else -> {
                        PullToRefreshBox(
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = onRefresh,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                WeatherContentList(
                                    snapshot = snapshot,
                                    units = uiState.units,
                                    palette = palette,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 640.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherTopBar(
    locationTitle: String,
    isGps: Boolean,
    isRefreshing: Boolean,
    palette: SkyPalette,
    onLocationClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onShareClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            onClick = onLocationClick,
            shape = RoundedCornerShape(50),
            color = palette.chipContainer,
            modifier = Modifier
                .weight(1f, fill = false)
                .minimumInteractiveComponentSize()
                .testTag("location_selector_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isGps) Icons.Filled.MyLocation else Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = palette.onSkyPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = locationTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSkyPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.onSkySecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRefreshClick,
                enabled = !isRefreshing,
                modifier = Modifier.testTag("refresh_weather_button"),
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = palette.onSkyPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        tint = palette.onSkyPrimary,
                    )
                }
            }
            if (onShareClick != null) {
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.testTag("share_weather_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.cd_share_weather),
                        tint = palette.onSkyPrimary,
                    )
                }
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = palette.onSkyPrimary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeLocationSetup(
    palette: SkyPalette,
    isDetectingGps: Boolean,
    onUseCurrentLocation: () -> Unit,
    onOpenSearch: () -> Unit,
    onQuickPickCity: (CitySearchResult) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            GlassWeatherCard(palette = palette) {
                Image(
                    painter = painterResource(id = R.drawable.img_weather_hero),
                    contentDescription = stringResource(R.string.cd_weather_icon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.onSkyPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.onSkySecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onUseCurrentLocation,
                    enabled = !isDetectingGps,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0E4DA4),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("grant_location_button"),
                ) {
                    if (isDetectingGps) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF0E4DA4),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Detecting location...")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.use_current_location))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenSearch,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.onSkyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("welcome_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Search Any City")
                }
            }
        }

        item {
            GlassWeatherCard(palette = palette) {
                Text(
                    text = stringResource(R.string.popular_cities_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSkyPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WeatherRepository.QUICK_START_CITIES.forEach { city ->
                        FilterChip(
                            selected = false,
                            onClick = { onQuickPickCity(city) },
                            label = {
                                Text(
                                    text = "${city.name}, ${city.country}",
                                    color = palette.onSkyPrimary,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = palette.chipContainer,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = palette.cardBorder,
                            ),
                            modifier = Modifier.testTag("quick_city_${city.name.lowercase()}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherContentList(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    val weekMin = remember(snapshot.daily) { snapshot.daily.minOfOrNull { it.minTempC } ?: snapshot.todayLowC }
    val weekMax = remember(snapshot.daily) { snapshot.daily.maxOfOrNull { it.maxTempC } ?: snapshot.todayHighC }
    var expandedDayIso by remember(snapshot.location.id) { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (snapshot.isCached) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.chipContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = palette.onSkyPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.offline_cached_notice),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onSkyPrimary,
                        )
                    }
                }
            }
        }

        // Hero Current Conditions
        item {
            HeroWeatherSection(snapshot = snapshot, units = units, palette = palette)
        }

        // Smart Daily Advice Card
        item {
            GlassWeatherCard(palette = palette, cornerRadius = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.chipContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = palette.accentGlow,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.advice.headline,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = snapshot.advice.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSkySecondary,
                        )
                    }
                }
            }
        }

        // 24-Hour Forecast + Bezier Chart
        if (snapshot.hourly.isNotEmpty()) {
            item {
                HourlyForecastSection(
                    hourly = snapshot.hourly,
                    units = units,
                    palette = palette,
                )
            }
        }

        // Rain outlook, next 12 hours
        if (snapshot.hourly.isNotEmpty()) {
            item {
                RainOutlookCard(snapshot = snapshot, palette = palette)
            }
        }

        // 14-Day Forecast
        if (snapshot.daily.isNotEmpty()) {
            item {
                DailyForecastSection(
                    daily = snapshot.daily,
                    weekMinC = weekMin,
                    weekMaxC = weekMax,
                    expandedDayIso = expandedDayIso,
                    onToggleDay = { iso ->
                        expandedDayIso = if (expandedDayIso == iso) null else iso
                    },
                    units = units,
                    palette = palette,
                )
            }
        }

        // Air Quality Index Card
        snapshot.airQuality?.let { aqi ->
            item {
                AirQualityCard(aqi = aqi, palette = palette)
            }
        }

        // Metrics Grid (Responsive 2-column or 1-column on super-narrow screens)
        item {
            MetricsGridSection(
                snapshot = snapshot,
                units = units,
                palette = palette,
            )
        }

        item {
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroWeatherSection(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (snapshot.location.region.isNotBlank() || snapshot.location.country.isNotBlank()) {
            val sub = listOf(snapshot.location.region, snapshot.location.country)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            Text(
                text = sub,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSkySecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            WeatherArtIcon(
                weatherCode = snapshot.weatherCode,
                isDay = snapshot.isDay,
                modifier = Modifier.size(86.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = WeatherFormatters.formatTemp(snapshot.tempC, units.temperature),
                style = MaterialTheme.typography.displayLarge,
                color = palette.onSkyPrimary,
                modifier = Modifier.testTag("hero_temperature_text"),
            )
        }

        Text(
            text = snapshot.condition.title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.onSkyPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = snapshot.condition.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSkySecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeroStatPill(
                text = "H: ${WeatherFormatters.formatTemp(snapshot.todayHighC, units.temperature)}  L: ${WeatherFormatters.formatTemp(snapshot.todayLowC, units.temperature)}",
                palette = palette,
            )
            HeroStatPill(
                text = "Feels ${WeatherFormatters.formatTemp(snapshot.apparentTempC, units.temperature)}",
                palette = palette,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = WeatherFormatters.formatRelativeTime(snapshot.lastUpdatedMillis),
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSkySecondary.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun HeroStatPill(text: String, palette: SkyPalette) {
    Surface(
        shape = RoundedCornerShape(50),
        color = palette.chipContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = palette.onSkyPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun HourlyForecastSection(
    hourly: List<HourlyForecast>,
    units: UserUnits,
    palette: SkyPalette,
) {
    GlassWeatherCard(palette = palette) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.hourly_forecast),
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSkyPrimary,
            )
            Text(
                text = "Next 24h",
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSkySecondary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HourlyTemperatureChart(
            hourly = hourly,
            tempUnit = units.temperature,
            palette = palette,
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(hourly, key = { it.isoTime }) { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (item.isNow) palette.chipContainer else Color.White.copy(alpha = 0.08f),
                ) {
                    Column(
                        modifier = Modifier
                            .width(66.dp)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = item.hourLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.isNow) palette.onSkyPrimary else palette.onSkySecondary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        WeatherArtIcon(
                            weatherCode = item.weatherCode,
                            isDay = item.isDay,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (item.precipitationProbability >= 15) {
                            Text(
                                text = "${item.precipitationProbability}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7CC6FE),
                            )
                        } else {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = WeatherFormatters.formatTemp(item.tempC, units.temperature),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastSection(
    daily: List<DailyForecast>,
    weekMinC: Double,
    weekMaxC: Double,
    expandedDayIso: String?,
    onToggleDay: (String) -> Unit,
    units: UserUnits,
    palette: SkyPalette,
) {
    GlassWeatherCard(palette = palette) {
        Text(
            text = stringResource(R.string.daily_forecast),
            style = MaterialTheme.typography.titleMedium,
            color = palette.onSkyPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        daily.forEachIndexed { index, day ->
            val isExpanded = expandedDayIso == day.isoDate
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleDay(day.isoDate) }
                    .padding(vertical = 10.dp, horizontal = 4.dp)
                    .testTag("daily_row_${day.isoDate}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.width(58.dp)) {
                        Text(
                            text = day.dayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Text(
                            text = day.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSkySecondary,
                        )
                    }

                    Row(
                        modifier = Modifier.width(62.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WeatherArtIcon(
                            weatherCode = day.weatherCode,
                            isDay = true,
                            modifier = Modifier.size(28.dp),
                        )
                        if (day.precipitationProbabilityMax >= 20) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${day.precipitationProbabilityMax}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7CC6FE),
                            )
                        }
                    }

                    Text(
                        text = WeatherFormatters.formatTemp(day.minTempC, units.temperature),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSkySecondary,
                        modifier = Modifier.width(34.dp),
                    )

                    DailyRangeBar(
                        dayMinC = day.minTempC,
                        dayMaxC = day.maxTempC,
                        weekMinC = weekMinC,
                        weekMaxC = weekMaxC,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                    )

                    Text(
                        text = WeatherFormatters.formatTemp(day.maxTempC, units.temperature),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSkyPrimary,
                        modifier = Modifier.width(34.dp),
                    )

                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = palette.onSkySecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                  Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DailyDetailMiniStat("Sunrise", day.sunriseLabel, palette)
                        DailyDetailMiniStat("Sunset", day.sunsetLabel, palette)
                        DailyDetailMiniStat("UV Max", day.uvIndexMax.toInt().toString(), palette)
                        DailyDetailMiniStat(
                            "Wind",
                            WeatherFormatters.formatWind(day.windSpeedMaxKmh, units.wind),
                            palette,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Precipitation: " +
                            String.format(java.util.Locale.US, "%.1f", day.precipitationSumMm) +
                            " mm · ${day.precipitationProbabilityMax}% chance",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSkySecondary,
                    )
                  }
                }
            }
            if (index < daily.lastIndex) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            }
        }
    }
}

@Composable
private fun DailyDetailMiniStat(label: String, value: String, palette: SkyPalette) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSkySecondary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = palette.onSkyPrimary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AirQualityCard(
    aqi: AirQualitySnapshot,
    palette: SkyPalette,
) {
    val badgeColor = when {
        aqi.usAqi <= 50 -> AqiGood
        aqi.usAqi <= 100 -> AqiModerate
        aqi.usAqi <= 150 -> AqiSensitive
        aqi.usAqi <= 200 -> AqiUnhealthy
        aqi.usAqi <= 300 -> AqiVeryUnhealthy
        else -> AqiHazardous
    }
    GlassWeatherCard(palette = palette) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.air_quality),
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSkyPrimary,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.22f),
            ) {
                Text(
                    text = "US AQI ${aqi.usAqi} • ${aqi.categoryLabel}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = aqi.advice,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSkySecondary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(AqiGood, AqiModerate, AqiSensitive, AqiUnhealthy, AqiVeryUnhealthy)
                        )
                    ),
            )
            val fraction = (aqi.usAqi / 500f).coerceIn(0.01f, 0.99f)
            Box(
                modifier = Modifier
                    .padding(start = (maxWidth * fraction - 7.dp).coerceAtLeast(0.dp))
                    .size(14.dp)
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            aqi.pm25?.let { PollutantChip("PM2.5", "${String.format(java.util.Locale.US, "%.1f", it)} µg/m³", palette) }
            aqi.pm10?.let { PollutantChip("PM10", "${String.format(java.util.Locale.US, "%.1f", it)} µg/m³", palette) }
            aqi.ozone?.let { PollutantChip("O₃", "${String.format(java.util.Locale.US, "%.0f", it)} µg/m³", palette) }
            aqi.nitrogenDioxide?.let { PollutantChip("NO₂", "${String.format(java.util.Locale.US, "%.1f", it)} µg/m³", palette) }
        }
    }
}

@Composable
private fun PollutantChip(name: String, value: String, palette: SkyPalette) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.1f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSkySecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSkyPrimary,
            )
        }
    }
}

@Composable
private fun MetricsGridSection(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
) {
    val today = snapshot.daily.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Sun & Daylight wide card
        if (today != null) {
            GlassWeatherCard(palette = palette) {
                MetricCardHeader(
                    icon = Icons.Filled.WbSunny,
                    title = stringResource(R.string.sun_daylight),
                    palette = palette,
                )
                Spacer(modifier = Modifier.height(6.dp))
                SolarArcGauge(
                    sunriseIso = today.sunriseIso,
                    sunsetIso = today.sunsetIso,
                    currentTimeIso = snapshot.currentTimeIso,
                    palette = palette,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Sunrise", style = MaterialTheme.typography.labelSmall, color = palette.onSkySecondary)
                        Text(today.sunriseLabel, style = MaterialTheme.typography.titleMedium, color = palette.onSkyPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Sunset", style = MaterialTheme.typography.labelSmall, color = palette.onSkySecondary)
                        Text(today.sunsetLabel, style = MaterialTheme.typography.titleMedium, color = palette.onSkyPrimary)
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoCols = maxWidth >= 320.dp
            if (useTwoCols) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WindCard(
                            snapshot = snapshot,
                            units = units,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        HumidityCard(
                            snapshot = snapshot,
                            units = units,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        UvCard(
                            uvIndex = snapshot.currentUvIndex,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                        PressureCard(
                            snapshot = snapshot,
                            units = units,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WindCard(snapshot, units, palette, Modifier.fillMaxWidth())
                    HumidityCard(snapshot, units, palette, Modifier.fillMaxWidth())
                    UvCard(snapshot.currentUvIndex, palette, Modifier.fillMaxWidth())
                    PressureCard(snapshot, units, palette, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun MetricCardHeader(
    icon: ImageVector,
    title: String,
    palette: SkyPalette,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.onSkySecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = palette.onSkySecondary,
        )
    }
}

@Composable
private fun WindCard(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    GlassWeatherCard(palette = palette, modifier = modifier) {
        MetricCardHeader(Icons.Filled.Air, stringResource(R.string.wind_title), palette)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = WeatherFormatters.formatWind(snapshot.windSpeedKmh, units.wind),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.onSkyPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gusts ${WeatherFormatters.formatWind(snapshot.windGustsKmh, units.wind)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSkySecondary,
                )
            }
            WindCompassDial(
                degrees = snapshot.windDirectionDeg,
                speedText = "",
                palette = palette,
            )
        }
    }
}

@Composable
private fun HumidityCard(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    GlassWeatherCard(palette = palette, modifier = modifier) {
        MetricCardHeader(Icons.Filled.WaterDrop, stringResource(R.string.humidity_title), palette)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${snapshot.humidityPercent}%",
            style = MaterialTheme.typography.displayMedium,
            color = palette.onSkyPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = WeatherFormatters.humidityComfortLabel(snapshot.dewPointC),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSkyPrimary,
        )
        Text(
            text = "Dew point ${WeatherFormatters.formatTemp(snapshot.dewPointC, units.temperature)}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSkySecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = null,
                tint = palette.onSkySecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Visibility ${WeatherFormatters.formatVisibility(snapshot.visibilityMeters)}" +
                    " · ${WeatherFormatters.visibilityLabel(snapshot.visibilityMeters)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSkySecondary,
            )
        }
    }
}

@Composable
private fun UvCard(
    uvIndex: Double,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    val category = WeatherFormatters.uvCategory(uvIndex)
    val advice = WeatherFormatters.uvAdvice(uvIndex)
    GlassWeatherCard(palette = palette, modifier = modifier) {
        MetricCardHeader(Icons.Filled.WbSunny, stringResource(R.string.uv_title), palette)
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = uvIndex.toInt().toString(),
                style = MaterialTheme.typography.displayMedium,
                color = palette.onSkyPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = category,
                style = MaterialTheme.typography.titleMedium,
                color = SunGold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (uvIndex / 11.0).toFloat().coerceIn(0.05f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = SunGold,
            trackColor = Color.White.copy(alpha = 0.18f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = advice,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSkySecondary,
        )
    }
}

@Composable
private fun PressureCard(
    snapshot: WeatherSnapshot,
    units: UserUnits,
    palette: SkyPalette,
    modifier: Modifier = Modifier,
) {
    GlassWeatherCard(palette = palette, modifier = modifier) {
        MetricCardHeader(Icons.Outlined.Compress, stringResource(R.string.pressure_title), palette)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = WeatherFormatters.formatPressure(snapshot.pressureHpa, units.pressure),
            style = MaterialTheme.typography.titleLarge,
            color = palette.onSkyPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Cloud,
                contentDescription = null,
                tint = palette.onSkySecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Cloud cover ${snapshot.cloudCoverPercent}%",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSkySecondary,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (snapshot.precipitationMm > 0.0) {
                "Precip: ${String.format(java.util.Locale.US, "%.1f", snapshot.precipitationMm)} mm"
            } else {
                "No active precipitation"
            },
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSkySecondary,
        )
    }
}

@Composable
private fun RainOutlookCard(
    snapshot: WeatherSnapshot,
    palette: SkyPalette,
) {
    val outlook = remember(snapshot.hourly) { WeatherFormatters.rainOutlook(snapshot.hourly) }
    val window = remember(snapshot.hourly) { snapshot.hourly.take(12) }
    GlassWeatherCard(palette = palette) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.rain_outlook),
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSkyPrimary,
            )
            Text(
                text = "Next 12h",
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSkySecondary,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = outlook.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSkySecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            window.forEach { hour ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    val barFraction = (hour.precipitationProbability / 100f).coerceIn(0.04f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((44 * barFraction).dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                if (hour.precipitationProbability >= 50) {
                                    Color(0xFF38BDF8)
                                } else {
                                    Color(0xFF7CC6FE).copy(alpha = 0.45f)
                                }
                            ),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hour.hourLabel.replace(" ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSkySecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
