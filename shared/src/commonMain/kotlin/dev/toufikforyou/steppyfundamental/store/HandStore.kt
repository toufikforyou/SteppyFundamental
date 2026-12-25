package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Algorithm
import dev.toufikforyou.steppyfundamental.content.Speech

data class HandState(
    val frame: Frame,
    val question: String,
    val yes: String,
    val no: String,
    val hint: String,
    val missed: Boolean,
    val done: Boolean,
    val choices: Int,
    val answered: Int,
)

class HandStore(algorithm: Algorithm, speech: Speech, private val onDone: () -> Unit) : Store<HandState>(HandTrace(algorithm, speech).view(0, false)) {
    private val trace = HandTrace(algorithm, speech)

    fun choose(yes: Boolean) {
        if (state.done) return
        val right = trace.answer(state.answered) == yes
        update { trace.view(if (right) answered + 1 else answered, missed = !right) }
        if (state.done) onDone()
    }

    fun restart() = update { trace.view(0, false) }
}

private class HandTrace(private val algorithm: Algorithm, private val speech: Speech) {
    private val run = Animator.run(algorithm.program)
    private val frames = Animator(algorithm.program, speech).frames(run)
    private val stops = run.steps.indices.filter { run.steps[it].line in algorithm.decisions && it < run.steps.lastIndex }

    fun answer(index: Int): Boolean = stops[index].let { run.steps[it + 1].line == run.steps[it].line + 1 }

    fun view(answered: Int, missed: Boolean): HandState {
        if (answered >= stops.size) return HandState(frames.last(), frames.last().note, "", "", "", missed = false, done = true, stops.size, answered)
        val step = run.steps[stops[answered]]
        val decision = algorithm.decisions.getValue(step.line)
        val outcome = run.steps[stops[answered] + 1]
        val hint = algorithm.program.notes[outcome.line]?.takeIf { answer(answered) }?.let { Animator.fill(it, outcome.variables, speech) }
        return HandState(
            frame = frames[stops[answered]],
            question = Animator.fill(decision.question, step.variables, speech),
            yes = decision.yes.of(speech),
            no = decision.no.of(speech),
            hint = if (missed) hint ?: decision.no.of(speech) else "",
            missed = missed,
            done = false,
            choices = stops.size,
            answered = answered,
        )
    }
}
