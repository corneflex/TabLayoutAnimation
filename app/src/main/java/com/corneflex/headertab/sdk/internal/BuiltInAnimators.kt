package com.corneflex.headertab.sdk.internal

import com.corneflex.headertab.sdk.AnimationParams
import kotlin.math.sin

/**
 * Pure-function animation implementations for every built-in [TabAnimationStyle].
 *
 * Each function mutates **only** [AnimationParams.circle] view properties — no
 * allocations, no side-effects, safe to call at 120 fps.
 *
 * Note: [Elastic][TabAnimationStyle.Elastic] and [Jelly][TabAnimationStyle.Jelly]
 * post-settle spring animations are driven by [AnimatedTabController] via
 * [android.view.ViewPropertyAnimator] and are **not** implemented here.
 */
internal object BuiltInAnimators {

    // ─────────────────────────────────────────────────────────────────────────
    // Original 5
    // ─────────────────────────────────────────────────────────────────────────

    /** 1:1 linear translation, no scale or alpha changes. */
    fun linear(params: AnimationParams) {
        params.circle.apply {
            translationX = params.linearX
            translationY = 0f; scaleX = 1f; scaleY = 1f
            alpha = 1f; rotation = 0f
        }
    }

    /**
     * Horizontal worm-stretch: `scaleX = 1 + 0.75·sin(π·offset)` peaks at 1.75× at midpoint.
     * scaleY squishes slightly to conserve visual mass.
     */
    fun worm(params: AnimationParams) {
        val sf = sin(Math.PI * params.offset.toDouble()).toFloat()
        params.circle.apply {
            scaleX       = 1f + 0.75f * sf
            scaleY       = (1f - 0.2f * sf).coerceAtLeast(0.65f)
            translationX = params.linearX
            translationY = 0f; alpha = 1f; rotation = 0f
        }
    }

    /**
     * Vertical arc: `translationY = −arcH · sin(π · offset)`.
     * @param arcHeightPx Maximum upward displacement in pixels.
     */
    fun bounce(params: AnimationParams, arcHeightPx: Float) {
        params.circle.apply {
            translationX = params.linearX
            translationY = -arcHeightPx * sin(Math.PI * params.offset.toDouble()).toFloat()
            scaleX = 1f; scaleY = 1f; alpha = 1f; rotation = 0f
        }
    }

    /**
     * Three-phase cross-fade:
     * - 0–0.38 → fade out + shrink at source
     * - 0.38–0.62 → invisible (alpha = 0), position already at destination
     * - 0.62–1 → fade in + grow at destination
     */
    fun fade(params: AnimationParams) {
        params.circle.translationY = 0f; params.circle.rotation = 0f
        when {
            params.offset < 0.38f -> {
                val p = params.offset / 0.38f
                params.circle.translationX = params.fromX
                params.circle.alpha  = 1f - p
                params.circle.scaleX = 1f - 0.3f * p; params.circle.scaleY = params.circle.scaleX
            }
            params.offset > 0.62f -> {
                val p = (params.offset - 0.62f) / 0.38f
                params.circle.translationX = params.toX
                params.circle.alpha  = p
                params.circle.scaleX = 0.7f + 0.3f * p; params.circle.scaleY = params.circle.scaleX
            }
            else -> {
                params.circle.translationX = params.toX
                params.circle.alpha = 0f
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // New 5
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Coin-flip: scaleX collapses 1→0 over the first half, then expands 0→1 over the second.
     * TranslationX stays at [AnimationParams.fromX] in the first half,
     * then jumps to [AnimationParams.toX] at midpoint.
     */
    fun flip(params: AnimationParams) {
        params.circle.translationY = 0f; params.circle.alpha = 1f; params.circle.rotation = 0f
        if (params.offset < 0.5f) {
            params.circle.translationX = params.fromX
            params.circle.scaleX       = 1f - params.offset / 0.5f
            params.circle.scaleY       = 1f
        } else {
            params.circle.translationX = params.toX
            params.circle.scaleX       = (params.offset - 0.5f) / 0.5f
            params.circle.scaleY       = 1f
        }
    }

    /**
     * Scale zoom: circle shrinks and fades out at source (first half),
     * then grows and fades in at destination (second half).
     */
    fun zoom(params: AnimationParams) {
        params.circle.translationY = 0f; params.circle.rotation = 0f
        if (params.offset < 0.5f) {
            val p = params.offset / 0.5f
            params.circle.translationX = params.fromX
            params.circle.scaleX       = 1f - 0.6f * p; params.circle.scaleY = params.circle.scaleX
            params.circle.alpha        = 1f - 0.6f * p
        } else {
            val p = (params.offset - 0.5f) / 0.5f
            params.circle.translationX = params.toX
            params.circle.scaleX       = 0.4f + 0.6f * p; params.circle.scaleY = params.circle.scaleX
            params.circle.alpha        = 0.4f + 0.6f * p
        }
    }

    /**
     * Pendulum swing: linear translationX + sinusoidal rotation ±20°.
     * Two full ±swings occur during a single tab-to-tab travel.
     */
    fun swing(params: AnimationParams) {
        params.circle.translationX = params.linearX
        params.circle.translationY = 0f; params.circle.scaleX = 1f; params.circle.scaleY = 1f
        params.circle.alpha        = 1f
        params.circle.rotation     = 20f * sin(2.0 * Math.PI * params.offset.toDouble()).toFloat()
    }

    /**
     * Shape morph: the circle's corner radius interpolates from fully circular
     * (= `width/2`) down to near-square (`4dp`) and back over the course of
     * the scroll, peaking at `offset = 0.5`.
     *
     * Only applies when the circle's background is a [android.graphics.drawable.GradientDrawable];
     * otherwise falls back silently to a linear translation.
     *
     * @param density Screen density in px/dp (used to compute the minimum corner radius).
     */
    fun morph(params: AnimationParams, density: Float) {
        params.circle.translationX = params.linearX
        params.circle.translationY = 0f; params.circle.alpha = 1f
        params.circle.scaleX = 1f; params.circle.scaleY = 1f; params.circle.rotation = 0f

        val morphFactor = sin(Math.PI * params.offset.toDouble()).toFloat()
        val drawable = params.circle.background as? android.graphics.drawable.GradientDrawable
            ?: return
        val maxCorner = params.circle.width / 2f
        val minCorner = 4f * density
        drawable.cornerRadius = maxCorner - (maxCorner - minCorner) * morphFactor
    }
}
