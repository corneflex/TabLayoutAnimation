package com.corneflex.headertab.sdk.internal

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.corneflex.headertab.R
import com.corneflex.headertab.sdk.TabConfig

/**
 * Creates and introspects the custom [View] used for each tab slot.
 *
 * ## Layout structure
 * Each tab view is a [FrameLayout] with two centred children:
 * - [ImageView] — the icon (retrieved via [getIcon])
 * - [TextView]  — the label (retrieved via [getLabel])
 *
 * References to both children are stored as View tags using the ID resources
 * declared in `sdk_ids.xml` ([R.id.sdk_tab_icon] / [R.id.sdk_tab_label]).
 * This avoids any dependency on layout XML and keeps the SDK self-contained.
 *
 * ## Initial state
 * Icons start at `alpha = 0`, `scaleX/Y = 0.4` (invisible).
 * Labels start at `alpha = 1` (visible).
 * [AnimatedTabController] drives transitions between these states via
 * [AnimatedTabController.updateTabProgress].
 */
internal object TabViewFactory {

    private val KEY_ICON  = R.id.sdk_tab_icon
    private val KEY_LABEL = R.id.sdk_tab_label

    /**
     * Inflates a tab view for [config] programmatically.
     *
     * @param context Application / activity context.
     * @param config  The [TabConfig] providing the icon drawable and label string.
     * @return A [FrameLayout] ready to be set as [com.google.android.material.tabs.TabLayout.Tab.customView].
     */
    fun create(context: Context, config: TabConfig): FrameLayout {
        val density    = context.resources.displayMetrics.density
        val iconSizePx = (24 * density).toInt()

        return FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)

            // Icon — hidden initially, revealed when tab is selected
            val icon = ImageView(context).apply {
                layoutParams = FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER)
                setImageResource(config.iconRes)
                setColorFilter(config.iconTintColor)
                alpha  = 0f
                scaleX = 0.4f
                scaleY = 0.4f
            }

            // Label — shown initially, hidden when tab is selected
            val label = TextView(context).apply {
                layoutParams = FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.CENTER)
                text     = config.label
                setTextColor(config.iconTintColor)
                textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }

            addView(icon)
            addView(label)

            // Store references as tags for fast retrieval in updateTabProgress
            setTag(KEY_ICON,  icon)
            setTag(KEY_LABEL, label)
        }
    }

    /** Returns the [ImageView] icon previously stored in [view] by [create], or null. */
    fun getIcon(view: View): ImageView? = view.getTag(KEY_ICON) as? ImageView

    /** Returns the [TextView] label previously stored in [view] by [create], or null. */
    fun getLabel(view: View): TextView? = view.getTag(KEY_LABEL) as? TextView
}
