package com.SysArchX.calculadora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.SysArchX.calculadora.data.HistoryEntry
import com.SysArchX.calculadora.data.HistoryStore
import com.SysArchX.calculadora.data.NotesStore
import com.SysArchX.calculadora.engine.CalculatorEngine
import com.SysArchX.calculadora.engine.formatNumber
import com.SysArchX.calculadora.ui.components.CalculadoraIcons
import com.SysArchX.calculadora.ui.components.GlassEngine
import com.SysArchX.calculadora.ui.components.IosText
import com.SysArchX.calculadora.ui.components.IosVectorIcon
import com.SysArchX.calculadora.ui.components.LiquidGlassSurface
import com.SysArchX.calculadora.ui.components.rememberGlassSource
import com.SysArchX.calculadora.ui.components.iosPressable
import com.SysArchX.calculadora.ui.components.glassSource
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import com.SysArchX.calculadora.ui.theme.CalculadoraPalette
import java.math.BigDecimal

/** Modos da Calculadora (Básica, Científica, Notas de Cálculo, Conversão). */
enum class CalculadoraMode { BASIC, SCIENTIFIC, NOTAS, CONVERSOES }

private val UPPER_BG = Color(0xFF505052)
private val NUMERIC_BG = Color(0xFF2C2C2E)
private val OPERATOR_BG = Color(0xFFFF9F0A)

/** Tamanho da fonte do resultado conforme o número de dígitos (escala dinâmica). */
private fun dynamicResultStyle(base: TextStyle, text: String): TextStyle {
    val digits = text.count { it.isDigit() }
    val size = when {
        digits <= 4 -> 44.sp
        digits <= 6 -> 56.sp
        digits <= 9 -> 68.sp
        else -> 84.sp
    }
    return base.copy(fontSize = size)
}

@Composable
fun CalculadoraScreen() {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current

    val context = LocalContext.current
    val historyStore = remember { HistoryStore(context) }
    val notesStore = remember { NotesStore(context) }

    var mode by remember { mutableStateOf(CalculadoraMode.BASIC) }
    var showHistory by remember { mutableStateOf(false) }
    var showModeMenu by remember { mutableStateOf(false) }

    // Estado da calculadora
    var expr by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }
    var pendingOperator by remember { mutableStateOf("") }

    val showBackspace = current.isNotEmpty()

    val onDigit = { d: Char ->
        if (current.isEmpty()) current = d.toString() else current = current + d
    }
    val onDot = {
        if (!current.contains('.')) {
            current = if (current.isEmpty()) "0." else current + "."
        }
    }
    val onOperator = { op: String ->
        if (current.isNotEmpty()) {
            expr = expr + " " + current + " " + op
            pendingOperator = op
            current = ""
        }
    }
    val onEquals = {
        if (current.isNotEmpty()) {
            val full = expr + " " + current
            val value = CalculatorEngine.evaluateOrNull(full)
            if (value != null) {
                val formatted = formatNumber(value)
                result = formatted
                expr = full
                current = ""
                historyStore.add(full, formatted)
            }
        }
    }
    val onBackspace = {
        if (current.isNotEmpty()) current = current.dropLast(1)
        else {
            current = ""
            expr = ""
            result = null
        }
    }
    val onPlusMinus = {
        val v = CalculatorEngine.parseNumber(current)
        if (v != null) {
            current = if (current.startsWith("-")) current.substring(1) else "-" + current
        }
    }
    val onPercent = {
        val v = CalculatorEngine.parseNumber(current)
        if (v != null) current = formatNumber(v.divide(BigDecimal("100")))
    }
    val onSquare = {
        val r = CalculatorEngine.evaluateOrNull("$current ^ 2")
        if (r != null) current = formatNumber(r)
    }
    val onTenX = {
        val r = CalculatorEngine.evaluateOrNull("10 ^ $current")
        if (r != null) current = formatNumber(r)
    }

    val modeOptions = listOf(
        ModeOption("Básica", "BASIC"),
        ModeOption("Científica", "SCIENTIFIC"),
        ModeOption("Notas de Cálculo", "NOTAS"),
        ModeOption("Conversão", "CONVERSOES"),
    )

    val displayText = result ?: if (current.isEmpty()) "0" else current
    val expressionLine = if (expr.isNotEmpty()) expr else ""
    val resultStyle = dynamicResultStyle(type.headline, displayText)
    val exprStyle = type.subheadline.copy(color = palette.secondaryLabel)

    // Glass source for the floating top buttons
    val (hazeState, layerBackdrop) = rememberGlassSource()

    Box(modifier = Modifier.fillMaxSize().glassSource(hazeState, layerBackdrop)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // Display: expressão acima do resultado
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IosText(
                    text = expressionLine,
                    style = exprStyle,
                    color = palette.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IosText(
                    text = displayText,
                    style = resultStyle,
                    color = palette.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }


            when (mode) {
                CalculadoraMode.BASIC, CalculadoraMode.SCIENTIFIC -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(
                            label = if (showBackspace) null else "AC",
                            icon = if (showBackspace) CalculadoraIcons.Backspace else null,
                            background = UPPER_BG,
                            onClick = onBackspace,
                        )
                        CalcKey(
                            label = "+/-",
                            background = UPPER_BG,
                            onClick = onPlusMinus,
                        )
                        CalcKey(
                            label = "%",
                            background = UPPER_BG,
                            onClick = onPercent,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(
                            icon = CalculadoraIcons.Divide,
                            background = OPERATOR_BG,
                            onClick = { onOperator("÷") },
                            selected = pendingOperator == "÷",
                        )
                        CalcKey(
                            icon = CalculadoraIcons.Multiply,
                            background = OPERATOR_BG,
                            onClick = { onOperator("×") },
                            selected = pendingOperator == "×",
                        )
                        CalcKey(
                            icon = CalculadoraIcons.Minus,
                            background = OPERATOR_BG,
                            onClick = { onOperator("−") },
                            selected = pendingOperator == "−",
                        )
                        CalcKey(
                            icon = CalculadoraIcons.Plus,
                            background = OPERATOR_BG,
                            onClick = { onOperator("+") },
                            selected = pendingOperator == "+",
                        )
                    }
                    if (mode == CalculadoraMode.SCIENTIFIC) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CalcKey(
                                icon = CalculadoraIcons.Square,
                                background = NUMERIC_BG,
                                onClick = onSquare,
                            )
                            CalcKey(
                                icon = CalculadoraIcons.TenX,
                                background = NUMERIC_BG,
                                onClick = onTenX,
                            )
                            CalcKey(
                                label = "e",
                                background = NUMERIC_BG,
                                onClick = {
                                    CalculatorEngine.evaluateOrNull("e")?.let { current = formatNumber(it) }
                                },
                            )
                            CalcKey(
                                label = "π",
                                background = NUMERIC_BG,
                                onClick = {
                                    CalculatorEngine.evaluateOrNull("pi")?.let { current = formatNumber(it) }
                                },
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(label = "1", background = NUMERIC_BG, onClick = { onDigit('1') })
                        CalcKey(label = "2", background = NUMERIC_BG, onClick = { onDigit('2') })
                        CalcKey(label = "3", background = NUMERIC_BG, onClick = { onDigit('3') })
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(label = "4", background = NUMERIC_BG, onClick = { onDigit('4') })
                        CalcKey(label = "5", background = NUMERIC_BG, onClick = { onDigit('5') })
                        CalcKey(label = "6", background = NUMERIC_BG, onClick = { onDigit('6') })
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(label = "7", background = NUMERIC_BG, onClick = { onDigit('7') })
                        CalcKey(label = "8", background = NUMERIC_BG, onClick = { onDigit('8') })
                        CalcKey(label = "9", background = NUMERIC_BG, onClick = { onDigit('9') })
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalcKey(label = ".", background = NUMERIC_BG, onClick = onDot)
                        CalcKey(label = "0", background = NUMERIC_BG, onClick = { onDigit('0') })
                        CalcKey(
                            icon = CalculadoraIcons.Equal,
                            background = OPERATOR_BG,
                            onClick = onEquals,
                        )
                    }
                }
                CalculadoraMode.NOTAS -> {
                    NotasScreen(
                        notas = notesStore.load(),
                        onAdd = { t, x -> notesStore.add(t, x) },
                        onRemove = { id -> notesStore.remove(id) },
                    )
                }
                CalculadoraMode.CONVERSOES -> {
                    ConversorScreen()
                }
            }
        }

        // Botões flutuantes superiores
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidGlassSurface(
                hazeState = hazeState,
                layerBackdrop = layerBackdrop,
                engine = GlassEngine.Haze,
                shape = CircleShape,
                modifier = Modifier.size(40.dp),
                onClick = { showHistory = true },
            ) {
                IosVectorIcon(vector = CalculadoraIcons.History, tint = palette.label, size = 18.dp)
            }
            LiquidGlassSurface(
                hazeState = hazeState,
                layerBackdrop = layerBackdrop,
                engine = GlassEngine.Haze,
                shape = CircleShape,
                modifier = Modifier.size(40.dp),
                onClick = { showModeMenu = true },
            ) {
                IosVectorIcon(vector = CalculadoraIcons.ModeToggle, tint = palette.label, size = 18.dp)
            }
        }

        // Modo (bottom sheet)
        if (showModeMenu) {
            ModeMenuScreen(
                options = modeOptions,
                selectedIndex = modeOptions.indexOfFirst { it.id == mode.name },
                onSelect = { index ->
                    if (index < 0) {
                        showModeMenu = false
                        return@ModeMenuScreen
                    }
                    mode = when (modeOptions[index].id) {
                        "SCIENTIFIC" -> CalculadoraMode.SCIENTIFIC
                        "NOTAS" -> CalculadoraMode.NOTAS
                        "CONVERSOES" -> CalculadoraMode.CONVERSOES
                        else -> CalculadoraMode.BASIC
                    }
                    showModeMenu = false
                },
            )
        }

        // Histórico (bottom sheet)
        if (showHistory) {
            HistorySheet(
                entries = historyStore.load(),
                onSelect = { entry: HistoryEntry ->
                    expr = entry.expression
                    current = ""
                    result = entry.result
                    showHistory = false
                },
                onDelete = { id: String -> historyStore.remove(id) },
                onDismiss = { showHistory = false },
            )
        }
    }
}

@Composable
private fun RowScope.CalcKey(
    label: String? = null,
    icon: ImageVector? = null,
    background: Color,
    onClick: () -> Unit,
    selected: Boolean = false,
) {
    val type = LocalIosTypography.current
    Row(
        modifier = Modifier
            .weight(1f)
            .height(64.dp)
            .clip(CircleShape)
            .background(background)
            .iosPressable(pressScale = 0.96f, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (selected) {
            // Destaque branco quando o operador está selecionado
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
            )
        }
        if (icon != null) {
            IosVectorIcon(
                vector = icon,
                tint = Color.White,
                size = 24.dp,
            )
        } else {
            IosText(
                text = label ?: "",
                style = type.button,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}
