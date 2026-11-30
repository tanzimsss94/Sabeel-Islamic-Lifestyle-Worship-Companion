package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.domain.AccentOption
import com.example.domain.AppLanguage
import com.example.domain.I18n
import com.example.domain.SabeelStrings
import com.example.domain.ThemeMode
import com.example.domain.ThemePalette

val LocalSabeelColors = staticCompositionLocalOf {
    buildSabeelColors(ThemePalette.EMERALD, AccentOption.EMERALD, dark = false)
}

val LocalSabeelStrings = staticCompositionLocalOf<SabeelStrings> { I18n.bn }

val LocalSabeelLanguage = staticCompositionLocalOf { AppLanguage.BN }

val LocalReducedMotion = staticCompositionLocalOf { false }

private val SabeelShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SabeelTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themePalette: ThemePalette = ThemePalette.EMERALD,
    accentOption: AccentOption = AccentOption.EMERALD,
    language: AppLanguage = AppLanguage.BN,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val sabeelColors = buildSabeelColors(themePalette, accentOption, dark)
    val strings = I18n.stringsFor(language)
    val typography = sabeelTypography(language)

    val m3Scheme = if (dark) {
        darkColorScheme(
            primary = sabeelColors.accent,
            onPrimary = sabeelColors.onAccent,
            primaryContainer = sabeelColors.accentSoft,
            onPrimaryContainer = sabeelColors.accent,
            secondary = sabeelColors.gold,
            onSecondary = sabeelColors.bg,
            secondaryContainer = sabeelColors.goldSoft,
            onSecondaryContainer = sabeelColors.gold,
            background = sabeelColors.bg,
            onBackground = sabeelColors.text,
            surface = sabeelColors.surface,
            onSurface = sabeelColors.text,
            surfaceVariant = sabeelColors.surface2,
            onSurfaceVariant = sabeelColors.text2,
            outline = sabeelColors.line,
            outlineVariant = sabeelColors.line,
            error = sabeelColors.danger,
            errorContainer = sabeelColors.dangerSoft
        )
    } else {
        lightColorScheme(
            primary = sabeelColors.accent,
            onPrimary = sabeelColors.onAccent,
            primaryContainer = sabeelColors.accentSoft,
            onPrimaryContainer = sabeelColors.accent,
            secondary = sabeelColors.gold,
            onSecondary = sabeelColors.surface,
            secondaryContainer = sabeelColors.goldSoft,
            onSecondaryContainer = sabeelColors.gold,
            background = sabeelColors.bg,
            onBackground = sabeelColors.text,
            surface = sabeelColors.surface,
            onSurface = sabeelColors.text,
            surfaceVariant = sabeelColors.surface2,
            onSurfaceVariant = sabeelColors.text2,
            outline = sabeelColors.line,
            outlineVariant = sabeelColors.line,
            error = sabeelColors.danger,
            errorContainer = sabeelColors.dangerSoft
        )
    }

    CompositionLocalProvider(
        LocalSabeelColors provides sabeelColors,
        LocalSabeelStrings provides strings,
        LocalSabeelLanguage provides language,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            shapes = SabeelShapes,
            content = content
        )
    }
}
