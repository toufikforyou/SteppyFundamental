package dev.toufikforyou.steppyfundamental.engine

data class Run(
    val value: Any?,
    val output: String,
    val steps: List<Step>,
    val error: CodeError?,
)

object Python {
    fun run(source: String, traced: Boolean = false): Run = start(source, traced) { null }

    fun call(source: String, name: String, args: List<Any?>, traced: Boolean = false): Run =
        start(source, traced) { it.invoke(name, args.map(Values::copy)) }

    fun evaluate(expression: String, variables: Map<String, Any?>): Any? =
        Interpreter(traced = false).evaluate(Parser(Lexer(expression).read()).expressionOnly(), variables)

    fun evaluateOrNull(expression: String, variables: Map<String, Any?>): Any? = try {
        evaluate(expression, variables)
    } catch (_: CodeError) {
        null
    }

    private fun start(source: String, traced: Boolean, finish: (Interpreter) -> Any?): Run {
        val interpreter = Interpreter(traced)
        return try {
            interpreter.execute(Parser(Lexer(source).read()).program())
            val value = finish(interpreter)
            Run(value, interpreter.output.toString(), interpreter.steps, null)
        } catch (error: CodeError) {
            Run(null, interpreter.output.toString(), interpreter.steps, error)
        }
    }
}
