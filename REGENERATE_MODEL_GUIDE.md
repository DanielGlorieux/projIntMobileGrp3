# Guide - Régénérer le Modèle OCR Compatible

## Problème
Le modèle `ocr_model.tflite` actuel n'est pas compatible avec TensorFlow Lite 2.16.1.
Même après la mise à jour, l'erreur persiste: "Failed to load OCR model"

## Solution
Vous devez **régénérer le modèle** en utilisant les bonnes options de conversion.

## Option 1 : Conversion Compatible (RECOMMANDÉE)

Ajoutez ce code à la fin de votre notebook d'entraînement (`OCR_Text_Recognition_Training.ipynb`):

```python
import tensorflow as tf
import numpy as np

# Après avoir entraîné votre modèle EMNIST
# model = votre modèle Keras déjà entraîné

print("=== Conversion du modèle en TFLite compatible ===")
print(f"TensorFlow version: {tf.__version__}")

# Option 1: Conversion standard (essayez d'abord celle-ci)
converter = tf.lite.TFLiteConverter.from_keras_model(model)

# Options pour compatibilité maximale
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS  # Opérations de base uniquement
]

# Optimisations
converter.optimizations = [tf.lite.Optimize.DEFAULT]

# Forcer float32 (pas de quantization)
converter.target_spec.supported_types = []

# Convertir
try:
    tflite_model = converter.convert()
    print("✅ Conversion réussie!")
except Exception as e:
    print(f"❌ Erreur: {e}")
    print("\nEssayez Option 2 ci-dessous...")
    raise

# Sauvegarder
output_path = 'ocr_model.tflite'
with open(output_path, 'wb') as f:
    f.write(tflite_model)

print(f"\n✅ Modèle sauvegardé: {output_path}")
print(f"   Taille: {len(tflite_model) / 1024:.2f} KB")

# Tester le modèle
print("\n=== Test du modèle ===")
interpreter = tf.lite.Interpreter(model_content=tflite_model)
interpreter.allocate_tensors()

input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print(f"✅ Input shape: {input_details[0]['shape']}")
print(f"✅ Output shape: {output_details[0]['shape']}")

# Test avec des données aléatoires
test_input = np.random.rand(1, 28, 28, 1).astype(np.float32)
interpreter.set_tensor(input_details[0]['index'], test_input)
interpreter.invoke()
output = interpreter.get_tensor(output_details[0]['index'])

print(f"✅ Test réussi! Prédiction shape: {output.shape}")
print(f"   Classes: {output.shape[1]} (doit être 47)")

print("\n" + "="*60)
print("✅ SUCCÈS! Copiez ce fichier vers:")
print("   app/src/main/assets/ocr_model.tflite")
print("="*60)
```

## Option 2 : Conversion avec SELECT_TF_OPS (si Option 1 échoue)

```python
import tensorflow as tf

converter = tf.lite.TFLiteConverter.from_keras_model(model)

# Autoriser plus d'opérations
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS,
    tf.lite.OpsSet.SELECT_TF_OPS  # Permet plus d'opérations TensorFlow
]

# Optimisations légères
converter.optimizations = [tf.lite.Optimize.DEFAULT]

# Convertir
tflite_model = converter.convert()

# Sauvegarder
with open('ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print("✅ Modèle créé avec SELECT_TF_OPS")
```

## Option 3 : Sans Optimisations (maximum de compatibilité)

```python
import tensorflow as tf

converter = tf.lite.TFLiteConverter.from_keras_model(model)

# Pas d'optimisations du tout
converter.optimizations = []

# Opérations de base seulement
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS
]

# Convertir
tflite_model = converter.convert()

# Sauvegarder
with open('ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print("✅ Modèle créé sans optimisations")
```

## Étapes Complètes

### 1. Ouvrez votre notebook d'entraînement
```
OCR_Text_Recognition_Training.ipynb
```

### 2. Ajoutez le code de conversion
Copiez **Option 1** ci-dessus à la fin du notebook, après l'entraînement.

### 3. Exécutez la cellule
Le fichier `ocr_model.tflite` sera créé.

### 4. Copiez le nouveau modèle
```bash
# Remplacez l'ancien modèle
copy ocr_model.tflite app\src\main\assets\ocr_model.tflite
```

### 5. Rebuild l'app
```
Android Studio:
  Build → Clean Project
  Build → Rebuild Project
  Run (Shift+F10)
```

## Vérifications Importantes

### Architecture du Modèle
Votre modèle doit avoir:
- **Input**: (batch, 28, 28, 1) - Images grayscale 28x28
- **Output**: (batch, 47) - 47 classes (0-9, A-Z, a,b,d,e,f,g,h,n,q,r,t)

### Test du Modèle avant Export

```python
# Avant de convertir, testez que le modèle fonctionne
test_image = np.random.rand(1, 28, 28, 1).astype(np.float32)
prediction = model.predict(test_image)
print(f"Prédiction shape: {prediction.shape}")  # Doit être (1, 47)
print(f"Somme des probas: {prediction.sum()}")  # Doit être ~1.0
```

## Alternative : Modèle Pré-entraîné Simple

Si la conversion échoue toujours, voici un modèle basique pour tester:

```python
import tensorflow as tf
import numpy as np

# Modèle simple pour test
model = tf.keras.Sequential([
    tf.keras.layers.Input(shape=(28, 28, 1)),
    tf.keras.layers.Flatten(),
    tf.keras.layers.Dense(128, activation='relu'),
    tf.keras.layers.Dense(47, activation='softmax')
])

# Compile
model.compile(optimizer='adam', loss='sparse_categorical_crossentropy')

# Données factices pour initialiser
x = np.random.rand(100, 28, 28, 1).astype(np.float32)
y = np.random.randint(0, 47, 100)
model.fit(x, y, epochs=1, verbose=0)

# Convertir
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
converter.optimizations = [tf.lite.Optimize.DEFAULT]
tflite_model = converter.convert()

# Sauvegarder
with open('test_ocr_model.tflite', 'wb') as f:
    f.write(tflite_model)

print("✅ Modèle de test créé")
```

## Erreurs Communes

### Erreur: "Some ops are not supported"
**Solution**: Utilisez Option 2 (avec SELECT_TF_OPS)

### Erreur: "Model is too large"
**Solution**: 
```python
converter.optimizations = [tf.lite.Optimize.DEFAULT]
```

### Erreur: "FULLY_CONNECTED version X not supported"
**Solution**: Utilisez TensorFlow 2.16+ pour créer le modèle

## Commandes Rapides

### Tester le modèle TFLite en Python
```python
import tensorflow as tf
import numpy as np

# Charger le modèle
interpreter = tf.lite.Interpreter(model_path='ocr_model.tflite')
interpreter.allocate_tensors()

# Infos
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print(f"Input: {input_details[0]['shape']}")
print(f"Output: {output_details[0]['shape']}")

# Test
test = np.random.rand(1, 28, 28, 1).astype(np.float32)
interpreter.set_tensor(input_details[0]['index'], test)
interpreter.invoke()
output = interpreter.get_tensor(output_details[0]['index'])

print(f"Prédiction OK: {output.shape}")
```

### Comparer les tailles
```bash
# Voir la taille du modèle
dir app\src\main\assets\*.tflite
```

## Support

Si après toutes ces étapes le modèle ne fonctionne toujours pas, envoyez-moi:

1. **Version de TensorFlow** utilisée pour l'entraînement
2. **Architecture du modèle** (model.summary())
3. **Code de conversion** que vous avez utilisé
4. **Messages d'erreur** complets

## Résumé

✅ **Problème**: Modèle incompatible avec TFLite 2.16.1
✅ **Solution**: Régénérer avec bonnes options de conversion
✅ **Fichier**: Remplacer app/src/main/assets/ocr_model.tflite
✅ **Test**: Rebuild et lancer l'app

**La régénération du modèle avec les bonnes options devrait résoudre le problème!**
