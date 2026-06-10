package com.corneflex.headertab.sdk

import android.view.View

/**
 * Immutable snapshot of the current scroll state, delivered to [CircleAnimator.onAnimate]
 * on every frame while [androidx.viewpager2.widget.ViewPager2] is scrolling.
 *
 * @param circle  The traveling indicator [View]. Mutate its properties to drive the animation.
 * @param fromX   The `translationX` value that perfectly centres the circle over the **source** tab.
 * @param toX     The `translationX` value that perfectly centres the circle over the **destination** tab.
 * @param offset  Scroll progress from [ViewPager2.OnPageChangeCallback.onPageScrolled].
 *                - `0.0f` → circle is at the source tab
 *                - `1.0f` → circle is at the destination tab
 */
data class AnimationParams(
    val circle: View,
    val fromX: Float,
    val toX: Float,
    val offset: Float
) {
    /**
     * Pre-computed linear interpolation: `fromX + (toX - fromX) * offset`.
     *
     * Use this as the baseline [View.setTranslationX] value for most animations.
     */
    val linearX: Float get() = fromX + (toX - fromX) * offset
}
