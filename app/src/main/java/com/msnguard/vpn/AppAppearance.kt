package com.msnguard.vpn

import android.content.Context
import android.graphics.Color
import com.msnguard.vpn.profiled

/**
 * The Orbit palettes — one dark, one light, chosen by the user.
 *
 * History matters here. The colour picker used to offer five palettes plus a
 * "Dynamic" mode that inherited the phone's Material colours, and that was
 * removed on purpose: the approved design is a specific look, and letting the OS
 * repaint it produced washed-out greys and light surfaces the layout was never
 * designed for.
 *
 * This is not that. There are exactly two palettes, both drawn from an approved
 * mock, and nothing about them is derived from the phone's wallpaper:
 *   - [ORBIT]     — the original dark glass + neon console.
 *   - [PORCELAIN] — a light palette: grey canvas, white raised cards.
 *
 * ## Why a light palette is more than swapping ink for canvas
 *
 * The dark look builds depth out of a white specular highlight on the top edge
 * of every surface. On a white card that highlight is invisible, so a naive
 * inversion produces flat white rectangles floating on flat white. Depth on
 * light has to come from the opposite direction: a shadow below the surface, and
 * a card that is *lighter* than the page rather than darker.
 *
 * That inversion lives in [Sculpt.Lighting], carried on the palette, so every
 * surface in the app changes lighting model together instead of each call site
 * guessing. [load] installs it before any drawing happens.
 *
 * ## Text vs graphics accents
 *
 * `#4FE3C1` mint reads at 11:1 on the dark card and 3.4:1 on white — fine for a
 * dial arc, below the 4.5:1 floor for the letters of a label. So every accent
 * has a `…Text` sibling. On [ORBIT] the two are the same colour; on [PORCELAIN]
 * the text sibling is darkened until it clears 4.5:1 on both the card and the
 * canvas. Shapes keep the vivid colour, which is what makes the light theme
 * still look like MSN-GUARD instead of a generic white app.
 */
object AppAppearance {

    /** Which palette the user picked. Persisted in the shared "settings" store. */
    enum class Mode(val key: String, val enLabel: String, val description: String) {
        DARK("dark", "Dark", "Liquid Glass Dark — sapphire glass and ice glow"),
        LIGHT("light", "Light — theme", "Liquid Glass Frost — pearl-ice glass"),
        ;

        /** Localized at call time so a language switch refreshes the label. */
        val label: String get() = Strings.t(enLabel)

        companion object {
            fun from(key: String?): Mode = entries.firstOrNull { it.key == key } ?: DARK
        }
    }

    const val PREF_KEY = "theme_mode"

    data class Palette(
        /** page background — mock `--void` */
        val canvas: Int,
        /** raised card fill */
        val surface: Int,
        /** recessed / secondary card fill */
        val surfaceVariant: Int,
        /** primary text — mock `--ink` */
        val ink: Int,
        /** secondary text — mock `--dim` */
        val muted: Int,
        /** hairline borders — mock `--line` */
        val divider: Int,
        /** the brand accent — mock `--mint` */
        val primary: Int,
        /**
         * Text and glyphs drawn on top of a surface filled with [primary] — the
         * Save/Done/Reset buttons.
         *
         * Dark on both palettes, which is not an accident: [primary] is a mid-to-
         * bright teal in both, so a light label on it never reaches 4.5:1 while a
         * dark one clears it comfortably.
         */
        val primaryContainer: Int,
        /**
         * Background of a row that is currently selected — a protocol option, a
         * split-tunnel app, a picker entry.
         *
         * Split out from [primaryContainer] because the dark palette could use one
         * value for both and the light palette cannot. Dark: `#04070B`, the canvas,
         * so a selected row reads as a recess with a mint border. Light: a pale
         * mint wash, because filling a selected row with near-black ink on a white
         * page would hide the ink-coloured label sitting on it.
         */
        val selectedSurface: Int,
        /** the "tunnel is up" accent — mock `--neon` */
        val connected: Int,
        val connectedContainer: Int,
        /** tertiary text — mock `--faint` */
        val faint: Int,
        /** download accent — mock `--mint` */
        val mint: Int,
        /** upload accent — mock `--violet` */
        val violet: Int,
        /** in-progress / speed accent — mock `--amber` */
        val amber: Int,
        /** failure accent — mock `--danger` */
        val danger: Int,
        /**
         * Accents again, dark enough to be *read as letters* on this palette's
         * surfaces. Identical to the vivid values on a dark palette, where the
         * vivid values already clear 4.5:1.
         */
        val primaryText: Int = primary,
        val connectedText: Int = connected,
        val mintText: Int = mint,
        val violetText: Int = violet,
        val amberText: Int = amber,
        val dangerText: Int = danger,
        /** Failure text on the connection headline. */
        val error: Int = danger,
        /**
         * Fixed neon frame accents. These are *shape* colours only — the borders
         * of the home-screen cards — and are painted regardless of connection
         * state, so they must look right on the canvas in both themes. They are
         * deliberately NOT part of the connected/mint family: the user asked for
         * the frames to stay lit after connect, and reusing `connected` would
         * have made them go dark the moment the tunnel came up.
         */
        val neonBlue: Int,
        val neonViolet: Int,
        /** How sculpted surfaces are lit on this palette. */
        val lighting: Sculpt.Lighting = Sculpt.DARK_LIGHTING,
    )

    val ORBIT = Palette(
        canvas = 0xFF060B14.toInt(),
        surface = 0xFF0E1A2B.toInt(),
        surfaceVariant = 0xFF15263D.toInt(),
        ink = 0xFFF2F8FF.toInt(),
        muted = 0xFFA7BDD4.toInt(),
        divider = 0xFF2A415C.toInt(),
        primary = 0xFF5CE1E6.toInt(),
        primaryContainer = 0xFF060B14.toInt(),
        selectedSurface = 0xFF060B14.toInt(),
        connected = 0xFF4ADE80.toInt(),
        connectedContainer = 0xFF0F3324.toInt(),
        faint = 0xFF7C93AD.toInt(),
        mint = 0xFF5CE1E6.toInt(),
        violet = 0xFFA78BFA.toInt(),
        amber = 0xFFFFC46B.toInt(),
        danger = 0xFFFF6B7F.toInt(),
        // On the dark canvas the vivid accents already read as text (6:1 and up),
        // so no separate text ramp — except the failure headline, which the app
        // has always drawn in a softer red than the dial's danger ring.
        error = 0xFFFFB4AB.toInt(),
        // Neon frame accents: glacier-blue and iridescent violet, bright enough
        // to read as a lit outline on the sapphire-slate canvas.
        neonBlue = 0xFF38BDF8.toInt(),
        neonViolet = 0xFFC084FC.toInt(),
        lighting = Sculpt.DARK_LIGHTING,
    )

    /**
     * Liquid Glass Frost: `#ECF3FA` pearl-ice page, `#FFFFFF` glass cards.
     *
     * The page is deliberately NOT white. A white page with white cards has
     * nothing to separate them but a hairline, and the layout leans on card
     * shapes to group things. A cool airy ice page + translucent white card
     * gives the cards their own luminance step, and the soft diffused shadow
     * from [Sculpt.Lighting.elevationDp] does the rest.
     *
     * Every text value below was measured against all three backgrounds a label
     * can land on — `#FFFFFF` (card), `#ECF3FA` (page), `#E1EEFB` (selected row) —
     * and the worst of the three is what is quoted. All clear the 4.5:1 body-text
     * floor:
     *   ink 16.6 · muted 4.75 · faint 5.04 · primaryText 5.04 · mintText 5.15
     *   connectedText 4.65 · violetText 5.53 · amberText 5.61 · dangerText 5.39
     *
     * The vivid accents are 2.1-4.4:1 and are used for shapes only — the dial arc,
     * the sparkline, a pill fill, a border. Never for letters.
     */
    val PORCELAIN = Palette(
        canvas = 0xFFECF3FA.toInt(),
        surface = 0xFFFFFFFF.toInt(),
        // An ice-tinted shade, not equal to the card: `surfaceVariant` is the fill
        // of an *unselected* chip or recessed row, and those sit on white cards.
        // Equal values would leave only the hairline border to show a chip is there.
        surfaceVariant = 0xFFE2EDF8.toInt(),
        ink = 0xFF0F1F33.toInt(),
        muted = 0xFF526A84.toInt(),
        divider = 0xFFC8DAEC.toInt(),
        primary = 0xFF0EA5E9.toInt(),
        // Text on top of a filled primary surface: the Reset button's label, a lit
        // pill. Deep slate ink, not white — white on #0EA5E9 is 2.8:1, while ink
        // on the same fill is 6.0:1, matching how the dark palette already does it.
        primaryContainer = 0xFF0F1F33.toInt(),
        // Pale ice wash, 1.05:1 against the page — deliberately faint. The border
        // is `primary` and the label goes bold, so selection is carried by three
        // cues at once rather than by a strong fill that would fight the page.
        selectedSurface = 0xFFE1EEFB.toInt(),
        connected = 0xFF10B981.toInt(),
        connectedContainer = 0xFFD7F5E6.toInt(),
        faint = 0xFF4D6682.toInt(),
        mint = 0xFF0EA5E9.toInt(),
        violet = 0xFF7C5CFC.toInt(),
        amber = 0xFFC2740A.toInt(),
        danger = 0xFFE04257.toInt(),
        primaryText = 0xFF0369A1.toInt(),
        connectedText = 0xFF047857.toInt(),
        mintText = 0xFF0B6B86.toInt(),
        violetText = 0xFF5B3FD6.toInt(),
        amberText = 0xFF8A4B00.toInt(),
        dangerText = 0xFFB3261E.toInt(),
        error = 0xFFB3261E.toInt(),
        // Neon frame accents on the frost page: saturated enough to still read as
        // a deliberate accent rather than a hairline, dark enough not to glare.
        neonBlue = 0xFF0E86C7.toInt(),
        neonViolet = 0xFF7C4DFF.toInt(),
        lighting = Sculpt.LIGHT_LIGHTING,
    )

    fun mode(context: Context): Mode = Mode.from(
        context.profiled()
            .getString(PREF_KEY, null)
    )

    fun setMode(context: Context, mode: Mode) {
        context.profiled()
            .edit()
            .putString(PREF_KEY, mode.key)
            .apply()
    }

    fun palette(mode: Mode): Palette = when (mode) {
        Mode.DARK -> ORBIT
        Mode.LIGHT -> PORCELAIN
    }

    /**
     * The palette for this session, and the only place [Sculpt.lighting] is set.
     *
     * Sculpt's drawing helpers are called from ~26 sites that do not hold a
     * palette (a settings row knows its own colours, not the app's lighting
     * model). Installing the lighting here means every one of those calls is
     * correct by construction, because nothing in the app can obtain a palette
     * without going through this function first.
     */
    fun load(context: Context): Palette = palette(mode(context)).also {
        Sculpt.lighting = it.lighting
    }

    /** Callers use this to pick system-bar icon colour and XML theme. */
    fun isNight(context: Context): Boolean = mode(context) == Mode.DARK

    /** Perceived brightness test, used where only a colour is in hand. */
    fun isDark(color: Int): Boolean =
        (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114) / 1000 < 140
}
