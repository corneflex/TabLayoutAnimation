package com.corneflex.headertab

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import com.corneflex.headertab.databinding.ActivitySelectionBinding
import com.corneflex.headertab.sdk.internal.DashedCircleDrawable
import com.corneflex.headertab.sdk.internal.GlowCircleDrawable
import com.google.android.material.card.MaterialCardView
import kotlin.math.sin

/**
 * Launcher activity — lets the user pick:
 *  1. An **animation style** (10 options, each with a live mini preview)
 *  2. A **circle visual style** (7 options, static preview)
 *  3. A **colour palette** (10 options, gradient swatch preview)
 *
 * All three selections are passed to [MainActivity] via Intent extras.
 */
class SelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectionBinding

    private var selectedAnimation : AnimationType?    = null
    private var selectedStyle     : CircleStyleType  = CircleStyleType.FILLED
    private var selectedPalette   : ThemePalette     = ThemePalette.COSMIC_PURPLE

    private val animCardMap   = mutableMapOf<AnimationType,   MaterialCardView>()
    private val styleChipMap  = mutableMapOf<CircleStyleType, MaterialCardView>()
    private val paletteChipMap= mutableMapOf<ThemePalette,   MaterialCardView>()
    private val previewAnimators = mutableListOf<ValueAnimator>()

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor     = Color.parseColor("#0C0A1E")
        window.navigationBarColor = Color.parseColor("#080613")

        buildAnimationSection()
        buildStyleSection()
        buildPaletteSection()

        // Pre-select defaults
        selectStyleChip(CircleStyleType.FILLED)
        selectPaletteChip(ThemePalette.COSMIC_PURPLE)

        binding.btnLaunch.setOnClickListener {
            selectedAnimation?.let { anim ->
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .putExtra(MainActivity.EXTRA_ANIMATION_TYPE, anim.name)
                        .putExtra(MainActivity.EXTRA_CIRCLE_STYLE,   selectedStyle.name)
                        .putExtra(MainActivity.EXTRA_PALETTE,         selectedPalette.name)
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        previewAnimators.forEach { anim ->
            when { anim.isPaused -> anim.resume(); !anim.isStarted -> anim.start() }
        }
    }

    override fun onStop() {
        super.onStop()
        previewAnimators.forEach { it.pause() }
    }

    // ── Section 1: Animation cards ────────────────────────────────────────────

    private fun buildAnimationSection() {
        binding.cardsContainer.addView(makeSectionLabel("Animation"))
        binding.cardsContainer.addView(makeSectionSub(
            "La façon dont le cercle voyage d'un onglet à l'autre."
        ))
        AnimationType.values().forEach { type ->
            val card = LayoutInflater.from(this)
                .inflate(R.layout.item_animation_card, binding.cardsContainer, false)
                as MaterialCardView
            configureAnimCard(card, type)
            card.setOnClickListener { onAnimCardTapped(type) }
            animCardMap[type] = card
            binding.cardsContainer.addView(card)
            buildMiniPreview(card, type)
        }
    }

    private fun configureAnimCard(card: MaterialCardView, type: AnimationType) {
        val accent = Color.parseColor(type.accentColorHex)
        card.findViewById<View>(R.id.emojiCircleBg).background =
            ovalDrawable(ColorUtils.setAlphaComponent(accent, 38))
        card.findViewById<TextView>(R.id.tvEmoji).text       = type.emoji
        card.findViewById<TextView>(R.id.tvName).text        = type.displayName
        card.findViewById<TextView>(R.id.tvDescription).text = type.description
        card.findViewById<ImageView>(R.id.ivCheck).visibility = View.INVISIBLE
    }

    private fun onAnimCardTapped(type: AnimationType) {
        val dp = resources.displayMetrics.density
        animCardMap.forEach { (_, c) ->
            c.strokeColor = 0x22FFFFFF; c.strokeWidth = dp.toInt()
            c.findViewById<ImageView>(R.id.ivCheck).visibility = View.INVISIBLE
        }
        val accent = Color.parseColor(type.accentColorHex)
        animCardMap[type]?.let { card ->
            card.strokeColor = accent; card.strokeWidth = (2f * dp).toInt()
            card.findViewById<ImageView>(R.id.ivCheck).apply {
                visibility = View.VISIBLE; setColorFilter(accent)
            }
        }
        selectedAnimation = type
        updateLaunchButton()
    }

    // ── Section 2: Circle style chips ────────────────────────────────────────

    private fun buildStyleSection() {
        binding.cardsContainer.addView(makeDivider())
        binding.cardsContainer.addView(makeSectionLabel("Style du cercle"))
        binding.cardsContainer.addView(makeSectionSub("L'apparence visuelle de l'indicateur."))
        binding.cardsContainer.addView(
            buildHorizontalScrollOf(CircleStyleType.values().map { buildStyleChip(it) })
        )
    }

    private fun buildStyleChip(type: CircleStyleType): View {
        val density = resources.displayMetrics.density
        val accent  = Color.parseColor(type.accentColorHex)

        val chip = makeChipCard((90 * density).toInt())

        val content = makeChipContent()
        val previewSize = (48 * density).toInt()
        val (previewW, previewH) = if (type == CircleStyleType.PILL)
            Pair((72 * density).toInt(), (36 * density).toInt())
        else Pair(previewSize, previewSize)

        val preview = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(previewW, previewH).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
            background = buildStylePreviewDrawable(type, accent, density)
            if (type == CircleStyleType.GLOW) setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        }
        content.addView(preview)
        content.addView(makeChipLabel(type.displayName))
        chip.addView(content)
        chip.setOnClickListener { selectStyleChip(type) }
        styleChipMap[type] = chip
        return chip
    }

    private fun buildStylePreviewDrawable(type: CircleStyleType, color: Int, density: Float) =
        when (type) {
            CircleStyleType.FILLED -> GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ColorUtils.setAlphaComponent(color, 56))
                setStroke((2 * density).toInt(), color)
            }
            CircleStyleType.OUTLINE -> GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke((3.5f * density).toInt(), color)
            }
            CircleStyleType.SOLID -> GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ColorUtils.setAlphaComponent(color, 210))
            }
            CircleStyleType.PILL -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 18 * density
                setColor(ColorUtils.setAlphaComponent(color, 56))
                setStroke((2 * density).toInt(), color)
            }
            CircleStyleType.GLOW -> GlowCircleDrawable(
                ColorUtils.setAlphaComponent(color, 210), color, density
            )
            CircleStyleType.DOUBLE_RING -> LayerDrawable(arrayOf(
                GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(Color.TRANSPARENT)
                    setStroke((1.5f * density).toInt(), ColorUtils.setAlphaComponent(color, 100))
                },
                android.graphics.drawable.InsetDrawable(
                    GradientDrawable().apply {
                        shape = GradientDrawable.OVAL; setColor(Color.TRANSPARENT)
                        setStroke((2f * density).toInt(), ColorUtils.setAlphaComponent(color, 220))
                    }, (8 * density).toInt()
                )
            ))
            CircleStyleType.DASHED -> DashedCircleDrawable(color, density)
        }

    private fun selectStyleChip(type: CircleStyleType) {
        val density = resources.displayMetrics.density
        styleChipMap.forEach { (_, c) ->
            c.strokeColor = 0x22FFFFFF; c.strokeWidth = density.toInt()
        }
        val accent = Color.parseColor(type.accentColorHex)
        styleChipMap[type]?.let {
            it.strokeColor = accent; it.strokeWidth = (2.5f * density).toInt()
        }
        selectedStyle = type
    }

    // ── Section 3: Palette chips ──────────────────────────────────────────────

    private fun buildPaletteSection() {
        binding.cardsContainer.addView(makeDivider())
        binding.cardsContainer.addView(makeSectionLabel("Palette de couleurs"))
        binding.cardsContainer.addView(makeSectionSub(
            "Couleur du fond (barre d'onglets) et de l'indicateur circulaire."
        ))
        binding.cardsContainer.addView(
            buildHorizontalScrollOf(ThemePalette.values().map { buildPaletteChip(it) })
        )
    }

    private fun buildPaletteChip(palette: ThemePalette): View {
        val density = resources.displayMetrics.density
        val primary = Color.parseColor(palette.primaryColorHex)
        val accent  = Color.parseColor(palette.accentColorHex)

        val chip = makeChipCard((104 * density).toInt())
        val content = makeChipContent()

        // Gradient swatch: bottom-left primary → top-right accent
        val swatchW = (80 * density).toInt()
        val swatchH = (44 * density).toInt()
        val swatch = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(swatchW, swatchH).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.BL_TR,
                intArrayOf(primary, accent)
            ).apply { cornerRadius = 10f * density }
        }

        // Two color dots below the swatch
        val dots = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = (6 * density).toInt()
            }
        }
        val dotSize = (10 * density).toInt()
        val dotMargin = (4 * density).toInt()

        dots.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dotSize, dotSize).apply { marginEnd = dotMargin }
            background = ovalDrawable(primary)
        })
        dots.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dotSize, dotSize)
            background = ovalDrawable(accent)
        })

        val label = makeChipLabel("${palette.emoji} ${palette.displayName}")

        content.addView(swatch)
        content.addView(dots)
        content.addView(label)
        chip.addView(content)
        chip.setOnClickListener { selectPaletteChip(palette) }
        paletteChipMap[palette] = chip
        return chip
    }

    private fun selectPaletteChip(palette: ThemePalette) {
        val density = resources.displayMetrics.density
        val accent  = Color.parseColor(palette.accentColorHex)
        paletteChipMap.forEach { (_, c) ->
            c.strokeColor = 0x22FFFFFF; c.strokeWidth = density.toInt()
        }
        paletteChipMap[palette]?.let {
            it.strokeColor = accent; it.strokeWidth = (2.5f * density).toInt()
        }
        selectedPalette = palette
        updateLaunchButton()
    }

    // ── Launch button ─────────────────────────────────────────────────────────

    private fun updateLaunchButton() {
        val anim    = selectedAnimation ?: return
        val primary = Color.parseColor(selectedPalette.primaryColorHex)
        val accent  = Color.parseColor(selectedPalette.accentColorHex)
        binding.btnLaunch.apply {
            isEnabled  = true
            text       = "${selectedPalette.emoji}  ${anim.displayName}  →"
            backgroundTintList = android.content.res.ColorStateList.valueOf(primary)
            setTextColor(accent)
        }
    }

    // ── Mini animated preview (animation cards) ───────────────────────────────

    private fun buildMiniPreview(card: MaterialCardView, type: AnimationType) {
        val accent  = Color.parseColor(type.accentColorHex)
        val frame   = card.findViewById<FrameLayout>(R.id.miniPreviewFrame)
        val circle  = card.findViewById<View>(R.id.previewCircle)
        val dotIds  = listOf(R.id.previewDot1, R.id.previewDot2, R.id.previewDot3)

        val circleDrawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(ColorUtils.setAlphaComponent(accent, 200))
            setStroke((1.5f * resources.displayMetrics.density).toInt(), accent)
        }
        circle.background = circleDrawable
        dotIds.forEach { id -> card.findViewById<View>(id).background = ovalDrawable(0x44FFFFFF) }

        var initialized = false
        val animator = ValueAnimator.ofFloat(0f, 2f).apply {
            duration     = 2200L
            repeatCount  = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                val W       = frame.width.toFloat()
                val circleW = circle.width.toFloat()
                if (W == 0f || circleW == 0f) return@addUpdateListener
                val minX = W / 6f - circleW / 2f
                val maxX = W * 5f / 6f - circleW / 2f
                if (!initialized) {
                    circle.translationX = minX; circle.visibility = View.VISIBLE
                    initialized = true
                }
                val raw = anim.animatedValue as Float
                val t   = if (raw <= 1f) raw else 2f - raw
                applyMiniAnimation(circle, circleDrawable, type, t, minX, maxX)
            }
        }
        previewAnimators.add(animator)
    }

    private fun applyMiniAnimation(
        circle: View,
        drawable: GradientDrawable,
        type: AnimationType,
        t: Float,
        minX: Float, maxX: Float
    ) {
        val range   = maxX - minX
        val density = resources.displayMetrics.density
        circle.translationY = 0f; circle.scaleX = 1f; circle.scaleY = 1f
        circle.alpha = 1f; circle.rotation = 0f
        drawable.cornerRadius = circle.width / 2f

        when (type) {
            AnimationType.LINEAR  -> circle.translationX = minX + range * t

            AnimationType.WORM -> {
                val sf = sin(Math.PI * t.toDouble()).toFloat()
                circle.scaleX = 1f + 0.75f * sf
                circle.scaleY = (1f - 0.2f * sf).coerceAtLeast(0.65f)
                circle.translationX = minX + range * t
            }

            AnimationType.BOUNCE -> {
                circle.translationX = minX + range * t
                circle.translationY = -14f * sin(Math.PI * t.toDouble()).toFloat()
            }

            AnimationType.ELASTIC -> {
                circle.translationX = minX + range * overshootEase(t)
            }

            AnimationType.FADE -> when {
                t < 0.38f -> {
                    val p = t / 0.38f; circle.translationX = minX; circle.alpha = 1f - p
                    circle.scaleX = 1f - 0.3f * p; circle.scaleY = circle.scaleX
                }
                t > 0.62f -> {
                    val p = (t - 0.62f) / 0.38f; circle.translationX = maxX; circle.alpha = p
                    circle.scaleX = 0.7f + 0.3f * p; circle.scaleY = circle.scaleX
                }
                else -> { circle.translationX = maxX; circle.alpha = 0f }
            }

            AnimationType.JELLY -> {
                circle.translationX = minX + range * t
                val pulse = 1f + 0.18f * sin(Math.PI * 3 * t.toDouble()).toFloat()
                circle.scaleX = pulse
                circle.scaleY = (2f - pulse).coerceIn(0.7f, 1.3f)
            }

            AnimationType.FLIP -> when {
                t < 0.5f -> { circle.translationX = minX; circle.scaleX = 1f - t / 0.5f }
                else     -> { circle.translationX = maxX; circle.scaleX = (t - 0.5f) / 0.5f }
            }

            AnimationType.ZOOM -> when {
                t < 0.5f -> {
                    val p = t / 0.5f; circle.translationX = minX
                    circle.scaleX = 1f - 0.6f * p; circle.scaleY = circle.scaleX
                    circle.alpha = 1f - 0.6f * p
                }
                else -> {
                    val p = (t - 0.5f) / 0.5f; circle.translationX = maxX
                    circle.scaleX = 0.4f + 0.6f * p; circle.scaleY = circle.scaleX
                    circle.alpha = 0.4f + 0.6f * p
                }
            }

            AnimationType.SWING -> {
                circle.translationX = minX + range * t
                circle.rotation = 20f * sin(2.0 * Math.PI * t.toDouble()).toFloat()
            }

            AnimationType.MORPH -> {
                circle.translationX = minX + range * t
                val morph = sin(Math.PI * t.toDouble()).toFloat()
                val maxR = circle.width / 2f
                drawable.cornerRadius = maxR - (maxR - 4f * density) * morph
            }
        }
    }

    // ── Shared UI helpers ─────────────────────────────────────────────────────

    private fun overshootEase(t: Float): Float {
        val c1 = 1.70158f; val c3 = c1 + 1f; val t1 = t - 1f
        return (1f + c3 * t1 * t1 * t1 + c1 * t1 * t1).coerceIn(-0.1f, 1.1f)
    }

    private fun ovalDrawable(color: Int) =
        GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }

    private fun makeChipCard(widthPx: Int): MaterialCardView =
        MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(widthPx, WRAP_CONTENT).apply {
                marginEnd = (10 * resources.displayMetrics.density).toInt()
            }
            radius        = 16 * resources.displayMetrics.density
            cardElevation = 0f
            strokeWidth   = resources.displayMetrics.density.toInt()
            strokeColor   = 0x22FFFFFF
            setCardBackgroundColor(Color.parseColor("#17152B"))
        }

    private fun makeChipContent(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity     = Gravity.CENTER
            val p = (10 * resources.displayMetrics.density).toInt()
            setPadding(p, (14 * resources.displayMetrics.density).toInt(), p,
                (12 * resources.displayMetrics.density).toInt())
        }

    private fun makeChipLabel(text: String): TextView =
        TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = (7 * resources.displayMetrics.density).toInt()
            }
            this.text = text; textSize = 10f; gravity = Gravity.CENTER
            setTextColor(0x80FFFFFF.toInt())
        }

    private fun buildHorizontalScrollOf(children: List<View>): android.widget.HorizontalScrollView {
        val density = resources.displayMetrics.density
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding((4 * density).toInt(), 0, (16 * density).toInt(), 0)
        }
        children.forEach { row.addView(it) }
        return android.widget.HorizontalScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = (8 * density).toInt(); bottomMargin = (16 * density).toInt()
            }
            overScrollMode = ScrollView.OVER_SCROLL_NEVER
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    private fun makeDivider() = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, 1).apply {
            topMargin = 8; bottomMargin = 8
        }
        setBackgroundColor(0x18FFFFFF)
    }

    private fun makeSectionLabel(text: String) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
            topMargin    = (12 * resources.displayMetrics.density).toInt()
            bottomMargin = (4  * resources.displayMetrics.density).toInt()
            marginStart  = (4  * resources.displayMetrics.density).toInt()
        }
        this.text = text; textSize = 18f
        setTextColor(0xFFFFFFFF.toInt())
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
    }

    private fun makeSectionSub(text: String) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
            bottomMargin = (8 * resources.displayMetrics.density).toInt()
            marginStart  = (4 * resources.displayMetrics.density).toInt()
        }
        this.text = text; textSize = 12f
        setTextColor(0x70FFFFFF.toInt())
        setLineSpacing(0f, 1.4f)
    }
}
