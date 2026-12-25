package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Highlighter
import dev.toufikforyou.steppyfundamental.design.Typed
import dev.toufikforyou.steppyfundamental.design.Typing
import dev.toufikforyou.steppyfundamental.store.CodeIssue
import dev.toufikforyou.steppyfundamental.store.TestLine
import dev.toufikforyou.steppyfundamental.store.TestStatus
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Type
import dev.toufikforyou.steppyfundamental.ui.theme.say

fun colored(code: String): AnnotatedString =
    AnnotatedString(code, Highlighter.spans(code).map { AnnotatedString.Range(SpanStyle(color = Color(it.color)), it.start, it.end) })

@Composable
fun CodePanel(lines: List<String>, modifier: Modifier = Modifier, mark: Color = Ink.codeLine, marked: (Int) -> Boolean = { false }) {
    BoxWithConstraints(modifier.fillMaxWidth().clip(SteppedShape).background(Steppy.colors.code).padding(vertical = 12.dp)) {
        val room = maxWidth
        Column(Modifier.horizontalScroll(rememberScrollState()).width(IntrinsicSize.Max).widthIn(min = room)) {
            lines.forEachIndexed { row, line ->
                BasicText(
                    text = remember(line) { colored(line.ifEmpty { " " }) },
                    modifier = Modifier.fillMaxWidth().background(if (marked(row)) mark else Color.Transparent).padding(horizontal = 14.dp, vertical = 1.dp),
                    style = Type.code(14.sp, Ink.code),
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
fun CodeEditor(source: String, onEdit: (String) -> Unit, modifier: Modifier = Modifier) {
    var field by remember { mutableStateOf(TextFieldValue(source, TextRange(source.length))) }
    if (field.text != source) field = TextFieldValue(source, TextRange(source.length))

    fun apply(next: TextFieldValue) {
        field = next
        onEdit(next.text)
    }

    fun apply(typed: Typed) = apply(TextFieldValue(typed.text, TextRange(typed.cursor)))

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(Modifier.clip(SteppedShape).background(Steppy.colors.code)) {
            val room = maxWidth
            BasicTextField(
                value = field,
                onValueChange = { next ->
                    val old = field
                    val from = old.selection.min
                    val until = old.selection.max
                    val broke = next.text.length == old.text.length - (until - from) + 1 && next.selection.collapsed &&
                        next.selection.start == from + 1 && next.text.getOrNull(from) == '\n'
                    val erased = old.selection.collapsed && next.text.length == old.text.length - 1 && next.selection.start == from - 1
                    val shorter = if (erased) Typing.backspace(old.text, from) else null
                    when {
                        broke -> apply(Typing.newline(old.text, from, until))
                        shorter != null -> apply(shorter)
                        else -> apply(next)
                    }
                },
                modifier = Modifier.horizontalScroll(rememberScrollState()).widthIn(min = room).heightIn(min = 168.dp).padding(14.dp).semantics { contentDescription = "Code" },
                textStyle = Type.code(14.sp, Ink.code),
                cursorBrush = SolidColor(Ink.action),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii),
                visualTransformation = { TransformedText(colored(it.text), OffsetMapping.Identity) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Typing.keys.forEach { key ->
                Box(
                    Modifier.weight(1f).height(44.dp).background(Steppy.colors.surface).clickable(role = Role.Button) {
                        apply(Typing.press(key, field.text, field.selection.min, field.selection.max))
                    },
                    contentAlignment = Alignment.Center,
                ) { Mono(key, size = 14.sp, lines = 1) }
            }
        }
    }
}

@Composable
fun Tests(tests: List<TestLine>, issue: CodeIssue?, modifier: Modifier = Modifier) {
    val colors = Steppy.colors
    Column(modifier.fillMaxWidth()) {
        issue?.let {
            Box(Modifier.fillMaxWidth().background(colors.notYetSoft).padding(14.dp)) {
                Text(Words.onLine(it.line, it.message, Steppy.speech), size = 16.sp, color = colors.notYet, weight = FontWeight.SemiBold)
            }
        }
        tests.forEach { test ->
            Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(vertical = 8.dp).semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Mono(test.input.ifEmpty { "( )" }, Modifier.weight(1f), size = 14.sp)
                val (label, color) = when (test.status) {
                    TestStatus.WAITING -> Words.got("", test.expected, Steppy.speech) to colors.quiet
                    TestStatus.PASSED -> say(Words.passed) to colors.right
                    TestStatus.FAILED -> Words.got(test.got, test.expected, Steppy.speech) to colors.notYet
                }
                Text(label, Modifier.widthIn(max = 190.dp), size = 15.sp, color = color, weight = FontWeight.Bold)
            }
            Rule()
        }
    }
}

@Composable
fun Rule(modifier: Modifier = Modifier) = Spacer(modifier.fillMaxWidth().height(2.dp).background(Steppy.colors.raised))

@Composable
fun Section(content: @Composable () -> Unit) {
    Column(Modifier.padding(top = Space.edge)) { content() }
}
