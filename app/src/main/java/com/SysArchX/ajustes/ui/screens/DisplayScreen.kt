package com.SysArchX.ajustes.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.SysArchX.ajustes.ui.components.IosGlyphSun
import com.SysArchX.ajustes.ui.components.IosGroupedCard
import com.SysArchX.ajustes.ui.components.IosNavRow
import com.SysArchX.ajustes.ui.components.IosSegmentedControl
import com.SysArchX.ajustes.ui.components.IosSlider
import com.SysArchX.ajustes.ui.components.IosText
import com.SysArchX.ajustes.ui.components.IosValueRow
import com.SysArchX.ajustes.ui.components.IosChevron
import com.SysArchX.ajustes.ui.theme.AppearanceMode
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalAppearance
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import kotlin.math.roundToInt

private val appearanceOptions = listOf("Automático", "Claro", "Escuro")

/** Tela e Brilho: alterna tema claro/escuro real e controla o brilho real. */
@Composable
fun DisplayScreen(
    state: SystemState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val appearance = LocalAppearance.current
    val repository = state.repository

    var brightness by remember { mutableFloatStateOf(0.6f) }
    LaunchedEffect(Unit) {
        val fromWindow = activity?.window?.attributes?.screenBrightness
        brightness = when {
            fromWindow != null && fromWindow >= 0f -> fromWindow.coerceIn(0.01f, 1f)
            else -> (repository.systemBrightness() / 255f).coerceIn(0.02f, 1f)
        }
    }
    val applyBrightness: (Float) -> Unit = { value ->
        val clamped = value.coerceIn(0.01f, 1f)
        brightness = clamped
        try {
            activity?.window?.let { window ->
                val params = window.attributes
                params.screenBrightness = clamped
                window.attributes = params
            }
        } catch (_: Throwable) {
            // janela indisponível
        }
        // Persiste no sistema quando WRITE_SETTINGS estiver concedido (silencioso se não).
        repository.setSystemBrightness((clamped * 255f).roundToInt())
    }

    DetailScaffold(title = "Tela e Brilho", onBack = onBack) {
        item {
            DetailSection(header = "Aparência") {
                Column(modifier = Modifier.padding(12.dp)) {
                    IosSegmentedControl(
                        options = appearanceOptions,
                        selectedIndex = appearance.mode.ordinal,
                        onSelect = { index ->
                            appearance.setMode(AppearanceMode.entries[index])
                        },
                    )
                }
            }
        }
        item {
            DetailSection(header = "Brilho") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IosGlyphSun(palette.secondaryLabel, Modifier.size(15.dp))
                        Spacer(Modifier.width(10.dp))
                        IosSlider(
                            value = brightness,
                            onValueChange = applyBrightness,
                            modifier = Modifier.weight(1f),
                            activeColor = if (palette.dark) palette.label else palette.label,
                        )
                        Spacer(Modifier.width(10.dp))
                        IosGlyphSun(palette.label, Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                }
                if (!repository.canWriteSystemSettings()) {
                    IosDivider(16.dp)
                    IosNavRow(
                        title = "Permitir alterar o brilho do sistema",
                        onClick = { repository.openWriteSettingsPermission() },
                    )
                }
                IosDivider(16.dp)
                IosNavRow(
                    title = "Brilho automático",
                    onClick = { repository.openSettings(SystemActions.DISPLAY_SETTINGS) },
                )
                IosDivider(16.dp)
                IosNavRow(
                    title = "Bloqueio automático",
                    onClick = { repository.openSettings(SystemActions.DISPLAY_SETTINGS) },
                )
            }
        }
        item {
            IosFootnote(
                "O seletor de aparência muda o tema do app na hora (Claro, Escuro ou seguindo o sistema). " +
                    "O slider aplica o brilho real da janela imediatamente; com a permissão de configurações do " +
                    "sistema ele também grava o brilho do aparelho."
            )
        }
        item {
            DetailSection(header = "Prévia") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        IosText("Exemplo de cartão", type.body, palette.label)
                        Spacer(Modifier.height(2.dp))
                        IosText("Texto secundário", type.subheadline, palette.secondaryLabel)
                    }
                    IosChevron()
                }
                IosDivider(16.dp)
                IosValueRow(label = "Tema atual", value = appearance.mode.label)
            }
        }
    }
}

/** Aparência: seletor de tema com prévia. */
@Composable
fun AppearanceScreen(onBack: () -> Unit) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val appearance = LocalAppearance.current
    DetailScaffold(title = "Aparência", onBack = onBack) {
        item {
            DetailSection(header = "Tema") {
                Column(modifier = Modifier.padding(12.dp)) {
                    IosSegmentedControl(
                        options = appearanceOptions,
                        selectedIndex = appearance.mode.ordinal,
                        onSelect = { index -> appearance.setMode(AppearanceMode.entries[index]) },
                    )
                }
            }
        }
        item {
            IosGroupedCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    IosText("Aparência do app", type.headline, palette.label)
                    Spacer(Modifier.height(4.dp))
                    IosText(
                        text = "Modo ${appearance.mode.label.lowercase()} em uso. O tema é do app Ajustes " +
                            "e fica salvo neste aparelho.",
                        style = type.subheadline,
                        color = palette.secondaryLabel,
                    )
                }
                IosDivider(16.dp)
                IosValueRow(label = "Fundo", value = if (palette.dark) "#000000" else "#F2F2F7")
                IosDivider(16.dp)
                IosValueRow(label = "Cartões", value = if (palette.dark) "#1C1C1E" else "#FFFFFF")
            }
        }
        item {
            IosFootnote(
                "Automático segue o tema claro/escuro do Android. Claro e Escuro forçam o modo no app."
            )
        }
    }
}
