package dev.toufikforyou.steppyfundamental.design

data class Span(val start: Int, val end: Int, val color: Long)

object Highlighter {
    private const val KEYWORD = 0xFFB8A9FF
    private const val STRING = 0xFF5ADBA0
    private const val NUMBER = 0xFFFFB020
    private const val FUNCTION = 0xFF4DB2F5

    private val token = Regex("""'[^'\n]*'?|"[^"\n]*"?|[A-Za-z_]\w*|\d+(\.\d+)?""")
    private val keywords = setOf(
        "for", "in", "if", "elif", "else", "while", "def", "return", "and", "or", "not", "is", "break", "continue", "pass", "True", "False", "None",
        "int", "fun", "var", "val", "let", "const", "function", "until", "downTo", "void", "new", "static", "true", "false", "null", "auto", "bool",
        "boolean", "String", "vector", "List", "MutableList", "of", "step",
    )

    fun spans(code: String): List<Span> = token.findAll(code).mapNotNull { match ->
        val text = match.value
        val color = when {
            text.first() == '"' || text.first() == '\'' -> STRING
            text.first().isDigit() -> NUMBER
            text in keywords -> KEYWORD
            code.getOrNull(match.range.last + 1) == '(' -> FUNCTION
            else -> null
        }
        color?.let { Span(match.range.first, match.range.last + 1, it) }
    }.toList()
}
