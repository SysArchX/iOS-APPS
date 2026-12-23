package com.SysArchX.ajustes.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

enum class AppearanceMode(val label: String) {
    System("Automático"),
    Light("Claro"),
    Dark("Escuro"),
}

@Immutable
data class AppearanceController(
    val mode: AppearanceMode = AppearanceMode.System,
    val darkTheme: Boolean = true,
    val setMode: (AppearanceMode) -> Unit = {},
)

val LocalAppearance = staticCompositionLocalOf { AppearanceController() }

/**
 * Tema base da suíte com.SysArchX. Não usa MaterialTheme/Material3:
 * apenas tokens próprio (LocalAjustesPalette, LocalIosTypography, LocalAppearance).
 */
@Composable
fun AjustesTheme(
    darkTheme: Boolean,
    appearance: AppearanceController = AppearanceController(darkTheme = darkTheme),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(
        LocalAjustesPalette provides palette,
        LocalIosTypography provides IosTypography,
        LocalAppearance provides appearance,
    ) {
        Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
            content()
        }
    }
}
