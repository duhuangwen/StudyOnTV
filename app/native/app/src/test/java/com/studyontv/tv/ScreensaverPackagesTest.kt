package com.studyontv.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreensaverPackagesTest {

    @Test
    fun parsesTclArtScreensaverComponent() {
        val parsed = ScreensaverPackages.parse(
            "com.tcl.appreciate.art/.service.screensaver.ScreenSaverBootService"
        )
        assertEquals(setOf("com.tcl.appreciate.art"), parsed)
        assertTrue("com.tcl.appreciate.art" in parsed)
        assertFalse("com.tcl.cyberui" in parsed)
    }

    @Test
    fun parsesMultipleComponentsAndTrimsWhitespace() {
        val parsed = ScreensaverPackages.parse(
            "com.android.dreams.basic/com.android.dreams.basic.PhotoDream, com.tcl.appreciate.art/.service.screensaver.ScreenSaverBootService"
        )
        assertEquals(setOf("com.android.dreams.basic", "com.tcl.appreciate.art"), parsed)
    }

    @Test
    fun ignoresEmptyAndNullSettingValues() {
        assertTrue(ScreensaverPackages.parse(null).isEmpty())
        assertTrue(ScreensaverPackages.parse("").isEmpty())
        assertTrue(ScreensaverPackages.parse("null").isEmpty())
        assertTrue(ScreensaverPackages.parse(" , ").isEmpty())
    }
}
