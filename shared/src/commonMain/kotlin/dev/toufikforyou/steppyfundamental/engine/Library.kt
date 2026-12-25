package dev.toufikforyou.steppyfundamental.engine

import kotlin.math.abs
import kotlin.math.roundToLong

internal object Ordering {
    fun compare(a: Any?, b: Any?): Int? = when {
        a is Long && b is Long -> a.compareTo(b)
        a is Number && b is Number -> a.toDouble().compareTo(b.toDouble())
        a is Boolean && b is Boolean -> a.compareTo(b)
        a is String && b is String -> a.compareTo(b)
        a is List<*> && b is List<*> -> lists(a, b)
        a is PyTuple && b is PyTuple -> lists(a.items, b.items)
        else -> null
    }

    private fun lists(a: List<*>, b: List<*>): Int? {
        for (index in 0 until minOf(a.size, b.size)) {
            val order = compare(a[index], b[index]) ?: return null
            if (order != 0) return order
        }
        return a.size.compareTo(b.size)
    }

    val comparator = Comparator<Any?> { a, b -> requireNotNull(compare(a, b)) { "These values cannot be put in order together" } }
}

internal class Builtins(
    output: StringBuilder,
    iterate: (Any?) -> Iterable<Any?>,
    call: (Any?, List<Any?>, Map<String, Any?>) -> Any?,
) {
    val table: Map<String, PyBuiltin> = listOf(
        PyBuiltin("print") { args, named ->
            output.append(args.joinToString(Values.show(named["sep"] ?: " ")) { Values.show(it) })
            output.append(named["end"]?.let(Values::show) ?: "\n")
            require(output.length < 20_000) { "This prints too much" }
            null
        },
        PyBuiltin("len") { args, _ ->
            when (val value = args[0]) {
                is String -> value.length.toLong()
                is Collection<*> -> value.size.toLong()
                is Map<*, *> -> value.size.toLong()
                is PyTuple -> value.items.size.toLong()
                is Iterable<*> -> value.count().toLong()
                else -> throw IllegalArgumentException("len() needs a list or text")
            }
        },
        PyBuiltin("range") { args, _ ->
            val parts = args.map { it as? Long ?: throw IllegalArgumentException("range() needs whole numbers") }
            when (parts.size) {
                1 -> 0 until parts[0]
                2 -> parts[0] until parts[1]
                else -> {
                    require(parts[2] != 0L) { "range() cannot take steps of 0" }
                    if (parts[2] > 0) parts[0] until parts[1] step parts[2] else parts[0] downTo parts[1] + 1 step -parts[2]
                }
            }
        },
        PyBuiltin("sum") { args, _ ->
            val items = iterate(args[0]).map { it as? Number ?: throw IllegalArgumentException("sum() needs numbers") }
            if (items.any { it is Double }) items.sumOf { it.toDouble() } else items.sumOf { it.toLong() }
        },
        PyBuiltin("max") { args, _ -> pick(args, iterate).maxWithOrNull(Ordering.comparator) ?: throw IllegalArgumentException("max() needs at least one value") },
        PyBuiltin("min") { args, _ -> pick(args, iterate).minWithOrNull(Ordering.comparator) ?: throw IllegalArgumentException("min() needs at least one value") },
        PyBuiltin("abs") { args, _ -> if (args[0] is Double) abs(args[0] as Double) else abs(args[0] as? Long ?: throw IllegalArgumentException("abs() needs a number")) },
        PyBuiltin("round") { args, _ -> (args[0] as? Number ?: throw IllegalArgumentException("round() needs a number")).toDouble().roundToLong() },
        PyBuiltin("str") { args, _ -> Values.show(args[0]) },
        PyBuiltin("bool") { args, _ -> Interpreter.truth(args[0]) },
        PyBuiltin("int") { args, _ ->
            when (val value = args[0]) {
                is Number -> value.toLong()
                is Boolean -> if (value) 1L else 0L
                is String -> value.trim().toLongOrNull() ?: throw IllegalArgumentException("${Values.literal(value)} is not a whole number")
                else -> throw IllegalArgumentException("int() cannot use that value")
            }
        },
        PyBuiltin("float") { args, _ -> Values.show(args[0]).toDoubleOrNull() ?: throw IllegalArgumentException("float() needs a number") },
        PyBuiltin("list") { args, _ -> if (args.isEmpty()) mutableListOf<Any?>() else sized(iterate(args[0])) },
        PyBuiltin("deque") { args, _ -> if (args.isEmpty()) mutableListOf<Any?>() else sized(iterate(args[0])) },
        PyBuiltin("set") { args, _ -> if (args.isEmpty()) linkedSetOf<Any?>() else iterate(args[0]).toCollection(linkedSetOf()) },
        PyBuiltin("dict") { _, _ -> linkedMapOf<Any?, Any?>() },
        PyBuiltin("tuple") { args, _ -> PyTuple(iterate(args[0]).toList()) },
        PyBuiltin("sorted") { args, named ->
            val key = named["key"]
            val order = if (key == null) Ordering.comparator else Comparator { a, b -> Ordering.comparator.compare(call(key, listOf(a), emptyMap()), call(key, listOf(b), emptyMap())) }
            val items = iterate(args[0]).sortedWith(order)
            (if (named["reverse"] == true) items.reversed() else items).toMutableList()
        },
        PyBuiltin("reversed") { args, _ -> iterate(args[0]).reversed().toMutableList() },
        PyBuiltin("enumerate") { args, _ -> iterate(args[0]).mapIndexed { index, item -> PyTuple(listOf(index.toLong(), item)) } },
        PyBuiltin("zip") { args, _ -> iterate(args[0]).zip(iterate(args[1])) { a, b -> PyTuple(listOf(a, b)) } },
        PyBuiltin("any") { args, _ -> iterate(args[0]).any(Interpreter::truth) },
        PyBuiltin("all") { args, _ -> iterate(args[0]).all(Interpreter::truth) },
        PyBuiltin("ord") { args, _ -> (args[0] as? String)?.singleOrNull()?.code?.toLong() ?: throw IllegalArgumentException("ord() needs one letter") },
        PyBuiltin("chr") { args, _ -> (args[0] as? Long)?.toInt()?.toChar()?.toString() ?: throw IllegalArgumentException("chr() needs a whole number") },
    ).associateBy { it.name }

    private fun pick(args: List<Any?>, iterate: (Any?) -> Iterable<Any?>): Iterable<Any?> = if (args.size == 1) iterate(args[0]) else args

    private fun sized(items: Iterable<Any?>): MutableList<Any?> {
        val result = items.take(100_001).toMutableList()
        require(result.size <= 100_000) { "That list is too long to build here" }
        return result
    }
}

internal object Methods {
    @Suppress("UNCHECKED_CAST")
    fun call(target: Any?, name: String, args: List<Any?>, fail: (String) -> Nothing, iterate: (Any?) -> Iterable<Any?>): Any? {
        fun arg(index: Int = 0): Any? = if (index < args.size) args[index] else fail(".$name() needs a value inside the brackets")
        return when (target) {
            is MutableList<*> -> list(target as MutableList<Any?>, name, args, ::arg, fail, iterate)
            is String -> text(target, name, args, ::arg, fail, iterate)
            is MutableMap<*, *> -> dictionary(target as MutableMap<Any?, Any?>, name, args, ::arg, fail)
            is MutableSet<*> -> {
                val set = target as MutableSet<Any?>
                when (name) {
                    "add" -> { set.add(arg()); null }
                    "remove", "discard" -> { if (!set.remove(arg()) && name == "remove") fail("${Values.literal(arg())} is not in the set"); null }
                    else -> fail("A set has no .$name()")
                }
            }
            else -> fail("${Interpreter.kind(target)} has no .$name()")
        }
    }

    private fun list(target: MutableList<Any?>, name: String, args: List<Any?>, arg: (Int) -> Any?, fail: (String) -> Nothing, iterate: (Any?) -> Iterable<Any?>): Any? {
        fun position(value: Any?): Int = (value as? Long ?: fail("A position must be a whole number")).let { if (it < 0) it + target.size else it }.toInt()
        return when (name) {
            "append" -> { target.add(arg(0)); null }
            "appendleft" -> { target.add(0, arg(0)); null }
            "extend" -> { target.addAll(iterate(arg(0)).toList()); null }
            "insert" -> { target.add(position(arg(0)).coerceIn(0, target.size), arg(1)); null }
            "pop", "popleft" -> {
                if (target.isEmpty()) fail("The list is empty, so there is nothing to pop")
                val at = if (name == "popleft") 0 else if (args.isEmpty()) target.lastIndex else position(args[0])
                if (at !in target.indices) fail("Position ${Values.show(args[0])} is outside. There are ${target.size} items")
                target.removeAt(at)
            }
            "remove" -> {
                val at = target.indexOfFirst { Values.same(it, arg(0)) }
                if (at < 0) fail("${Values.literal(arg(0))} is not in the list")
                target.removeAt(at)
                null
            }
            "index" -> target.indexOfFirst { Values.same(it, arg(0)) }.also { if (it < 0) fail("${Values.literal(arg(0))} is not in the list") }.toLong()
            "count" -> target.count { Values.same(it, arg(0)) }.toLong()
            "reverse" -> { target.reverse(); null }
            "sort" -> {
                try {
                    target.sortWith(Ordering.comparator)
                } catch (error: IllegalArgumentException) {
                    fail(error.message.orEmpty())
                }
                null
            }
            "copy" -> target.toMutableList()
            "clear" -> { target.clear(); null }
            else -> fail("A list has no .$name()")
        }
    }

    private fun text(target: String, name: String, args: List<Any?>, arg: (Int) -> Any?, fail: (String) -> Nothing, iterate: (Any?) -> Iterable<Any?>): Any? = when (name) {
        "upper" -> target.uppercase()
        "lower" -> target.lowercase()
        "strip" -> target.trim()
        "split" -> (if (args.isEmpty()) target.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } else target.split(Values.show(arg(0)))).toMutableList()
        "join" -> iterate(arg(0)).joinToString(target) { it as? String ?: fail("join() needs a list of text") }
        "replace" -> target.replace(Values.show(arg(0)), Values.show(arg(1)))
        "startswith" -> target.startsWith(Values.show(arg(0)))
        "endswith" -> target.endsWith(Values.show(arg(0)))
        "find" -> target.indexOf(Values.show(arg(0))).toLong()
        "count" -> target.split(Values.show(arg(0))).size.toLong() - 1
        "isdigit" -> target.isNotEmpty() && target.all { it.isDigit() }
        "isalpha" -> target.isNotEmpty() && target.all { it.isLetter() }
        else -> fail("Text has no .$name()")
    }

    private fun dictionary(target: MutableMap<Any?, Any?>, name: String, args: List<Any?>, arg: (Int) -> Any?, fail: (String) -> Nothing): Any? = when (name) {
        "get" -> if (target.containsKey(arg(0))) target[arg(0)] else args.getOrNull(1)
        "keys" -> target.keys.toMutableList()
        "values" -> target.values.toMutableList()
        "items" -> target.entries.mapTo(mutableListOf<Any?>()) { PyTuple(listOf(it.key, it.value)) }
        "pop" -> if (target.containsKey(arg(0))) target.remove(arg(0)) else args.getOrNull(1) ?: fail("The key ${Values.literal(arg(0))} is not in the dictionary")
        else -> fail("A dictionary has no .$name()")
    }
}
