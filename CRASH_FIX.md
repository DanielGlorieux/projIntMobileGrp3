# App Crash Fix - Troubleshooting Guide

## Problem
The app closes suddenly after clicking "Scanner un document" button on MainActivity.

## Changes Made to Fix

### 1. Enhanced Error Handling in ScanActivity
Added better exception handling to prevent crashes:
```java
try {
    textRecognizer = new TextRecognizer(getAssets());
    Toast.makeText(this, "Modèle OCR chargé avec succès", Toast.LENGTH_SHORT).show();
} catch (IOException e) {
    e.printStackTrace();
    Toast.makeText(this, "Erreur lors du chargement du modèle OCR: " + e.getMessage(), Toast.LENGTH_LONG).show();
    btnExtract.setEnabled(false);
} catch (Exception e) {
    e.printStackTrace();
    Toast.makeText(this, "Erreur inattendue: " + e.getMessage(), Toast.LENGTH_LONG).show();
    btnExtract.setEnabled(false);
}
```

### 2. Added Logging in TextRecognizer
Added debug logging to track model loading:
```java
android.util.Log.d("TextRecognizer", "Model loaded successfully. Labels count: " + labels.size());
```

## How to Diagnose the Crash

### Method 1: Run the debug script (RECOMMENDED)
1. Open `debug_crash.bat`
2. Reproduce the crash
3. Check the console output for error messages

### Method 2: Manual logcat
Open PowerShell and run:
```powershell
# Watch live logs
adb logcat -v time | findstr "akilisoft"

# Or capture crash specifically
adb logcat -v time | findstr "AndroidRuntime FATAL"
```

### Method 3: From Android Studio
1. Open the project in Android Studio
2. Click on "Logcat" tab at the bottom
3. Filter by "akilisoft" or "Error"
4. Run the app and reproduce the crash
5. Check the error messages

## Common Causes & Solutions

### Issue 1: TensorFlow Lite Model Loading Error
**Symptoms**: App crashes immediately when opening ScanActivity

**Solution**:
- Check if `ocr_model.tflite` exists in `app/src/main/assets/`
- Verify model file is not corrupted (should be ~406 KB)
- Reinstall the app

### Issue 2: Missing Permissions
**Symptoms**: App crashes when clicking camera/gallery buttons

**Solution**: The app should request permissions at runtime. If it doesn't:
```xml
<!-- In AndroidManifest.xml (already added) -->
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

### Issue 3: Out of Memory
**Symptoms**: App crashes when loading large images

**Solution**:
- Use smaller images
- The app should handle this automatically through image resizing

### Issue 4: Activity Not Declared
**Symptoms**: App crashes with "Unable to find explicit activity class"

**Solution**: Check AndroidManifest.xml has ScanActivity declared:
```xml
<activity
    android:name=".ScanActivity"
    android:exported="false" />
```

## Installation Steps (After Fix)

1. **Rebuild the app**:
   ```bash
   .\gradlew.bat assembleDebug
   ```

2. **Install using the script**:
   - Double-click `install_ocr_app.bat`
   - OR run from Android Studio (Shift+F10)

3. **Test the app**:
   - Login with any credentials
   - Click "Scanner un document"
   - You should see success toast: "Modèle OCR chargé avec succès"
   - If you see an error toast, the model failed to load

## What Should Happen (Expected Behavior)

### When Opening ScanActivity:
1. Screen loads successfully
2. Toast message appears: "Modèle OCR chargé avec succès"
3. You see:
   - Title: "Scanner un document"
   - Image preview area (with gallery icon)
   - "Galerie" and "Caméra" buttons
   - "Extraire le texte" button
   - Text extraction field
   - "Sauvegarder" and "Retour" buttons

### If Model Fails to Load:
1. Screen still loads (no crash)
2. Error toast appears with detailed error message
3. "Extraire le texte" button is disabled
4. Other buttons still work
5. You can press "Retour" to go back

## Testing Checklist

After reinstalling:
- [ ] App launches successfully
- [ ] Login screen appears
- [ ] Can login/register
- [ ] MainActivity appears with welcome message
- [ ] Click "Scanner un document" button
- [ ] ScanActivity opens WITHOUT crashing
- [ ] See success toast OR error toast (not a crash)
- [ ] All buttons are visible
- [ ] Can press "Retour" to go back

## Files Modified

1. **ScanActivity.java**
   - Added comprehensive error handling
   - Added success/error toast messages
   - Disabled extract button if model fails to load

2. **TextRecognizer.java**
   - Added debug logging
   - Better error messages
   - Wrapped model loading in try-catch

3. **install_ocr_app.bat**
   - Added logcat clearing
   - Added -r flag for reinstall

4. **debug_crash.bat** (NEW)
   - Script to watch crash logs in real-time

## Rebuild and Test

```bash
# Clean and rebuild
.\gradlew.bat clean
.\gradlew.bat assembleDebug

# Install
.\install_ocr_app.bat

# If it still crashes, run the debug script
.\debug_crash.bat
# Then reproduce the crash and send me the log output
```

## Next Steps

1. **Install the updated APK** using `install_ocr_app.bat`
2. **Test the app** - click "Scanner un document"
3. **If it still crashes**:
   - Run `debug_crash.bat`
   - Reproduce the crash
   - Share the error message from the log
4. **If it opens successfully**:
   - You should see a success toast
   - The OCR functionality should work

## Expected Log Output (Success)

When ScanActivity opens successfully, you should see in logcat:
```
D/TextRecognizer: Model loaded successfully. Labels count: 47
```

## Expected Log Output (Error)

If model fails to load, you'll see:
```
E/TextRecognizer: Error loading model
    java.io.IOException: Failed to load OCR model: [specific error]
```

## Summary

✅ **Added error handling** to prevent crashes
✅ **Added logging** for debugging
✅ **Added toast messages** for user feedback
✅ **Disabled extract button** if model fails
✅ **Created debug script** to capture logs

The app should now open ScanActivity without crashing, even if the model fails to load.
