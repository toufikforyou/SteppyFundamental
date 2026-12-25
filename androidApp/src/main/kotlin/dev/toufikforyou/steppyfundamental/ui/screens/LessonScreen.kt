package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.ExerciseKind
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.progress.Progress
import dev.toufikforyou.steppyfundamental.store.LessonState
import dev.toufikforyou.steppyfundamental.store.LessonStore
import dev.toufikforyou.steppyfundamental.ui.observe
import dev.toufikforyou.steppyfundamental.ui.parts.BigButton
import dev.toufikforyou.steppyfundamental.ui.parts.ButtonLook
import dev.toufikforyou.steppyfundamental.ui.parts.CodeEditor
import dev.toufikforyou.steppyfundamental.ui.parts.CodePanel
import dev.toufikforyou.steppyfundamental.ui.parts.Footer
import dev.toufikforyou.steppyfundamental.ui.parts.PartsBar
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.StageBars
import dev.toufikforyou.steppyfundamental.ui.parts.StatusIcons
import dev.toufikforyou.steppyfundamental.ui.parts.Tests
import dev.toufikforyou.steppyfundamental.ui.parts.Verdict
import dev.toufikforyou.steppyfundamental.ui.parts.colored
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.Type
import dev.toufikforyou.steppyfundamental.ui.theme.say
import dev.toufikforyou.steppyfundamental.store.Verdict as Answer

@Composable
fun LessonScreen(store: LessonStore, onLeave: () -> Unit) {
    val state = store.observe()
    if (state.finished) {
        LessonOver(state, onLeave)
        return
    }
    Screen(header = { PartsBar(state.part, state.parts, onLeave) }, footer = { LessonFooter(state, store) }) {
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Title(state.prompt)
            if (state.part == 0 && !state.review) Text(state.idea, color = Steppy.colors.quiet)
            when (state.kind) {
                ExerciseKind.HAND -> state.hand?.let { HandBody(it) }
                ExerciseKind.PREDICT, ExerciseKind.TRACE -> Questions(state, store)
                ExerciseKind.ARRANGE -> Arranging(state, store)
                ExerciseKind.WRITE -> {
                    CodeEditor(state.source, store::edit)
                    Tests(state.tests, state.error)
                }
            }
        }
    }
}

@Composable
private fun LessonFooter(state: LessonState, store: LessonStore) {
    val keyboard = LocalSoftwareKeyboardController.current
    when (state.verdict) {
        Answer.RIGHT -> Verdict(true, say(Words.right), state.why.ifEmpty { state.hand?.frame?.note.orEmpty() }) { BigButton(say(Words.goOn), store::next) }
        Answer.WRONG -> Verdict(false, say(Words.notYet), state.why) {
            if (state.review) BigButton(say(Words.goOn), store::next, look = ButtonLook.STRONG)
            else BigButton(say(Words.tryAgain), store::retry, look = ButtonLook.STRONG)
        }
        Answer.NONE -> if (state.kind == ExerciseKind.HAND) {
            state.hand?.let { HandButtons(it, store::answerByHand) }
        } else {
            val left = state.slots - state.placed.size
            Footer {
                BigButton(
                    label = when {
                        state.kind == ExerciseKind.WRITE -> say(Words.run)
                        state.canCheck -> say(Words.check)
                        state.kind == ExerciseKind.ARRANGE -> Words.linesToGo(left, Steppy.speech)
                        else -> say(Words.pickAnswer)
                    },
                    onClick = {
                        keyboard?.hide()
                        store.check()
                    },
                    enabled = state.canCheck,
                )
            }
        }
    }
}

@Composable
private fun Questions(state: LessonState, store: LessonStore) {
    val colors = Steppy.colors
    CodePanel(state.code, marked = { it + 1 == state.line })
    if (state.question.isNotEmpty()) Text(state.question, size = 19.sp, weight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.choices.forEachIndexed { index, choice ->
            val back = when {
                !choice.chosen -> colors.surface
                state.verdict == Answer.RIGHT -> colors.right
                state.verdict == Answer.WRONG -> colors.notYet
                else -> colors.selected
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(SteppedShape)
                    .background(back)
                    .selectable(choice.chosen, enabled = state.verdict == Answer.NONE, role = Role.RadioButton) { store.choose(index) }
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) { Mono(choice.text, size = 17.sp, color = if (choice.chosen) colors.onSelected else colors.text) }
        }
    }
}

@Composable
private fun Arranging(state: LessonState, store: LessonStore) {
    Column(Modifier.fillMaxWidth().clip(SteppedShape).background(Steppy.colors.code).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(state.slots) { slot ->
            val line = state.placed.getOrNull(slot)
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(if (line != null || slot == state.placed.size) Ink.codeSlot else Ink.codeSlot.copy(alpha = 0.4f))
                    .clickable(enabled = line != null, role = Role.Button) { line?.let { store.takeBack(it.id) } }
                    .heightIn(min = 46.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) { line?.let { BasicText(colored(it.text), style = Type.code(14.sp, Ink.code)) } }
        }
    }
    Text(say(Words.tapLines), color = Steppy.colors.quiet)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.bank.forEach { line ->
            Box(
                Modifier
                    .clip(SteppedShape)
                    .background(Steppy.colors.surface)
                    .clickable(role = Role.Button) { store.place(line.id) }
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) { Mono(line.text.trim(), size = 15.sp) }
        }
    }
}

@Composable
private fun LessonOver(state: LessonState, onLeave: () -> Unit) {
    StatusIcons(dark = false)
    val speech = Steppy.speech
    Column(Modifier.fillMaxSize().background(Ink.dark).statusBarsPadding().navigationBarsPadding()) {
        StageBars(0.16f, 0.14f, listOf(Ink.stages[2]), Tik.HAPPY, on = 4, Modifier.weight(1f))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = Space.edge, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.review) {
                Title(say(Words.reviewOver), size = 38.sp, color = Ink.paper)
                Text(Words.outOf(state.rightCount, state.parts, speech), size = 20.sp, color = Ink.paper, weight = FontWeight.Bold)
                Text(say(Words.reviewGaps), size = 18.sp, color = Ink.bannerQuiet)
            } else {
                Title(Words.lessonOver(state.title, speech), size = 38.sp, color = Ink.paper)
                Text(state.idea, size = 18.sp, color = Ink.bannerQuiet)
                Text(Words.earned(Progress.LESSON_STEPS, speech) + " " + say(Words.comesBack), size = 18.sp, color = Ink.paper, weight = FontWeight.Bold)
            }
        }
        Box(Modifier.padding(horizontal = Space.edge).padding(bottom = 20.dp)) { BigButton(say(Words.backToPath), onLeave) }
    }
}
