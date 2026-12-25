package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.BoardKind
import dev.toufikforyou.steppyfundamental.store.Cell
import dev.toufikforyou.steppyfundamental.store.Frame
import dev.toufikforyou.steppyfundamental.store.Tone
import dev.toufikforyou.steppyfundamental.store.Variable
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Mono
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy

@Composable
fun BoardView(frame: Frame, modifier: Modifier = Modifier, height: Dp = 208.dp) {
    val label = (frame.cells.map { it.label } + frame.nodes.map { it.label }).joinToString(", ")
    Box(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = label }) {
        when (frame.kind) {
            BoardKind.BARS -> Bars(frame.cells, height)
            BoardKind.CELLS -> Cells(frame.cells, height * 0.56f)
            BoardKind.GRAPH -> Graph(frame, height * 1.2f)
            BoardKind.VALUES -> Unit
        }
    }
}

@Composable
fun Bars(cells: List<Cell>, height: Dp, modifier: Modifier = Modifier, onPick: ((Int) -> Unit)? = null) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
            cells.forEachIndexed { index, cell ->
                val share by animateFloatAsState(cell.height, label = "height")
                Bar(
                    cell = cell,
                    modifier = Modifier.weight(1f).height(34.dp + (height - 34.dp) * share),
                    onClick = onPick?.let { pick -> { pick(index) } },
                )
            }
        }
        Spacer(Modifier.fillMaxWidth().height(4.dp).background(Steppy.colors.text))
    }
}

@Composable
private fun Bar(cell: Cell, modifier: Modifier, onClick: (() -> Unit)?) {
    val color by animateColorAsState(Steppy.colors.bar(cell.tone), label = "color")
    Box(
        modifier.background(color).then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(7.dp).background(Color.White.copy(alpha = 0.45f)))
        Mono(cell.label, Modifier.padding(bottom = 4.dp), size = if (cell.label.length > 2) 13.sp else 17.sp, color = if (cell.tone == Tone.WRONG) Ink.paper else Ink.dark, lines = 1)
    }
}

@Composable
private fun Cells(cells: List<Cell>, height: Dp) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(height).background(Steppy.colors.surface).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
        val gap = 6.dp
        val count = cells.size.coerceAtLeast(1)
        val side = ((maxWidth - gap * (count - 1)) / count).coerceAtMost(60.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            cells.forEach { cell ->
                val color by animateColorAsState(Steppy.colors.bar(cell.tone), label = "color")
                Box(Modifier.width(side).height(60.dp).background(color), contentAlignment = Alignment.Center) {
                    Mono(cell.label, size = if (cell.label.length > 2 || side < 34.dp) 13.sp else 18.sp, color = Ink.dark, lines = 2)
                }
            }
        }
    }
}

@Composable
private fun Graph(frame: Frame, height: Dp) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(height).background(Steppy.colors.surface)) {
        val line = Steppy.colors.border
        val across = maxWidth
        val node = 46.dp
        Canvas(Modifier.fillMaxSize()) {
            frame.edges.forEach { edge ->
                drawLine(line, Offset(edge.fromX * size.width, edge.fromY * size.height), Offset(edge.toX * size.width, edge.toY * size.height), 4.dp.toPx())
            }
        }
        frame.nodes.forEach { item ->
            val color by animateColorAsState(Steppy.colors.bar(item.tone), label = "color")
            Box(Modifier.offset(across * item.x - node / 2, height * item.y - node / 2).size(node).background(color), contentAlignment = Alignment.Center) {
                Mono(item.label, size = 18.sp, color = Ink.dark)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Variables(variables: List<Variable>, modifier: Modifier = Modifier) {
    FlowRow(modifier.fillMaxWidth().heightIn(min = 36.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        variables.forEach { variable ->
            Row(Modifier.background(Steppy.colors.surface).heightIn(min = 36.dp).padding(horizontal = 10.dp, vertical = 6.dp).semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Mono(variable.name, size = 14.sp, color = Steppy.colors.quiet)
                Mono(variable.value, size = 14.sp)
            }
        }
    }
}
