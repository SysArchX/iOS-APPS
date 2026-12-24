package com.SysArchX.calculadora.engine

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Formata números no padrão brasileiro: ponto para milhar, vírgula para decimal.
 * Ex.: 1234.5 -> "1.234,5"; 14 -> "14"; 0.5 -> "0,5".
 */
fun formatNumber(value: BigDecimal): String {
    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"))
    val df = DecimalFormat("#,##0.###", symbols)
    return df.format(value)
}
