package dev.wifisecuritylab.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.wifisecuritylab.app.domain.history.*
import dev.wifisecuritylab.app.feature.history.HistoryScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun deletingSummariesRequiresConfirmation() {
        val history = History(true, listOf(SavedScan(42, ScanSummary(1L, 7, 2, 3, 1))))
        var deleted: Long? = null
        var cleared = false
        ui.runOnUiThread {
            ui.activity.setContent {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    HistoryScreen(history, false, false, {}, { deleted = it }, { cleared = true })
                }
            }
        }
        ui.onNodeWithText("Toplam 7", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Kaydı sil").performScrollTo().performClick()
        ui.onNodeWithText("Vazgeç").performClick()
        ui.runOnIdle { assertEquals(null, deleted) }
        ui.onNodeWithText("Kaydı sil").performClick()
        ui.onNodeWithTag("confirm-removal").performClick()
        ui.runOnIdle { assertEquals(42L, deleted) }
        ui.onNodeWithText("Tüm kayıtları sil").performScrollTo().performClick()
        ui.runOnIdle { assertFalse(cleared) }
        ui.onNodeWithTag("confirm-removal").performClick()
        ui.runOnIdle { assertTrue(cleared) }
    }

    @Test fun optInDemoIsolationAndDisableConfirmation() {
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-History").performClick()
        ui.waitUntil(10_000) { ui.onAllNodesWithTag("history-toggle").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("history-toggle").assertIsOff().performClick()
        ui.waitUntil(10_000) { ui.onAllNodes(hasTestTag("history-toggle") and isOn()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("nav-Home").performClick()
        ui.onNodeWithText("Örnek sonucu gör").performScrollTo().performClick()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithTag("tab-analysis").performClick()
        ui.onNodeWithText("Kritik veya yüksek riskli ağ sayısı 2").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Sinyal dağılımı").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-History").performClick()
        ui.onNodeWithText("Henüz kayıt yok", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("history-toggle").performScrollTo().performClick()
        ui.onNodeWithText("Vazgeç").performClick()
        ui.onNodeWithTag("history-toggle").assertIsOn().performClick()
        ui.onNodeWithTag("confirm-removal").performClick()
        ui.waitUntil(10_000) { ui.onAllNodes(hasTestTag("history-toggle") and isOff()).fetchSemanticsNodes().isNotEmpty() }
    }
}
