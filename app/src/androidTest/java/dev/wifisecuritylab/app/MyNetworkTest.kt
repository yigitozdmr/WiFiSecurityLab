package dev.wifisecuritylab.app

import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.wifisecuritylab.app.core.designsystem.LabTheme
import dev.wifisecuritylab.app.domain.home.HomeSession
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.home.FixFlow
import dev.wifisecuritylab.app.feature.home.HomeActions
import dev.wifisecuritylab.app.feature.home.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MyNetworkTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private var state by mutableStateOf(ScanState())
    private var session by mutableStateOf(HomeSession())
    private var fixing by mutableStateOf(false)
    private var scans = 0

    private fun show() = ui.runOnUiThread {
        ui.activity.setContent {
            LabTheme {
                val check = session.check
                if (fixing && check != null) {
                    FixFlow(check.issues, "192.168.1.1", { scans++ }) { fixing = false }
                } else {
                    HomeScreen(state, session, HomeActions({ scans++ }, {}, { session = session.copy(owned = it) },
                        { fixing = true }, {}))
                }
            }
        }
    }

    private fun scanned(point: AccessPoint, connection: Connection = Connection.Known(point, "192.168.1.1")) =
        ui.runOnUiThread {
            val overview = Overview(listOf(point), connection)
            session = session.after(overview)
            state = ScanState(ScanStatus.FRESH, overview, refreshedAtMs = 1)
        }

    private fun click(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
    private fun checkText(text: String, substring: Boolean = false) =
        ui.onNodeWithText(text, substring).performScrollTo().assertIsDisplayed()
    private fun next() = ui.onNodeWithTag("primary").performScrollTo().performClick()

    @Test fun examplesShowProblemsAndFixStepsWithoutScanning() {
        checkText("Wi-Fi’ın güvende mi?")
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
        click("Örnek sonucu gör")
        ui.onNodeWithTag("home-ACTION").assertIsDisplayed()
        checkText("2 sorun var")
        ui.onNodeWithTag("issue-OLD_ENCRYPTION").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("issue-WPS").performScrollTo().assertTextContains("WPS açık")
        ui.onNodeWithText("PIN yöntemi etkinse", substring = true).assertDoesNotExist()
        ui.onNodeWithTag("issue-WPS").performClick()
        checkText("PIN yöntemi etkinse", substring = true)
        click("Evet")
        click("Düzeltmeye başla")
        ui.onNodeWithTag("router-guide").assertIsDisplayed()
        ui.onNodeWithTag("nav-Home").assertDoesNotExist()
        click("Bilmiyorum")
        repeat(3) { next() }
        checkText("Adım 5 / 5")
        ui.onNodeWithText("Tekrar kontrol et").assertDoesNotExist()
        click("Bitir")
        ui.onNodeWithTag("home-ACTION").assertIsDisplayed()
        click("Örnekten çık")
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
        ui.onNodeWithTag("scan-IDLE").assertIsDisplayed()
    }

    @Test fun everyConnectionStateIsExplained() {
        val point = AccessPoint("Home", Protocol.MIXED, 5180, -48)
        show()
        scanned(point, Connection.None)
        checkText("Wi-Fi’a bağlı değilsin")
        scanned(point, Connection.Unverified)
        checkText("Ağın taramada görünmedi")
        scanned(point)
        checkText("Sorun görünmüyor")
        scanned(point.copy(protocol = Protocol.ENTERPRISE))
        checkText("Emin olamadık")
        ui.onNodeWithTag("encryption").performScrollTo().performClick()
        checkText("Sertifika ve sunucu", substring = true)
    }

    @Test fun everyScanProblemNamesOneNextStep() {
        show()
        val titles = mapOf(ScanStatus.DENIED to "Konum izni gerekli", ScanStatus.LOCATION_OFF to "Konumu aç",
            ScanStatus.WIFI_OFF to "Wi-Fi’ı aç", ScanStatus.LIMITED to "Biraz bekle",
            ScanStatus.REJECTED to "Sonuç alınamadı", ScanStatus.TIMEOUT to "Sonuç alınamadı",
            ScanStatus.STALE to "Sonuç alınamadı", ScanStatus.EMPTY to "Sonuç alınamadı",
            ScanStatus.INTERRUPTED to "Sonuç alınamadı", ScanStatus.ERROR to "Sonuç alınamadı")
        titles.forEach { (status, title) ->
            ui.runOnUiThread { state = ScanState(status) }
            ui.onNodeWithTag("scan-$status").assertIsDisplayed()
            checkText(title)
            ui.onAllNodesWithTag("primary").assertCountEquals(1)
        }
        ui.runOnUiThread { state = ScanState(ScanStatus.UNSUPPORTED) }
        checkText("Bu cihazda çalışmıyor")
        ui.onNodeWithTag("primary").assertDoesNotExist()
    }

    @Test fun failedRefreshMarksTheLastResultAsOld() {
        show()
        scanned(AccessPoint("Home", Protocol.WPA2, 2412, -48, wps = true))
        ui.runOnUiThread { state = state.failure(ScanStatus.TIMEOUT) }
        ui.onNodeWithTag("home-ACTION").assertDoesNotExist()
        checkText("Önceki sonuç: 1 sorun var")
        checkText("01.01", substring = true)
    }

    @Test fun ownerGetsRouterStepsAndSeesWhatWasFixed() {
        val point = AccessPoint("Home", Protocol.WPA2, 2412, -48, wps = true)
        show()
        scanned(point)
        ui.onNodeWithText("Düzeltmeye başla").assertDoesNotExist()
        click("Evet")
        ui.onNodeWithTag("guest-guide").assertDoesNotExist()
        click("Düzeltmeye başla")
        click("TP-Link")
        checkText("192.168.1.1")
        next()
        checkText("Şifrelemeyi değiştir")
        next()
        checkText("WPS’i kapat")
        ui.onNodeWithTag("menu-path").performScrollTo()
            .assertContentDescriptionEquals("Gelişmiş (Advanced), Kablosuz (Wireless), WPS")
        next()
        ui.runOnIdle { assertEquals(0, scans) }
        click("Tekrar kontrol et")
        ui.runOnIdle { assertEquals(1, scans); assertFalse(fixing) }
        scanned(point.copy(protocol = Protocol.MIXED, wps = false))
        checkText("Düzeldi: WPS, WPA3 önerisi")
        ui.onNodeWithText("Düzeltmeye başla").assertDoesNotExist()
        ui.onNodeWithTag("owner-checklist").performScrollTo().assertIsDisplayed()
    }

    @Test fun fixStepsGoBackOneByOneAndSurviveRecreation() {
        show()
        scanned(AccessPoint("Home", Protocol.WPA2, 2412, -48, legacy = setOf(LegacyOption.TKIP), wps = true))
        click("Evet")
        click("Düzeltmeye başla")
        checkText("Adım 1 / 5")
        click("Vestel EGW9350")
        next()
        checkText("Adım 3 / 5")
        ui.onNodeWithTag("menu-path").performScrollTo()
            .assertContentDescriptionEquals("Kablosuz, ağın, SSID, Güvenlik")
        next()
        ui.onNodeWithTag("menu-path").assertDoesNotExist()
        checkText("Modem menüsünde WPS’i ara.")
        click("Bulamadım")
        checkText("İnternet sağlayıcını ara", substring = true)
        ui.onNodeWithTag("back").performClick()
        checkText("Adım 3 / 5")
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        checkText("Adım 2 / 5")
        ui.onNodeWithTag("back").performClick()
        click("Telefon erişim noktası")
        checkText("Adım 2 / 3")
        ui.onNodeWithText("192.168.1.1").assertDoesNotExist()
    }

    @Test fun guestGetsProtectionAdviceInsteadOfRouterSteps() {
        show()
        scanned(AccessPoint("Dorm", Protocol.OPEN, 2412, -48))
        click("Hayır")
        ui.onNodeWithTag("guest-guide").performScrollTo().assertIsDisplayed()
        checkText("Dikkatli kullan")
        checkText("Banka için mobil veri aç")
        checkText("Ağın adını görevliye sor")
        ui.onNodeWithText("Adreste https ara").assertDoesNotExist()
        click("Daha fazla")
        checkText("Adreste https ara")
        ui.onNodeWithText("Düzeltmeye başla").assertDoesNotExist()
        ui.onNodeWithTag("owner-checklist").assertDoesNotExist()
        click("Değiştir")
        ui.runOnIdle { assertTrue(session.owned == null) }
        checkText("Bu ağ senin mi?")
    }

    @Test fun safeGuestNetworkHasNoAlarmingAdvice() {
        show()
        scanned(AccessPoint("Cafe", Protocol.MIXED, 5180, -48))
        click("Hayır")
        checkText("Sorun görünmüyor")
        ui.onNodeWithText("Banka için mobil veri aç").assertDoesNotExist()
        ui.onNodeWithText("Ağın adını görevliye sor").assertDoesNotExist()
        checkText("Çıkınca ağı unut")
    }
}
