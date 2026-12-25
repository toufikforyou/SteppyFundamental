package dev.toufikforyou.steppyfundamental.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Txt
import dev.toufikforyou.steppyfundamental.design.Palette
import dev.toufikforyou.steppyfundamental.store.Tone

@Immutable
class Colors(private val palette: Palette) {
    val background = Color(palette.background)
    val surface = Color(palette.surface)
    val raised = Color(palette.raised)
    val border = Color(palette.border)
    val text = Color(palette.text)
    val quiet = Color(palette.quiet)
    val selected = Color(palette.selected)
    val onSelected = Color(palette.onSelected)
    val right = Color(palette.right)
    val rightSoft = Color(palette.rightSoft)
    val notYet = Color(palette.notYet)
    val notYetSoft = Color(palette.notYetSoft)
    val banner = Color(palette.banner)
    val ahead = Color(palette.ahead)
    val aheadTop = Color(palette.aheadTop)
    val aheadText = Color(palette.aheadText)
    val done = Color(palette.done)
    val doneTop = Color(palette.doneTop)
    val doneText = Color(palette.doneText)
    val code = Color(palette.code)

    fun bar(tone: Tone) = Color(Palette.bar(tone, palette))
}

object Ink {
    val dark = Color(Palette.INK)
    val paper = Color(Palette.PAPER)
    val action = Color(Palette.ACTION)
    val actionTop = Color(Palette.ACTION_TOP)
    val placed = Color(Palette.PLACED)
    val code = Color(Palette.CODE_TEXT)
    val codeLine = Color(Palette.CODE_LINE)
    val codeSlot = Color(Palette.CODE_SLOT)
    val codeMistake = Color(Palette.CODE_MISTAKE)
    val bannerQuiet = Color(Palette.BANNER_QUIET)
    val stages = Palette.stages.map(::Color)
}

object Space {
    val edge = 24.dp
    val touch = 48.dp
    val button = 56.dp
}

private val light = Colors(Palette.light)
private val dark = Colors(Palette.dark)
private val LocalColors = staticCompositionLocalOf { light }
val LocalSpeech = staticCompositionLocalOf { Speech.ENGLISH }

object Steppy {
    val colors: Colors
        @Composable @ReadOnlyComposable get() = LocalColors.current
    val speech: Speech
        @Composable @ReadOnlyComposable get() = LocalSpeech.current
}

@Composable
@ReadOnlyComposable
fun say(text: Txt): String = text.of(LocalSpeech.current)

@Composable
fun SteppyTheme(speech: Speech, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalColors provides if (isSystemInDarkTheme()) dark else light,
        LocalSpeech provides speech,
        LocalIndication provides PressIndication,
        content = content,
    )
}
