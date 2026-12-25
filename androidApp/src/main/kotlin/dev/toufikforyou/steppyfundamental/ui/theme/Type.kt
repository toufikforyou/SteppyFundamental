package dev.toufikforyou.steppyfundamental.ui.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.R
import dev.toufikforyou.steppyfundamental.content.Speech

object Type {
    val even = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    val body = FontFamily(
        Font(R.font.anek_regular, FontWeight.Normal),
        Font(R.font.anek_medium, FontWeight.Medium),
        Font(R.font.anek_semibold, FontWeight.SemiBold),
        Font(R.font.anek_bold, FontWeight.Bold),
    )
    val display = FontFamily(Font(R.font.anek_display, FontWeight.ExtraBold))
    val mono = FontFamily(
        Font(R.font.mono_regular, FontWeight.Normal),
        Font(R.font.mono_semibold, FontWeight.SemiBold),
        Font(R.font.mono_bold, FontWeight.Bold),
    )

    fun code(size: TextUnit, color: Color, weight: FontWeight = FontWeight.Normal) =
        TextStyle(fontFamily = mono, fontSize = size, color = color, fontWeight = weight, lineHeight = 1.6.em)
}

@Composable
fun Title(text: String, modifier: Modifier = Modifier, size: TextUnit = 28.sp, color: Color = Steppy.colors.text, align: TextAlign = TextAlign.Start) {
    BasicText(
        text = text,
        modifier = modifier.semantics { heading() },
        style = TextStyle(
            fontFamily = Type.display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = size,
            lineHeight = if (Steppy.speech == Speech.BANGLA) 1.24.em else 1.12.em,
            lineHeightStyle = Type.even,
            color = color,
            textAlign = align,
        ),
    )
}

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 17.sp,
    color: Color = Steppy.colors.text,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start,
    lines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(fontFamily = Type.body, fontWeight = weight, fontSize = size, lineHeight = 1.36.em, lineHeightStyle = Type.even, color = color, textAlign = align),
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun Mono(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 15.sp,
    color: Color = Steppy.colors.text,
    weight: FontWeight = FontWeight.SemiBold,
    align: TextAlign = TextAlign.Start,
    lines: Int = Int.MAX_VALUE,
) {
    BasicText(text = text, modifier = modifier, style = Type.code(size, color, weight).copy(textAlign = align, lineHeight = 1.36.em), maxLines = lines, overflow = TextOverflow.Ellipsis)
}
