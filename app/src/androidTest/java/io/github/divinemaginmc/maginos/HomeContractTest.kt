package io.github.divinemaginmc.maginos

import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device-level contract tests for the Home entry point.
 *
 * These run on a real device or emulator:
 *   ./gradlew :app:connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class HomeContractTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun homeActivityIsDeclaredWithHomeCategory() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val handlers = context.packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        assertTrue("Expected at least one HOME handler", handlers.isNotEmpty())
        assertTrue(
            "Magin OS must declare a HOME activity: ${handlers.map { it.activityInfo.name }}",
            handlers.any { it.activityInfo.packageName == context.packageName },
        )
    }

    @Test
    fun launcherEntryExistsForTrialUsage() {
        // The LAUNCHER filter must exist so users can open Magin OS like an app
        // without making it default Home.
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        intent.setPackage(context.packageName)
        val handlers = context.packageManager.queryIntentActivities(intent, 0)
        assertTrue("Magin OS needs a LAUNCHER entry for safe trial", handlers.isNotEmpty())
    }

    @Test
    fun launcherAppsReturnsAtLeastOneLaunchableApp() {
        val launcherApps = context.getSystemService(android.content.pm.LauncherApps::class.java)
        assertNotNull("LauncherApps must be available on API 26+", launcherApps)
        // A freshly booted emulator may have only a few system apps; require at least one.
        val apps = launcherApps!!.getActivityList(null, android.os.Process.myUserHandle())
        assertTrue("Expected launchable activities", apps.isNotEmpty())
    }

    @Test
    fun applicationIdIsAsDocumented() {
        assertEquals("io.github.divinemaginmc.maginos", context.packageName)
    }
}
