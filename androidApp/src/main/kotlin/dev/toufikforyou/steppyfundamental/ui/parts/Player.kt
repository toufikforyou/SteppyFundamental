package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.store.PlayerState
import dev.toufikforyou.steppyfundamental.store.PlayerStore
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.say
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private const val STEP_TIME = 700L

@Composable
fun PlayerBody(state: PlayerState, store: PlayerStore) {
    LaunchedEffect(state.playing) {
        while (state.playing) {
            delay(STEP_TIME)
            store.tick()
        }
    }
    val frame = state.frame
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BoardView(frame)
        Text(frame.note, Modifier.heightIn(min = 48.dp).semantics { liveRegion = LiveRegionMode.Polite }, size = 18.sp, weight = FontWeight.SemiBold)
        Variables(frame.variables)
        if (state.languages.size > 1) Chips(state.languages, state.language, { it }, store::show, edge = 0.dp)
        CodePanel(state.code, marked = state::highlighted)
        Inputs(state, store)
    }
}

@Composable
private fun Inputs(state: PlayerState, store: PlayerStore) {
    val inputs = state.inputs.filter { it.editable }
    if (inputs.isEmpty()) return
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(say(Words.yourNumbers), weight = FontWeight.Bold)
        inputs.forEach { input ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Mono(input.name, color = Steppy.colors.quiet)
                SearchBox(input.value, input.name, { store.edit(input.name, it) }, code = true)
            }
        }
        if (state.inputError) Text(say(Words.badInput), size = 16.sp, color = Steppy.colors.notYet, weight = FontWeight.SemiBold)
    }
}

@Composable
fun PlayerControls(state: PlayerState, store: PlayerStore) {
    Scrubber(state.index, state.last, store::seek)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StepButton(Icon.STEP_BACK, say(Words.stepBack), store::back, enabled = state.index > 0)
        BigButton(
            label = say(if (state.playing) Words.pause else if (state.index == state.last) Words.playAgain else Words.play),
            onClick = store::toggle,
            modifier = Modifier.weight(1f),
        )
        StepButton(Icon.STEP_FORWARD, say(Words.stepForward), store::next, enabled = state.index < state.last)
    }
}

@Composable
fun Scrubber(index: Int, last: Int, onSeek: (Int) -> Unit) {
    val label = say(Words.step)
    val colors = Steppy.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier
                .weight(1f)
                .height(44.dp)
                .semantics {
                    contentDescription = label
                    progressBarRangeInfo = ProgressBarRangeInfo(index.toFloat(), 0f..last.toFloat(), (last - 1).coerceAtLeast(0))
                    setProgress { onSeek(it.roundToInt()); true }
                }
                .pointerInput(last) {
                    fun seek(x: Float) = onSeek((x / size.width * last).roundToInt())
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        seek(down.position.x)
                        horizontalDrag(down.id) { change ->
                            change.consume()
                            seek(change.position.x)
                        }
                    }
                },
        ) {
            val thumb = 20.dp.toPx()
            val bar = 8.dp.toPx()
            val middle = (size.height - bar) / 2
            val at = (size.width - thumb) * if (last == 0) 0f else index.toFloat() / last
            drawRect(colors.raised, Offset(0f, middle), Size(size.width, bar))
            drawRect(colors.selected, Offset(0f, middle), Size(at + thumb / 2, bar))
            drawRect(colors.selected, Offset(at, (size.height - thumb * 1.3f) / 2), Size(thumb, thumb * 1.3f))
        }
        Text(Words.outOf(index + 1, last + 1, Steppy.speech), size = 15.sp, color = colors.quiet, weight = FontWeight.SemiBold)
    }
}
