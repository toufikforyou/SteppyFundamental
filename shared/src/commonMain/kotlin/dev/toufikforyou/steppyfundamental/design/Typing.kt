package dev.toufikforyou.steppyfundamental.design

data class Typed(val text: String, val cursor: Int)

object Typing {
    private const val INDENT = "    "
    val keys: List<String> = listOf("Tab", "( )", "[ ]", ":", "=", "<", ">")

    fun newline(text: String, start: Int, end: Int): Typed {
        val line = text.substring(0, start).substringAfterLast('\n')
        val indent = line.takeWhile { it == ' ' } + if (line.trimEnd().endsWith(":")) INDENT else ""
        return replace(text, start, end, "\n$indent", indent.length + 1)
    }

    fun press(key: String, text: String, start: Int, end: Int): Typed = when (key) {
        "Tab" -> replace(text, start, end, INDENT, INDENT.length)
        "( )" -> replace(text, start, end, "()", 1)
        "[ ]" -> replace(text, start, end, "[]", 1)
        else -> replace(text, start, end, key, key.length)
    }

    fun backspace(text: String, cursor: Int): Typed? {
        val line = text.substring(0, cursor).substringAfterLast('\n')
        if (line.isEmpty() || line.isNotBlank() || line.length % INDENT.length != 0) return null
        return replace(text, cursor - INDENT.length, cursor, "", 0)
    }

    private fun replace(text: String, start: Int, end: Int, added: String, move: Int) =
        Typed(text.replaceRange(start, end, added), start + move)
}
