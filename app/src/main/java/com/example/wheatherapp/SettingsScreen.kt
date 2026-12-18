package com.example.wheatherapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    tr: (String) -> String,
    availableLangs: List<String>,
    currentTheme: AppTheme,
    currentLang: String,
    selectedCity: City,
    tempUnit: TempUnit,
    windUnit: WindUnit,
    onThemeChange: (AppTheme) -> Unit,
    onLangChange: (String) -> Unit,
    onCityChange: (City) -> Unit,
    onTempUnitChange: (TempUnit) -> Unit,
    onWindUnitChange: (WindUnit) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("settings")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("back")
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("theme"), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currentTheme == AppTheme.SYSTEM,
                        onClick = { onThemeChange(AppTheme.SYSTEM) },
                        label = { Text(tr("theme_system")) }
                    )
                    FilterChip(
                        selected = currentTheme == AppTheme.LIGHT,
                        onClick = { onThemeChange(AppTheme.LIGHT) },
                        label = { Text(tr("theme_light")) }
                    )
                    FilterChip(
                        selected = currentTheme == AppTheme.DARK,
                        onClick = { onThemeChange(AppTheme.DARK) },
                        label = { Text(tr("theme_dark")) }
                    )
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("language"), style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = currentLang == "system",
                        onClick = { onLangChange("system") },
                        label = { Text(tr("lang_system")) }
                    )
                    availableLangs.forEach { code ->
                        FilterChip(
                            selected = currentLang == code,
                            onClick = { onLangChange(code) },
                            label = { Text(code.uppercase()) }
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("temp_unit"), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TempUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = tempUnit == unit,
                            onClick = { onTempUnitChange(unit) },
                            label = { Text(unit.symbol) }
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("wind_unit"), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = windUnit == unit,
                            onClick = { onWindUnitChange(unit) },
                            label = { Text(tr(unit.labelKey)) }
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("city"), style = MaterialTheme.typography.titleMedium)
                Cities.list.forEach { city ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedCity.id == city.id,
                            onClick = { onCityChange(city) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { onCityChange(city) }) {
                            Text(
                                text = tr(city.nameKey),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}