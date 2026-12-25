package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Digits
import dev.toufikforyou.steppyfundamental.content.Problem
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.engine.Values

data class WindowState(
    val values: List<Int>,
    val size: Int,
    val start: Int,
    val seen: Set<Int>,
    val best: Int,
    val sum: String,
    val note: String,
) {
    val cells: List<Cell>
        get() = values.mapIndexed { index, value ->
            Cell(value.toString(), value.toFloat() / values.max(), if (index in start until start + size) Tone.ACTIVE else Tone.IDLE)
        }
}

class WindowStore(problem: Problem, private val speech: Speech) : Store<WindowState>(open(problem, speech)) {
    fun pick(index: Int) = update { at(index.coerceIn(0, values.size - size), speech) }

    private companion object {
        fun open(problem: Problem, speech: Speech): WindowState {
            val values = (Values.parse(requireNotNull(problem.program).inputs.first().value) as List<*>).map { (it as Long).toInt() }
            return WindowState(values, problem.window, 0, emptySet(), 0, "", "").at(0, speech)
        }

        fun WindowState.at(start: Int, speech: Speech): WindowState {
            val window = values.subList(start, start + size)
            val seen = seen + start
            val best = maxOf(best, window.sum())
            val total = values.size - size + 1
            val note = when {
                seen.size == total && speech == Speech.BANGLA -> "সব উইন্ডো দেখেছ। উত্তর $best।"
                seen.size == total -> "You tried every window. The answer is $best."
                speech == Speech.BANGLA -> "এখন পর্যন্ত সেরা $best। ${Digits.of("$total", speech)}টার মধ্যে ${Digits.of("${seen.size}", speech)}টা দেখেছ।"
                else -> "Best so far: $best. You tried ${seen.size} of $total windows."
            }
            return copy(start = start, seen = seen, best = best, sum = "${window.joinToString(" + ")} = ${window.sum()}", note = note)
        }
    }
}
