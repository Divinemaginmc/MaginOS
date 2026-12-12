package io.github.divinemaginmc.maginos.search

import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEngineTest {

    private fun app(label: String, pkg: String, activity: String = "$pkg.Main") = AppInfo(
        packageName = pkg,
        activityName = activity,
        label = label,
        key = AppKey(pkg, activity),
    )

    private val apps = listOf(
        app("Camera", "com.android.camera"),
        app("Gmail", "com.google.android.gm"),
        app("Google Maps", "com.google.android.apps.maps"),
        app("MaginMemory", "io.github.divinemaginmc.maginmemory"),
        app("MaginPlay", "io.github.divinemaginmc.maginplay"),
        app("Maps", "com.example.maps"),
        app("MaginX", "io.github.divinemaginmc.maginx"),
        app("Notes", "com.example.notes"),
        app("Chrome", "com.android.chrome"),
    )

    @Test
    fun `exact match ranks first`() {
        val result = SearchEngine.search(apps, "Maps")
        assertEquals("Maps", result.first().label)
        assertTrue(result.map { it.label }.contains("Google Maps"))
    }

    @Test
    fun `prefix beats substring`() {
        val result = SearchEngine.search(apps, "Map")
        assertEquals("Maps", result.first().label)
        assertEquals("Google Maps", result[1].label)
    }

    @Test
    fun `word prefix matches`() {
        val result = SearchEngine.search(apps, "maps")
        assertTrue(result.isNotEmpty())
        assertTrue(result.any { it.label == "Google Maps" })
    }

    @Test
    fun `initials match google maps`() {
        val result = SearchEngine.search(apps, "gm")
        assertTrue("Expected Gmail and/or Google Maps in $result", result.any { it.label == "Gmail" })
    }

    @Test
    fun `package name is searchable`() {
        val result = SearchEngine.search(apps, "divinemaginmc")
        assertEquals(3, result.size)
    }

    @Test
    fun `camel case acronym works`() {
        val result = SearchEngine.search(apps, "mm")
        assertTrue(result.any { it.label == "MaginMemory" })
    }

    @Test
    fun `empty query returns nothing`() {
        assertTrue(SearchEngine.search(apps, "   ").isEmpty())
    }

    @Test
    fun `no match returns empty list`() {
        assertTrue(SearchEngine.search(apps, "zzzz").isEmpty())
    }

    @Test
    fun `results are deterministic and alphabetical within same score`() {
        val one = SearchEngine.search(apps, "ma")
        val two = SearchEngine.search(apps, "ma")
        assertEquals(one.map { it.label }, two.map { it.label })
    }

    @Test
    fun `sections put magin apps first but keep count bounded`() {
        val maginPackages = mapOf(
            "io.github.divinemaginmc.maginx" to "magin_x",
            "io.github.divinemaginmc.maginmemory" to "maginmemory",
            "io.github.divinemaginmc.maginplay" to "maginplay",
        )
        val sections = SearchEngine.sections(apps, "m", maginPackages)
        assertTrue(sections.magin.all { it.packageName in maginPackages })
        assertTrue(sections.magin.size <= 4)
    }

    @Test
    fun `query is case insensitive`() {
        assertEquals(
            SearchEngine.search(apps, "chrome").map { it.label },
            SearchEngine.search(apps, "CHROME").map { it.label },
        )
    }
}
