package com.tamarin.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tamarin.app.R
import com.tamarin.app.audio.AudioPlayer
import com.tamarin.app.audio.AudioSettings
import com.tamarin.app.data.settings.AppSettingsStore
import com.tamarin.app.ui.components.ScreenTitle
import com.tamarin.app.ui.theme.ThemeMode
import com.tamarin.app.ui.theme.ThemePreference

@Composable
fun SettingsScreen() {
    val arabicAvailable by AudioPlayer.arabicAvailable.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        ScreenTitle(title = stringResource(R.string.settings_title))
        Spacer(modifier = Modifier.size(24.dp))

        SectionTitle(stringResource(R.string.settings_theme_section))
        Spacer(modifier = Modifier.size(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column {
                ThemeOption(labelRes = R.string.theme_system, mode = ThemeMode.SYSTEM)
                ThemeOption(labelRes = R.string.theme_light, mode = ThemeMode.LIGHT)
                ThemeOption(labelRes = R.string.theme_dark, mode = ThemeMode.DARK)
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        SectionTitle(stringResource(R.string.sound_section))
        Spacer(modifier = Modifier.size(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column {
                SwitchRow(
                    label = stringResource(R.string.alert_sounds_label),
                    checked = AudioSettings.alertSoundsEnabled,
                    onCheckedChange = { AppSettingsStore.setAlertSounds(it) }
                )
                SwitchRow(
                    label = stringResource(R.string.voice_label),
                    checked = AudioSettings.voiceEnabled,
                    onCheckedChange = { AppSettingsStore.setVoice(it) }
                )
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.rep_tempo_label),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 4).forEach { seconds ->
                            FilterChip(
                                selected = AudioSettings.repTempoSeconds == seconds,
                                onClick = { AppSettingsStore.setRepTempo(seconds) },
                                label = { Text(stringResource(R.string.tempo_format, seconds)) }
                            )
                        }
                    }
                }
            }
        }

        if (arabicAvailable == false) {
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = stringResource(R.string.arabic_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ThemeOption(labelRes: Int, mode: ThemeMode) {
    val selected = ThemePreference.mode == mode
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = { AppSettingsStore.setTheme(mode) },
                role = Role.RadioButton
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
