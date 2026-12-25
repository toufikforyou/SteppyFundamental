package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.content.Algorithms
import dev.toufikforyou.steppyfundamental.content.Case
import dev.toufikforyou.steppyfundamental.content.ExerciseKind
import dev.toufikforyou.steppyfundamental.content.Lessons
import dev.toufikforyou.steppyfundamental.content.Problems
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.engine.Python
import dev.toufikforyou.steppyfundamental.store.HandStore
import dev.toufikforyou.steppyfundamental.store.Judge
import dev.toufikforyou.steppyfundamental.store.PlayerStore
import dev.toufikforyou.steppyfundamental.store.TestStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ContentTest {
    private fun passes(code: String, function: String, cases: List<Case>) =
        Judge.check(code, function, cases).first.all { it.status == TestStatus.PASSED }

    @Test
    fun predictAnswersMatchRealOutput() = Lessons.all.forEach { lesson ->
        lesson.exercises.filter { it.kind == ExerciseKind.PREDICT }.forEach {
            assertEquals(Python.run(it.code).output.trimEnd(), it.options[it.answer], lesson.id)
        }
    }

    @Test
    fun writeExercisesNeedAFix() = Lessons.all.forEach { lesson ->
        lesson.exercises.filter { it.kind == ExerciseKind.WRITE }.forEach {
            assertTrue(passes(it.solution, it.function, it.cases), lesson.id)
            assertFalse(passes(it.code, it.function, it.cases), lesson.id)
        }
    }

    @Test
    fun problemSolutionsPassAndStartersDoNot() = Problems.all.filterNot { it.linked }.forEach {
        val program = requireNotNull(it.program)
        assertTrue(passes(program.code, program.function, it.cases), it.id)
        assertFalse(passes(it.starter, program.function, it.cases), it.id)
    }

    @Test
    fun everyAnimationExplainsEachStep() = Speech.entries.forEach { speech ->
        val programs = Algorithms.all.map { it.id to it.program } + Problems.all.mapNotNull { problem -> problem.program?.let { problem.id to it } }
        programs.forEach { (id, program) ->
            val frames = PlayerStore(program, emptyList(), speech, "Python").state.frames
            assertTrue(frames.size > 5, id)
            assertTrue(frames.none { it.note.isBlank() || "None" in it.note || "{" in it.note && program.board.items != "graph" && id != "closed-brackets" }, id)
        }
    }

    @Test
    fun everyAlgorithmCanBeDoneByHand() = Algorithms.all.filter { it.decisions.isNotEmpty() }.forEach {
        var finished = false
        val store = HandStore(it, Speech.ENGLISH) { finished = true }
        repeat(store.state.choices * 2) {
            if (!store.state.done) store.choose(true)
            if (store.state.missed) store.choose(false)
        }
        assertTrue(finished, it.id)
    }

    @Test
    fun portsLineUpWithPython() = Algorithms.all.forEach { algorithm ->
        val lines = algorithm.program.code.lines().size
        algorithm.ports.forEach { port ->
            assertEquals(port.code.lines().size, port.lines.size)
            assertTrue(port.lines.all { it in 0..lines }, "${algorithm.id} ${port.language}")
        }
    }
}
