package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import org.json.JSONObject

@Immutable
data class SahlimVisualPalette(
    val activeThemeId: String,
    val isDark: Boolean,
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color,
    val heroOnSurface: Color,
    val heroSubAccent: Color,
    val accentColor: Color,
    val buttonContainer: Color,
    val buttonContent: Color,
    val cardContainer: Color,
    val cardBorder: Color,
    val ambientGlow1: Color,
    val ambientGlow2: Color,
    val ambientGlow3: Color
)

@Immutable
data class SahlimThemePreset(
    val id: String,
    val name: String,
    val tagline: String,
    val category: String,
    val previewSwatches: List<Color>,
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme,
    val lightVisual: SahlimVisualPalette,
    val darkVisual: SahlimVisualPalette
)

@Immutable
data class CustomThemeConfig(
    val name: String = "Tema Kustom Saya",
    val primaryArgb: Int = OceanNavy.toArgb(),
    val secondaryArgb: Int = SkyBlueBright.toArgb(),
    val backgroundArgb: Int = PearlWhite.toArgb(),
    val cardArgb: Int = PureWhite.toArgb(),
    val buttonArgb: Int = OceanBlue.toArgb(),
    val textArgb: Int = CharcoalInk.toArgb(),
    val accentArgb: Int = SahlimGold.toArgb()
) {
    fun toJson(): String = JSONObject().apply {
        put("name", name)
        put("primaryArgb", primaryArgb)
        put("secondaryArgb", secondaryArgb)
        put("backgroundArgb", backgroundArgb)
        put("cardArgb", cardArgb)
        put("buttonArgb", buttonArgb)
        put("textArgb", textArgb)
        put("accentArgb", accentArgb)
    }.toString()

    companion object {
        fun fromJson(raw: String): CustomThemeConfig? {
            if (raw.isBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                CustomThemeConfig(
                    name = obj.optString("name", "Tema Kustom Saya").ifBlank { "Tema Kustom Saya" },
                    primaryArgb = obj.optInt("primaryArgb", OceanNavy.toArgb()),
                    secondaryArgb = obj.optInt("secondaryArgb", SkyBlueBright.toArgb()),
                    backgroundArgb = obj.optInt("backgroundArgb", PearlWhite.toArgb()),
                    cardArgb = obj.optInt("cardArgb", PureWhite.toArgb()),
                    buttonArgb = obj.optInt("buttonArgb", OceanBlue.toArgb()),
                    textArgb = obj.optInt("textArgb", CharcoalInk.toArgb()),
                    accentArgb = obj.optInt("accentArgb", SahlimGold.toArgb())
                )
            }.getOrNull()
        }
    }
}

private fun contrastOn(bg: Color): Color =
    if (bg.luminance() > 0.44f) Color(0xFF111827) else Color(0xFFFFFFFF)

private fun blendColors(a: Color, b: Color, ratio: Float): Color {
    val t = ratio.coerceIn(0f, 1f)
    return Color(
        red = a.red * (1f - t) + b.red * t,
        green = a.green * (1f - t) + b.green * t,
        blue = a.blue * (1f - t) + b.blue * t,
        alpha = 1f
    )
}

object SahlimThemeCatalog {
    const val DEFAULT_ID = "default"
    const val CUSTOM_ID = "custom"

    val defaultLightScheme = lightColorScheme(
        primary = OceanNavy,
        onPrimary = PureWhite,
        primaryContainer = SkyBlueSoft,
        onPrimaryContainer = OceanNavy,
        secondary = SkyBlueBright,
        onSecondary = PureWhite,
        secondaryContainer = SkyBlueContainer,
        onSecondaryContainer = OceanDeep,
        tertiary = SahlimGoldDark,
        onTertiary = PureWhite,
        tertiaryContainer = SahlimGoldSoft,
        onTertiaryContainer = ObsidianBlack,
        background = PearlWhite,
        onBackground = CharcoalInk,
        surface = PureWhite,
        onSurface = CharcoalInk,
        surfaceVariant = SoftIce,
        onSurfaceVariant = SlateMuted,
        outline = MistBorder,
        error = CrimsonError,
        onError = PureWhite
    )

    val defaultDarkScheme = darkColorScheme(
        primary = SkyBlue,
        onPrimary = OceanDeep,
        primaryContainer = OceanBlue,
        onPrimaryContainer = PureWhite,
        secondary = SahlimGold,
        onSecondary = ObsidianBlack,
        secondaryContainer = OceanMid,
        onSecondaryContainer = SahlimGoldSoft,
        tertiary = SahlimGoldBright,
        onTertiary = ObsidianBlack,
        tertiaryContainer = MidnightCard,
        onTertiaryContainer = SahlimGoldSoft,
        background = ObsidianBlack,
        onBackground = PureWhite,
        surface = MidnightSurface,
        onSurface = PureWhite,
        surfaceVariant = MidnightCard,
        onSurfaceVariant = SilverText,
        outline = OceanMid,
        error = CrimsonError,
        onError = PureWhite
    )

    val defaultVisualLight = SahlimVisualPalette(
        activeThemeId = DEFAULT_ID,
        isDark = false,
        heroGradientStart = OceanDeep,
        heroGradientMid = OceanNavy,
        heroGradientEnd = OceanMid,
        heroOnSurface = PureWhite,
        heroSubAccent = SkyBlue,
        accentColor = SahlimGold,
        buttonContainer = OceanNavy,
        buttonContent = PureWhite,
        cardContainer = PureWhite.copy(alpha = 0.92f),
        cardBorder = MistBorder,
        ambientGlow1 = SkyBlueBright.copy(alpha = 0.09f),
        ambientGlow2 = SahlimGold.copy(alpha = 0.08f),
        ambientGlow3 = SkyBlueSoft.copy(alpha = 0.45f)
    )

    private fun buildPreset(
        id: String,
        name: String,
        tagline: String,
        category: String,
        primary: Color,
        secondary: Color,
        accent: Color,
        lightBg: Color,
        lightSurface: Color,
        darkBg: Color,
        darkSurface: Color,
        heroStart: Color,
        heroMid: Color,
        heroEnd: Color,
        heroSubAccent: Color
    ): SahlimThemePreset {
        val lightInk = contrastOn(lightBg)
        val lightMuted = blendColors(lightInk, lightBg, 0.42f)
        val lightContainer = blendColors(lightSurface, primary, 0.14f)
        val lightSecondaryContainer = blendColors(lightSurface, secondary, 0.18f)
        val lightAccentContainer = blendColors(lightSurface, accent, 0.22f)
        val lightOutline = blendColors(lightBg, primary, 0.22f)

        val darkPrimary = blendColors(primary, Color.White, 0.48f)
        val darkSecondary = blendColors(secondary, Color.White, 0.36f)
        val darkAccent = blendColors(accent, Color.White, 0.22f)
        val darkCard = blendColors(darkSurface, darkPrimary, 0.14f)
        val darkContainer = blendColors(darkSurface, primary, 0.38f)
        val darkSecondaryContainer = blendColors(darkSurface, secondary, 0.30f)

        val lightScheme = lightColorScheme(
            primary = primary,
            onPrimary = contrastOn(primary),
            primaryContainer = lightContainer,
            onPrimaryContainer = contrastOn(lightContainer),
            secondary = secondary,
            onSecondary = contrastOn(secondary),
            secondaryContainer = lightSecondaryContainer,
            onSecondaryContainer = contrastOn(lightSecondaryContainer),
            tertiary = accent,
            onTertiary = contrastOn(accent),
            tertiaryContainer = lightAccentContainer,
            onTertiaryContainer = contrastOn(lightAccentContainer),
            background = lightBg,
            onBackground = lightInk,
            surface = lightSurface,
            onSurface = contrastOn(lightSurface),
            surfaceVariant = blendColors(lightBg, lightSurface, 0.5f),
            onSurfaceVariant = lightMuted,
            outline = lightOutline,
            error = CrimsonError,
            onError = PureWhite
        )

        val darkScheme = darkColorScheme(
            primary = darkPrimary,
            onPrimary = contrastOn(darkPrimary),
            primaryContainer = darkContainer,
            onPrimaryContainer = PureWhite,
            secondary = darkSecondary,
            onSecondary = contrastOn(darkSecondary),
            secondaryContainer = darkSecondaryContainer,
            onSecondaryContainer = PureWhite,
            tertiary = darkAccent,
            onTertiary = contrastOn(darkAccent),
            tertiaryContainer = darkCard,
            onTertiaryContainer = blendColors(darkAccent, PureWhite, 0.35f),
            background = darkBg,
            onBackground = PureWhite,
            surface = darkSurface,
            onSurface = PureWhite,
            surfaceVariant = darkCard,
            onSurfaceVariant = blendColors(PureWhite, darkBg, 0.30f),
            outline = blendColors(darkCard, darkPrimary, 0.42f),
            error = CrimsonError,
            onError = PureWhite
        )

        val lightVisual = SahlimVisualPalette(
            activeThemeId = id,
            isDark = false,
            heroGradientStart = heroStart,
            heroGradientMid = heroMid,
            heroGradientEnd = heroEnd,
            heroOnSurface = PureWhite,
            heroSubAccent = heroSubAccent,
            accentColor = accent,
            buttonContainer = primary,
            buttonContent = contrastOn(primary),
            cardContainer = lightSurface.copy(alpha = 0.93f),
            cardBorder = lightOutline,
            ambientGlow1 = secondary.copy(alpha = 0.10f),
            ambientGlow2 = accent.copy(alpha = 0.09f),
            ambientGlow3 = lightContainer.copy(alpha = 0.50f)
        )

        val darkVisual = SahlimVisualPalette(
            activeThemeId = id,
            isDark = true,
            heroGradientStart = heroStart,
            heroGradientMid = heroMid,
            heroGradientEnd = heroEnd,
            heroOnSurface = PureWhite,
            heroSubAccent = heroSubAccent,
            accentColor = darkAccent,
            buttonContainer = darkPrimary,
            buttonContent = contrastOn(darkPrimary),
            cardContainer = darkCard.copy(alpha = 0.88f),
            cardBorder = blendColors(darkCard, darkAccent, 0.35f),
            ambientGlow1 = darkPrimary.copy(alpha = 0.09f),
            ambientGlow2 = darkAccent.copy(alpha = 0.07f),
            ambientGlow3 = darkContainer.copy(alpha = 0.16f)
        )

        return SahlimThemePreset(
            id = id,
            name = name,
            tagline = tagline,
            category = category,
            previewSwatches = listOf(heroStart, primary, secondary, accent),
            lightScheme = lightScheme,
            darkScheme = darkScheme,
            lightVisual = lightVisual,
            darkVisual = darkVisual
        )
    }

    val presets: List<SahlimThemePreset> = listOf(
        // Default SAHLIM Theme
        SahlimThemePreset(
            id = DEFAULT_ID,
            name = "SAHLIM Default",
            tagline = "Biru laut, langit cerah, emas & mutiara",
            category = "Klasik",
            previewSwatches = listOf(OceanDeep, OceanNavy, SkyBlue, SahlimGold),
            lightScheme = defaultLightScheme,
            darkScheme = defaultDarkScheme,
            lightVisual = defaultVisualLight,
            darkVisual = SahlimVisualPalette(
                activeThemeId = DEFAULT_ID,
                isDark = true,
                heroGradientStart = OceanDeep,
                heroGradientMid = OceanNavy,
                heroGradientEnd = OceanMid,
                heroOnSurface = PureWhite,
                heroSubAccent = SkyBlue,
                accentColor = SahlimGold,
                buttonContainer = SkyBlue,
                buttonContent = OceanDeep,
                cardContainer = MidnightCard.copy(alpha = 0.86f),
                cardBorder = OceanMid,
                ambientGlow1 = SkyBlue.copy(alpha = 0.08f),
                ambientGlow2 = SahlimGold.copy(alpha = 0.06f),
                ambientGlow3 = OceanBlue.copy(alpha = 0.14f)
            )
        ),
        // 1. DARK BLUE
        buildPreset(
            id = "dark_blue",
            name = "Dark Blue",
            tagline = "Deep navy, royal blue, ice blue & putih futuristik",
            category = "Elegan",
            primary = Color(0xFF1D4ED8),
            secondary = Color(0xFF60A5FA),
            accent = Color(0xFF93C5FD),
            lightBg = Color(0xFFF3F7FF),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF050B1A),
            darkSurface = Color(0xFF0B1633),
            heroStart = Color(0xFF061027),
            heroMid = Color(0xFF0F265C),
            heroEnd = Color(0xFF1D4ED8),
            heroSubAccent = Color(0xFFBAE6FD)
        ),
        // 2. MATCHA
        buildPreset(
            id = "matcha",
            name = "Matcha",
            tagline = "Hijau matcha, sage green, krem & putih alami",
            category = "Alami",
            primary = Color(0xFF4B7748),
            secondary = Color(0xFF7CA982),
            accent = Color(0xFFC59B43),
            lightBg = Color(0xFFFAF7EE),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF0E1710),
            darkSurface = Color(0xFF17261A),
            heroStart = Color(0xFF28472A),
            heroMid = Color(0xFF4B7748),
            heroEnd = Color(0xFF7CA982),
            heroSubAccent = Color(0xFFF3F7DF)
        ),
        // 3. RED VELVET
        buildPreset(
            id = "red_velvet",
            name = "Red Velvet",
            tagline = "Burgundy, crimson red, rose red & putih lembut",
            category = "Mewah",
            primary = Color(0xFF881337),
            secondary = Color(0xFFE11D48),
            accent = Color(0xFFFDA4AF),
            lightBg = Color(0xFFFFF7F8),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF18080D),
            darkSurface = Color(0xFF290F17),
            heroStart = Color(0xFF4C0519),
            heroMid = Color(0xFF881337),
            heroEnd = Color(0xFFBE123C),
            heroSubAccent = Color(0xFFFECDD3)
        ),
        // 4. EMERALD
        buildPreset(
            id = "emerald",
            name = "Emerald",
            tagline = "Emerald green, forest green, mint & putih Islami",
            category = "Islami",
            primary = Color(0xFF047857),
            secondary = Color(0xFF10B981),
            accent = Color(0xFFD4AF37),
            lightBg = Color(0xFFF2FBF7),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF041510),
            darkSurface = Color(0xFF09251C),
            heroStart = Color(0xFF022C22),
            heroMid = Color(0xFF064E3B),
            heroEnd = Color(0xFF047857),
            heroSubAccent = Color(0xFF6EE7B7)
        ),
        // 5. MIDNIGHT BLACK
        buildPreset(
            id = "midnight_black",
            name = "Midnight Black",
            tagline = "Jet black, charcoal, silver & putih eksklusif",
            category = "Minimalis",
            primary = Color(0xFF1F242D),
            secondary = Color(0xFF6B7280),
            accent = Color(0xFFD1D5DB),
            lightBg = Color(0xFFF6F7F9),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF060608),
            darkSurface = Color(0xFF121318),
            heroStart = Color(0xFF08090B),
            heroMid = Color(0xFF1B1D24),
            heroEnd = Color(0xFF2E323E),
            heroSubAccent = Color(0xFFE5E7EB)
        ),
        // 6. ROYAL PURPLE
        buildPreset(
            id = "royal_purple",
            name = "Royal Purple",
            tagline = "Deep purple, violet, lavender & putih modern",
            category = "Elegan",
            primary = Color(0xFF5B21B6),
            secondary = Color(0xFF8B5CF6),
            accent = Color(0xFFC4B5FD),
            lightBg = Color(0xFFF9F6FF),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF0E081B),
            darkSurface = Color(0xFF1A1033),
            heroStart = Color(0xFF2E1065),
            heroMid = Color(0xFF5B21B6),
            heroEnd = Color(0xFF7C3AED),
            heroSubAccent = Color(0xFFDDD6FE)
        ),
        // 7. OCEAN
        buildPreset(
            id = "ocean",
            name = "Ocean",
            tagline = "Ocean blue, turquoise, aqua & putih segar",
            category = "Segar",
            primary = Color(0xFF0369A1),
            secondary = Color(0xFF0D9488),
            accent = Color(0xFF2DD4BF),
            lightBg = Color(0xFFF0FDFA),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF04161D),
            darkSurface = Color(0xFF0A2732),
            heroStart = Color(0xFF082F49),
            heroMid = Color(0xFF0369A1),
            heroEnd = Color(0xFF0D9488),
            heroSubAccent = Color(0xFF99F6E4)
        ),
        // 8. SUNSET
        buildPreset(
            id = "sunset",
            name = "Sunset",
            tagline = "Burnt orange, coral, warm peach & krem hangat",
            category = "Hangat",
            primary = Color(0xFFC2410C),
            secondary = Color(0xFFF97316),
            accent = Color(0xFFFDBA74),
            lightBg = Color(0xFFFFF7F0),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF1A0D07),
            darkSurface = Color(0xFF2B160C),
            heroStart = Color(0xFF7C2D12),
            heroMid = Color(0xFFC2410C),
            heroEnd = Color(0xFFFB7185),
            heroSubAccent = Color(0xFFFED7AA)
        ),
        // 9. GOLD LUXURY
        buildPreset(
            id = "gold_luxury",
            name = "Gold Luxury",
            tagline = "Hitam, champagne gold, bronze & gading mewah",
            category = "Mewah",
            primary = Color(0xFF8A6518),
            secondary = Color(0xFFD4AF37),
            accent = Color(0xFFE7C766),
            lightBg = Color(0xFFFAF6EB),
            lightSurface = Color(0xFFFFFCF5),
            darkBg = Color(0xFF090806),
            darkSurface = Color(0xFF16130E),
            heroStart = Color(0xFF0F0D09),
            heroMid = Color(0xFF292114),
            heroEnd = Color(0xFF7C5D1A),
            heroSubAccent = Color(0xFFF3E2AE)
        ),
        // 10. ROSE GOLD
        buildPreset(
            id = "rose_gold",
            name = "Rose Gold",
            tagline = "Dusty rose, rose gold, blush pink & krem lembut",
            category = "Mewah",
            primary = Color(0xFF9D4E63),
            secondary = Color(0xFFD98A8C),
            accent = Color(0xFFF2C1B8),
            lightBg = Color(0xFFFFF6F7),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF190D12),
            darkSurface = Color(0xFF2A161E),
            heroStart = Color(0xFF5D2637),
            heroMid = Color(0xFF9D4E63),
            heroEnd = Color(0xFFC97B84),
            heroSubAccent = Color(0xFFFCE7EB)
        ),
        // 11. ARCTIC
        buildPreset(
            id = "arctic",
            name = "Arctic",
            tagline = "Ice blue, silver, cool gray & putih murni bersih",
            category = "Minimalis",
            primary = Color(0xFF0284C7),
            secondary = Color(0xFF64748B),
            accent = Color(0xFF38BDF8),
            lightBg = Color(0xFFF8FAFC),
            lightSurface = Color(0xFFFFFFFF),
            darkBg = Color(0xFF0A111A),
            darkSurface = Color(0xFF131F2E),
            heroStart = Color(0xFF1E293B),
            heroMid = Color(0xFF334155),
            heroEnd = Color(0xFF0284C7),
            heroSubAccent = Color(0xFFE0F2FE)
        ),
        // 12. COFFEE
        buildPreset(
            id = "coffee",
            name = "Coffee",
            tagline = "Espresso brown, mocha, caramel & krem hangat",
            category = "Hangat",
            primary = Color(0xFF5D4037),
            secondary = Color(0xFF8D6E63),
            accent = Color(0xFFD49A6A),
            lightBg = Color(0xFFFAF3EA),
            lightSurface = Color(0xFFFFFBF6),
            darkBg = Color(0xFF140D0A),
            darkSurface = Color(0xFF221712),
            heroStart = Color(0xFF2B1B17),
            heroMid = Color(0xFF4E342E),
            heroEnd = Color(0xFF795548),
            heroSubAccent = Color(0xFFF3D5B5)
        )
    )

    fun presetById(id: String): SahlimThemePreset =
        presets.firstOrNull { it.id == id } ?: presets.first()

    fun buildCustomPreset(config: CustomThemeConfig): SahlimThemePreset {
        val primary = Color(config.primaryArgb)
        val secondary = Color(config.secondaryArgb)
        val bg = Color(config.backgroundArgb)
        val card = Color(config.cardArgb)
        val button = Color(config.buttonArgb)
        val text = Color(config.textArgb)
        val accent = Color(config.accentArgb)

        val lightIsBgDark = bg.luminance() < 0.35f
        val heroStart = if (lightIsBgDark) blendColors(bg, primary, 0.35f) else blendColors(primary, Color.Black, 0.32f)
        val heroMid = primary
        val heroEnd = blendColors(primary, secondary, 0.55f)
        val heroSub = blendColors(accent, Color.White, 0.45f)

        val lightBgResolved = if (lightIsBgDark) blendColors(bg, Color.White, 0.88f) else bg
        val lightCardResolved = if (card.luminance() < 0.35f) Color.White else card
        val lightTextResolved = if (contrastOn(lightBgResolved) == Color(0xFF111827) && text.luminance() > 0.6f) {
            CharcoalInk
        } else {
            text
        }
        val darkBgResolved = if (lightIsBgDark) bg else blendColors(bg, Color(0xFF0A0D12), 0.90f)
        val darkCardResolved = if (card.luminance() < 0.25f) card else blendColors(darkBgResolved, primary, 0.16f)

        val lightPrimaryContainer = blendColors(lightCardResolved, primary, 0.14f)
        val lightOutline = blendColors(lightBgResolved, accent, 0.32f)
        val darkPrimary = blendColors(primary, Color.White, 0.42f)
        val darkAccent = blendColors(accent, Color.White, 0.18f)

        val lightScheme = lightColorScheme(
            primary = button,
            onPrimary = contrastOn(button),
            primaryContainer = lightPrimaryContainer,
            onPrimaryContainer = contrastOn(lightPrimaryContainer),
            secondary = secondary,
            onSecondary = contrastOn(secondary),
            secondaryContainer = blendColors(lightCardResolved, secondary, 0.18f),
            onSecondaryContainer = lightTextResolved,
            tertiary = accent,
            onTertiary = contrastOn(accent),
            tertiaryContainer = blendColors(lightCardResolved, accent, 0.22f),
            onTertiaryContainer = contrastOn(blendColors(lightCardResolved, accent, 0.22f)),
            background = lightBgResolved,
            onBackground = lightTextResolved,
            surface = lightCardResolved,
            onSurface = contrastOn(lightCardResolved),
            surfaceVariant = blendColors(lightBgResolved, lightCardResolved, 0.55f),
            onSurfaceVariant = blendColors(lightTextResolved, lightBgResolved, 0.38f),
            outline = lightOutline,
            error = CrimsonError,
            onError = PureWhite
        )

        val darkScheme = darkColorScheme(
            primary = darkPrimary,
            onPrimary = contrastOn(darkPrimary),
            primaryContainer = blendColors(darkCardResolved, primary, 0.35f),
            onPrimaryContainer = PureWhite,
            secondary = blendColors(secondary, Color.White, 0.30f),
            onSecondary = contrastOn(blendColors(secondary, Color.White, 0.30f)),
            secondaryContainer = blendColors(darkCardResolved, secondary, 0.26f),
            onSecondaryContainer = PureWhite,
            tertiary = darkAccent,
            onTertiary = contrastOn(darkAccent),
            tertiaryContainer = darkCardResolved,
            onTertiaryContainer = blendColors(darkAccent, PureWhite, 0.35f),
            background = darkBgResolved,
            onBackground = PureWhite,
            surface = darkCardResolved,
            onSurface = PureWhite,
            surfaceVariant = blendColors(darkCardResolved, Color.White, 0.06f),
            onSurfaceVariant = blendColors(PureWhite, darkBgResolved, 0.30f),
            outline = blendColors(darkCardResolved, darkAccent, 0.38f),
            error = CrimsonError,
            onError = PureWhite
        )

        return SahlimThemePreset(
            id = CUSTOM_ID,
            name = config.name,
            tagline = "Racikan warna kustom milik Anda",
            category = "Kustom",
            previewSwatches = listOf(primary, secondary, bg, accent),
            lightScheme = lightScheme,
            darkScheme = darkScheme,
            lightVisual = SahlimVisualPalette(
                activeThemeId = CUSTOM_ID,
                isDark = false,
                heroGradientStart = heroStart,
                heroGradientMid = heroMid,
                heroGradientEnd = heroEnd,
                heroOnSurface = contrastOn(heroMid),
                heroSubAccent = heroSub,
                accentColor = accent,
                buttonContainer = button,
                buttonContent = contrastOn(button),
                cardContainer = lightCardResolved.copy(alpha = 0.93f),
                cardBorder = lightOutline,
                ambientGlow1 = secondary.copy(alpha = 0.10f),
                ambientGlow2 = accent.copy(alpha = 0.08f),
                ambientGlow3 = primary.copy(alpha = 0.10f)
            ),
            darkVisual = SahlimVisualPalette(
                activeThemeId = CUSTOM_ID,
                isDark = true,
                heroGradientStart = heroStart,
                heroGradientMid = heroMid,
                heroGradientEnd = heroEnd,
                heroOnSurface = contrastOn(heroMid),
                heroSubAccent = heroSub,
                accentColor = darkAccent,
                buttonContainer = darkPrimary,
                buttonContent = contrastOn(darkPrimary),
                cardContainer = darkCardResolved.copy(alpha = 0.90f),
                cardBorder = blendColors(darkCardResolved, darkAccent, 0.36f),
                ambientGlow1 = darkPrimary.copy(alpha = 0.09f),
                ambientGlow2 = darkAccent.copy(alpha = 0.07f),
                ambientGlow3 = primary.copy(alpha = 0.14f)
            )
        )
    }

    fun resolve(
        themeId: String,
        customConfig: CustomThemeConfig?,
        isDark: Boolean
    ): Pair<ColorScheme, SahlimVisualPalette> {
        val preset = if (themeId == CUSTOM_ID && customConfig != null) {
            buildCustomPreset(customConfig)
        } else {
            presetById(themeId)
        }
        return if (isDark) preset.darkScheme to preset.darkVisual
        else preset.lightScheme to preset.lightVisual
    }
}

val LocalSahlimThemePalette = staticCompositionLocalOf { SahlimThemeCatalog.defaultVisualLight }
