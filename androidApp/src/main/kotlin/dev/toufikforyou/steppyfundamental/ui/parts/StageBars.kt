package dev.toufikforyou.steppyfundamental.ui.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.ui.theme.Ink

@Composable
fun StageBars(low: Float, rise: Float, colors: List<Color>, tik: Tik, on: Int, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val room = maxHeight
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
            repeat(5) { index ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (index == on) TikImage(tik, 72.dp)
                    Column(Modifier.fillMaxWidth().height(room * (low + rise * index)).background(colors[index % colors.size])) {
                        Spacer(Modifier.fillMaxWidth().height(10.dp).background(Ink.paper.copy(alpha = 0.45f)))
                    }
                }
            }
        }
    }
}
