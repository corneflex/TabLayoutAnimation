package com.corneflex.headertab.sdk.internal

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt

/**
 * A circular [Drawable] drawn as a dashed stroke outline with a transparent fill.
 *
 * Uses [DashPathEffect] to render evenly spaced dashes around the circle perimeter.
 *
 * @param color   ARGB colour of the dashes.
 * @param density Screen density in px/dp, used to scale stroke width and dash gaps.
 */
internal class DashedCircleDrawable(
    @ColorInt private val color: Int,
    private val density: Float
) : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style  = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        pathEffect  = DashPathEffect(floatArrayOf(9f * density, 7f * density), 0f)
    }

    override fun draw(canvas: Canvas) {
        val cx = bounds.exactCenterX()
        val cy = bounds.exactCenterY()
        val r  = minOf(bounds.width(), bounds.height()) / 2f - paint.strokeWidth
        canvas.drawCircle(cx, cy, r, paint)
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter; invalidateSelf()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
