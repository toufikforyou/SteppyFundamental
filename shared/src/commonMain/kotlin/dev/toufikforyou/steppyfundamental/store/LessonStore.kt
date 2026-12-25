package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Algorithms
import dev.toufikforyou.steppyfundamental.content.Exercise
import dev.toufikforyou.steppyfundamental.content.ExerciseKind
import dev.toufikforyou.steppyfundamental.content.Lessons
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.engine.Python
import dev.toufikforyou.steppyfundamental.engine.Values
import kotlin.random.Random

enum class Verdict { NONE, RIGHT, WRONG }

data class Choice(val text: String, val chosen: Boolean)

data class BankLine(val id: Int, val text: String)

data class LessonState(
    val part: Int,
    val parts: Int,
    val kind: ExerciseKind,
    val prompt: String,
    val code: List<String>,
    val line: Int,
    val question: String,
    val choices: List<Choice>,
    val placed: List<BankLine>,
    val slots: Int,
    val bank: List<BankLine>,
    val source: String,
    val tests: List<TestLine>,
    val error: CodeIssue?,
    val hand: HandState?,
    val verdict: Verdict,
    val why: String,
    val canCheck: Boolean,
    val finished: Boolean,
    val title: String,
    val idea: String,
    val review: Boolean,
    val rightCount: Int,
)

class LessonStore internal constructor(private val app: AppStore, private val exercises: List<Pair<String, Exercise>>, private val review: Boolean) :
    Store<LessonState>(LessonParts.open(exercises, 0, review, app.state.speech, 0)) {
    private val speech: Speech get() = app.state.speech
    private val exercise: Exercise get() = exercises[state.part].second
    private val lessonId: String get() = exercises[state.part].first
    private var hand: HandStore? = null
    private var asked = 0
    private var missed = false

    init {
        prepare()
    }

    fun choose(index: Int) {
        if (state.verdict != Verdict.NONE) return
        update { copy(choices = choices.mapIndexed { at, choice -> choice.copy(chosen = at == index) }, canCheck = true) }
    }

    fun place(id: Int) {
        val line = state.bank.firstOrNull { it.id == id } ?: return
        if (state.verdict != Verdict.NONE || state.placed.size == state.slots) return
        update { copy(placed = placed + line, bank = bank - line, canCheck = placed.size + 1 == slots) }
    }

    fun takeBack(id: Int) {
        val line = state.placed.firstOrNull { it.id == id } ?: return
        if (state.verdict != Verdict.NONE) return
        update { copy(placed = placed - line, bank = bank + line, canCheck = false) }
    }

    fun edit(source: String) = update { if (source == this.source) this else copy(source = source, verdict = Verdict.NONE, error = null, tests = Judge.waiting(exercise.cases)) }

    fun answerByHand(yes: Boolean) {
        val store = hand ?: return
        store.choose(yes)
        if (store.state.missed) missed = true
        update { copy(hand = store.state, verdict = if (store.state.done) Verdict.RIGHT else Verdict.NONE) }
        if (store.state.done) app.finishByHand(exercise.algorithm)
    }

    fun check() {
        if (!state.canCheck || state.verdict == Verdict.RIGHT) return
        when (exercise.kind) {
            ExerciseKind.PREDICT -> settle(state.choices.indexOfFirst { it.chosen } == exercise.answer, exercise.why.of(speech))
            ExerciseKind.TRACE -> checkTrace()
            ExerciseKind.ARRANGE -> settle(state.placed.map { it.text } == exercise.code.lines(), exercise.why.of(speech))
            ExerciseKind.WRITE -> {
                val (tests, error) = Judge.check(state.source, exercise.function, exercise.cases)
                update { copy(tests = tests, error = error) }
                settle(tests.all { it.status == TestStatus.PASSED }, exercise.why.of(speech))
            }
            ExerciseKind.HAND -> Unit
        }
    }

    fun retry() {
        if (exercise.kind == ExerciseKind.WRITE) update { copy(verdict = Verdict.NONE) }
        else update { LessonParts.open(exercises, part, review, speech, rightCount, asked) }
    }

    fun next() {
        if (state.verdict != Verdict.RIGHT && !(review && state.verdict == Verdict.WRONG)) return
        val right = !missed && state.verdict == Verdict.RIGHT
        if (review) app.finishReview(lessonId, right)
        val count = state.rightCount + if (right) 1 else 0
        if (state.part == exercises.lastIndex) {
            if (!review) app.finishLesson(lessonId)
            update { copy(finished = true, rightCount = count) }
            return
        }
        asked = 0
        missed = false
        update { LessonParts.open(exercises, part + 1, review, speech, count) }
        prepare()
    }

    private fun prepare() {
        hand = if (exercise.kind == ExerciseKind.HAND) HandStore(Algorithms.find(exercise.algorithm), speech) {} else null
        hand?.let { store -> update { copy(hand = store.state) } }
    }

    private fun checkTrace() {
        val questions = TraceQuestions.of(exercise)
        val current = questions[asked]
        if (state.choices.first { it.chosen }.text != current.answer) {
            settle(false, TraceQuestions.why(exercise, current, speech))
            return
        }
        if (asked < questions.lastIndex) {
            asked++
            update { LessonParts.open(exercises, part, review, speech, rightCount, asked) }
        } else {
            settle(true, exercise.why.of(speech))
        }
    }

    private fun settle(right: Boolean, why: String) {
        if (!right) missed = true
        update { copy(verdict = if (right) Verdict.RIGHT else Verdict.WRONG, why = why) }
    }
}

internal data class TraceQuestion(val line: Int, val before: String?, val answer: String, val choices: List<String>)

internal object TraceQuestions {
    fun of(exercise: Exercise): List<TraceQuestion> {
        val run = Python.run(exercise.code, traced = true)
        val values = run.steps.map { it.variables[exercise.watch] to (exercise.watch in it.variables) } + (Python.evaluateOrNull(exercise.watch, finalVariables(exercise.code)) to true)
        return run.steps.indices.mapNotNull { index ->
            val (before, had) = values[index]
            val (after, has) = values[index + 1]
            if (!has || had && Values.same(before, after)) null
            else TraceQuestion(run.steps[index].line, if (had) Values.literal(before) else null, Values.literal(after), choices(before, after, index))
        }
    }

    fun why(exercise: Exercise, question: TraceQuestion, speech: Speech): String {
        val name = exercise.watch
        return if (question.before == null) {
            if (speech == Speech.BANGLA) "এই লাইন $name-এ ${question.answer} রাখে।" else "This line puts ${question.answer} into $name."
        } else {
            if (speech == Speech.BANGLA) "$name ছিল ${question.before}। এই লাইনের পর হয় ${question.answer}।" else "$name was ${question.before}. After this line it is ${question.answer}."
        }
    }

    private fun finalVariables(code: String): Map<String, Any?> =
        Python.run("$code\npass", traced = true).steps.last().variables

    private fun choices(before: Any?, after: Any?, seed: Int): List<String> {
        val others: List<Any?> = when (after) {
            is Long -> listOf(before, after + 1, after - 1, after + 2)
            is Map<*, *> -> listOf(before, after.mapValues { 1L }, after.mapValues { ((it.value as? Long) ?: 0L) + 1 })
            else -> listOf(before)
        }
        val wrong = others.filterNotNull().map(Values::literal).filter { it != Values.literal(after) }.distinct().take(2)
        return (wrong.ifEmpty { listOf("None") } + Values.literal(after)).shuffled(Random(seed + 7))
    }
}

private object LessonParts {
    fun open(exercises: List<Pair<String, Exercise>>, part: Int, review: Boolean, speech: Speech, rightCount: Int, question: Int = 0): LessonState {
        val (id, exercise) = exercises[part]
        val lesson = Lessons.find(id)
        val lines = exercise.code.lines()
        val trace = if (exercise.kind == ExerciseKind.TRACE) TraceQuestions.of(exercise)[question] else null
        val arranging = exercise.kind == ExerciseKind.ARRANGE
        return LessonState(
            part = part,
            parts = exercises.size,
            kind = exercise.kind,
            prompt = exercise.prompt.of(speech),
            code = if (arranging || exercise.kind == ExerciseKind.WRITE || exercise.kind == ExerciseKind.HAND) emptyList() else lines,
            line = trace?.line ?: 0,
            question = trace?.let { if (speech == Speech.BANGLA) "এই লাইনের পর ${exercise.watch} কত?" else "What is ${exercise.watch} after this line?" }.orEmpty(),
            choices = (trace?.choices ?: exercise.options).map { Choice(it, false) },
            placed = emptyList(),
            slots = if (arranging) lines.size else 0,
            bank = if (arranging) (lines + exercise.extra).mapIndexed(::BankLine).shuffled(Random(lines.size * 31 + part)) else emptyList(),
            source = if (exercise.kind == ExerciseKind.WRITE) exercise.code else "",
            tests = Judge.waiting(exercise.cases),
            error = null,
            hand = null,
            verdict = Verdict.NONE,
            why = "",
            canCheck = exercise.kind == ExerciseKind.WRITE,
            finished = false,
            title = lesson.title.of(speech),
            idea = lesson.idea.of(speech),
            review = review,
            rightCount = rightCount,
        )
    }
}
