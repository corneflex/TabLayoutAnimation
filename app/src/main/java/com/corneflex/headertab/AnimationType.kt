package com.corneflex.headertab

/**
 * App-level enum for the 10 available tab indicator animation styles.
 *
 * Maps 1:1 to [com.corneflex.headertab.sdk.TabAnimationStyle] via
 * [toTabStyle][com.corneflex.headertab.toTabStyle].
 */
enum class AnimationType(
    val displayName: String,
    val description: String,
    val emoji: String,
    val accentColorHex: String
) {
    // ── Original 5 ──────────────────────────────────────────────────────────

    LINEAR(
        displayName    = "Glissement linéaire",
        description    = "Le cercle suit le doigt avec une précision parfaite, frame par frame",
        emoji          = "↔",
        accentColorHex = "#BB86FC"
    ),
    WORM(
        displayName    = "Ver élastique",
        description    = "Le cercle s'étire horizontalement dans le sens du déplacement",
        emoji          = "〜",
        accentColorHex = "#03DAC5"
    ),
    BOUNCE(
        displayName    = "Rebond en arc",
        description    = "Le cercle trace une trajectoire en arc vertical entre les onglets",
        emoji          = "⌒",
        accentColorHex = "#FF9800"
    ),
    ELASTIC(
        displayName    = "Ressort élastique",
        description    = "Linéaire pendant le glissement, overshoot au moment de la pose",
        emoji          = "↩",
        accentColorHex = "#F06292"
    ),
    FADE(
        displayName    = "Fondu enchaîné",
        description    = "Le cercle disparaît à la source et réapparaît sur l'onglet cible",
        emoji          = "◎",
        accentColorHex = "#40C4FF"
    ),

    // ── New 5 ────────────────────────────────────────────────────────────────

    JELLY(
        displayName    = "Gelée",
        description    = "Linéaire puis rebond squish-stretch en plusieurs étapes à l'arrivée",
        emoji          = "🍮",
        accentColorHex = "#CE93D8"
    ),
    FLIP(
        displayName    = "Retournement",
        description    = "Le cercle se retourne comme une pièce de monnaie au milieu du trajet",
        emoji          = "↕",
        accentColorHex = "#80DEEA"
    ),
    ZOOM(
        displayName    = "Zoom",
        description    = "Le cercle rétrécit en partant et grandit en arrivant",
        emoji          = "⊕",
        accentColorHex = "#FFCC80"
    ),
    SWING(
        displayName    = "Balancier",
        description    = "Translation linéaire avec une rotation sinusoïdale ±20°",
        emoji          = "↺",
        accentColorHex = "#EF9A9A"
    ),
    MORPH(
        displayName    = "Morphose",
        description    = "Le cercle se transforme en squircle au milieu du trajet puis revient",
        emoji          = "⬡",
        accentColorHex = "#A5D6A7"
    )
}
