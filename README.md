# انتخابگر تاریخ شمسی (Jalali DatePicker)

**کتابخانه اندروید جت‌پک کامپوز برای انتخاب تاریخ شمسی، کاملاً راست‌به‌چپ، با اعداد فارسی، تقویم دقیق و رنگ‌بندی برند چکام**

این کتابخانه از دل اپلیکیشن [چکام](https://github.com/irkarbalad/chekam) استخراج شده و شامل دیالوگ انتخاب تاریخ، فیلد آماده استفاده، منطق کامل تبدیل تقویم شمسی/میلادی، اعداد فارسی و تمام جزئیات طرح و رنگ‌بندی است. همه رنگ‌ها قابل شخصی‌سازی هستند و پیش‌فرض‌ها دقیقاً همان ظاهر چکام (تم روشن و تیره) را بازتولید می‌کنند.

[![Release](https://img.shields.io/github/v/release/irkarbalad/datepicker)](https://github.com/irkarbalad/datepicker/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## ✨ امکانات

- **دیالوگ انتخاب تاریخ شمسی** (`JalaliDatePickerDialog`) با هدر گرادیانی، ناوبری ماه، شبکه شنبه‌تا‌جمعه، هایلایت امروز و جمعه‌ها.
- **انتخاب مستقیم ماه و سال**: با لمس نام ماه یا سال در نوار بالای تقویم، نمای انتخاب ماه (۱۲ ماه) یا سال (صفحه‌بندی ۲۰ ساله از ۱۲۵۰) باز می‌شود؛ پس از انتخاب سال، ماه و سپس روز را انتخاب کنید.
- **فیلد آماده استفاده** (`JalaliDatePickerField`) که با یک لمس دیالوگ را باز می‌کند و تاریخ انتخابی را برمی‌گرداند.
- **فیلد مستقل** (`JalaliDateField`) برای زمانی که خودتان می‌خواهید دیالوگ را مدیریت کنید.
- **راست‌به‌چپ تضمینی**: دیالوگ و فیلد همیشه RTL رندر می‌شوند، حتی اگر برنامه میزبان LTR باشد.
- **رنگ‌بندی کامل و قابل شخصی‌سازی**: پالت روشن/تیره برند + توکن‌های رنگ جدا برای دیالوگ و فیلد.
- **اعداد فارسی** در تمام نمایش‌ها و **ورودی فارسی/عربی/لاتین** در تجزیه تاریخ.
- **منطق دقیق تقویم شمسی**: تبدیل دوطرفه میلادی/شمسی، تشخیص کبیسه با بررسی رفت‌وبرگشتی، افزودن روز/ماه، اختلاف روز، روز هفته، برچسب نسبی («امروز»، «فردا»، «۳ روز دیگر»...).
- **مستقل از MaterialTheme**: رنگ‌های پیش‌فرض کتابخانه به تم برنامه میزبان وابسته نیستند؛ فقط تایپوگرافی از `MaterialTheme.typography` گرفته می‌شود.
- **حداقل نسخه اندروید ۸ (API 26)**، بدون وابستگی سنگین؛ فقط Compose.

## 📦 نصب و استفاده

سه روش برای استفاده وجود دارد:

### ۱) استفاده از فایل AAR منتشرشده (ساده‌ترین راه)

از بخش [Releases](https://github.com/irkarbalad/datepicker/releases) فایل `datepicker-v1.1.0.aar` را دانلود و در پوشه `app/libs/` پروژه خود قرار دهید:

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(files("libs/datepicker-v1.1.0.aar"))

    // کتابخانه به Compose نیاز دارد؛ اگر از قبل ندارید:
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
}
```

> فایل `datepicker-v1.1.0-sources.jar` هم برای مطالعه سورس در Releases موجود است.

### ۲) انتشار در Maven محلی

```bash
git clone https://github.com/irkarbalad/datepicker.git
cd datepicker
./gradlew :datepicker:publishToMavenLocal
```

سپس در پروژه خود:

```kotlin
// settings.gradle.kts → dependencyResolutionManagement { repositories { mavenLocal(); google(); mavenCentral() } }

// app/build.gradle.kts
dependencies {
    implementation("ir.irdvlpr:datepicker:1.1.0")
}
```

### ۳) کپی ماژول در پروژه چندماژوله

پوشه `datepicker/` را کنار ماژول‌های پروژه‌تان کپی کنید، در `settings.gradle.kts` خط `include(":datepicker")` را اضافه کنید و در ماژول خود بنویسید:

```kotlin
implementation(project(":datepicker"))
```

**پیش‌نیازها:** `minSdk = 26`، `compileSdk = 35`، Kotlin 2.x و Jetpack Compose (Material 3). کتابخانه با AGP 9.2.1 و Compose BOM `2024.12.01` ساخته و تست شده است.

## 🚀 شروع سریع

### فیلد آماده استفاده (پیشنهادی)

```kotlin
var dueDate by rememberSaveable { mutableStateOf(JalaliCalendar.now()) }

JalaliDatePickerField(
    date = dueDate,
    onDateSelected = { dueDate = it },
    label = "تاریخ سررسید",
    title = "انتخاب تاریخ سررسید",
    modifier = Modifier.fillMaxWidth()
)

Text("سررسید: ${dueDate.formatPersian()}") // مثلاً: ۷ دی ۱۴۰۵
```

داخل دیالوگ بازشده، کاربر می‌تواند با لمس نام ماه یا سال، مستقیماً ماه/سال دلخواه را انتخاب کند؛ نیازی به تغییر کد نیست و همین فیلد از قابلیت جدید استفاده می‌کند.

### استفاده مستقیم از دیالوگ

```kotlin
var showPicker by rememberSaveable { mutableStateOf(false) }
var selectedDate by rememberSaveable { mutableStateOf(JalaliCalendar.now()) }

if (showPicker) {
    JalaliDatePickerDialog(
        initialDate = selectedDate,
        title = "انتخاب تاریخ",
        onDismissRequest = { showPicker = false },
        onDateSelected = { date ->
            selectedDate = date
            showPicker = false
        }
    )
}
```

### شخصی‌سازی رنگ‌ها

```kotlin
val customColors = JalaliDatePickerDefaults.colors().copy(
    headerGradient = listOf(Color(0xFF0B3D2E), Color(0xFF0E8F84)),
    selectedDayContainer = Color(0xFF0E8F84),
    todayBorder = Color(0xFF0E8F84),
    confirmButtonContainer = Color(0xFF0E8F84),
    monthLabelContainer = Color(0xFFDDF5F2),
    monthLabelContent = Color(0xFF06413C)
)

JalaliDatePickerDialog(
    initialDate = selectedDate,
    onDismissRequest = { showPicker = false },
    onDateSelected = { selectedDate = it; showPicker = false },
    colors = customColors
)
```

### کار با منطق تقویم (بدون UI)

```kotlin
val today = JalaliCalendar.now()
val nextWeek = JalaliCalendar.addDays(today, 7)
val nextMonth = JalaliCalendar.addMonths(today, 1)

val date = JalaliDate.parse("۱۴۰۵/۱۰/۰۷")      // JalaliDate(1405, 10, 7)
date?.formatPersian()                           // "۷ دی ۱۴۰۵"
date?.formatShortPersian()                      // "۱۴۰۵/۱۰/۰۷"
date?.format()                                  // "1405/10/07" (برای ذخیره‌سازی)
date?.toEpochMillis(9, 0)                       // میلی‌ثانیه epoch به وقت محلی
JalaliCalendar.fromEpochMillis(millis)          // برگشت به JalaliDate
JalaliCalendar.weekdayIndex(date!!)             // شنبه = ۰ ... جمعه = ۶
JalaliCalendar.relativeDayLabel(nextWeek)       // "۷ روز دیگر"
JalaliCalendar.getDaysInJalaliMonth(1403, 12)   // ۳۰ (سال کبیسه)
JalaliCalendar.isLeapJalaliYear(1404)           // false
PersianDigits.toEnglish("۱۲۳۴۵")               // "12345"
PersianDigits.toPersian("1405/10/07")           // "۱۴۰۵/۱۰/۰۷"
```

## 🎨 جزئیات طرح و رنگ‌بندی

### مشخصات ظاهری دیالوگ

| بخش | جزئیات |
|---|---|
| سطح دیالوگ | گوشه‌های ۲۸dp، سایه ۱۲dp، tonalElevation ۸dp، حداکثر عرض ۳۹۰dp، حاشیه افقی ۲۰dp |
| هدر | گرادیان افقی از `#0F2A6E` تا `#255DE6`، گوشه‌های بالایی ۲۸dp، پدینگ ۲۰×۱۸dp |
| آیکون هدر | دایره ۴۴dp با پس‌زمینه سفید ۱۶٪ و آیکون `CalendarMonth` ۲۴dp سفید |
| متن هدر | عنوان `labelMedium` سفید ۷۸٪، تاریخ `titleLarge` بولد سفید، نام روز هفته `bodySmall` سفید ۷۸٪ |
| ناوبری ماه | دکمه‌های قبلی/بعدی (آیکون‌های AutoMirrored)، برچسب قرص‌شکل با پس‌زمینه `primaryContainer` ۶۵٪ و پدینگ ۱۸×۷dp |
| انتخاب مستقیم ماه/سال | دو بخش کلیک‌پذیر ماه و سال در همان قرص؛ انتخاب ماه با شبکه ۴×۳ (ارتفاع ۴۸dp) و انتخاب سال با شبکه ۴×۵ در صفحه‌بندی ۲۰ ساله (ارتفاع ۴۶dp)؛ خانه انتخاب‌شده با رنگ اصلی و خانه‌های عادی با `monthLabelContainer` ۴۵٪ |
| سرستون روزها | حروف «ش ی د س چ پ ج» با `labelMedium`؛ جمعه با رنگ خطا/تعطیل |
| خانه روزها | ارتفاع ردیف ۴۴dp، دایره ۳۸dp، انتخاب‌شده با رنگ اصلی پر، امروز با حلقه ۱.۵dp (وقتی انتخاب نشده)، جمعه‌ها با رنگ تعطیل |
| دکمه‌ها | «امروز» و «انصراف» متنی با رنگ اصلی؛ «تایید» با گوشه ۱۲dp و رنگ اصلی |
| جهت | همیشه راست‌به‌چپ؛ ستون شنبه در سمت راست و جمعه در سمت چپ |

### پالت روشن (`JalaliDatePickerDefaults.lightColors`)

| توکن | مقدار |
|---|---|
| `headerGradient` | `#0F2A6E` → `#255DE6` |
| `onHeader` | `#FFFFFF` |
| `headerIconContainer` | `#FFFFFF` با شفافیت ۱۶٪ |
| `headerSubtitle` | `#FFFFFF` با شفافیت ۷۸٪ |
| `containerColor` | `#FFFFFF` |
| `onSurface` | `#101F38` |
| `onSurfaceVariant` | `#5B6982` |
| `navigationIcon` | `#101F38` |
| `monthLabelContainer` | `#E3EBFF` با شفافیت ۶۵٪ |
| `monthLabelContent` | `#0D2A78` |
| `weekdayHeader` | `#5B6982` |
| `weekend` | `#C62828` |
| `selectedDayContainer` | `#1F4FD8` |
| `selectedDayContent` | `#FFFFFF` |
| `todayBorder` | `#1F4FD8` |
| `todayButtonContent` | `#1F4FD8` |
| `cancelButtonContent` | `#1F4FD8` |
| `confirmButtonContainer` | `#1F4FD8` |
| `confirmButtonContent` | `#FFFFFF` |

### پالت تیره (`JalaliDatePickerDefaults.darkColors`)

| توکن | مقدار |
|---|---|
| `headerGradient` | `#0F2A6E` → `#255DE6` |
| `onHeader` | `#FFFFFF` |
| `headerIconContainer` | `#FFFFFF` با شفافیت ۱۶٪ |
| `headerSubtitle` | `#FFFFFF` با شفافیت ۷۸٪ |
| `containerColor` | `#121C30` |
| `onSurface` | `#EAF0FC` |
| `onSurfaceVariant` | `#A7B5CF` |
| `navigationIcon` | `#EAF0FC` |
| `monthLabelContainer` | `#1B3A8F` با شفافیت ۶۵٪ |
| `monthLabelContent` | `#DCE6FF` |
| `weekdayHeader` | `#A7B5CF` |
| `weekend` | `#FF8A80` |
| `selectedDayContainer` | `#9DB8FF` |
| `selectedDayContent` | `#0A2366` |
| `todayBorder` | `#9DB8FF` |
| `todayButtonContent` | `#9DB8FF` |
| `cancelButtonContent` | `#9DB8FF` |
| `confirmButtonContainer` | `#9DB8FF` |
| `confirmButtonContent` | `#0A2366` |

### رنگ‌های فیلد (`JalaliDateFieldDefaults`)

| توکن | روشن | تیره |
|---|---|---|
| `containerColor` | `#FFFFFF` | `#121C30` |
| `disabledContainerColor` | `#EDF1FA` با شفافیت ۴۵٪ | `#1B2942` با شفافیت ۴۵٪ |
| `borderColor` | `#DCE3F0` | `#293955` |
| `errorBorderColor` | `#C62828` | `#FF8A80` |
| `labelContent` | `#5B6982` | `#A7B5CF` |
| `valueContent` | `#101F38` | `#EAF0FC` |
| `placeholderContent` | `#5B6982` با شفافیت ۶۵٪ | `#A7B5CF` با شفافیت ۶۵٪ |
| `disabledContent` | `#5B6982` | `#7C8AA5` |
| `iconContent` | `#5B6982` | `#A7B5CF` |
| `supportingContent` | `#5B6982` | `#A7B5CF` |
| `errorContent` | `#C62828` | `#FF8A80` |

فیلد: گوشه‌های ۱۶dp، حاشیه ۱dp، حداقل ارتفاع ۶۲dp، پدینگ ۱۴×۹dp، برچسب `labelSmall`، مقدار `bodyLarge` نیم‌بولد، آیکون تقویم ۲۲dp در سمت چپ (در چیدمان RTL). هنگام غیرفعال بودن، آیکون پنهان و رنگ‌ها کم‌رنگ می‌شوند.

### پالت پایه برند (`JalaliPickerPalette`)

`BrandBlue #1F4FD8`، `BrandBlueDark #0D2A78`، `BrandBlueContainer #E3EBFF`، `BrandBlueContainerDark #1B3A8F`، `HeaderGradientStart #0F2A6E`، `HeaderGradientEnd #255DE6`، `SurfaceLight #FFFFFF`، `SurfaceVariantLight #EDF1FA`، `OnSurfaceLight #101F38`، `OnSurfaceVariantLight #5B6982`، `OutlineVariantLight #DCE3F0`، `ErrorLight #C62828`، `SurfaceDark #121C30`، `SurfaceVariantDark #1B2942`، `OnSurfaceDark #EAF0FC`، `OnSurfaceVariantDark #A7B5CF`، `OutlineDark #7C8AA5`، `OutlineVariantDark #293955`، `ErrorDark #FF8A80`، `PrimaryDark #9DB8FF`، `OnPrimaryDark #0A2366`، `OnPrimaryContainerDark #DCE6FF`.

## 🧠 منطق پشت کتابخانه

### تبدیل تاریخ میلادی ↔ شمسی
- تبدیل‌ها بر اساس الگوریتم استاندارد jdf (مبنای سال ۱۱۹۵ شمسی / ۱۸۱۶ میلادی) در `JalaliCalendar.gregorianToJalali` و `jalaliToGregorian` انجام می‌شوند.
- **سال کبیسه:** به‌جای فرمول‌های تقریبی، `12/30` سال به میلادی تبدیل و دوباره به شمسی برگردانده می‌شود؛ اگر همان سال/ماه/روز برگشت، سال کبیسه است. این کار تضمین می‌کند تشخیص کبیسه همیشه با الگوریتم تبدیل سازگار باشد (مثلاً ۱۴۰۳ کبیسه است و ۱۴۰۴ نه؛ ۱۴۰۸ کبیسه است).
- طول ماه‌ها: ماه‌های ۱ تا ۶ → ۳۱ روز، ماه‌های ۷ تا ۱۱ → ۳۰ روز، اسفند → ۲۹ یا ۳۰ روز (کبیسه).
- `addMonths` روز را به انتهای ماه مقصد محدود می‌کند (مثلاً ۳۱ شهریور + ۱ ماه = ۳۰ مهر). `addDays` و `daysBetween` از `java.time.LocalDate` استفاده می‌کنند تا از تغییر ساعت تابستانی و طول سال‌ها مستقل باشند.
- `weekdayIndex` شنبه را ۰ و جمعه را ۶ برمی‌گرداند (`(dayOfWeek + 1) % 7`).

### تجزیه و قالب‌بندی
- `JalaliDate.parse` ارقام فارسی/عربی را به لاتین تبدیل می‌کند، جداکننده‌های `/`، `-` و `.` را می‌پذیرد و تاریخ را از نظر معتبر بودن (ماه ۱..۱۲ و روز در محدوده واقعی همان ماه با در نظر گرفتن کبیسه) بررسی می‌کند؛ در غیر این صورت `null` برمی‌گرداند.
- قالب ماشینی برای ذخیره‌سازی: `1405/10/07`؛ قالب فارسی بلند: `۷ دی ۱۴۰۵`؛ قالب فارسی کوتاه: `۱۴۰۵/۱۰/۰۷`.
- `toEpochMillis(hour, minute)` زمان محلی دستگاه را با `GregorianCalendar` می‌سازد و `fromEpochMillis` مسیر برگشت است.

### رفتار دیالوگ
- با باز شدن، روز/ماه/سال از `initialDate` مقداردهی می‌شوند (`rememberSaveable` برای حفظ وضعیت در چرخش صفحه) و نمای فعال روی انتخاب روز است.
- با لمس برچسب ماه، نمای انتخاب ماه (۱۲ ماه) و با لمس برچسب سال، نمای انتخاب سال (صفحه‌بندی ۲۰ ساله از سال ۱۲۵۰) باز می‌شود. پس از انتخاب سال، نمای انتخاب ماه و پس از انتخاب ماه، نمای روزها نمایش داده می‌شود.
- دکمه‌های قبلی/بعدی در نمای روز ماه را عوض می‌کنند، در نمای ماه سال را جلو/عقب می‌برند و در نمای سال، صفحه سال‌ها را جابه‌جا می‌کنند. دکمه تایید فقط در نمای روز فعال است.
- با جابه‌جایی ماه/سال، اگر روز انتخاب‌شده در ماه جدید وجود نداشته باشد به آخرین روز آن ماه محدود می‌شود (مثلاً ۳۱ فروردین → ۳۰ اردیبهشت هنگام رفتن به ماه بعد).
- ستون‌بندی شبکه بر اساس `weekdayIndex` روز اول ماه است؛ خانه‌های خالی قبل از روز اول با `Spacer` هم‌اندازه پر می‌شوند.
- دکمه «امروز» انتخاب را به تاریخ جاری دستگاه برمی‌گرداند و به نمای روز برمی‌گردد (بدون بستن دیالوگ)؛ «تایید» تاریخ انتخاب‌شده را برمی‌گرداند و «انصراف»/لمس بیرون/دکمه بازگشت دیالوگ را می‌بندد.
- دیالوگ و فیلد داخل `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` قرار می‌گیرند، پس مستقل از جهت چیدمان برنامه میزبان درست نمایش داده می‌شوند.
- `JalaliDatePickerField` باز/بسته بودن دیالوگ را با `rememberSaveable` نگه می‌دارد و پس از انتخاب، دیالوگ را می‌بندد و `onDateSelected` را صدا می‌زند.

## 📚 مرجع API

| موجودیت | توضیح |
|---|---|
| `JalaliDate(year, month, day)` | مدل تاریخ شمسی؛ `monthName`، `isValid()`، `format()`، `formatPersian()`، `formatShortPersian()`، `toEpochMillis()`، `toLocalDate()`، `parse()` |
| `JalaliCalendar` | ابزار تقویم: `now()`، `fromEpochMillis()`، `jalaliToEpochMillis()`، `gregorianToJalali()`، `jalaliToGregorian()`، `isLeapJalaliYear()`، `getDaysInJalaliMonth()`، `addDays()`، `addMonths()`، `daysBetween()`، `weekdayIndex()`، `formatLong()`، `formatShort()`، `formatTime()`، `relativeDayLabel()` |
| `PersianDigits` | `toPersian(String/Long)`، `toEnglish()`، `digitsOnly()` |
| `JalaliDatePickerDialog(...)` | دیالوگ انتخاب تاریخ با پارامترهای `initialDate`، `title`، `onDismissRequest`، `onDateSelected`، `colors`، `todayLabel`، `cancelLabel`، `confirmLabel`؛ شامل انتخاب مستقیم ماه/سال با لمس برچسب آن‌ها |
| `JalaliDateField(...)` | فیلد فقط‌خواندنی و کاملاً قابل لمس با `date`، `onClick`، `label`، `enabled`، `isError`، `supportingText`، `colors` |
| `JalaliDatePickerField(...)` | فیلد + دیالوگ یکپارچه با `date`، `onDateSelected`، `label`، `title`، `fieldColors`، `dialogColors` |
| `JalaliDatePickerDefaults` | `colors(darkTheme)`، `lightColors`، `darkColors` |
| `JalaliDateFieldDefaults` | `colors(darkTheme)`، `lightColors`، `darkColors` |
| `JalaliPickerPalette` | مقادیر خام رنگ‌های برند |

## 📱 اپ نمونه

ماژول `sample` یک برنامه کامل نمایشی است (فونت وزیرمتن، تم روشن/تیره، RTL) که فیلد آماده، دیالوگ مستقل و خروجی فرمت‌های مختلف را نشان می‌دهد:

```bash
./gradlew :sample:assembleDebug
```

فایل APK نمونه در Releases با نام `datepicker-sample-vX.Y.Z-debug.apk` نیز پیوست می‌شود.

## 🗂 نسخه‌گذاری و سازگاری

- نسخه‌ها از **Semantic Versioning** (`vMAJOR.MINOR.PATCH`) پیروی می‌کنند.
- هر نسخه یک **تگ Git** تغییرناپذیر و یک **GitHub Release** با فایل‌های AAR، سورس و APK نمونه دارد. **نسخه‌های قبلی هرگز حذف یا بازنویسی نمی‌شوند.**
- **سازگاری عقب‌رو:** در نسخه‌های `1.x` هیچ API عمومی حذف یا تغییر نمی‌کند؛ قابلیت‌های جدید فقط اضافه می‌شوند و موارد قدیمی در صورت نیاز deprecate می‌شوند. تغییرات ناسازگار فقط در نسخه `2.0.0` انجام می‌شوند.
- تغییرات هر نسخه در [CHANGELOG.md](CHANGELOG.md) ثبت می‌شود و روند انتشار در [docs/RELEASING.md](docs/RELEASING.md) توضیح داده شده است.

## 📄 مجوز

این پروژه با مجوز [MIT](LICENSE) منتشر شده است؛ استفاده، تغییر و توزیع آن برای همه آزاد است. مشارکت و توسعه بیشتر مورد استقبال است.

فونت [وزیرمتن](https://github.com/rastikerdar/vazirmatn) (مجوز OFL) فقط در اپ نمونه استفاده شده است.
