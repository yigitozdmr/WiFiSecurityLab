package dev.wifisecuritylab.app.domain.education

enum class Exercise(val recommended: Int) {
    RATE_LIMIT(1),
    COMMON_PASSWORD(0),
    WIFI_MODE(1);

    fun select(option: Int): Decision {
        require(option in 0..1)
        return Decision(option, option == recommended)
    }
}

data class Decision(val option: Int, val recommended: Boolean)

class Practice(private val answers: Map<Exercise, Decision> = emptyMap()) {
    operator fun get(exercise: Exercise) = answers[exercise]

    val resolved = answers.values.count { it.recommended }
    val complete = resolved == Exercise.entries.size

    fun choose(exercise: Exercise, option: Int) =
        Practice(answers + (exercise to exercise.select(option)))

    fun nextAfter(current: Exercise): Exercise? {
        val cases = Exercise.entries
        return (1..cases.size).map { cases[(current.ordinal + it) % cases.size] }
            .firstOrNull { answers[it]?.recommended != true }
    }
}
