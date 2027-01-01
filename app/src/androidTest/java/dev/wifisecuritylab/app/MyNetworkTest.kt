package dev.wifisecuritylab.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.home.MyNetwork
import org.junit.Rule
import org.junit.Test

class MyNetworkTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun examplesShowProblemsBeforeNearbyNetworks() {
        ui.onNodeWithText("Ağımı kontrol et").assertIsDisplayed()
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
        ui.onNodeWithText("Örnekleri göster").performScrollTo().performClick()
        ui.onNodeWithText("2 sorun bulundu").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("issue-OLD_ENCRYPTION").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("issue-WPS").performScrollTo().assertTextContains("WPS açık görünüyor")
        ui.onNodeWithText("Çevredeki ağlar").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Cihaz moduna dön").performScrollTo().performClick()
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
    }

    @Test fun everyConnectionStateIsExplained() {
        val point = AccessPoint("Home", Protocol.MIXED, 5180, -48)
        var data by mutableStateOf(Overview())
        ui.runOnUiThread {
            ui.activity.setContent {
                Column(Modifier.verticalScroll(rememberScrollState())) { MyNetwork(data) }
            }
        }
        ui.onNodeWithText("Bir Wi-Fi ağına bağlı değilsiniz").assertIsDisplayed()
        ui.runOnUiThread { data = Overview(listOf(point), Connection.Unverified) }
        ui.onNodeWithText("Bağlı olduğunuz ağ doğrulanamadı").assertIsDisplayed()
        ui.runOnUiThread { data = Overview(listOf(point), Connection.Known(point)) }
        ui.onNodeWithText("Taramada sorun görünmedi").assertIsDisplayed()
        val unclear = point.copy(protocol = Protocol.ENTERPRISE)
        ui.runOnUiThread { data = Overview(listOf(unclear), Connection.Known(unclear)) }
        ui.onNodeWithText("Net sonuç verilemedi").assertIsDisplayed()
        ui.onNodeWithText("Sertifika ve sunucu", substring = true).assertIsDisplayed()
    }
}
