package io.github.divinemaginmc.maginos.macrobenchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Frame timing for the worst realistic interaction: opening the drawer and
 * scrolling the full app list, where icon decoding and row composition compete.
 */
@RunWith(AndroidJUnit4::class)
class DrawerScrollBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun drawerScroll() = rule.measureRepeated(
        packageName = "io.github.divinemaginmc.maginos",
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        compilationMode = CompilationMode.Partial(),
    ) {
        pressHome()
        startActivityAndWait()

        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        // Swipe up to open the drawer, the same gesture a user makes.
        device.swipe(
            device.displayWidth / 2,
            (device.displayHeight * 0.85f).toInt(),
            device.displayWidth / 2,
            (device.displayHeight * 0.15f).toInt(),
            12,
        )
        val list = device.wait(
            Until.findObject(By.res("io.github.divinemaginmc.maginos", "drawer_list")),
            2_000,
        ) ?: return@measureRepeated

        repeat(8) { list.scroll(Direction.DOWN, 0.8f) }
        device.waitForIdle(1_500)
    }
}
