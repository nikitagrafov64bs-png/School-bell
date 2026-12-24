package com.school.bells

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class Phase { LESSON, BREAK, BEFORE_SCHOOL, AFTER_SCHOOL, WEEKEND, VACATION }

data class BellState(
    val phase: Phase,
    val targetTime: LocalTime?,
    val remainingSeconds: Long,
    val current: Lesson?,
    val next: Lesson?,
    val label: String,
    val info: String
)

object BellCalculator {

    fun compute(now: LocalDateTime, vacations: List<Pair<LocalDate, LocalDate>>): BellState {
        val today = now.toLocalDate()
        val time = now.toLocalTime()
        val dow = today.dayOfWeek.value

        vacations.firstOrNull { today >= it.first && today <= it.second }?.let { v ->
            return BellState(
                Phase.VACATION, null, 0, null, null,
                "Каникулы", "до ${v.second}"
            )
        }

        if (dow == 6 || dow == 7) {
            return BellState(Phase.WEEKEND, null, 0, null, null, "Выходной", "Уроков нет")
        }

        val lessons = ScheduleData.lessonsFor(dow)
        if (lessons.isEmpty()) {
            return BellState(Phase.WEEKEND, null, 0, null, null, "Нет уроков", "Сегодня занятий нет")
        }

        lessons.firstOrNull { !time.isBefore(it.start) && time.isBefore(it.end) }?.let { cur ->
            val next = lessons.firstOrNull { it.number > cur.number }
            val remain = Duration.between(time, cur.end).seconds
            return BellState(
                Phase.LESSON, cur.end, remain, cur, next,
                "До перемены",
                "Сейчас: ${cur.subject} (${cur.number})" + (next?.let { " · Далее: ${it.subject} (${it.number})" } ?: "")
            )
        }

        for (i in 0 until lessons.size - 1) {
            val cur = lessons[i]
            val nxt = lessons[i + 1]
            if (!time.isBefore(cur.end) && time.isBefore(nxt.start)) {
                val remain = Duration.between(time, nxt.start).seconds
                return BellState(
                    Phase.BREAK, nxt.start, remain, null, nxt,
                    "До звонка на урок",
                    "Далее: ${nxt.subject} (${nxt.number})"
                )
            }
        }

        val first = lessons.first()
        if (time.isBefore(first.start)) {
            val remain = Duration.between(time, first.start).seconds
            return BellState(
                Phase.BEFORE_SCHOOL, first.start, remain, null, first,
                "До начала уроков",
                "Первый: ${first.subject} (${first.number})"
            )
        }

        return BellState(Phase.AFTER_SCHOOL, null, 0, null, null, "Уроки закончились", "Отдыхай")
    }
}
