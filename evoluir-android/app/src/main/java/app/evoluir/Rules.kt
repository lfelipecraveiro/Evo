package app.evoluir

import java.time.LocalDate

val AREAS = listOf("Saúde", "Estudos", "Profissão", "Disciplina", "Produtividade", "Organização", "Finanças", "Leitura", "Espiritualidade")

/** log: data ISO -> true quando foi feita a versão mínima. */
data class Habit(
    val id: Long, val name: String, val area: Int, val minimum: String,
    val paused: Boolean = false, val log: Map<String, Boolean> = emptyMap()
)

fun toggle(h: Habit, day: String, low: Boolean) =
    h.copy(log = if (day in h.log) h.log - day else h.log + (day to low))

fun perDay(habits: List<Habit>) = habits.flatMap { it.log.keys }.groupingBy { it }.eachCount()

/** 20 XP completo, 10 mínimo, +30 pela missão de 3 hábitos no dia. */
fun xp(habits: List<Habit>): Int =
    habits.sumOf { h -> h.log.values.map { if (it) 10 else 20 }.sum() } +
        perDay(habits).values.count { it >= 3 } * 30

/** Retorna nível, XP dentro do nível e XP necessário. */
fun level(total: Int): Triple<Int, Int, Int> {
    var level = 1
    var rest = total
    while (rest >= level * 100) { rest -= level * 100; level++ }
    return Triple(level, rest, level * 100)
}

/** Dias ativos em sequência. Um dia isolado sem registro não quebra a sequência. */
fun streak(days: Set<String>, today: LocalDate): Int {
    var day = if (today.toString() in days) today else today.minusDays(1)
    var count = 0
    var gap = 0
    while (gap < 2) {
        if (day.toString() in days) { count++; gap = 0 } else gap++
        day = day.minusDays(1)
    }
    return count
}
