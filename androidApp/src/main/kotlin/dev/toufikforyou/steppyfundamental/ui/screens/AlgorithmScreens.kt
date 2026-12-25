package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Algorithm
import dev.toufikforyou.steppyfundamental.content.Family
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.HandState
import dev.toufikforyou.steppyfundamental.ui.AlgorithmRoute
import dev.toufikforyou.steppyfundamental.ui.keep
import dev.toufikforyou.steppyfundamental.ui.observe
import dev.toufikforyou.steppyfundamental.ui.parts.BigButton
import dev.toufikforyou.steppyfundamental.ui.parts.BoardView
import dev.toufikforyou.steppyfundamental.ui.parts.ButtonLook
import dev.toufikforyou.steppyfundamental.ui.parts.Chips
import dev.toufikforyou.steppyfundamental.ui.parts.Footer
import dev.toufikforyou.steppyfundamental.ui.parts.Glyph
import dev.toufikforyou.steppyfundamental.ui.parts.PlayerBody
import dev.toufikforyou.steppyfundamental.ui.parts.PlayerControls
import dev.toufikforyou.steppyfundamental.ui.parts.Rule
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.SearchBox
import dev.toufikforyou.steppyfundamental.ui.parts.TikSays
import dev.toufikforyou.steppyfundamental.ui.parts.TopBar
import dev.toufikforyou.steppyfundamental.ui.parts.Verdict
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.say

@Composable
fun AlgorithmsTab(app: AppStore, open: (Any) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableStateOf<Family?>(null) }
    val speech = Steppy.speech
    val found = app.algorithms.filter {
        (family == null || it.family == family) && (it.name.en.contains(query.trim(), ignoreCase = true) || it.name.bn.contains(query.trim()))
    }
    Screen(
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Title(say(Words.algorithms), Modifier.padding(horizontal = Space.edge).padding(top = 16.dp), size = 34.sp)
                SearchBox(query, say(Words.findAlgorithm), { query = it }, Modifier.padding(horizontal = Space.edge))
                Chips(listOf<Family?>(null) + Family.entries, family, { (it?.label ?: Words.all).of(speech) }, { family = it }, Modifier.padding(bottom = 8.dp))
            }
        },
        footer = {},
    ) {
        found.forEach { AlgorithmRow(it) { open(AlgorithmRoute(it.id)) } }
        if (found.isEmpty()) Text(say(Words.noMatch), Modifier.padding(vertical = 24.dp), color = Steppy.colors.quiet)
    }
}

@Composable
private fun AlgorithmRow(algorithm: Algorithm, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).heightIn(min = 72.dp).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(44.dp).background(Ink.stages[if (algorithm.family == Family.STRUCTURE) 1 else 2]), contentAlignment = Alignment.Center) { Glyph(Icon.of(algorithm.family), Ink.dark) }
        Column(Modifier.weight(1f)) {
            Text(say(algorithm.name), size = 18.sp, weight = FontWeight.Bold)
            Text(say(algorithm.summary), size = 15.sp, color = Steppy.colors.quiet)
        }
        Mono(algorithm.cost, size = 13.sp)
    }
    Rule()
}

@Composable
fun AlgorithmScreen(app: AppStore, algorithm: Algorithm, onBack: () -> Unit) {
    val player = keep("player") { app.algorithmPlayer(algorithm.id) }
    val state = player.observe()
    var byHand by rememberSaveable { mutableStateOf(false) }
    val header: @Composable () -> Unit = {
        Column {
            TopBar(say(algorithm.name), onBack, algorithm.cost)
            if (algorithm.decisions.isNotEmpty()) Modes(byHand) {
                byHand = it
                player.seek(player.state.index)
            }
        }
    }
    if (byHand) {
        val hand = keep("hand") { app.hand(algorithm.id) }
        val turn = hand.observe()
        Screen(
            header = header,
            footer = {
                if (turn.done) Verdict(true, say(Words.byHandDone), turn.question.ifEmpty { turn.frame.note }) { BigButton(say(Words.again), hand::restart) }
                else HandButtons(turn, hand::choose)
            },
        ) { HandBody(turn, Modifier.padding(top = 16.dp)) }
    } else {
        Screen(header = header, footer = { Footer { PlayerControls(state, player) } }) {
            Column(Modifier.padding(top = 16.dp)) { PlayerBody(state, player) }
        }
    }
}

@Composable
private fun Modes(byHand: Boolean, onPick: (Boolean) -> Unit) {
    Row(Modifier.padding(horizontal = Space.edge).fillMaxWidth().clip(SteppedShape)) {
        listOf(false to Words.watch, true to Words.doIt).forEach { (value, label) ->
            val on = value == byHand
            Box(
                Modifier
                    .weight(1f)
                    .background(if (on) Steppy.colors.selected else Steppy.colors.surface)
                    .selectable(on, role = Role.Tab) { onPick(value) }
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center,
            ) { Text(say(label), color = if (on) Steppy.colors.onSelected else Steppy.colors.text, weight = FontWeight.Bold) }
        }
    }
}

@Composable
fun HandBody(turn: HandState, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        BoardView(turn.frame, height = 240.dp)
        if (!turn.done) TikSays(if (turn.missed) Tik.OOPS else Tik.IDLE, if (turn.missed) turn.hint else turn.question)
    }
}

@Composable
fun HandButtons(turn: HandState, onChoose: (Boolean) -> Unit) {
    Footer {
        if (turn.missed) Text(turn.question, weight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton(turn.no, { onChoose(false) }, Modifier.weight(1f), ButtonLook.STRONG, height = 64.dp)
            BigButton(turn.yes, { onChoose(true) }, Modifier.weight(1f), ButtonLook.STRONG, height = 64.dp)
        }
    }
}
