package com.SysArchX.calculadora.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser

/** Compatibilidade com a API de vetores do Compose usada pelos ícones SF do app. */
class PathData(val nodes: List<PathNode>)

fun PathData(block: PathBuilder.() -> Unit): PathData =
    PathData(PathBuilder().apply(block).nodes)

fun PathData(pathString: String): PathData =
    PathData(PathParser().parsePathString(pathString).toNodes())

fun ImageVector.Builder.addPath(
    pathData: PathData,
    pathFillType: PathFillType = PathFillType.NonZero,
    name: String = "",
    fill: Brush? = null,
    fillAlpha: Float = 1f,
    stroke: Brush? = null,
    strokeAlpha: Float = 1f,
    strokeLineWidth: Float = 0f,
    strokeLineCap: StrokeCap = StrokeCap.Butt,
    strokeLineJoin: StrokeJoin = StrokeJoin.Miter,
    trimPathStart: Float = 0f,
    trimPathEnd: Float = 1f,
    trimPathOffset: Float = 0f,
): ImageVector.Builder = addPath(
    pathData = pathData.nodes,
    pathFillType = pathFillType,
    name = name,
    fill = fill,
    fillAlpha = fillAlpha,
    stroke = stroke,
    strokeAlpha = strokeAlpha,
    strokeLineWidth = strokeLineWidth,
    strokeLineCap = strokeLineCap,
    strokeLineJoin = strokeLineJoin,
    trimPathStart = trimPathStart,
    trimPathEnd = trimPathEnd,
    trimPathOffset = trimPathOffset,
)
