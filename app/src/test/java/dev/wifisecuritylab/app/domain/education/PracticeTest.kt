package dev.wifisecuritylab.app.domain.education

import org.junit.Assert.*
import org.junit.Test

class PracticeTest {
    @Test fun changingAChoiceReplacesTheResult() {
        val case = Exercise.RATE_LIMIT
        val start = Practice()
        val protected = start.choose(case, 1).choose(case, 1)
        assertNull(start[case])
        assertEquals(1, protected.resolved)
        assertEquals(0, protected.choose(case, 0).resolved)
    }

    @Test fun revisitUnresolvedCasesAndFinish() {
        val practice = Practice().choose(Exercise.RATE_LIMIT, 0)
            .choose(Exercise.COMMON_PASSWORD, 0).choose(Exercise.WIFI_MODE, 1)
        assertEquals(Exercise.RATE_LIMIT, practice.nextAfter(Exercise.WIFI_MODE))
        val complete = practice.choose(Exercise.RATE_LIMIT, 1)
        assertTrue(complete.complete)
        assertNull(complete.nextAfter(Exercise.WIFI_MODE))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidSelectionIsRejected() {
        Practice().choose(Exercise.WIFI_MODE, 2)
    }
}
