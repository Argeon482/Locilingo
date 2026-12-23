package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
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
        masculineAccent = MasculineAccentLoft,
        masculineContainer = MasculineContainerLoft,
        masculineOnContainer = MasculineOnContainerLoft,
        feminineAccent = FeminineAccentLoft,
        feminineContainer = FeminineContainerLoft,
        feminineOnContainer = FeminineOnContainerLoft,
        masteredAccent = MasteredEmerald,
        streakAccent = StreakAmber,
        fuzzyAccent = FuzzyAmber
    )
}

private val LoftArchitecturalColorScheme = darkColorScheme(
    primary = OakPrimary,
    onPrimary = OnOakPrimary,
    primaryContainer = OakContainer,
    onPrimaryContainer = OnOakContainer,
    secondary = SageSecondary,
    onSecondary = OnSageSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = BrassTertiary,
    onTertiary = OnBrassTertiary,
    tertiaryContainer = BrassContainer,
    onTertiaryContainer = OnBrassContainer,
    background = DeepSlateBackground,
    onBackground = WarmIvoryOnDark,
    surface = SmokedSlateSurface,
    onSurface = WarmIvoryOnDark,
    surfaceVariant = SmokedSlateContainer,
    onSurfaceVariant = WarmMistOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0B0D10),
    surfaceContainerLow = SmokedSlateContainerLow,
    surfaceContainer = SmokedSlateContainer,
    surfaceContainerHigh = SmokedSlateContainerHigh,
    outline = ArchitecturalOutline,
    outlineVariant = ArchitecturalOutlineVariant,
    inverseSurface = Color(0xFFEDE8E0),
    inverseOnSurface = Color(0xFF14181C)
)

private val LociShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LociLingoTheme(
    content: @Composable () -> Unit
) {
    val genderColors = LociGenderColors(
        masculineAccent = MasculineAccentLoft,
        masculineContainer = MasculineContainerLoft,
        masculineOnContainer = MasculineOnContainerLoft,
        feminineAccent = FeminineAccentLoft,
        feminineContainer = FeminineContainerLoft,
        feminineOnContainer = FeminineOnContainerLoft,
        masteredAccent = MasteredEmerald,
        streakAccent = StreakAmber,
        fuzzyAccent = FuzzyAmber
    )

    CompositionLocalProvider(LocalLociGenderColors provides genderColors) {
        MaterialTheme(
            colorScheme = LoftArchitecturalColorScheme,
            typography = Typography,
            shapes = LociShapes,
            content = content
        )
    }
}
