package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.design.Typed
import dev.toufikforyou.steppyfundamental.design.Typing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TypingTest {
    @Test
    fun newLinesKeepTheIndent() {
        assertEquals(Typed("def f():\n    ", 13), Typing.newline("def f():", 8, 8))
        assertEquals(Typed("    x = 1\n    \nend", 14), Typing.newline("    x = 1\nend", 9, 9))
    }

    @Test
    fun keysPlaceTheCursorInsidePairs() {
        assertEquals(Typed("f()", 2), Typing.press("( )", "f", 1, 1))
        assertEquals(Typed("    x", 4), Typing.press("Tab", "x", 0, 0))
    }

    @Test
    fun backspaceRemovesAWholeIndent() {
        assertEquals(Typed("a\n    ", 6), Typing.backspace("a\n        ", 10))
        assertNull(Typing.backspace("a\n    b", 7))
        assertNull(Typing.backspace("a\n", 2))
    }
}
