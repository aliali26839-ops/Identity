package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class AppVisualStyle(
    val isDark: Boolean = false,
    val themePalette: AppThemePalette = AppThemePalette.EMERALD,
    val barAccentPalette: BarAndValueAccentPalette = BarAndValueAccentPalette.MATCH_THEME_GOLD,
    val primaryDeep: Color = EmeraldDeep,
    val primaryMid: Color = EmeraldMid,
    val primaryBright: Color = EmeraldBright,
    val highlightAccent: Color = MintHighlight,
    val bgStart: Color = BgLightStart,
    val bgEnd: Color = BgLightEnd,
    val cardSurface: Color = Color(0xEBFFFFFF),
    val cardBorder: Color = Color(0xFFFFFFFF),
    val surfaceModal: Color = Color.White,
    val ink: Color = InkLight,
    val muted: Color = MutedLight,
    val barGradientStart: Color = EmeraldMid,
    val barGradientEnd: Color = EmeraldBright,
    val valueLight: Color = GoldLight,
    val valueDark: Color = GoldDark,
    val valueInk: Color = GoldInk
)

val LocalAppVisualStyle = staticCompositionLocalOf { AppVisualStyle() }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themePalette: AppThemePalette = AppThemePalette.EMERALD,
    barAccentPalette: BarAndValueAccentPalette = BarAndValueAccentPalette.MATCH_THEME_GOLD,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Give Light Mode (الوضع النهاري) its own distinct, bright, luminous bar & surface appearance
    // while Dark Mode (الوضع الليلي) has a deep, rich night appearance.
    val baseBarStart = if (barAccentPalette.useThemeForBars) {
        themePalette.primaryDeep
    } else {
        barAccentPalette.barStart
    }
    val baseBarEnd = if (barAccentPalette.useThemeForBars) {
        themePalette.primaryMid
    } else {
        barAccentPalette.barEnd
    }

    val effectiveBarStart = if (darkTheme) {
        lerp(baseBarStart, Color.Black, 0.22f)
    } else {
        if (barAccentPalette.useThemeForBars) {
            themePalette.primaryMid
        } else {
            lerp(baseBarStart, themePalette.primaryBright, 0.25f)
        }
    }

    val effectiveBarEnd = if (darkTheme) {
        baseBarEnd
    } else {
        if (barAccentPalette.useThemeForBars) {
            themePalette.primaryBright
        } else {
            lerp(baseBarEnd, Color.White, 0.14f)
        }
    }

    val cardSurface = if (darkTheme) {
        lerp(themePalette.surfaceDark, Color.Black, 0.15f).copy(alpha = 0.86f)
    } else {
        lerp(Color.White, themePalette.bgLightStart, 0.35f).copy(alpha = 0.92f)
    }

    val cardBorder = if (darkTheme) {
        themePalette.highlightDark.copy(alpha = 0.22f)
    } else {
        themePalette.primaryBright.copy(alpha = 0.32f)
    }

    val visualStyle = AppVisualStyle(
        isDark = darkTheme,
        themePalette = themePalette,
        barAccentPalette = barAccentPalette,
        primaryDeep = themePalette.primaryDeep,
        primaryMid = themePalette.primaryMid,
        primaryBright = themePalette.primaryBright,
        highlightAccent = themePalette.highlightDark,
        bgStart = if (darkTheme) themePalette.bgDarkStart else themePalette.bgLightStart,
        bgEnd = if (darkTheme) themePalette.bgDarkEnd else themePalette.bgLightEnd,
        cardSurface = cardSurface,
        cardBorder = cardBorder,
        surfaceModal = if (darkTheme) themePalette.surfaceDark else Color.White,
        ink = if (darkTheme) themePalette.inkDark else themePalette.inkLight,
        muted = if (darkTheme) themePalette.mutedDark else themePalette.mutedLight,
        barGradientStart = effectiveBarStart,
        barGradientEnd = effectiveBarEnd,
        valueLight = barAccentPalette.valueLight,
        valueDark = barAccentPalette.valueDark,
        valueInk = barAccentPalette.valueInk
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = themePalette.highlightDark,
            onPrimary = themePalette.inkLight,
            primaryContainer = effectiveBarEnd,
            onPrimaryContainer = Color.White,
            secondary = barAccentPalette.valueDark,
            onSecondary = barAccentPalette.valueInk,
            secondaryContainer = barAccentPalette.valueLight,
            onSecondaryContainer = barAccentPalette.valueInk,
            tertiary = themePalette.primaryBright,
            background = themePalette.bgDarkStart,
            onBackground = themePalette.inkDark,
            surface = themePalette.surfaceDark,
            onSurface = themePalette.inkDark,
            surfaceVariant = effectiveBarStart,
            onSurfaceVariant = themePalette.mutedDark,
            error = Color(0xFFFF6B6B)
        )
    } else {
        lightColorScheme(
            primary = themePalette.primaryMid,
            onPrimary = Color.White,
            primaryContainer = effectiveBarEnd,
            onPrimaryContainer = Color.White,
            secondary = barAccentPalette.valueDark,
            onSecondary = barAccentPalette.valueInk,
            secondaryContainer = barAccentPalette.valueLight,
            onSecondaryContainer = barAccentPalette.valueInk,
            tertiary = themePalette.primaryBright,
            background = themePalette.bgLightStart,
            onBackground = themePalette.inkLight,
            surface = Color.White,
            onSurface = themePalette.inkLight,
            surfaceVariant = themePalette.bgLightEnd,
            onSurfaceVariant = themePalette.mutedLight,
            error = DangerRed
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAppVisualStyle provides visualStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
