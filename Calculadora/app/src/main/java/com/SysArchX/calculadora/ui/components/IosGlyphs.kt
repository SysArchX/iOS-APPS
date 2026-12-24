package com.SysArchX.calculadora.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.SysArchX.calculadora.ui.theme.IosBlue
import com.SysArchX.calculadora.ui.theme.IosGreen
import com.SysArchX.calculadora.ui.theme.IosOrange
import com.SysArchX.calculadora.ui.theme.IosPink
import com.SysArchX.calculadora.ui.theme.IosPurple
import com.SysArchX.calculadora.ui.theme.IosTeal
import com.SysArchX.calculadora.ui.theme.IosYellow

/*
 * Glifos desenhados em Canvas (Path próprio) para os símbolos que não existem
 * no pacote oficial de PNGs da Apple (bluetooth, avião, lupa, microfone,
 * chevron direito, alto-falante, aparência, central de controle, apps, Siri,
 * Game Center, relógio). Nenhum ícone do Material Icons é usado.
 *
 * Todos trabalham numa grade virtual 24x24, escalada pelo tamanho do modifier.
 */

private inline fun DrawScope.glyph24(block: DrawScope.(Float) -> Unit) {
    val s = size.minDimension / 24f
    scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
        block(s)
    }
}

private fun DrawScope.strokeRound(path: Path, color: Color, width: Float) {
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/** Rune clássica do Bluetooth (traço). */
@Composable
fun IosGlyphBluetooth(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val path = Path().apply {
                moveTo(6.5f, 6.8f)
                lineTo(17.5f, 17.2f)
                lineTo(12f, 22.4f)
                lineTo(12f, 1.6f)
                lineTo(17.5f, 6.8f)
                lineTo(6.5f, 17.2f)
            }
            strokeRound(path, color, 2.2f)
        }
    }
}

/** Silhueta de avião inclinada 45° (Modo Avião). */
@Composable
fun IosGlyphAirplane(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val path = Path().apply {
                moveTo(12f, 1.2f)
                cubicTo(12.9f, 1.2f, 13.4f, 2.3f, 13.4f, 3.6f)
                lineTo(13.4f, 8.4f)
                lineTo(21.8f, 13.5f)
                lineTo(21.8f, 15.6f)
                lineTo(13.4f, 12.9f)
                lineTo(13.4f, 18.4f)
                lineTo(16.4f, 20.4f)
                lineTo(16.4f, 22f)
                lineTo(12f, 20.7f)
                lineTo(7.6f, 22f)
                lineTo(7.6f, 20.4f)
                lineTo(10.6f, 18.4f)
                lineTo(10.6f, 12.9f)
                lineTo(2.2f, 15.6f)
                lineTo(2.2f, 13.5f)
                lineTo(10.6f, 8.4f)
                lineTo(10.6f, 3.6f)
                cubicTo(10.6f, 2.3f, 11.1f, 1.2f, 12f, 1.2f)
                close()
            }
            rotate(degrees = 42f, pivot = Offset(12f, 12f)) {
                drawPath(path, color)
            }
        }
    }
}

/** Lupa de busca. */
@Composable
fun IosGlyphSearch(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawCircle(
                color = color,
                radius = 6.4f,
                center = Offset(10.2f, 10.2f),
                style = Stroke(width = 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawLine(
                color = color,
                start = Offset(15f, 15f),
                end = Offset(21f, 21f),
                strokeWidth = 2.7f,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Microfone do campo de busca. */
@Composable
fun IosGlyphMic(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawRoundRect(
                color = color,
                topLeft = Offset(8.7f, 2f),
                size = Size(6.6f, 11.2f),
                cornerRadius = CornerRadius(3.3f, 3.3f),
            )
            val arc = Path().apply {
                moveTo(4.9f, 11.4f)
                lineTo(4.9f, 12.4f)
                cubicTo(4.9f, 16.4f, 8f, 19.4f, 12f, 19.4f)
                cubicTo(16f, 19.4f, 19.1f, 16.4f, 19.1f, 12.4f)
                lineTo(19.1f, 11.4f)
            }
            strokeRound(arc, color, 2.2f)
            drawLine(color, Offset(12f, 19.4f), Offset(12f, 22f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }
}

/** Chevron direito (usado em todas as linhas). */
@Composable
fun IosGlyphChevronRight(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val path = Path().apply {
                moveTo(8.6f, 4.6f)
                lineTo(16.2f, 12f)
                lineTo(8.6f, 19.4f)
            }
            strokeRound(path, color, 3f)
        }
    }
}

/** Alto-falante com ondas (Resposta Tátil e Som). */
@Composable
fun IosGlyphSpeaker(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val body = Path().apply {
                moveTo(2.6f, 9.1f)
                lineTo(6.4f, 9.1f)
                lineTo(11.3f, 4.5f)
                cubicTo(11.6f, 4.2f, 12.2f, 4.4f, 12.2f, 4.9f)
                lineTo(12.2f, 19.1f)
                cubicTo(12.2f, 19.6f, 11.6f, 19.8f, 11.3f, 19.5f)
                lineTo(6.4f, 14.9f)
                lineTo(2.6f, 14.9f)
                close()
            }
            drawPath(body, color)
            drawArc(
                color = color,
                startAngle = -52f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(11.2f - 4.6f, 12f - 4.6f),
                size = Size(9.2f, 9.2f),
                style = Stroke(width = 1.9f, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(11.2f - 8.2f, 12f - 8.2f),
                size = Size(16.4f, 16.4f),
                style = Stroke(width = 1.9f, cap = StrokeCap.Round),
            )
        }
    }
}

/** Aparência: círculo com metade esquerda preenchida. */
@Composable
fun IosGlyphAppearance(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawCircle(
                color = color,
                radius = 9f,
                center = Offset(12f, 12f),
                style = Stroke(width = 1.9f),
            )
            drawArc(
                color = color,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(3f, 3f),
                size = Size(18f, 18f),
            )
        }
    }
}

/** Central de Controle: dois trilhos com botões. */
@Composable
fun IosGlyphControlCenter(color: Color, boxColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawRoundRect(
                color = color,
                topLeft = Offset(2.2f, 3.8f),
                size = Size(19.6f, 7.2f),
                cornerRadius = CornerRadius(3.6f, 3.6f),
            )
            drawCircle(color = boxColor, radius = 2.4f, center = Offset(16.8f, 7.4f))
            drawRoundRect(
                color = color,
                topLeft = Offset(2.2f, 13f),
                size = Size(19.6f, 7.2f),
                cornerRadius = CornerRadius(3.6f, 3.6f),
            )
            drawCircle(color = boxColor, radius = 2.4f, center = Offset(7.2f, 16.6f))
        }
    }
}

/** Grade 3x3 colorida (ícone Apps). */
@Composable
fun IosGlyphAppsGrid(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val colors = listOf(
                Color(0xFFFF3B30), IosOrange, IosYellow,
                IosGreen, IosTeal, IosBlue,
                Color(0xFF5856D6), IosPurple, IosPink,
            )
            val cell = 5.2f
            val gap = 1.9f
            val origin = 2.3f
            var index = 0
            for (row in 0..2) {
                for (col in 0..2) {
                    drawRoundRect(
                        color = colors[index++],
                        topLeft = Offset(origin + col * (cell + gap), origin + row * (cell + gap)),
                        size = Size(cell, cell),
                        cornerRadius = CornerRadius(1.6f, 1.6f),
                    )
                }
            }
        }
    }
}

/** Orbe multicolor da Siri. */
@Composable
fun IosGlyphSiriOrb(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            val colors = listOf(
                IosPink, IosPurple, Color(0xFF5856D6), IosBlue,
                IosTeal, IosGreen, IosYellow, IosOrange, IosPink,
            )
            drawCircle(
                brush = Brush.sweepGradient(colors = colors, center = Offset(12f, 12f)),
                radius = 9.6f,
                center = Offset(12f, 12f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(9.5f, 8.5f),
                    radius = 9f,
                ),
                radius = 9.6f,
                center = Offset(12f, 12f),
            )
        }
    }
}

/** Game Center: orbes sobrepostos em gradiente. */
@Composable
fun IosGlyphGameCenter(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF375F), IosPurple),
                    center = Offset(9f, 8.5f),
                    radius = 7f,
                ),
                radius = 5.3f,
                center = Offset(9f, 9.2f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(IosTeal, IosBlue),
                    center = Offset(15.5f, 9.5f),
                    radius = 6.5f,
                ),
                radius = 4.9f,
                center = Offset(15.2f, 10.2f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(IosYellow, IosOrange),
                    center = Offset(11.5f, 14.5f),
                    radius = 6.5f,
                ),
                radius = 5.2f,
                center = Offset(11.7f, 15.2f),
            )
        }
    }
}

/** Relógio (Data e Hora / Atualização). */
@Composable
fun IosGlyphClock(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawCircle(
                color = color,
                radius = 9f,
                center = Offset(12f, 12f),
                style = Stroke(width = 1.9f),
            )
            drawLine(color, Offset(12f, 6.6f), Offset(12f, 12f), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(color, Offset(12f, 12f), Offset(15.8f, 14.2f), strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }
}

/** "x" limpar busca. */
@Composable
fun IosGlyphClear(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawLine(color, Offset(6.5f, 6.5f), Offset(17.5f, 17.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(color, Offset(17.5f, 6.5f), Offset(6.5f, 17.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
    }
}

/** Sol pequeno (rótulos do slider de brilho). */
@Composable
fun IosGlyphSun(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        glyph24 {
            drawCircle(color = color, radius = 4.2f, center = Offset(12f, 12f))
            for (i in 0 until 8) {
                val angle = Math.toRadians((i * 45).toDouble())
                val cos = kotlin.math.cos(angle).toFloat()
                val sin = kotlin.math.sin(angle).toFloat()
                drawLine(
                    color = color,
                    start = Offset(12f + cos * 7f, 12f + sin * 7f),
                    end = Offset(12f + cos * 10f, 12f + sin * 10f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
