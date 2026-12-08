package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.LocationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WeatherHomeScreen
import com.example.ui.theme.SkylineTheme
import com.example.ui.viewmodel.WeatherViewModel

object SkylineRoutes {
    const val ROUTE_WEATHER_HOME = "weather_home"
    const val ROUTE_LOCATIONS = "locations"
    const val ROUTE_SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            SkylineTheme {
                val navController = rememberNavController()
                val viewModel: WeatherViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshIfStale()
                }

                NavHost(
                    navController = navController,
                    startDestination = SkylineRoutes.ROUTE_WEATHER_HOME,
                ) {
                    composable(SkylineRoutes.ROUTE_WEATHER_HOME) {
                        WeatherHomeScreen(
                            uiState = uiState,
                            onOpenLocations = {
                                navController.navigate(SkylineRoutes.ROUTE_LOCATIONS)
                            },
                            onOpenSettings = {
                                navController.navigate(SkylineRoutes.ROUTE_SETTINGS)
                            },
                            onRefresh = viewModel::refreshActiveWeather,
                            onRequestGpsLocation = viewModel::detectCurrentLocation,
                            onQuickPickCity = { city ->
                                viewModel.selectCityFromSearch(city)
                            },
                            onDismissError = viewModel::dismissError,
                        )
                    }

                    composable(SkylineRoutes.ROUTE_LOCATIONS) {
                        LocationsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSearchQueryChange = viewModel::onSearchQueryChanged,
                            onSelectSearchResult = { city ->
                                viewModel.selectCityFromSearch(city) {
                                    navController.popBackStack()
                                }
                            },
                            onSelectSavedLocation = { loc ->
                                viewModel.selectSavedLocation(loc) {
                                    navController.popBackStack()
                                }
                            },
                            onDeleteSavedLocation = viewModel::deleteSavedLocation,
                            onUseCurrentLocation = viewModel::detectCurrentLocation,
                            onRetrySearch = viewModel::retrySearch,
                        )
                    }

                    composable(SkylineRoutes.ROUTE_SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSelectTempUnit = viewModel::setTemperatureUnit,
                            onSelectWindUnit = viewModel::setWindUnit,
                            onSelectPressureUnit = viewModel::setPressureUnit,
                        )
                    }
                }
            }
        }
    }
}
