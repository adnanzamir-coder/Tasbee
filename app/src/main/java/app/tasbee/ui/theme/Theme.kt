package app.tasbee.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import app.tasbee.R

/** Amiri Quran (SIL Open Font License) renders the Uthmani script and its marks correctly. */
val ArabicFont = FontFamily(Font(R.font.amiri_quran))

val Gold = Color(0xFFC9A227)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E6B50),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7EFD6),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF7A5F00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE08F),
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = Color(0xFF3D6373),
    background = Color(0xFFFBF8F1),
    onBackground = Color(0xFF1B1C19),
    surface = Color(0xFFFBF8F1),
    onSurface = Color(0xFF1B1C19),
    surfaceVariant = Color(0xFFE2E6DE),
    onSurfaceVariant = Color(0xFF424943),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F3EC),
    surfaceContainer = Color(0xFFF0EEE6),
    surfaceContainerHigh = Color(0xFFEAE8E0),
    surfaceContainerHighest = Color(0xFFE4E2DB),
    outline = Color(0xFF727971),
    outlineVariant = Color(0xFFC2C8C0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD6B5),
    onPrimary = Color(0xFF003827),
    primaryContainer = Color(0xFF00513A),
    onPrimaryContainer = Color(0xFFA6F2D0),
    secondary = Color(0xFFE9C45A),
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = Color(0xFF5B4500),
    onSecondaryContainer = Color(0xFFFFE08F),
    tertiary = Color(0xFFA5CCDE),
    background = Color(0xFF0F1513),
    onBackground = Color(0xFFDFE4DF),
    surface = Color(0xFF0F1513),
    onSurface = Color(0xFFDFE4DF),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFBFC9C1),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1B),
    surfaceContainer = Color(0xFF1B211F),
    surfaceContainerHigh = Color(0xFF252B29),
    surfaceContainerHighest = Color(0xFF303634),
    outline = Color(0xFF89938B),
    outlineVariant = Color(0xFF404943),
)

@Composable
fun TasbeeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
