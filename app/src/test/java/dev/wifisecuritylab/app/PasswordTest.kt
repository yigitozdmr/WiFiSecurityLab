package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.domain.password.*
import org.junit.Assert.*
import org.junit.Test

class PasswordTest {
    @Test fun emptyInputHasNoVerdict() {
        assertEquals(PasswordAssessment(0, 0, emptySet()), PasswordAssessor.assess(""))
    }

    @Test fun blankAndCommonExamplesAreWeakRegardlessOfLength() {
        val blank = PasswordAssessor.assess(" ".repeat(20))
        assertTrue(Finding.BLANK in blank.findings)
        assertEquals(Strength.WEAK, blank.strength)
        for (sample in listOf("ŞİFRE2026!", "Password123456789!", "PAROLA")) {
            val result = PasswordAssessor.assess(sample)
            assertTrue(Finding.COMMON in result.findings)
            assertEquals(Strength.WEAK, result.strength)
        }
    }

    @Test fun measuresCodePointsAndPreservesWhitespace() {
        val result = PasswordAssessor.assess(" 🌿ş🌿 ")
        assertEquals(5, result.length)
        assertEquals(3, result.distinct)
        assertTrue(Finding.SHORT in result.findings)
    }

    @Test fun repeatedBlocksAndKeyboardRunsAreDetected() {
        assertTrue(Finding.REPETITION in PasswordAssessor.assess("ab🌿".repeat(7)).findings)
        assertTrue(Finding.REPETITION in PasswordAssessor.assess("lab-xxxx-test").findings)
        for (sample in listOf("xQwErx", "x4321", "zyxw", "asdf")) {
            assertTrue(Finding.SEQUENCE in PasswordAssessor.assess(sample).findings)
        }
        assertTrue(Finding.YEAR in PasswordAssessor.assess("örnek-2025-kır").findings)
    }

    @Test fun guidanceDoesNotRequireMixedCharacterTypes() {
        val sample = "sahilormanbulut"
        assertEquals(Strength.GOOD, PasswordAssessor.assess(sample).strength)
        assertTrue(Finding.SHORT in PasswordAssessor.assess(sample.dropLast(1)).findings)
        assertFalse(PasswordAssessor.assess(sample).toString().contains(sample))
    }

    @Test fun maximumInputIsBounded() {
        assertEquals(256, PasswordAssessor.assess("a".repeat(256)).length)
        assertThrows(IllegalArgumentException::class.java) { PasswordAssessor.assess("a".repeat(257)) }
    }

    @Test fun generatorUsesOnlySupportedLengthsAndUniqueAlphabet() {
        assertEquals(64, PasswordGenerator.ALPHABET.length)
        assertEquals(64, PasswordGenerator.ALPHABET.toSet().size)
        for (size in PasswordGenerator.lengths) {
            val value = PasswordGenerator.generate(size)
            try {
                assertEquals(size, value.size)
                assertTrue(value.all { it in PasswordGenerator.ALPHABET })
            } finally {
                value.fill(0.toChar())
            }
        }
        assertThrows(IllegalArgumentException::class.java) { PasswordGenerator.generate(4) }
    }

    @Test fun entropyModelIsRestrictedToGeneratorProfiles() {
        assertEquals(120, GenerationEstimate(20).bits)
        assertTrue(GenerationEstimate(24).averageYears > GenerationEstimate(20).averageYears)
        assertThrows(IllegalArgumentException::class.java) { GenerationEstimate(0) }
    }
}
