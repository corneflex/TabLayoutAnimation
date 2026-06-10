package com.corneflex.headertab

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.corneflex.headertab.databinding.ActivityMainBinding
import com.corneflex.headertab.sdk.AnimatedTabController
import com.corneflex.headertab.sdk.CircleStyle
import com.corneflex.headertab.sdk.TabAnimationStyle
import com.corneflex.headertab.sdk.TabConfig

/**
 * Tab demo — completely delegates animation + circle styling to [AnimatedTabController].
 *
 * The three choices from [SelectionActivity] (animation, circle style, palette) are
 * received via Intent extras and applied here:
 * - [ThemePalette.primaryColorHex] → top bar + TabLayout background
 * - [ThemePalette.accentColorHex]  → circle indicator colour (SDK `circleColor`)
 * - [CircleStyleType]              → circle visual style (SDK `circleStyle`)
 * - [AnimationType]                → animation motion (SDK `style`)
 */
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ANIMATION_TYPE = "extra_animation_type"
        const val EXTRA_CIRCLE_STYLE   = "extra_circle_style"
        const val EXTRA_PALETTE        = "extra_palette"
    }

    private lateinit var binding       : ActivityMainBinding
    private lateinit var tabController : AnimatedTabController

    private val tabConfigs = listOf(
        TabConfig(R.drawable.ic_tab_home,          "Accueil"),
        TabConfig(R.drawable.ic_tab_search,        "Recherche"),
        TabConfig(R.drawable.ic_tab_favorites,     "Favoris"),
        TabConfig(R.drawable.ic_tab_notifications, "Alertes"),
        TabConfig(R.drawable.ic_tab_profile,       "Profil"),
        TabConfig(R.drawable.ic_tab_settings,      "Réglages"),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ── Resolve selections from Intent ────────────────────────────────────
        val animType = AnimationType.valueOf(
            intent.getStringExtra(EXTRA_ANIMATION_TYPE) ?: AnimationType.LINEAR.name
        )
        val styleType = CircleStyleType.valueOf(
            intent.getStringExtra(EXTRA_CIRCLE_STYLE) ?: CircleStyleType.FILLED.name
        )
        val palette = ThemePalette.valueOf(
            intent.getStringExtra(EXTRA_PALETTE) ?: ThemePalette.COSMIC_PURPLE.name
        )

        // ── Apply palette to the UI ────────────────────────────────────────────
        val primaryColor = Color.parseColor(palette.primaryColorHex)
        val accentColor  = Color.parseColor(palette.accentColorHex)

        binding.topBar.setBackgroundColor(primaryColor)
        binding.tabLayout.setBackgroundColor(primaryColor)
        window.statusBarColor = primaryColor

        // ── Top bar labels ────────────────────────────────────────────────────
        binding.tvModeName.text = "${animType.displayName}  ·  ${styleType.displayName}"
        binding.tvModeHint.setTextColor(
            android.graphics.Color.argb(180, 255, 255, 255)
        )
        binding.btnBack.setOnClickListener { finish() }

        // ── Pages ─────────────────────────────────────────────────────────────
        binding.viewPager.adapter = TabPagerAdapter(
            this,
            tabConfigs.map { it.label to TabPageFragment.newInstance(it.label) }
        )

        // ── SDK — all animation + circle styling handled here ─────────────────
        tabController = AnimatedTabController.Builder(binding.tabLayout, binding.viewPager)
            .tabs(tabConfigs)
            .style(animType.toTabStyle())
            .circleStyle(styleType.toSdkStyle())
            .circleColor(accentColor)           // 🎨 palette accent drives the circle
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        tabController.detach()
    }
}

// ── Mappers (app → SDK) ───────────────────────────────────────────────────────

fun AnimationType.toTabStyle(): TabAnimationStyle = when (this) {
    AnimationType.LINEAR  -> TabAnimationStyle.Linear
    AnimationType.WORM    -> TabAnimationStyle.Worm
    AnimationType.BOUNCE  -> TabAnimationStyle.Bounce
    AnimationType.ELASTIC -> TabAnimationStyle.Elastic
    AnimationType.FADE    -> TabAnimationStyle.Fade
    AnimationType.JELLY   -> TabAnimationStyle.Jelly
    AnimationType.FLIP    -> TabAnimationStyle.Flip
    AnimationType.ZOOM    -> TabAnimationStyle.Zoom
    AnimationType.SWING   -> TabAnimationStyle.Swing
    AnimationType.MORPH   -> TabAnimationStyle.Morph
}

fun CircleStyleType.toSdkStyle(): CircleStyle = when (this) {
    CircleStyleType.FILLED      -> CircleStyle.Filled
    CircleStyleType.OUTLINE     -> CircleStyle.Outline
    CircleStyleType.SOLID       -> CircleStyle.Solid
    CircleStyleType.PILL        -> CircleStyle.Pill
    CircleStyleType.GLOW        -> CircleStyle.Glow
    CircleStyleType.DOUBLE_RING -> CircleStyle.DoubleRing
    CircleStyleType.DASHED      -> CircleStyle.Dashed
}