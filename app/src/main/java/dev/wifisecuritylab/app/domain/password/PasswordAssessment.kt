package dev.wifisecuritylab.app.domain.password

enum class Finding { BLANK, SHORT, COMMON, REPETITION, SEQUENCE, YEAR }
enum class Strength { EMPTY, WEAK, REVIEW, GOOD }

data class PasswordAssessment(
    val length: Int,
    val distinct: Int,
    val findings: Set<Finding>,
) {
    val strength = when {
        length == 0 -> Strength.EMPTY
        length < 8 || Finding.BLANK in findings || Finding.COMMON in findings ||
            Finding.REPETITION in findings -> Strength.WEAK
        findings.isNotEmpty() -> Strength.REVIEW
        else -> Strength.GOOD
    }
}

object PasswordAssessor {
    const val MIN_LENGTH = 15
    const val MAX_UNITS = 256

    private val common = listOf("password", "parola", "şifre", "sifre", "qwerty", "admin",
        "letmein", "welcome", "iloveyou", "merhaba", "abc123", "123456", "123456789")
    private val rows = listOf("1234567890", "qwertyuiop", "asdfghjkl", "zxcvbnm", "abcdefghijklmnopqrstuvwxyz")
        .flatMap { listOf(it, it.reversed()) }

    fun assess(input: CharSequence): PasswordAssessment {
        require(input.length <= MAX_UNITS)
        if (input.isEmpty()) return PasswordAssessment(0, 0, emptySet())
        val points = input.codePoints().toArray()
        try {
            val findings = buildSet {
                if (input.isBlank()) add(Finding.BLANK)
                if (points.size < MIN_LENGTH) add(Finding.SHORT)
                if (common.any { isCommonVariant(input, it) }) add(Finding.COMMON)
                if (repeated(points)) add(Finding.REPETITION)
                if (hasSequence(input)) add(Finding.SEQUENCE)
                if (hasYear(input)) add(Finding.YEAR)
            }
            points.sort()
            val distinct = 1 + (1 until points.size).count { points[it] != points[it - 1] }
            return PasswordAssessment(points.size, distinct, findings)
        } finally {
            points.fill(0)
        }
    }

    private fun isCommonVariant(input: CharSequence, word: String): Boolean {
        if (!input.startsWith(word, ignoreCase = true)) return false
        return (word.length until input.length).all { !input[it].isLetter() }
    }

    private fun repeated(points: IntArray): Boolean {
        if (points.size < 3) return false
        val run = (3 until points.size).any { i ->
            (1..3).all { points[i] == points[i - it] }
        }
        return run || (1..points.size / 2).any { period ->
            points.size % period == 0 &&
                (period until points.size).all { points[it] == points[it % period] }
        }
    }

    private fun hasSequence(input: CharSequence): Boolean =
        (0..input.length - 4).any { i ->
            rows.any { row ->
                (0..row.length - 4).any { start -> input.regionMatches(i, row, start, 4, ignoreCase = true) }
            }
        }

    private fun hasYear(input: CharSequence): Boolean =
        (0..input.length - 4).any { i ->
            (input.startsWith("19", i) || input.startsWith("20", i)) &&
                input[i + 2].isDigit() && input[i + 3].isDigit()
        }
}
