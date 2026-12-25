package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import dev.toufikforyou.steppyfundamental.content.CodeLanguage
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Support
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.ui.parts.BigButton
import dev.toufikforyou.steppyfundamental.ui.parts.ButtonLook
import dev.toufikforyou.steppyfundamental.ui.parts.Footer
import dev.toufikforyou.steppyfundamental.ui.parts.LogoImage
import dev.toufikforyou.steppyfundamental.ui.parts.Meter
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.SearchBox
import dev.toufikforyou.steppyfundamental.ui.parts.StageBars
import dev.toufikforyou.steppyfundamental.ui.parts.StatusIcons
import dev.toufikforyou.steppyfundamental.ui.parts.TopBar
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.say

@Composable
fun WelcomeScreen(onPick: (Speech) -> Unit) {
    StatusIcons(dark = true)
    Column(Modifier.fillMaxSize().background(Ink.action)) {
        Column(Modifier.statusBarsPadding().padding(horizontal = Space.edge).padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LogoImage(40.dp)
                Title("Steppy Fundamental", size = 20.sp, color = Ink.dark)
            }
            Title(Words.headline.en, size = 44.sp, color = Ink.dark)
            Text(Words.headline.bn, size = 20.sp, color = Ink.dark, weight = FontWeight.SemiBold)
        }
        StageBars(0.3f, 0.16f, Ink.stages, Tik.IDLE, on = 0, Modifier.weight(1f).padding(top = 16.dp))
        Column(Modifier.fillMaxWidth().background(Ink.dark).navigationBarsPadding().padding(Space.edge), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                Text(Words.askSpeech.en, size = 18.sp, color = Ink.paper, weight = FontWeight.SemiBold)
                Text(Words.askSpeech.bn, size = 16.sp, color = Ink.bannerQuiet)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("বাংলা", { onPick(Speech.BANGLA) }, Modifier.weight(1f), ButtonLook.PAPER, height = 60.dp)
                BigButton("English", { onPick(Speech.ENGLISH) }, Modifier.weight(1f), ButtonLook.PAPER, height = 60.dp)
            }
        }
    }
}

@Composable
fun LevelScreen(onPick: (Int) -> Unit) {
    var chosen by rememberSaveable { mutableIntStateOf(0) }
    val colors = Steppy.colors
    Screen(
        header = {
            Column(Modifier.padding(horizontal = Space.edge).padding(top = 24.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Title(say(Words.askLevel), size = 34.sp)
                Text(say(Words.levelNote), color = colors.quiet)
            }
        },
        footer = { Footer { BigButton(say(Words.goOn), { onPick(Words.levels[chosen].stage) }) } },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Words.levels.forEachIndexed { index, level ->
                val on = index == chosen
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(SteppedShape)
                        .background(if (on) colors.selected else colors.surface)
                        .selectable(on, role = Role.RadioButton) { chosen = index }
                        .heightIn(min = 92.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Meter(index + 1, 4, "", on = if (on) Ink.action else colors.text, off = if (on) colors.onSelected.copy(alpha = 0.3f) else colors.raised)
                    Column(Modifier.weight(1f)) {
                        Text(say(level.name), size = 19.sp, color = if (on) colors.onSelected else colors.text, weight = FontWeight.Bold)
                        Text(say(level.note), size = 15.sp, color = if (on) colors.onSelected else colors.quiet)
                    }
                }
            }
        }
    }
}

private val Support.bars: Int get() = ordinal + 1

@Composable
fun LanguagesScreen(app: AppStore, first: Boolean, onDone: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var chosen by rememberSaveable { mutableStateOf(app.state.language) }
    val found = app.languages.filter { it.name.contains(query.trim(), ignoreCase = true) }
    Screen(
        header = {
            Column {
                if (first) Title(say(Words.askLanguage), Modifier.padding(horizontal = Space.edge).padding(top = 24.dp), size = 34.sp)
                else TopBar(say(Words.askLanguage), onDone)
                SearchBox(query, say(Words.findLanguage), { query = it }, Modifier.padding(horizontal = Space.edge, vertical = 14.dp))
            }
        },
        footer = {
            Footer {
                Text(say(Words.pythonFirst), size = 16.sp, color = Steppy.colors.quiet)
                BigButton(say(Words.goOn), {
                    app.useLanguage(chosen)
                    onDone()
                })
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            found.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { LanguageTile(it, it.name == chosen, Modifier.weight(1f)) { chosen = it.name } }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (found.isEmpty()) Text(say(Words.noLanguage), Modifier.padding(vertical = 16.dp), color = Steppy.colors.quiet)
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Support.FULL to Words.languageFull, Support.READ to Words.languageRead, Support.LATER to Words.languageLater).forEach { (support, words) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Meter(support.bars, 3, "")
                        Text(say(words), size = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageTile(language: CodeLanguage, on: Boolean, modifier: Modifier, onPick: () -> Unit) {
    val colors = Steppy.colors
    val open = language.support != Support.LATER
    val front = if (on) colors.onSelected else if (open) colors.text else colors.quiet
    Row(
        modifier
            .background(if (on) colors.selected else colors.surface)
            .selectable(on, enabled = open, role = Role.RadioButton, onClick = onPick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(language.name, Modifier.weight(1f), color = front, weight = FontWeight.Bold)
        if (open) Meter(language.support.bars, 3, "", on = front, off = if (on) front.copy(alpha = 0.3f) else colors.border)
        else Text(say(Words.later), size = 14.sp, color = colors.quiet)
    }
}
