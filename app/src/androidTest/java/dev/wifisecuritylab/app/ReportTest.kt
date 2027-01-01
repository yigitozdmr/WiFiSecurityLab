package dev.wifisecuritylab.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.wifisecuritylab.app.domain.report.maskedReportOrNull
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.report.ReportModel
import dev.wifisecuritylab.app.feature.report.render
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ReportTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun demoPreviewClosesAndIsRemovedWithExamples() {
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("Raporu önizle").assertDoesNotExist()
        ui.onNodeWithText("Örnek sonucu gör").performScrollTo().performClick()
        ui.onNodeWithTag("tab-analysis").performClick()
        ui.onNodeWithText("Raporu önizle").performScrollTo().performClick()
        ui.onNodeWithTag("report-preview")
            .assertTextContains("ÖRNEK VERİ", substring = true)
            .assertTextContains("7 / 8", substring = true)
            .assertTextContains("Erişim noktası · 8", substring = true)
        ui.onNodeWithText("TXT kaydet").assertIsEnabled()
        ui.onNodeWithText("Kapat").performClick()
        ui.onNodeWithText("Örnekten çık").performScrollTo().performClick()
        ui.onNodeWithText("Raporu önizle").assertDoesNotExist()
    }

    @Test fun deviceReportOmitsIdentifiersAndPreservesTime() {
        val point = AccessPoint("PRIVATE-SSID", Protocol.OPEN, 2412, -53, "02:00:00:11:22:33")
        val state = ScanState(ScanStatus.FRESH, Overview(listOf(point)), refreshedAtMs = 1000L)
        val text = requireNotNull(state.maskedReportOrNull()).render(ui.activity.resources)
        assertTrue(text.contains("1970-01-01T00:00:01Z"))
        assertTrue(text.contains("Kritik · 1"))
        assertFalse(text.contains("ÖRNEK VERİ"))
        listOf(point.name, requireNotNull(point.bssid), "2412", "-53").forEach {
            assertFalse(text.contains(it))
        }
    }

    @Test fun cancellationKeepsPreviewWithoutReportingSuccess() {
        val model = ReportModel()
        model.show("demo")
        model.start()
        model.save(ui.activity.contentResolver, null)
        assertFalse(model.busy)
        assertNull(model.message)
        assertEquals("demo", model.preview)
    }
}
