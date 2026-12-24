package com.school.bells

import java.time.LocalTime

data class Lesson(
    val number: Int,
    val subject: String,
    val cabinet: String,
    val start: LocalTime,
    val end: LocalTime
)

object ScheduleData {

    val bells = mapOf(
        1 to (LocalTime.of(8, 20) to LocalTime.of(9, 0)),
        2 to (LocalTime.of(9, 10) to LocalTime.of(9, 50)),
        3 to (LocalTime.of(10, 5) to LocalTime.of(10, 45)),
        4 to (LocalTime.of(11, 5) to LocalTime.of(11, 45)),
        5 to (LocalTime.of(11, 55) to LocalTime.of(12, 35)),
        6 to (LocalTime.of(12, 50) to LocalTime.of(13, 30)),
        7 to (LocalTime.of(13, 40) to LocalTime.of(14, 20))
    )

    private val subjects: Map<Int, List<Pair<String, String>>> = mapOf(
        1 to listOf(
            "Разговоры о важном" to "кабинет музыки и ИЗО",
            "Алгебра" to "кабинет информатики",
            "Русский язык" to "кабинет русского языка",
            "География" to "кабинет географии",
            "Физика" to "кабинет физики",
            "Читательская грамотность" to "кабинет русского языка",
            "Физкультура" to "физкультурный зал"
        ),
        2 to listOf(
            "Геометрия" to "кабинет информатики",
            "Англ. яз." to "кабинет иностранного яз.",
            "Вероятность и статистика" to "кабинет информатики",
            "Литература" to "кабинет географии",
            "История" to "кабинет музыки и ИЗО",
            "Англ. яз." to "кабинет иностранного яз.",
            "Музыка" to "кабинет музыки и ИЗО"
        ),
        3 to listOf(
            "Биология" to "кабинет биологии",
            "История" to "кабинет музыки и ИЗО",
            "Алгебра" to "кабинет информатики",
            "Информатика" to "кабинет информатики",
            "Русский язык" to "кабинет русского языка",
            "ИЗО" to "кабинет проектной деят.",
            "Физкультура" to "физкультурный зал"
        ),
        4 to listOf(
            "Алгебра" to "кабинет информатики",
            "Литература" to "кабинет географии",
            "История" to "кабинет музыки и ИЗО",
            "Физика" to "кабинет физики",
            "Русский язык" to "кабинет русского языка",
            "География" to "кабинет географии",
            "Россия — мои горизонты" to "кабинет музыки и ИЗО"
        ),
        5 to listOf(
            "Геометрия" to "кабинет информатики",
            "Англ. яз." to "кабинет иностранного яз.",
            "Русский язык" to "кабинет русского языка",
            "Труд (технология)" to "кабинет технологии",
            "Труд (технология)" to "кабинет технологии",
            "Математическая грамотность" to "кабинет информатики"
        )
    )

    fun lessonsFor(dayOfWeek: Int): List<Lesson> {
        val list = subjects[dayOfWeek] ?: return emptyList()
        return list.mapIndexed { idx, (subj, cab) ->
            val num = idx + 1
            val (start, end) = bells[num] ?: (LocalTime.MIN to LocalTime.MIN)
            Lesson(num, subj, cab, start, end)
        }
    }
}
