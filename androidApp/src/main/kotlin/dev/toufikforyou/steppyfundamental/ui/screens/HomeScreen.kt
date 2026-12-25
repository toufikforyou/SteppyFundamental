package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Txt
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.store.AppState
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.ui.parts.Glyph
import dev.toufikforyou.steppyfundamental.ui.parts.ReadingWidth
import dev.toufikforyou.steppyfundamental.ui.parts.Rule
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.say

private enum class Tab(val label: Txt, val icon: Icon) {
    PATH(Words.path, Icon.PATH),
    ALGORITHMS(Words.algorithms, Icon.ALGORITHMS),
    SOLVE(Words.solve, Icon.SOLVE),
    REVIEW(Words.review, Icon.REVIEW),
    ME(Words.me, Icon.ME),
}

@Composable
fun HomeScreen(app: AppStore, state: AppState, open: (Any) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.PATH) }
    val holder = rememberSaveableStateHolder()
    BackHandler(tab != Tab.PATH) { tab = Tab.PATH }
    Column(Modifier.fillMaxSize().background(Steppy.colors.background)) {
        Box(Modifier.weight(1f)) {
            holder.SaveableStateProvider(tab) {
                when (tab) {
                    Tab.PATH -> PathTab(app, state, open)
                    Tab.ALGORITHMS -> AlgorithmsTab(app, open)
                    Tab.SOLVE -> SolveTab(app, state, open)
                    Tab.REVIEW -> ReviewTab(state, open)
                    Tab.ME -> MeTab(app, state, open)
                }
            }
        }
        TabBar(tab) { tab = it }
    }
}

@Composable
private fun TabBar(current: Tab, onPick: (Tab) -> Unit) {
    val colors = Steppy.colors
    Column(Modifier.fillMaxWidth().background(colors.surface).navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Rule()
        Row(Modifier.widthIn(max = ReadingWidth).fillMaxWidth().padding(horizontal = 4.dp)) {
            Tab.entries.forEach { tab ->
                val on = tab == current
                Column(
                    Modifier.weight(1f).selectable(on, role = Role.Tab) { onPick(tab) }.heightIn(min = 62.dp).padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Glyph(tab.icon, if (on) colors.text else colors.quiet, size = 25.dp, fill = if (on) Ink.action else null, weight = 2f)
                    Text(say(tab.label), size = 12.sp, color = if (on) colors.text else colors.quiet, weight = if (on) FontWeight.Bold else FontWeight.SemiBold, lines = 1)
                }
            }
        }
    }
}
