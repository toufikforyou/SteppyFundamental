package dev.toufikforyou.steppyfundamental.engine

data class PyTuple(val items: List<Any?>)

internal class PyFunction(val define: Define, val defaults: List<Any?>)

internal class PyBuiltin(val name: String, val run: (List<Any?>, Map<String, Any?>) -> Any?)

object Values {
    fun show(value: Any?): String = when (value) {
        is String -> value
        else -> literal(value)
    }

    fun literal(value: Any?): String = when (value) {
        null -> "None"
        true -> "True"
        false -> "False"
        is String -> "'${value.replace("\n", "\\n")}'"
        is Double -> number(value)
        is List<*> -> value.joinToString(", ", "[", "]") { literal(it) }
        is PyTuple -> if (value.items.size == 1) "(${literal(value.items[0])},)" else value.items.joinToString(", ", "(", ")") { literal(it) }
        is Set<*> -> if (value.isEmpty()) "set()" else value.joinToString(", ", "{", "}") { literal(it) }
        is Map<*, *> -> value.entries.joinToString(", ", "{", "}") { "${literal(it.key)}: ${literal(it.value)}" }
        is PyFunction -> "<function ${value.define.name}>"
        is PyBuiltin -> "<function ${value.name}>"
        else -> value.toString()
    }

    fun copy(value: Any?): Any? = when (value) {
        is List<*> -> value.mapTo(mutableListOf()) { copy(it) }
        is PyTuple -> PyTuple(value.items.map { copy(it) })
        is Set<*> -> value.toMutableSet()
        is Map<*, *> -> value.entries.associateTo(linkedMapOf()) { it.key to copy(it.value) }
        else -> value
    }

    fun same(a: Any?, b: Any?): Boolean = when {
        a is List<*> && b is List<*> -> a.size == b.size && a.indices.all { same(a[it], b[it]) }
        a is PyTuple && b is PyTuple -> same(a.items, b.items)
        a is Boolean || b is Boolean -> if (a is Boolean && b is Boolean) a == b else numeric(a) != null && numeric(a) == numeric(b)
        a is Number && b is Number -> if (a is Long && b is Long) a == b else a.toDouble() == b.toDouble()
        a is Map<*, *> && b is Map<*, *> -> a.size == b.size && a.all { (key, value) -> b.containsKey(key) && same(value, b[key]) }
        else -> a == b
    }

    fun parse(text: String): Any? = Python.evaluate(text, emptyMap())

    private fun numeric(value: Any?): Double? = when (value) {
        is Boolean -> if (value) 1.0 else 0.0
        is Number -> value.toDouble()
        else -> null
    }

    private fun number(value: Double): String =
        if (value == value.toLong().toDouble() && value < 1e15 && value > -1e15) "${value.toLong()}.0" else value.toString()
}
