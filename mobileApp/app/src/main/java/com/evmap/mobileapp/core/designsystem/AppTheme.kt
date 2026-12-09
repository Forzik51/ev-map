package core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Paleta kolorów motywu wieczornego używanego w interfejsie aplikacji. */
object EveningColors {
    val Background = Color(0xFF211B29)
    val Surface = Color(0xFF2D2436)
    val Raised = Color(0xFF362B40)
    val Soft = Color(0xFF45334E)
    val Lavender = Color(0xFFC2A6CE)
    val Rose = Color(0xFFF37E9B)
    val Text = Color(0xFFF5F0F7)
    val Muted = Color(0xFFCFC3D3)
    val Outline = Color(0xFF89778F)
    val Divider = Color(0xFF66556F)
    val Error = Color(0xFFFFB5C2)
    val ErrorContainer = Color(0xFF4A2637)
}

private val EveningColorScheme = darkColorScheme(
    primary = EveningColors.Lavender, onPrimary = EveningColors.Background,
    primaryContainer = EveningColors.Soft, onPrimaryContainer = EveningColors.Text,
    secondary = EveningColors.Rose, onSecondary = EveningColors.Background,
    secondaryContainer = EveningColors.Soft, onSecondaryContainer = EveningColors.Lavender,
    tertiary = EveningColors.Lavender,
    background = EveningColors.Background, onBackground = EveningColors.Text,
    surface = EveningColors.Background, onSurface = EveningColors.Text,
    surfaceVariant = EveningColors.Surface, onSurfaceVariant = EveningColors.Muted,
    surfaceContainerLowest = EveningColors.Background,
    surfaceContainerLow = EveningColors.Surface, surfaceContainer = EveningColors.Surface,
    surfaceContainerHigh = EveningColors.Raised, surfaceContainerHighest = EveningColors.Soft,
    surfaceTint = Color.Transparent, outline = EveningColors.Outline,
    outlineVariant = EveningColors.Divider, error = EveningColors.Error,
    onError = EveningColors.Background, errorContainer = EveningColors.ErrorContainer,
    onErrorContainer = EveningColors.Error, inverseSurface = EveningColors.Text,
    inverseOnSurface = EveningColors.Background,
)

/** Stosuje paletę, typografię i kształty aplikacji do zawartości Compose. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EveningColorScheme, typography = Typography, shapes = Shapes, content = content)
}
