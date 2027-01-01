package dev.wifisecuritylab.app

import android.view.WindowManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PasswordLabTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun openLab() {
        ui.onNodeWithTag("nav-Tools").performClick()
        ui.onNodeWithTag("tool-Password").performClick()
        ui.onNodeWithTag("secret-input").performScrollTo().assertIsDisplayed()
        if (ui.activity.resources.configuration.screenWidthDp >= 840) {
            ui.onNodeWithTag("password-wide").assertIsDisplayed()
        }
    }

    private fun assertWindowSecure(expected: Boolean) {
        ui.runOnIdle {
            val flags = ui.activity.window.attributes.flags
            assertEquals(expected, flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        }
    }

    @Test fun syntheticInputIsClearedAndProtectionIsScoped() {
        openLab()
        assertWindowSecure(true)
        ui.onNodeWithTag("secret-input").performTextInput("Parola2025!")
        ui.onNodeWithText("Zayıf").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Yaygın bir parola", substring = true).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Göster").performScrollTo().performClick()
        ui.onNodeWithText("Gizle").assertIsDisplayed()
        ui.onNodeWithTag("nav-Home").performClick()
        ui.waitForIdle()
        assertWindowSecure(false)
        openLab()
        ui.onNodeWithText("Parola gir").assertIsDisplayed()
        ui.onNodeWithText("Göster").assertIsNotEnabled()
    }

    @Test fun generatorIsMaskedAndClearedWhenPaused() {
        openLab()
        ui.onNodeWithTag("generate").performScrollTo().performClick()
        ui.onNodeWithText("120 bit").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Göster").performScrollTo().assertIsDisplayed()
        ui.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        ui.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        ui.onNodeWithText("Parola gir").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("120 bit").assertDoesNotExist()
    }

    @Test fun clearAndRecreationDoNotRestoreText() {
        openLab()
        ui.onNodeWithTag("secret-input").performTextInput("LabSample")
        ui.onNodeWithText("Temizle").performScrollTo().performClick()
        ui.onNodeWithText("Parola gir").assertIsDisplayed()
        ui.onNodeWithTag("secret-input").performTextInput("LabSample")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("secret-input").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Göster").assertIsNotEnabled()
    }
}
