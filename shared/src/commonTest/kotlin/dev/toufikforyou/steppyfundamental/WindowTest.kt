package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.content.Problems
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.design.Highlighter
import dev.toufikforyou.steppyfundamental.design.Icon
import dev.toufikforyou.steppyfundamental.design.Logo
import dev.toufikforyou.steppyfundamental.design.Tik
import dev.toufikforyou.steppyfundamental.store.WindowStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WindowTest {
    @Test
    fun tryingEveryWindowFindsTheAnswer() {
        val store = WindowStore(Problems.find("tea-stall-rush"), Speech.ENGLISH)
        assertEquals("4 + 2 + 7 = 13", store.state.sum)
        store.state.values.indices.forEach(store::pick)
        assertEquals("You tried every window. The answer is 16.", store.state.note)
    }

    @Test
    fun highlighterKeepsEveryRangeInsideTheCode() {
        val code = "def f(a):\n    return a[0] + 12 + 'x"
        val spans = Highlighter.spans(code)
        assertEquals(listOf("def", "f", "return", "0", "12", "'x"), spans.map { code.substring(it.start, it.end) })
    }

    @Test
    fun drawingsStayInsideTheirGrid() = (Tik.entries + Logo).forEach { art ->
        assertTrue(art.pixels.isNotEmpty())
        assertTrue(art.pixels.all { it.x + it.width <= art.columns && it.y < art.rows })
    }

    @Test
    fun iconsStayInsideTheirGrid() = Icon.entries.forEach { icon ->
        assertTrue(icon.lines.isNotEmpty(), icon.name)
        assertTrue(icon.lines.all { line -> line.dots.all { it.x in 0f..26f && it.y in 0f..26f } }, icon.name)
    }
}
