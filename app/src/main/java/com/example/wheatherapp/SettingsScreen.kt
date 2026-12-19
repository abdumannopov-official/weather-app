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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    availableLangs: List<String>,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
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
            SettingsSection(
                title = stringResource(R.string.theme),
                items = AppTheme.entries,
                selectedItem = settings.theme,
                itemLabel = { stringResource(it.labelRes) },
                onSelect = { onSettingsChange(settings.copy(theme = it)) }
            )

            SettingsSection(
                title = stringResource(R.string.language),
                items = listOf("system") + availableLangs,
                selectedItem = settings.lang,
                itemLabel = { code ->
                    if (code == "system") stringResource(R.string.lang_system) else code.uppercase()
                },
                onSelect = { onSettingsChange(settings.copy(lang = it)) }
            )

            SettingsSection(
                title = stringResource(R.string.temp_unit),
                items = TempUnit.entries,
                selectedItem = settings.tempUnit,
                itemLabel = { it.symbol },
                onSelect = { onSettingsChange(settings.copy(tempUnit = it)) }
            )

            SettingsSection(
                title = stringResource(R.string.wind_unit),
                items = WindUnit.entries,
                selectedItem = settings.windUnit,
                itemLabel = { stringResource(it.labelRes) },
                onSelect = { onSettingsChange(settings.copy(windUnit = it)) }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.city), style = MaterialTheme.typography.titleMedium)
                Cities.list.forEach { city ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.city.id == city.id,
                            onClick = { onSettingsChange(settings.copy(city = city)) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { onSettingsChange(settings.copy(city = city)) }) {
                            Text(
                                text = stringResource(city.nameRes),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> SettingsSection(
    title: String,
    items: List<T>,
    selectedItem: T,
    itemLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                FilterChip(
                    selected = item == selectedItem,
                    onClick = { onSelect(item) },
                    label = { Text(itemLabel(item)) }
                )
            }
        }
    }
    HorizontalDivider()
}