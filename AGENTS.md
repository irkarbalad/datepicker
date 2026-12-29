# Agent Instructions — datepicker

## Project
Standalone public Android library (Kotlin + Jetpack Compose/Material 3) extracted from the "چکام" (Chekam) app.
It provides a Jalali (Solar Hijri) date picker dialog, a ready-to-use date field, calendar conversion logic,
Persian digit utilities, and the full brand palette with customizable color tokens.
Package: `ir.irdvlpr.datepicker`. Maven coordinates: `ir.irdvlpr:datepicker`. Sample app: `sample/`.
Remote: `https://github.com/irkarbalad/datepicker.git` (public, branch `main`).
Original app repo: `https://github.com/irkarbalad/chekam.git` (keep the two copies of the date picker logic in sync when fixing bugs).

## Project layout
- `datepicker/` — the published Android library module (`version = "X.Y.Z"` in `datepicker/build.gradle.kts`).
  - `JalaliDate.kt`, `JalaliCalendar.kt`, `PersianDigits.kt` — pure Kotlin logic (no Android/Compose dependencies).
  - `JalaliDatePickerColors.kt` — `JalaliPickerPalette`, `JalaliDatePickerColors`, `JalaliDatePickerDefaults`.
  - `JalaliDatePickerDialog.kt` — the RTL date picker dialog.
  - `JalaliDateField.kt` — `JalaliDateFieldColors`, `JalaliDateFieldDefaults`, `JalaliDateField`, `JalaliDatePickerField`.
  - `src/test/...` — unit tests for calendar and digit logic.
- `sample/` — demo app using the library with Vazirmatn font and the Chekam color scheme.
- `scripts/release.ps1`, `.github/workflows/release.yml`, `docs/RELEASING.md`, `CHANGELOG.md`, `README.md`.

## Non-negotiable git & versioning rules
- **Every development cycle ends with a commit and push to `main`** on GitHub.
- **Never rewrite history**: no force-push, no rebasing/amending already-pushed commits, no deleting/recreating `main`.
- **Never delete, move or overwrite existing tags or GitHub Releases or their assets.** Every published version must stay downloadable forever.
- **Backward compatibility**: public API of published versions must keep working. In `1.x`, only add APIs or deprecate old ones — never remove or change existing signatures/behavior. A breaking change requires a new major version (`2.0.0`) and a migration note in `CHANGELOG.md`.
- Every release gets a **new higher SemVer version**:
  1. Bump `version = "X.Y.Z"` in `datepicker/build.gradle.kts`.
  2. Bump `versionCode`/`versionName` in `sample/build.gradle.kts` accordingly.
  3. Update `CHANGELOG.md` (`## [X.Y.Z] - YYYY-MM-DD`) and the version references in `README.md` (dependency/AAR file names).
  4. Commit on `main`, then run `scripts/release.ps1` (it pushes `main`, creates an annotated tag `vX.Y.Z` and pushes it).
  5. Pushing the tag triggers `.github/workflows/release.yml`, which builds and attaches `datepicker-vX.Y.Z.aar`, `datepicker-vX.Y.Z-sources.jar` and `datepicker-sample-vX.Y.Z-debug.apk` to a new GitHub Release. Do not overwrite old assets.
- **Never commit sensitive files**: `local.properties`, signing keys (`*.jks`, `*.keystore`, ...), `keystore.properties`, `.env`, tokens, `.idea/`, `.gradle/`, `build/`. `.gitignore` covers these; do not weaken it.
- Never store GitHub tokens in the repo. On this machine credentials live in Git Credential Manager and can be read with `git credential fill` for API calls.
- Do not commit APKs/AARs into git; attach them to GitHub Releases via the workflow. Uploads from this machine to GitHub are slow and reset — prefer GitHub Actions for assets.

## Build & test on this machine
- `JAVA_HOME` must point to Android Studio's JBR 21: `D:\Program Files\Android\Android Studio\jbr`.
- If `dl.google.com` is unreachable, a temp init script outside the repo adds a mirror/local repo; never commit it.
- Commands:
  - `.\gradlew.bat testDebugUnitTest` — unit tests (library).
  - `.\gradlew.bat :datepicker:assembleRelease` — builds `datepicker/build/outputs/aar/datepicker-release.aar`.
  - `.\gradlew.bat :datepicker:publishToMavenLocal` — publishes `ir.irdvlpr:datepicker:X.Y.Z` to `~/.m2/repository` (includes sources jar).
  - `.\gradlew.bat :sample:assembleDebug` — builds the demo APK.
- No `gh` CLI is installed locally; use the GitHub REST API via PowerShell and a token from `git credential fill`.
- Do not run `git init`/re-init; the folder is already a clone of the remote with history.

## Code rules
- Keep the library UI dependency-light: Compose runtime/ui/foundation/material3/material-icons-extended + core-ktx/lifecycle-runtime-compose only.
- The dialog and field must always render RTL (`LocalLayoutDirection provides LayoutDirection.Rtl`) regardless of host app direction.
- Keep all visual tokens customizable through `JalaliDatePickerColors` / `JalaliDateFieldColors`; defaults must reproduce the exact Chekam palette (`JalaliPickerPalette`).
- Day numbers must always use Persian digits; weekends (Friday) use the weekend color; today gets a 1.5dp ring when not selected.
- When changing calendar logic, keep leap-year detection consistent via round-trip conversion and extend `JalaliCalendarTest`.
- `minSdk` is 26 (uses `java.time.LocalDate`); do not lower it without desugaring.
