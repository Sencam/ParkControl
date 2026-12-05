package com.example.parkcontrol.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ParkControlColors(
    val screenBackground: Color,
    val outerBackground: Color,
    val primaryGreen: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textPlaceholder: Color,
    val fieldBackground: Color,
    val fieldBorder: Color,
    val buttonPrimaryText: Color,
    val buttonSecondaryBackground: Color,
    val buttonSecondaryText: Color,
    val buttonSecondaryBorder: Color,
    val divider: Color,
    val cardAvailableBackground: Color,
    val cardAvailableBorder: Color,
    val cardAvailableText: Color,
    val cardOccupiedBackground: Color,
    val cardOccupiedBorder: Color,
    val cardOccupiedText: Color,
    val cardOccupiedDot: Color,
    val warningBackground: Color,
    val warningText: Color,
    val warningDot: Color,
    val redLegend: Color,
    val segmentedContainer: Color
)

val LightParkControlColors = ParkControlColors(
    screenBackground = LightScreenBackground,
    outerBackground = LightOuterBackground,
    primaryGreen = LightPrimaryGreen,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textPlaceholder = LightPlaceholder,
    fieldBackground = LightFieldBackground,
    fieldBorder = LightFieldBorder,
    buttonPrimaryText = LightButtonPrimaryText,
    buttonSecondaryBackground = LightButtonSecondaryBackground,
    buttonSecondaryText = LightButtonSecondaryText,
    buttonSecondaryBorder = LightButtonSecondaryBorder,
    divider = LightDivider,
    cardAvailableBackground = LightCardAvailableBackground,
    cardAvailableBorder = LightCardAvailableBorder,
    cardAvailableText = LightCardAvailableText,
    cardOccupiedBackground = LightCardOccupiedBackground,
    cardOccupiedBorder = LightCardOccupiedBorder,
    cardOccupiedText = LightCardOccupiedText,
    cardOccupiedDot = LightCardOccupiedDot,
    warningBackground = LightWarningBackground,
    warningText = LightWarningText,
    warningDot = LightWarningDot,
    redLegend = LightRedLegend,
    segmentedContainer = LightSegmentedContainer
)

val DarkParkControlColors = ParkControlColors(
    screenBackground = DarkScreenBackground,
    outerBackground = DarkOuterBackground,
    primaryGreen = DarkPrimaryGreen,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textPlaceholder = DarkPlaceholder,
    fieldBackground = DarkFieldBackground,
    fieldBorder = DarkFieldBorder,
    buttonPrimaryText = DarkButtonPrimaryText,
    buttonSecondaryBackground = DarkButtonSecondaryBackground,
    buttonSecondaryText = DarkButtonSecondaryText,
    buttonSecondaryBorder = DarkButtonSecondaryBorder,
    divider = DarkDivider,
    cardAvailableBackground = DarkCardAvailableBackground,
    cardAvailableBorder = DarkCardAvailableBorder,
    cardAvailableText = DarkCardAvailableText,
    cardOccupiedBackground = DarkCardOccupiedBackground,
    cardOccupiedBorder = DarkCardOccupiedBorder,
    cardOccupiedText = DarkCardOccupiedText,
    cardOccupiedDot = DarkCardOccupiedDot,
    warningBackground = DarkWarningBackground,
    warningText = DarkWarningText,
    warningDot = DarkWarningDot,
    redLegend = DarkRedLegend,
    segmentedContainer = DarkSegmentedContainer
)

val LocalParkControlColors = staticCompositionLocalOf { LightParkControlColors }

object ParkControlTheme {
    val colors: ParkControlColors
        @Composable
        @ReadOnlyComposable
        get() = LocalParkControlColors.current
}

@Composable
fun ParkControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) DarkParkControlColors else LightParkControlColors

    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            background = customColors.screenBackground,
            surface = customColors.screenBackground,
            primary = customColors.primaryGreen,
            onPrimary = customColors.buttonPrimaryText,
            onBackground = customColors.textPrimary,
            onSurface = customColors.textPrimary
        )
    } else {
        lightColorScheme(
            background = customColors.screenBackground,
            surface = customColors.screenBackground,
            primary = customColors.primaryGreen,
            onPrimary = customColors.buttonPrimaryText,
            onBackground = customColors.textPrimary,
            onSurface = customColors.textPrimary
        )
    }

    CompositionLocalProvider(LocalParkControlColors provides customColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
