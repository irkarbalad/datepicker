package ir.irdvlpr.datepicker.sample

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private val base = TextStyle(
    fontFamily = Vazirmatn,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 24.sp
)

private val SampleTypography = Typography(
    displaySmall = base.copy(fontSize = 34.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold),
    headlineMedium = base.copy(fontSize = 28.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    headlineSmall = base.copy(fontSize = 24.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = base.copy(fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleMedium = base.copy(fontSize = 17.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = base.copy(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = base.copy(fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = base.copy(fontSize = 15.sp, lineHeight = 24.sp),
    bodySmall = base.copy(fontSize = 13.sp, lineHeight = 21.sp),
    labelLarge = base.copy(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = base.copy(fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = base.copy(fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F4FD8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EBFF),
    onPrimaryContainer = Color(0xFF0D2A78),
    secondary = Color(0xFF0E8F84),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF5F2),
    onSecondaryContainer = Color(0xFF06413C),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0D9),
    onTertiaryContainer = Color(0xFF4A2800),
    background = Color(0xFFF3F6FC),
    onBackground = Color(0xFF101F38),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101F38),
    surfaceVariant = Color(0xFFEDF1FA),
    onSurfaceVariant = Color(0xFF5B6982),
    outline = Color(0xFF8A97AF),
    outlineVariant = Color(0xFFDCE3F0),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFDE8E8),
    onErrorContainer = Color(0xFF7A0C0C)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB8FF),
    onPrimary = Color(0xFF0A2366),
    primaryContainer = Color(0xFF1B3A8F),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFF5BD6C8),
    onSecondary = Color(0xFF003732),
    secondaryContainer = Color(0xFF0D4A45),
    onSecondaryContainer = Color(0xFFB8F2EA),
    tertiary = Color(0xFFFFC46B),
    onTertiary = Color(0xFF442B00),
    tertiaryContainer = Color(0xFF5E3D00),
    onTertiaryContainer = Color(0xFFFFDDB0),
    background = Color(0xFF0A1120),
    onBackground = Color(0xFFEAF0FC),
    surface = Color(0xFF121C30),
    onSurface = Color(0xFFEAF0FC),
    surfaceVariant = Color(0xFF1B2942),
    onSurfaceVariant = Color(0xFFA7B5CF),
    outline = Color(0xFF7C8AA5),
    outlineVariant = Color(0xFF293955),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F0000),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun SampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = SampleTypography,
            content = content
        )
    }
}
