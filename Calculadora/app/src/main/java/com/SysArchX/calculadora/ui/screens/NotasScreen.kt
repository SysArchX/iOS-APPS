package com.SysArchX.calculadora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.SysArchX.calculadora.data.Nota
import com.SysArchX.calculadora.ui.components.CalculadoraIcons
import com.SysArchX.calculadora.ui.components.IosText
import com.SysArchX.calculadora.ui.components.IosTextField
import com.SysArchX.calculadora.ui.components.IosVectorIcon
import com.SysArchX.calculadora.ui.components.iosPressable
import com.SysArchX.calculadora.ui.theme.CalculadoraPalette
import com.SysArchX.calculadora.ui.theme.IosTypeScale
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Notas do modo "Notas de Cálculo".
 */
@Composable
fun NotasScreen(
    notas: List<Nota>,
    onAdd: (String, String) -> Unit,
    onRemove: (String) -> Unit,
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        IosText(
            text = "Notas de Cálculo",
            style = type.title3,
            color = palette.label,
            maxLines = 1,
        )
        IosTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = "Nova nota",
        )
        AdicionarButton(
            enabled = draft.isNotBlank(),
            onClick = { if (draft.isNotBlank()) onAdd(draft, draft) },
        )
        notas.forEach { nota ->
            NotaRow(
                nota = nota,
                onRemove = { onRemove(nota.id) },
                palette = palette,
                type = type,
            )
        }
    }
}

@Composable
private fun AdicionarButton(enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    Row(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.iconBox)
            .iosPressable(enabled = enabled, pressScale = 0.96f, onClick = onClick),
    ) {
        IosText(
            text = "Adicionar",
            style = type.button,
            color = palette.label,
            maxLines = 1,
        )
    }
}

@Composable
private fun NotaRow(
    nota: Nota,
    onRemove: (String) -> Unit,
    palette: CalculadoraPalette,
    type: IosTypeScale,
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.iconBox),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            IosText(
                text = nota.title,
                style = type.body,
                color = palette.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IosText(
                text = nota.text,
                style = type.footnote,
                color = palette.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IosText(
                text = dateFormat.format(Date(nota.timestamp)),
                style = type.caption,
                color = palette.secondaryLabel,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .iosPressable(pressScale = 0.94f, onClick = { onRemove(nota.id) }),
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
