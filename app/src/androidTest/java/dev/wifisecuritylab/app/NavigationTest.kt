package dev.wifisecuritylab.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.navigation.LabApp
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun riskFiltersExplainLegacyOptionsAndUnknownCoverage() {
        ui.onNodeWithText("Örnekleri göster").performScrollTo().performClick()
        ui.onNodeWithTag("nav-Analysis").performClick()
        ui.onNodeWithText("7 / 8").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("risk-HIGH").performScrollTo().performClick()
        ui.onNodeWithText("35 / 100").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Bulguyu incele").performScrollTo().performClick()
        ui.onNodeWithText("TKIP desteği nedeniyle üst sınır 35.").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("risk-UNRATED").performScrollTo().performClick()
        ui.onNodeWithText("35 / 100").assertDoesNotExist()
        ui.onNodeWithText("Puanlanmadı").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Bulguyu incele").performScrollTo().performClick()
        ui.onNodeWithText("Koruma türü güvenilir", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test fun compactWindowUsesBottomBarAndSupportsFiltering() {
        ui.runOnUiThread {
            ui.activity.setContent { Box(Modifier.size(360.dp, 740.dp)) { LabApp() } }
        }
        ui.onNodeWithTag("bottom").assertIsDisplayed()
        ui.onNodeWithTag("scan-IDLE").assertIsDisplayed()
        ui.onNodeWithText("Örnekleri göster").performScrollTo().performClick()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("2,4 GHz").performScrollTo().performClick()
        ui.onNodeWithText("Lab • Atlas").assertDoesNotExist()
        ui.onNodeWithText("Lab • Orion").performScrollTo().performClick()
        ui.onNodeWithText("2437 MHz").performScrollTo().assertIsDisplayed()
    }

    @Test fun layoutFitsWindow() {
        ui.onNodeWithText("Örnekleri göster").performClick()
        val width = ui.activity.resources.configuration.screenWidthDp
        ui.onNodeWithTag(if (width >= 600) "rail" else "bottom").assertIsDisplayed()
        ui.onNodeWithText("ÖRNEK VERİ").assertIsDisplayed()
        ui.onNodeWithText("Benim ağım").assertIsDisplayed()
        // Nearby networks follow the connected network, so short windows need scrolling.
        if (width >= 840) ui.onNodeWithTag("twoColumns").performScrollTo().assertIsDisplayed()
    }

    @Test fun examplesCanBeRemovedAndRestored() {
        ui.onNodeWithText("Örnekleri göster").performClick()
        ui.onNodeWithTag("settings").performClick()
        ui.onNodeWithText("Örnek verileri göster").performClick()
        ui.onNodeWithText("Özet").performClick()
        ui.onNodeWithText("Gösterilecek ağ yok").assertIsDisplayed()
        ui.onNodeWithText("Lab • Atlas").assertDoesNotExist()
        ui.onNodeWithText("Örnekleri göster").performClick()
        ui.onNodeWithText("Analizi incele").performScrollTo().performClick()
        ui.onNodeWithText("Açık ağ sayısı: 1").performScrollTo().assertIsDisplayed()
    }

    @Test fun destinationsAreReachable() {
        ui.onNodeWithText("Örnekleri göster").performClick()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("Lab • Lyra").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Parola").performClick()
        ui.onNodeWithText("Parola laboratuvarı").assertIsDisplayed()
        ui.onNodeWithText("Eğitim").performClick()
        ui.onNodeWithText("Güvenlik eğitimi").assertIsDisplayed()
    }
}
