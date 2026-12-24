@file:Suppress("DEPRECATION")

package com.SysArchX.calculadora.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.SysArchX.calculadora.data.system.ClickSoundPlayer
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import kotlin.math.roundToInt

/** Som de clique global (UISounds/key_press_click.ogg). */
val LocalClickSound = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun rememberClickSound(): () -> Unit {
    val context = LocalContext.current.applicationContext
    val player = remember(context) { ClickSoundPlayer(context) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return remember(player) { { player.play() } }
}

/** Texto base com SF Pro e cor semântica (sem Material Text). */
@Composable
fun IosText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color, textAlign = textAlign ?: TextAlign.Start),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = true,
    )
}

/**
 * Clique padrão da suíte: sem ripple, som de clique e redução suave
 * de opacidade (alpha 0.55) com mola.
 */
fun Modifier.iosPressable(
    enabled: Boolean = true,
    pressedAlpha: Float = 0.55f,
    pressScale: Float = 1f,
    playSound: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val click = LocalClickSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedAlpha else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosPressAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosPressScale",
    )
    this
        .graphicsLayer {
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = {
                if (playSound) click()
                onClick()
            },
        )
}

/** Switch idêntico ao do iOS: trilha 51x31dp, verde #30D158, botão branco 27dp.
 *  Suporta arrasto horizontal real com o dedo e física spring.
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalCalculadoraPalette.current
    val click = LocalClickSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = remember { mutableStateOf(false) }

    val trackWidth = 51.dp
    val thumbSize = 27.dp
    val travel = trackWidth - thumbSize - 4.dp // 20dp
    val travelPx = with(androidx.compose.ui.platform.LocalDensity.current) { travel.toPx() }

    // Posição animada do polegar (0..travelPx).
    val targetOffsetPx = if (checked) travelPx else 0f
    var dragOffset by remember { mutableFloatStateOf(targetOffsetPx) }
    LaunchedEffect(checked) {
        dragOffset = targetOffsetPx
    }
    val animated by androidx.compose.animation.core.animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "switchDrag",
    )

    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.switchOn else palette.switchOffTrack,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchTrack",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.42f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchGlow",
    )

    Box(
        modifier = modifier
            .size(width = 51.dp, height = 31.dp)
            .graphicsLayer { this.alpha = if (enabled) (if (pressed) 0.92f else 1f) else 0.45f }
            .clip(RoundedCornerShape(15.5.dp))
            .background(trackColor)
            .pointerInput(enabled, travelPx) {
                detectDragGestures(
                    onDragStart = { if (enabled) haptic.value = true },
                    onDragEnd = {
                        val result = dragOffset > travelPx / 2f
                        if (result != checked) {
                            click()
                            onCheckedChange(result)
                        }
                        dragOffset = if (result) travelPx else 0f
                        haptic.value = false
                    },
                    onDragCancel = {
                        dragOffset = if (checked) travelPx else 0f
                        haptic.value = false
                    },
                ) { change, dragAmount ->
                    if (!enabled) return@detectDragGestures
                    change.consume()
                    dragOffset = (dragOffset + dragAmount.x).coerceIn(0f, travelPx)
                }
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
            ) {
                click()
                onCheckedChange(!checked)
            }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Brilho translúcido no polegar durante o toque.
        if (pressed) {
            Canvas(Modifier.size(31.dp)) {
                drawCircle(
                    color = Color.White.copy(alpha = glowAlpha),
                    radius = (thumbSize / 2 + 2.dp).toPx(),
                    center = Offset(2.dp.toPx() + animated + 13.5.dp.toPx(), 13.5.dp.toPx()),
                )
            }
        }
        Box(
            modifier = Modifier
                .offset(x = with(androidx.compose.ui.platform.LocalDensity.current) { animated.toDp() })
                .size(27.dp)
                .shadow(elevation = 2.5.dp, shape = CircleShape, clip = false)
                .background(palette.switchThumb, CircleShape),
        )
    }
}

/** Badge circular vermelho #FF3B30 (30dp) com contagem branca. */
@Composable
fun IosBadge(
    count: Int,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
) {
    val palette = LocalCalculadoraPalette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.badge),
        contentAlignment = Alignment.Center,
    ) {
        IosText(
            text = count.toString(),
            style = LocalIosTypography.current.badge,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
    }
}

/** Chevron direito das linhas. */
@Composable
fun IosChevron(modifier: Modifier = Modifier, tint: Color = LocalCalculadoraPalette.current.chevron) {
    IosGlyphChevronRight(color = tint, modifier = modifier.size(width = 8.dp, height = 13.dp))
}

/** Slider iOS custom (trilho 4dp, polegar 27dp, sem Material Slider). */
@Composable
fun IosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    activeColor: Color = LocalCalculadoraPalette.current.sliderActive,
    trackColor: Color = LocalCalculadoraPalette.current.sliderTrack,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val fraction = if (range.endInclusive > range.start) {
        ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier
            .height(44.dp)
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(range) {
                detectTapGestures { position ->
                    val f = (position.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(range.start + f * (range.endInclusive - range.start))
                    onValueChangeFinished?.invoke()
                }
            }
            .pointerInput(range) {
                detectDragGestures(
                    onDragEnd = { onValueChangeFinished?.invoke() },
                    onDragCancel = { onValueChangeFinished?.invoke() },
                ) { change, _ ->
                    change.consume()
                    val f = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(range.start + f * (range.endInclusive - range.start))
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val trackH = 4.dp.toPx()
            val radius = CornerRadius(trackH / 2f, trackH / 2f)
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = radius,
            )
            val fillW = size.width * fraction
            if (fillW > 0f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = Size(fillW.coerceAtLeast(trackH), trackH),
                    cornerRadius = radius,
                )
            }
            val thumbR = 13.5.dp.toPx()
            val cx = (size.width * fraction).coerceIn(thumbR, (size.width - thumbR).coerceAtLeast(thumbR))
            drawCircle(color = Color.Black.copy(alpha = 0.22f), radius = thumbR + 0.8.dp.toPx(), center = Offset(cx, cy + 1.4.dp.toPx()))
            drawCircle(color = Color.White, radius = thumbR, center = Offset(cx, cy))
        }
    }
}

/** Barra de progresso fina (armazenamento, bateria). */
@Composable
fun IosProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color,
    trackColor: Color = LocalCalculadoraPalette.current.sliderTrack,
    height: Dp = 8.dp,
    corner: Dp = 4.dp,
) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val cr = CornerRadius(corner.toPx(), corner.toPx())
        drawRoundRect(color = trackColor, cornerRadius = cr)
        val f = fraction.coerceIn(0f, 1f)
        if (f > 0f) {
            drawRoundRect(color = color, size = Size(size.width * f, size.height), cornerRadius = cr)
        }
    }
}

/** Controle segmentado estilo iOS (Aparência: Automático / Claro / Escuro). */
@Composable
fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    val click = LocalClickSound.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (palette.dark) Color(0xFF2C2C2E).copy(alpha = 0.85f) else Color(0xFF767680).copy(alpha = 0.14f))
            .padding(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) (if (palette.dark) Color(0xFF636366) else Color.White) else Color.Transparent)
                    .then(
                        Modifier.iosPressable(pressedAlpha = 0.55f) {
                            onSelect(index)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                IosText(
                    text = label,
                    style = if (selected) type.subheadline.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) else type.subheadline,
                    color = palette.label,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Campo de texto iOS (fundo de campo, raio 10dp). */
@Composable
fun IosTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = type.body.copy(color = palette.label),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.label),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.fieldBackground)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    IosText(placeholder, type.body, palette.secondaryLabel, maxLines = 1)
                }
                inner()
            }
        },
    )
}

/** Texto com traço fino (usado em notas de rodapé). */
@Composable
fun IosFootnote(text: String, modifier: Modifier = Modifier) {
    IosText(
        text = text,
        style = LocalIosTypography.current.footnote,
        color = LocalCalculadoraPalette.current.secondaryLabel,
        modifier = modifier.padding(horizontal = 16.dp),
    )
}

