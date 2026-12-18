package com.example.wheatherapp

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "prefs")

class PrefsManager(private val context: Context) {
    val themeFlow: Flow<AppTheme> = context.dataStore.data
        .map { prefs -> AppTheme.fromKey(prefs[KEY_THEME]) }

    val languageFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[KEY_LANG] ?: "system" }

    val cityIdFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[KEY_CITY] ?: Cities.default.id }

    val tempUnitFlow: Flow<TempUnit> = context.dataStore.data
        .map { prefs -> TempUnit.fromKey(prefs[KEY_TEMP_UNIT]) }

    val windUnitFlow: Flow<WindUnit> = context.dataStore.data
        .map { prefs -> WindUnit.fromKey(prefs[KEY_WIND_UNIT]) }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { prefs -> prefs[KEY_THEME] = theme.key }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { prefs -> prefs[KEY_LANG] = lang }
    }

    suspend fun setCityId(cityId: String) {
        context.dataStore.edit { prefs -> prefs[KEY_CITY] = cityId }
    }

    suspend fun setTempUnit(unit: TempUnit) {
        context.dataStore.edit { prefs -> prefs[KEY_TEMP_UNIT] = unit.key }
    }

    suspend fun setWindUnit(unit: WindUnit) {
        context.dataStore.edit { prefs -> prefs[KEY_WIND_UNIT] = unit.key }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme")
        private val KEY_LANG = stringPreferencesKey("language")
        private val KEY_CITY = stringPreferencesKey("city_id")
        private val KEY_TEMP_UNIT = stringPreferencesKey("temp_unit")
        private val KEY_WIND_UNIT = stringPreferencesKey("wind_unit")
    }
}