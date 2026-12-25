package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Case
import dev.toufikforyou.steppyfundamental.content.Problem
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.engine.PyTuple
import dev.toufikforyou.steppyfundamental.engine.Python
import dev.toufikforyou.steppyfundamental.engine.Values

enum class TestStatus { WAITING, PASSED, FAILED }

data class TestLine(val input: String, val expected: String, val got: String, val status: TestStatus)

data class CodeIssue(val line: Int, val message: String)

internal object Judge {
    fun waiting(cases: List<Case>): List<TestLine> = cases.map { TestLine(it.args, it.answer, "", TestStatus.WAITING) }

    fun arguments(case: Case): List<Any?> = if (case.args.isBlank()) emptyList() else when (val value = Values.parse("(${case.args},)")) {
        is PyTuple -> value.items
        else -> listOf(value)
    }

    fun check(code: String, function: String, cases: List<Case>): Pair<List<TestLine>, CodeIssue?> {
        var error: CodeIssue? = null
        val lines = cases.map { case ->
            val run = Python.call(code, function, arguments(case))
            run.error?.let { if (error == null) error = CodeIssue(it.line, it.message) }
            val passed = run.error == null && Values.same(run.value, Values.parse(case.answer))
            TestLine(case.args, case.answer, if (run.error == null) Values.literal(run.value) else "", if (passed) TestStatus.PASSED else TestStatus.FAILED)
        }
        return lines to error
    }
}

data class CodeState(
    val source: String,
    val tests: List<TestLine>,
    val error: CodeIssue?,
    val ran: Boolean,
) {
    val passed: Boolean get() = ran && tests.all { it.status == TestStatus.PASSED }
    val failed: Boolean get() = ran && !passed
}

class CodeStore(private val problem: Problem, private val speech: Speech, private val onSolved: () -> Unit) :
    Store<CodeState>(CodeState(problem.starter, Judge.waiting(problem.cases), null, false)) {
    private val program = requireNotNull(problem.program)

    fun edit(source: String) = update { if (source == this.source) this else copy(source = source, ran = false, error = null, tests = Judge.waiting(problem.cases)) }

    fun reset() = edit(problem.starter)

    fun run() {
        val (tests, error) = Judge.check(state.source, program.function, problem.cases)
        update { copy(tests = tests, error = error, ran = true) }
        if (state.passed) onSolved()
    }

    fun replay(): ReplayStore? {
        val index = state.tests.indexOfFirst { it.status == TestStatus.FAILED }.takeIf { it >= 0 } ?: 0
        val case = problem.cases[index]
        val arguments = Judge.arguments(case)
        if (Animator.run(program, state.source, arguments).steps.isEmpty()) return null
        return ReplayStore(program, state.source, arguments, problem.watch, case.args, speech)
    }
}
