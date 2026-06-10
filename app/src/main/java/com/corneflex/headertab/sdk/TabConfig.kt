package com.corneflex.headertab.sdk

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes

/**
 * Configuration for a single tab entry.
 *
 * @param iconRes       Drawable resource displayed inside the circle when the tab is **selected**.
 * @param label         Text displayed below/instead-of the icon when the tab is **unselected**.
 * @param iconTintColor ARGB tint applied to the icon and label. Defaults to opaque white.
 */
data class TabConfig(
    @DrawableRes val iconRes: Int,
    val label: String,
    @ColorInt val iconTintColor: Int = Color.WHITE
) {
    companion object {
        /**
         * Convenience factory — creates a [TabConfig] with a white tint.
         *
         * ```kotlin
         * TabConfig.of(R.drawable.ic_home, "Home")
         * ```
         */
        fun of(@DrawableRes iconRes: Int, label: String) = TabConfig(iconRes, label)
    }
}
