package dev.toufikforyou.steppyfundamental.content

enum class BoardKind { BARS, CELLS, GRAPH, VALUES }

data class Board(
    val kind: BoardKind,
    val items: String = "",
    val active: String = "False",
    val range: String = "False",
    val done: String = "False",
    val finished: String = "False",
    val aliases: Map<String, String> = emptyMap(),
)

data class Input(val name: String, val value: String) {
    val editable: Boolean get() = !value.startsWith("{")
}

data class Decision(val question: Txt, val yes: Txt, val no: Txt)

data class Program(
    val code: String,
    val function: String,
    val inputs: List<Input>,
    val board: Board,
    val notes: Map<Int, Txt> = emptyMap(),
    val finish: Txt = Txt("Done. The answer is {result}.", "শেষ। উত্তর {result}।"),
)

data class Port(val language: String, val code: String, val lines: List<Int>)

data class Algorithm(
    val id: String,
    val name: Txt,
    val summary: Txt,
    val family: Family,
    val cost: String,
    val program: Program,
    val decisions: Map<Int, Decision> = emptyMap(),
    val ports: List<Port> = emptyList(),
)

enum class Family(val label: Txt) {
    SEARCH(Txt("Search", "খোঁজা")),
    SORT(Txt("Sort", "সাজানো")),
    STRUCTURE(Txt("Structure", "কাঠামো")),
    GRAPH(Txt("Graph", "গ্রাফ")),
    PATTERN(Txt("Pattern", "প্যাটার্ন")),
}

enum class ExerciseKind { HAND, TRACE, PREDICT, ARRANGE, WRITE }

data class Case(val args: String, val answer: String)

data class Exercise(
    val kind: ExerciseKind,
    val prompt: Txt,
    val why: Txt,
    val code: String = "",
    val watch: String = "",
    val algorithm: String = "",
    val options: List<String> = emptyList(),
    val answer: Int = 0,
    val extra: List<String> = emptyList(),
    val function: String = "",
    val cases: List<Case> = emptyList(),
    val solution: String = "",
)

data class Lesson(
    val id: String,
    val title: Txt,
    val summary: Txt,
    val idea: Txt,
    val exercises: List<Exercise>,
)

data class Stage(val number: Int, val name: Txt, val lessons: List<Lesson>)

enum class Source(val label: String) { STEPPY("Steppy"), CODEFORCES("Codeforces"), LEETCODE("LeetCode") }

data class Problem(
    val id: String,
    val name: Txt,
    val source: Source,
    val topic: Txt,
    val level: Txt,
    val statement: Txt = Txt("", ""),
    val hint: Txt = Txt("", ""),
    val starter: String = "",
    val program: Program? = null,
    val cases: List<Case> = emptyList(),
    val watch: List<String> = emptyList(),
    val window: Int = 0,
    val url: String = "",
    val code: String = "",
) {
    val linked: Boolean get() = source != Source.STEPPY
}

enum class Support { LATER, READ, FULL }

data class CodeLanguage(val name: String, val support: Support)
