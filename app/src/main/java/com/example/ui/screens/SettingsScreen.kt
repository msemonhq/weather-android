package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PressureUnit
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.WeatherCategory
import com.example.domain.model.WindUnit
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.GlassWeatherCard
import com.example.ui.theme.skyPaletteFor
import com.example.ui.viewmodel.WeatherUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: WeatherUiState,
    onBack: () -> Unit,
    onSelectTempUnit: (TemperatureUnit) -> Unit,
    onSelectWindUnit: (WindUnit) -> Unit,
    onSelectPressureUnit: (PressureUnit) -> Unit,
) {
    val palette = skyPaletteFor(
        category = uiState.activeSnapshot?.condition?.category ?: WeatherCategory.CLEAR,
        isDay = uiState.activeSnapshot?.isDay ?: true,
    )

    AtmosphericBackground(
        palette = palette,
        category = uiState.activeSnapshot?.condition?.category ?: WeatherCategory.CLEAR,
        isDay = uiState.activeSnapshot?.isDay ?: true,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("settings_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = palette.onSkyPrimary,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.title_settings),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.onSkyPrimary,
                        )
                    }

                    GlassWeatherCard(palette = palette) {
                        Text(
                            text = "Temperature Unit",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            TemperatureUnit.entries.forEachIndexed { index, unit ->
                                SegmentedButton(
                                    selected = uiState.units.temperature == unit,
                                    onClick = { onSelectTempUnit(unit) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = TemperatureUnit.entries.size,
                                    ),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = Color.White,
                                        activeContentColor = Color(0xFF0E4DA4),
                                        inactiveContainerColor = Color.White.copy(alpha = 0.1f),
                                        inactiveContentColor = palette.onSkyPrimary,
                                    ),
                                    modifier = Modifier.testTag("temp_unit_${unit.name.lowercase()}"),
                                ) {
                                    Text(unit.symbol)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Wind Speed Unit",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            WindUnit.entries.forEachIndexed { index, unit ->
                                SegmentedButton(
                                    selected = uiState.units.wind == unit,
                                    onClick = { onSelectWindUnit(unit) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = WindUnit.entries.size,
                                    ),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = Color.White,
                                        activeContentColor = Color(0xFF0E4DA4),
                                        inactiveContainerColor = Color.White.copy(alpha = 0.1f),
                                        inactiveContentColor = palette.onSkyPrimary,
                                    ),
                                    modifier = Modifier.testTag("wind_unit_${unit.name.lowercase()}"),
                                ) {
                                    Text(unit.symbol)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Barometric Pressure",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            PressureUnit.entries.forEachIndexed { index, unit ->
                                SegmentedButton(
                                    selected = uiState.units.pressure == unit,
                                    onClick = { onSelectPressureUnit(unit) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = PressureUnit.entries.size,
                                    ),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = Color.White,
                                        activeContentColor = Color(0xFF0E4DA4),
                                        inactiveContainerColor = Color.White.copy(alpha = 0.1f),
                                        inactiveContentColor = palette.onSkyPrimary,
                                    ),
                                    modifier = Modifier.testTag("pressure_unit_${unit.name.lowercase()}"),
                                ) {
                                    Text(unit.symbol)
                                }
                            }
                        }
                    }

                    GlassWeatherCard(palette = palette) {
                        Text(
                            text = "Skyline Weather",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSkyPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Live hyperlocal weather, hourly curves, rain outlook, 14-day forecasts, solar daylight arcs, and air quality metrics powered by Open-Meteo with offline Room caching. Version 1.1.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSkySecondary,
                        )
                    }
                }
            }
        }
    }
}
