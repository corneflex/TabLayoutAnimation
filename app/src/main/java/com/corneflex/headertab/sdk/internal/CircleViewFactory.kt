package com.corneflex.headertab.sdk.internal

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.corneflex.headertab.sdk.CircleStyle
import com.google.android.material.tabs.TabLayout

/**
 * Creates and injects the traveling indicator [View] into the [TabLayout]'s
 * [FrameLayout] parent.
 *
 * ## Layout contract
 * The [TabLayout] must be a **direct child** of a [FrameLayout] with
 * `android:clipChildren="false"`. The circle view is added as a sibling
 * and driven via `translationX` by [AnimatedTabController].
 *
 * ## Style support
 * - **Filled**:    `GradientDrawable` oval — semi-transparent fill + thin stroke.
 * - **Outline**:   `GradientDrawable` oval — transparent fill + bold stroke.
 * - **Solid**:     `GradientDrawable` oval — opaque fill, no stroke.
 * - **Pill**:      `GradientDrawable` rectangle with full corner radius — width ×1.7.
 * - **Glow**:      [GlowCircleDrawable] — opaque fill + outer blur. Requires software layer.
 * - **DoubleRing**: [LayerDrawable] — two concentric `GradientDrawable` strokes.
 * - **Dashed**:    [DashedCircleDrawable] — dashed stroke via `DashPathEffect`.
 */
internal object CircleViewFactory {

    /**
     * Creates the circle view with the appropriate [CircleStyle], adds it to
     * [tabLayout]'s [FrameLayout] parent, and returns it.
     *
     * @param tabLayout        Target [TabLayout] — its parent must be a [FrameLayout].
     * @param circleStyle      Visual appearance of the indicator.
     * @param color            Base ARGB colour (alpha component usage is style-dependent).
     * @param sizeDp           Diameter of the circle in dp. The PILL style uses this as height.
     * @param strokeWidthDp    Stroke width in dp (used by FILLED, OUTLINE, DOUBLE_RING).
     */
    fun create(
        tabLayout: TabLayout,
        circleStyle: CircleStyle,
        @ColorInt color: Int,
        sizeDp: Float,
        strokeWidthDp: Float
    ): View {
        val context = tabLayout.context
        val density = context.resources.displayMetrics.density
        val sizePx  = (sizeDp * density).toInt()

        // Pill is wider than it is tall
        val widthPx = if (circleStyle is CircleStyle.Pill) {
            (sizeDp * 1.7f * density).toInt()
        } else {
            sizePx
        }

        val circleView = View(context).apply {
            layoutParams = FrameLayout.LayoutParams(widthPx, sizePx).apply {
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
            }
            visibility = View.INVISIBLE
        }

        applyStyle(circleView, circleStyle, color, sizePx, widthPx, strokeWidthDp, density)

        val parent = tabLayout.parent as FrameLayout
        parent.addView(circleView)

        return circleView
    }

    // ── Style application ──────────────────────────────────────────────────────

    private fun applyStyle(
        view: View,
        style: CircleStyle,
        @ColorInt color: Int,
        sizePx: Int,
        widthPx: Int,
        strokeWidthDp: Float,
        density: Float
    ) {
        val strokePx = (strokeWidthDp * density).toInt()
        when (style) {
            is CircleStyle.Filled -> {
                view.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(ColorUtils.setAlphaComponent(color, 56))
                    setStroke(strokePx, ColorUtils.setAlphaComponent(color, 160))
                }
            }

            is CircleStyle.Outline -> {
                view.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.TRANSPARENT)
                    setStroke((strokeWidthDp * 1.8f * density).toInt(), color)
                }
            }

            is CircleStyle.Solid -> {
                view.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(ColorUtils.setAlphaComponent(color, 210))
                }
            }

            is CircleStyle.Pill -> {
                view.background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = sizePx / 2f     // fully rounded short ends
                    setColor(ColorUtils.setAlphaComponent(color, 56))
                    setStroke(strokePx, ColorUtils.setAlphaComponent(color, 160))
                }
            }

            is CircleStyle.Glow -> {
                val solidColor = ColorUtils.setAlphaComponent(color, 210)
                view.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                view.background = GlowCircleDrawable(solidColor, color, density)
            }

            is CircleStyle.DoubleRing -> {
                val outerRing = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.TRANSPARENT)
                    setStroke((1.5f * density).toInt(), ColorUtils.setAlphaComponent(color, 100))
                }
                val inset = (7 * density).toInt()
                val innerRing = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.TRANSPARENT)
                    setStroke((2f * density).toInt(), ColorUtils.setAlphaComponent(color, 220))
                }
                view.background = LayerDrawable(
                    arrayOf(outerRing, android.graphics.drawable.InsetDrawable(innerRing, inset))
                )
            }

            is CircleStyle.Dashed -> {
                view.background = DashedCircleDrawable(color, density)
            }
        }
    }
}
