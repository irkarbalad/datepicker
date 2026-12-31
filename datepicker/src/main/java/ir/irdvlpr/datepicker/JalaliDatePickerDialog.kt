package ir.irdvlpr.datepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private enum class JalaliPickerMode { DAY, MONTH, YEAR }

private const val YEAR_PAGE_BASE = 1250
internal const val YEARS_PER_PAGE = 20

/**
 * A Jalali (Solar Hijri) date picker dialog.
 *
 * Visual details:
 * - rounded 28dp surface with a gradient header showing the selected date and weekday,
 * - month navigation (previous / next) with a pill showing month and year,
 * - tapping the month opens a 12-month grid and tapping the year opens a 20-year page grid,
 * - Saturday-first week grid (Saturday ... Friday), Fridays highlighted as weekend,
 * - today outlined with a 1.5dp ring, selected day filled with the primary brand color,
 * - day numbers always rendered with Persian digits,
 * - "Today" jumps to today, "Cancel" dismisses and "Confirm" returns the selected date.
 *
 * The dialog always renders right-to-left (Persian layout) regardless of the host app
 * layout direction, and supports both light and dark brand palettes via [colors].
 *
 * @param initialDate The date initially selected and shown when the dialog opens.
 * @param title Small label shown in the header above the selected date.
 * @param onDismissRequest Called when the dialog is dismissed (outside tap, back, cancel).
 * @param onDateSelected Called with the confirmed date.
 * @param colors Palette of the dialog; defaults to the brand light/dark palette.
 * @param todayLabel Label of the "go to today" action.
 * @param cancelLabel Label of the cancel action.
 * @param confirmLabel Label of the confirm action.
 */
@Composable
fun JalaliDatePickerDialog(
    initialDate: JalaliDate = JalaliCalendar.now(),
    title: String = "انتخاب تاریخ",
    onDismissRequest: () -> Unit,
    onDateSelected: (JalaliDate) -> Unit,
    colors: JalaliDatePickerColors = JalaliDatePickerDefaults.colors(),
    todayLabel: String = "امروز",
    cancelLabel: String = "انصراف",
    confirmLabel: String = "تایید",
) {
    var selectedYear by rememberSaveable(initialDate) { mutableIntStateOf(initialDate.year) }
    var selectedMonth by rememberSaveable(initialDate) { mutableIntStateOf(initialDate.month) }
    var selectedDay by rememberSaveable(initialDate) { mutableIntStateOf(initialDate.day) }
    var mode by rememberSaveable(initialDate) { mutableStateOf(JalaliPickerMode.DAY) }
    var yearPageStart by rememberSaveable(initialDate) {
        mutableIntStateOf(yearPageFor(initialDate.year))
    }

    val today = remember { JalaliCalendar.now() }
    val daysInMonth = JalaliCalendar.getDaysInJalaliMonth(selectedYear, selectedMonth)

    // Keep the selected day valid when navigating to a shorter month.
    LaunchedEffect(selectedYear, selectedMonth) {
        if (selectedDay > daysInMonth) selectedDay = daysInMonth
    }

    fun clampSelectedDay(year: Int, month: Int) {
        val maxDay = JalaliCalendar.getDaysInJalaliMonth(year, month)
        if (selectedDay > maxDay) selectedDay = maxDay
    }

    fun moveMonth(delta: Int) {
        var m = selectedMonth + delta
        var y = selectedYear
        if (m > 12) {
            m = 1
            y++
        } else if (m < 1) {
            m = 12
            y--
        }
        selectedMonth = m
        selectedYear = y
        clampSelectedDay(y, m)
    }

    fun openYearPicker() {
        yearPageStart = yearPageFor(selectedYear)
        mode = JalaliPickerMode.YEAR
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.containerColor,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header with brand gradient
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(colors.headerGradient),
                                RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.headerIconContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = colors.onHeader,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(12.dp))
                            Column {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.headerSubtitle
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${PersianDigits.toPersian(selectedDay.toLong())} ${JalaliCalendar.PERSIAN_MONTH_NAMES[selectedMonth - 1]} ${PersianDigits.toPersian(selectedYear.toLong())}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onHeader,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = JalaliCalendar.PERSIAN_WEEK_DAYS[
                                        JalaliCalendar.weekdayIndex(JalaliDate(selectedYear, selectedMonth, selectedDay))
                                    ],
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.headerSubtitle
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        // Navigator: arrows + clickable month/year pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    when (mode) {
                                        JalaliPickerMode.DAY -> moveMonth(-1)
                                        JalaliPickerMode.MONTH -> {
                                            selectedYear--
                                            clampSelectedDay(selectedYear, selectedMonth)
                                        }
                                        JalaliPickerMode.YEAR -> yearPageStart -= YEARS_PER_PAGE
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = when (mode) {
                                        JalaliPickerMode.DAY -> "ماه قبل"
                                        JalaliPickerMode.MONTH -> "سال قبل"
                                        JalaliPickerMode.YEAR -> "سال‌های قبل"
                                    },
                                    tint = colors.navigationIcon
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.monthLabelContainer
                            ) {
                                when (mode) {
                                    JalaliPickerMode.DAY -> Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PickerSegment(
                                            text = JalaliCalendar.PERSIAN_MONTH_NAMES[selectedMonth - 1],
                                            color = colors.monthLabelContent,
                                            onClick = { mode = JalaliPickerMode.MONTH }
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 2.dp)
                                                .size(width = 1.dp, height = 18.dp)
                                                .background(colors.monthLabelContent.copy(alpha = 0.28f))
                                        )
                                        PickerSegment(
                                            text = PersianDigits.toPersian(selectedYear.toLong()),
                                            color = colors.monthLabelContent,
                                            onClick = { openYearPicker() }
                                        )
                                    }

                                    JalaliPickerMode.MONTH -> Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PickerSegment(
                                            text = PersianDigits.toPersian(selectedYear.toLong()),
                                            color = colors.monthLabelContent,
                                            onClick = { openYearPicker() }
                                        )
                                    }

                                    JalaliPickerMode.YEAR -> Text(
                                        text = "${PersianDigits.toPersian(yearPageStart.toLong())} تا " +
                                            PersianDigits.toPersian((yearPageStart + YEARS_PER_PAGE - 1).toLong()),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.monthLabelContent,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    when (mode) {
                                        JalaliPickerMode.DAY -> moveMonth(1)
                                        JalaliPickerMode.MONTH -> {
                                            selectedYear++
                                            clampSelectedDay(selectedYear, selectedMonth)
                                        }
                                        JalaliPickerMode.YEAR -> yearPageStart += YEARS_PER_PAGE
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = when (mode) {
                                        JalaliPickerMode.DAY -> "ماه بعد"
                                        JalaliPickerMode.MONTH -> "سال بعد"
                                        JalaliPickerMode.YEAR -> "سال‌های بعد"
                                    },
                                    tint = colors.navigationIcon
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        when (mode) {
                            JalaliPickerMode.DAY -> DayPickerContent(
                                selectedYear = selectedYear,
                                selectedMonth = selectedMonth,
                                selectedDay = selectedDay,
                                today = today,
                                colors = colors,
                                onDaySelected = { selectedDay = it }
                            )

                            JalaliPickerMode.MONTH -> MonthPickerContent(
                                selectedMonth = selectedMonth,
                                colors = colors,
                                onMonthSelected = { month ->
                                    selectedMonth = month
                                    clampSelectedDay(selectedYear, month)
                                    mode = JalaliPickerMode.DAY
                                }
                            )

                            JalaliPickerMode.YEAR -> YearPickerContent(
                                yearPageStart = yearPageStart,
                                selectedYear = selectedYear,
                                colors = colors,
                                onYearSelected = { year ->
                                    selectedYear = year
                                    clampSelectedDay(year, selectedMonth)
                                    mode = JalaliPickerMode.MONTH
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    val now = JalaliCalendar.now()
                                    selectedYear = now.year
                                    selectedMonth = now.month
                                    selectedDay = now.day
                                    mode = JalaliPickerMode.DAY
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.todayButtonContent)
                            ) {
                                Text(todayLabel, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = onDismissRequest,
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.cancelButtonContent)
                            ) {
                                Text(cancelLabel)
                            }
                            Spacer(modifier = Modifier.size(6.dp))
                            Button(
                                onClick = {
                                    onDateSelected(JalaliDate(selectedYear, selectedMonth, selectedDay))
                                },
                                enabled = mode == JalaliPickerMode.DAY,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.confirmButtonContainer,
                                    contentColor = colors.confirmButtonContent,
                                    disabledContainerColor = colors.confirmButtonContainer.copy(alpha = 0.38f),
                                    disabledContentColor = colors.confirmButtonContent.copy(alpha = 0.38f)
                                )
                            ) {
                                Text(confirmLabel, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerSegment(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun DayPickerContent(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    today: JalaliDate,
    colors: JalaliDatePickerColors,
    onDaySelected: (Int) -> Unit
) {
    val daysInMonth = JalaliCalendar.getDaysInJalaliMonth(selectedYear, selectedMonth)

    // Weekday headers (Saturday ... Friday)
    Row(modifier = Modifier.fillMaxWidth()) {
        JalaliCalendar.PERSIAN_WEEK_DAYS_SHORT.forEachIndexed { index, dayName ->
            Text(
                text = dayName,
                style = MaterialTheme.typography.labelMedium,
                color = if (index == 6) colors.weekend else colors.weekdayHeader,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Calendar grid
    val firstWeekday = JalaliCalendar.weekdayIndex(JalaliDate(selectedYear, selectedMonth, 1))
    val totalCells = firstWeekday + daysInMonth
    val rowCount = (totalCells + 6) / 7

    for (row in 0 until rowCount) {
        Row(modifier = Modifier.fillMaxWidth()) {
            for (col in 0 until 7) {
                val cellIndex = row * 7 + col
                val day = cellIndex - firstWeekday + 1
                if (day in 1..daysInMonth) {
                    val isSelected = day == selectedDay
                    val isToday = today.year == selectedYear && today.month == selectedMonth && today.day == day
                    val isFriday = col == 6
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) colors.selectedDayContainer else Color.Transparent
                                )
                                .then(
                                    if (isToday && !isSelected) {
                                        Modifier.border(1.5.dp, colors.todayBorder, CircleShape)
                                    } else Modifier
                                )
                                .clickable { onDaySelected(day) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = PersianDigits.toPersian(day.toLong()),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    isSelected -> colors.selectedDayContent
                                    isFriday -> colors.weekend
                                    else -> colors.onSurface
                                }
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f).height(44.dp))
                }
            }
        }
    }
}

@Composable
private fun MonthPickerContent(
    selectedMonth: Int,
    colors: JalaliDatePickerColors,
    onMonthSelected: (Int) -> Unit
) {
    Text(
        text = "ماه مورد نظر را انتخاب کنید",
        style = MaterialTheme.typography.labelLarge,
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
    for (row in 0 until 3) {
        Row(modifier = Modifier.fillMaxWidth()) {
            for (col in 0 until 4) {
                val month = row * 4 + col + 1
                val isSelected = month == selectedMonth
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            colors.selectedDayContainer
                        } else {
                            colors.monthLabelContainer.copy(alpha = 0.45f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMonthSelected(month) }
                    ) {
                        Text(
                            text = JalaliCalendar.PERSIAN_MONTH_NAMES[month - 1],
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.selectedDayContent else colors.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
    // Keep the dialog height close to the day grid so the layout does not jump too much.
    Spacer(modifier = Modifier.height(84.dp))
}

@Composable
private fun YearPickerContent(
    yearPageStart: Int,
    selectedYear: Int,
    colors: JalaliDatePickerColors,
    onYearSelected: (Int) -> Unit
) {
    Text(
        text = "سال مورد نظر را انتخاب کنید",
        style = MaterialTheme.typography.labelLarge,
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
    for (row in 0 until (YEARS_PER_PAGE / 4)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            for (col in 0 until 4) {
                val index = row * 4 + col
                val year = yearPageStart + index
                val isSelected = year == selectedYear
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            colors.selectedDayContainer
                        } else {
                            colors.monthLabelContainer.copy(alpha = 0.45f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onYearSelected(year) }
                    ) {
                        Text(
                            text = PersianDigits.toPersian(year.toLong()),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.selectedDayContent else colors.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

internal fun yearPageFor(year: Int): Int {
    val clamped = year.coerceAtLeast(YEAR_PAGE_BASE)
    return YEAR_PAGE_BASE + ((clamped - YEAR_PAGE_BASE) / YEARS_PER_PAGE) * YEARS_PER_PAGE
}
