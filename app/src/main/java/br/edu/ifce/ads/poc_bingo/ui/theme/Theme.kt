package br.edu.ifce.ads.poc_bingo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GrinchColorScheme = darkColorScheme(
    primary = GrinchGreen,
    onPrimary = DarkGreen,

    secondary = ChristmasRed,
    onSecondary = SnowWhite,

    tertiary = ChristmasGold,
    onTertiary = DarkGreen,

    background = DarkGreen,
    onBackground = Cream,

    surface = ForestGreen,
    onSurface = Cream,

    surfaceVariant = ForestGreen,
    onSurfaceVariant = SoftGreen,

    outline = ChristmasGold,
    error = ChristmasRed
)

@Composable
fun PocbingoTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GrinchColorScheme,
        typography = Typography,
        content = content
    )
}