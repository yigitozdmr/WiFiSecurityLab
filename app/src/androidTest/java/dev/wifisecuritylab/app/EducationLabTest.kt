package dev.wifisecuritylab.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class EducationLabTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun choose(label: String) {
        ui.onNode(hasText(label) and hasClickAction()).performScrollTo().performClick()
    }

    private fun checkText(label: String) {
        ui.onNodeWithText(label).performScrollTo().assertIsDisplayed()
    }

    @Test fun compareCorrectAndReset() {
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-Education").performClick()
        if (ui.activity.resources.configuration.screenWidthDp >= 840) {
            ui.onNodeWithTag("education-wide").assertExists()
        }
        ui.onNodeWithTag("scan-IDLE").assertDoesNotExist()
        choose("Yalnızca bildirim gönder")
        checkText("Risk sürüyor")
        checkText("Diğer seçeneğin sonucu")
        choose("Deneme sıklığını sınırla")
        checkText("Önerilen önlem")
        choose("Sonraki senaryo")
        choose("Yaygın parolaları reddet")
        choose("Sonraki senaryo")
        choose("Yalnızca WPA3-Personal")
        checkText("Tüm senaryoları çözdün")
        choose("Baştan başla")
        ui.onNodeWithText("Tüm senaryoları çözdün").assertDoesNotExist()
        checkText("Bir önlem seç. Sonucu görmek için kararını değiştirebilirsin.")
    }

    @Test fun selectedCaseSurvivesRecreation() {
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-Education").performClick()
        choose("WPA2 ve WPA3")
        choose("WPA2/WPA3 geçiş modu")
        ui.activityRule.scenario.recreate()
        checkText("Risk sürüyor")
        choose("Yalnızca WPA3-Personal")
        checkText("Önerilen önlem")
    }
}
