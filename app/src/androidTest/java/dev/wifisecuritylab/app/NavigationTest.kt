package dev.wifisecuritylab.app

import android.content.res.Configuration
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.navigation.LabApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun showPhone(fontScale: Float = 1f, night: Int? = null) = ui.runOnUiThread {
        ui.activity.setContent {
            val configuration = Configuration(LocalConfiguration.current)
            night?.let {
                configuration.uiMode = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or it
            }
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale),
                LocalConfiguration provides configuration,
            ) { Box(Modifier.size(360.dp, 740.dp).testTag("phone")) { LabApp() } }
        }
    }

    private fun showExamples() = ui.onNodeWithText("Örnek sonucu gör").reveal().performClick()

    private fun openAnalysis() {
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithTag("tab-analysis").reveal().performClick()
    }

    private fun openTool(name: String) {
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-$name").reveal().performClick()
    }

    private fun assertAboveMenu(action: SemanticsNodeInteraction) {
        action.assertIsDisplayed()
        val menu = ui.onNodeWithTag("bottom").getUnclippedBoundsInRoot()
        assertTrue(action.getUnclippedBoundsInRoot().bottom <= menu.top)
    }

    @Test fun phoneShowsMainActionsAndExampleLabelWithoutScrolling() {
        showPhone()
        assertAboveMenu(ui.onNodeWithText("Kontrol et"))
        ui.onNodeWithText("Örnek sonucu gör").performClick()
        assertAboveMenu(ui.onNodeWithText("Hayır"))
        assertAboveMenu(ui.onNodeWithText("Evet"))
        ui.onNodeWithText("Evet").performClick()
        assertAboveMenu(ui.onNodeWithText("Düzeltmeye başla"))
        ui.onNodeWithText("Değiştir").reveal().performClick()
        ui.onNodeWithText("Hayır").performClick()
        ui.onNodeWithText("Daha fazla").reveal().performClick()
        ui.onNodeWithText("İki adımlı doğrulamayı aç").reveal().assertIsDisplayed()
        assertAboveMenu(ui.onNodeWithText("Wi-Fi ayarlarını aç"))
        ui.onNodeWithText("Örnek veri").assertIsDisplayed()
        openAnalysis()
        ui.onNodeWithText("Raporu önizle").reveal()
        ui.onNodeWithText("Örnek veri").assertIsDisplayed()
    }

    @Test fun menusReachTheScreenEdge() {
        showPhone()
        assertEquals(ui.onNodeWithTag("phone").getUnclippedBoundsInRoot().bottom,
            ui.onNodeWithTag("bottom").getUnclippedBoundsInRoot().bottom)
    }

    @Test fun fixFlowKeepsTheMenuInWideWindows() {
        showExamples()
        ui.onNodeWithText("Evet").reveal().performClick()
        ui.onNodeWithText("Düzeltmeye başla").reveal().performClick()
        ui.onNodeWithTag("router-guide").assertIsDisplayed()
        ui.onNodeWithTag("bottom").assertDoesNotExist()
        if (ui.activity.resources.configuration.screenWidthDp >= 600) {
            ui.onNodeWithTag("nav-Home").assertIsSelected().performClick()
            ui.onNodeWithTag("home-ACTION").assertIsDisplayed()
        }
    }

    @Test fun riskFiltersExplainLegacyOptionsAndUnknownCoverage() {
        showExamples()
        openAnalysis()
        ui.onNodeWithText("7 / 8").reveal().assertIsDisplayed()
        // Chips scroll sideways in their own row. Bring the row into view through its neighbours first.
        ui.onAllNodesWithText("Ayrıntı").onFirst().reveal()
        ui.onNodeWithTag("risk-HIGH").reveal().assertIsDisplayed().performClick()
        ui.onNodeWithText("35 / 100").reveal().assertIsDisplayed()
        ui.onNodeWithText("Ayrıntı").reveal().performClick()
        ui.onNodeWithText("TKIP desteği nedeniyle üst sınır 35.").reveal().assertIsDisplayed()
        ui.onNodeWithText("Puan nasıl hesaplanıyor?").reveal()
        ui.onNodeWithTag("risk-UNRATED").reveal().assertIsDisplayed().performClick()
        ui.onNodeWithText("35 / 100").assertDoesNotExist()
        ui.onNode(hasText("Puanlanmadı") and hasAnyAncestor(hasTestTag("finding")))
            .reveal().assertIsDisplayed()
        ui.onNodeWithText("Ayrıntı").reveal().performClick()
        ui.onNodeWithText("Koruma türü belirlenemedi", substring = true).reveal().assertIsDisplayed()
    }

    @Test fun compactWindowUsesBottomBarAndSupportsFiltering() {
        showPhone()
        ui.onNodeWithTag("bottom").assertIsDisplayed()
        ui.onNodeWithTag("scan-IDLE").assertIsDisplayed()
        showExamples()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("2,4 GHz").reveal().performClick()
        ui.onNodeWithText("Lab • Atlas").assertDoesNotExist()
        ui.onNodeWithText("2437 MHz").assertDoesNotExist()
        ui.onNodeWithText("Lab • Orion").reveal().performClick()
        ui.onNodeWithText("2437 MHz").reveal().assertIsDisplayed()
    }

    @Test fun layoutFitsWindow() {
        showExamples()
        val width = ui.activity.resources.configuration.screenWidthDp
        ui.onNodeWithTag(if (width >= 600) "rail" else "bottom").assertIsDisplayed()
        ui.onNodeWithText("Örnek veri").assertIsDisplayed()
        ui.onNodeWithText("2 sorun var").reveal().assertIsDisplayed()
        openAnalysis()
        // The charts are taller than a short window, so scroll to them first.
        if (width >= 840) ui.onNodeWithTag("twoColumns").reveal().assertIsDisplayed()
    }

    @Test fun examplesCanBeRemovedAndRestored() {
        showExamples()
        openTool("Settings")
        ui.onNodeWithTag("samples-toggle").assertIsOn().performClick().assertIsOff()
        ui.onNodeWithTag("nav-Home").performClick()
        ui.onNodeWithTag("scan-IDLE").assertIsDisplayed()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("Çevrende hangi ağlar var?").reveal().assertIsDisplayed()
        ui.onNodeWithText("Lab • Atlas").assertDoesNotExist()
        showExamples()
        ui.onNodeWithText("Lab • Atlas").reveal().assertIsDisplayed()
        ui.onNodeWithTag("tab-analysis").reveal().performClick()
        ui.onNodeWithText("Parolasız ağ sayısı: 1").reveal().assertIsDisplayed()
    }

    @Test fun destinationsAreReachable() {
        showExamples()
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("Lab • Lyra").reveal().assertIsDisplayed()
        listOf("Password" to "Güçlü parola oluştur", "Education" to "Kendini dene", "History" to "Geçmiş",
            "Settings" to "Ayarlar").forEach { (tool, title) ->
            openTool(tool)
            ui.onNodeWithText(title).assertIsDisplayed()
            ui.onNodeWithTag("tool-$tool").assertDoesNotExist()
            ui.onNodeWithTag("back").performClick()
            ui.onNodeWithTag("tool-$tool").reveal().assertIsDisplayed()
        }
    }

    @Test fun startScreenHasOnePrimaryButton() {
        ui.onNodeWithTag("scan-IDLE").assertIsDisplayed()
        ui.onAllNodesWithTag("primary").assertCountEquals(1)
        ui.onNodeWithTag("primary").assertTextEquals("Kontrol et").assertHeightIsAtLeast(56.dp)
        ui.onNodeWithText("GPS okunmaz", substring = true).assertDoesNotExist()
        ui.onNodeWithText("Neden?").reveal().performClick()
        ui.onNodeWithText("GPS okunmaz", substring = true).reveal().assertIsDisplayed()
    }

    @Test fun largestFontReachesEveryPrimaryButton() {
        showPhone(fontScale = 2f)
        ui.onNodeWithTag("primary").reveal().assertIsDisplayed()
        showExamples()
        ui.onNodeWithText("Evet").reveal().assertIsDisplayed().performClick()
        ui.onNodeWithTag("primary").reveal().assertIsDisplayed().performClick()
        ui.onNodeWithTag("router-TP_LINK").reveal().assertIsDisplayed().performClick()
        repeat(4) { ui.onNodeWithTag("primary").reveal().assertIsDisplayed().performClick() }
        ui.onNodeWithTag("home-ACTION").assertIsDisplayed()
    }

    @Test fun themeFollowsTheSystemSetting() {
        mapOf(Configuration.UI_MODE_NIGHT_NO to Color(0xFFF5F7FC), Configuration.UI_MODE_NIGHT_YES to Color(0xFF0F1420))
            .forEach { (night, background) ->
                showPhone(night = night)
                ui.onNodeWithText("Wi-Fi’ın güvende mi?").assertIsDisplayed()
                val image = ui.onNodeWithTag("phone").captureToImage().toPixelMap()
                assertEquals(background, image[image.width / 2, image.height / 100])
            }
    }
}
