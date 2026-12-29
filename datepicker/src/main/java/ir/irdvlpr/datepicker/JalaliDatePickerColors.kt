package ir.irdvlpr.datepicker

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Brand palette extracted from the Chekam app's date picker.
 * All values are opaque unless noted; the picker uses alpha variants of these tokens.
 */
object JalaliPickerPalette {
    // Brand blues
    val BrandBlue = Color(0xFF1F4FD8)
    val BrandBlueDark = Color(0xFF0D2A78)
    val BrandBlueContainer = Color(0xFFE3EBFF)
    val BrandBlueContainerDark = Color(0xFF1B3A8F)

    // Header gradient
    val HeaderGradientStart = Color(0xFF0F2A6E)
    val HeaderGradientEnd = Color(0xFF255DE6)

    // Light neutrals
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFEDF1FA)
    val OnSurfaceLight = Color(0xFF101F38)
    val OnSurfaceVariantLight = Color(0xFF5B6982)
    val OutlineVariantLight = Color(0xFFDCE3F0)
    val ErrorLight = Color(0xFFC62828)

    // Dark neutrals
    val SurfaceDark = Color(0xFF121C30)
    val SurfaceVariantDark = Color(0xFF1B2942)
    val OnSurfaceDark = Color(0xFFEAF0FC)
    val OnSurfaceVariantDark = Color(0xFFA7B5CF)
    val OutlineDark = Color(0xFF7C8AA5)
    val OutlineVariantDark = Color(0xFF293955)
    val ErrorDark = Color(0xFFFF8A80)
    val PrimaryDark = Color(0xFF9DB8FF)
    val OnPrimaryDark = Color(0xFF0A2366)
    val OnPrimaryContainerDark = Color(0xFFDCE6FF)
}

/**
 * Colors of [JalaliDatePickerDialog]. Every visual token of the dialog is customizable;
 * use [JalaliDatePickerDefaults.colors] and `copy(...)` to override only what you need.
 */
@Immutable
data class JalaliDatePickerColors(
    /** Horizontal gradient of the header (start is on the right in RTL). */
    val headerGradient: List<Color>,
    val onHeader: Color,
    val headerIconContainer: Color,
    val headerSubtitle: Color,
    val containerColor: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val navigationIcon: Color,
    val monthLabelContainer: Color,
    val monthLabelContent: Color,
    val weekdayHeader: Color,
    val weekend: Color,
    val selectedDayContainer: Color,
    val selectedDayContent: Color,
    val todayBorder: Color,
    val todayButtonContent: Color,
    val cancelButtonContent: Color,
    val confirmButtonContainer: Color,
    val confirmButtonContent: Color,
)

/** Default light/dark palettes for the Jalali date picker. */
object JalaliDatePickerDefaults {

    val lightColors: JalaliDatePickerColors = JalaliDatePickerColors(
        headerGradient = listOf(
            JalaliPickerPalette.HeaderGradientStart,
            JalaliPickerPalette.HeaderGradientEnd
        ),
        onHeader = Color.White,
        headerIconContainer = Color.White.copy(alpha = 0.16f),
        headerSubtitle = Color.White.copy(alpha = 0.78f),
        containerColor = JalaliPickerPalette.SurfaceLight,
        onSurface = JalaliPickerPalette.OnSurfaceLight,
        onSurfaceVariant = JalaliPickerPalette.OnSurfaceVariantLight,
        navigationIcon = JalaliPickerPalette.OnSurfaceLight,
        monthLabelContainer = JalaliPickerPalette.BrandBlueContainer.copy(alpha = 0.65f),
        monthLabelContent = JalaliPickerPalette.BrandBlueDark,
        weekdayHeader = JalaliPickerPalette.OnSurfaceVariantLight,
        weekend = JalaliPickerPalette.ErrorLight,
        selectedDayContainer = JalaliPickerPalette.BrandBlue,
        selectedDayContent = Color.White,
        todayBorder = JalaliPickerPalette.BrandBlue,
        todayButtonContent = JalaliPickerPalette.BrandBlue,
        cancelButtonContent = JalaliPickerPalette.BrandBlue,
        confirmButtonContainer = JalaliPickerPalette.BrandBlue,
        confirmButtonContent = Color.White
    )

    val darkColors: JalaliDatePickerColors = JalaliDatePickerColors(
        headerGradient = listOf(
            JalaliPickerPalette.HeaderGradientStart,
            JalaliPickerPalette.HeaderGradientEnd
        ),
        onHeader = Color.White,
        headerIconContainer = Color.White.copy(alpha = 0.16f),
        headerSubtitle = Color.White.copy(alpha = 0.78f),
        containerColor = JalaliPickerPalette.SurfaceDark,
        onSurface = JalaliPickerPalette.OnSurfaceDark,
        onSurfaceVariant = JalaliPickerPalette.OnSurfaceVariantDark,
        navigationIcon = JalaliPickerPalette.OnSurfaceDark,
        monthLabelContainer = JalaliPickerPalette.BrandBlueContainerDark.copy(alpha = 0.65f),
        monthLabelContent = JalaliPickerPalette.OnPrimaryContainerDark,
        weekdayHeader = JalaliPickerPalette.OnSurfaceVariantDark,
        weekend = JalaliPickerPalette.ErrorDark,
        selectedDayContainer = JalaliPickerPalette.PrimaryDark,
        selectedDayContent = JalaliPickerPalette.OnPrimaryDark,
        todayBorder = JalaliPickerPalette.PrimaryDark,
        todayButtonContent = JalaliPickerPalette.PrimaryDark,
        cancelButtonContent = JalaliPickerPalette.PrimaryDark,
        confirmButtonContainer = JalaliPickerPalette.PrimaryDark,
        confirmButtonContent = JalaliPickerPalette.OnPrimaryDark
    )

    /** Returns the brand palette matching the current (or given) light/dark mode. */
    @Composable
    fun colors(darkTheme: Boolean = isSystemInDarkTheme()): JalaliDatePickerColors {
        return if (darkTheme) darkColors else lightColors
    }
}
