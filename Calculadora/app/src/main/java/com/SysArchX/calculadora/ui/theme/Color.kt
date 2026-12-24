package com.SysArchX.calculadora.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/* ---------- Tints dos glifos (iOS 27) ---------- */
val IosBlue = Color(0xFF0A84FF)
val IosGreen = Color(0xFF30D158)
val IosOrange = Color(0xFFFF9F0A)
val IosRed = Color(0xFFFF453A)
val IosPurple = Color(0xFFBF5AF2)
val IosIndigo = Color(0xFF5E5CE6)
val IosTeal = Color(0xFF64D2FF)
val IosYellow = Color(0xFFFFD60A)
val IosPink = Color(0xFFFF375F)
val IosGray = Color(0xFF8E8E93)
val IosLightGray = Color(0xFFC7C7CC)
val IosMint = Color(0xFF66D4CF)
val IosBrown = Color(0xFFAC8E68)

/* ---------- Tokens semânticos ---------- */
@Immutable
data class CalculadoraPalette(
    val dark: Boolean,
    val background: Color,
    val card: Color,
    val iconBox: Color,
    val separator: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val disabledLabel: Color,
    val chevron: Color,
    val badge: Color,
    val switchOn: Color,
    val switchOffTrack: Color,
    val switchThumb: Color,
    val glassTint: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val fieldBackground: Color,
    val sliderTrack: Color,
    val sliderActive: Color,
)

val DarkPalette = CalculadoraPalette(
    dark = true,
    background = Color(0xFF000000),
    card = Color(0xFF1C1C1E),
    iconBox = Color(0xFF2C2C2E),
    separator = Color(0xFF38383A),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFF8E8E93),
    tertiaryLabel = Color(0xFF6C6C70),
    disabledLabel = Color(0xFF8E8E93).copy(alpha = 0.55f),
    chevron = Color(0xFF8E8E93).copy(alpha = 0.65f),
    badge = Color(0xFFFF3B30),
    switchOn = Color(0xFF30D158),
    switchOffTrack = Color(0xFF787880).copy(alpha = 0.36f),
    switchThumb = Color(0xFFFFFFFF),
    glassTint = Color(0xFFFFFFFF).copy(alpha = 0.055f),
    glassRimTop = Color(0xFFFFFFFF).copy(alpha = 0.42f),
    glassRimBottom = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    fieldBackground = Color(0xFF2C2C2E),
    sliderTrack = Color(0xFFFFFFFF).copy(alpha = 0.18f),
    sliderActive = Color(0xFFFFFFFF),
)

val LightPalette = CalculadoraPalette(
    dark = false,
    background = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    iconBox = Color(0xFFF2F2F7),
    separator = Color(0xFFC6C6C8),
    label = Color(0xFF000000),
    secondaryLabel = Color(0xFF8E8E93),
    tertiaryLabel = Color(0xFFAEAEB2),
    disabledLabel = Color(0xFF8E8E93).copy(alpha = 0.55f),
    chevron = Color(0xFF8E8E93).copy(alpha = 0.8f),
    badge = Color(0xFFFF3B30),
    switchOn = Color(0xFF30D158),
    switchOffTrack = Color(0xFF787880).copy(alpha = 0.26f),
    switchThumb = Color(0xFFFFFFFF),
    glassTint = Color(0xFFFFFFFF).copy(alpha = 0.62f),
    glassRimTop = Color(0xFFFFFFFF).copy(alpha = 0.95f),
    glassRimBottom = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    fieldBackground = Color(0xFFE5E5EA),
    sliderTrack = Color(0xFF000000).copy(alpha = 0.12f),
    sliderActive = Color(0xFF0A84FF),
)

val LocalCalculadoraPalette = staticCompositionLocalOf { DarkPalette }
