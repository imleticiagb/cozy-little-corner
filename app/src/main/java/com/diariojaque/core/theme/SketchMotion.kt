package com.diariojaque.core.theme

import android.os.Build
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Durações e curvas do Sistema de Design (Movimento). Com redução de movimento, todas
 * viram [snap] e não há deslocamento, desfoque nem loop.
 */
@Immutable
class SketchMotion(val reduced: Boolean) {

    fun <T> screenEnter(): FiniteAnimationSpec<T> = if (reduced) snap() else tween(SCREEN_ENTER_MS, easing = EaseOut)

    fun <T> press(): FiniteAnimationSpec<T> = if (reduced) snap() else tween(PRESS_MS, easing = EaseInOut)

    fun <T> reveal(): FiniteAnimationSpec<T> = if (reduced) snap() else tween(REVEAL_MS, easing = EaseInOut)

    fun <T> tabCrossfade(): FiniteAnimationSpec<T> = if (reduced) snap() else tween(TAB_CROSSFADE_MS, easing = EaseInOut)

    /** Ciclo de carregamento (1,6 s); `null` com redução de movimento (sem loop). */
    fun <T> loadingCycle(): InfiniteRepeatableSpec<T>? =
        if (reduced) null else infiniteRepeatable(tween(LOADING_CYCLE_MS, easing = LinearEasing), RepeatMode.Reverse)

    /** Desfoque de entrada só onde o sistema oferece (API 31+) e sem redução de movimento. */
    val useEnterBlur: Boolean get() = !reduced && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Deslocamento de subida na entrada (8 dp) só sem redução de movimento. */
    val useEnterRise: Boolean get() = !reduced

    companion object {
        const val SCREEN_ENTER_MS = 450
        const val PRESS_MS = 250
        const val REVEAL_MS = 600
        const val LOADING_CYCLE_MS = 1600
        const val TAB_CROSSFADE_MS = 300

        val EaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
        val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    }
}

val LocalSketchMotion = staticCompositionLocalOf { SketchMotion(reduced = false) }
