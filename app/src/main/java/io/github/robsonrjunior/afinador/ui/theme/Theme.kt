package io.github.robsonrjunior.afinador.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColors = darkColorScheme(
    primary = InTuneGreen,
    onPrimary = RosewoodDark,
    secondary = Spruce,
    onSecondary = RosewoodDark,
    secondaryContainer = Spruce,
    onSecondaryContainer = RosewoodDark,
    background = Rosewood,
    onBackground = Ivory,
    surface = Rosewood,
    onSurface = Ivory,
    surfaceContainer = RosewoodLight,
    surfaceVariant = RosewoodLight,
    onSurfaceVariant = DustyPink,
    outline = DustyPink,
    error = ErrorCoral,
    onError = RosewoodDark,
)

@Composable
fun AfinadorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, typography = Typography, content = content)
}
