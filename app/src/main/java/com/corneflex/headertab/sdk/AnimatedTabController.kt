package com.corneflex.headertab.sdk

import android.graphics.Color
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.viewpager2.widget.ViewPager2
import com.corneflex.headertab.sdk.internal.BuiltInAnimators
import com.corneflex.headertab.sdk.internal.CircleViewFactory
import com.corneflex.headertab.sdk.internal.TabViewFactory
import com.google.android.material.tabs.TabLayout
import kotlin.math.abs

/**
 * SDK entry point — attaches a circular traveling indicator to an existing
 * [TabLayout] + [ViewPager2] pair with a one-liner builder call.
 *
 * ---
 *
 * ## Layout prerequisite
 *
 * The [TabLayout] must be a **direct child** of a [FrameLayout] with
 * `android:clipChildren="false"`. The SDK injects the circle view as a sibling:
 *
 * ```xml
 * <FrameLayout
 *     android:layout_width="match_parent"
 *     android:layout_height="56dp"
 *     android:clipChildren="false">
 *
 *     <com.google.android.material.tabs.TabLayout
 *         android:id="@+id/tabLayout"
 *         android:layout_width="match_parent"
 *         android:layout_height="match_parent" />
 *
 * </FrameLayout>
 * ```
 *
 * ---
 *
 * ## Basic usage
 *
 * ```kotlin
 * // 1. Set adapter before building
 * binding.viewPager.adapter = MyPagerAdapter(this)
 *
 * // 2. Build
 * val ctrl = AnimatedTabController.Builder(binding.tabLayout, binding.viewPager)
 *     .tabs(
 *         TabConfig(R.drawable.ic_home,    "Home"),
 *         TabConfig(R.drawable.ic_search,  "Search"),
 *         TabConfig(R.drawable.ic_profile, "Profile")
 *     )
 *     .style(TabAnimationStyle.Worm)
 *     .circleStyle(CircleStyle.Glow)
 *     .build()
 *
 * // 3. Detach when done
 * override fun onDestroy() { super.onDestroy(); ctrl.detach() }
 * ```
 *
 * ---
 *
 * ## Builder options
 *
 * | Method                         | Default          |
 * |--------------------------------|------------------|
 * | `tabs(vararg TabConfig)`       | **required**     |
 * | `style(TabAnimationStyle)`     | `Linear`         |
 * | `circleStyle(CircleStyle)`     | `Filled`         |
 * | `circleColor(Int)`             | `WHITE`          |
 * | `circleSize(Float)`            | `48 dp`          |
 * | `circleStrokeWidth(Float)`     | `1.5 dp`         |
 */
class AnimatedTabController private constructor(
    private val tabLayout    : TabLayout,
    private val viewPager    : ViewPager2,
    private val tabs         : List<TabConfig>,
    private val style        : TabAnimationStyle,
    private val circleStyle  : CircleStyle,
    @ColorInt private val circleColor : Int,
    private val circleSizeDp : Float,
    private val circleStrokeWidthDp: Float,
) {

    // ── Public surface ────────────────────────────────────────────────────────

    /**
     * The traveling indicator [View] — available immediately after [Builder.build].
     * You may further customise its appearance after building.
     */
    lateinit var circleView: View
        private set

    /**
     * Removes [ViewPager2.OnPageChangeCallback] and [TabLayout.OnTabSelectedListener].
     * Call in `onDestroy` to prevent memory leaks.
     */
    fun detach() {
        viewPager.unregisterOnPageChangeCallback(pageCallback)
        tabLayout.removeOnTabSelectedListener(tabListener)
    }

    // ── Internal state ────────────────────────────────────────────────────────

    private var currentPage         = 0
    private var isElasticAnimating  = false
    private var isJellyAnimating    = false
    private var isViewPagerScrolling = false

    // ── Scroll callbacks ──────────────────────────────────────────────────────

    private val pageCallback = object : ViewPager2.OnPageChangeCallback() {

        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
            val blocking = isElasticAnimating || isJellyAnimating
            if (!blocking) animateCircle(position, positionOffset)
            updateTabProgress(position, 1f - positionOffset)
            if (position + 1 < tabs.size) updateTabProgress(position + 1, positionOffset)
        }

        override fun onPageSelected(position: Int) {
            currentPage = position
            resetCircleToDefault()
            tabs.indices.forEach { i ->
                updateTabProgress(i, if (i == position) 1f else 0f)
            }
            tabLayout.getTabAt(position)?.let {
                if (!it.isSelected) tabLayout.selectTab(it)
            }
        }

        override fun onPageScrollStateChanged(state: Int) {
            when (state) {
                ViewPager2.SCROLL_STATE_DRAGGING -> {
                    isViewPagerScrolling = true
                    isElasticAnimating   = false
                    isJellyAnimating     = false
                    circleView.animate().cancel()
                }
                ViewPager2.SCROLL_STATE_SETTLING -> {
                    isViewPagerScrolling = true
                }
                ViewPager2.SCROLL_STATE_IDLE -> {
                    isViewPagerScrolling = false
                    when (style) {
                        is TabAnimationStyle.Elastic -> triggerElasticSpring()
                        is TabAnimationStyle.Jelly   -> triggerJellySquish()
                        else -> Unit
                    }
                }
            }
        }
    }

    private val tabListener = object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab) {
            if (viewPager.currentItem != tab.position) viewPager.setCurrentItem(tab.position, true)
        }
        override fun onTabUnselected(tab: TabLayout.Tab) = Unit
        override fun onTabReselected(tab: TabLayout.Tab) = Unit
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    internal fun setup() {
        validateConfiguration()

        circleView = CircleViewFactory.create(
            tabLayout, circleStyle, circleColor, circleSizeDp, circleStrokeWidthDp
        )

        setupTabViews()

        viewPager.registerOnPageChangeCallback(pageCallback)
        tabLayout.addOnTabSelectedListener(tabListener)

        // Reposition after TabLayout's auto-scroll in scrollable mode
        tabLayout.setOnScrollChangeListener { _, _, _, _, _ ->
            if (!isViewPagerScrolling && !isElasticAnimating && !isJellyAnimating
                && circleView.width > 0
            ) {
                circleView.translationX = tabCenterX(currentPage) - circleView.width / 2f
            }
        }

        tabLayout.post { applyInitialState() }
    }

    private fun validateConfiguration() {
        require(tabs.isNotEmpty()) {
            "AnimatedTabController: tabs list must not be empty."
        }
        val adapter = viewPager.adapter
        requireNotNull(adapter) {
            "AnimatedTabController: call ViewPager2.setAdapter() before build()."
        }
        require(adapter.itemCount == tabs.size) {
            "AnimatedTabController: tabs count (${tabs.size}) must equal " +
            "adapter page count (${adapter.itemCount})."
        }
        require(tabLayout.parent is FrameLayout) {
            "AnimatedTabController: TabLayout must be a direct child of a FrameLayout " +
            "(android:clipChildren=\"false\"). " +
            "Actual parent: ${tabLayout.parent?.javaClass?.simpleName ?: "null"}."
        }
    }

    private fun setupTabViews() {
        tabLayout.removeAllTabs()
        tabs.forEach { config ->
            tabLayout.addTab(tabLayout.newTab().apply {
                customView = TabViewFactory.create(tabLayout.context, config)
            })
        }
    }

    private fun applyInitialState() {
        animateCircle(0, 0f)
        circleView.visibility = View.VISIBLE
        tabs.indices.forEach { i -> updateTabProgress(i, if (i == 0) 1f else 0f) }
    }

    // ── Circle animation dispatch ─────────────────────────────────────────────

    private fun animateCircle(position: Int, offset: Float) {
        val halfW = circleView.width / 2f
        val fromX = tabCenterX(position) - halfW
        val toX   = if (position + 1 < tabs.size) tabCenterX(position + 1) - halfW else fromX
        val p     = AnimationParams(circleView, fromX, toX, offset)
        val density = tabLayout.resources.displayMetrics.density

        when (style) {
            is TabAnimationStyle.Linear  -> BuiltInAnimators.linear(p)
            is TabAnimationStyle.Worm    -> BuiltInAnimators.worm(p)
            is TabAnimationStyle.Bounce  -> BuiltInAnimators.bounce(p, density * 22f)
            is TabAnimationStyle.Elastic -> BuiltInAnimators.linear(p)   // spring on IDLE
            is TabAnimationStyle.Fade    -> BuiltInAnimators.fade(p)
            is TabAnimationStyle.Jelly   -> BuiltInAnimators.linear(p)   // squish on IDLE
            is TabAnimationStyle.Flip    -> BuiltInAnimators.flip(p)
            is TabAnimationStyle.Zoom    -> BuiltInAnimators.zoom(p)
            is TabAnimationStyle.Swing   -> BuiltInAnimators.swing(p)
            is TabAnimationStyle.Morph   -> BuiltInAnimators.morph(p, density)
            is TabAnimationStyle.Custom  -> style.animator.onAnimate(p)
        }
    }

    private fun resetCircleToDefault() {
        circleView.apply {
            scaleX = 1f; scaleY = 1f; translationY = 0f
            alpha = 1f; rotation = 0f
        }
    }

    // ── Post-settle animations ────────────────────────────────────────────────

    /** ELASTIC — forward overshoot + snap-back spring on page settle. */
    private fun triggerElasticSpring() {
        val halfW    = circleView.width / 2f
        val settledX = tabCenterX(currentPage) - halfW
        if (abs(circleView.translationX - settledX) < dpToPx(2f)) return

        val dir = if (circleView.translationX < settledX) 1f else -1f
        isElasticAnimating = true
        circleView.animate().cancel()
        circleView.animate()
            .translationX(settledX + dpToPx(14f) * dir)
            .setDuration(170L).setInterpolator(OvershootInterpolator(1.8f))
            .withEndAction {
                circleView.animate()
                    .translationX(settledX)
                    .setDuration(130L).setInterpolator(DecelerateInterpolator())
                    .withEndAction { isElasticAnimating = false }
                    .start()
            }.start()
    }

    /** JELLY — multi-stage squish/stretch spring on page settle. */
    private fun triggerJellySquish() {
        isJellyAnimating = true
        val c = circleView
        c.animate().cancel()
        c.animate().scaleX(1.45f).scaleY(0.6f).setDuration(90L)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction {
                c.animate().scaleX(0.75f).scaleY(1.3f).setDuration(85L)
                    .withEndAction {
                        c.animate().scaleX(1.12f).scaleY(0.92f).setDuration(65L)
                            .withEndAction {
                                c.animate().scaleX(1f).scaleY(1f).setDuration(50L)
                                    .withEndAction { isJellyAnimating = false }
                                    .start()
                            }.start()
                    }.start()
            }.start()
    }

    // ── Tab progress ──────────────────────────────────────────────────────────

    private fun updateTabProgress(tabIndex: Int, progress: Float) {
        val cv    = tabLayout.getTabAt(tabIndex)?.customView ?: return
        val icon  = TabViewFactory.getIcon(cv)  ?: return
        val label = TabViewFactory.getLabel(cv) ?: return
        val scale = 0.4f + 0.6f * progress
        icon.alpha  = progress; icon.scaleX = scale; icon.scaleY = scale
        label.alpha = 1f - progress
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Centre X of tab [index] in the FrameLayout coordinate space.
     * Works for both **fixed** (`tabLayout.scrollX = 0`) and **scrollable** modes.
     */
    private fun tabCenterX(index: Int): Float {
        val tabStrip = tabLayout.getChildAt(0) as? android.view.ViewGroup
        val tabView  = tabStrip?.getChildAt(index)
        return if (tabView != null && tabView.width > 0) {
            tabView.left.toFloat() - tabLayout.scrollX + tabView.width / 2f
        } else {
            val tabWidth = tabLayout.width.toFloat() / tabs.size
            tabWidth * index + tabWidth / 2f
        }
    }

    private fun dpToPx(dp: Float) = dp * tabLayout.resources.displayMetrics.density

    // ── Builder ───────────────────────────────────────────────────────────────

    /**
     * Fluent builder for [AnimatedTabController].
     *
     * @param tabLayout The target [TabLayout]. Must be inside a [FrameLayout].
     * @param viewPager The [ViewPager2] to synchronise. Set its adapter first.
     */
    class Builder(
        private val tabLayout: TabLayout,
        private val viewPager: ViewPager2,
    ) {
        private var tabs               : List<TabConfig>      = emptyList()
        private var style              : TabAnimationStyle    = TabAnimationStyle.Linear
        private var circleStyle        : CircleStyle          = CircleStyle.Filled
        @ColorInt private var circleColor: Int               = Color.WHITE
        private var circleSizeDp       : Float               = 48f
        private var circleStrokeWidthDp: Float               = 1.5f

        /** **Required.** Tab configurations in display order. */
        fun tabs(vararg configs: TabConfig) = apply { tabs = configs.toList() }

        /** @see tabs */
        fun tabs(configs: List<TabConfig>) = apply { tabs = configs }

        /** Animation style for the traveling circle. Default: [TabAnimationStyle.Linear]. */
        fun style(style: TabAnimationStyle) = apply { this.style = style }

        /** Visual appearance of the circle. Default: [CircleStyle.Filled]. */
        fun circleStyle(style: CircleStyle) = apply { this.circleStyle = style }

        /** Base ARGB colour of the circle. Default: [Color.WHITE]. */
        fun circleColor(@ColorInt color: Int) = apply { circleColor = color }

        /** Circle diameter (or PILL height) in dp. Default: 48 dp. */
        fun circleSize(dp: Float) = apply { circleSizeDp = dp }

        /** Stroke width in dp — applies to [CircleStyle.Filled], [CircleStyle.Outline], [CircleStyle.DoubleRing]. */
        fun circleStrokeWidth(dp: Float) = apply { circleStrokeWidthDp = dp }

        /**
         * Validates, wires up all listeners, and returns the active [AnimatedTabController].
         *
         * @throws IllegalArgumentException if tabs are empty or count mismatches adapter.
         * @throws IllegalStateException    if TabLayout is not inside a FrameLayout.
         */
        fun build(): AnimatedTabController =
            AnimatedTabController(
                tabLayout, viewPager, tabs, style, circleStyle,
                circleColor, circleSizeDp, circleStrokeWidthDp,
            ).also { it.setup() }
    }
}
