package com.example.wheatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = PrefsManager(applicationContext)
        val langManager = LangManager(applicationContext)

        setContent {
            val currentTheme by prefs.themeFlow.collectAsState(initial = AppTheme.SYSTEM)
            val currentLang by prefs.languageFlow.collectAsState(initial = "system")
            val cityId by prefs.cityIdFlow.collectAsState(initial = Cities.default.id)
            val tempUnit by prefs.tempUnitFlow.collectAsState(initial = TempUnit.CELSIUS)
            val windUnit by prefs.windUnitFlow.collectAsState(initial = WindUnit.MS)

            val selectedCity = remember(cityId) { Cities.byId(cityId) }
            var showSettings by remember { mutableStateOf(false) }

            val tr: (String) -> String = remember(currentLang) {
                langManager.loadLanguage(currentLang)
                val fn: (String) -> String = { key -> langManager.tr(key) }
                fn
            }

            val darkTheme = when (currentTheme) {
                AppTheme.SYSTEM -> isSystemInDarkTheme()
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }

            var weatherState by remember { mutableStateOf<WeatherUiState>(WeatherUiState.Loading) }
            val scope = rememberCoroutineScope()

//            var tempUnit by remember { mutableStateOf(prefs.tempUnit) }
//            var windUnit by remember { mutableStateOf(prefs.windUnit) }

            fun loadWeather() {
                weatherState = WeatherUiState.Loading
                scope.launch {
                    val result = WeatherApi.fetchWeather(selectedCity, tempUnit, windUnit)
                    weatherState = if (result != null) {
                        WeatherUiState.Success(result)
                    } else {
                        WeatherUiState.Error
                    }
                }
            }

            LaunchedEffect(selectedCity, tempUnit, windUnit) {
                loadWeather()
            }

            MaterialTheme(
                colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (showSettings) {
                        SettingsScreen(
                            tr = tr,
                            availableLangs = langManager.getAvailableLanguages(),
                            currentTheme = currentTheme,
                            currentLang = currentLang,
                            selectedCity = selectedCity,
                            tempUnit = tempUnit,
                            windUnit = windUnit,
                            onThemeChange = {
                                scope.launch { prefs.setTheme(it) }
                            },
                            onLangChange = {
                                scope.launch { prefs.setLanguage(it) }
                            },
                            onCityChange = {
                                scope.launch { prefs.setCityId(it.id) }
                            },
                            onTempUnitChange = {
                                scope.launch { prefs.setTempUnit(it) }
                            },
                            onWindUnitChange = {
                                scope.launch { prefs.setWindUnit(it) }
                            },
                            onBack = { showSettings = false }
                        )
                    } else {
                        WeatherScreen(
                            tr = tr,
                            city = selectedCity,
                            tempUnit = tempUnit,
                            windUnit = windUnit,
                            state = weatherState,
                            onRefresh = { loadWeather() },
                            onOpenSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }
}