package uz.toshmatov.focus.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute

/**
 * One motion vocabulary for the whole NavHost, the same on Android and iOS (only the official NavHost
 * transition parameters are used):
 * - tab <-> tab: a short crossfade (tabs are siblings, nothing is pushed);
 * - push: the new page slides in from the right, the page below drifts a quarter width to the left;
 * - pop (back arrow, system Back, Android predictive back, iOS edge swipe): the exact reverse.
 *
 * The predictive variants equal the pop ones but run linearly, so a back swipe is simply the pop animation
 * following the finger 1:1 (a cancelled swipe plays it back). Before, taps crossfaded every screen while a back
 * gesture used Navigation's default scale-down card, so the same "Back" looked different each time.
 */
internal object NavTransitions {
    private const val SLIDE_MS = 380
    private const val FADE_MS = 180
    /** Soft decelerate, close to the iOS push curve, smooth over the whole duration. */
    private val SlideEasing = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1f)

    private fun <T> slide(linear: Boolean = false) = tween<T>(SLIDE_MS, easing = if (linear) LinearEasing else SlideEasing)

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
        NavigationItem.of(initialState.destination) != null && NavigationItem.of(targetState.destination) != null

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.fromWelcome() =
        initialState.destination.hasRoute<AppRoute.Welcome>()

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.plainFade() = isTabSwitch() || fromWelcome()

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (plainFade()) fadeIn(tween(FADE_MS))
        else slideIntoContainer(SlideDirection.Start, slide())
    }
    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (plainFade()) fadeOut(tween(FADE_MS))
        else slideOutOfContainer(SlideDirection.Start, slide(), targetOffset = { it / 4 })
    }
    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isTabSwitch()) fadeIn(tween(FADE_MS))
        else slideIntoContainer(SlideDirection.End, slide(), initialOffset = { it / 4 })
    }
    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isTabSwitch()) fadeOut(tween(FADE_MS))
        else slideOutOfContainer(SlideDirection.End, slide())
    }
    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        if (isTabSwitch()) fadeIn(tween(FADE_MS, easing = LinearEasing))
        else slideIntoContainer(SlideDirection.End, slide(linear = true), initialOffset = { it / 4 })
    }
    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        if (isTabSwitch()) fadeOut(tween(FADE_MS, easing = LinearEasing))
        else slideOutOfContainer(SlideDirection.End, slide(linear = true))
    }
}
