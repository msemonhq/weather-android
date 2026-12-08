package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.WeatherRepository
import com.example.domain.model.CitySearchResult
import com.example.domain.model.SavedLocation
import com.example.domain.model.WeatherCategory
import com.example.domain.model.WeatherFormatters
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.GlassWeatherCard
import com.example.ui.components.WeatherArtIcon
import com.example.ui.theme.skyPaletteFor
import com.example.ui.viewmodel.WeatherUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationsScreen(
    uiState: WeatherUiState,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSearchResult: (CitySearchResult) -> Unit,
    onSelectSavedLocation: (SavedLocation) -> Unit,
    onDeleteSavedLocation: (String) -> Unit,
    onUseCurrentLocation: () -> Unit,
    onRetrySearch: () -> Unit = {},
) {
    val palette = skyPaletteFor(
        category = uiState.activeSnapshot?.condition?.category ?: WeatherCategory.CLEAR,
        isDay = uiState.activeSnapshot?.isDay ?: true,
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUseCurrentLocation()
            onBack()
        }
    }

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
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("locations_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = palette.onSkyPrimary,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.title_locations),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.onSkyPrimary,
                        )
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_hint),
                                color = palette.onSkySecondary,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = palette.onSkyPrimary,
                            )
                        },
                        trailingIcon = {
                            if (uiState.isSearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = palette.onSkyPrimary,
                                    strokeWidth = 2.dp,
                                )
                            } else if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = palette.onSkyPrimary,
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = palette.onSkyPrimary,
                            unfocusedTextColor = palette.onSkyPrimary,
                            focusedContainerColor = palette.cardContainer,
                            unfocusedContainerColor = palette.cardContainer,
                            focusedBorderColor = Color.White.copy(alpha = 0.65f),
                            unfocusedBorderColor = palette.cardBorder,
                            cursorColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("city_search_input"),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (uiState.searchQuery.trim().length >= 2) {
                            if (uiState.searchError != null && !uiState.isSearching) {
                                item {
                                    GlassWeatherCard(palette = palette) {
                                        Text(
                                            text = uiState.searchError,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.onSkyPrimary,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = onRetrySearch,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = Color(0xFF0E4DA4),
                                            ),
                                            modifier = Modifier.testTag("search_retry_button"),
                                        ) {
                                            Text("Retry search")
                                        }
                                    }
                                }
                            } else if (uiState.searchResults.isEmpty() && !uiState.isSearching) {
                                item {
                                    GlassWeatherCard(palette = palette) {
                                        Text(
                                            text = "No cities matched \"${uiState.searchQuery}\". Try another spelling.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.onSkySecondary,
                                        )
                                    }
                                }
                            } else {
                                items(uiState.searchResults, key = { it.id }) { result ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = palette.cardContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { onSelectSearchResult(result) }
                                            .testTag("search_result_${result.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddLocationAlt,
                                                contentDescription = null,
                                                tint = palette.accentGlow,
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = result.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = palette.onSkyPrimary,
                                                )
                                                val sub = listOf(result.region, result.country)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(", ")
                                                if (sub.isNotBlank()) {
                                                    Text(
                                                        text = sub,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = palette.onSkySecondary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Use current GPS location action card
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.chipContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                        .testTag("detect_gps_card"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MyLocation,
                                            contentDescription = stringResource(R.string.cd_my_location),
                                            tint = palette.accentGlow,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = stringResource(R.string.use_current_location),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.onSkyPrimary,
                                            )
                                            Text(
                                                text = "Update weather using device GPS",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.onSkySecondary,
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                GlassWeatherCard(palette = palette) {
                                    Text(
                                        text = "Bangladesh Cities",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.onSkyPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        WeatherRepository.BANGLADESH_CITIES.forEach { city ->
                                            FilterChip(
                                                selected = uiState.activeSnapshot?.location?.id == city.id,
                                                onClick = { onSelectSearchResult(city) },
                                                label = {
                                                    Text(
                                                        text = city.name,
                                                        color = if (uiState.activeSnapshot?.location?.id == city.id) {
                                                            Color(0xFF0E4DA4)
                                                        } else {
                                                            palette.onSkyPrimary
                                                        },
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = palette.chipContainer,
                                                    selectedContainerColor = Color.White,
                                                    selectedLabelColor = Color(0xFF0E4DA4),
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = uiState.activeSnapshot?.location?.id == city.id,
                                                    borderColor = palette.cardBorder,
                                                ),
                                                modifier = Modifier.testTag("bd_city_${city.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Saved Places",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onSkyPrimary,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }

                            if (uiState.savedLocations.isEmpty()) {
                                item {
                                    GlassWeatherCard(palette = palette) {
                                        Text(
                                            text = "No saved cities yet. Search above to pin cities for quick switching.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.onSkySecondary,
                                        )
                                    }
                                }
                            } else {
                                items(uiState.savedLocations, key = { it.id }) { loc ->
                                    val isSelected = uiState.activeSnapshot?.location?.id == loc.id
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isSelected) palette.chipContainer else palette.cardContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onSelectSavedLocation(loc) }
                                            .testTag("saved_city_${loc.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = if (loc.isCurrentLocation) Icons.Filled.MyLocation else Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = palette.onSkyPrimary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = loc.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = palette.onSkyPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                val sub = listOf(loc.region, loc.country)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(", ")
                                                if (sub.isNotBlank()) {
                                                    Text(
                                                        text = sub,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = palette.onSkySecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                            loc.previewTempC?.let { temp ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    loc.previewConditionCode?.let { code ->
                                                        WeatherArtIcon(
                                                            weatherCode = code,
                                                            isDay = loc.previewIsDay,
                                                            modifier = Modifier.size(28.dp),
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                    }
                                                    Text(
                                                        text = WeatherFormatters.formatTemp(
                                                            temp,
                                                            uiState.units.temperature,
                                                        ),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = palette.onSkyPrimary,
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onDeleteSavedLocation(loc.id) },
                                                modifier = Modifier.testTag("delete_city_${loc.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = stringResource(R.string.cd_delete_city),
                                                    tint = palette.onSkySecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
