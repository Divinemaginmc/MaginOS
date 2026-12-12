package io.github.divinemaginmc.maginos.home

import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import io.github.divinemaginmc.maginos.data.model.LauncherPrefs
import io.github.divinemaginmc.maginos.data.repo.LauncherState
import io.github.divinemaginmc.maginos.data.repo.LayoutSeeder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherStateTest {

    private fun app(label: String, pkg: String, serial: Long = AppInfo.NO_USER) = AppInfo(
        packageName = pkg,
        activityName = "$pkg.Main",
        label = label,
        userSerial = serial,
        key = AppKey(pkg, "$pkg.Main", serial),
    )

    private val camera = app("Camera", "camera.app")
    private val notes = app("Notes", "notes.app")
    private val maginX = app("Magin X", "io.github.divinemaginmc.maginx")

    @Test
    fun `dock preserves user order and drops missing apps`() {
        val state = LauncherState(
            prefs = LauncherPrefs(
                dock = listOf(notes.key.serialized, "gone.app|gone.app.Main|-1", camera.key.serialized),
            ),
            apps = listOf(camera, notes),
            syncing = false,
        )
        assertEquals(listOf("Notes", "Camera"), state.dockApps.map { it.label })
        assertEquals(1, state.missingDockKeys.size)
    }

    @Test
    fun `favorites resolve independently from dock`() {
        val state = LauncherState(
            prefs = LauncherPrefs(dock = listOf(camera.key.serialized), favorites = listOf(notes.key.serialized)),
            apps = listOf(camera, notes),
            syncing = false,
        )
        assertEquals(listOf("Camera"), state.dockApps.map { it.label })
        assertEquals(listOf("Notes"), state.favoriteApps.map { it.label })
    }

    @Test
    fun `duplicate dock keys are collapsed and order preserved`() {
        val state = LauncherState(
            prefs = LauncherPrefs(dock = listOf(camera.key.serialized, camera.key.serialized, notes.key.serialized)),
            apps = listOf(camera, notes),
            syncing = false,
        )
        // Preferences collapse duplicates on write; the read path must still be idempotent.
        assertEquals(listOf("Camera", "Notes"), state.dockApps.map { it.label })
    }

    @Test
    fun `ecosystem marks installed and missing honestly`() {
        val state = LauncherState(
            prefs = LauncherPrefs(),
            apps = listOf(camera, maginX),
            syncing = false,
        )
        val slot = state.ecosystem.first { it.entry.id == "magin_x" }
        assertTrue(slot.installed)
        assertEquals("Magin X", slot.app?.label)
        val cut = state.ecosystem.first { it.entry.id == "magincut" }
        assertTrue(!cut.installed)
        assertEquals(null, cut.app)
    }

    @Test
    fun `manual assignment wins over package match`() {
        // Same package, two apps would both match the registry; manual assignment to Camera
        // must win for ambiguous identifiers when the registry id is unclaimed.
        val state = LauncherState(
            prefs = LauncherPrefs(
                ecosystemAssignments = mapOf("magincut" to camera.key.serialized),
            ),
            apps = listOf(camera),
            syncing = false,
        )
        val cut = state.ecosystem.first { it.entry.id == "magincut" }
        assertTrue(cut.installed)
        assertTrue(cut.manuallyAssigned)
        assertEquals("Camera", cut.app?.label)
    }

    @Test
    fun `work profile apps are flagged and sorted after primary`() {
        val work = AppInfo(
            packageName = "work.mail",
            activityName = "work.mail.Main",
            label = "Work Mail",
            userSerial = 10,
            isWorkProfile = true,
            key = AppKey("work.mail", "work.mail.Main", 10),
        )
        val state = LauncherState(LauncherPrefs(), listOf(work, camera), false)
        assertEquals("Camera", state.alphabetical.first().label)
        assertTrue(state.alphabetical.last().isWorkProfile)
    }

    @Test
    fun `letter index is derived from real labels`() {
        val state = LauncherState(LauncherPrefs(), listOf(camera, notes, maginX), false)
        assertEquals(listOf('C', 'M', 'N'), state.letterIndex)
    }

    @Test
    fun `empty first run is only reported when not syncing`() {
        assertTrue(LauncherState(LauncherPrefs(), emptyList(), syncing = false).isEmptyFirstRun)
        assertTrue(!LauncherState(LauncherPrefs(), emptyList(), syncing = true).isEmptyFirstRun)
    }

    @Test
    fun `seeder pins self exactly once and never overwrites user dock`() {
        val self = app("Magin OS", "io.github.divinemaginmc.maginos")
        val prefs = LauncherPrefs(seededLayout = false)
        val seeded = LayoutSeeder.seed(prefs, listOf(self), "io.github.divinemaginmc.maginos")
        assertNotNull(seeded)
        assertEquals(listOf(self.key.serialized), seeded!!.dock)
        assertTrue(seeded.seededLayout)

        // Already seeded → no-op
        assertNull(LayoutSeeder.seed(seeded, listOf(self), "io.github.divinemaginmc.maginos"))

        // User dock is preserved
        val custom = LauncherPrefs(dock = listOf(camera.key.serialized), seededLayout = false)
        val result = LayoutSeeder.seed(custom, listOf(self, camera), "io.github.divinemaginmc.maginos")
        assertEquals(listOf(camera.key.serialized), result!!.dock)
    }

    @Test
    fun `column invariant rejects values the UI cannot render`() {
        // The model enforces its own invariant so no code path (including a
        // restored backup or a stale DataStore value) can produce an invalid grid.
        var threw = false
        try {
            LauncherPrefs(columns = 99)
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue("expected IllegalArgumentException for columns=99", threw)
        assertEquals(4, LauncherPrefs().columns)
    }
}
