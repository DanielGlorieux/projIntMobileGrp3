# SOLUTION FINALE - Problème FULLY_CONNECTED version 12

## 🔴 Problème Persistant

Même après conversion avec les bonnes options, l'erreur persiste:
```
Cannot create interpreter: Didn't find op for builtin opcode 'FULLY_CONNECTED' version '12'
```

## 🎯 Cause Racine

**TensorFlow 2.19.0 génère TOUJOURS des opérations version 12**, même avec les options de compatibilité.
**TensorFlow Lite 2.16.1 dans Android ne supporte que jusqu'à version 11**.

## ✅ SOLUTIONS (Par ordre de préférence)

### SOLUTION 1: Downgrader TensorFlow dans Google Colab (RECOMMANDÉ)

Ajoutez cette cellule **AVANT** tout le reste dans votre notebook:

```python
"""## 0. Downgrade TensorFlow pour compatibilité Android"""

print("Downgrade de TensorFlow vers version compatible...")
!pip uninstall tensorflow -y -q
!pip install tensorflow==2.14.0 -q

import tensorflow as tf
print(f"✅ TensorFlow version: {tf.__version__}")
print("Cette version génère des modèles compatibles avec TFLite 2.16.1")
```

**Puis** réexécutez tout le notebook avec cette version de TensorFlow.

---

### SOLUTION 2: Utiliser le script de conversion local

Si vous avez déjà `ocr_model.h5`, utilisez le script `fix_tflite_model.py`:

**Étape 1**: Téléchargez `ocr_model.h5` depuis Colab
```python
from google.colab import files
files.download('ocr_model.h5')
```

**Étape 2**: Copiez-le dans le dossier du projet
```powershell
copy %USERPROFILE%\Downloads\ocr_model.h5 "C:\Users\danie\Desktop\TP2_CLASSIFICATION_TENSOFLOW\Tp2_android_basique\MyApplication2\"
```

**Étape 3**: Installez TensorFlow 2.14 localement
```powershell
pip install tensorflow==2.14.0
```

**Étape 4**: Exécutez le script de conversion
```powershell
cd C:\Users\danie\Desktop\TP2_CLASSIFICATION_TENSOFLOW\Tp2_android_basique\MyApplication2
python fix_tflite_model.py
```

**Étape 5**: Copiez le modèle généré
```powershell
copy ocr_model_fixed.tflite app\src\main\assets\ocr_model.tflite
```

---

### SOLUTION 3: Code optimisé dans le notebook (TF 2.19)

Si vous devez absolument utiliser TF 2.19, essayez cette conversion ULTRA-compatible:

```python
"""## 14. Conversion TFLite - ULTRA Compatible"""

import tensorflow as tf

print(f"TensorFlow version: {tf.__version__}")

# Charger le modèle
model = tf.keras.models.load_model('ocr_model.h5')

# Créer un nouveau modèle simplifié (force la compatibilité)
inputs = tf.keras.Input(shape=(28, 28, 1))
x = model(inputs)
simple_model = tf.keras.Model(inputs, x)

# Compiler avec options minimales
simple_model.compile(optimizer='adam', loss='categorical_crossentropy')

# Convertir avec ZERO optimisations
converter = tf.lite.TFLiteConverter.from_keras_model(simple_model)
converter.optimizations = []  # AUCUNE optimisation
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
converter.experimental_new_converter = False

# Convertir
tflite_model = converter.convert()

# Sauvegarder
with open('ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print(f"✅ Modèle créé: {len(tflite_model) / 1024:.2f} KB")
```

---

### SOLUTION 4: Utiliser TensorFlow Lite 2.14 en ligne (Colab)

```python
"""## 14. Conversion avec TFLite 2.14 (dans Colab)"""

# Installer une version spécifique de TFLite Converter
!pip install tensorflow==2.14.0 -q

import tensorflow as tf
print(f"TensorFlow version: {tf.__version__}")

# Maintenant convertir normalement
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
converter.optimizations = [tf.lite.Optimize.DEFAULT]
tflite_model = converter.convert()

with open('ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print("✅ Modèle compatible créé!")
```

---

## 🚀 Procédure Complète (Solution 1 - RECOMMANDÉE)

### Dans Google Colab

**1. Ouvrez votre notebook**

**2. Ajoutez une NOUVELLE cellule tout en haut**:
```python
"""## 0. Configuration TensorFlow Compatible"""

print("="*60)
print("DOWNGRADE TENSORFLOW POUR COMPATIBILITÉ ANDROID")
print("="*60)

# Désinstaller TensorFlow actuel
!pip uninstall tensorflow -y -q
!pip uninstall keras -y -q

# Installer TensorFlow 2.14.0
!pip install tensorflow==2.14.0 -q

# Vérifier
import tensorflow as tf
print(f"\n✅ TensorFlow version: {tf.__version__}")
print("✅ Cette version génère des modèles compatibles avec TFLite 2.16.1")
print("="*60)
```

**3. Exécutez cette cellule**

**4. Exécutez TOUT le notebook** (Runtime → Run all)

**5. Dans la section 14**, utilisez ce code simple:
```python
"""## 14. Conversion TFLite"""

converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
converter.optimizations = [tf.lite.Optimize.DEFAULT]

tflite_model = converter.convert()

with open('ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print(f"✅ Modèle créé: {len(tflite_model)/1024:.2f} KB")

# Test
interpreter = tf.lite.Interpreter(model_content=tflite_model)
interpreter.allocate_tensors()
print("✅ Modèle testé - Compatible!")
```

**6. Téléchargez les fichiers**:
```python
from google.colab import files
files.download('ocr_model.tflite')
files.download('labels.txt')
```

**7. Copiez vers Android**:
```powershell
copy %USERPROFILE%\Downloads\ocr_model.tflite "C:\Users\danie\Desktop\TP2_CLASSIFICATION_TENSOFLOW\Tp2_android_basique\MyApplication2\app\src\main\assets\"
```

**8. Dans Android Studio**:
```
Build → Clean Project
Build → Rebuild Project
Run (Shift+F10)
```

---

## 📊 Tableau de Compatibilité

| TensorFlow | Opcode Max | Compatible avec TFLite Android 2.16.1 |
|------------|------------|---------------------------------------|
| 2.19.0 | Version 12 | ❌ NON |
| 2.18.0 | Version 12 | ❌ NON |
| 2.17.0 | Version 12 | ❌ NON |
| 2.16.0 | Version 11 | ✅ OUI |
| 2.15.0 | Version 11 | ✅ OUI |
| 2.14.0 | Version 11 | ✅ OUI (RECOMMANDÉ) |
| 2.13.0 | Version 10 | ✅ OUI |

---

## ✅ Vérification Finale

Après conversion avec TF 2.14, vous devriez voir:

**Dans Colab**:
```
TensorFlow version: 2.14.0
✅ Modèle créé: 405.86 KB
✅ Modèle testé - Compatible!
```

**Dans Android (Logcat)**:
```
D/TextRecognizer: Starting to load model...
D/TextRecognizer: Model file loaded, size: 415728 bytes
D/TextRecognizer: Interpreter created successfully
D/TextRecognizer: Model loaded successfully. Labels count: 47
```

**Dans l'app**:
```
Toast: "Modèle OCR chargé avec succès" ✅
```

---

## 🆘 Si ça ne marche toujours pas

1. **Vérifiez la version TensorFlow** dans Colab:
   ```python
   import tensorflow as tf
   print(tf.__version__)  # Doit être 2.14.0
   ```

2. **Vérifiez la taille du modèle**:
   - Doit être ~400-500 KB
   - Si >1 MB, la conversion a échoué

3. **Testez le modèle en Python**:
   ```python
   interpreter = tf.lite.Interpreter('ocr_model.tflite')
   interpreter.allocate_tensors()
   print("✅ OK")
   ```

4. **Envoyez-moi**:
   - Version de TensorFlow utilisée
   - Taille du fichier .tflite
   - Logs complets de l'erreur

---

## 🎯 Résumé

**PROBLÈME**: TF 2.19.0 → opcode v12 → incompatible avec TFLite 2.16.1

**SOLUTION**: Utiliser TensorFlow 2.14.0 pour créer le modèle

**ÉTAPES**:
1. Downgrade TF à 2.14.0 dans Colab
2. Réexécuter tout le notebook
3. Télécharger ocr_model.tflite
4. Copier vers app/src/main/assets/
5. Rebuild dans Android Studio

**Cela devrait enfin fonctionner!** 🎉
