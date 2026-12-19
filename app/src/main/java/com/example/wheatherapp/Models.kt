package com.example.wheatherapp

enum class AppTheme(val key: String, val labelRes: Int) {
    SYSTEM("system", R.string.theme_system),
    LIGHT("light", R.string.theme_light),
    DARK("dark", R.string.theme_dark);

    companion object {
        fun fromKey(key: String?): AppTheme =
            entries.find { it.key == key } ?: SYSTEM
    }
}

data class City(
    val id: String,
    val nameRes: Int,
    val lat: Double,
    val lon: Double
)

object Cities {
    val list = listOf(
        City("tashkent", R.string.city_tashkent, 41.2995, 69.2401),
        City("samarkand", R.string.city_samarkand, 39.6542, 66.9597),
        City("moscow", R.string.city_moscow, 55.7558, 37.6173),
        City("almaty", R.string.city_almaty, 43.2220, 76.8512),
        City("london", R.string.city_london, 51.5072, -0.1276)
    )

    val default: City = list.first()

    fun byId(id: String?): City =
        list.find { it.id == id } ?: default
}

data class DailyForecast(
    val date: String,
    val minTemp: Double,
    val maxTemp: Double,
    val weatherCode: Int
)

data class WeatherData(
    val temperature: Double,
    val windSpeed: Double,
    val humidity: Int,
    val weatherCode: Int,
    val daily: List<DailyForecast> = emptyList()
)

sealed class WeatherUiState {
    data object Loading : WeatherUiState()
    data class Success(val data: WeatherData) : WeatherUiState()
    data object Error : WeatherUiState()
}

enum class TempUnit(val key: String, val symbol: String) {
    CELSIUS("celsius", "°C"),
    FAHRENHEIT("fahrenheit", "°F");

    companion object {
        fun fromKey(key: String?): TempUnit =
            entries.find { it.key == key } ?: CELSIUS
    }
}

enum class WindUnit(val key: String, val labelRes: Int) {
    MS("ms", R.string.ms),
    KMH("kmh", R.string.kmh),
    MPH("mph", R.string.mph);

    companion object {
        fun fromKey(key: String?): WindUnit =
            entries.find { it.key == key } ?: MS
    }
}

data class AppSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val lang: String = "system",
    val city: City = Cities.default,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val windUnit: WindUnit = WindUnit.MS
)