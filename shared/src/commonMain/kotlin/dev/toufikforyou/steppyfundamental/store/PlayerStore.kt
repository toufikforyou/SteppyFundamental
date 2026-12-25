package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Input
import dev.toufikforyou.steppyfundamental.content.Port
import dev.toufikforyou.steppyfundamental.content.Program
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Txt
import dev.toufikforyou.steppyfundamental.engine.Run
import dev.toufikforyou.steppyfundamental.engine.Values

data class PlayerState(
    val frames: List<Frame>,
    val index: Int,
    val inputs: List<Input>,
    val inputError: Boolean,
    val languages: List<String>,
    val language: String,
    val code: List<String>,
    val lines: List<Int>,
    val playing: Boolean,
) {
    val frame: Frame get() = frames[index]
    val last: Int get() = frames.lastIndex
    fun highlighted(row: Int): Boolean = frame.line > 0 && lines[row] == frame.line
}

class PlayerStore(
    private val program: Program,
    private val ports: List<Port>,
    private val speech: Speech,
    preferred: String,
) : Store<PlayerState>(initial(program, ports, speech, preferred)) {
    fun seek(index: Int) = update { copy(index = index.coerceIn(0, last), playing = false) }
    fun next() = seek(state.index + 1)
    fun back() = seek(state.index - 1)

    fun toggle() = update { if (playing) copy(playing = false) else copy(playing = true, index = if (index == last) 0 else index) }

    fun tick() = update { if (index >= last) copy(playing = false) else copy(index = index + 1, playing = index + 1 < last) }

    fun show(language: String) = update { copy(language = language).withCode(program, ports) }

    fun edit(name: String, value: String) {
        val inputs = state.inputs.map { if (it.name == name) it.copy(value = value) else it }
        val run = Animator.arguments(inputs)?.takeIf(::fits)?.let { Animator.run(program, arguments = it) }
        if (run == null || run.error != null) update { copy(inputs = inputs, inputError = true, playing = false) }
        else update { copy(inputs = inputs, inputError = false, frames = Animator(program, speech).frames(run), index = 0, playing = false) }
    }

    private fun fits(arguments: List<Any?>): Boolean =
        arguments.zip(Animator.arguments(program.inputs).orEmpty()).all { (new, original) ->
            when (original) {
                is List<*> -> new is List<*> && new.size in 1..MAX_ITEMS
                is String -> new is String && new.length <= MAX_ITEMS
                is Long -> new is Long && new in 0..999
                else -> true
            }
        }

    companion object {
        const val MAX_ITEMS = 10

        private fun initial(program: Program, ports: List<Port>, speech: Speech, preferred: String): PlayerState {
            val languages = (listOf("Python") + ports.map { it.language }).sortedByDescending { it == preferred }
            return PlayerState(
                frames = Animator(program, speech).frames(Animator.run(program)),
                index = 0,
                inputs = program.inputs,
                inputError = false,
                languages = languages,
                language = preferred.takeIf { it in languages } ?: "Python",
                code = emptyList(),
                lines = emptyList(),
                playing = false,
            ).withCode(program, ports)
        }

        private fun PlayerState.withCode(program: Program, ports: List<Port>): PlayerState {
            val port = ports.firstOrNull { it.language == language }
            val code = (port?.code ?: program.code).lines()
            return copy(code = code, lines = port?.lines ?: List(code.size) { it + 1 })
        }
    }
}

data class ReplayState(
    val frames: List<Frame>,
    val index: Int,
    val firstWrong: Int,
    val code: List<String>,
    val expected: List<Variable>,
    val test: String,
) {
    val frame: Frame get() = frames[index]
    val last: Int get() = frames.lastIndex
    val atMistake: Boolean get() = firstWrong >= 0 && index == firstWrong
    val line: Int get() = if (atMistake && index > 0) frames[index - 1].line else frame.line
}

class ReplayStore internal constructor(program: Program, code: String, arguments: List<Any?>, watch: List<String>, test: String, speech: Speech) :
    Store<ReplayState>(initial(program, code, arguments, watch, test, speech)) {
    fun seek(index: Int) = update { copy(index = index.coerceIn(0, last)) }
    fun next() = seek(state.index + 1)
    fun back() = seek(state.index - 1)

    internal companion object {
        private val RETURNED = Txt("Your code gave back {result}.", "তোমার কোড ফেরত দিল {result}।")

        private data class Change(val name: String, val value: String, val step: Int)

        private fun initial(program: Program, code: String, arguments: List<Any?>, watch: List<String>, test: String, speech: Speech): ReplayState {
            val mine = Animator.run(program, code, arguments)
            val right = Animator.run(program, arguments = arguments)
            val frames = Animator(program.copy(code = code, notes = emptyMap(), finish = RETURNED), speech).frames(mine)
            val (wrong, expected) = compare(changes(mine, watch), changes(right, watch), watch)
            return ReplayState(frames, if (wrong in frames.indices) wrong else 0, wrong, code.lines(), expected, test)
        }

        private fun changes(run: Run, watch: List<String>): Map<String, List<Change>> = watch.associateWith { name ->
            val found = mutableListOf<Change>()
            run.steps.forEachIndexed { index, step ->
                if (name in step.variables) {
                    val value = Values.literal(step.variables[name])
                    if (found.lastOrNull()?.value != value) found += Change(name, value, index)
                }
            }
            found
        }

        private fun compare(mine: Map<String, List<Change>>, right: Map<String, List<Change>>, watch: List<String>): Pair<Int, List<Variable>> {
            val gaps = watch.mapNotNull { name ->
                val a = mine[name].orEmpty()
                val b = right[name].orEmpty()
                if (a.isEmpty()) return@mapNotNull null
                val at = a.indices.firstOrNull { it >= b.size || a[it].value != b[it].value } ?: return@mapNotNull null
                a[at].step to b.getOrNull(at)?.let { Variable(name, it.value) }
            }
            val first = gaps.minByOrNull { it.first } ?: return -1 to emptyList()
            return first.first to listOfNotNull(first.second)
        }
    }
}
