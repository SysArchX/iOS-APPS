package com.SysArchX.calculadora.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/*
 * Glifos vetoriais (ImageVector, traço 1.7) para os ícones da Calculadora.
 * Desenhados na grade 24x24 com proporções dos SF Symbols.
 */

private fun calcIcon(name: String, pathData: String, width: Float = 1.7f): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathData(pathData),
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

object CalculadoraIcons {

    val Plus = calcIcon("plus", "M12,4.5 L12,19.5 M4.5,12 L19.5,12")
    val Minus = calcIcon("minus", "M5,12 L19,12")
    val Divide = calcIcon("divide", "M5,19 L19,5 M8.0,5.8 C9.2,5.8 10.2,6.8 10.2,8.0 C10.2,9.2 9.2,10.2 8.0,10.2 C6.8,10.2 5.8,9.2 5.8,8.0 C5.8,6.8 6.8,5.8 8.0,5.8 Z M16.0,13.8 C17.2,13.8 18.2,14.8 18.2,16.0 C18.2,17.2 17.2,18.2 16.0,18.2 C14.8,18.2 13.8,17.2 13.8,16.0 C13.8,14.8 14.8,13.8 16.0,13.8 Z")
    val Multiply = calcIcon("multiply", "M4,4 L20,20 M4,20 L20,4")
    val Equal = calcIcon("equal", "M5,9 L19,9 M5,15 L19,15")
    val Percent = calcIcon("percent", "M6,18 L18,6 M10.0,7.8 C11.2,7.8 12.2,8.8 12.2,10.0 C12.2,11.2 11.2,12.2 10.0,12.2 C8.8,12.2 7.8,11.2 7.8,10.0 C7.8,8.8 8.8,7.8 10.0,7.8 Z")
    val Backspace = calcIcon("backspace", "M20,12 L10,12 M10,8 L10,16")
    val History = calcIcon("history", "M12.0,4.0 C16.4,4.0 20.0,7.6 20.0,12.0 C20.0,16.4 16.4,20.0 12.0,20.0 C7.6,20.0 4.0,16.4 4.0,12.0 C4.0,7.6 7.6,4.0 12.0,4.0 Z M12,12 L12,5")
    val Square = calcIcon("square", "M7,7 L17,7 L17,17 L7,17 Z M9,9 L15,15 M9,15 L15,9")
    val Power = calcIcon("power", "M8,18 L12,6 L16,18 M10,14 L12,10 L14,14")
    val TenX = calcIcon("tenx", "M6,18 L18,6 M6,18 L6,14 M18,6 L18,14")
    val Converter = calcIcon("converter", "M4,9 L12,9 M12,9 L16,5.5 M16,9 L12,12.5 M12,9 L4,9 M4,15 L12,15 M12,15 L16,20.5 M16,15 L12,8.5 M12,15 L4,15")
    val ModeToggle = calcIcon("modetoggle", "M12,4 L12,9 M12,4 L8,7 M12,4 L16,7 M12,17 L12,12 M12,17 L8,14 M12,17 L16,14")
    val Trash = calcIcon("trash", "M4,10 L20,10 M4,8 L4,6 M20,8 L20,6 M6,21 L18,21 M6,17 L18,17 M8,17 L8,13 L16,13 L16,17")
}
