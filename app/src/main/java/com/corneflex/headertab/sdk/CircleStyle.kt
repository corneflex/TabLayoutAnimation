package com.corneflex.headertab.sdk

/**
 * Visual style of the traveling circle indicator.
 *
 * Controls the **shape** and **fill** of the circle. The
 * [base colour][AnimatedTabController.Builder.circleColor] from the builder
 * is applied as a tint for every style.
 *
 * | Style         | Fill     | Border  | Shape      |
 * |---------------|----------|---------|------------|
 * | [Filled]      | semi-α   | thin    | circle     |
 * | [Outline]     | none     | medium  | circle     |
 * | [Solid]       | opaque   | none    | circle     |
 * | [Pill]        | semi-α   | thin    | stadium    |
 * | [Glow]        | opaque   | glow    | circle     |
 * | [DoubleRing]  | none     | 2 rings | circle     |
 * | [Dashed]      | none     | dashes  | circle     |
 */
sealed class CircleStyle {

    /** Semi-transparent fill + thin border (default). */
    object Filled : CircleStyle()

    /**
     * Fully transparent interior, bold coloured border only.
     * Great for minimalist, outlined designs.
     */
    object Outline : CircleStyle()

    /**
     * Fully opaque fill, no border.
     * Bold and solid — maximum visibility.
     */
    object Solid : CircleStyle()

    /**
     * Stadium / pill shape: rounded rectangle ~1.7× wider than tall.
     * Pairs especially well with longer text labels.
     */
    object Pill : CircleStyle()

    /**
     * Solid fill + soft outer luminous glow painted via [android.graphics.BlurMaskFilter].
     * The circle view is automatically promoted to a software rendering layer.
     */
    object Glow : CircleStyle()

    /**
     * Two concentric rings: a bright inner ring and a dimmer outer ring.
     * Transparent fill — gives a retro radar / target feel.
     */
    object DoubleRing : CircleStyle()

    /**
     * Dashed border outline drawn with [android.graphics.DashPathEffect].
     * Transparent fill — light and airy.
     */
    object Dashed : CircleStyle()
}
