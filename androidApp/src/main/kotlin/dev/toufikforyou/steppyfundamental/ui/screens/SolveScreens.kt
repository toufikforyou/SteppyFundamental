package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Problem
import dev.toufikforyou.steppyfundamental.content.Source
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.AppState
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.CodeStore
import dev.toufikforyou.steppyfundamental.store.PlayerStore
import dev.toufikforyou.steppyfundamental.store.ReplayStore
import dev.toufikforyou.steppyfundamental.store.SyncStatus
import dev.toufikforyou.steppyfundamental.store.Variable
import dev.toufikforyou.steppyfundamental.ui.CodeRoute
import dev.toufikforyou.steppyfundamental.ui.ProblemRoute
import dev.toufikforyou.steppyfundamental.ui.WatchRoute
import dev.toufikforyou.steppyfundamental.ui.keep
import dev.toufikforyou.steppyfundamental.ui.observe
import dev.toufikforyou.steppyfundamental.ui.parts.ActionCard
import dev.toufikforyou.steppyfundamental.ui.parts.Bars
import dev.toufikforyou.steppyfundamental.ui.parts.BigButton
import dev.toufikforyou.steppyfundamental.ui.parts.BoardView
import dev.toufikforyou.steppyfundamental.ui.parts.ButtonLook
import dev.toufikforyou.steppyfundamental.ui.parts.Card
import dev.toufikforyou.steppyfundamental.ui.parts.Chips
import dev.toufikforyou.steppyfundamental.ui.parts.CodeEditor
import dev.toufikforyou.steppyfundamental.ui.parts.CodePanel
import dev.toufikforyou.steppyfundamental.ui.parts.Footer
import dev.toufikforyou.steppyfundamental.ui.parts.InkButton
import dev.toufikforyou.steppyfundamental.ui.parts.LinkButton
import dev.toufikforyou.steppyfundamental.ui.parts.PlayerBody
import dev.toufikforyou.steppyfundamental.ui.parts.PlayerControls
import dev.toufikforyou.steppyfundamental.ui.parts.Rule
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.Scrubber
import dev.toufikforyou.steppyfundamental.ui.parts.SearchBox
import dev.toufikforyou.steppyfundamental.ui.parts.StepButton
import dev.toufikforyou.steppyfundamental.ui.parts.Tests
import dev.toufikforyou.steppyfundamental.ui.parts.TikSays
import dev.toufikforyou.steppyfundamental.ui.parts.TopBar
import dev.toufikforyou.steppyfundamental.ui.parts.Variables
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.say

@Composable
fun SolveTab(app: AppStore, state: AppState, open: (Any) -> Unit) {
    var source by rememberSaveable { mutableStateOf<Source?>(null) }
    val own = app.problems.filterNot { it.linked }
    val next = own.firstOrNull { it.id !in state.solved }
    val speech = state.speech
    Screen(header = { Title(say(Words.solve), Modifier.padding(horizontal = Space.edge).padding(top = 16.dp, bottom = 12.dp), size = 34.sp) }, footer = {}) {
        ActionCard {
            Row(Modifier.padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Title(say(Words.ownProblems), Modifier.weight(1f), size = 24.sp, color = Ink.dark)
                Text(Words.outOf(own.count { it.id in state.solved }, own.size, speech), size = 16.sp, color = Ink.dark, weight = FontWeight.Bold)
            }
            if (next != null) InkButton(Words.nextProblem(say(next.name), speech), { open(ProblemRoute(next.id)) })
            else Text(say(Words.allSolved), color = Ink.dark, weight = FontWeight.Bold)
        }
        Chips(listOf<Source?>(null) + Source.entries, source, { it?.label ?: Words.all.of(speech) }, { source = it }, Modifier.padding(top = 16.dp, bottom = 4.dp), edge = 0.dp)
        app.problems.filter { source == null || it.source == source }.forEach { problem ->
            ProblemRow(problem, problem.id in state.solved) { open(ProblemRoute(problem.id)) }
        }
    }
}

@Composable
private fun ProblemRow(problem: Problem, solved: Boolean, onOpen: () -> Unit) {
    val place = if (problem.linked) "${problem.source.label}, " else ""
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).heightIn(min = 68.dp).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(say(problem.name), size = 18.sp, weight = FontWeight.Bold)
            Text("$place${say(problem.topic)}, ${say(problem.level)}", size = 15.sp, color = Steppy.colors.quiet)
        }
        if (solved) Text(say(Words.solved), size = 15.sp, color = Steppy.colors.right, weight = FontWeight.Bold)
    }
    Rule()
}

@Composable
fun ProblemScreen(app: AppStore, problem: Problem, open: (Any) -> Unit, onBack: () -> Unit) {
    var hint by rememberSaveable { mutableStateOf(false) }
    Screen(
        header = { TopBar(say(problem.name), onBack, say(problem.level)) },
        footer = {
            Footer {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigButton(say(Words.watchIdea), { open(WatchRoute(problem.id)) }, Modifier.weight(1f), ButtonLook.SOFT)
                    BigButton(say(Words.writeCode), { open(CodeRoute(problem.id)) }, Modifier.weight(1f))
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(say(problem.statement), size = 18.sp)
            if (problem.window > 0) WindowTry(app, problem) else Examples(problem)
            if (hint) Card(Steppy.colors.surface, Modifier.fillMaxWidth()) { Text(say(problem.hint), weight = FontWeight.SemiBold) }
            else LinkButton(say(Words.hint), { hint = true })
        }
    }
}

@Composable
private fun WindowTry(app: AppStore, problem: Problem) {
    val store = keep("window") { app.window(problem.id) }
    val state = store.observe()
    Text(Words.tapWindow(state.size, Steppy.speech), weight = FontWeight.Bold)
    Bars(state.cells, 200.dp, onPick = store::pick)
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Mono(state.sum, size = 26.sp)
        Text(state.note, color = Steppy.colors.quiet)
    }
}

@Composable
private fun Examples(problem: Problem) {
    Text(say(Words.example), weight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        problem.cases.take(2).forEach { case ->
            Column(Modifier.fillMaxWidth().background(Steppy.colors.surface).padding(14.dp)) {
                Mono(case.args)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(say(Words.gives), size = 15.sp, color = Steppy.colors.quiet)
                    Mono(case.answer, size = 18.sp)
                }
            }
        }
    }
}

@Composable
fun WatchScreen(problem: Problem, store: PlayerStore, onCode: () -> Unit, onBack: () -> Unit) {
    val state = store.observe()
    Screen(header = { TopBar(say(problem.name), onBack) }, footer = { Footer { PlayerControls(state, store) } }) {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PlayerBody(state, store)
            BigButton(say(Words.writeCode), onCode, look = ButtonLook.SOFT)
        }
    }
}

@Composable
fun CodeScreen(problem: Problem, store: CodeStore, onDone: () -> Unit, onBack: () -> Unit) {
    val state = store.observe()
    val keyboard = LocalSoftwareKeyboardController.current
    var replay by remember { mutableStateOf<ReplayStore?>(null) }
    val shown = replay
    if (shown != null) {
        BackHandler { replay = null }
        ReplayScreen(shown) { replay = null }
        return
    }
    val run = {
        keyboard?.hide()
        store.run()
    }
    Screen(
        header = { TopBar(say(problem.name), onBack, "Python") },
        footer = {
            Footer {
                when {
                    state.passed -> BigButton(say(Words.goOn), onDone)
                    state.failed -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigButton(say(Words.runAgain), run, Modifier.weight(1f), ButtonLook.SOFT)
                        BigButton(say(Words.watchYours), {
                            keyboard?.hide()
                            replay = store.replay()
                        }, Modifier.weight(1f), enabled = state.error?.line != 0)
                    }
                    else -> BigButton(say(Words.run), run)
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(say(problem.statement))
            CodeEditor(state.source, store::edit)
            TikSays(
                if (state.passed) Tik.HAPPY else if (state.failed) Tik.OOPS else Tik.IDLE,
                say(if (state.passed) Words.allPass else if (state.failed) Words.someFail else Words.changeAndRun),
            )
            Tests(state.tests, state.error)
            LinkButton(say(Words.startReset), store::reset)
        }
    }
}

@Composable
private fun ReplayScreen(store: ReplayStore, onBack: () -> Unit) {
    val state = store.observe()
    val colors = Steppy.colors
    val wrong = state.atMistake
    val expected = state.expected.takeIf { wrong }.orEmpty()
    Screen(
        header = { TopBar(say(Words.watchYours), onBack, "Python") },
        footer = {
            Footer {
                Scrubber(state.index, state.last, store::seek)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StepButton(Icon.STEP_BACK, say(Words.stepBack), store::back, enabled = state.index > 0)
                    StepButton(Icon.STEP_FORWARD, say(Words.stepForward), store::next, enabled = state.index < state.last)
                    BigButton(say(Words.fixIt), onBack, Modifier.weight(1f))
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Mono(state.test, color = colors.quiet)
            BoardView(state.frame, height = 180.dp)
            expected.forEach { right -> Compare(state.frame.variables.firstOrNull { it.name == right.name }, right) }
            Text(
                text = when {
                    wrong -> say(Words.firstWrongNote)
                    state.firstWrong < 0 -> say(Words.sameSteps)
                    else -> state.frame.note
                },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                size = 18.sp,
                weight = FontWeight.SemiBold,
            )
            Variables(state.frame.variables)
            CodePanel(state.code, mark = if (wrong) Ink.codeMistake else Ink.codeLine, marked = { it + 1 == state.line })
        }
    }
}

@Composable
private fun Compare(mine: Variable?, right: Variable) {
    val colors = Steppy.colors
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(Triple(Words.yours, mine?.value.orEmpty(), true), Triple(Words.shouldBe, right.value, false)).forEach { (label, value, wrong) ->
            Column(Modifier.weight(1f).background(if (wrong) colors.notYetSoft else colors.surface).padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text("${say(label)} (${right.name})", size = 15.sp, color = if (wrong) colors.notYet else colors.quiet, weight = FontWeight.SemiBold)
                Mono(value, size = 24.sp, color = if (wrong) colors.notYet else colors.text)
            }
        }
    }
}

@Composable
fun LinkedScreen(app: AppStore, state: AppState, problem: Problem, onBack: () -> Unit) {
    val links = LocalUriHandler.current
    val speech = state.speech
    val site = problem.source.label
    val solved = problem.id in state.solved
    LaunchedEffect(problem.id) { app.clearSync() }
    Screen(
        header = { TopBar(say(problem.name), onBack, say(problem.level)) },
        footer = {
            Footer {
                if (problem.source == Source.LEETCODE && !solved) BigButton(say(Words.markSolved), { app.solve(problem.id) }, look = ButtonLook.SOFT)
                BigButton(Words.openOn(site, speech), { links.openUri(problem.url) })
            }
        },
    ) {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Card(Steppy.colors.banner, Modifier.fillMaxWidth()) {
                Title(Words.livesOn(site, speech), size = 21.sp, color = Ink.paper)
                Text(say(Words.readThere), Modifier.padding(top = 6.dp), color = Ink.bannerQuiet)
            }
            Title(say(Words.ideaFirst), size = 22.sp)
            Text(say(problem.hint), size = 18.sp)
            if (solved) TikSays(Tik.HAPPY, say(Words.solved))
            else if (problem.source == Source.CODEFORCES) Sync(app, state, problem)
        }
    }
}

@Composable
private fun Sync(app: AppStore, state: AppState, problem: Problem) {
    var handle by rememberSaveable { mutableStateOf(state.handle) }
    val colors = Steppy.colors
    val keyboard = LocalSoftwareKeyboardController.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchBox(handle, say(Words.handle), { handle = it }, code = true)
        BigButton(
            label = say(if (state.sync == SyncStatus.CHECKING) Words.checking else Words.checkResult),
            onClick = {
                keyboard?.hide()
                app.useHandle(handle)
                app.checkCodeforces(problem)
            },
            look = ButtonLook.SOFT,
            enabled = handle.isNotBlank() && state.sync != SyncStatus.CHECKING,
        )
        val note = when (state.sync) {
            SyncStatus.NOT_FOUND -> Words.notFound
            SyncStatus.OFFLINE -> Words.offline
            else -> null
        }
        note?.let { Text(say(it), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = colors.notYet, weight = FontWeight.SemiBold) }
    }
}
