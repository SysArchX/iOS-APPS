package com.SysArchX.calculadora.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.SysArchX.calculadora.ui.theme.LocalCalculadoraPalette
import com.SysArchX.calculadora.ui.theme.LocalIosTypography
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.GlassStyleScope
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Motor de vidro do app:
 *  - [GlassEngine.Haze]     -> Haze Glass 2.1.0 (hazeGlass/hazeSource): blur óptico em
 *                              tempo real, refração, aberração cromática e brilho especular.
 *  - [GlassEngine.Backdrop] -> Kyant Backdrop 2.0.1 (drawBackdrop + lens/blur):
 *                              lente de refração real para a pílula de busca.
 */
enum class GlassEngine { Haze, Backdrop }

/** Cria o estado de captura do conteúdo rolável (Haze + Backdrop). */
@Composable
fun rememberGlassSource(): Pair<HazeState, LayerBackdrop> {
    val hazeState = rememberHazeState()
    val backdrop = rememberLayerBackdrop()
    return hazeState to backdrop
}

/** Marca o conteúdo rolável como fonte de captura para os dois motores de vidro. */
fun Modifier.glassSource(hazeState: HazeState, layerBackdrop: LayerBackdrop): Modifier =
    this
        .hazeSource(state = hazeState)
        .layerBackdrop(layerBackdrop)

/**
 * Superfície Liquid Glass cristalina (padrão da suíte com.SysArchX).
 *
 * - tint translúcido (alpha 0.35 no escuro, 0.42 no claro): vidro, não leite;
 * - blur óptico real do conteúdo que passa por baixo e lente de refração;
 * - contorno especular fino de 0.6dp;
 * - toque com redução suave de opacidade (alpha 0.55) e leve escala, sem ripple.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    layerBackdrop: LayerBackdrop? = null,
    engine: GlassEngine = GlassEngine.Haze,
    shape: Shape = RoundedCornerShape(percent = 50),
    tint: Color = Color.Unspecified,
    blurRadius: Dp = 22.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 14.dp,
    lineWidth: Dp = 0.6.dp,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalCalculadoraPalette.current
    val click = LocalClickSound.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.55f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassScale",
    )
    val resolvedTint = if (tint == Color.Unspecified) {
        if (palette.dark) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.42f)
    } else {
        tint
    }

    val glassStyle = remember(shape, resolvedTint, palette.dark, blurRadius) {
        val shapeToApply = shape
        val dark = palette.dark
        GlassStyle.regular.then {
            shape(shapeToApply as? RoundedCornerShape ?: RoundedCornerShape(percent = 50))
            optics(GlassOptics.regular.copy(blurRadius = OpticalSizeValue.Fixed(blurRadius)))
            backgroundColor(resolvedTint)
            specularIntensity(if (dark) 0.62f else 0.72f)
            edgeShadow(Color.Black.copy(alpha = if (dark) 0.30f else 0.08f))
            ambientResponse(if (dark) 0.12f else 0.22f)
            edgeSoftness(0.6.dp)
            whitePoint(if (dark) -0.06f else 0.32f)
            contrast(if (dark) 0.08f else 0.03f)
            pressed {
                scale(0.96f)
                lightingIntensity(0.9f)
            }
        }
    }

    val hazeModifier = if (engine == GlassEngine.Haze) {
        Modifier.hazeGlass(
            input = HazeInput.Backdrop(state = hazeState),
            style = glassStyle,
            interactionSource = if (onClick != null) interaction else null,
        )
    } else {
        Modifier
    }

    val backdropModifier = if (engine == GlassEngine.Backdrop && layerBackdrop != null) {
        Modifier.drawBackdrop(
            backdrop = layerBackdrop,
            shape = { shape },
            effects = {
                blur(blurRadius.toPx(), TileMode.Clamp)
                lens(
                    refractionHeight = refractionHeight.toPx(),
                    refractionAmount = refractionAmount.toPx(),
                    depthEffect = true,
                    chromaticAberration = true,
                )
            },
            highlight = null,
            shadow = null,
            onDrawSurface = { drawRect(resolvedTint) },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(backdropModifier)
            .then(hazeModifier)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                    ) {
                        click()
                        onClick()
                    }
                } else Modifier
            ),
        contentAlignment = contentAlignment,
    ) {
        content()
        // Contorno especular simétrico (0.6dp): brilho branco no topo e na base.
        Canvas(Modifier.matchParentSize()) {
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = Path().apply { addOutline(outline) }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to palette.glassRimTop,
                        0.45f to Color.Transparent,
                        1f to palette.glassRimBottom,
                    ),
                ),
                style = Stroke(width = lineWidth.toPx()),
            )
        }
    }
}

/**
 * Botão de voltar: apenas uma bolinha translúcida de 40dp com a seta centralizada.
 * Sem texto ao lado, em todas as sub-telas.
 */
@Composable
fun IosBackButton(
    onBack: () -> Unit,
    hazeState: HazeState? = null,
    layerBackdrop: LayerBackdrop? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculadoraPalette.current
    LiquidGlassSurface(
        hazeState = hazeState,
        layerBackdrop = layerBackdrop,
        engine = GlassEngine.Haze,
        shape = CircleShape,
        blurRadius = 18.dp,
        modifier = modifier.size(40.dp),
        onClick = onBack,
    ) {
        IosVectorIcon(IosVectors.ChevronLeft, palette.label, size = 18.dp)
    }
}

/**
 * Topo suave e progressivo: degradê que vai do fundo da tela até transparente,
 * com título central e a bolinha de voltar. Nada de corte seco.
 */
@Composable
fun IosGlassTopBar(
    title: String,
    hazeState: HazeState?,
    layerBackdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    @Suppress("UNUSED_PARAMETER") backLabel: String = "",
) {
    val palette = LocalCalculadoraPalette.current
    val type = LocalIosTypography.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val scrim = palette.background
    Box(modifier = modifier.fillMaxWidth()) {
        // Degradê progressivo: opaco no topo, some suavemente na base da barra.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(topInset + 64.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to scrim.copy(alpha = 0.96f),
                            0.55f to scrim.copy(alpha = 0.72f),
                            1f to scrim.copy(alpha = 0f),
                        ),
                    )
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset)
                .height(44.dp),
        ) {
            IosText(
                text = title,
                style = type.headline,
                color = palette.label,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 64.dp),
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            if (onBack != null) {
                IosBackButton(
                    onBack = onBack,
                    hazeState = hazeState,
                    layerBackdrop = layerBackdrop,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp),
                )
            }
        }
    }
}

/** Utilitário interno para clarear/escurecer cores de vidro. */
internal fun Shape.toRoundedCornerShapeOrNull(): RoundedCornerShape? = this as? RoundedCornerShape
