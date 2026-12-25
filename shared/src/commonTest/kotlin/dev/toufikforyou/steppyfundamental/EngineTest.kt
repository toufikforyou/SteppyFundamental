package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.engine.Python
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class EngineTest {
    private fun output(code: String): String = Python.run(code).also { assertNull(it.error, it.error?.message) }.output.trim()

    @Test
    fun arithmeticFollowsPython() =
        assertEquals("3 -4 2 1024 3.5 3.0", output("print(7 // 2, -7 // 2, -7 % 3, 2 ** 10, 7 / 2, 3 * 1.0)"))

    @Test
    fun recursionReturnsValues() =
        assertEquals("144", output("def fib(n):\n    if n < 2:\n        return n\n    return fib(n - 1) + fib(n - 2)\nprint(fib(12))"))

    @Test
    fun collectionsWork() {
        assertEquals("{'a': 2, 'b': 1}", output("d = {}\nfor w in 'a b a'.split():\n    d[w] = d.get(w, 0) + 1\nprint(d)"))
        assertEquals("[3, 2, 1] [0, 4, 16]", output("print([1, 2, 3][::-1], [x * x for x in range(5) if x % 2 == 0])"))
    }

    @Test
    fun branchesPickOnePath() =
        assertEquals("mid", output("n = 3\nif n > 5:\n    print('big')\nelif n > 2:\n    print('mid')\nelse:\n    print('small')"))

    @Test
    fun endlessLoopsAreStopped() {
        assertNotNull(Python.run("while True:\n    pass").error)
    }

    @Test
    fun endlessRecursionIsStopped() {
        assertNotNull(Python.run("def f(n):\n    return f(n + 1)\nf(1)").error)
    }

    @Test
    fun hugeResultsAreStopped() {
        assertNotNull(Python.run("x = 'a' * 10 ** 9").error)
        assertNotNull(Python.run("x = list(range(10 ** 9))").error)
        assertNotNull(Python.run("x = 9 ** 99").error)
    }

    @Test
    fun errorsNameTheLine() {
        assertEquals(2, Python.run("a = [1]\nprint(a[3])").error?.line)
        assertEquals(1, Python.run("for i in range(3)\n    print(i)").error?.line)
        assertEquals(1, Python.run("def f():\nprint(1)").error?.line)
    }
}
