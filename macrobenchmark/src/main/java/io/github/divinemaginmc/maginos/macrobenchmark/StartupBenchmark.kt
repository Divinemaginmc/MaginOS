package io.github.divinemaginmc.maginos.macrobenchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold and warm startup of the launcher, on the optimized build.
 *
 * A launcher is started constantly — by the user, by the system, after every
 * back gesture — so this is the number that matters most.
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun coldStartup() = measure(StartupMode.COLD)

    @Test
    fun warmStartup() = measure(StartupMode.WARM)

    private fun measure(mode: StartupMode) = rule.measureRepeated(
        packageName = "io.github.divinemaginmc.maginos",
        metrics = listOf(StartupTimingMetric()),
        iterations = 10,
        startupMode = mode,
        // Use whatever profile ships in the APK; do not fail the run when a
        // project has not regenerated one yet.
        compilationMode = CompilationMode.Partial(
            baselineProfileMode = BaselineProfileMode.UseIfAvailable,
        ),
    ) {
        pressHome()
        startActivityAndWait()
    }
}
