package dev.wifisecuritylab.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun layoutFitsWindow() {
        val width = ui.activity.resources.configuration.screenWidthDp
        ui.onNodeWithTag(if (width >= 600) "rail" else "bottom").assertIsDisplayed()
        if (width >= 840) ui.onNodeWithTag("twoColumns").assertIsDisplayed()
        ui.onNodeWithText("ÖRNEK VERİ").assertIsDisplayed()
        ui.onNodeWithText("Ağ görünümü").assertIsDisplayed()
    }

    @Test fun examplesCanBeRemovedAndRestored() {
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
        ui.onNodeWithTag("nav-Networks").performClick()
        ui.onNodeWithText("Lab • Lyra").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Parola").performClick()
        ui.onNodeWithText("Parola laboratuvarı").assertIsDisplayed()
        ui.onNodeWithText("Eğitim").performClick()
        ui.onNodeWithText("Güvenlik eğitimi").assertIsDisplayed()
    }
}
