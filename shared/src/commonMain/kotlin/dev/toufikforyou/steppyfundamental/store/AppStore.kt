package dev.toufikforyou.steppyfundamental.store

import dev.toufikforyou.steppyfundamental.content.Algorithm
import dev.toufikforyou.steppyfundamental.content.Algorithms
import dev.toufikforyou.steppyfundamental.content.CodeLanguage
import dev.toufikforyou.steppyfundamental.content.Languages
import dev.toufikforyou.steppyfundamental.content.Lesson
import dev.toufikforyou.steppyfundamental.content.Lessons
import dev.toufikforyou.steppyfundamental.content.Problem
import dev.toufikforyou.steppyfundamental.content.Problems
import dev.toufikforyou.steppyfundamental.content.Source
import dev.toufikforyou.steppyfundamental.content.Speech
import dev.toufikforyou.steppyfundamental.content.Stage
import dev.toufikforyou.steppyfundamental.progress.Progress
import dev.toufikforyou.steppyfundamental.progress.ProgressFile

enum class StepStatus { DONE, CURRENT, AHEAD }

data class PathStep(val lesson: Lesson, val status: StepStatus)

enum class DayStatus { DONE, REST, TODAY, AHEAD }

data class WeekDay(val index: Int, val status: DayStatus)

data class StageCount(val stage: Stage, val done: Int, val total: Int)

data class ReviewItem(val lesson: Lesson, val strength: Int, val daysAgo: Int)

enum class SyncStatus { IDLE, CHECKING, ACCEPTED, NOT_FOUND, OFFLINE }

data class AppState(
    val started: Boolean,
    val speech: Speech,
    val language: String,
    val stage: Stage,
    val stageDone: Int,
    val path: List<PathStep>,
    val steps: Int,
    val streak: Int,
    val tailLost: Boolean,
    val due: List<ReviewItem>,
    val resting: List<ReviewItem>,
    val week: List<WeekDay>,
    val stages: List<StageCount>,
    val solved: Set<String>,
    val byHand: Set<String>,
    val reviewsRight: Int,
    val reviewsDone: Int,
    val handle: String,
    val sync: SyncStatus,
)

class AppStore private constructor(private val platform: Platform, private var progress: Progress) : Store<AppState>(progress.view(platform.today(), SyncStatus.IDLE)) {
    constructor(platform: Platform) : this(platform, ProgressFile.read(platform.read(KEY)))

    val algorithms: List<Algorithm> = Algorithms.all
    val problems: List<Problem> = Problems.all
    val languages: List<CodeLanguage> = Languages.all

    fun begin(stage: Int) = save(progress.copy(started = true, stage = stage))
    fun speak(speech: Speech) = save(progress.copy(speech = speech))
    fun useLanguage(name: String) = save(progress.copy(language = name))
    fun useHandle(handle: String) = save(progress.copy(handle = handle.trim()))
    fun showStage(number: Int) = save(progress.copy(stage = number.coerceIn(1, Lessons.stages.size)))
    fun refresh() = save(progress)

    fun finishLesson(id: String) = save(progress.finish(id, platform.today()))
    fun finishReview(id: String, right: Boolean) = save(progress.review(id, right, platform.today()))
    fun finishByHand(id: String) = save(progress.copy(byHand = progress.byHand + id, activeDays = progress.activeDays + platform.today()))
    fun solve(id: String) = save(progress.solve(id, platform.today()))
    fun clearSync() = show(SyncStatus.IDLE)

    fun problem(id: String): Problem = Problems.find(id)
    fun algorithm(id: String): Algorithm = Algorithms.find(id)
    fun lesson(id: String): LessonStore = LessonStore(this, Lessons.find(id).exercises.map { id to it }, review = false)
    fun review(): LessonStore = LessonStore(this, state.due.take(REVIEW_SIZE).map { it.lesson.id to it.lesson.reviewExercise(platform.today()) }, review = true)
    fun algorithmPlayer(id: String): PlayerStore = Algorithms.find(id).let { PlayerStore(it.program, it.ports, state.speech, state.language) }
    fun hand(id: String): HandStore = HandStore(Algorithms.find(id), state.speech) { finishByHand(id) }
    fun problemPlayer(id: String): PlayerStore = PlayerStore(requireNotNull(Problems.find(id).program), emptyList(), state.speech, state.language)
    fun window(id: String): WindowStore = WindowStore(Problems.find(id), state.speech)
    fun code(id: String): CodeStore = CodeStore(Problems.find(id), state.speech) { solve(id) }

    fun checkCodeforces(problem: Problem) {
        if (problem.source != Source.CODEFORCES || progress.handle.isBlank()) return
        show(SyncStatus.CHECKING)
        platform.fetch("https://codeforces.com/api/user.status?handle=${progress.handle.filter { it.isLetterOrDigit() || it in "_-." }}&from=1&count=1000") { reply ->
            val accepted = reply?.let(ProgressFile::acceptedCodes)
            when {
                accepted == null -> show(SyncStatus.OFFLINE)
                problem.code in accepted -> {
                    solve(problem.id)
                    show(SyncStatus.ACCEPTED)
                }
                else -> show(SyncStatus.NOT_FOUND)
            }
        }
    }

    private fun save(next: Progress) {
        progress = next
        platform.write(KEY, ProgressFile.write(next))
        update { next.view(platform.today(), sync) }
    }

    private fun show(status: SyncStatus) = update { copy(sync = status) }

    private companion object {
        const val KEY = "progress"
        const val REVIEW_SIZE = 5
    }
}

private fun Lesson.reviewExercise(seed: Int) = exercises[seed.mod(exercises.size)]

private fun Progress.view(today: Int, sync: SyncStatus): AppState {
    val current = Lessons.stages[stage - 1]
    val next = current.lessons.firstOrNull { it.id !in lessons }
    val records = lessons.map { (id, record) -> Triple(Lessons.find(id), record, record.dueOn <= today) }.sortedBy { it.second.dueOn }
    val monday = today - (today + 3).mod(7)
    val firstDay = activeDays.minOrNull() ?: today
    return AppState(
        started = started,
        speech = speech,
        language = language,
        stage = current,
        stageDone = current.lessons.count { it.id in lessons },
        path = current.lessons.map { lesson ->
            PathStep(lesson, when { lesson.id in lessons -> StepStatus.DONE; lesson == next -> StepStatus.CURRENT; else -> StepStatus.AHEAD })
        },
        steps = steps,
        streak = streak(today),
        tailLost = tailLost(today),
        due = records.filter { it.third }.map { (lesson, record) -> ReviewItem(lesson, record.strength, today - record.lastSeen) },
        resting = records.filterNot { it.third }.map { (lesson, record) -> ReviewItem(lesson, record.strength, today - record.lastSeen) },
        week = (0..6).map { index ->
            val day = monday + index
            WeekDay(index, when { day in activeDays -> DayStatus.DONE; day == today -> DayStatus.TODAY; day in firstDay until today -> DayStatus.REST; else -> DayStatus.AHEAD })
        },
        stages = Lessons.stages.map { stage -> StageCount(stage, stage.lessons.count { it.id in lessons }, stage.lessons.size) },
        solved = solved,
        byHand = byHand,
        reviewsRight = reviewsRight,
        reviewsDone = reviewsDone,
        handle = handle,
        sync = sync,
    )
}
