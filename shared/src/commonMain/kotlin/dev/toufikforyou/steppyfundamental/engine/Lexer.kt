package dev.toufikforyou.steppyfundamental.engine

internal enum class TokenType { NAME, NUMBER, STRING, FSTRING, OP, NEWLINE, INDENT, DEDENT, END }

internal data class Token(val type: TokenType, val text: String, val line: Int)

class CodeError(val line: Int, override val message: String) : Exception(message)

internal class Lexer(private val source: String) {
    private val tokens = mutableListOf<Token>()
    private val indents = ArrayDeque(listOf(0))
    private var depth = 0

    fun read(): List<Token> {
        source.replace("\t", "    ").lines().forEachIndexed { index, raw -> readLine(raw, index + 1) }
        val last = source.lines().size
        if (depth > 0) throw CodeError(last, "A bracket is still open")
        while (indents.last() > 0) {
            indents.removeLast()
            tokens += Token(TokenType.DEDENT, "", last)
        }
        tokens += Token(TokenType.END, "", last)
        return tokens
    }

    private fun readLine(raw: String, line: Int) {
        var at = raw.indexOfFirst { it != ' ' }
        if (at < 0 || raw[at] == '#') return
        if (depth == 0) readIndent(at, line)
        while (at < raw.length) {
            val c = raw[at]
            when {
                c == ' ' -> at++
                c == '#' -> at = raw.length
                c.isDigit() || c == '.' && raw.getOrNull(at + 1)?.isDigit() == true -> {
                    val end = scan(raw, at) { it.isDigit() || it == '.' || it == '_' }
                    tokens += Token(TokenType.NUMBER, raw.substring(at, end).replace("_", ""), line)
                    at = end
                }
                (c == 'f' || c == 'F') && raw.getOrNull(at + 1).let { it == '"' || it == '\'' } -> at = readString(raw, at + 1, line, TokenType.FSTRING)
                c == '"' || c == '\'' -> at = readString(raw, at, line, TokenType.STRING)
                c.isLetter() || c == '_' -> {
                    val end = scan(raw, at) { it.isLetterOrDigit() || it == '_' }
                    tokens += Token(TokenType.NAME, raw.substring(at, end), line)
                    at = end
                }
                else -> {
                    val op = OPERATORS.firstOrNull { raw.startsWith(it, at) } ?: throw CodeError(line, "\"$c\" is not expected here")
                    if (op in OPENERS) depth++
                    if (op in CLOSERS && --depth < 0) throw CodeError(line, "There is an extra \"$op\"")
                    tokens += Token(TokenType.OP, op, line)
                    at += op.length
                }
            }
        }
        if (depth == 0) tokens += Token(TokenType.NEWLINE, "", line)
    }

    private fun readIndent(width: Int, line: Int) {
        if (width > indents.last()) {
            indents.addLast(width)
            tokens += Token(TokenType.INDENT, "", line)
        }
        while (width < indents.last()) {
            indents.removeLast()
            tokens += Token(TokenType.DEDENT, "", line)
        }
        if (width != indents.last()) throw CodeError(line, "This line's indent does not match the lines above")
    }

    private fun readString(raw: String, start: Int, line: Int, type: TokenType): Int {
        val quote = raw[start]
        val text = StringBuilder()
        var at = start + 1
        while (at < raw.length && raw[at] != quote) {
            if (raw[at] == '\\' && at + 1 < raw.length) {
                at++
                text.append(when (raw[at]) { 'n' -> '\n'; 't' -> '\t'; else -> raw[at] })
            } else {
                text.append(raw[at])
            }
            at++
        }
        if (at >= raw.length) throw CodeError(line, "This text has no closing quote")
        tokens += Token(type, text.toString(), line)
        return at + 1
    }

    private inline fun scan(raw: String, start: Int, accept: (Char) -> Boolean): Int {
        var at = start
        while (at < raw.length && accept(raw[at])) at++
        return at
    }

    private companion object {
        val OPERATORS = listOf("**=", "//=", "**", "//", "==", "!=", "<=", ">=", "+=", "-=", "*=", "/=", "%=", "->", "+", "-", "*", "/", "%", "<", ">", "=", "(", ")", "[", "]", "{", "}", ",", ":", ".")
        val OPENERS = setOf("(", "[", "{")
        val CLOSERS = setOf(")", "]", "}")
    }
}
