package com.SysArchX.ajustes.ui.screens

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.SysArchX.ajustes.data.system.SystemActions
import com.SysArchX.ajustes.data.system.SystemState
import com.SysArchX.ajustes.ui.components.IosDivider
import com.SysArchX.ajustes.ui.components.IosFootnote
import com.SysArchX.ajustes.ui.components.IosGlyphSpeaker
import com.SysArchX.ajustes.ui.components.IosNavRow
import com.SysArchX.ajustes.ui.components.IosSlider
import com.SysArchX.ajustes.ui.components.IosSwitch
import com.SysArchX.ajustes.ui.components.IosText
import com.SysArchX.ajustes.ui.components.IosValueRow
import com.SysArchX.ajustes.ui.theme.IosRed
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import kotlin.math.roundToInt

private data class SoundChannel(
    val stream: Int,
    val label: String,
    val max: Int,
    val value: Int,
)

private fun readChannels(manager: AudioManager?): List<SoundChannel> {
    if (manager == null) return emptyList()
    val streams = listOf(
        AudioManager.STREAM_MUSIC to "Mídia",
        AudioManager.STREAM_RING to "Toque e Avisos",
        AudioManager.STREAM_ALARM to "Alarme",
        AudioManager.STREAM_VOICE_CALL to "Chamadas",
    )
    return streams.map { (stream, label) ->
        val max = try {
            manager.getStreamMaxVolume(stream)
        } catch (_: Throwable) {
            0
        }
        val value = try {
            manager.getStreamVolume(stream)
        } catch (_: Throwable) {
            0
        }
        SoundChannel(stream = stream, label = label, max = max, value = value)
    }
}

private fun vibrateOnce(context: Context) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(60)
        }
    } catch (_: Throwable) {
        // sem vibrador
    }
}

/** Resposta Tátil e Som: volumes, modo silencioso, vibração e sons do sistema reais. */
@Composable
fun SoundScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val repository = state.repository
    val manager = remember { repository.audioManager() }

    var channels by remember { mutableStateOf(readChannels(manager)) }
    var ringerMode by remember { mutableIntStateOf(manager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL) }
    var haptics by remember {
        mutableStateOf(repository.systemInt("haptic_feedback_enabled", 1) == 1)
    }
    var systemSounds by remember {
        mutableStateOf(repository.systemInt("sound_effects_enabled", 1) == 1)
    }

    val changeVolume: (Int, Float) -> Unit = { stream, rawValue ->
        val channel = channels.firstOrNull { it.stream == stream }
        if (channel != null && channel.max > 0) {
            val target = rawValue.roundToInt().coerceIn(0, channel.max)
            try {
                manager?.setStreamVolume(stream, target, 0)
            } catch (_: Throwable) {
                // política de Não Perturbe pode bloquear o toque
            }
            channels = readChannels(manager)
        }
    }

    val silent = ringerMode == AudioManager.RINGER_MODE_SILENT
    val toggleSilent: (Boolean) -> Unit = { turnOn ->
        try {
            manager?.ringerMode = if (turnOn) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
            ringerMode = manager?.ringerMode ?: ringerMode
            if (manager?.ringerMode == AudioManager.RINGER_MODE_SILENT != turnOn && !turnOn) {
                // política de DND pode impedir a troca
                repository.openSettings(SystemActions.ZEN_ACCESS_SETTINGS, SystemActions.ZEN_PRIORITY_SETTINGS)
            }
        } catch (_: Throwable) {
            repository.openSettings(SystemActions.ZEN_ACCESS_SETTINGS, SystemActions.ZEN_PRIORITY_SETTINGS)
        }
    }

    val toggleHaptics: (Boolean) -> Unit = { turnOn ->
        if (repository.setSystemInt("haptic_feedback_enabled", if (turnOn) 1 else 0)) {
            haptics = turnOn
        } else {
            repository.openWriteSettingsPermission()
        }
        if (turnOn) vibrateOnce(appContext)
    }

    val toggleSystemSounds: (Boolean) -> Unit = { turnOn ->
        if (repository.setSystemInt("sound_effects_enabled", if (turnOn) 1 else 0)) {
            systemSounds = turnOn
        } else {
            repository.openWriteSettingsPermission()
        }
    }

    DetailScaffold(title = "Som", onBack = onBack) {
        item {
            DetailSection(header = "Volume") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    channels.forEachIndexed { index, channel ->
                        if (index > 0) {
                            Spacer(Modifier.height(4.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IosGlyphSpeaker(palette.secondaryLabel, Modifier.size(16.dp))
                            Spacer(Modifier.width(10.dp))
                            IosText(
                                text = channel.label,
                                style = type.body,
                                color = palette.label,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            val percent = if (channel.max > 0) {
                                (channel.value * 100f / channel.max).roundToInt()
                            } else 0
                            IosText("$percent%", type.footnote, palette.secondaryLabel, maxLines = 1)
                        }
                        IosSlider(
                            value = channel.value.toFloat(),
                            onValueChange = { value -> changeVolume(channel.stream, value) },
                            range = 0f..channel.max.coerceAtLeast(1).toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            activeColor = if (palette.dark) palette.label else palette.label,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        item {
            DetailSection(header = "Toque e resposta tátil") {
                IosNavRow(
                    title = "Modo Silencioso",
                    status = if (silent) "Ativado" else "Desativado",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = silent, onCheckedChange = toggleSilent)
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Vibração",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = haptics, onCheckedChange = toggleHaptics)
                    },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Sons do Sistema",
                    showChevron = false,
                    trailing = {
                        IosSwitch(checked = systemSounds, onCheckedChange = toggleSystemSounds)
                    },
                )
                IosDivider(16.dp)
                IosValueRow(
                    label = "Modo do toque",
                    value = when (ringerMode) {
                        AudioManager.RINGER_MODE_SILENT -> "Silencioso"
                        AudioManager.RINGER_MODE_VIBRATE -> "Vibrar"
                        else -> "Normal"
                    },
                )
            }
        }
        item {
            DetailSection {
                IosNavRow(
                    title = "Abrir sons do sistema",
                    onClick = { repository.openSettings(SystemActions.SOUND_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote(
                "Os sliders controlam os volumes reais do Android (AudioManager). Vibração e Sons do Sistema " +
                    "gravam Settings.System quando o app tem permissão ou root; sem isso, o app abre a tela de permissão."
            )
        }
    }
}
