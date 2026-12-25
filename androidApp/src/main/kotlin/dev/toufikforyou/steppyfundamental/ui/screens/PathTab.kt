package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.AppState
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.PathStep
import dev.toufikforyou.steppyfundamental.store.StepStatus
import dev.toufikforyou.steppyfundamental.ui.LessonRoute
import dev.toufikforyou.steppyfundamental.ui.parts.ActionCard
import dev.toufikforyou.steppyfundamental.ui.parts.BigButton
import dev.toufikforyou.steppyfundamental.ui.parts.Glyph
import dev.toufikforyou.steppyfundamental.ui.parts.IconButton
import dev.toufikforyou.steppyfundamental.ui.parts.InkButton
import dev.toufikforyou.steppyfundamental.ui.parts.LinkButton
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.TikImage
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.say

private val SlabWidth = 208.dp

@Composable
fun PathTab(app: AppStore, state: AppState, open: (Any) -> Unit) {
    Screen(
        header = {
            Column(Modifier.padding(horizontal = Space.edge)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(Words.days(state.streak, state.speech), weight = FontWeight.Bold)
                    Text(Words.steps(state.steps, state.speech), Modifier.weight(1f), color = Steppy.colors.quiet, weight = FontWeight.Bold)
                    if (state.speech == Speech.BANGLA) LinkButton("English", { app.speak(Speech.ENGLISH) })
                    else LinkButton("বাংলা", { app.speak(Speech.BANGLA) })
                }
                StageBanner(app, state)
            }
        },
        footer = {},
    ) {
        BoxWithConstraints(Modifier.padding(top = 16.dp)) {
            val room = maxWidth
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    state.path.isEmpty() -> StageNote(say(Words.beingWritten), Tik.IDLE)
                    state.path.all { it.status == StepStatus.DONE } -> StageDone(app, state)
                }
                Stairs(state.path, room, open)
            }
        }
    }
}

@Composable
private fun StageBanner(app: AppStore, state: AppState) {
    val number = state.stage.number
    val total = state.path.size
    Column(Modifier.fillMaxWidth().clip(SteppedShape).background(Steppy.colors.banner).padding(horizontal = 6.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(Icon.PREVIOUS, say(Words.previousStage), { app.showStage(number - 1) }, tint = if (number > 1) Ink.paper else Ink.codeSlot, enabled = number > 1)
            Column(Modifier.weight(1f)) {
                Title(say(state.stage.name), size = 21.sp, color = Ink.paper)
                if (total > 0) Text(Words.outOf(state.stageDone, total, state.speech), size = 15.sp, color = Ink.bannerQuiet, weight = FontWeight.SemiBold)
            }
            IconButton(Icon.NEXT, say(Words.nextStage), { app.showStage(number + 1) }, tint = if (number < state.stages.size) Ink.paper else Ink.codeSlot, enabled = number < state.stages.size)
        }
        Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(total.coerceAtLeast(1)) { Spacer(Modifier.weight(1f).height(10.dp).background(if (it < state.stageDone) Ink.stages[number - 1] else Ink.codeLine)) }
        }
    }
}

@Composable
private fun StageNote(text: String, tik: Tik) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        TikImage(tik, 96.dp)
        Text(text, Modifier.weight(1f), size = 19.sp, weight = FontWeight.SemiBold)
    }
}

@Composable
private fun StageDone(app: AppStore, state: AppState) {
    StageNote(say(Words.stageDone), Tik.HAPPY)
    if (state.stage.number < state.stages.size) BigButton(say(Words.nextStage), { app.showStage(state.stage.number + 1) })
}

@Composable
private fun Stairs(path: List<PathStep>, room: Dp, open: (Any) -> Unit) {
    val rise = if (path.size > 1) (room - SlabWidth) / (path.size - 1) else 0.dp
    val current = path.indexOfFirst { it.status == StepStatus.CURRENT }
    path.indices.reversed().forEach { index ->
        val step = path[index]
        val left = rise * index
        when {
            index == current -> CurrentStep(step, withTik = index == path.lastIndex, open)
            index == current + 1 && current >= 0 -> Box(Modifier.fillMaxWidth().height(62.dp)) {
                val onRight = left < (room - SlabWidth) / 2 + 1.dp
                TikImage(Tik.IDLE, 72.dp, Modifier.align(if (onRight) Alignment.BottomEnd else Alignment.BottomStart).offset(y = 12.dp))
                Slab(step, Modifier.offset(x = left), open)
            }
            else -> Slab(step, Modifier.offset(x = left), open)
        }
    }
}

@Composable
private fun Slab(step: PathStep, modifier: Modifier, open: (Any) -> Unit) {
    val colors = Steppy.colors
    val done = step.status == StepStatus.DONE
    val front = if (done) colors.doneText else colors.aheadText
    Column(
        modifier
            .width(SlabWidth)
            .clip(SteppedShape)
            .background(if (done) colors.done else colors.ahead)
            .clickable(role = Role.Button) { open(LessonRoute(step.lesson.id)) },
    ) {
        Spacer(Modifier.fillMaxWidth().height(8.dp).background(if (done) colors.doneTop else colors.aheadTop))
        Row(Modifier.heightIn(min = 50.dp).padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(say(step.lesson.title), Modifier.weight(1f), color = front, weight = FontWeight.Bold)
            if (done) Glyph(Icon.TICK, front, weight = 3.4f)
        }
    }
}

@Composable
private fun CurrentStep(step: PathStep, withTik: Boolean, open: (Any) -> Unit) {
    val view = remember(step.lesson.id) { BringIntoViewRequester() }
    LaunchedEffect(step.lesson.id) { view.bringIntoView() }
    if (withTik) Box(Modifier.fillMaxWidth().height(58.dp)) { TikImage(Tik.IDLE, 72.dp, Modifier.align(Alignment.BottomEnd).offset(y = 12.dp)) }
    ActionCard(Modifier.bringIntoViewRequester(view)) {
        Title(say(step.lesson.title), size = 30.sp, color = Ink.dark)
        Text(say(step.lesson.summary), Modifier.padding(top = 4.dp, bottom = 18.dp), color = Ink.dark)
        InkButton(Words.startParts(step.lesson.exercises.size, Steppy.speech), { open(LessonRoute(step.lesson.id)) })
    }
}
