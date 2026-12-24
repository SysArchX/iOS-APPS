package com.SysArchX.calculadora.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.SysArchX.calculadora.engine.CalculatorEngine
import com.SysArchX.calculadora.engine.formatNumber
import com.SysArchX.calculadora.ui.components.IosSegmentedControl
import com.SysArchX.calculadora.ui.components.IosText
import com.SysArchX.calculadora.ui.components.IosTextField
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import java.math.BigDecimal
import java.math.MathContext

private val CURRENCY_OPTIONS = listOf("BRL", "USD", "EUR", "GBP", "JPY")
private val UNIT_OPTIONS = listOf("m", "cm", "km", "mi", "kg", "g", "lb", "oz")

private val CURRENCY_FACTORS = mapOf(
    "BRL" to BigDecimal("1"),
    "USD" to BigDecimal("5.5"),
    "EUR" to BigDecimal("5.0"),
    "GBP" to BigDecimal("5.5"),
    "JPY" to BigDecimal("0.0067"),
)

private val UNIT_FACTORS = mapOf(
    "m" to BigDecimal("1"),
    "cm" to BigDecimal("100"),
    "km" to BigDecimal("0.001"),
    "mi" to BigDecimal("0.000621371192237334"),
    "kg" to BigDecimal("1"),
    "g" to BigDecimal("0.001"),
    "lb" to BigDecimal("0.45359237"),
    "oz" to BigDecimal("0.03527396"),
)

/**
 * Conversor rápido de moedas e unidades.
 */
@Composable
fun ConversorScreen() {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current

    var fromIndex by remember { mutableStateOf(0) }
    var toIndex by remember { mutableStateOf(1) }
    var input by remember { mutableStateOf("") }

    val fromIsCurrency = fromIndex < CURRENCY_OPTIONS.size
    val toIsCurrency = toIndex < CURRENCY_OPTIONS.size
    val sameCategory = fromIsCurrency == toIsCurrency

    val resultText: String = if (!sameCategory || input.isEmpty()) {
        "—"
    } else {
        val v = CalculatorEngine.parseNumber(input)
        if (v == null) {
            "—"
        } else {
            val fromFactor = if (fromIsCurrency) CURRENCY_FACTORS[CURRENCY_OPTIONS[fromIndex]]!! else UNIT_FACTORS[UNIT_OPTIONS[fromIndex]]!!
            val toFactor = if (toIsCurrency) CURRENCY_FACTORS[CURRENCY_OPTIONS[toIndex]]!! else UNIT_FACTORS[UNIT_OPTIONS[toIndex]]!!
            formatNumber(v.multiply(fromFactor).divide(toFactor, MathContext(50)))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        IosText(
            text = "De",
            style = type.subheadline,
            color = palette.secondaryLabel,
            maxLines = 1,
        )
        IosSegmentedControl(
            options = CURRENCY_OPTIONS,
            selectedIndex = if (fromIsCurrency) fromIndex else 0,
            onSelect = { fromIndex = it },
        )
        IosText(
            text = "Para",
            style = type.subheadline,
            color = palette.secondaryLabel,
            maxLines = 1,
        )
        IosSegmentedControl(
            options = if (toIsCurrency) CURRENCY_OPTIONS else UNIT_OPTIONS,
            selectedIndex = if (toIsCurrency) toIndex else 0,
            onSelect = { toIndex = it },
        )
        IosTextField(
            value = input,
            onValueChange = { newValue ->
                // aceita apenas dígitos e um ponto
                val filtered = newValue.filter { it.isDigit() || it == '.' }
                val withoutMultipleDots = if (filtered.count { it == '.' } > 1) {
                    filtered.substringBeforeLast('.')
                } else filtered
                input = withoutMultipleDots
            },
            placeholder = "Valor",
        )
        IosText(
            text = "Resultado: $resultText",
            style = type.body,
            color = palette.label,
            maxLines = 1,
        )
    }
}
