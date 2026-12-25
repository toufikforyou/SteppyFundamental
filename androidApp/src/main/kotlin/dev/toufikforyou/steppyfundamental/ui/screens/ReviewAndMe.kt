package dev.toufikforyou.steppyfundamental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toufikforyou.steppyfundamental.content.Digits
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Words
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.AppState
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.DayStatus
import dev.toufikforyou.steppyfundamental.store.ReviewItem
import dev.toufikforyou.steppyfundamental.store.WeekDay
import dev.toufikforyou.steppyfundamental.ui.LanguagesRoute
import dev.toufikforyou.steppyfundamental.ui.ReviewRoute
import dev.toufikforyou.steppyfundamental.ui.parts.ActionCard
import dev.toufikforyou.steppyfundamental.ui.parts.Card
import dev.toufikforyou.steppyfundamental.ui.parts.Glyph
import dev.toufikforyou.steppyfundamental.ui.parts.InkButton
import dev.toufikforyou.steppyfundamental.ui.parts.Meter
import dev.toufikforyou.steppyfundamental.ui.parts.Rule
import dev.toufikforyou.steppyfundamental.ui.parts.Screen
import dev.toufikforyou.steppyfundamental.ui.parts.TikImage
import dev.toufikforyou.steppyfundamental.ui.parts.TikSays
import dev.toufikforyou.steppyfundamental.ui.theme.Ink
import dev.toufikforyou.steppyfundamental.ui.theme.Space
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.Text
import dev.toufikforyou.steppyfundamental.ui.theme.Title
import dev.toufikforyou.steppyfundamental.ui.theme.say

@Composable
fun ReviewTab(state: AppState, open: (Any) -> Unit) {
    Screen(header = { Title(say(Words.review), Modifier.padding(horizontal = Space.edge).padding(top = 16.dp, bottom = 12.dp), size = 34.sp) }, footer = {}) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (state.due.isNotEmpty()) {
                ActionCard {
                    Row(Modifier.padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Title(Words.readyToReview(state.due.size, state.speech), Modifier.weight(1f), size = 25.sp, color = Ink.dark)
                        TikImage(Tik.IDLE, 84.dp)
                    }
                    InkButton(say(Words.start), { open(ReviewRoute) })
                }
            } else {
                TikSays(Tik.IDLE, say(if (state.resting.isEmpty()) Words.reviewEmpty else Words.nothingDue))
            }
            Text(say(Words.reviewGaps), color = Steppy.colors.quiet)
        }
        (state.due + state.resting).forEach { ReviewRow(it) }
    }
}

@Composable
private fun ReviewRow(item: ReviewItem) {
    val speech = Steppy.speech
    Row(Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(say(item.lesson.title), size = 18.sp, weight = FontWeight.Bold)
            Text(Words.lastSeen(item.daysAgo, speech), size = 15.sp, color = Steppy.colors.quiet)
        }
        Meter(item.strength, 4, Words.strength(item.strength, speech))
    }
    Rule()
}

@Composable
fun MeTab(app: AppStore, state: AppState, open: (Any) -> Unit) {
    val speech = state.speech
    Screen(header = { Title(say(Words.climb), Modifier.padding(horizontal = Space.edge).padding(top = 16.dp, bottom = 12.dp), size = 34.sp) }, footer = {}) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { state.week.forEach { Day(it, Modifier.weight(1f)) } }
            if (state.tailLost) TikSays(Tik.OOPS, say(Words.tailLost))
            else Text("${Words.inARow(state.streak, speech)} ${say(Words.restRule)}")
            Staircase(state)
            Text(Words.onStage(state.stage.number, say(state.stage.name), speech))
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Steppy.colors.banner, Modifier.weight(1f).fillMaxHeight()) {
                    Title(Words.share(state.byHand.size, app.algorithms.count { it.decisions.isNotEmpty() }, speech), size = 28.sp, color = Ink.paper)
                    Text(say(Words.handCount), Modifier.padding(top = 8.dp), size = 16.sp, color = Ink.bannerQuiet)
                }
                Card(Steppy.colors.surface, Modifier.weight(1f).fillMaxHeight()) {
                    Title(Words.share(state.reviewsRight, state.reviewsDone, speech), size = 28.sp)
                    Text(say(Words.reviewCount), Modifier.padding(top = 8.dp), size = 16.sp, color = Steppy.colors.quiet)
                }
            }
            Column {
                Setting(say(Words.appLanguage), if (speech == Speech.BANGLA) "বাংলা" else "English") { app.speak(if (speech == Speech.BANGLA) Speech.ENGLISH else Speech.BANGLA) }
                Setting(say(Words.codeLanguage), state.language) { open(LanguagesRoute(0)) }
            }
        }
    }
}

@Composable
private fun Setting(label: String, value: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), weight = FontWeight.SemiBold)
        Text(value, color = Steppy.colors.selected, weight = FontWeight.Bold)
    }
    Rule()
}

@Composable
private fun Day(day: WeekDay, modifier: Modifier) {
    val colors = Steppy.colors
    val back = when (day.status) {
        DayStatus.DONE -> colors.text
        DayStatus.REST -> colors.raised
        DayStatus.TODAY -> Ink.action
        DayStatus.AHEAD -> colors.surface
    }
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(say(Words.weekdays[day.index]), size = 14.sp, color = colors.quiet, weight = FontWeight.SemiBold, lines = 1)
        Box(Modifier.fillMaxWidth().height(44.dp).background(back), contentAlignment = Alignment.Center) {
            when (day.status) {
                DayStatus.DONE -> Glyph(Icon.TICK, colors.background, weight = 3.4f)
                DayStatus.REST -> Text(say(Words.rest), size = 12.sp, weight = FontWeight.Bold, lines = 1)
                DayStatus.TODAY -> Text(say(Words.today), size = 12.sp, color = Ink.dark, weight = FontWeight.Bold, lines = 1)
                DayStatus.AHEAD -> Unit
            }
        }
    }
}

@Composable
private fun Staircase(state: AppState) {
    val speech = state.speech
    Column {
        Row(Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
            state.stages.forEachIndexed { index, count ->
                val share = if (count.total == 0) 0f else count.done.toFloat() / count.total
                Box(Modifier.weight(1f).height(60.dp + 30.dp * index).background(Ink.stages[index].copy(alpha = 0.28f)), contentAlignment = Alignment.BottomCenter) {
                    Spacer(Modifier.fillMaxWidth().fillMaxHeight(share).background(Ink.stages[index]))
                }
            }
        }
        Spacer(Modifier.fillMaxWidth().height(4.dp).background(Steppy.colors.text))
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            state.stages.forEach { count ->
                val label = "${count.stage.name.of(speech)}, ${Words.outOf(count.done, count.total, speech)}"
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(Digits.of("${count.stage.number}", speech), size = 16.sp, weight = FontWeight.Bold, align = TextAlign.Center)
                    if (count.total > 0) Text(Words.share(count.done, count.total, speech), size = 15.sp, color = Steppy.colors.quiet, align = TextAlign.Center)
                    else Text(say(Words.later), size = 15.sp, color = Steppy.colors.quiet, align = TextAlign.Center)
                }
            }
        }
    }
}
