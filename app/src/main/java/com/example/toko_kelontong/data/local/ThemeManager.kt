package com.example.toko_kelontong.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { Light, Dark, System }

class ThemeManager(context: Context) {

    private val store = context.applicationContext.settingsDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Null selama pilihan tema belum terbaca dari penyimpanan; splash sistem menunggu ini. */
    val modeTersimpan: StateFlow<ThemeMode?> = store.data
        .map { prefs -> ThemeMode.entries.find { it.name == prefs[KEY_THEME] } ?: ThemeMode.System }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val mode: StateFlow<ThemeMode> = modeTersimpan
        .map { it ?: ThemeMode.System }
        .stateIn(scope, SharingStarted.Eagerly, ThemeMode.System)

    fun setMode(mode: ThemeMode) {
        scope.launch { store.edit { it[KEY_THEME] = mode.name } }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme_mode")
    }
}
