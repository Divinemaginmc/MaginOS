package io.github.divinemaginmc.maginos.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the Baseline Profile by exercising the paths a real launch takes:
 * cold start, first frame, the drawer, and search.
 *
 * Keep this list tight — the profile is compiled into the APK, so every extra
 * interaction costs application size and install time.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        rule.collect(
            packageName = "io.github.divinemaginmc.maginos",
            includeInStartupProfile = true,
        ) {
            pressHome()
            startActivityAndWait()

            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            device.wait(
                Until.hasObject(By.res("io.github.divinemaginmc.maginos", "home_root")),
                3_000,
            )

            // The swipe-up drawer and its list are the heaviest commonly used surface.
            device.swipe(
                device.displayWidth / 2,
                (device.displayHeight * 0.82f).toInt(),
                device.displayWidth / 2,
                (device.displayHeight * 0.18f).toInt(),
                12,
            )
            device.wait(
                Until.hasObject(By.res("io.github.divinemaginmc.maginos", "drawer_list")),
                3_000,
            )
            device.waitForIdle(1_000)
        }
    }
}
