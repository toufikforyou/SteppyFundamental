package dev.toufikforyou.steppyfundamental.progress

import dev.toufikforyou.steppyfundamental.content.Speech
import kotlinx.serialization.Serializable

@Serializable
data class LessonRecord(val finishedOn: Int, val strength: Int, val dueOn: Int, val lastSeen: Int)

@Serializable
data class Progress(
    val started: Boolean = false,
    val speech: Speech = Speech.ENGLISH,
    val language: String = "Python",
    val stage: Int = 1,
    val steps: Int = 0,
    val lessons: Map<String, LessonRecord> = emptyMap(),
    val activeDays: Set<Int> = emptySet(),
    val solved: Set<String> = emptySet(),
    val byHand: Set<String> = emptySet(),
    val reviewsRight: Int = 0,
    val reviewsDone: Int = 0,
    val handle: String = "",
) {
    fun finish(lesson: String, today: Int): Progress {
        if (lesson in lessons) return copy(activeDays = activeDays + today)
        return copy(
            lessons = lessons + (lesson to LessonRecord(today, strength = 1, dueOn = today + GAPS[0], lastSeen = today)),
            steps = steps + LESSON_STEPS,
            activeDays = activeDays + today,
        )
    }

    fun review(lesson: String, right: Boolean, today: Int): Progress {
        val record = lessons[lesson] ?: return this
        val strength = if (right) (record.strength + 1).coerceAtMost(GAPS.size) else 1
        return copy(
            lessons = lessons + (lesson to record.copy(strength = strength, dueOn = today + GAPS[strength - 1], lastSeen = today)),
            steps = steps + if (right) REVIEW_STEPS else 0,
            activeDays = activeDays + today,
            reviewsRight = reviewsRight + if (right) 1 else 0,
            reviewsDone = reviewsDone + 1,
        )
    }

    fun solve(problem: String, today: Int): Progress {
        if (problem in solved) return this
        return copy(solved = solved + problem, steps = steps + PROBLEM_STEPS, activeDays = activeDays + today)
    }

    fun due(today: Int): List<String> = lessons.filterValues { it.dueOn <= today }.entries.sortedBy { it.value.dueOn }.map { it.key }

    fun streak(today: Int): Int {
        val first = activeDays.minOrNull() ?: return 0
        var day = if (today in activeDays) today else today - 1
        var count = 0
        var rest: Int? = null
        while (day >= first) {
            when {
                day in activeDays -> count++
                rest == null || rest - day >= 7 -> rest = day
                else -> return count
            }
            day--
        }
        return count
    }

    fun tailLost(today: Int): Boolean = activeDays.isNotEmpty() && streak(today) == 0

    companion object {
        val GAPS = listOf(1, 3, 7, 21)
        const val LESSON_STEPS = 20
        const val REVIEW_STEPS = 5
        const val PROBLEM_STEPS = 10
    }
}
