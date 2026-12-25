package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Logo
import dev.toufikforyou.steppyfundamental.design.PixelArt
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.say
import kotlin.math.floor

@Composable
fun Glyph(icon: Icon, tint: Color, modifier: Modifier = Modifier, size: Dp = 26.dp, fill: Color? = null, weight: Float = 2.6f) {
    val path = remember(icon) {
        Path().apply {
            icon.lines.forEach { line ->
                line.dots.forEachIndexed { index, dot -> if (index == 0) moveTo(dot.x, dot.y) else lineTo(dot.x, dot.y) }
                if (line.closed) close()
            }
        }
    }
    Canvas(modifier.size(size)) {
        scale(this.size.width / Icon.SIZE, pivot = Offset.Zero) {
            if (icon.solid) drawPath(path, tint)
            else {
                fill?.let { drawPath(path, it) }
                drawPath(path, tint, style = Stroke(weight))
            }
        }
    }
}

@Composable
fun TikImage(tik: Tik, width: Dp, modifier: Modifier = Modifier) = PixelImage(tik, say(Words.tik), width, modifier)

@Composable
fun LogoImage(width: Dp, modifier: Modifier = Modifier) = PixelImage(Logo, say(Words.logo), width, modifier)

@Composable
private fun PixelImage(art: PixelArt, label: String, width: Dp, modifier: Modifier) {
    Canvas(modifier.width(width).aspectRatio(art.columns.toFloat() / art.rows).semantics { contentDescription = label }) {
        val pixel = floor(size.width / art.columns).coerceAtLeast(1f)
        val left = floor((size.width - pixel * art.columns) / 2)
        val top = size.height - pixel * art.rows
        art.pixels.forEach { drawRect(Color(it.color), Offset(left + it.x * pixel, top + it.y * pixel), Size(it.width * pixel, pixel)) }
    }
}

@Composable
fun Meter(filled: Int, count: Int, label: String, modifier: Modifier = Modifier, on: Color = Steppy.colors.text, off: Color = Steppy.colors.border) {
    Canvas(modifier.size(width = 11.dp * count, height = 8.dp * count).semantics { contentDescription = label }) {
        repeat(count) { index ->
            val tall = 8.dp.toPx() * (index + 1)
            drawRect(if (index < filled) on else off, Offset(11.dp.toPx() * index, size.height - tall), Size(9.dp.toPx(), tall))
        }
    }
}
