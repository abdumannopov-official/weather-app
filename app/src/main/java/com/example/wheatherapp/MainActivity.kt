package com.example.wheatherapp

import android.content.res.Configuration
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.launch
import java.util.Locale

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

            val settings = AppSettings(
                theme = currentTheme,
                lang = currentLang,
                city = selectedCity,
                tempUnit = tempUnit,
                windUnit = windUnit
            )

//            // Для SettingsScreen пока оставляем tr
//            val tr: (String) -> String = remember(currentLang) {
//                langManager.loadLanguage(currentLang)
//                val fn: (String) -> String = { key -> langManager.tr(key) }
//                fn
//            }

            // Переключаем язык для stringResource(...)
            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current

            val localizedContext = remember(currentLang, baseConfig) {
                if (currentLang == "system") {
                    baseContext
                } else {
                    val tag = currentLang.replace("_", "-")
                    val config = Configuration(baseConfig)
                    config.setLocale(Locale.forLanguageTag(tag))
                    baseContext.createConfigurationContext(config)
                }
            }
            val darkTheme = when (currentTheme) {
                AppTheme.SYSTEM -> isSystemInDarkTheme()
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }

            var weatherState by remember { mutableStateOf<WeatherUiState>(WeatherUiState.Loading) }
            val scope = rememberCoroutineScope()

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

            CompositionLocalProvider(LocalContext provides localizedContext) {
                MaterialTheme(
                    colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (showSettings) {
                            SettingsScreen(
//                                tr = tr,
                                availableLangs = langManager.getAvailableLanguages(),
                                settings = settings,
                                onSettingsChange = { new ->
                                    scope.launch {
                                        if (new.theme != settings.theme) prefs.setTheme(new.theme)
                                        if (new.lang != settings.lang) prefs.setLanguage(new.lang)
                                        if (new.city.id != settings.city.id) prefs.setCityId(new.city.id)
                                        if (new.tempUnit != settings.tempUnit) prefs.setTempUnit(new.tempUnit)
                                        if (new.windUnit != settings.windUnit) prefs.setWindUnit(new.windUnit)
                                    }
                                },
                                onBack = { showSettings = false }
                            )
                        } else {
                            WeatherScreen(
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
}