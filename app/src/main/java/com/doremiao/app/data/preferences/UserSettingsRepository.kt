package com.doremiao.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.NotationSystem
import com.doremiao.app.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "doremiao_settings")

data class UserSettings(
    val notationSystem: NotationSystem = NotationSystem.SOLFEGE,
    val defaultInstrument: Instrument = Instrument.PIANO,
    val playAudioInSightReading: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM
)

class UserSettingsRepository(private val context: Context) {

    private object Keys {
        val NOTATION = stringPreferencesKey("notation_system")
        val INSTRUMENT = stringPreferencesKey("default_instrument")
        val AUDIO_IN_SIGHT = booleanPreferencesKey("audio_in_sight_reading")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val THEME = stringPreferencesKey("theme_preference")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            notationSystem = prefs[Keys.NOTATION]
                ?.let { runCatching { NotationSystem.valueOf(it) }.getOrNull() }
                ?: NotationSystem.SOLFEGE,
            defaultInstrument = prefs[Keys.INSTRUMENT]
                ?.let { runCatching { Instrument.valueOf(it) }.getOrNull() }
                ?: Instrument.PIANO,
            playAudioInSightReading = prefs[Keys.AUDIO_IN_SIGHT] ?: true,
            soundEffectsEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            themePreference = prefs[Keys.THEME]
                ?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
                ?: ThemePreference.SYSTEM
        )
    }

    suspend fun setNotationSystem(system: NotationSystem) {
        context.settingsDataStore.edit { it[Keys.NOTATION] = system.name }
    }

    suspend fun setDefaultInstrument(instrument: Instrument) {
        context.settingsDataStore.edit { it[Keys.INSTRUMENT] = instrument.name }
    }

    suspend fun setPlayAudioInSightReading(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUDIO_IN_SIGHT] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.settingsDataStore.edit { it[Keys.THEME] = preference.name }
    }
}
