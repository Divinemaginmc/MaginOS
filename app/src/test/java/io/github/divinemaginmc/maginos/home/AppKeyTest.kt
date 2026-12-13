package io.github.divinemaginmc.maginos.home

import io.github.divinemaginmc.maginos.data.model.AppKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * AppKey is the persistence primitive for dock, favorites and ecosystem links.
 * A bug here silently loses the user's layout, so it is tested exhaustively.
 */
class AppKeyTest {

    @Test
    fun roundTripPrimaryProfile() {
        val key = AppKey("com.example.app", "com.example.app.MainActivity", -1)
        assertEquals(key, AppKey.parse(key.serialized))
    }

    @Test
    fun roundTripWorkProfile() {
        val key = AppKey("com.example.app", "com.example.app.Main", 10)
        assertEquals(10L, AppKey.parse(key.serialized)?.userSerial)
    }

    @Test
    fun activityWithSeparatorStillSurvives() {
        // Pathological but legal class name: parsing must not corrupt the key.
        val key = AppKey("com.example.app", "com.example.app.Weird|Inner", 3)
        assertEquals(key, AppKey.parse(key.serialized))
    }

    @Test
    fun malformedValuesReturnNullInsteadOfThrowing() {
        assertNull(AppKey.parse(null))
        assertNull(AppKey.parse(""))
        assertNull(AppKey.parse("   "))
        assertNull(AppKey.parse("packageonly"))
        assertNull(AppKey.parse("pkg|activity"))
        assertNull(AppKey.parse("pkg|activity|notalong"))
        assertNull(AppKey.parse("|activity|-1"))
        assertNull(AppKey.parse("pkg||-1"))
    }

    @Test
    fun stableSerializationForSorting() {
        val a = AppKey("a.app", "a.app.Main", -1)
        val b = AppKey("b.app", "b.app.Main", -1)
        assertEquals(listOf(a, b), listOf(b, a).sortedBy { it.serialized })
    }
}
