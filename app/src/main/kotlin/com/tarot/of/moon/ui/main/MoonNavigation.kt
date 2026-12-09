package com.tarot.of.moon.ui.main

import com.tarot.of.moon.core.designsystem.components.WorldPhase

enum class MoonRoute {
    SANCTUARY,
    DRAW,
    REVEAL,
    RESULT,
    ARCHIVE,
    COMPENDIUM,
    SETTINGS,
    THEMES,
    PRIVACY_POLICY,
}

internal fun MoonRoute.toWorldPhase(): WorldPhase = when (this) {
    MoonRoute.SANCTUARY -> WorldPhase.SANCTUARY
    MoonRoute.DRAW -> WorldPhase.SHUFFLE_DRAW
    MoonRoute.REVEAL -> WorldPhase.REVEAL
    MoonRoute.THEMES -> WorldPhase.REVEAL
    MoonRoute.RESULT -> WorldPhase.RESULT
    MoonRoute.ARCHIVE,
    MoonRoute.COMPENDIUM, -> WorldPhase.ARCHIVE
    MoonRoute.SETTINGS,
    MoonRoute.PRIVACY_POLICY, -> WorldPhase.SETTINGS
}
