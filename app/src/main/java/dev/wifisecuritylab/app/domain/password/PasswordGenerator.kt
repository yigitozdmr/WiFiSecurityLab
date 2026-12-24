package dev.wifisecuritylab.app.domain.password

import java.security.SecureRandom
import kotlin.math.pow

object PasswordGenerator {
    const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
    val lengths = listOf(16, 20, 24, 32)
    private val random = SecureRandom()

    fun generate(length: Int): CharArray {
        require(length in lengths)
        return CharArray(length) { ALPHABET[random.nextInt(ALPHABET.length)] }
    }
}

// This model applies only to independent uniform choices from our 64-symbol alphabet.
class GenerationEstimate(length: Int) {
    init { require(length in PasswordGenerator.lengths) }

    val bits = 6 * length
    val averageYears = (2.0.pow(bits) + 1) / 2 / (365.25 * 24 * 60 * 60)
}
