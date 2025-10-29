@echo off
setlocal

echo ============================================
echo  OCR App - Install and Monitor Logs
echo ============================================
echo.

echo Recherche d'ADB...
set ADB=
if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe
    echo ADB trouve: Android SDK
) else if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\adb.exe" (
    set ADB=%ProgramFiles%\Android\Android Studio\jbr\bin\adb.exe
    echo ADB trouve: Android Studio
) else if exist "C:\Android\sdk\platform-tools\adb.exe" (
    set ADB=C:\Android\sdk\platform-tools\adb.exe
    echo ADB trouve: C:\Android
) else (
    echo.
    echo ERREUR: ADB non trouve!
    echo.
    echo Pour installer l'app manuellement depuis Android Studio:
    echo 1. Ouvrez le projet dans Android Studio
    echo 2. Lancez l'emulateur
    echo 3. Cliquez sur Run (Shift+F10)
    echo.
    echo OU installez Android Platform Tools:
    echo https://developer.android.com/tools/releases/platform-tools
    echo.
    pause
    exit /b 1
)

echo ADB: %ADB%
echo.

echo Step 1: Clearing old logs...
"%ADB%" logcat -c
echo.

echo Step 2: Uninstalling old app...
"%ADB%" uninstall com.akilisoft.myapplication
echo.

echo Step 3: Installing new APK...
"%ADB%" install -r app\build\outputs\apk\debug\app-debug.apk
echo.

if errorlevel 1 (
    echo.
    echo ERREUR lors de l'installation!
    echo Verifiez que l'emulateur est lance.
    echo.
    pause
    exit /b 1
)

echo Step 4: Starting log monitoring...
echo Logs will appear below. Watch for TextRecognizer messages.
echo.
echo ============================================
echo  Watching Logs - Press Ctrl+C to stop
echo ============================================
echo.

start "" "%ADB%" shell am start -n com.akilisoft.myapplication/.LoginActivity

timeout /t 2 >nul

"%ADB%" logcat -v time TextRecognizer:D AndroidRuntime:E ScanActivity:D *:S
