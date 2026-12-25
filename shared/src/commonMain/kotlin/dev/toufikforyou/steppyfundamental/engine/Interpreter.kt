package dev.toufikforyou.steppyfundamental.engine

import kotlin.math.pow

data class Step(val line: Int, val variables: Map<String, Any?>, val depth: Int, val output: String)

internal class Interpreter(private val traced: Boolean, private val maxSteps: Int = MAX_STEPS) {
    private class Scope(val variables: MutableMap<String, Any?>, val depth: Int)
    private class BreakSignal : Exception()
    private class ContinueSignal : Exception()
    private class ReturnSignal(val value: Any?) : Exception()

    val steps = mutableListOf<Step>()
    val output = StringBuilder()
    private val globals = linkedMapOf<String, Any?>()
    private val builtins = Builtins(output, ::iterate, ::call).table
    private var scope = Scope(globals, 0)
    private var count = 0
    private var line = 1

    fun execute(program: List<Stmt>) = guard { run(program) }

    fun invoke(name: String, args: List<Any?>): Any? = guard {
        val function = globals[name] as? PyFunction ?: throw CodeError(1, "There is no function called $name")
        call(function, args, emptyMap())
    }

    fun evaluate(expr: Expr, variables: Map<String, Any?>): Any? = guard {
        globals.putAll(variables)
        eval(expr)
    }

    private inline fun <T> guard(block: () -> T): T = try {
        block()
    } catch (_: ReturnSignal) {
        throw CodeError(line, "return only works inside a function")
    } catch (_: BreakSignal) {
        throw CodeError(line, "break only works inside a loop")
    } catch (_: ContinueSignal) {
        throw CodeError(line, "continue only works inside a loop")
    }

    private fun run(block: List<Stmt>) = block.forEach(::run)

    private fun visit(statement: Stmt) {
        line = statement.line
        if (++count > maxSteps) throw CodeError(line, "This runs for too long. Is there a loop that never ends?")
        if (traced && steps.size < MAX_TRACE) steps += snapshot(statement.line)
    }

    fun snapshot(at: Int): Step {
        val visible = scope.variables.filterValues { it !is PyFunction && it !is PyBuiltin }
        return Step(at, visible.mapValues { Values.copy(it.value) }, scope.depth, output.toString())
    }

    private fun run(statement: Stmt) {
        if (statement !is Define) visit(statement)
        when (statement) {
            is ExprStmt -> eval(statement.value)
            is Assign -> {
                val value = eval(statement.value)
                statement.targets.forEach { assign(it, value) }
            }
            is Update -> assign(statement.target, update(eval(statement.target), statement.op, eval(statement.value)))
            is If -> run(if (truth(eval(statement.test))) statement.body else statement.otherwise)
            is While -> {
                var first = true
                while (true) {
                    if (!first) visit(statement)
                    first = false
                    if (!truth(eval(statement.test))) break
                    if (!loop(statement.body)) break
                }
            }
            is For -> {
                var first = true
                for (item in iterate(eval(statement.source))) {
                    if (!first) visit(statement)
                    first = false
                    assign(statement.target, item)
                    if (!loop(statement.body)) break
                }
            }
            is Define -> scope.variables[statement.name] = PyFunction(statement, statement.params.map { it.second?.let(::eval) })
            is Return -> throw ReturnSignal(statement.value?.let(::eval))
            is Break -> throw BreakSignal()
            is Continue -> throw ContinueSignal()
            is Pass -> Unit
        }
    }

    private fun loop(body: List<Stmt>): Boolean = try {
        run(body)
        true
    } catch (_: ContinueSignal) {
        true
    } catch (_: BreakSignal) {
        false
    }

    private fun update(current: Any?, op: String, value: Any?): Any? {
        if (op == "+" && current is MutableList<*> && value is List<*>) {
            @Suppress("UNCHECKED_CAST")
            (current as MutableList<Any?>).addAll(value.toList())
            return current
        }
        return binary(op, current, value)
    }

    private fun assign(target: Expr, value: Any?) {
        when (target) {
            is Name -> scope.variables[target.id] = value
            is TupleExpr -> {
                val items = iterate(value).toList()
                if (items.size != target.items.size) fail("${target.items.size} names need ${target.items.size} values, but there are ${items.size}")
                target.items.zip(items).forEach { (item, part) -> assign(item, part) }
            }
            is Index -> store(eval(target.target), eval(target.key), value)
            else -> fail("This cannot be changed")
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun store(container: Any?, key: Any?, value: Any?) {
        when (container) {
            is MutableList<*> -> (container as MutableList<Any?>)[position(container.size, key)] = value
            is MutableMap<*, *> -> (container as MutableMap<Any?, Any?>)[key] = value
            else -> fail("${kind(container)} cannot be changed by position")
        }
    }

    private fun eval(expr: Expr): Any? = when (expr) {
        is Literal -> expr.value
        is Name -> lookup(expr.id)
        is ListExpr -> expr.items.mapTo(mutableListOf(), ::eval)
        is TupleExpr -> PyTuple(expr.items.map(::eval))
        is SetExpr -> expr.items.mapTo(linkedSetOf(), ::eval)
        is DictExpr -> expr.items.associateTo(linkedMapOf()) { (key, value) -> eval(key) to eval(value) }
        is Binary -> binary(expr.op, eval(expr.left), eval(expr.right))
        is Negate -> when (val value = eval(expr.value)) {
            is Long -> -value
            is Double -> -value
            else -> fail("- needs a number, not ${kind(value)}")
        }
        is Not -> !truth(eval(expr.value))
        is Logic -> eval(expr.left).let { left -> if (truth(left) == expr.and) eval(expr.right) else left }
        is Compare -> compare(expr)
        is Call -> callExpr(expr)
        is Attribute -> fail("Add () after .${expr.name}")
        is Index -> index(eval(expr.target), eval(expr.key))
        is Slice -> slice(eval(expr.target), expr)
        is Choice -> eval(if (truth(eval(expr.test))) expr.yes else expr.no)
        is Comprehension -> comprehension(expr)
        is Format -> expr.parts.joinToString("") { Values.show(eval(it)) }
    }

    private fun lookup(name: String): Any? = when {
        scope.variables.containsKey(name) -> scope.variables[name]
        globals.containsKey(name) -> globals[name]
        builtins.containsKey(name) -> builtins[name]
        else -> fail("$name has no value yet")
    }

    private fun comprehension(expr: Comprehension): Any? {
        val outer = scope
        val source = iterate(eval(expr.source))
        scope = Scope(outer.variables.toMutableMap(), outer.depth)
        try {
            val result = mutableListOf<Any?>()
            for (item in source) {
                assign(expr.target, item)
                if (++count > maxSteps) fail("This runs for too long")
                if (expr.filter == null || truth(eval(expr.filter))) result += eval(expr.item)
            }
            return result
        } finally {
            scope = outer
        }
    }

    private fun callExpr(expr: Call): Any? {
        val args = expr.args.map(::eval)
        val named = expr.named.mapValues { eval(it.value) }
        if (expr.target is Attribute) return Methods.call(eval(expr.target.target), expr.target.name, args, ::fail, ::iterate)
        return call(eval(expr.target), args, named)
    }

    private fun call(target: Any?, args: List<Any?>, named: Map<String, Any?>): Any? {
        if (target is PyBuiltin) {
            return try {
                target.run(args, named)
            } catch (error: IndexOutOfBoundsException) {
                fail("${target.name}() needs more values inside the brackets")
            } catch (error: IllegalArgumentException) {
                fail(error.message ?: "${target.name}() cannot use that value")
            }
        }
        val function = target as? PyFunction ?: fail("${kind(target)} is not a function")
        val params = function.define.params
        if (args.size > params.size) fail("${function.define.name}() takes ${params.size} values, but got ${args.size}")
        if (scope.depth >= MAX_DEPTH) fail("Too many calls inside calls. Does it ever stop calling itself?")
        val outer = scope
        val callLine = line
        val variables = linkedMapOf<String, Any?>()
        params.forEachIndexed { index, (name, default) ->
            variables[name] = when {
                index < args.size -> args[index]
                name in named -> named[name]
                default != null -> function.defaults[index]
                else -> fail("${function.define.name}() is missing $name")
            }
        }
        scope = Scope(variables, outer.depth + 1)
        try {
            run(function.define.body)
            return null
        } catch (signal: ReturnSignal) {
            return signal.value
        } finally {
            scope = outer
            line = callLine
        }
    }

    private fun compare(expr: Compare): Boolean {
        var left = eval(expr.first)
        for ((op, next) in expr.rest) {
            val right = eval(next)
            val holds = when (op) {
                "==" -> Values.same(left, right)
                "!=" -> !Values.same(left, right)
                "in" -> contains(right, left)
                "not in" -> !contains(right, left)
                else -> order(left, right).let { when (op) { "<" -> it < 0; ">" -> it > 0; "<=" -> it <= 0; else -> it >= 0 } }
            }
            if (!holds) return false
            left = right
        }
        return true
    }

    private fun contains(container: Any?, item: Any?): Boolean = when (container) {
        is String -> container.contains(item as? String ?: fail("in needs text on both sides"))
        is Set<*> -> item in container
        is Map<*, *> -> container.containsKey(item)
        else -> iterate(container).any { Values.same(it, item) }
    }

    private fun order(a: Any?, b: Any?): Int = Ordering.compare(a, b) ?: fail("${kind(a)} and ${kind(b)} cannot be compared")

    private fun binary(op: String, a: Any?, b: Any?): Any? {
        val left = if (a is Boolean) (if (a) 1L else 0L) else a
        val right = if (b is Boolean) (if (b) 1L else 0L) else b
        if (left is Long && right is Long) return whole(op, left, right)
        if (left is Number && right is Number) return decimal(op, left.toDouble(), right.toDouble())
        return when {
            op == "+" && left is String && right is String -> left + right
            op == "+" && left is List<*> && right is List<*> -> (left + right).toMutableList()
            op == "+" && left is PyTuple && right is PyTuple -> PyTuple(left.items + right.items)
            op == "*" && left is String && right is Long -> repeat(left.length, right).let { left.repeat(it) }
            op == "*" && left is Long && right is String -> repeat(right.length, left).let { right.repeat(it) }
            op == "*" && left is List<*> && right is Long -> MutableList(repeat(left.size, right) * left.size) { left[it % left.size] }
            op == "+" && (left is String || right is String) -> fail("Text and ${kind(if (left is String) right else left)} cannot be added. Use str() first")
            else -> fail("$op does not work on ${kind(left)} and ${kind(right)}")
        }
    }

    private fun repeat(size: Int, times: Long): Int {
        if (times <= 0 || size == 0) return 0
        if (times > 100_000 / size) fail("That is too long to build here")
        return times.toInt()
    }

    private fun whole(op: String, a: Long, b: Long): Any = when (op) {
        "+" -> (a + b).also { if ((a xor it) and (b xor it) < 0) tooBig() }
        "-" -> (a - b).also { if ((a xor b) and (a xor it) < 0) tooBig() }
        "*" -> (a * b).also { if (a != 0L && (it / a != b || a == -1L && b == Long.MIN_VALUE)) tooBig() }
        "/" -> { nonZero(b == 0L); a.toDouble() / b }
        "//" -> { nonZero(b == 0L); a.floorDiv(b) }
        "%" -> { nonZero(b == 0L); a.mod(b) }
        else -> if (b < 0) a.toDouble().pow(b.toDouble()) else (1..b).fold(1L) { total, _ -> whole("*", total, a) as Long }
    }

    private fun decimal(op: String, a: Double, b: Double): Any = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> { nonZero(b == 0.0); a / b }
        "//" -> { nonZero(b == 0.0); kotlin.math.floor(a / b) }
        "%" -> { nonZero(b == 0.0); a.mod(b) }
        else -> a.pow(b)
    }

    private fun nonZero(zero: Boolean) { if (zero) fail("Nothing can be divided by zero") }
    private fun tooBig(): Nothing = fail("This number is too big to work with here")

    private fun index(target: Any?, key: Any?): Any? = when (target) {
        is List<*> -> target[position(target.size, key)]
        is PyTuple -> target.items[position(target.items.size, key)]
        is String -> target[position(target.length, key)].toString()
        is Map<*, *> -> if (target.containsKey(key)) target[key] else fail("The key ${Values.literal(key)} is not in the dictionary")
        else -> fail("${kind(target)} has no positions")
    }

    private fun position(size: Int, key: Any?): Int {
        val index = key as? Long ?: fail("A position must be a whole number")
        val real = if (index < 0) index + size else index
        if (real !in 0 until size) fail("Position $index is outside. There are $size items")
        return real.toInt()
    }

    private fun slice(target: Any?, expr: Slice): Any? {
        val size = when (target) {
            is List<*> -> target.size
            is String -> target.length
            is PyTuple -> target.items.size
            else -> fail("${kind(target)} cannot be sliced")
        }
        val step = (expr.step?.let(::eval) ?: 1L) as? Long ?: fail("A slice step must be a whole number")
        if (step == 0L) fail("A slice step cannot be 0")
        fun bound(value: Expr?, default: Int): Int {
            val raw = value?.let(::eval) ?: return default
            val index = raw as? Long ?: fail("A slice needs whole numbers")
            val real = if (index < 0) index + size else index
            return if (step > 0) real.coerceIn(0L, size.toLong()).toInt() else real.coerceIn(-1L, size - 1L).toInt()
        }
        val from = bound(expr.from, if (step > 0) 0 else size - 1)
        val to = bound(expr.to, if (step > 0) size else -1)
        val picks = if (step > 0) (from until to).filter { (it - from) % step == 0L } else (from downTo to + 1).filter { (from - it) % -step == 0L }
        return when (target) {
            is List<*> -> picks.mapTo(mutableListOf()) { target[it] }
            is String -> picks.joinToString("") { target[it].toString() }
            else -> PyTuple(picks.map { (target as PyTuple).items[it] })
        }
    }

    private fun iterate(value: Any?): Iterable<Any?> = when (value) {
        is List<*> -> LiveList(value)
        is PyTuple -> value.items
        is String -> value.map { it.toString() }
        is Map<*, *> -> value.keys.toList()
        is Set<*> -> value.toList()
        is Iterable<*> -> value
        else -> fail("${kind(value)} cannot be looped over")
    }

    private class LiveList(private val list: List<Any?>) : Iterable<Any?> {
        override fun iterator() = object : Iterator<Any?> {
            private var at = 0
            override fun hasNext() = at < list.size
            override fun next() = list[at++]
        }
    }

    private fun fail(message: String): Nothing = throw CodeError(line, message)

    companion object {
        const val MAX_STEPS = 50_000
        const val MAX_TRACE = 1_000
        const val MAX_DEPTH = 60

        fun truth(value: Any?): Boolean = when (value) {
            null -> false
            is Boolean -> value
            is Long -> value != 0L
            is Double -> value != 0.0
            is String -> value.isNotEmpty()
            is Collection<*> -> value.isNotEmpty()
            is Map<*, *> -> value.isNotEmpty()
            is PyTuple -> value.items.isNotEmpty()
            else -> true
        }

        fun kind(value: Any?): String = when (value) {
            null -> "None"
            is Boolean -> "True or False"
            is Long, is Double -> "a number"
            is String -> "text"
            is List<*> -> "a list"
            is PyTuple -> "a tuple"
            is Set<*> -> "a set"
            is Map<*, *> -> "a dictionary"
            else -> "a function"
        }
    }
}
