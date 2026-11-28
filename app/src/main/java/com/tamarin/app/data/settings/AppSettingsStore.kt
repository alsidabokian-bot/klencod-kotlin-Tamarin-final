package com.tamarin.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tamarin.app.audio.AudioSettings
import com.tamarin.app.ui.theme.ThemeMode
import com.tamarin.app.ui.theme.ThemePreference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tamarin_settings")

/**
 * حفظ الإعدادات عبر DataStore.
 * عند التشغيل تُحمَّل القيم المحفوظة إلى الحالة المستخدمة في الواجهة،
 * وعند كل تغيير تُحدَّث الحالة ثم تُكتب على القرص.
 */
object AppSettingsStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val THEME = stringPreferencesKey("theme_mode")
    private val ALERTS = booleanPreferencesKey("alert_sounds")
    private val VOICE = booleanPreferencesKey("voice_enabled")
    private val TEMPO = intPreferencesKey("rep_tempo")

    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        scope.launch {
            val prefs = ctx.settingsDataStore.data.first()
            prefs[THEME]?.let { name ->
                ThemePreference.mode = runCatching { ThemeMode.valueOf(name) }
                    .getOrDefault(ThemeMode.SYSTEM)
            }
            prefs[ALERTS]?.let { AudioSettings.alertSoundsEnabled = it }
            prefs[VOICE]?.let { AudioSettings.voiceEnabled = it }
            prefs[TEMPO]?.let { AudioSettings.repTempoSeconds = it }
        }
    }

    fun setTheme(mode: ThemeMode) {
        ThemePreference.mode = mode
        write { it[THEME] = mode.name }
    }

    fun setAlertSounds(enabled: Boolean) {
        AudioSettings.alertSoundsEnabled = enabled
        write { it[ALERTS] = enabled }
    }

    fun setVoice(enabled: Boolean) {
        AudioSettings.voiceEnabled = enabled
        write { it[VOICE] = enabled }
    }

    fun setRepTempo(seconds: Int) {
        AudioSettings.repTempoSeconds = seconds
        write { it[TEMPO] = seconds }
    }

    private fun write(change: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        val ctx = appContext ?: return
        scope.launch {
            ctx.settingsDataStore.edit { change(it) }
        }
    }
}
