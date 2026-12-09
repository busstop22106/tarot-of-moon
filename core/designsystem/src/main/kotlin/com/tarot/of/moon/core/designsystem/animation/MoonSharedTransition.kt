package com.tarot.of.moon.core.designsystem.animation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.compositionLocalOf

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalMoonSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalMoonAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
