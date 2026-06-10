package com.corneflex.headertab.sdk.internal

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/**
 * A circular [Drawable] with a soft luminous outer glow.
 *
 * Internally uses [android.graphics.BlurMaskFilter], which requires the host
 * [android.view.View] to use a **software rendering layer**
 * (`View.setLayerType(LAYER_TYPE_SOFTWARE, null)`). [CircleViewFactory] sets
 * this automatically when creating a [com.corneflex.headertab.sdk.CircleStyle.Glow] view.
 *
 * @param fillColor  ARGB fill colour (should be at least partially opaque).
 * @param glowColor  ARGB colour of the outer glow ring (alpha is overridden internally).
 * @param density    Screen density in px/dp, used to scale the blur radius.
 */
internal class GlowCircleDrawable(
    @ColorInt private val fillColor: Int,
    @ColorInt private val glowColor: Int,
    private val density: Float
) : Drawable() {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ColorUtils.setAlphaComponent(glowColor, 140)
        style = Paint.Style.FILL
        maskFilter = android.graphics.BlurMaskFilter(
            14f * density,
            android.graphics.BlurMaskFilter.Blur.OUTER
        )
    }

    override fun draw(canvas: Canvas) {
        val cx = bounds.exactCenterX()
        val cy = bounds.exactCenterY()
        val r  = minOf(bounds.width(), bounds.height()) / 2f - 4f
        canvas.drawCircle(cx, cy, r, glowPaint)
        canvas.drawCircle(cx, cy, r, fillPaint)
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha; glowPaint.alpha = alpha; invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter; invalidateSelf()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
