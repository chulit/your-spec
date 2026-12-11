package dev.kholid.deviceinfo.ui.components

import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

object AppMotion {
    private val Decelerate = FastOutSlowInEasing

    fun topLevelEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) {
            fadeIn(tween(120))
        } else {
            fadeIn(tween(220, easing = Decelerate)) +
                scaleIn(initialScale = 0.97f, animationSpec = tween(220, easing = Decelerate))
        }

    fun topLevelExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) fadeOut(tween(90)) else fadeOut(tween(150, easing = Decelerate))

    fun detailEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) {
            fadeIn(tween(120))
        } else {
            slideInHorizontally(tween(260, easing = Decelerate)) { it / 6 } +
                fadeIn(tween(260, easing = Decelerate))
        }

    fun detailExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) {
            fadeOut(tween(90))
        } else {
            slideOutHorizontally(tween(200, easing = Decelerate)) { -it / 8 } +
                fadeOut(tween(180, easing = Decelerate))
        }

    fun detailPopEnter(reducedMotion: Boolean): EnterTransition =
        if (reducedMotion) {
            fadeIn(tween(120))
        } else {
            slideInHorizontally(tween(260, easing = Decelerate)) { -it / 8 } +
                fadeIn(tween(240, easing = Decelerate))
        }

    fun detailPopExit(reducedMotion: Boolean): ExitTransition =
        if (reducedMotion) {
            fadeOut(tween(90))
        } else {
            slideOutHorizontally(tween(220, easing = Decelerate)) { it / 6 } +
                fadeOut(tween(180, easing = Decelerate))
        }
}
