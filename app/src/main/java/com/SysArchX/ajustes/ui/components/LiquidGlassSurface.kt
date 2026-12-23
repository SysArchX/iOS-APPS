package com.SysArchX.ajustes.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.SysArchX.ajustes.R
import com.SysArchX.ajustes.ui.theme.LocalAjustesPalette
import com.SysArchX.ajustes.ui.theme.LocalIosTypography
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.GlassStyleScope
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Motor de vidro do app:
 *  - [GlassEngine.Haze]    -> Haze Glass 2.1.0 (hazeGlass/hazeSource): blur óptico em
 *                             tempo real, refração, aberração cromática, light/rim
 *                             especular e resposta a toque (escala + luz).
 *  - [GlassEngine.Backdrop] -> Kyant Backdrop 2.0.1 (drawBackdrop + lens/blur):
 *                             lente de refração real para a pílula de busca.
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
 * Superfície Liquid Glass reutilizável (padrão da suíte com.SysArchX).
 *
 * - blur óptico real do conteúdo que passa por baixo;
 * - no modo escuro eleva a luminosidade (whitePoint/ambient) em vez de um véu cinza;
 * - contorno especular simétrico de 0.6dp (branco no topo e na base);
 * - toque com redução suave de opacidade (alpha 0.55) e leve escala, sem ripple.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    layerBackdrop: LayerBackdrop? = null,
    engine: GlassEngine = GlassEngine.Haze,
    shape: RoundedCornerShape = RoundedCornerShape(percent = 50),
    tint: Color = Color.Unspecified,
    blurRadius: Dp = 22.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 14.dp,
    lineWidth: Dp = 0.6.dp,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAjustesPalette.current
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
    val resolvedTint = if (tint == Color.Unspecified) palette.glassTint else tint

    val glassStyle = remember(shape, resolvedTint, palette.dark, blurRadius) {
        val shapeToApply = shape
        val dark = palette.dark
        GlassStyle.regular.then {
            shape(shapeToApply)
            optics(GlassOptics.regular.copy(blurRadius = OpticalSizeValue.Fixed(blurRadius)))
            backgroundColor(resolvedTint)
            specularIntensity(if (dark) 0.56f else 0.68f)
            edgeShadow(Color.Black.copy(alpha = if (dark) 0.32f else 0.10f))
            ambientResponse(if (dark) 0.10f else 0.20f)
            edgeSoftness(0.6.dp)
            // Modo escuro: eleva a luminosidade do vidro (sem véu cinza opaco).
            whitePoint(if (dark) -0.08f else 0.35f)
            contrast(if (dark) 0.06f else 0.02f)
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
 * Barra superior translúcida (glass) com título central de 17sp SemiBold.
 * Se [onBack] for fornecido, mostra o botão flutuante de voltar com 40dp de altura.
 */
@Composable
fun IosGlassTopBar(
    title: String,
    hazeState: HazeState?,
    layerBackdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backLabel: String = "Ajustes",
) {
    val palette = LocalAjustesPalette.current
    val type = LocalIosTypography.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier = modifier.fillMaxWidth()) {
        LiquidGlassSurface(
            hazeState = hazeState,
            layerBackdrop = layerBackdrop,
            engine = GlassEngine.Haze,
            shape = RoundedCornerShape(0.dp),
            tint = if (palette.dark) Color.White.copy(alpha = 0.045f) else Color.White.copy(alpha = 0.72f),
            blurRadius = 26.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(topInset + 44.dp),
        ) {}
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
                    .padding(horizontal = 104.dp),
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            if (onBack != null) {
                LiquidGlassSurface(
                    hazeState = hazeState,
                    layerBackdrop = layerBackdrop,
                    engine = GlassEngine.Haze,
                    shape = RoundedCornerShape(20.dp),
                    blurRadius = 18.dp,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .height(40.dp),
                    onClick = onBack,
                ) {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .padding(start = 10.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IosAssetGlyph(R.drawable.ic_chevron_left, palette.label, size = 20.dp)
                        Spacer(Modifier.width(2.dp))
                        IosText(backLabel, type.headline, palette.label, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Utilitário interno para clarear/escurecer cores de vidro. */
internal fun Shape.toRoundedCornerShapeOrNull(): RoundedCornerShape? = this as? RoundedCornerShape
