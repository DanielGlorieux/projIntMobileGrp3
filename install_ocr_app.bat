@echo off
setlocal

echo ============================================
echo  OCR App - Uninstall and Reinstall Script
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
    echo SOLUTION ALTERNATIVE - Installez depuis Android Studio:
    echo 1. Ouvrez Android Studio
    echo 2. Ouvrez ce projet
    echo 3. Lancez l'emulateur (AVD Manager)
    echo 4. Cliquez sur le bouton Run (icone play verte) ou Shift+F10
    echo.
    echo L'app sera automatiquement installee sur l'emulateur.
    echo.
    pause
    exit /b 1
)

echo ADB: %ADB%
echo.

echo Step 1: Clearing logcat...
"%ADB%" logcat -c
echo.

echo Step 2: Uninstalling old app...
"%ADB%" uninstall com.akilisoft.myapplication
echo.

echo Step 3: Installing fresh OCR app...
"%ADB%" install -r app\build\outputs\apk\debug\app-debug.apk
echo.

if errorlevel 1 (
    echo.
    echo ERREUR: Impossible d'installer l'APK!
    echo.
    echo Verifications:
    echo 1. L'emulateur est-il lance?
    echo 2. Le projet est-il build? (executez d'abord: gradlew.bat assembleDebug)
    echo.
    pause
    exit /b 1
)

echo Step 4: Launching the app...
"%ADB%" shell am start -n com.akilisoft.myapplication/.LoginActivity
echo.

echo ============================================
echo  Installation Complete!
echo ============================================
echo.
echo You should now see the LoginActivity screen with:
echo   - Title: "OCR Scanner"
echo   - Subtitle: "Reconnaissance de texte intelligente"
echo   - Email and Password fields
echo   - Login and Register buttons
echo.
echo If the app crashes, check the logs with:
echo   "%ADB%" logcat ^| findstr "akilisoft"
echo.
pause
