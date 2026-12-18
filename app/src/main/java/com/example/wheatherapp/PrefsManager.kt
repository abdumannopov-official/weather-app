package com.example.wheatherapp

import android.content.Context
import androidx.core.content.edit

class PrefsManager(context: Context) {

    // use instead DataStore
    private val prefs = context.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE)

    var theme: AppTheme
        get() = AppTheme.fromKey(prefs.getString(KEY_THEME, AppTheme.SYSTEM.key))
        set(value) = prefs.edit { putString(KEY_THEME, value.key) }

    var language: String
        get() = prefs.getString(KEY_LANG, "system") ?: "system"
        set(value) = prefs.edit { putString(KEY_LANG, value) }

    var cityId: String
        get() = prefs.getString(KEY_CITY, Cities.default.id) ?: Cities.default.id
        set(value) = prefs.edit { putString(KEY_CITY, value) }

    var tempUnit: TempUnit
        get() = TempUnit.fromKey(prefs.getString(KEY_TEMP_UNIT, TempUnit.CELSIUS.key))
        set(value) = prefs.edit { putString(KEY_TEMP_UNIT, value.key) }

    var windUnit: WindUnit
        get() = WindUnit.fromKey(prefs.getString(KEY_WIND_UNIT, WindUnit.MS.key))
        set(value) = prefs.edit { putString(KEY_WIND_UNIT, value.key) }

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_LANG = "language"
        private const val KEY_CITY = "city_id"
        private const val KEY_TEMP_UNIT = "temp_unit"
        private const val KEY_WIND_UNIT = "wind_unit"
    }
}