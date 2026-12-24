package com.SysArchX.calculadora.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.SysArchX.calculadora.R

/** Família única: SF Pro (SFUI.ttf copiado de iOS-ASSETS/Core). Negrito é sintetizado pelo Android. */
val SfPro = FontFamily(
    Font(R.font.sf_pro, weight = FontWeight.Normal),
    Font(R.font.sf_pro, weight = FontWeight.Medium),
    Font(R.font.sf_pro, weight = FontWeight.SemiBold),
    Font(R.font.sf_pro, weight = FontWeight.Bold),
)

@Immutable
data class IosTypeScale(
    val largeTitle: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Bold, fontSize = 34.sp,
        lineHeight = 41.sp, letterSpacing = (-0.5).sp,
    ),
    val title2: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Bold, fontSize = 22.sp,
        lineHeight = 28.sp, letterSpacing = (-0.3).sp,
    ),
    val title3: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Bold, fontSize = 20.sp,
        lineHeight = 25.sp, letterSpacing = (-0.2).sp,
    ),
    val headline: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
        lineHeight = 22.sp, letterSpacing = (-0.2).sp,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 17.sp,
        lineHeight = 22.sp, letterSpacing = (-0.2).sp,
    ),
    val callout: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 16.sp,
        lineHeight = 21.sp, letterSpacing = (-0.2).sp,
    ),
    val subheadline: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 15.sp,
        lineHeight = 20.sp, letterSpacing = (-0.1).sp,
    ),
    val footnote: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 11.sp,
        lineHeight = 13.sp, letterSpacing = 0.2.sp,
    ),
    val sectionHeader: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Normal, fontSize = 13.sp,
        lineHeight = 18.sp, letterSpacing = 0.1.sp,
    ),
    val badge: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.Bold, fontSize = 17.sp,
        lineHeight = 20.sp,
    ),
    val button: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
        lineHeight = 22.sp, letterSpacing = (-0.2).sp,
    ),
    val tabular: TextStyle = TextStyle(
        fontFamily = SfPro, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
        lineHeight = 20.sp, fontFeatureSettings = "tnum",
    ),
)

/** Tipografia padrão da suíte com.SysArchX (base para os próximos apps). */
val IosTypography = IosTypeScale()

val LocalIosTypography = staticCompositionLocalOf { IosTypography }
