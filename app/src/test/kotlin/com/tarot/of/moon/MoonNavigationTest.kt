package com.tarot.of.moon

import com.tarot.of.moon.core.designsystem.components.WorldPhase
import com.tarot.of.moon.ui.main.MoonRoute
import com.tarot.of.moon.ui.main.toWorldPhase
import org.junit.Assert.assertEquals
import org.junit.Test

class MoonNavigationTest {

    @Test
    fun everyRouteMapsToExpectedWorldPhase() {
        assertEquals(WorldPhase.SANCTUARY, MoonRoute.SANCTUARY.toWorldPhase())
        assertEquals(WorldPhase.SHUFFLE_DRAW, MoonRoute.DRAW.toWorldPhase())
        assertEquals(WorldPhase.REVEAL, MoonRoute.REVEAL.toWorldPhase())
        assertEquals(WorldPhase.REVEAL, MoonRoute.THEMES.toWorldPhase())
        assertEquals(WorldPhase.RESULT, MoonRoute.RESULT.toWorldPhase())
        assertEquals(WorldPhase.ARCHIVE, MoonRoute.ARCHIVE.toWorldPhase())
        assertEquals(WorldPhase.ARCHIVE, MoonRoute.COMPENDIUM.toWorldPhase())
        assertEquals(WorldPhase.SETTINGS, MoonRoute.SETTINGS.toWorldPhase())
        assertEquals(WorldPhase.SETTINGS, MoonRoute.PRIVACY_POLICY.toWorldPhase())
    }
}
