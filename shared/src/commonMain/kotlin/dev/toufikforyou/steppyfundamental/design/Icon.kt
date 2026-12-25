package dev.toufikforyou.steppyfundamental.design

import dev.toufikforyou.steppyfundamental.content.Family

data class Dot(val x: Float, val y: Float)

data class Line(val dots: List<Dot>, val closed: Boolean)

enum class Icon(private val data: String, val solid: Boolean = false) {
    PATH("M2 22v-7h7V9h7V3h8v19z"),
    ALGORITHMS("M3 22V10h5v12zM11 22V3h5v19zM19 22v-8h5v8z"),
    SOLVE("M3 4h20v16H3zM8 9l3 3-3 3M14 15h5"),
    REVIEW("M22 13v4l-4 4H9l-4-4V9l4-4h9l4 4M22 3v6h-6"),
    ME("M9 3h8v8H9zM4 22v-7h18v7"),
    CLOSE("M5 5l16 16M21 5L5 21"),
    BACK("M12 5L4 13l8 8M4 13h19"),
    PREVIOUS("M16 5l-8 8 8 8"),
    NEXT("M10 5l8 8-8 8"),
    STEP_BACK("M19 4v18L6 13z", solid = true),
    STEP_FORWARD("M7 4v18l13-9z", solid = true),
    TICK("M5 14l5 5 11-12"),
    SEARCH("M9 4h5l4 4v5l-4 4H9l-4-4V8zM16 15l7 7"),
    SORT("M4 23v-6M10 23v-10M16 23V9M22 23V3"),
    STRUCTURE("M4 5h18M4 13h18M4 21h18"),
    GRAPH("M6 6h4v4H6zM17 4h4v4h-4zM11 18h4v4h-4zM10 8l7-2M9 10l3 8M18 8l-4 10"),
    PATTERN("M4 20V8M4 8l-3 4M4 8l3 4M22 20V8M22 8l-3 4M22 8l3 4M8 21h10");

    val lines: List<Line> by lazy(::read)

    private fun read(): List<Line> {
        val found = mutableListOf<Line>()
        var dots = mutableListOf<Dot>()
        fun end(closed: Boolean) {
            if (dots.size > 1) found += Line(dots, closed)
            dots = mutableListOf()
        }
        PART.findAll(data).forEach { part ->
            val command = part.groupValues[1].single()
            val numbers = NUMBER.findAll(part.groupValues[2]).map { it.value.toFloat() }.toList()
            when (command) {
                'M' -> {
                    end(closed = false)
                    dots += Dot(numbers[0], numbers[1])
                }
                'L' -> numbers.chunked(2).forEach { (x, y) -> dots += Dot(x, y) }
                'l' -> numbers.chunked(2).forEach { (x, y) -> dots += Dot(dots.last().x + x, dots.last().y + y) }
                'H' -> numbers.forEach { dots += Dot(it, dots.last().y) }
                'h' -> numbers.forEach { dots += Dot(dots.last().x + it, dots.last().y) }
                'V' -> numbers.forEach { dots += Dot(dots.last().x, it) }
                'v' -> numbers.forEach { dots += Dot(dots.last().x, dots.last().y + it) }
                'z' -> end(closed = true)
            }
        }
        end(closed = false)
        return found
    }

    companion object {
        const val SIZE = 26
        private val PART = Regex("([A-Za-z])([^A-Za-z]*)")
        private val NUMBER = Regex("-?\\d+(\\.\\d+)?")

        fun of(family: Family): Icon = when (family) {
            Family.SEARCH -> SEARCH
            Family.SORT -> SORT
            Family.STRUCTURE -> STRUCTURE
            Family.GRAPH -> GRAPH
            Family.PATTERN -> PATTERN
        }
    }
}
