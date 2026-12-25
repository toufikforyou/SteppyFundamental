package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Board
import dev.toufikforyou.steppyfundamental.content.BoardKind
import dev.toufikforyou.steppyfundamental.content.Input
import dev.toufikforyou.steppyfundamental.content.Program
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Txt
import dev.toufikforyou.steppyfundamental.engine.PyTuple
import dev.toufikforyou.steppyfundamental.engine.Python
import dev.toufikforyou.steppyfundamental.engine.Run
import dev.toufikforyou.steppyfundamental.engine.Step
import dev.toufikforyou.steppyfundamental.engine.Values
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

enum class Tone { IDLE, RANGE, ACTIVE, DONE, WRONG }

data class Cell(val label: String, val height: Float, val tone: Tone)

data class Node(val label: String, val x: Float, val y: Float, val tone: Tone)

data class Edge(val fromX: Float, val fromY: Float, val toX: Float, val toY: Float)

data class Variable(val name: String, val value: String)

data class Frame(
    val line: Int,
    val note: String,
    val kind: BoardKind,
    val cells: List<Cell>,
    val nodes: List<Node>,
    val edges: List<Edge>,
    val variables: List<Variable>,
)

internal class Animator(private val program: Program, private val speech: Speech) {
    fun frames(run: Run): List<Frame> {
        val running = run.steps.map { step -> frame(step, note(program.notes[step.line] ?: fallback(step.line), step.variables), finished = false) }
        if (run.error != null || run.steps.isEmpty()) return running
        val last = run.steps.last { it.depth == 1 }
        val final = last.copy(variables = last.variables + inputs(run) + ("result" to run.value))
        return running + frame(final, note(program.finish, final.variables), finished = true)
    }

    private fun fallback(line: Int): Txt =
        if (program.code.lines().getOrNull(line - 1).orEmpty().trim().startsWith("return")) ANSWER else NEXT

    private fun inputs(run: Run): Map<String, Any?> {
        val items = program.board.items
        val value = run.value
        return if (program.board.kind == BoardKind.BARS && value is List<*> && value.size == (run.steps.first().variables[items] as? List<*>)?.size) mapOf(items to value) else emptyMap()
    }

    fun note(text: Txt?, variables: Map<String, Any?>): String = text?.let { fill(it, variables, speech) }.orEmpty()

    private fun frame(step: Step, note: String, finished: Boolean): Frame {
        val board = program.board
        val variables = step.variables
        val items = Python.evaluateOrNull(board.items, variables)
        val context = variables + board.aliases.mapValues { (_, source) ->
            source.split("?:").firstNotNullOfOrNull { Python.evaluateOrNull(it.trim(), variables) }
        }
        fun tone(key: Any?): Tone {
            val scope = context + ("k" to key)
            fun holds(rule: String) = rule != "False" && Python.evaluateOrNull(rule, scope) == true
            return when {
                finished -> if (holds(board.finished)) Tone.DONE else Tone.IDLE
                holds(board.active) -> Tone.ACTIVE
                holds(board.done) -> Tone.DONE
                holds(board.range) -> Tone.RANGE
                else -> Tone.IDLE
            }
        }
        val graph = (items as? Map<*, *>)?.takeIf { board.kind == BoardKind.GRAPH }
        return Frame(
            line = if (finished) 0 else step.line,
            note = note,
            kind = board.kind,
            cells = if (graph == null) cells(items, board, ::tone) else emptyList(),
            nodes = graph?.let { nodes(it, ::tone) }.orEmpty(),
            edges = graph?.let(::edges).orEmpty(),
            variables = variables
                .filterKeys { it != board.items && (finished || it != "result") }
                .filterValues { it !is Map<*, *> || it.size <= 4 }
                .map { (name, value) -> Variable(name, Values.literal(value)) }
                .takeLast(MAX_VARIABLES),
        )
    }

    private fun cells(items: Any?, board: Board, tone: (Any?) -> Tone): List<Cell> {
        val values: List<Any?> = when (items) {
            is List<*> -> items
            is PyTuple -> items.items
            is String -> items.map { it.toString() }
            else -> emptyList()
        }
        val largest = values.maxOfOrNull { abs((it as? Number)?.toDouble() ?: 0.0) }?.takeIf { it > 0 } ?: 1.0
        return values.mapIndexed { index, value ->
            val height = if (board.kind == BoardKind.BARS && value is Number) max(0.0, value.toDouble()) / largest else 1.0
            val label = if (value is List<*> && value.isEmpty()) "" else if (value is List<*>) value.joinToString(" ") { Values.show(it) } else Values.show(value)
            Cell(label, height.toFloat(), tone(index.toLong()))
        }
    }

    private fun place(index: Int, count: Int): Pair<Float, Float> {
        val angle = 2 * PI * index / count - PI / 2
        return (0.5 + 0.4 * cos(angle)).toFloat() to (0.5 + 0.4 * sin(angle)).toFloat()
    }

    private fun nodes(graph: Map<*, *>, tone: (Any?) -> Tone): List<Node> = graph.keys.mapIndexed { index, key ->
        val (x, y) = place(index, graph.size)
        Node(Values.show(key), x, y, tone(key))
    }

    private fun edges(graph: Map<*, *>): List<Edge> {
        val keys = graph.keys.toList()
        return graph.entries.flatMap { (from, near) ->
            (near as? List<*>).orEmpty().filter { keys.indexOf(from) < keys.indexOf(it) }.map { to ->
                val a = place(keys.indexOf(from), keys.size)
                val b = place(keys.indexOf(to), keys.size)
                Edge(a.first, a.second, b.first, b.second)
            }
        }
    }

    companion object {
        private const val MAX_VARIABLES = 6
        private val ANSWER = Txt("Give back the answer.", "উত্তরটা ফেরত দাও।")
        private val NEXT = Txt("This line runs next.", "এবার এই লাইনটা চলবে।")
        private val HOLE = Regex("""\{([^{}]+)\}""")

        fun fill(text: Txt, variables: Map<String, Any?>, speech: Speech): String =
            HOLE.replace(text.of(speech)) { match -> Values.show(Python.evaluateOrNull(match.groupValues[1], variables)) }

        fun arguments(inputs: List<Input>): List<Any?>? = inputs.map { input ->
            try {
                Values.parse(input.value)
            } catch (_: Exception) {
                return null
            }
        }

        fun run(program: Program, code: String = program.code, arguments: List<Any?> = arguments(program.inputs).orEmpty()): Run =
            Python.call(code, program.function, arguments, traced = true)
    }
}
