package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HafezLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = HoneyGold,
    onSecondary = OnHoneyGold,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = OnHoneyContainer,
    tertiary = CoralJoy,
    onTertiary = OnCoralJoy,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = OnCoralContainer,
    background = CreamBackground,
    onBackground = DeepTealText,
    surface = CreamSurface,
    onSurface = SlateBodyText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = DeepTealText,
    outline = SoftTealOutline,
    error = RoseRecord,
    errorContainer = RoseContainer,
    onErrorContainer = RoseRecord
)

private val HafezDarkColors = darkColorScheme(
    primary = NightPrimary,
    onPrimary = OnNightPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = OnNightPrimaryContainer,
    secondary = NightGold,
    onSecondary = OnNightGold,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = OnNightGoldContainer,
    tertiary = NightCoral,
    onTertiary = OnNightGold,
    tertiaryContainer = NightGoldContainer,
    onTertiaryContainer = NightGold,
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightSubText,
    outline = NightOutline,
    error = RoseRecord,
    errorContainer = RoseContainer,
    onErrorContainer = RoseRecord
)

private val HafezShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HafezKoochoolooTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HafezDarkColors else HafezLightColors
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HafezTypography,
            shapes = HafezShapes,
            content = content
        )
    }
}
