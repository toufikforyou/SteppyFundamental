package dev.toufikforyou.steppyfundamental

import dev.toufikforyou.steppyfundamental.content.ExerciseKind
import dev.toufikforyou.steppyfundamental.content.Lessons
import dev.toufikforyou.steppyfundamental.content.Problems
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.progress.Progress
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.store.LessonStore
import dev.toufikforyou.steppyfundamental.store.Platform
import dev.toufikforyou.steppyfundamental.store.StepStatus
import dev.toufikforyou.steppyfundamental.store.SyncStatus
import dev.toufikforyou.steppyfundamental.store.Verdict
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ProgressTest {
    private class FakePlatform(var day: Int = 20_812, var reply: String? = null) : Platform {
        val saved = mutableMapOf<String, String>()
        override fun today() = day
        override fun read(key: String) = saved[key]
        override fun write(key: String, value: String) { saved[key] = value }
        override fun fetch(url: String, onResult: (String?) -> Unit) = onResult(reply)
    }

    private fun solve(store: LessonStore) {
        var turns = 0
        while (!store.state.finished && turns++ < 300) {
            val state = store.state
            val exercise = Lessons.all.flatMap { it.exercises }.first { it.prompt.en == state.prompt && it.kind == state.kind && (state.code.isEmpty() || it.code.lines() == state.code) }
            when (state.kind) {
                ExerciseKind.HAND -> {
                    store.answerByHand(true)
                    if (store.state.hand?.missed == true) store.answerByHand(false)
                }
                ExerciseKind.PREDICT -> { store.choose(exercise.answer); store.check() }
                ExerciseKind.TRACE -> for (index in state.choices.indices) {
                    store.choose(index)
                    store.check()
                    if (store.state.verdict != Verdict.WRONG) break
                    store.retry()
                }
                ExerciseKind.ARRANGE -> {
                    exercise.code.lines().forEach { line -> store.place(store.state.bank.first { it.text == line }.id) }
                    store.check()
                }
                ExerciseKind.WRITE -> { store.edit(exercise.solution); store.check() }
            }
            if (store.state.verdict == Verdict.RIGHT) store.next()
        }
        assertTrue(store.state.finished, store.state.title)
    }

    @Test
    fun everyLessonCanBeFinishedAndIsSaved() {
        val platform = FakePlatform()
        val app = AppStore(platform)
        app.begin(1)
        Lessons.all.forEach { solve(app.lesson(it.id)) }
        val reopened = AppStore(platform)
        assertEquals(Lessons.all.size * Progress.LESSON_STEPS, reopened.state.steps)
        assertTrue(reopened.state.path.all { it.status == StepStatus.DONE })
    }

    @Test
    fun lessonsReturnForReview() {
        val platform = FakePlatform()
        val app = AppStore(platform)
        app.finishLesson("print")
        assertEquals(0, app.state.due.size)
        platform.day += 1
        app.refresh()
        assertEquals(1, app.state.due.size)
        app.finishReview("print", right = true)
        assertEquals(0, app.state.due.size)
        platform.day += 3
        app.refresh()
        assertEquals(1, app.state.due.size)
    }

    @Test
    fun oneRestDayAWeekKeepsTheStreak() {
        assertEquals(4, Progress(activeDays = setOf(10, 11, 13, 14)).streak(14))
        assertEquals(1, Progress(activeDays = setOf(10, 12, 14)).copy(activeDays = setOf(10, 14)).streak(14))
        assertTrue(Progress(activeDays = setOf(10)).tailLost(14))
    }

    @Test
    fun brokenSavesStartFresh() {
        val platform = FakePlatform()
        platform.saved["progress"] = "{not json"
        assertEquals(0, AppStore(platform).state.steps)
    }

    @Test
    fun codeforcesResultsMarkAProblemSolved() {
        val platform = FakePlatform(reply = """{"status":"OK","result":[{"verdict":"OK","problem":{"contestId":4,"index":"A"}},{"verdict":"WRONG_ANSWER","problem":{"contestId":1,"index":"A"}}]}""")
        val app = AppStore(platform)
        app.useHandle("someone")
        app.checkCodeforces(Problems.find("cf-4a"))
        assertEquals(SyncStatus.ACCEPTED, app.state.sync)
        assertTrue("cf-4a" in app.state.solved)
        app.checkCodeforces(Problems.find("cf-1a"))
        assertEquals(SyncStatus.NOT_FOUND, app.state.sync)
        platform.reply = null
        app.checkCodeforces(Problems.find("cf-1a"))
        assertEquals(SyncStatus.OFFLINE, app.state.sync)
    }

    @Test
    fun replayOpensAtTheFirstWrongStep() {
        val code = AppStore(FakePlatform()).code("tea-stall-rush")
        code.run()
        assertTrue(code.state.failed)
        val replay = assertNotNull(code.replay()).state
        assertTrue(replay.atMistake)
        assertEquals("total += c[i]", replay.code[replay.line - 1].trim())
        assertEquals("12", replay.expected.single().value)
        assertEquals("16", replay.frame.variables.first { it.name == "total" }.value)
    }

    @Test
    fun theChosenLanguageComesFirst() {
        val app = AppStore(FakePlatform())
        app.useLanguage("Kotlin")
        assertEquals("Kotlin", app.algorithmPlayer("bubble-sort").state.languages.first())
        assertEquals("Python", app.algorithmPlayer("bfs").state.languages.first())
    }

    @Test
    fun banglaTextIsUsed() {
        val app = AppStore(FakePlatform())
        app.speak(Speech.BANGLA)
        assertEquals("কী দেখাবে", app.lesson("print").state.prompt.removePrefix("এটা ").removeSuffix("?"))
    }
}
