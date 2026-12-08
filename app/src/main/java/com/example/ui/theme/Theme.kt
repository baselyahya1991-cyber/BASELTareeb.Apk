package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BaselDarkColorScheme = darkColorScheme(
    primary = ChampagneGold400,
    onPrimary = RoyalNavy950,
    primaryContainer = RoyalNavy700,
    onPrimaryContainer = ChampagneGold100,
    secondary = RoyalNavy600,
    onSecondary = PearlWhite,
    secondaryContainer = RoyalNavy800,
    onSecondaryContainer = CloudTextPrimary,
    tertiary = ChampagneGold300,
    onTertiary = RoyalNavy950,
    background = RoyalNavy950,
    onBackground = CloudTextPrimary,
    surface = RoyalNavy900,
    onSurface = CloudTextPrimary,
    surfaceVariant = RoyalNavy800,
    onSurfaceVariant = CloudTextSecondary,
    outline = SlateBorderDark,
    error = ErrorCrimson,
    onError = PearlWhite
)

private val BaselLightColorScheme = lightColorScheme(
    primary = RoyalNavy900,
    onPrimary = PearlWhite,
    primaryContainer = AlabasterContainer,
    onPrimaryContainer = RoyalNavy900,
    secondary = ChampagneGold700,
    onSecondary = PearlWhite,
    secondaryContainer = ChampagneGold100,
    onSecondaryContainer = RoyalNavy900,
    tertiary = RoyalNavy600,
    onTertiary = PearlWhite,
    background = AlabasterSurface,
    onBackground = InkPrimary,
    surface = AlabasterCard,
    onSurface = InkPrimary,
    surfaceVariant = AlabasterContainer,
    onSurfaceVariant = InkSecondary,
    outline = SlateBorderLight,
    error = ErrorCrimson,
    onError = PearlWhite
)

// Samsung One UI inspired soft generous corners
val BaselShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class ThemeAppearance {
    SYSTEM,
    DARK,
    LIGHT
}

@Composable
fun BaselArabicTheme(
    appearance: ThemeAppearance = ThemeAppearance.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (appearance) {
        ThemeAppearance.SYSTEM -> isSystemInDarkTheme()
        ThemeAppearance.DARK -> true
        ThemeAppearance.LIGHT -> false
    }
    val colorScheme = if (isDark) BaselDarkColorScheme else BaselLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BaselTypography,
        shapes = BaselShapes,
        content = content
    )
}
