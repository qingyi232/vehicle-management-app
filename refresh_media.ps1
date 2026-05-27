$ErrorActionPreference = "Continue"

Write-Host "============================================"
Write-Host "  Refresh Emulator Media (Gallery)"
Write-Host "============================================"
Write-Host ""

$adb = $null

# Method 1: read SDK path from local.properties
$propFile = Join-Path $PSScriptRoot "local.properties"
if (Test-Path $propFile) {
    $lines = Get-Content $propFile
    foreach ($line in $lines) {
        if ($line -match '^sdk\.dir=(.+)$') {
            $raw = $Matches[1]
            $raw = $raw -replace '\\:',':'
            $raw = $raw -replace '\\\\','\'
            try {
                if (Test-Path $raw) {
                    $candidate = Join-Path $raw "platform-tools\adb.exe"
                    if (Test-Path $candidate) {
                        $adb = $candidate
                        break
                    }
                }
            } catch {
                # drive not found, skip
            }
        }
    }
}

# Method 2: default path
if (-not $adb) {
    $candidate = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (Test-Path $candidate) {
        $adb = $candidate
    }
}

# Method 3: scan common SDK locations on all drives
if (-not $adb) {
    $commonPaths = @(
        "Android\Sdk\platform-tools\adb.exe",
        "Android\platform-tools\adb.exe",
        "Android SDK\platform-tools\adb.exe",
        "AndroidSDK\platform-tools\adb.exe"
    )
    $drives = (Get-PSDrive -PSProvider FileSystem).Root
    foreach ($drive in $drives) {
        foreach ($p in $commonPaths) {
            $candidate = Join-Path $drive $p
            if (Test-Path $candidate) {
                $adb = $candidate
                break
            }
        }
        if ($adb) { break }
        # also check Users folders on this drive
        $usersDir = Join-Path $drive "Users"
        if (Test-Path $usersDir) {
            foreach ($userDir in (Get-ChildItem $usersDir -Directory -ErrorAction SilentlyContinue)) {
                $candidate = Join-Path $userDir.FullName "AppData\Local\Android\Sdk\platform-tools\adb.exe"
                if (Test-Path $candidate) {
                    $adb = $candidate
                    break
                }
            }
        }
        if ($adb) { break }
    }
}

# Method 4: search PATH
if (-not $adb) {
    $found = Get-Command adb.exe -ErrorAction SilentlyContinue
    if ($found) {
        $adb = $found.Source
    }
}

# Method 5: ask user
if (-not $adb) {
    Write-Host "[!] Cannot find adb automatically." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Open Android Studio -> File -> Settings -> search 'Android SDK'"
    Write-Host "Copy the 'Android SDK Location' path and paste below."
    Write-Host ""
    $userSdk = Read-Host "Paste your SDK path here"
    $candidate = Join-Path $userSdk "platform-tools\adb.exe"
    if (Test-Path $candidate) {
        $adb = $candidate
    }
}

if (-not $adb) {
    Write-Host "[ERROR] adb.exe not found. Please check your Android SDK installation." -ForegroundColor Red
    exit 1
}

Write-Host "[OK] Found adb: $adb" -ForegroundColor Green
Write-Host ""

# Check emulator
$devices = & $adb devices 2>&1 | Out-String
if ($devices -notmatch "emulator") {
    Write-Host "[ERROR] No running emulator detected!" -ForegroundColor Red
    Write-Host "Please start the emulator in Android Studio first, then re-run this script."
    exit 1
}

Write-Host "[1/2] Triggering media scan..."
& $adb shell content call --uri content://media/none --method scan_volume --arg external_primary

Write-Host "[2/2] Broadcasting media scanner for Download folder..."
& $adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/

Write-Host ""
Write-Host "============================================"
Write-Host "  Done! Check the emulator gallery or app."
Write-Host "============================================"
