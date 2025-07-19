package com.example.autoclicker.Commons.Data.Data_rousource

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class DataStoreManager(private val context: Context) {

    private val themeKey = booleanPreferencesKey("dark_mode")
    private val modeKey = intPreferencesKey("mode_key")


    val isDarkTheme: Flow<Boolean> =
        context.dataStore.data.map { preferences -> preferences[themeKey] ?: false }


    private val TEMPLATE_KEY = stringPreferencesKey("current_template")

    private val isStarted = booleanPreferencesKey("KEY_STARTED")


    private val gson = Gson()

    suspend fun saveCurrentTemplate(template: Template) {
        context.dataStore.edit { preferences ->
            preferences[TEMPLATE_KEY] = gson.toJson(template)
        }
    }

    fun getCurrentTemplate(): Flow<Template?> {
        return context.dataStore.data.map { preferences ->
            preferences[TEMPLATE_KEY]?.let { json ->
                gson.fromJson(json, Template::class.java)
            }
        }
    }


    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[themeKey] = enabled
        }
    }

    suspend fun setMode(mode: Int) {
        context.dataStore.edit { preferences ->
            preferences[modeKey] = mode
        }
    }


    // Save the boolean value
    suspend fun setStarted(started: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[isStarted] = started
        }
    }

    // Get the boolean value as Flow<Boolean>, defaulting to false if not set
    fun getStarted(): Flow<Boolean> {
        return context.dataStore.data
            .map { preferences ->
                preferences[isStarted] ?: false // Provide a default value if not set
            }
    }
}
