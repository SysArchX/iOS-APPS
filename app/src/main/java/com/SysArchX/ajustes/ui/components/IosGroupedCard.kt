package com.SysArchX.ajustes.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.SysArchX.ajustes.R
import com.SysArchX.ajustes.ui.theme.IosBlue
import com.SysArchX.ajustes.ui.theme.IosGray
import com.SysArchX.ajustes.ui.theme.IosGreen
import com.SysArchX.ajustes.ui.theme.IosIndigo
import com.SysArchX.ajustes.ui.theme.IosLightGray
import com.SysArchX.ajustes.ui.theme.IosOrange
import com.SysArchX.ajustes.ui.theme.IosPurple
import com.SysArchX.ajustes.ui.theme.IosRed
import com.SysArchX.ajustes.ui.theme.IosTeal
import com.SysArchX.ajustes.ui.theme.IosYellow
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import com.SysArchX.ajustes.ui.theme.SfPro

/** Cartão agrupado estilo iOS: fundo do cartão, raio 20dp. */
@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAjustesPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card),
        content = content,
    )
}

/** Divisor interno de 0.5dp, recuado (alinhado ao texto da linha). */
@Composable
fun IosDivider(startIndent: Dp = 70.dp, endIndent: Dp = 0.dp) {
    val palette = LocalAjustesPalette.current
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(1.dp)
    ) {
        drawLine(
            color = palette.separator,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 0.5.dp.toPx(),
        )
    }
}

/** Cabeçalho de seção de uma lista agrupada. */
@Composable
fun IosSectionHeader(text: String, modifier: Modifier = Modifier) {
    IosText(
        text = text,
        style = LocalIosTypography.current.sectionHeader,
        color = LocalAjustesPalette.current.secondaryLabel,
        modifier = modifier.padding(start = 16.dp, bottom = 8.dp),
    )
}

/** Caixa de ícone 30x30dp, canto 8dp, fundo #2C2C2E. */
@Composable
fun IosIconBox(
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAjustesPalette.current
    Box(
        modifier = modifier
            .size(30.dp)
            .graphicsLayer { alpha = if (dimmed) 0.42f else 1f }
            .clip(RoundedCornerShape(8.dp))
            .background(palette.iconBox),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Glifo oficial da Apple (PNG tintado) dentro de um tamanho fixo. */
@Composable
fun IosAssetGlyph(
    @DrawableRes id: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Image(
        painter = painterResource(id),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}

enum class RowIconId {
    Airplane, Wifi, Bluetooth, Cellular, Hotspot, Battery, Vpn,
    Gear, Accessibility, Appearance, Search, Camera, ControlCenter, Standby,
    Wallpaper, Siri, HomeScreen, Display,
    Notifications, Sound, Focus, ScreenTime,
    FaceId, Sos, Privacy,
    Wallet, GameCenter, ICloud,
    Apps, Developer,
    Info, SoftwareUpdate, Storage, Clock, Globe, Keyboard, Backup, Account,
}

/** Renderiza o ícone da linha dentro da caixa padrão de 30dp. */
@Composable
fun IosRowIcon(
    id: RowIconId,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
) {
    val palette = LocalAjustesPalette.current
    IosIconBox(modifier = modifier, dimmed = dimmed) {
        when (id) {
            RowIconId.Airplane -> IosGlyphAirplane(IosOrange, Modifier.size(20.dp))
            RowIconId.Wifi -> IosAssetGlyph(R.drawable.ic_wifi, IosBlue, size = 17.dp)
            RowIconId.Bluetooth -> IosGlyphBluetooth(IosBlue, Modifier.size(19.dp))
            RowIconId.Cellular -> IosAssetGlyph(R.drawable.ic_cellular, IosGreen, size = 17.dp)
            RowIconId.Hotspot -> IosAssetGlyph(R.drawable.ic_personal_hotspot, IosGreen, size = 17.dp)
            RowIconId.Battery -> IosAssetGlyph(R.drawable.ic_battery, IosGreen, size = 18.dp)
            RowIconId.Vpn -> IosAssetGlyph(R.drawable.ic_vpn, IosBlue, size = 17.dp)
            RowIconId.Gear -> IosAssetGlyph(R.drawable.ic_gear, IosGray, size = 19.dp)
            RowIconId.Accessibility -> IosAssetGlyph(R.drawable.ic_accessibility, IosBlue, size = 18.dp)
            RowIconId.Appearance -> IosGlyphAppearance(palette.label, Modifier.size(20.dp))
            RowIconId.Search -> IosGlyphSearch(IosGray, Modifier.size(18.dp))
            RowIconId.Camera -> IosAssetGlyph(R.drawable.ic_camera, IosGray, size = 18.dp)
            RowIconId.ControlCenter -> IosGlyphControlCenter(IosLightGray, palette.iconBox, Modifier.size(20.dp))
            RowIconId.Standby -> IosAssetGlyph(R.drawable.ic_standby, Color.White, size = 17.dp)
            RowIconId.Wallpaper -> IosAssetGlyph(R.drawable.ic_wallpaper, IosTeal, size = 18.dp)
            RowIconId.Siri -> IosGlyphSiriOrb(Modifier.size(20.dp))
            RowIconId.HomeScreen -> IosAssetGlyph(R.drawable.ic_iphone, IosBlue, size = 18.dp)
            RowIconId.Display -> IosAssetGlyph(R.drawable.ic_display, IosBlue, size = 19.dp)
            RowIconId.Notifications -> IosAssetGlyph(R.drawable.ic_bell, IosRed, size = 17.dp)
            RowIconId.Sound -> IosGlyphSpeaker(IosRed, Modifier.size(19.dp))
            RowIconId.Focus -> IosAssetGlyph(R.drawable.ic_focus, IosIndigo, size = 17.dp)
            RowIconId.ScreenTime -> IosAssetGlyph(R.drawable.ic_hourglass, IosPurple, size = 18.dp)
            RowIconId.FaceId -> IosAssetGlyph(R.drawable.ic_faceid, IosGreen, size = 18.dp)
            RowIconId.Sos -> IosText(
                text = "SOS",
                style = TextStyle(
                    fontFamily = SfPro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = (-0.3).sp,
                ),
                color = IosRed,
                maxLines = 1,
            )
            RowIconId.Privacy -> IosAssetGlyph(R.drawable.ic_privacy, IosBlue, size = 17.dp)
            RowIconId.Wallet -> IosAssetGlyph(R.drawable.ic_wallet, IosYellow, size = 18.dp)
            RowIconId.GameCenter -> IosGlyphGameCenter(Modifier.size(20.dp))
            RowIconId.ICloud -> IosAssetGlyph(R.drawable.ic_icloud, IosBlue, size = 18.dp)
            RowIconId.Apps -> IosGlyphAppsGrid(Modifier.size(19.dp))
            RowIconId.Developer -> IosAssetGlyph(R.drawable.ic_developer, IosGray, size = 18.dp)
            RowIconId.Info -> IosAssetGlyph(R.drawable.ic_info, IosGray, size = 18.dp)
            RowIconId.SoftwareUpdate -> IosAssetGlyph(R.drawable.ic_software_update, IosGray, size = 18.dp)
            RowIconId.Storage -> IosAssetGlyph(R.drawable.ic_storage, IosGray, size = 18.dp)
            RowIconId.Clock -> IosGlyphClock(IosGray, Modifier.size(18.dp))
            RowIconId.Globe -> IosAssetGlyph(R.drawable.ic_globe, IosBlue, size = 18.dp)
            RowIconId.Keyboard -> IosAssetGlyph(R.drawable.ic_keyboard, IosGray, size = 18.dp)
            RowIconId.Backup -> IosAssetGlyph(R.drawable.ic_icloud, IosGreen, size = 18.dp)
            RowIconId.Account -> IosAssetGlyph(R.drawable.ic_iphone, IosGray, size = 18.dp)
        }
    }
}

/**
 * Linha padrão do Ajustes: altura 52dp, ícone 30dp, texto 17sp, status cinza,
 * badge/switch opcional e chevron.
 */
@Composable
fun IosRow(
    title: String,
    iconId: RowIconId,
    modifier: Modifier = Modifier,
    status: String? = null,
    badge: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val clickable = enabled && onClick != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(
                if (clickable) Modifier.iosPressable(onClick = { onClick() })
                else Modifier
            )
            .padding(start = 12.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosRowIcon(id = iconId, dimmed = !enabled)
        Spacer(Modifier.width(12.dp))
        IosText(
            text = title,
            style = type.body,
            color = if (enabled) palette.label else palette.disabledLabel,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (!status.isNullOrEmpty()) {
            Spacer(Modifier.width(8.dp))
            IosText(
                text = status,
                style = type.body,
                color = if (enabled) palette.secondaryLabel else palette.disabledLabel,
                maxLines = 1,
            )
        }
        if (badge != null) {
            Spacer(Modifier.width(10.dp))
            IosBadge(badge)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(if (badge != null) 12.dp else 8.dp))
            IosChevron()
        }
    }
}

/** Linha sem caixa de ícone (cartões "Atualização Disponível", "Sugestões", sub-telas). */
@Composable
fun IosNavRow(
    title: String,
    modifier: Modifier = Modifier,
    status: String? = null,
    badge: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    titleStyle: TextStyle = LocalIosTypography.current.body,
    startPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val clickable = enabled && onClick != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (badge != null || trailing != null) 50.dp else 46.dp)
            .then(
                if (clickable) Modifier.iosPressable(onClick = { onClick() })
                else Modifier
            )
            .padding(start = startPadding, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosText(
            text = title,
            style = titleStyle,
            color = if (enabled) palette.label else palette.disabledLabel,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (!status.isNullOrEmpty()) {
            Spacer(Modifier.width(8.dp))
            IosText(text = status, style = type.body, color = palette.secondaryLabel, maxLines = 1)
        }
        if (badge != null) {
            Spacer(Modifier.width(10.dp))
            IosBadge(badge)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(if (badge != null || trailing != null) 12.dp else 8.dp))
            IosChevron()
        }
    }
}

/** Linha "rótulo → valor" (Sobre, Bateria, Armazenamento). */
@Composable
fun IosValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .then(if (onClick != null) Modifier.iosPressable(onClick = onClick) else Modifier)
            .padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosText(
            text = label,
            style = type.body,
            color = palette.label,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        Spacer(Modifier.width(12.dp))
        IosText(
            text = value,
            style = type.body,
            color = palette.secondaryLabel,
            modifier = Modifier.weight(1.1f, fill = false),
            maxLines = 2,
            textAlign = TextAlign.End,
        )
        if (showChevron) {
            Spacer(Modifier.width(8.dp))
            IosChevron()
        }
    }
}
