# Guide d'Installation - Méthode Android Studio

## Problème
Les scripts batch ne trouvent pas ADB (Android Debug Bridge).

## Solution Simple - Utiliser Android Studio

### Étape 1: Ouvrir le Projet
1. Lancez **Android Studio**
2. Cliquez sur **File** → **Open**
3. Naviguez vers: `C:\Users\danie\Desktop\TP2_CLASSIFICATION_TENSOFLOW\Tp2_android_basique\MyApplication2`
4. Cliquez **OK**

### Étape 2: Lancer l'Émulateur
1. Cliquez sur l'icône **Device Manager** (téléphone avec Android)
2. Ou **Tools** → **Device Manager**
3. Sélectionnez votre émulateur
4. Cliquez sur le bouton **Play** ▶ pour le lancer
5. Attendez que l'émulateur démarre complètement

### Étape 3: Installer l'App
1. En haut à droite, vérifiez que votre émulateur est sélectionné dans la liste déroulante
2. Cliquez sur le bouton **Run** (icône play verte) ▶
3. Ou appuyez sur **Shift + F10**

Android Studio va:
- ✓ Compiler le projet (si nécessaire)
- ✓ Désinstaller l'ancienne version
- ✓ Installer la nouvelle version
- ✓ Lancer l'application automatiquement

### Étape 4: Tester l'App
1. L'app devrait s'ouvrir sur **LoginActivity**
2. Connectez-vous avec n'importe quel email/mot de passe
3. Cliquez sur **"Scanner un document"**
4. Vérifiez le message toast:
   - ✅ "Modèle OCR chargé avec succès" = **Fonctionne!**
   - ❌ "Erreur lors du chargement du modèle OCR" = **Voir logs**

### Étape 5: Voir les Logs (si nécessaire)
1. En bas d'Android Studio, cliquez sur l'onglet **Logcat**
2. Dans le filtre de recherche, tapez: `TextRecognizer`
3. Reproduisez le problème (cliquez sur "Scanner un document")
4. Copiez les messages d'erreur qui apparaissent

## Alternative - Scripts Batch avec ADB trouvé automatiquement

J'ai mis à jour les scripts pour trouver ADB automatiquement:

### Option 1: Installation avec Monitoring
```bash
install_and_monitor.bat
```
Ce script va:
- Chercher ADB dans les emplacements standards
- Installer l'app
- Afficher les logs en temps réel

### Option 2: Installation Simple
```bash
install_ocr_app.bat
```

Si ADB n'est toujours pas trouvé, le script affichera un message vous guidant vers Android Studio.

## Installer ADB Manuellement (Optionnel)

Si vous voulez utiliser ADB en ligne de commande:

### Télécharger Platform Tools
1. Allez sur: https://developer.android.com/tools/releases/platform-tools
2. Téléchargez **platform-tools** pour Windows
3. Extrayez dans: `C:\Android\platform-tools`
4. Ajoutez au PATH Windows:
   - Ouvrez **Paramètres système avancés**
   - **Variables d'environnement**
   - Éditez **Path**
   - Ajoutez: `C:\Android\platform-tools`
   - Cliquez **OK**

### Vérifier l'Installation
```bash
adb version
# Devrait afficher: Android Debug Bridge version X.X.X
```

## Vérification que l'Émulateur est Connecté

Depuis Android Studio Terminal ou PowerShell:
```bash
adb devices
```

Devrait afficher:
```
List of devices attached
emulator-5554    device
```

Si vous voyez `unauthorized`, acceptez la connexion USB debugging sur l'émulateur.

## Résumé - Méthodes d'Installation

| Méthode | Avantages | Quand l'utiliser |
|---------|-----------|------------------|
| **Android Studio Run** | ✅ Le plus simple<br>✅ Pas besoin d'ADB<br>✅ Recompile automatiquement | **RECOMMANDÉ** - Toujours |
| **install_and_monitor.bat** | ✅ Affiche les logs<br>✅ Trouve ADB auto | Quand vous voulez voir les logs |
| **install_ocr_app.bat** | ✅ Installation rapide | Installation sans logs |
| **ADB manuel** | ✅ Contrôle total | Pour développement avancé |

## Commandes Utiles Android Studio

| Raccourci | Action |
|-----------|--------|
| **Shift + F10** | Run (Installer l'app) |
| **Shift + F9** | Debug |
| **Ctrl + F9** | Compile seulement |
| **Alt + 6** | Ouvrir Logcat |

## Dépannage

### Problème: "No devices found"
**Solution**: 
1. Vérifiez que l'émulateur est lancé
2. Dans Android Studio: **Tools** → **Device Manager**
3. Lancez un émulateur

### Problème: "Installation failed"
**Solution**:
1. **Build** → **Clean Project**
2. **Build** → **Rebuild Project**
3. Réessayez l'installation

### Problème: "Emulator is slow"
**Solution**:
1. Fermez les autres applications
2. Dans AVD Manager, augmentez la RAM de l'émulateur
3. Activez l'accélération matérielle (HAXM ou Hyper-V)

## Prochaines Étapes

1. ✅ Ouvrez le projet dans Android Studio
2. ✅ Lancez l'émulateur
3. ✅ Cliquez sur Run (Shift+F10)
4. ✅ Testez la fonctionnalité OCR
5. ✅ Si erreur, vérifiez Logcat et envoyez-moi les logs

**La méthode Android Studio est la plus fiable et la plus simple!** 🎯
