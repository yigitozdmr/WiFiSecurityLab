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
import dev.wifisecuritylab.app.domain.home.HomeSession
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.home.MyNetwork
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MyNetworkTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private var state by mutableStateOf(ScanState())
    private var session by mutableStateOf(HomeSession())
    private var rechecks = 0

    private fun show() = ui.runOnUiThread {
        ui.activity.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MyNetwork(state, session, { session = session.copy(owned = it) }, { rechecks++ }, {})
            }
        }
    }

    private fun scanned(point: AccessPoint, connection: Connection = Connection.Known(point, "192.168.1.1")) =
        ui.runOnUiThread {
            val overview = Overview(listOf(point), connection)
            session = session.after(overview)
            state = ScanState(ScanStatus.FRESH, overview, refreshedAtMs = 1)
        }

    @Test fun examplesShowProblemsBeforeNearbyNetworks() {
        ui.onNodeWithText("Ağımı kontrol et").assertIsDisplayed()
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
        ui.onNodeWithText("Örnekleri göster").performScrollTo().performClick()
        ui.onNodeWithText("2 sorun bulundu").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("issue-OLD_ENCRYPTION").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("issue-WPS").performScrollTo().assertTextContains("WPS açık görünüyor")
        ui.onNodeWithText("Çevredeki ağlar").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Evet, ben yönetiyorum").performScrollTo().performClick()
        ui.onNodeWithTag("router-guide").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Düzelttim, tekrar kontrol et").assertDoesNotExist()
        ui.onNodeWithText("Cihaz moduna dön").performScrollTo().performClick()
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
    }

    @Test fun everyConnectionStateIsExplained() {
        val point = AccessPoint("Home", Protocol.MIXED, 5180, -48)
        show()
        ui.onNodeWithText("Bir Wi-Fi ağına bağlı değilsiniz").assertIsDisplayed()
        scanned(point, Connection.Unverified)
        ui.onNodeWithText("Bağlı olduğunuz ağ doğrulanamadı").assertIsDisplayed()
        scanned(point)
        ui.onNodeWithText("Taramada sorun görünmedi").assertIsDisplayed()
        scanned(point.copy(protocol = Protocol.ENTERPRISE))
        ui.onNodeWithText("Net sonuç verilemedi").assertIsDisplayed()
        ui.onNodeWithText("Sertifika ve sunucu", substring = true).assertIsDisplayed()
    }

    @Test fun ownerGetsRouterStepsAndSeesWhatWasFixed() {
        val point = AccessPoint("Home", Protocol.WPA2, 2412, -48, wps = true)
        show()
        scanned(point)
        ui.onNodeWithText("Ne yapmalı?", substring = true).assertDoesNotExist()
        ui.onNodeWithText("Evet, ben yönetiyorum").performScrollTo().performClick()
        ui.onNodeWithTag("guest-guide").assertDoesNotExist()
        ui.onNodeWithText("192.168.1.1", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("TP-Link").performScrollTo().performClick()
        ui.onNodeWithText("(Wireless) → WPS", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Düzelttim, tekrar kontrol et").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(1, rechecks) }
        scanned(point.copy(protocol = Protocol.MIXED, wps = false))
        ui.onNodeWithText("Artık görünmüyor: WPS, WPA3 önerisi").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("router-guide").assertDoesNotExist()
        ui.onNodeWithTag("owner-checklist").performScrollTo().assertIsDisplayed()
    }

    @Test fun guestGetsProtectionAdviceInsteadOfRouterSteps() {
        show()
        scanned(AccessPoint("Dorm", Protocol.OPEN, 2412, -48))
        ui.onNodeWithText("Hayır").performScrollTo().performClick()
        ui.onNodeWithTag("guest-guide").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("mobil verinizi", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("router-guide").assertDoesNotExist()
        ui.onNodeWithText("Ne yapmalı?", substring = true).assertDoesNotExist()
    }
}
