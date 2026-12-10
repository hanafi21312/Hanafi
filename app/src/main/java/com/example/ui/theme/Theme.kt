package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val SahlimShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}

@Composable
private fun animateSchemeColor(target: Color, reducedMotion: Boolean): Color {
    if (reducedMotion) return target
    val anim by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 360),
        label = "theme_color"
    )
    return anim
}

@Composable
private fun animatedColorScheme(target: ColorScheme, reducedMotion: Boolean): ColorScheme =
    target.copy(
        primary = animateSchemeColor(target.primary, reducedMotion),
        onPrimary = animateSchemeColor(target.onPrimary, reducedMotion),
        primaryContainer = animateSchemeColor(target.primaryContainer, reducedMotion),
        onPrimaryContainer = animateSchemeColor(target.onPrimaryContainer, reducedMotion),
        secondary = animateSchemeColor(target.secondary, reducedMotion),
        onSecondary = animateSchemeColor(target.onSecondary, reducedMotion),
        secondaryContainer = animateSchemeColor(target.secondaryContainer, reducedMotion),
        onSecondaryContainer = animateSchemeColor(target.onSecondaryContainer, reducedMotion),
        tertiary = animateSchemeColor(target.tertiary, reducedMotion),
        onTertiary = animateSchemeColor(target.onTertiary, reducedMotion),
        tertiaryContainer = animateSchemeColor(target.tertiaryContainer, reducedMotion),
        onTertiaryContainer = animateSchemeColor(target.onTertiaryContainer, reducedMotion),
        background = animateSchemeColor(target.background, reducedMotion),
        onBackground = animateSchemeColor(target.onBackground, reducedMotion),
        surface = animateSchemeColor(target.surface, reducedMotion),
        onSurface = animateSchemeColor(target.onSurface, reducedMotion),
        surfaceVariant = animateSchemeColor(target.surfaceVariant, reducedMotion),
        onSurfaceVariant = animateSchemeColor(target.onSurfaceVariant, reducedMotion),
        outline = animateSchemeColor(target.outline, reducedMotion)
    )

@Composable
private fun animatedVisualPalette(target: SahlimVisualPalette, reducedMotion: Boolean): SahlimVisualPalette =
    target.copy(
        heroGradientStart = animateSchemeColor(target.heroGradientStart, reducedMotion),
        heroGradientMid = animateSchemeColor(target.heroGradientMid, reducedMotion),
        heroGradientEnd = animateSchemeColor(target.heroGradientEnd, reducedMotion),
        heroOnSurface = animateSchemeColor(target.heroOnSurface, reducedMotion),
        heroSubAccent = animateSchemeColor(target.heroSubAccent, reducedMotion),
        accentColor = animateSchemeColor(target.accentColor, reducedMotion),
        buttonContainer = animateSchemeColor(target.buttonContainer, reducedMotion),
        buttonContent = animateSchemeColor(target.buttonContent, reducedMotion),
        cardContainer = animateSchemeColor(target.cardContainer, reducedMotion),
        cardBorder = animateSchemeColor(target.cardBorder, reducedMotion),
        ambientGlow1 = animateSchemeColor(target.ambientGlow1, reducedMotion),
        ambientGlow2 = animateSchemeColor(target.ambientGlow2, reducedMotion),
        ambientGlow3 = animateSchemeColor(target.ambientGlow3, reducedMotion)
    )

@Composable
fun SahlimTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    themeId: String = SahlimThemeCatalog.DEFAULT_ID,
    customThemeConfig: CustomThemeConfig? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val reducedMotion = rememberReducedMotion()
    val (targetScheme, targetVisual) = SahlimThemeCatalog.resolve(
        themeId = themeId,
        customConfig = customThemeConfig,
        isDark = isDark
    )
    val scheme = animatedColorScheme(target = targetScheme, reducedMotion = reducedMotion)
    val visual = animatedVisualPalette(target = targetVisual, reducedMotion = reducedMotion)

    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        LocalSahlimThemePalette provides visual
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = SahlimTypography,
            shapes = SahlimShapes,
            content = content
        )
    }
}
