package com.example.wheatherapp

import android.content.Context
import org.json.JSONObject
import java.util.Locale

class LangManager(private val context: Context) {

    private val fallbackStrings: Map<String, String> by lazy { loadJson("en") }

    private var currentStrings: Map<String, String> = fallbackStrings

    fun getAvailableLanguages(): List<String> {
        return try {
            context.assets.list("lang")
                ?.filter { it.endsWith(".json") }
                ?.map { it.removeSuffix(".json") }
                ?.sorted()
                ?: listOf("en")
        } catch (e: Exception) {
            listOf("en")
        }
    }
    fun loadLanguage(langCode: String) {
        val targetCode = if (langCode == "system") {
            val deviceLang = Locale.getDefault().language
            if (getAvailableLanguages().contains(deviceLang)) deviceLang else "en"
        } else {
            langCode
        }
        currentStrings = if (targetCode == "en") fallbackStrings else loadJson(targetCode)
    }

    fun tr(key: String): String {
        return currentStrings[key] ?: fallbackStrings[key] ?: key
    }

    private fun loadJson(code: String): Map<String, String> {
        return try {
            val jsonText = context.assets.open("lang/$code.json")
                .bufferedReader()
                .use { it.readText() }
            val jsonObject = JSONObject(jsonText)
            val map = mutableMapOf<String, String>()
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = jsonObject.getString(k)
            }
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }
}