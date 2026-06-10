package com.corneflex.headertab

/**
 * Material Design colour palettes.
 *
 * Each palette provides:
 * - [primaryColorHex]  — applied to the top bar and TabLayout background.
 * - [accentColorHex]   — applied to the circle indicator (passed as [circleColor] to the SDK).
 */
enum class ThemePalette(
    val displayName   : String,
    val emoji         : String,
    val primaryColorHex: String,
    val accentColorHex : String,
) {
    COSMIC_PURPLE(
        displayName    = "Cosmic Purple",
        emoji          = "🔮",
        primaryColorHex = "#5E35B1",
        accentColorHex  = "#CE93D8"
    ),
    OCEAN_TEAL(
        displayName    = "Ocean Teal",
        emoji          = "🌊",
        primaryColorHex = "#00838F",
        accentColorHex  = "#80DEEA"
    ),
    SUNSET(
        displayName    = "Sunset",
        emoji          = "🌅",
        primaryColorHex = "#D84315",
        accentColorHex  = "#FFAB91"
    ),
    ROSE_GOLD(
        displayName    = "Rose Gold",
        emoji          = "🌸",
        primaryColorHex = "#AD1457",
        accentColorHex  = "#F48FB1"
    ),
    MIDNIGHT(
        displayName    = "Midnight",
        emoji          = "🌙",
        primaryColorHex = "#283593",
        accentColorHex  = "#90CAF9"
    ),
    FOREST(
        displayName    = "Forêt",
        emoji          = "🌿",
        primaryColorHex = "#2E7D32",
        accentColorHex  = "#A5D6A7"
    ),
    VOLCANIC(
        displayName    = "Volcanique",
        emoji          = "🌋",
        primaryColorHex = "#C62828",
        accentColorHex  = "#EF9A9A"
    ),
    SOLAR(
        displayName    = "Solaire",
        emoji          = "☀️",
        primaryColorHex = "#E65100",
        accentColorHex  = "#FFE082"
    ),
    ONYX(
        displayName    = "Onyx",
        emoji          = "◼",
        primaryColorHex = "#212121",
        accentColorHex  = "#E0E0E0"
    ),
    AURORA(
        displayName    = "Aurora",
        emoji          = "✨",
        primaryColorHex = "#6A1B9A",
        accentColorHex  = "#EA80FC"
    ),
}
