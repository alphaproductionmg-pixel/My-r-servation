package mg.alphaproduction.mreservation.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * Chartre « tropical » validée sur maquette :
 *   crème · bleu océan · turquoise · corail · sable
 */
object Palette {
    val OceanBlue = Color(0xFF0B4F6C)
    val Turquoise = Color(0xFF1A939B)
    val Coral = Color(0xFFF26B5B)
    val Sand = Color(0xFFF4C95D)
    val Cream = Color(0xFFFFF8F0)
    val CreamCard = Color(0xFFFFFDF9)
    val GreenArrival = Color(0xFF2E7D32)
    val GreenArrivalBg = Color(0xFFD9F2DC)
    val OrangeDeparture = Color(0xFFE65100)
    val OrangeDepartureBg = Color(0xFFFFE3CC)
    val GreyMuted = Color(0xFF8A8178)
}

private val LightColors = lightColorScheme(
    primary = Palette.OceanBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E7EF),
    onPrimaryContainer = Palette.OceanBlue,
    secondary = Palette.Turquoise,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF0EF),
    onSecondaryContainer = Color(0xFF0B4F6C),
    tertiary = Palette.Coral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDAD2),
    onTertiaryContainer = Color(0xFF7A2E22),
    background = Palette.Cream,
    onBackground = Color(0xFF1C1B1B),
    surface = Palette.CreamCard,
    onSurface = Color(0xFF1C1B1B),
    surfaceVariant = Color(0xFFF3E9DC),
    onSurfaceVariant = Color(0xFF54443A),
    outline = Color(0xFF857365),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD3E8),
    onPrimary = Color(0xFF00344A),
    primaryContainer = Color(0xFF0B4F6C),
    onPrimaryContainer = Color(0xFFD3E7EF),
    secondary = Color(0xFF7FD8D6),
    onSecondary = Color(0xFF003A3A),
    secondaryContainer = Color(0xFF0B4F6C),
    onSecondaryContainer = Color(0xFFCFF0EF),
    tertiary = Color(0xFFFFB4A8),
    onTertiary = Color(0xFF5C160C),
    background = Color(0xFF12181C),
    onBackground = Color(0xFFECE1D6),
    surface = Color(0xFF171E22),
    onSurface = Color(0xFFECE1D6),
    surfaceVariant = Color(0xFF3A3430),
    onSurfaceVariant = Color(0xFFD6C4B4),
    outline = Color(0xFF9E8D7F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        content = content
    )
}
