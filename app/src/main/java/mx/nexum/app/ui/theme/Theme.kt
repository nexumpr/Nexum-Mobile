package mx.nexum.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SkeuomorphicColorScheme = darkColorScheme(
    primary = HifiCyan,
    onPrimary = TitaniumBackground,
    primaryContainer = HifiCyan.copy(alpha = 0.25f),
    onPrimaryContainer = HifiCyan,
    secondary = HifiAmber,
    onSecondary = TitaniumBackground,
    secondaryContainer = HifiAmber.copy(alpha = 0.25f),
    onSecondaryContainer = HifiAmber,
    tertiary = HifiGreen,
    onTertiary = TitaniumBackground,
    outline = Color(0xFF2C434C),
    outlineVariant = Color(0xFF223941),
    background = TitaniumBackground,
    onBackground = TextPrimary,
    surface = MetallicSurface,
    onSurface = TextPrimary,
    surfaceVariant = MetallicCard,
    onSurfaceVariant = TextSecondary,
    error = NeonError,
    onError = TextPrimary
)

private val AeroLightColorScheme = lightColorScheme(
    primary = AeroCyanDark,
    onPrimary = Color.White,
    primaryContainer = AeroCyanDark.copy(alpha = 0.15f),
    onPrimaryContainer = AeroCyanDark,
    secondary = AeroPurpleDark,
    onSecondary = Color.White,
    secondaryContainer = AeroPurpleDark.copy(alpha = 0.15f),
    onSecondaryContainer = AeroPurpleDark,
    tertiary = LightGreenPositive,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightGlassCard,
    onSurfaceVariant = TextSecondaryLight,
    error = LightDanger,
    onError = Color.White,
    outline = Color(0xFFD6DDD8),
    outlineVariant = Color(0xFFE7EBE7),
    surfaceContainer = LightGlassCard,
    surfaceContainerHigh = LightSurface
)

val NexumShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NexumTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SkeuomorphicColorScheme else AeroLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NexumShapes,
        content = content
    )
}

val MaterialTheme.neonMagenta: Color
    @Composable get() = if (colorScheme.background.red < 0.1f) HifiMagenta else AeroMagentaDark
