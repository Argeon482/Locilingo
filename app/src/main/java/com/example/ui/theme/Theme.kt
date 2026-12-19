package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LociGenderColors(
    val masculineAccent: Color,
    val masculineContainer: Color,
    val masculineOnContainer: Color,
    val feminineAccent: Color,
    val feminineContainer: Color,
    val feminineOnContainer: Color,
    val masteredAccent: Color,
    val streakAccent: Color,
    val fuzzyAccent: Color
)

val LocalLociGenderColors = staticCompositionLocalOf {
    LociGenderColors(
        masculineAccent = MasculineAccentLight,
        masculineContainer = MasculineContainerLight,
        masculineOnContainer = MasculineOnContainerLight,
        feminineAccent = FeminineAccentLight,
        feminineContainer = FeminineContainerLight,
        feminineOnContainer = FeminineOnContainerLight,
        masteredAccent = MasteredEmerald,
        streakAccent = StreakAmber,
        fuzzyAccent = FuzzyAmber
    )
}

private val LociLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = OliveSecondary,
    onSecondary = OnOlive,
    secondaryContainer = OliveContainer,
    onSecondaryContainer = OnOliveContainer,
    tertiary = OchreTertiary,
    onTertiary = OnOchre,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OnOchreContainer,
    background = WarmCreamBackground,
    onBackground = EspressoOnBackground,
    surface = WarmCardSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WalnutOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = WarmCardSurface,
    surfaceContainer = WarmParchmentSurface,
    surfaceContainerHigh = Color(0xFFEDE2D3),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val LociDarkColorScheme = darkColorScheme(
    primary = TerracottaDarkPrimary,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = OnTerracottaDarkContainer,
    secondary = OliveDarkSecondary,
    onSecondary = OnOliveDark,
    secondaryContainer = OliveDarkContainer,
    onSecondaryContainer = OnOliveDarkContainer,
    tertiary = OchreDarkTertiary,
    onTertiary = OnOchreDark,
    tertiaryContainer = OchreDarkContainer,
    onTertiaryContainer = OnOchreDarkContainer,
    background = EspressoDarkBackground,
    onBackground = CreamOnDarkBackground,
    surface = EspressoDarkSurface,
    onSurface = CreamOnDarkBackground,
    surfaceVariant = EspressoDarkSurfaceVariant,
    onSurfaceVariant = SandOnDarkSurfaceVariant,
    surfaceContainerLowest = Color(0xFF140E0B),
    surfaceContainerLow = EspressoDarkSurface,
    surfaceContainer = Color(0xFF2B211B),
    surfaceContainerHigh = EspressoDarkSurfaceVariant,
    outline = EspressoDarkOutline,
    outlineVariant = Color(0xFF44362E)
)

private val LociShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LociLingoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LociDarkColorScheme else LociLightColorScheme
    val genderColors = if (darkTheme) {
        LociGenderColors(
            masculineAccent = MasculineAccentDark,
            masculineContainer = MasculineContainerDark,
            masculineOnContainer = MasculineOnContainerDark,
            feminineAccent = FeminineAccentDark,
            feminineContainer = FeminineContainerDark,
            feminineOnContainer = FeminineOnContainerDark,
            masteredAccent = OliveDarkSecondary,
            streakAccent = OchreDarkTertiary,
            fuzzyAccent = Color(0xFFF09D4D)
        )
    } else {
        LociGenderColors(
            masculineAccent = MasculineAccentLight,
            masculineContainer = MasculineContainerLight,
            masculineOnContainer = MasculineOnContainerLight,
            feminineAccent = FeminineAccentLight,
            feminineContainer = FeminineContainerLight,
            feminineOnContainer = FeminineOnContainerLight,
            masteredAccent = MasteredEmerald,
            streakAccent = StreakAmber,
            fuzzyAccent = FuzzyAmber
        )
    }

    CompositionLocalProvider(LocalLociGenderColors provides genderColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = LociShapes,
            content = content
        )
    }
}
