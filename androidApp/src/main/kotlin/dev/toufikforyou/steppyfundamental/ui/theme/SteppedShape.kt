package dev.toufikforyou.steppyfundamental.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

object SteppedShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val step = with(density) { 4.dp.toPx() }
        val right = size.width
        val bottom = size.height
        val points = listOf(
            0f to 2 * step, step to 2 * step, step to step, 2 * step to step, 2 * step to 0f,
            right - 2 * step to 0f, right - 2 * step to step, right - step to step, right - step to 2 * step, right to 2 * step,
            right to bottom - 2 * step, right - step to bottom - 2 * step, right - step to bottom - step, right - 2 * step to bottom - step, right - 2 * step to bottom,
            2 * step to bottom, 2 * step to bottom - step, step to bottom - step, step to bottom - 2 * step, 0f to bottom - 2 * step,
        )
        val path = Path().apply {
            moveTo(points.first().first, points.first().second)
            points.drop(1).forEach { (x, y) -> lineTo(x, y) }
            close()
        }
        return Outline.Generic(path)
    }
}
