package ir.irdvlpr.datepicker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Colors of [JalaliDateField].
 */
@Immutable
data class JalaliDateFieldColors(
    val containerColor: Color,
    val disabledContainerColor: Color,
    val borderColor: Color,
    val errorBorderColor: Color,
    val labelContent: Color,
    val valueContent: Color,
    val placeholderContent: Color,
    val disabledContent: Color,
    val iconContent: Color,
    val supportingContent: Color,
    val errorContent: Color,
)

/** Default light/dark palettes for [JalaliDateField]. */
object JalaliDateFieldDefaults {

    val lightColors: JalaliDateFieldColors = JalaliDateFieldColors(
        containerColor = JalaliPickerPalette.SurfaceLight,
        disabledContainerColor = JalaliPickerPalette.SurfaceVariantLight.copy(alpha = 0.45f),
        borderColor = JalaliPickerPalette.OutlineVariantLight,
        errorBorderColor = JalaliPickerPalette.ErrorLight,
        labelContent = JalaliPickerPalette.OnSurfaceVariantLight,
        valueContent = JalaliPickerPalette.OnSurfaceLight,
        placeholderContent = JalaliPickerPalette.OnSurfaceVariantLight.copy(alpha = 0.65f),
        disabledContent = JalaliPickerPalette.OnSurfaceVariantLight,
        iconContent = JalaliPickerPalette.OnSurfaceVariantLight,
        supportingContent = JalaliPickerPalette.OnSurfaceVariantLight,
        errorContent = JalaliPickerPalette.ErrorLight
    )

    val darkColors: JalaliDateFieldColors = JalaliDateFieldColors(
        containerColor = JalaliPickerPalette.SurfaceDark,
        disabledContainerColor = JalaliPickerPalette.SurfaceVariantDark.copy(alpha = 0.45f),
        borderColor = JalaliPickerPalette.OutlineVariantDark,
        errorBorderColor = JalaliPickerPalette.ErrorDark,
        labelContent = JalaliPickerPalette.OnSurfaceVariantDark,
        valueContent = JalaliPickerPalette.OnSurfaceDark,
        placeholderContent = JalaliPickerPalette.OnSurfaceVariantDark.copy(alpha = 0.65f),
        disabledContent = JalaliPickerPalette.OutlineDark,
        iconContent = JalaliPickerPalette.OnSurfaceVariantDark,
        supportingContent = JalaliPickerPalette.OnSurfaceVariantDark,
        errorContent = JalaliPickerPalette.ErrorDark
    )

    /** Returns the brand field palette matching the current (or given) light/dark mode. */
    @Composable
    fun colors(darkTheme: Boolean = isSystemInDarkTheme()): JalaliDateFieldColors {
        return if (darkTheme) darkColors else lightColors
    }
}

/**
 * A read-only, fully clickable date field showing the Persian formatted date.
 *
 * Unlike a read-only `OutlinedTextField`, the whole surface reacts to clicks, so it works
 * reliably as a trigger for [JalaliDatePickerDialog]. The field always renders right-to-left.
 *
 * @param date Currently selected date (formatted like `۷ دی ۱۴۰۵`).
 * @param onClick Invoked when the field is tapped while enabled.
 * @param modifier Modifier applied to the outer column (including supporting text).
 * @param label Small label shown above the date.
 * @param enabled Whether the field can be tapped.
 * @param isError Highlights the border and supporting text as an error.
 * @param supportingText Optional helper/error text below the field.
 * @param placeholder Shown when [date] is not available; kept for API symmetry.
 * @param colors Palette of the field.
 */
@Composable
fun JalaliDateField(
    date: JalaliDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "تاریخ",
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    placeholder: String = "انتخاب تاریخ",
    colors: JalaliDateFieldColors = JalaliDateFieldDefaults.colors()
) {
    val borderColor = when {
        isError -> colors.errorBorderColor
        enabled -> colors.borderColor
        else -> colors.borderColor.copy(alpha = 0.55f)
    }
    val valueText = date?.formatPersian().orEmpty()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier = modifier) {
            Surface(
                onClick = onClick,
                enabled = enabled,
                shape = RoundedCornerShape(16.dp),
                color = if (enabled) colors.containerColor else colors.disabledContainerColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 62.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.labelContent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = valueText.ifBlank { placeholder },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                enabled && valueText.isNotBlank() -> colors.valueContent
                                enabled -> colors.placeholderContent
                                else -> colors.disabledContent
                            }
                        )
                    }
                    if (enabled) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = colors.iconContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            if (!supportingText.isNullOrBlank()) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isError) colors.errorContent else colors.supportingContent,
                    modifier = Modifier.padding(start = 14.dp, top = 4.dp)
                )
            }
        }
    }
}

/**
 * All-in-one date picker field: shows [JalaliDateField] and opens [JalaliDatePickerDialog]
 * on tap, updating the date through [onDateSelected].
 *
 * ```kotlin
 * var date by remember { mutableStateOf(JalaliCalendar.now()) }
 * JalaliDatePickerField(
 *     date = date,
 *     onDateSelected = { date = it },
 *     label = "تاریخ سررسید",
 *     title = "انتخاب تاریخ سررسید"
 * )
 * ```
 */
@Composable
fun JalaliDatePickerField(
    date: JalaliDate,
    onDateSelected: (JalaliDate) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "تاریخ",
    title: String = "انتخاب تاریخ",
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    placeholder: String = "انتخاب تاریخ",
    fieldColors: JalaliDateFieldColors = JalaliDateFieldDefaults.colors(),
    dialogColors: JalaliDatePickerColors = JalaliDatePickerDefaults.colors()
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Box {
        JalaliDateField(
            date = date,
            onClick = { if (enabled) showPicker = true },
            modifier = modifier,
            label = label,
            enabled = enabled,
            isError = isError,
            supportingText = supportingText,
            placeholder = placeholder,
            colors = fieldColors
        )
    }

    if (showPicker) {
        JalaliDatePickerDialog(
            initialDate = date,
            title = title,
            onDismissRequest = { showPicker = false },
            onDateSelected = { selected ->
                showPicker = false
                onDateSelected(selected)
            },
            colors = dialogColors
        )
    }
}
