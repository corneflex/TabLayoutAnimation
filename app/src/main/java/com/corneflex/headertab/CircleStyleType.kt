package com.corneflex.headertab

/**
 * App-level enum for the 7 available circle visual styles.
 *
 * Maps 1:1 to [com.corneflex.headertab.sdk.CircleStyle] via
 * [toSdkStyle][com.corneflex.headertab.toSdkStyle].
 */
enum class CircleStyleType(
    val displayName: String,
    val description: String,
    val emoji: String,
    val accentColorHex: String
) {
    FILLED(
        displayName    = "Plein",
        description    = "Semi-transparent avec bordure colorée",
        emoji          = "●",
        accentColorHex = "#BB86FC"
    ),
    OUTLINE(
        displayName    = "Contour",
        description    = "Transparent, bordure uniquement",
        emoji          = "○",
        accentColorHex = "#03DAC5"
    ),
    SOLID(
        displayName    = "Opaque",
        description    = "Entièrement rempli, sans bordure",
        emoji          = "⬤",
        accentColorHex = "#FF9800"
    ),
    PILL(
        displayName    = "Pilule",
        description    = "Forme en pilule allongée",
        emoji          = "⬭",
        accentColorHex = "#F06292"
    ),
    GLOW(
        displayName    = "Halo",
        description    = "Rempli avec halo lumineux flou",
        emoji          = "✦",
        accentColorHex = "#40C4FF"
    ),
    DOUBLE_RING(
        displayName    = "Double",
        description    = "Deux anneaux concentriques",
        emoji          = "◎",
        accentColorHex = "#8BC34A"
    ),
    DASHED(
        displayName    = "Pointillés",
        description    = "Contour en tirets discontinus",
        emoji          = "⊙",
        accentColorHex = "#FF7043"
    )
}
