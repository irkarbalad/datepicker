#Requires -Version 5.1
<#
.SYNOPSIS
    Publishes a new datepicker library release: pushes main, creates an annotated tag and
    lets GitHub Actions build the AAR and attach release assets to a new GitHub Release.
.DESCRIPTION
    Never rewrites history and never deletes or overwrites old releases/assets.
    The version is read from datepicker/build.gradle.kts (version = "X.Y.Z").
    Every run must use a new, higher version.
#>
[CmdletBinding()]
param(
    [switch]$SkipBuild,
    [string]$GradleInitScript = ""
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $repoRoot

$owner = "irkarbalad"
$repo = "datepicker"

$gradleFile = Join-Path $repoRoot "datepicker\build.gradle.kts"
$gradleContent = Get-Content $gradleFile -Raw
if ($gradleContent -notmatch '(?m)^version\s*=\s*"([^"]+)"') {
    throw "Could not read version from datepicker/build.gradle.kts"
}
$version = $Matches[1]
$tag = "v$version"
Write-Host "Preparing datepicker $tag ..." -ForegroundColor Cyan

# 1. Must be on main
$branch = (git rev-parse --abbrev-ref HEAD).Trim()
if ($branch -ne "main") { throw "Releases must be made from 'main' (current: $branch)" }

# 2. Clean working tree
$status = git status --porcelain
if ($status) { throw "Working tree is not clean. Commit your changes first:`n$status" }

# 3. Tag must be new locally and remotely (old versions are immutable)
if (git tag --list $tag) { throw "Tag $tag already exists locally. Bump version first." }
if (git ls-remote --tags origin "refs/tags/$tag") { throw "Tag $tag already exists on origin. Bump version first." }

# 4. Optional local verification build (assets are built by GitHub Actions)
if (-not $SkipBuild) {
    if (-not $env:JAVA_HOME) {
        $candidates = @(
            "D:\Program Files\Android\Android Studio\jbr",
            "$env:LOCALAPPDATA\Programs\Android Studio\jbr",
            "C:\Program Files\Android\Android Studio\jbr"
        )
        $jbr = $candidates | Where-Object { Test-Path $_ } | Select-Object -First 1
        if ($jbr) { $env:JAVA_HOME = $jbr }
    }
    $gradleArgs = @()
    if ($GradleInitScript) { $gradleArgs += @("-I", $GradleInitScript) }
    & .\gradlew.bat @gradleArgs testDebugUnitTest :datepicker:assembleRelease :sample:assembleDebug --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle build failed." }
}

# 5. Push main, then the new annotated tag. Pushing the tag triggers the
#    "Release AAR" workflow which builds the assets and attaches them to the GitHub Release.
git push origin main
if ($LASTEXITCODE -ne 0) { throw "git push origin main failed." }

git tag -a $tag -m "datepicker $tag"
if ($LASTEXITCODE -ne 0) { throw "Creating tag $tag failed." }

git push origin $tag
if ($LASTEXITCODE -ne 0) { throw "Pushing tag $tag failed." }

Write-Host ""
Write-Host "Tag $tag pushed. GitHub Actions is now building and attaching the release assets." -ForegroundColor Green
Write-Host "Actions:  https://github.com/$owner/$repo/actions/workflows/release.yml"
Write-Host "Releases: https://github.com/$owner/$repo/releases/tag/$tag"
