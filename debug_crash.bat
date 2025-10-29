@echo off
echo ============================================
echo  OCR App - Debug Crash Script
echo ============================================
echo.

echo Watching logcat for errors...
echo Press Ctrl+C to stop watching logs
echo.
echo.

adb logcat -v time | findstr /I "akilisoft AndroidRuntime FATAL crash error exception"
