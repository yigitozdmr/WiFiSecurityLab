package dev.wifisecuritylab.app.domain.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FixPlanTest {
    @Test fun oldEncryptionAndWpsNeedFiveSteps() {
        val issues = listOf(HomeIssue.OLD_ENCRYPTION, HomeIssue.WPS, HomeIssue.NO_WPA3)
        assertEquals(listOf(FixStep.MODEL, FixStep.ROUTER_PAGE, FixStep.SECURITY, FixStep.WPS, FixStep.SAVE),
            fixSteps(issues, phone = false))
    }

    @Test fun onlyPresentIssuesGetAStep() {
        assertEquals(listOf(FixStep.MODEL, FixStep.ROUTER_PAGE, FixStep.TWIN, FixStep.SAVE),
            fixSteps(listOf(HomeIssue.OPEN_TWIN), phone = false))
        listOf(HomeIssue.OPEN, HomeIssue.WEP, HomeIssue.OLD_ENCRYPTION, HomeIssue.NO_WPA3).forEach {
            assertEquals(listOf(FixStep.MODEL, FixStep.ROUTER_PAGE, FixStep.SECURITY, FixStep.SAVE),
                fixSteps(listOf(it), phone = false))
        }
    }

    @Test fun phoneHotspotSkipsRouterPages() {
        val steps = fixSteps(HomeIssue.entries, phone = true)
        assertEquals(listOf(FixStep.MODEL, FixStep.PHONE, FixStep.SAVE), steps)
        assertFalse(FixStep.ROUTER_PAGE in steps)
    }
}
