package com.example.toko_kelontong.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry

private const val SLIDE_DURATION_MS = 300
private const val PARALLAX_DIVISOR = 4

private val SlideSpec = tween<IntOffset>(SLIDE_DURATION_MS, easing = FastOutSlowInEasing)

internal typealias NavTransitionScope = AnimatedContentTransitionScope<NavBackStackEntry>

internal fun NavTransitionScope.pushEnter() =
    slideIntoContainer(SlideDirection.Start, SlideSpec)

internal fun NavTransitionScope.pushExit() =
    slideOutOfContainer(SlideDirection.Start, SlideSpec) { it / PARALLAX_DIVISOR }

internal fun NavTransitionScope.popEnter() =
    slideIntoContainer(SlideDirection.End, SlideSpec) { it / PARALLAX_DIVISOR }

internal fun NavTransitionScope.popExit() =
    slideOutOfContainer(SlideDirection.End, SlideSpec)
