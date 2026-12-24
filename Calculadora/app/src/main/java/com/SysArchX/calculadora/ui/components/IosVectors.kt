package com.SysArchX.calculadora.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp

/*
 * Todos os ícones internos do app são vetoriais (ImageVector / traço de 1.7),
 * desenhados numa grade 24x24 com as proporções dos SF Symbols do iOS 27.
 * Nenhum PNG de drawable é usado na interface.
 */

private fun strokeIcon(name: String, width: Float = 1.7f, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathData(block),
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

private fun filledIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(pathData = PathData(block), fill = SolidColor(Color.White))
    }.build()

object IosVectors {

    val Wifi = strokeIcon("wifi") {
        moveTo(2.6f, 8.6f)
        curveTo(5.9f, 5.6f, 8.8f, 4.4f, 12f, 4.4f)
        curveTo(15.2f, 4.4f, 18.1f, 5.6f, 21.4f, 8.6f)
        moveTo(5.4f, 11.9f)
        curveTo(7.6f, 10.0f, 9.7f, 9.2f, 12f, 9.2f)
        curveTo(14.3f, 9.2f, 16.4f, 10.0f, 18.6f, 11.9f)
        moveTo(8.2f, 15.2f)
        curveTo(9.4f, 14.3f, 10.6f, 13.9f, 12f, 13.9f)
        curveTo(13.4f, 13.9f, 14.6f, 14.3f, 15.8f, 15.2f)
        moveTo(12f, 18.6f)
        curveTo(12.4f, 18.6f, 12.7f, 18.9f, 12.7f, 19.3f)
        curveTo(12.7f, 19.7f, 12.4f, 20f, 12f, 20f)
        curveTo(11.6f, 20f, 11.3f, 19.7f, 11.3f, 19.3f)
        curveTo(11.3f, 18.9f, 11.6f, 18.6f, 12f, 18.6f)
        close()
    }

    val Bluetooth = strokeIcon("bluetooth", 1.75f) {
        moveTo(6.9f, 7.4f)
        lineTo(17.4f, 17.0f)
        lineTo(12f, 21.6f)
        lineTo(12f, 2.4f)
        lineTo(17.4f, 7.0f)
        lineTo(6.9f, 16.6f)
    }

    val Cellular = filledIcon("cellular") {
        moveTo(3.2f, 15.4f); lineTo(5.9f, 15.4f); lineTo(5.9f, 20.2f); lineTo(3.2f, 20.2f); close()
        moveTo(8.3f, 12.0f); lineTo(11.0f, 12.0f); lineTo(11.0f, 20.2f); lineTo(8.3f, 20.2f); close()
        moveTo(13.4f, 8.6f); lineTo(16.1f, 8.6f); lineTo(16.1f, 20.2f); lineTo(13.4f, 20.2f); close()
        moveTo(18.5f, 4.2f); lineTo(21.2f, 4.2f); lineTo(21.2f, 20.2f); lineTo(18.5f, 20.2f); close()
    }

    val Battery = strokeIcon("battery", 1.6f) {
        moveTo(3.0f, 7.6f)
        lineTo(17.4f, 7.6f)
        curveTo(18.3f, 7.6f, 18.8f, 8.1f, 18.8f, 9.0f)
        lineTo(18.8f, 15.0f)
        curveTo(18.8f, 15.9f, 18.3f, 16.4f, 17.4f, 16.4f)
        lineTo(3.0f, 16.4f)
        curveTo(2.1f, 16.4f, 1.6f, 15.9f, 1.6f, 15.0f)
        lineTo(1.6f, 9.0f)
        curveTo(1.6f, 8.1f, 2.1f, 7.6f, 3.0f, 7.6f)
        close()
        moveTo(21.0f, 10.4f)
        lineTo(21.0f, 13.6f)
    }

    val Display = strokeIcon("display", 1.7f) {
        moveTo(4.2f, 4.4f)
        lineTo(19.8f, 4.4f)
        curveTo(20.7f, 4.4f, 21.2f, 4.9f, 21.2f, 5.8f)
        lineTo(21.2f, 15.2f)
        curveTo(21.2f, 16.1f, 20.7f, 16.6f, 19.8f, 16.6f)
        lineTo(4.2f, 16.6f)
        curveTo(3.3f, 16.6f, 2.8f, 16.1f, 2.8f, 15.2f)
        lineTo(2.8f, 5.8f)
        curveTo(2.8f, 4.9f, 3.3f, 4.4f, 4.2f, 4.4f)
        close()
        moveTo(8.6f, 20.2f)
        lineTo(15.4f, 20.2f)
        moveTo(12f, 16.6f)
        lineTo(12f, 20.2f)
    }

    val Sound = strokeIcon("sound") {
        moveTo(3.4f, 9.4f)
        lineTo(6.6f, 9.4f)
        lineTo(11.0f, 5.2f)
        lineTo(11.0f, 18.8f)
        lineTo(6.6f, 14.6f)
        lineTo(3.4f, 14.6f)
        close()
        moveTo(14.2f, 9.2f)
        curveTo(15.3f, 10.2f, 15.3f, 13.8f, 14.2f, 14.8f)
        moveTo(17.0f, 6.8f)
        curveTo(19.4f, 9.0f, 19.4f, 15.0f, 17.0f, 17.2f)
    }

    val Gear = strokeIcon("gear", 1.6f) {
        moveTo(12f, 3.6f)
        lineTo(13.6f, 3.9f)
        lineTo(14.1f, 5.9f)
        lineTo(15.9f, 6.7f)
        lineTo(17.6f, 5.9f)
        lineTo(18.8f, 7.9f)
        lineTo(17.4f, 9.3f)
        lineTo(17.6f, 11.3f)
        lineTo(19.1f, 12.6f)
        lineTo(18.2f, 14.8f)
        lineTo(16.2f, 14.6f)
        lineTo(14.8f, 15.9f)
        lineTo(14.9f, 18.0f)
        lineTo(12.8f, 18.9f)
        lineTo(11.4f, 17.4f)
        lineTo(9.4f, 17.4f)
        lineTo(8.0f, 18.9f)
        lineTo(5.9f, 18.0f)
        lineTo(6.0f, 15.9f)
        lineTo(4.6f, 14.6f)
        lineTo(2.6f, 14.8f)
        lineTo(1.7f, 12.6f)
        lineTo(3.2f, 11.3f)
        lineTo(3.4f, 9.3f)
        lineTo(2.0f, 7.9f)
        lineTo(3.2f, 5.9f)
        lineTo(4.9f, 6.7f)
        lineTo(6.7f, 5.9f)
        lineTo(7.2f, 3.9f)
        close()
        moveTo(12f, 8.0f)
        curveTo(14.2f, 8.0f, 16.0f, 9.8f, 16.0f, 12.0f)
        curveTo(16.0f, 14.2f, 14.2f, 16.0f, 12f, 16.0f)
        curveTo(9.8f, 16.0f, 8.0f, 14.2f, 8.0f, 12.0f)
        curveTo(8.0f, 9.8f, 9.8f, 8.0f, 12f, 8.0f)
        close()
    }

    val Wallpaper = strokeIcon("wallpaper") {
        moveTo(4.0f, 4.6f)
        lineTo(20.0f, 4.6f)
        curveTo(20.9f, 4.6f, 21.4f, 5.1f, 21.4f, 6.0f)
        lineTo(21.4f, 18.0f)
        curveTo(21.4f, 18.9f, 20.9f, 19.4f, 20.0f, 19.4f)
        lineTo(4.0f, 19.4f)
        curveTo(3.1f, 19.4f, 2.6f, 18.9f, 2.6f, 18.0f)
        lineTo(2.6f, 6.0f)
        curveTo(2.6f, 5.1f, 3.1f, 4.6f, 4.0f, 4.6f)
        close()
        moveTo(2.9f, 15.6f)
        lineTo(8.2f, 11.0f)
        lineTo(12.6f, 15.0f)
        lineTo(16.0f, 12.2f)
        lineTo(21.1f, 16.4f)
        moveTo(16.6f, 8.6f)
        curveTo(17.3f, 8.6f, 17.9f, 9.2f, 17.9f, 9.9f)
        curveTo(17.9f, 10.6f, 17.3f, 11.2f, 16.6f, 11.2f)
        curveTo(15.9f, 11.2f, 15.3f, 10.6f, 15.3f, 9.9f)
        curveTo(15.3f, 9.2f, 15.9f, 8.6f, 16.6f, 8.6f)
        close()
    }

    val AppsGrid = filledIcon("apps") {
        moveTo(3.4f, 3.4f); lineTo(7.4f, 3.4f); lineTo(7.4f, 7.4f); lineTo(3.4f, 7.4f); close()
        moveTo(10.0f, 3.4f); lineTo(14.0f, 3.4f); lineTo(14.0f, 7.4f); lineTo(10.0f, 7.4f); close()
        moveTo(16.6f, 3.4f); lineTo(20.6f, 3.4f); lineTo(20.6f, 7.4f); lineTo(16.6f, 7.4f); close()
        moveTo(3.4f, 10.0f); lineTo(7.4f, 10.0f); lineTo(7.4f, 14.0f); lineTo(3.4f, 14.0f); close()
        moveTo(10.0f, 10.0f); lineTo(14.0f, 10.0f); lineTo(14.0f, 14.0f); lineTo(10.0f, 14.0f); close()
        moveTo(16.6f, 10.0f); lineTo(20.6f, 10.0f); lineTo(20.6f, 14.0f); lineTo(16.6f, 14.0f); close()
        moveTo(3.4f, 16.6f); lineTo(7.4f, 16.6f); lineTo(7.4f, 20.6f); lineTo(3.4f, 20.6f); close()
        moveTo(10.0f, 16.6f); lineTo(14.0f, 16.6f); lineTo(14.0f, 20.6f); lineTo(10.0f, 20.6f); close()
        moveTo(16.6f, 16.6f); lineTo(20.6f, 16.6f); lineTo(20.6f, 20.6f); lineTo(16.6f, 20.6f); close()
    }

    val ChevronLeft = strokeIcon("chevronLeft", 2.1f) {
        moveTo(14.4f, 5.4f)
        lineTo(8.0f, 12.0f)
        lineTo(14.4f, 18.6f)
    }

    val ChevronRight = strokeIcon("chevronRight", 2.1f) {
        moveTo(9.6f, 5.4f)
        lineTo(16.0f, 12.0f)
        lineTo(9.6f, 18.6f)
    }

    val Search = strokeIcon("search", 1.9f) {
        moveTo(10.6f, 3.8f)
        curveTo(14.4f, 3.8f, 17.4f, 6.8f, 17.4f, 10.6f)
        curveTo(17.4f, 14.4f, 14.4f, 17.4f, 10.6f, 17.4f)
        curveTo(6.8f, 17.4f, 3.8f, 14.4f, 3.8f, 10.6f)
        curveTo(3.8f, 6.8f, 6.8f, 3.8f, 10.6f, 3.8f)
        close()
        moveTo(15.4f, 15.4f)
        lineTo(20.4f, 20.4f)
    }

    val Mic = strokeIcon("mic", 1.75f) {
        moveTo(12f, 2.6f)
        curveTo(13.5f, 2.6f, 14.5f, 3.7f, 14.5f, 5.2f)
        lineTo(14.5f, 11.4f)
        curveTo(14.5f, 12.9f, 13.5f, 14.0f, 12f, 14.0f)
        curveTo(10.5f, 14.0f, 9.5f, 12.9f, 9.5f, 11.4f)
        lineTo(9.5f, 5.2f)
        curveTo(9.5f, 3.7f, 10.5f, 2.6f, 12f, 2.6f)
        close()
        moveTo(5.6f, 11.4f)
        curveTo(5.6f, 15.0f, 8.5f, 18.0f, 12f, 18.0f)
        curveTo(15.5f, 18.0f, 18.4f, 15.0f, 18.4f, 11.4f)
        moveTo(12f, 18.0f)
        lineTo(12f, 21.4f)
    }

    val Airplane = filledIcon("airplane") {
        moveTo(12f, 1.8f)
        curveTo(12.9f, 1.8f, 13.5f, 2.8f, 13.5f, 4.1f)
        lineTo(13.5f, 8.6f)
        lineTo(21.6f, 13.4f)
        lineTo(21.6f, 15.3f)
        lineTo(13.5f, 12.7f)
        lineTo(13.5f, 18.0f)
        lineTo(16.4f, 19.9f)
        lineTo(16.4f, 21.4f)
        lineTo(12f, 20.2f)
        lineTo(7.6f, 21.4f)
        lineTo(7.6f, 19.9f)
        lineTo(10.5f, 18.0f)
        lineTo(10.5f, 12.7f)
        lineTo(2.4f, 15.3f)
        lineTo(2.4f, 13.4f)
        lineTo(10.5f, 8.6f)
        lineTo(10.5f, 4.1f)
        curveTo(10.5f, 2.8f, 11.1f, 1.8f, 12f, 1.8f)
        close()
    }

    val Hotspot = strokeIcon("hotspot", 1.7f) {
        moveTo(12f, 12.4f)
        curveTo(13.2f, 12.4f, 14.2f, 13.4f, 14.2f, 14.6f)
        curveTo(14.2f, 15.8f, 13.2f, 16.8f, 12f, 16.8f)
        curveTo(10.8f, 16.8f, 9.8f, 15.8f, 9.8f, 14.6f)
        curveTo(9.8f, 13.4f, 10.8f, 12.4f, 12f, 12.4f)
        close()
        moveTo(7.4f, 9.4f)
        curveTo(5.8f, 11.0f, 5.0f, 12.7f, 5.0f, 14.6f)
        curveTo(5.0f, 16.5f, 5.8f, 18.2f, 7.4f, 19.8f)
        moveTo(16.6f, 9.4f)
        curveTo(18.2f, 11.0f, 19.0f, 12.7f, 19.0f, 14.6f)
        curveTo(19.0f, 16.5f, 18.2f, 18.2f, 16.6f, 19.8f)
        moveTo(4.4f, 5.6f)
        curveTo(2.2f, 7.8f, 1.4f, 10.8f, 1.4f, 14.6f)
        moveTo(19.6f, 5.6f)
        curveTo(21.8f, 7.8f, 22.6f, 10.8f, 22.6f, 14.6f)
        moveTo(12f, 3.4f)
        curveTo(12f, 3.4f, 12f, 3.4f, 12f, 3.4f)
    }

    val Vpn = strokeIcon("vpn", 1.7f) {
        moveTo(12f, 2.8f)
        lineTo(19.6f, 5.8f)
        lineTo(19.6f, 11.2f)
        curveTo(19.6f, 15.6f, 16.6f, 19.2f, 12f, 21.0f)
        curveTo(7.4f, 19.2f, 4.4f, 15.6f, 4.4f, 11.2f)
        lineTo(4.4f, 5.8f)
        close()
        moveTo(9.0f, 11.4f)
        lineTo(11.2f, 13.6f)
        lineTo(15.4f, 9.4f)
    }

    val Bell = strokeIcon("bell", 1.7f) {
        moveTo(6.4f, 16.2f)
        lineTo(17.6f, 16.2f)
        lineTo(16.2f, 13.8f)
        lineTo(16.2f, 10.4f)
        curveTo(16.2f, 8.2f, 14.4f, 6.2f, 12f, 6.2f)
        curveTo(9.6f, 6.2f, 7.8f, 8.2f, 7.8f, 10.4f)
        lineTo(7.8f, 13.8f)
        close()
        moveTo(10.2f, 18.4f)
        curveTo(10.5f, 19.3f, 11.1f, 19.8f, 12f, 19.8f)
        curveTo(12.9f, 19.8f, 13.5f, 19.3f, 13.8f, 18.4f)
        moveTo(12f, 3.6f)
        lineTo(12f, 5.4f)
    }

    val Moon = filledIcon("moon") {
        moveTo(13.4f, 2.4f)
        curveTo(8.6f, 3.4f, 5.2f, 7.4f, 5.2f, 12.0f)
        curveTo(5.2f, 17.2f, 9.4f, 21.4f, 14.6f, 21.4f)
        curveTo(17.2f, 21.4f, 19.4f, 20.3f, 21.0f, 18.6f)
        curveTo(19.6f, 19.0f, 18.2f, 19.2f, 16.8f, 19.2f)
        curveTo(11.6f, 19.2f, 7.4f, 15.0f, 7.4f, 9.8f)
        curveTo(7.4f, 7.0f, 8.8f, 4.4f, 11.0f, 2.8f)
        curveTo(11.8f, 2.4f, 12.6f, 2.2f, 13.4f, 2.4f)
        close()
    }

    val Hourglass = strokeIcon("hourglass", 1.7f) {
        moveTo(6.4f, 3.2f)
        lineTo(17.6f, 3.2f)
        moveTo(6.4f, 20.8f)
        lineTo(17.6f, 20.8f)
        moveTo(7.2f, 3.2f)
        lineTo(7.2f, 7.4f)
        lineTo(12f, 12f)
        lineTo(7.2f, 16.6f)
        lineTo(7.2f, 20.8f)
        moveTo(16.8f, 3.2f)
        lineTo(16.8f, 7.4f)
        lineTo(12f, 12f)
        lineTo(16.8f, 16.6f)
        lineTo(16.8f, 20.8f)
    }

    val Lock = strokeIcon("lock", 1.7f) {
        moveTo(6.2f, 10.6f)
        lineTo(17.8f, 10.6f)
        curveTo(18.6f, 10.6f, 19.0f, 11.0f, 19.0f, 11.8f)
        lineTo(19.0f, 19.0f)
        curveTo(19.0f, 19.8f, 18.6f, 20.2f, 17.8f, 20.2f)
        lineTo(6.2f, 20.2f)
        curveTo(5.4f, 20.2f, 5.0f, 19.8f, 5.0f, 19.0f)
        lineTo(5.0f, 11.8f)
        curveTo(5.0f, 11.0f, 5.4f, 10.6f, 6.2f, 10.6f)
        close()
        moveTo(8.4f, 10.6f)
        lineTo(8.4f, 7.8f)
        curveTo(8.4f, 5.8f, 10.0f, 4.0f, 12f, 4.0f)
        curveTo(14.0f, 4.0f, 15.6f, 5.8f, 15.6f, 7.8f)
        lineTo(15.6f, 10.6f)
    }

    val Shield = strokeIcon("shield", 1.7f) {
        moveTo(12f, 2.8f)
        lineTo(20.0f, 5.6f)
        lineTo(20.0f, 12.0f)
        curveTo(20.0f, 16.4f, 16.8f, 19.8f, 12f, 21.4f)
        curveTo(7.2f, 19.8f, 4.0f, 16.4f, 4.0f, 12.0f)
        lineTo(4.0f, 5.6f)
        close()
    }

    val Accessibility = strokeIcon("accessibility", 1.7f) {
        moveTo(12f, 5.0f)
        curveTo(12.9f, 5.0f, 13.6f, 5.7f, 13.6f, 6.6f)
        curveTo(13.6f, 7.5f, 12.9f, 8.2f, 12f, 8.2f)
        curveTo(11.1f, 8.2f, 10.4f, 7.5f, 10.4f, 6.6f)
        curveTo(10.4f, 5.7f, 11.1f, 5.0f, 12f, 5.0f)
        close()
        moveTo(4.6f, 9.6f)
        lineTo(12f, 11.4f)
        lineTo(19.4f, 9.6f)
        moveTo(12f, 11.4f)
        lineTo(12f, 15.6f)
        lineTo(8.6f, 20.4f)
        moveTo(12f, 15.6f)
        lineTo(15.4f, 20.4f)
    }

    val Code = strokeIcon("code", 1.8f) {
        moveTo(8.4f, 6.4f)
        lineTo(2.8f, 12.0f)
        lineTo(8.4f, 17.6f)
        moveTo(15.6f, 6.4f)
        lineTo(21.2f, 12.0f)
        lineTo(15.6f, 17.6f)
        moveTo(13.4f, 4.4f)
        lineTo(10.6f, 19.6f)
    }

    val Info = strokeIcon("info", 1.7f) {
        moveTo(12f, 3.4f)
        curveTo(16.7f, 3.4f, 20.6f, 7.3f, 20.6f, 12.0f)
        curveTo(20.6f, 16.7f, 16.7f, 20.6f, 12f, 20.6f)
        curveTo(7.3f, 20.6f, 3.4f, 16.7f, 3.4f, 12.0f)
        curveTo(3.4f, 7.3f, 7.3f, 3.4f, 12f, 3.4f)
        close()
        moveTo(12f, 10.6f)
        lineTo(12f, 16.6f)
        moveTo(12f, 7.4f)
        lineTo(12f, 7.8f)
    }

    val Storage = strokeIcon("storage", 1.7f) {
        moveTo(4.0f, 5.0f)
        lineTo(20.0f, 5.0f)
        curveTo(20.9f, 5.0f, 21.4f, 5.5f, 21.4f, 6.4f)
        lineTo(21.4f, 17.6f)
        curveTo(21.4f, 18.5f, 20.9f, 19.0f, 20.0f, 19.0f)
        lineTo(4.0f, 19.0f)
        curveTo(3.1f, 19.0f, 2.6f, 18.5f, 2.6f, 17.6f)
        lineTo(2.6f, 6.4f)
        curveTo(2.6f, 5.5f, 3.1f, 5.0f, 4.0f, 5.0f)
        close()
        moveTo(2.6f, 12.0f)
        lineTo(21.4f, 12.0f)
        moveTo(6.0f, 8.6f)
        lineTo(6.4f, 8.6f)
        moveTo(6.0f, 15.4f)
        lineTo(6.4f, 15.4f)
    }

    val Refresh = strokeIcon("refresh", 1.8f) {
        moveTo(20.0f, 12.0f)
        curveTo(20.0f, 16.4f, 16.4f, 20.0f, 12.0f, 20.0f)
        curveTo(7.6f, 20.0f, 4.0f, 16.4f, 4.0f, 12.0f)
        moveTo(4.0f, 12.0f)
        curveTo(4.0f, 7.6f, 7.6f, 4.0f, 12.0f, 4.0f)
        curveTo(15.4f, 4.0f, 18.4f, 6.0f, 19.6f, 9.0f)
        moveTo(20.4f, 4.6f)
        lineTo(19.8f, 9.4f)
        lineTo(15.0f, 8.8f)
    }

    val Clock = strokeIcon("clock", 1.7f) {
        moveTo(12f, 3.4f)
        curveTo(16.7f, 3.4f, 20.6f, 7.3f, 20.6f, 12.0f)
        curveTo(20.6f, 16.7f, 16.7f, 20.6f, 12f, 20.6f)
        curveTo(7.3f, 20.6f, 3.4f, 16.7f, 3.4f, 12.0f)
        curveTo(3.4f, 7.3f, 7.3f, 3.4f, 12f, 3.4f)
        close()
        moveTo(12f, 7.0f)
        lineTo(12f, 12.4f)
        lineTo(15.6f, 14.4f)
    }

    val Globe = strokeIcon("globe", 1.7f) {
        moveTo(12f, 3.2f)
        curveTo(16.9f, 3.2f, 20.8f, 7.1f, 20.8f, 12.0f)
        curveTo(20.8f, 16.9f, 16.9f, 20.8f, 12f, 20.8f)
        curveTo(7.1f, 20.8f, 3.2f, 16.9f, 3.2f, 12.0f)
        curveTo(3.2f, 7.1f, 7.1f, 3.2f, 12f, 3.2f)
        close()
        moveTo(3.4f, 12.0f)
        lineTo(20.6f, 12.0f)
        moveTo(12f, 3.2f)
        curveTo(9.6f, 6.4f, 9.6f, 17.6f, 12f, 20.8f)
        curveTo(14.4f, 17.6f, 14.4f, 6.4f, 12f, 3.2f)
        close()
    }

    val Keyboard = strokeIcon("keyboard", 1.6f) {
        moveTo(2.6f, 7.4f)
        lineTo(21.4f, 7.4f)
        curveTo(22.0f, 7.4f, 22.2f, 7.8f, 22.2f, 8.4f)
        lineTo(22.2f, 15.6f)
        curveTo(22.2f, 16.2f, 22.0f, 16.6f, 21.4f, 16.6f)
        lineTo(2.6f, 16.6f)
        curveTo(2.0f, 16.6f, 1.8f, 16.2f, 1.8f, 15.6f)
        lineTo(1.8f, 8.4f)
        curveTo(1.8f, 7.8f, 2.0f, 7.4f, 2.6f, 7.4f)
        close()
        moveTo(5.6f, 10.6f)
        lineTo(6.0f, 10.6f)
        moveTo(9.0f, 10.6f)
        lineTo(9.4f, 10.6f)
        moveTo(12.4f, 10.6f)
        lineTo(12.8f, 10.6f)
        moveTo(15.8f, 10.6f)
        lineTo(16.2f, 10.6f)
        moveTo(19.2f, 10.6f)
        lineTo(19.6f, 10.6f)
        moveTo(7.6f, 13.8f)
        lineTo(16.4f, 13.8f)
    }

    val Person = strokeIcon("person", 1.7f) {
        moveTo(12f, 4.4f)
        curveTo(14.1f, 4.4f, 15.8f, 6.1f, 15.8f, 8.2f)
        curveTo(15.8f, 10.3f, 14.1f, 12.0f, 12f, 12.0f)
        curveTo(9.9f, 12.0f, 8.2f, 10.3f, 8.2f, 8.2f)
        curveTo(8.2f, 6.1f, 9.9f, 4.4f, 12f, 4.4f)
        close()
        moveTo(4.6f, 20.0f)
        curveTo(5.4f, 16.6f, 8.4f, 14.4f, 12f, 14.4f)
        curveTo(15.6f, 14.4f, 18.6f, 16.6f, 19.4f, 20.0f)
    }

    val GameCenter = filledIcon("gameCenter") {
        moveTo(9.0f, 4.4f); curveTo(11.9f, 4.4f, 14.0f, 6.6f, 14.0f, 9.4f); curveTo(14.0f, 12.2f, 11.9f, 14.4f, 9.0f, 14.4f)
        curveTo(6.1f, 14.4f, 4.0f, 12.2f, 4.0f, 9.4f); curveTo(4.0f, 6.6f, 6.1f, 4.4f, 9.0f, 4.4f); close()
        moveTo(15.6f, 10.4f); curveTo(18.2f, 10.4f, 20.2f, 12.4f, 20.2f, 15.0f); curveTo(20.2f, 17.6f, 18.2f, 19.6f, 15.6f, 19.6f)
        curveTo(13.0f, 19.6f, 11.0f, 17.6f, 11.0f, 15.0f); curveTo(11.0f, 12.4f, 13.0f, 10.4f, 15.6f, 10.4f); close()
    }


}

/** Ícone vetorial nítido, tintado. */
@Composable
fun IosVectorIcon(
    vector: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 18.dp,
) {
    Image(
        painter = rememberVectorPainter(vector),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.size(size),
    )
}
