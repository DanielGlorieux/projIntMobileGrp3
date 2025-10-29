# Diagnostic - Erreur de chargement du modèle OCR

## Corrections appliquées

### 1. Options TensorFlow Lite améliorées
```java
org.tensorflow.lite.Interpreter.Options options = new org.tensorflow.lite.Interpreter.Options();
options.setNumThreads(4);
options.setUseNNAPI(false); // Désactive NNAPI qui peut causer des problèmes
```

### 2. Logs détaillés ajoutés
- Log de la taille du fichier modèle
- Log de chaque étape du chargement
- Log des causes d'erreur détaillées

### 3. Configuration des assets explicite
- Ajout de `sourceSets` dans build.gradle.kts
- Configuration de packaging pour exclure les fichiers META-INF

## Étapes pour diagnostiquer

### Étape 1: Installer la nouvelle version
```bash
# Exécuter ce script
install_ocr_app.bat
```

### Étape 2: Capturer les logs détaillés

Ouvrez PowerShell et exécutez:
```powershell
# Effacer les anciens logs
adb logcat -c

# Lancer l'app
adb shell am start -n com.akilisoft.myapplication/.LoginActivity

# Capturer les logs en temps réel
adb logcat -v time | findstr "TextRecognizer"
```

### Étape 3: Reproduire l'erreur
1. Connectez-vous à l'app
2. Cliquez sur "Scanner un document"
3. Observez les logs dans PowerShell

### Ce que vous devriez voir (SUCCÈS):
```
D/TextRecognizer: Starting to load model...
D/TextRecognizer: Model file loaded, size: 415728 bytes
D/TextRecognizer: Interpreter created successfully
D/TextRecognizer: Model loaded successfully. Labels count: 47
```

### Ce que vous pourriez voir (ERREUR):
```
E/TextRecognizer: Error loading model: [Type d'erreur]
E/TextRecognizer: Error message: [Message détaillé]
E/TextRecognizer: Cause: [Cause racine]
```

## Causes possibles et solutions

### Erreur 1: "Unsupported model version"
**Cause**: Le modèle TFLite n'est pas compatible avec la version de TensorFlow Lite

**Solution**: Regénérer le modèle avec TensorFlow Lite 2.14.0
```python
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS,
    tf.lite.OpsSet.SELECT_TF_OPS
]
tflite_model = converter.convert()
```

### Erreur 2: "Model file not found"
**Cause**: Le fichier ocr_model.tflite n'est pas dans l'APK

**Solution**: Vérifier que le fichier existe
```bash
# Extraire l'APK et vérifier
unzip -l app/build/outputs/apk/debug/app-debug.apk | findstr "ocr_model"
```

### Erreur 3: "Out of memory"
**Cause**: Le modèle est trop gros pour la mémoire disponible

**Solution**: Augmenter la mémoire heap dans AndroidManifest.xml
```xml
<application
    android:largeHeap="true"
    ...>
```

### Erreur 4: "Operator not supported"
**Cause**: Le modèle utilise des opérations non supportées

**Solution**: Activer SELECT_TF_OPS lors de la conversion du modèle

## Test manuel du modèle

Pour vérifier si le modèle fonctionne, créez un test simple:

```java
// Dans ScanActivity onCreate(), après le try-catch
Button btnTestModel = new Button(this);
btnTestModel.setText("Test Model");
btnTestModel.setOnClickListener(v -> {
    try {
        AssetManager am = getAssets();
        AssetFileDescriptor afd = am.openFd("ocr_model.tflite");
        long size = afd.getLength();
        Toast.makeText(this, "Model size: " + size + " bytes", Toast.LENGTH_LONG).show();
    } catch (Exception e) {
        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }
});
```

## Vérification de l'APK

Pour vérifier que le modèle est bien dans l'APK:

```bash
# Windows PowerShell
Expand-Archive app\build\outputs\apk\debug\app-debug.apk -DestinationPath temp_apk
dir temp_apk\assets
# Doit afficher: ocr_model.tflite (405 KB) et labels.txt
```

## Alternative: Modèle simplifié

Si le problème persiste, créez un modèle de test simple:

```python
import tensorflow as tf
import numpy as np

# Modèle très simple pour tester
model = tf.keras.Sequential([
    tf.keras.layers.Input(shape=(28, 28, 1)),
    tf.keras.layers.Flatten(),
    tf.keras.layers.Dense(128, activation='relu'),
    tf.keras.layers.Dense(47, activation='softmax')
])

# Compiler
model.compile(optimizer='adam', loss='sparse_categorical_crossentropy')

# Convertir en TFLite
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
tflite_model = converter.convert()

# Sauvegarder
with open('test_model.tflite', 'wb') as f:
    f.write(tflite_model)
```

Puis remplacez `ocr_model.tflite` par `test_model.tflite` pour voir si le problème vient du modèle lui-même.

## Commande complète de diagnostic

```powershell
# Script complet
cd C:\Users\danie\Desktop\TP2_CLASSIFICATION_TENSOFLOW\Tp2_android_basique\MyApplication2

# 1. Rebuild
.\gradlew.bat assembleDebug

# 2. Vérifier les assets dans l'APK
powershell -Command "Add-Type -A 'System.IO.Compression.FileSystem'; [IO.Compression.ZipFile]::OpenRead('app\build\outputs\apk\debug\app-debug.apk').Entries | Where-Object { $_.FullName -like '*assets*' } | Select-Object FullName, Length"

# 3. Désinstaller et réinstaller
adb uninstall com.akilisoft.myapplication
adb install -r app\build\outputs\apk\debug\app-debug.apk

# 4. Effacer logs
adb logcat -c

# 5. Lancer l'app
adb shell am start -n com.akilisoft.myapplication/.LoginActivity

# 6. Suivre les logs
adb logcat -v time TextRecognizer:D AndroidRuntime:E *:S
```

## Envoyez-moi ces informations

Si l'erreur persiste, envoyez-moi:

1. **Les logs complets**:
   ```bash
   adb logcat -d > logs.txt
   ```

2. **Liste des fichiers dans l'APK**:
   ```bash
   unzip -l app\build\outputs\apk\debug\app-debug.apk > apk_contents.txt
   ```

3. **Le message d'erreur exact** affiché dans le toast

4. **Version de l'émulateur** et niveau d'API

Avec ces informations, je pourrai identifier le problème exact.
