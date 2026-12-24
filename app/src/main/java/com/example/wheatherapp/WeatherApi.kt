package com.example.wheatherapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherResponse(
    val current: CurrentDto,
    val daily: DailyDto?
)

data class CurrentDto(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("weather_code") val weatherCode: Int
)

data class DailyDto(
    val time: List<String>,
    @SerializedName("temperature_2m_max") val maxTemps: List<Double>,
    @SerializedName("temperature_2m_min") val minTemps: List<Double>,
    @SerializedName("weather_code") val codes: List<Int>
)

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("temperature_unit") tempUnit: String,
        @Query("wind_speed_unit") windUnit: String,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

object WeatherApi {

    private val service: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    suspend fun fetchWeather(
        city: City,
        tempUnit: TempUnit,
        windUnit: WindUnit
    ): WeatherData? {
        return try {
            val response = service.getForecast(
                lat = city.lat,
                lon = city.lon,
                tempUnit = tempUnit.key,
                windUnit = windUnit.key
            )

            val dailyList = response.daily?.let { d ->
                d.time.indices.map { i ->
                    DailyForecast(
                        date = d.time[i],
                        minTemp = d.minTemps[i],
                        maxTemp = d.maxTemps[i],
                        weatherCode = d.codes[i]
                    )
                }
            } ?: emptyList()

            WeatherData(
                temperature = response.current.temperature,
                windSpeed = response.current.windSpeed,
                humidity = response.current.humidity,
                weatherCode = response.current.weatherCode,
                daily = dailyList
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun weatherCodeToRes(code: Int): Int = when (code) {
        0 -> R.string.w_clear
        1, 2, 3 -> R.string.w_cloudy
        45, 48 -> R.string.w_fog
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> R.string.w_rain
        71, 73, 75, 77, 85, 86 -> R.string.w_snow
        95, 96, 99 -> R.string.w_storm
        else -> R.string.w_unknown
    }
}