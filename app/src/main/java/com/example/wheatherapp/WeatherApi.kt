package com.example.wheatherapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object WeatherApi {

    suspend fun fetchWeather(city: City,
                             tempUnit: TempUnit,
                             windUnit: WindUnit): WeatherData? = withContext(Dispatchers.IO) {
        val urlString =
            "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=${city.lat}&longitude=${city.lon}" +
                    "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code" +
                    "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
                    "&temperature_unit=${tempUnit.key}" +
                    "&wind_speed_unit=${windUnit.key}" +
                    "&timezone=auto"

        var connection: HttpURLConnection? = null
        try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val responseText = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(responseText)
                val current = json.getJSONObject("current")

                val dailyList = mutableListOf<DailyForecast>()
                val dailyJson = json.optJSONObject("daily")
                if (dailyJson != null) {
                    val dates = dailyJson.getJSONArray("time")
                    val maxTemps = dailyJson.getJSONArray("temperature_2m_max")
                    val minTemps = dailyJson.getJSONArray("temperature_2m_min")
                    val codes = dailyJson.getJSONArray("weather_code")

                    for (i in 0 until dates.length()) {
                        dailyList.add(
                            DailyForecast(
                                date = dates.getString(i),
                                minTemp = minTemps.getDouble(i),
                                maxTemp = maxTemps.getDouble(i),
                                weatherCode = codes.getInt(i)
                            )
                        )
                    }
                }

                WeatherData(
                    temperature = current.getDouble("temperature_2m"),
                    windSpeed = current.getDouble("wind_speed_10m"),
                    humidity = current.getInt("relative_humidity_2m"),
                    weatherCode = current.getInt("weather_code"),
                    daily = dailyList
                )
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun weatherCodeToKey(code: Int): String = when (code) {
        0 -> "w_clear"
        1, 2, 3 -> "w_cloudy"
        45, 48 -> "w_fog"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "w_rain"
        71, 73, 75, 77, 85, 86 -> "w_snow"
        95, 96, 99 -> "w_storm"
        else -> "w_unknown"
    }
}