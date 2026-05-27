package cat.copernic.easytraza.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = lightColorScheme(
    primary = BrownMedium,
    onPrimary = Color.White,
    primaryContainer = BrownDark,
    onPrimaryContainer = Color.White,

    secondary = BrownLight,
    onSecondary = Color.White,

    background = BgLight,
    onBackground = BrownDark,

    surface = Color.White,
    onSurface = BrownDark,

    error = DangerRed,
    onError = Color.White
)

@Composable
fun EasytrazaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        shapes = EasyShapes,
        content = content
    )
}

