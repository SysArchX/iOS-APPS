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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.SysArchX.calculadora.ui.components.GlassEngine
import com.SysArchX.calculadora.ui.components.IosText
import com.SysArchX.calculadora.ui.components.LiquidGlassSurface
import com.SysArchX.calculadora.ui.components.rememberGlassSource
import com.SysArchX.calculadora.ui.components.glassSource
import com.SysArchX.calculadora.ui.theme.CalculadoraPalette
import com.SysArchX.calculadora.ui.theme.IosTypeScale
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import com.SysArchX.calculadora.ui.components.iosPressable

/** Opção do menu de modos. */
data class ModeOption(val label: String, val id: String)

/**
 * Menu de modos (bottom sheet): Básica, Científica, Notas de Cálculo, Conversão.
 */
@Composable
fun ModeMenuScreen(
    options: List<ModeOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    val (hazeState, layerBackdrop) = rememberGlassSource()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .glassSource(hazeState, layerBackdrop),
    ) {
        // Escurecimento de fundo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f)),
        )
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
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.secondaryLabel),
                )
                IosText(
                    text = "Modo",
                    style = type.title3,
                    color = palette.label,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 8.dp),
                )
                for ((index, option) in options.withIndex()) {
                    ModeRow(
                        option = option,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                        palette = palette,
                        type = type,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeRow(
    option: ModeOption,
    selected: Boolean,
    onClick: () -> Unit,
    palette: CalculadoraPalette,
    type: IosTypeScale,
) {
    val bg = if (selected) palette.iconBox else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .iosPressable(pressScale = 0.96f, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosText(
            text = option.label,
            style = if (selected) type.headline else type.body,
            color = if (selected) palette.label else palette.secondaryLabel,
            maxLines = 1,
        )
    }
}
