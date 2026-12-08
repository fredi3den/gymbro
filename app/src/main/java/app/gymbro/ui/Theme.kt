package app.gymbro.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gymbro.R

// Brand palette
val Cream = Color(0xFFF7F5F0)
val Flame = Color(0xFFFF6B35)
val FlameSoft = Color(0xFFFFE4D9)
val Teal = Color(0xFF2EC4B6)
val TealSoft = Color(0xFFD9F5F2)
val Sunny = Color(0xFFFFD23F)
val SunnySoft = Color(0xFFFFF5CC)
val Lavender = Color(0xFF9B87F5)
val LavenderSoft = Color(0xFFECE8FE)
val Sky = Color(0xFF60A5FA)
val Ink = Color(0xFF22252B)
val InkSoft = Color(0xFF868A93)
val Line = Color(0xFFECE9E3)

private val Colors = lightColorScheme(
    primary = Flame,
    onPrimary = Color.White,
    primaryContainer = FlameSoft,
    onPrimaryContainer = Color(0xFF7A2A0C),
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = TealSoft,
    onSecondaryContainer = Color(0xFF0E4A44),
    tertiary = Sunny,
    onTertiary = Ink,
    tertiaryContainer = SunnySoft,
    onTertiaryContainer = Color(0xFF5A4A00),
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF3EEE8),
    onSurfaceVariant = InkSoft,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFF3EEE8),
    outline = Color(0xFFD9D0C7),
    outlineVariant = Line,
    error = Color(0xFFE5484D),
    onError = Color.White,
    errorContainer = Color(0xFFFFE1E1),
    onErrorContainer = Color(0xFF7A1616),
    inverseSurface = Ink,
    inverseOnSurface = Cream,
    inversePrimary = Color(0xFFFFB3AE),
)

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black),
)

private fun TextStyle.nunito(weight: FontWeight, size: Int? = null, line: Int? = null) = copy(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size?.sp ?: fontSize,
    lineHeight = line?.sp ?: lineHeight,
    letterSpacing = 0.sp,
)

private val Base = Typography()
private val AppTypography = Typography(
    displayLarge = Base.displayLarge.nunito(FontWeight.Black),
    displayMedium = Base.displayMedium.nunito(FontWeight.Black),
    displaySmall = Base.displaySmall.nunito(FontWeight.Black),
    headlineLarge = Base.headlineLarge.nunito(FontWeight.Black, 32, 38),
    headlineMedium = Base.headlineMedium.nunito(FontWeight.ExtraBold, 28, 34),
    headlineSmall = Base.headlineSmall.nunito(FontWeight.ExtraBold, 24, 30),
    titleLarge = Base.titleLarge.nunito(FontWeight.ExtraBold, 20, 26),
    titleMedium = Base.titleMedium.nunito(FontWeight.ExtraBold, 16, 22),
    titleSmall = Base.titleSmall.nunito(FontWeight.Bold, 14, 20),
    bodyLarge = Base.bodyLarge.nunito(FontWeight.SemiBold),
    bodyMedium = Base.bodyMedium.nunito(FontWeight.SemiBold),
    bodySmall = Base.bodySmall.nunito(FontWeight.SemiBold),
    labelLarge = Base.labelLarge.nunito(FontWeight.ExtraBold),
    labelMedium = Base.labelMedium.nunito(FontWeight.Bold),
    labelSmall = Base.labelSmall.nunito(FontWeight.Bold),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Playful light theme: warm cream base with flame orange, teal and sunny yellow accents. */
@Composable
fun GymTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography, shapes = AppShapes, content = content)
}
