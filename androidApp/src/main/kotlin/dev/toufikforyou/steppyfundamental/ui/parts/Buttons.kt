package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.SteppedShape
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text

enum class ButtonLook { ACTION, STRONG, PAPER, SOFT }

@Composable
fun BigButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, look: ButtonLook = ButtonLook.ACTION, enabled: Boolean = true, height: Dp = Space.button) {
    val colors = Steppy.colors
    val (back, front) = when {
        !enabled -> colors.raised to colors.aheadText
        look == ButtonLook.ACTION -> Ink.action to Ink.dark
        look == ButtonLook.STRONG -> colors.text to colors.background
        look == ButtonLook.PAPER -> Ink.paper to Ink.dark
        else -> colors.raised to colors.text
    }
    Pressable(onClick, back, modifier.fillMaxWidth().heightIn(min = height), enabled) {
        Text(label, Modifier.padding(horizontal = 16.dp, vertical = 10.dp), size = 18.sp, color = front, weight = FontWeight.Bold, align = TextAlign.Center)
    }
}

@Composable
fun InkButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Pressable(onClick, Ink.dark, modifier.fillMaxWidth().heightIn(min = 54.dp)) {
        Text(label, Modifier.padding(horizontal = 16.dp, vertical = 10.dp), size = 18.sp, color = Ink.paper, weight = FontWeight.Bold, align = TextAlign.Center)
    }
}

@Composable
fun Pressable(onClick: () -> Unit, color: Color, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    Box(
        modifier.clip(SteppedShape).background(color).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun IconButton(icon: Icon, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Steppy.colors.text, enabled: Boolean = true) {
    Box(
        modifier.size(Space.touch).clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Glyph(icon, tint) }
}

@Composable
fun StepButton(icon: Icon, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Pressable(onClick, Steppy.colors.raised, modifier.size(Space.button).semantics { contentDescription = label }, enabled) {
        Glyph(icon, if (enabled) Steppy.colors.text else Steppy.colors.quiet)
    }
}

@Composable
fun LinkButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Steppy.colors.selected) {
    Box(modifier.heightIn(min = Space.touch).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
        Text(label, color = color, weight = FontWeight.Bold, align = TextAlign.Center)
    }
}

@Composable
fun <T> Chips(items: List<T>, chosen: T, label: (T) -> String, onPick: (T) -> Unit, modifier: Modifier = Modifier, edge: Dp = Space.edge) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(PaddingValues(horizontal = edge)), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            val on = item == chosen
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .background(if (on) Steppy.colors.selected else Steppy.colors.surface)
                    .selectable(on, role = Role.Tab, onClick = { onPick(item) })
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label(item), size = 16.sp, color = if (on) Steppy.colors.onSelected else Steppy.colors.text, weight = FontWeight.Bold) }
        }
    }
}
