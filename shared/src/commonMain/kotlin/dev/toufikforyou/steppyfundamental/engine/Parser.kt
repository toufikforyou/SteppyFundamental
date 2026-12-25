package dev.toufikforyou.steppyfundamental.engine

internal class Parser(private val tokens: List<Token>) {
    private var at = 0
    private val token get() = tokens[at]

    fun program(): List<Stmt> = buildList {
        while (token.type != TokenType.END) addAll(statement())
    }

    fun expressionOnly(): Expr {
        val value = expressions()
        if (token.type == TokenType.NEWLINE) at++
        if (token.type != TokenType.END) unexpected()
        return value
    }

    private fun statement(): List<Stmt> {
        val line = token.line
        if (token.type == TokenType.INDENT) throw CodeError(line, "This line is indented too far")
        if (token.type == TokenType.NAME) {
            when (token.text) {
                "if" -> { at++; return listOf(ifStatement(line)) }
                "while" -> { at++; val test = expression(); return listOf(While(line, test, block())) }
                "for" -> {
                    at++
                    val target = targets()
                    word("in")
                    val source = expressions()
                    return listOf(For(line, target, source, block()))
                }
                "def" -> { at++; return listOf(define(line)) }
                "class", "try", "with", "lambda", "raise", "global", "yield", "async" -> throw CodeError(line, "\"${token.text}\" is not supported yet")
                "elif", "else" -> throw CodeError(line, "\"${token.text}\" has no matching if")
            }
        }
        val result = simple(line)
        if (token.type != TokenType.NEWLINE) unexpected()
        at++
        return listOfNotNull(result)
    }

    private fun simple(line: Int): Stmt? {
        if (token.type == TokenType.NAME) {
            when (token.text) {
                "pass" -> { at++; return Pass(line) }
                "break" -> { at++; return Break(line) }
                "continue" -> { at++; return Continue(line) }
                "return" -> { at++; return Return(line, if (token.type == TokenType.NEWLINE) null else expressions()) }
                "import", "from" -> {
                    while (token.type != TokenType.NEWLINE) at++
                    return null
                }
            }
        }
        val first = expressions()
        if (token.type == TokenType.OP && token.text.length > 1 && token.text.endsWith("=") && token.text !in COMPARISONS) {
            val op = token.text.dropLast(1)
            at++
            return Update(line, assignable(first, line), op, expressions())
        }
        val targets = mutableListOf<Expr>()
        var value = first
        while (take("=")) {
            targets += assignable(value, line)
            value = expressions()
        }
        return if (targets.isEmpty()) ExprStmt(line, value) else Assign(line, targets, value)
    }

    private fun assignable(target: Expr, line: Int): Expr {
        val valid = when (target) {
            is Name, is Index -> true
            is TupleExpr -> target.items.all { it is Name || it is Index }
            else -> false
        }
        if (!valid) throw CodeError(line, "Only a name or a list position can go on the left of =")
        return target
    }

    private fun ifStatement(line: Int): If {
        val test = expression()
        val body = block()
        val nextLine = token.line
        val otherwise = when {
            isWord("elif") -> { at++; listOf(ifStatement(nextLine)) }
            isWord("else") -> { at++; block() }
            else -> emptyList()
        }
        return If(line, test, body, otherwise)
    }

    private fun define(line: Int): Define {
        val name = name()
        expect("(")
        val params = mutableListOf<Pair<String, Expr?>>()
        while (!isOp(")")) {
            val param = name()
            if (take(":")) expression()
            params += param to if (take("=")) expression() else null
            if (!take(",")) break
        }
        expect(")")
        if (take("->")) expression()
        return Define(line, name, params, block())
    }

    private fun block(): List<Stmt> {
        val line = token.line
        if (!take(":")) throw CodeError(line, "This line needs a : at the end")
        if (token.type != TokenType.NEWLINE) {
            val single = simple(line)
            if (token.type != TokenType.NEWLINE) unexpected()
            at++
            return listOfNotNull(single)
        }
        at++
        if (token.type != TokenType.INDENT) throw CodeError(line, "The next line must be indented")
        at++
        return buildList {
            while (token.type != TokenType.DEDENT && token.type != TokenType.END) addAll(statement())
            if (token.type == TokenType.DEDENT) at++
        }
    }

    private fun targets(): Expr {
        val items = mutableListOf<Expr>(Name(name()))
        while (take(",")) items += Name(name())
        return items.singleOrNull() ?: TupleExpr(items)
    }

    private fun expressions(): Expr {
        val first = expression()
        if (!isOp(",")) return first
        val items = mutableListOf(first)
        while (take(",")) {
            if (token.type == TokenType.NEWLINE || isOp(")") || isOp("=")) break
            items += expression()
        }
        return TupleExpr(items)
    }

    private fun expression(): Expr {
        val value = or()
        if (!isWord("if")) return value
        at++
        val test = or()
        word("else")
        return Choice(test, value, expression())
    }

    private fun or(): Expr {
        var left = and()
        while (isWord("or")) { at++; left = Logic(false, left, and()) }
        return left
    }

    private fun and(): Expr {
        var left = not()
        while (isWord("and")) { at++; left = Logic(true, left, not()) }
        return left
    }

    private fun not(): Expr {
        if (!isWord("not")) return comparison()
        at++
        return Not(not())
    }

    private fun comparison(): Expr {
        val first = sum()
        val rest = mutableListOf<Pair<String, Expr>>()
        while (true) {
            val op = when {
                token.type == TokenType.OP && token.text in COMPARISONS -> token.text.also { at++ }
                isWord("in") -> "in".also { at++ }
                isWord("not") && tokens[at + 1].text == "in" -> "not in".also { at += 2 }
                isWord("is") -> {
                    at++
                    if (isWord("not")) "!=".also { at++ } else "=="
                }
                else -> break
            }
            rest += op to sum()
        }
        return if (rest.isEmpty()) first else Compare(first, rest)
    }

    private fun sum(): Expr = leftToRight(setOf("+", "-"), ::product)

    private fun product(): Expr = leftToRight(setOf("*", "/", "//", "%"), ::unary)

    private inline fun leftToRight(ops: Set<String>, next: () -> Expr): Expr {
        var left = next()
        while (token.type == TokenType.OP && token.text in ops) {
            val op = token.text
            at++
            left = Binary(op, left, next())
        }
        return left
    }

    private fun unary(): Expr = when {
        take("-") -> Negate(unary())
        take("+") -> unary()
        else -> power()
    }

    private fun power(): Expr {
        val base = postfix()
        return if (take("**")) Binary("**", base, unary()) else base
    }

    private fun postfix(): Expr {
        var value = atom()
        while (true) {
            value = when {
                take("(") -> call(value)
                take("[") -> subscript(value)
                take(".") -> Attribute(value, name())
                else -> return value
            }
        }
    }

    private fun call(target: Expr): Expr {
        val args = mutableListOf<Expr>()
        val named = mutableMapOf<String, Expr>()
        while (!isOp(")")) {
            if (token.type == TokenType.NAME && tokens[at + 1].text == "=" && tokens[at + 1].type == TokenType.OP) {
                val key = name()
                at++
                named[key] = expression()
            } else {
                val value = expression()
                args += if (isWord("for")) comprehension(value) else value
            }
            if (!take(",")) break
        }
        expect(")")
        return Call(target, args, named)
    }

    private fun subscript(target: Expr): Expr {
        val from = if (isOp(":")) null else expressions()
        if (take("]")) return Index(target, from!!)
        expect(":")
        val to = if (isOp(":") || isOp("]")) null else expression()
        val step = if (take(":") && !isOp("]")) expression() else null
        expect("]")
        return Slice(target, from, to, step)
    }

    private fun comprehension(item: Expr): Expr {
        word("for")
        val target = targets()
        word("in")
        val source = or()
        val filter = if (isWord("if")) { at++; or() } else null
        return Comprehension(item, target, source, filter)
    }

    private fun atom(): Expr {
        val current = token
        at++
        return when (current.type) {
            TokenType.NUMBER -> Literal(if ('.' in current.text) current.text.toDoubleOrNull() ?: bad(current) else current.text.toLongOrNull() ?: throw CodeError(current.line, "This number is too big"))
            TokenType.STRING -> Literal(current.text)
            TokenType.FSTRING -> format(current)
            TokenType.NAME -> when (current.text) {
                "True" -> Literal(true)
                "False" -> Literal(false)
                "None" -> Literal(null)
                in RESERVED -> bad(current)
                else -> Name(current.text)
            }
            TokenType.OP -> when (current.text) {
                "(" -> group()
                "[" -> list()
                "{" -> braces()
                else -> bad(current)
            }
            else -> bad(current)
        }
    }

    private fun group(): Expr {
        if (take(")")) return TupleExpr(emptyList())
        val value = expressions()
        expect(")")
        return value
    }

    private fun list(): Expr {
        if (take("]")) return ListExpr(emptyList())
        val first = expression()
        if (isWord("for")) return comprehension(first).also { expect("]") }
        val items = mutableListOf(first)
        while (take(",") && !isOp("]")) items += expression()
        expect("]")
        return ListExpr(items)
    }

    private fun braces(): Expr {
        if (take("}")) return DictExpr(emptyList())
        val first = expression()
        if (!take(":")) {
            val items = mutableListOf(first)
            while (take(",") && !isOp("}")) items += expression()
            expect("}")
            return SetExpr(items)
        }
        val items = mutableListOf(first to expression())
        while (take(",") && !isOp("}")) {
            val key = expression()
            expect(":")
            items += key to expression()
        }
        expect("}")
        return DictExpr(items)
    }

    private fun format(source: Token): Expr {
        val parts = mutableListOf<Expr>()
        var rest = source.text
        while (rest.isNotEmpty()) {
            val open = rest.indexOf('{')
            if (open < 0) {
                parts += Literal(rest)
                break
            }
            if (open > 0) parts += Literal(rest.substring(0, open))
            val close = rest.indexOf('}', open)
            if (close < 0) throw CodeError(source.line, "A { in this text is never closed")
            parts += Parser(Lexer(rest.substring(open + 1, close)).read()).expressionOnly()
            rest = rest.substring(close + 1)
        }
        return Format(parts)
    }

    private fun name(): String {
        if (token.type != TokenType.NAME || token.text in RESERVED) unexpected()
        return tokens[at++].text
    }

    private fun word(text: String) {
        if (!isWord(text)) throw CodeError(token.line, "\"$text\" is missing on this line")
        at++
    }

    private fun isWord(text: String) = token.type == TokenType.NAME && token.text == text
    private fun isOp(text: String) = token.type == TokenType.OP && token.text == text
    private fun take(op: String): Boolean = isOp(op).also { if (it) at++ }
    private fun expect(op: String) { if (!take(op)) throw CodeError(token.line, "\"$op\" is missing on this line") }
    private fun unexpected(): Nothing = bad(token)

    private fun bad(token: Token): Nothing = throw CodeError(
        token.line,
        if (token.text.isBlank()) "This line is not finished" else "\"${token.text}\" is not expected here",
    )

    private companion object {
        val COMPARISONS = setOf("==", "!=", "<", ">", "<=", ">=")
        val RESERVED = setOf("if", "elif", "else", "for", "while", "def", "return", "in", "and", "or", "not", "is", "pass", "break", "continue", "import", "from", "class", "lambda")
    }
}
