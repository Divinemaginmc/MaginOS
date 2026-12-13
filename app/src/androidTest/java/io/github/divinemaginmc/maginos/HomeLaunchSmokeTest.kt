package io.github.divinemaginmc.maginos

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.divinemaginmc.maginos.launcher.MaginHomeActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The test this project was missing: actually start Home on a device.
 *
 * The unit tests and the APK contract check both passed while the launcher still
 * crashed on a real phone, because neither of them *ran* the app. This launches
 * the real activity, lets the first frame compose, and fails with the platform's
 * own exception if startup is broken.
 */
@RunWith(AndroidJUnit4::class)
class HomeLaunchSmokeTest {

    /** Cold start of the HOME activity must reach RESUMED — i.e. Home actually draws. */
    @Test
    fun homeActivityStartsAndReachesResumed() {
        ActivityScenario.launch(MaginHomeActivity::class.java).use { scenario ->
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
        }
    }

    /**
     * A launcher is stopped and restarted constantly; re-entering Home must work.
     */
    @Test
    fun homeActivitySurvivesStopAndRestart() {
        ActivityScenario.launch(MaginHomeActivity::class.java).use { scenario ->
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
        }
    }
}
