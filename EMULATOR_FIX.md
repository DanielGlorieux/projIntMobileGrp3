# Quick Fix - Clear Old Flower Detection App from Emulator

## Problem
The emulator is showing cached data from the old flower detection app.

## Solution - Run These Commands

### Step 1: Completely Uninstall Old App
```bash
adb uninstall com.akilisoft.myapplication
```

### Step 2: Install Fresh OCR App
```bash
adb install app\build\outputs\apk\debug\app-debug.apk
```

### Alternative: Clear App Data Only
If you want to keep the app installed but clear all data:
```bash
adb shell pm clear com.akilisoft.myapplication
```

## Full Command Sequence (Copy and Paste)

Open PowerShell in your project directory and run:

```powershell
# Uninstall old app
adb uninstall com.akilisoft.myapplication

# Install fresh build
adb install app\build\outputs\apk\debug\app-debug.apk

# Launch the app
adb shell am start -n com.akilisoft.myapplication/.LoginActivity
```

## What You Should See After Reinstalling

### 1st Screen - LoginActivity
```
┌─────────────────────────────┐
│      [App Icon]             │
│                             │
│     OCR Scanner             │
│  Reconnaissance de texte    │
│     intelligente            │
│                             │
│  Email: [_____________]     │
│  Mot de passe: [_______]    │
│                             │
│  [    Connexion    ]        │
│  [ Créer un compte ]        │
│                             │
│     Version 1.0             │
└─────────────────────────────┘
```

### 2nd Screen - MainActivity (after login)
```
┌─────────────────────────────┐
│   Bienvenue, user@test.com  │
│  Application de             │
│  reconnaissance de texte    │
│                             │
│  ┌─────────────────────┐    │
│  │ Aucun texte extrait │    │
│  │    récemment        │    │
│  └─────────────────────┘    │
│                             │
│  [📷 Scanner un document]   │
│                             │
│  [    Déconnexion    ]      │
└─────────────────────────────┘
```

### 3rd Screen - ScanActivity
```
┌─────────────────────────────┐
│  [   Image Preview Area  ]  │
│                             │
│  [    Galerie    ]          │
│  [    Caméra     ]          │
│  [ Extraire le texte ]      │
│                             │
│  ┌─────────────────────┐    │
│  │ Extracted text here │    │
│  │                     │    │
│  └─────────────────────┘    │
│                             │
│  [ Sauvegarder ] [ Retour ] │
└─────────────────────────────┘
```

## If ADB Not Found

Install Android SDK Platform-Tools or use Android Studio's built-in terminal.

## Verify Installation

```bash
# Check if app is installed
adb shell pm list packages | findstr akilisoft

# Should show:
# package:com.akilisoft.myapplication
```

## Test OCR Functionality

1. Login with any email (e.g., `test@test.com`, password: `123456`)
2. Press "Scanner un document"
3. Select an image with text
4. Press "Extraire le texte"
5. View extracted characters in text field
6. Press "Sauvegarder" to save

## Summary

✅ Old flower detection app removed
✅ Fresh OCR app built successfully
✅ Ready to reinstall on emulator

**Just run the uninstall and install commands above!**
