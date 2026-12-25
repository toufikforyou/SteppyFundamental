package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.Type
import dev.toufikforyou.steppyfundamental.ui.theme.say

val ReadingWidth = 560.dp

@Composable
fun Screen(
    header: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Steppy.colors.background,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(color)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .statusBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.widthIn(max = ReadingWidth).fillMaxWidth()) { header() }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = ReadingWidth).fillMaxWidth().padding(horizontal = Space.edge).padding(bottom = 16.dp), content = content)
        }
        footer()
    }
}

@Composable
fun Footer(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding(), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = ReadingWidth).fillMaxWidth().padding(start = Space.edge, end = Space.edge, top = 8.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, note: String = "") {
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = Space.edge, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(Icon.BACK, say(Words.back), onBack)
        Title(title, Modifier.weight(1f), size = 25.sp)
        Text(note, size = 15.sp, color = Steppy.colors.quiet, weight = FontWeight.Bold)
    }
}

@Composable
fun PartsBar(part: Int, parts: Int, onLeave: () -> Unit) {
    val label = Words.part(part + 1, parts, Steppy.speech)
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = Space.edge, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(Icon.CLOSE, say(Words.leave), onLeave)
        Row(Modifier.weight(1f).semantics { contentDescription = label }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(parts) { Spacer(Modifier.weight(1f).height(12.dp).background(if (it <= part) Ink.stages[2] else Steppy.colors.raised)) }
        }
    }
}

@Composable
fun SearchBox(value: String, hint: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, code: Boolean = false, onDone: () -> Unit = {}) {
    val style = if (code) Type.code(16.sp, Steppy.colors.text, FontWeight.SemiBold) else TextStyle(fontFamily = Type.body, fontSize = 17.sp, color = Steppy.colors.text)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = hint },
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(Steppy.colors.selected),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { defaultKeyboardAction(ImeAction.Done); onDone() }),
        decorationBox = { field ->
            Box(Modifier.clip(SteppedShape).background(Steppy.colors.surface).heightIn(min = 52.dp).padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(hint, color = Steppy.colors.quiet)
                field()
            }
        },
    )
}

@Composable
fun TikSays(tik: Tik, text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        TikImage(tik, 84.dp)
        Text(text, Modifier.weight(1f), size = 18.sp, weight = FontWeight.SemiBold)
    }
}

@Composable
fun Verdict(right: Boolean, title: String, why: String, button: @Composable () -> Unit) {
    val colors = Steppy.colors
    Column(Modifier.fillMaxWidth().background(if (right) colors.rightSoft else colors.notYetSoft).semantics { liveRegion = LiveRegionMode.Polite }) {
        Footer {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TikImage(if (right) Tik.HAPPY else Tik.OOPS, 80.dp)
                Title(title, size = 22.sp, color = if (right) colors.right else colors.notYet)
            }
            Text(why)
            Spacer(Modifier.height(4.dp))
            button()
        }
    }
}

@Composable
fun Card(color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(SteppedShape).background(color).padding(20.dp), content = content)
}

@Composable
fun ActionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(SteppedShape).background(Ink.action)) {
        Spacer(Modifier.fillMaxWidth().height(10.dp).background(Ink.actionTop))
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp), content = content)
    }
}

@Composable
fun StatusIcons(dark: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(dark) {
        val bars = WindowCompat.getInsetsController(window, view)
        val before = bars.isAppearanceLightStatusBars
        bars.isAppearanceLightStatusBars = dark
        onDispose { bars.isAppearanceLightStatusBars = before }
    }
}
