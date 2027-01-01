package dev.wifisecuritylab.app

import android.Manifest
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class DeviceScanTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun foregroundScanReturnsFreshObservations() {
        // Run only on an explicitly authorized, disposable test installation.
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveScan") == "true")
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val app = ui.activity.packageName
        automation.grantRuntimePermission(app, Manifest.permission.ACCESS_COARSE_LOCATION)
        automation.grantRuntimePermission(app, Manifest.permission.ACCESS_FINE_LOCATION)
        ui.onNodeWithText("Kontrol et").performClick()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.waitUntil(timeoutMillis = 30_000) {
            ui.onAllNodesWithTag("scan-FRESH").fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText("Temizle").performScrollTo().performClick()
        ui.onNodeWithTag("scan-IDLE").assertExists()
        ui.onNodeWithTag("nav-Home").performClick()
        ui.onNodeWithTag("scan-IDLE").assertExists()
    }
}
