package com.SysArchX.calculadora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.SysArchX.calculadora.data.HistoryEntry
import com.SysArchX.calculadora.ui.components.CalculadoraIcons
import com.SysArchX.calculadora.ui.components.GlassEngine
import com.SysArchX.calculadora.ui.components.IosText
import com.SysArchX.calculadora.ui.components.IosVectorIcon
import com.SysArchX.calculadora.ui.components.LiquidGlassSurface
import com.SysArchX.calculadora.ui.components.glassSource
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import com.SysArchX.calculadora.ui.components.iosPressable
import com.SysArchX.calculadora.ui.components.rememberGlassSource
import com.SysArchX.calculadora.ui.theme.CalculadoraPalette
import com.SysArchX.calculadora.ui.theme.IosTypeScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Aba inferior com o histórico ("Últimos 30 Dias"), agrupado por mês.
 */
@Composable
fun HistorySheet(
    entries: List<HistoryEntry>,
    onSelect: (HistoryEntry) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    val (hazeState, layerBackdrop) = rememberGlassSource()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .glassSource(hazeState, layerBackdrop),
    ) {
        // Scrim (toque fora fecha)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .iosPressable(pressScale = 0.98f, onClick = onDismiss),
        )
        // Aba inferior (Liquid Glass)
        LiquidGlassSurface(
            hazeState = hazeState,
            layerBackdrop = layerBackdrop,
            engine = GlassEngine.Haze,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.secondaryLabel),
                )
                IosText(
                    text = "Últimos 30 Dias",
                    style = type.title3,
                    color = palette.label,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (entries.isEmpty()) {
                    IosText(
                        text = "Nenhum histórico",
                        style = type.body,
                        color = palette.secondaryLabel,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    val format = remember { SimpleDateFormat("MMMM", Locale.forLanguageTag("pt-BR")) }
                    val grouped = LinkedHashMap<String, MutableList<HistoryEntry>>()
                    for (e in entries) {
                        val month = format.format(Date(e.timestamp))
                        grouped.getOrPut(month) { mutableListOf() }.add(e)
                    }
                    for ((month, items) in grouped) {
                        IosText(
                            text = month,
                            style = type.sectionHeader,
                            color = palette.secondaryLabel,
                            maxLines = 1,
                        )
                        for (e in items) {
                            HistoryRow(
                                entry = e,
                                onSelect = onSelect,
                                onDelete = onDelete,
                                palette = palette,
                                type = type,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    onSelect: (HistoryEntry) -> Unit,
    onDelete: (String) -> Unit,
    palette: CalculadoraPalette,
    type: IosTypeScale,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .iosPressable(pressScale = 0.98f, onClick = { onSelect(entry) }),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                IosText(
                    text = entry.expression,
                    style = type.body,
                    color = palette.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IosText(
                    text = entry.result,
                    style = type.body,
                    color = palette.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Botão de lixeira
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .iosPressable(pressScale = 0.94f, onClick = { onDelete(entry.id) }),
                contentAlignment = Alignment.Center,
            ) {
                IosVectorIcon(
                    vector = CalculadoraIcons.Trash,
                    tint = palette.secondaryLabel,
                    size = 18.dp,
                )
            }
        }
    }
}
