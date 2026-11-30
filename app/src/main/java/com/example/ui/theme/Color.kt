package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.domain.AccentOption
import com.example.domain.ThemePalette

@Immutable
data class SabeelColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val gold: Color,
    val goldSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val isDark: Boolean
)

private data class BaseThemeTokens(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val gold: Color
)

private fun resolveBaseTokens(palette: ThemePalette, dark: Boolean): BaseThemeTokens = when (palette) {
    ThemePalette.EMERALD -> if (!dark) {
        BaseThemeTokens(
            bg = Color(0xFFF6F3EC),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFEFEBE1),
            text = Color(0xFF14231D),
            gold = Color(0xFFB58B2E)
        )
    } else {
        BaseThemeTokens(
            bg = Color(0xFF0B1613),
            surface = Color(0xFF12211C),
            surface2 = Color(0xFF182B24),
            text = Color(0xFFF2EEE3),
            gold = Color(0xFFD8B66B)
        )
    }

    ThemePalette.IVORY -> if (!dark) {
        BaseThemeTokens(
            bg = Color(0xFFFAF9F5),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFF2F0E8),
            text = Color(0xFF1C1D1B),
            gold = Color(0xFFA8832A)
        )
    } else {
        BaseThemeTokens(
            bg = Color(0xFF141413),
            surface = Color(0xFF1D1D1B),
            surface2 = Color(0xFF262623),
            text = Color(0xFFF4F2EC),
            gold = Color(0xFFD6B56E)
        )
    }

    ThemePalette.MIDNIGHT -> if (!dark) {
        BaseThemeTokens(
            bg = Color(0xFFF1F4F8),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFE5EAF2),
            text = Color(0xFF111C2D),
            gold = Color(0xFFB58B2E)
        )
    } else {
        BaseThemeTokens(
            bg = Color(0xFF0A101A),
            surface = Color(0xFF121B29),
            surface2 = Color(0xFF1A2538),
            text = Color(0xFFEDF1F7),
            gold = Color(0xFFD8B66B)
        )
    }

    ThemePalette.SAND -> if (!dark) {
        BaseThemeTokens(
            bg = Color(0xFFF5EFE4),
            surface = Color(0xFFFDFBF7),
            surface2 = Color(0xFFECE2D0),
            text = Color(0xFF261E16),
            gold = Color(0xFFA67C24)
        )
    } else {
        BaseThemeTokens(
            bg = Color(0xFF17130E),
            surface = Color(0xFF221C15),
            surface2 = Color(0xFF2D251C),
            text = Color(0xFFF5EDE2),
            gold = Color(0xFFDAB66A)
        )
    }

    ThemePalette.ROSE -> if (!dark) {
        BaseThemeTokens(
            bg = Color(0xFFF8F2F3),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFF0E5E7),
            text = Color(0xFF28181C),
            gold = Color(0xFFB38632)
        )
    } else {
        BaseThemeTokens(
            bg = Color(0xFF181013),
            surface = Color(0xFF23171B),
            surface2 = Color(0xFF2F1F25),
            text = Color(0xFFF6ECEF),
            gold = Color(0xFFD8B36A)
        )
    }
}

private fun resolveAccent(accent: AccentOption, dark: Boolean): Pair<Color, Color> = when (accent) {
    AccentOption.EMERALD -> if (!dark) Color(0xFF0F5C47) to Color(0xFFFFFFFF) else Color(0xFF3FB68B) to Color(0xFF072118)
    AccentOption.GOLD -> if (!dark) Color(0xFF9C721D) to Color(0xFFFFFFFF) else Color(0xFFD8B66B) to Color(0xFF241A05)
    AccentOption.SAPPHIRE -> if (!dark) Color(0xFF1D4E89) to Color(0xFFFFFFFF) else Color(0xFF68A7E8) to Color(0xFF0A1D33)
    AccentOption.TERRACOTTA -> if (!dark) Color(0xFFA34828) to Color(0xFFFFFFFF) else Color(0xFFE08B6C) to Color(0xFF2B1107)
    AccentOption.PLUM -> if (!dark) Color(0xFF6E3562) to Color(0xFFFFFFFF) else Color(0xFFC98ABD) to Color(0xFF230E1F)
}

fun buildSabeelColors(
    palette: ThemePalette,
    accentOption: AccentOption,
    dark: Boolean
): SabeelColors {
    val base = resolveBaseTokens(palette, dark)
    val (accent, onAccent) = resolveAccent(accentOption, dark)
    val danger = if (!dark) Color(0xFFB43B3B) else Color(0xFFE57A7A)
    val warning = if (!dark) Color(0xFF9A6717) else Color(0xFFE0B45A)

    return SabeelColors(
        bg = base.bg,
        surface = base.surface,
        surface2 = base.surface2,
        text = base.text,
        text2 = base.text.copy(alpha = 0.62f),
        text3 = base.text.copy(alpha = 0.40f),
        line = base.text.copy(alpha = if (dark) 0.08f else 0.075f),
        accent = accent,
        onAccent = onAccent,
        accentSoft = accent.copy(alpha = if (dark) 0.16f else 0.11f),
        gold = base.gold,
        goldSoft = base.gold.copy(alpha = if (dark) 0.18f else 0.13f),
        danger = danger,
        dangerSoft = danger.copy(alpha = if (dark) 0.18f else 0.11f),
        warning = warning,
        warningSoft = warning.copy(alpha = if (dark) 0.18f else 0.12f),
        isDark = dark
    )
}
