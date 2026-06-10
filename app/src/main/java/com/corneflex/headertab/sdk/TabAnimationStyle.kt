package com.corneflex.headertab.sdk

/**
 * Defines how the circular indicator **moves** between tabs.
 *
 * ## Built-in styles (10 total)
 *
 * ### Translation-based
 * | Style      | Behaviour |
 * |------------|-----------|
 * | [Linear]   | 1:1 linear interpolation with the scroll offset |
 * | [Worm]     | Horizontal stretch at mid-travel; squish returns to 1:1 |
 * | [Bounce]   | Vertical sinusoidal arc while translating |
 * | [Elastic]  | Linear during drag; spring overshoot fires on page settle |
 * | [Fade]     | Fade out + teleport + fade in at midpoint |
 *
 * ### New
 * | Style      | Behaviour |
 * |------------|-----------|
 * | [Jelly]    | Linear during drag; multi-stage squish animation fires on settle |
 * | [Flip]     | scaleX collapses to 0 at midpoint; translationX jumps to destination |
 * | [Zoom]     | Scale shrinks 1→0.4 at source, grows 0.4→1 at destination |
 * | [Swing]    | Linear translationX + sinusoidal rotation (pendulum swing) |
 * | [Morph]    | Linear translation; corner radius morphs circle ↔ squircle mid-travel |
 *
 * ## Custom animation
 * ```kotlin
 * TabAnimationStyle.Custom { params ->
 *     params.circle.translationX = params.linearX
 *     params.circle.scaleX       = 1f + 0.5f * sin(PI * params.offset)
 * }
 * ```
 */
sealed class TabAnimationStyle {

    // ── Original 5 ────────────────────────────────────────────────────────────

    /** 1:1 linear interpolation — circle follows the finger precisely. */
    object Linear  : TabAnimationStyle()

    /** Horizontal worm stretch peaks at `offset = 0.5`. */
    object Worm    : TabAnimationStyle()

    /** Circle arcs vertically (sinusoidal translationY) while translating. */
    object Bounce  : TabAnimationStyle()

    /** Linear during drag/fling; spring overshoot fires on [ViewPager2] settle. */
    object Elastic : TabAnimationStyle()

    /**
     * Three-phase cross-fade:
     * 0–0.38 fade out, 0.38–0.62 invisible, 0.62–1 fade in.
     */
    object Fade    : TabAnimationStyle()

    // ── New 5 ─────────────────────────────────────────────────────────────────

    /**
     * Linear during scroll; a multi-stage jelly squish plays on page settle
     * (scaleX → 1.4, scaleY → 0.65, then rebounds).
     */
    object Jelly   : TabAnimationStyle()

    /**
     * Coin-flip: scaleX collapses from 1→0 at the source tab, then expands
     * 0→1 at the destination tab. TranslationX jumps at midpoint.
     */
    object Flip    : TabAnimationStyle()

    /**
     * Scale zoom: circle shrinks + fades while leaving the source tab,
     * then grows + fades in at the destination tab.
     */
    object Zoom    : TabAnimationStyle()

    /**
     * Pendulum swing: linear translationX combined with a sinusoidal
     * `rotation` (±20°), giving a swinging pendulum feel.
     */
    object Swing   : TabAnimationStyle()

    /**
     * Shape morph: the circle's corner radius smoothly transitions from
     * fully circular to near-rectangular and back as it crosses between tabs.
     * Requires a [android.graphics.drawable.GradientDrawable] background
     * (automatically provided by [com.corneflex.headertab.sdk.CircleStyle.Filled],
     * [CircleStyle.Outline], [CircleStyle.Solid], and [CircleStyle.Pill]).
     */
    object Morph   : TabAnimationStyle()

    // ── Custom ────────────────────────────────────────────────────────────────

    /**
     * Fully custom per-frame animation.
     * @param animator Called every scroll frame. Mutate [AnimationParams.circle] properties here.
     */
    class Custom(val animator: CircleAnimator) : TabAnimationStyle()
}

/**
 * Functional interface for implementing a fully custom circle animation.
 *
 * **Thread:** always called on the main thread.
 * **Performance:** avoid heap allocations — this runs at 60–120 fps.
 */
fun interface CircleAnimator {
    fun onAnimate(params: AnimationParams)
}
