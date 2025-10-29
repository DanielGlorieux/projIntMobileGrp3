# 💻 Commandes Utiles - Projet OCR Android

## 🐍 Python / Machine Learning

### Installation des dépendances
```bash
# Installation complète
pip install -r requirements.txt

# Installation minimale
pip install tensorflow==2.14.0 numpy matplotlib

# Mise à jour
pip install --upgrade tensorflow
```

### Entraînement du modèle
```bash
# Script Python
python train_ocr_model.py

# Notebook Jupyter
jupyter notebook OCR_Text_Recognition_Training.ipynb

# Avec environnement virtuel
python -m venv venv
source venv/bin/activate  # Linux/Mac
venv\Scripts\activate     # Windows
pip install -r requirements.txt
python train_ocr_model.py
```

### Kaggle API
```bash
# Installation
pip install kaggle

# Configuration (copier kaggle.json)
# Windows
mkdir %USERPROFILE%\.kaggle
copy kaggle.json %USERPROFILE%\.kaggle\

# Linux/Mac
mkdir -p ~/.kaggle
cp kaggle.json ~/.kaggle/
chmod 600 ~/.kaggle/kaggle.json

# Télécharger un dataset
kaggle datasets download -d sachinpatel21/az-handwritten-alphabets-in-csv-format
unzip az-handwritten-alphabets-in-csv-format.zip
```

### Tests du modèle
```python
# Test en Python
import tensorflow as tf
import numpy as np

# Charger le modèle
interpreter = tf.lite.Interpreter(model_path='ocr_model.tflite')
interpreter.allocate_tensors()

# Test
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

test_data = np.random.rand(1, 28, 28, 1).astype(np.float32)
interpreter.set_tensor(input_details[0]['index'], test_data)
interpreter.invoke()
output = interpreter.get_tensor(output_details[0]['index'])
print(f"Output shape: {output.shape}")
```

---

## 📱 Android / Gradle

### Copier les fichiers du modèle
```bash
# Windows
mkdir app\src\main\assets
copy ocr_model.tflite app\src\main\assets\
copy labels.txt app\src\main\assets\

# Linux/Mac
mkdir -p app/src/main/assets
cp ocr_model.tflite app/src/main/assets/
cp labels.txt app/src/main/assets/
```

### Build Android
```bash
# Clean build
gradlew clean

# Build debug
gradlew assembleDebug

# Build release
gradlew assembleRelease

# Install sur appareil connecté
gradlew installDebug

# Tout en un
gradlew clean assembleDebug installDebug
```

### Lancer les tests
```bash
# Tests unitaires
gradlew test

# Tests instrumentés
gradlew connectedAndroidTest

# Linter
gradlew lint
```

### ADB (Android Debug Bridge)
```bash
# Lister les appareils
adb devices

# Installer APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Désinstaller
adb uninstall com.akilisoft.myapplication

# Logs en temps réel
adb logcat

# Filtrer les logs
adb logcat | grep "OCR"

# Vider les logs
adb logcat -c

# Screenshot
adb shell screencap /sdcard/screen.png
adb pull /sdcard/screen.png

# Copier fichiers vers appareil
adb push ocr_model.tflite /sdcard/
```

---

## 🔍 Debug et Tests

### Python - Vérifier les fichiers générés
```bash
# Taille des fichiers
ls -lh ocr_model.tflite labels.txt

# Windows
dir ocr_model.tflite labels.txt

# Contenu de labels.txt
cat labels.txt

# Windows
type labels.txt
```

### Android - Vérifier les assets
```bash
# Lister les assets de l'APK
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep assets

# Extraire un asset
unzip app/build/outputs/apk/debug/app-debug.apk assets/ocr_model.tflite
```

### Logs Android
```bash
# Logs complets
adb logcat

# Filtrer par tag
adb logcat -s "TextRecognizer"

# Filtrer par priorité (Error)
adb logcat *:E

# Sauvegarder les logs
adb logcat > logs.txt

# Vider cache de l'app
adb shell pm clear com.akilisoft.myapplication
```

---

## 🔧 Git (Gestion de version)

### Initialisation
```bash
# Initialiser un repo
git init

# Ajouter remote
git remote add origin https://github.com/username/repo.git

# Premier commit
git add .
git commit -m "Initial commit: OCR Android app"
git push -u origin main
```

### .gitignore pour Android + Python
```bash
# Créer .gitignore
cat > .gitignore << 'EOF'
# Android
*.apk
*.ap_
*.dex
.gradle/
build/
local.properties
.idea/
*.iml

# Python
__pycache__/
*.py[cod]
venv/
*.h5
*.tflite
training_history.png

# OS
.DS_Store
Thumbs.db

# Secrets
kaggle.json
EOF
```

### Commandes courantes
```bash
# Statut
git status

# Ajouter fichiers
git add .
git add file.txt

# Commit
git commit -m "Add OCR feature"

# Push
git push

# Pull
git pull

# Branches
git branch feature-ocr
git checkout feature-ocr
git merge main

# Historique
git log --oneline
```

---

## 📊 Analyse et Optimisation

### Taille du modèle
```python
import os

# Taille en MB
size_mb = os.path.getsize('ocr_model.tflite') / (1024 * 1024)
print(f"Model size: {size_mb:.2f} MB")

# Comparer h5 vs tflite
h5_size = os.path.getsize('ocr_model.h5') / (1024 * 1024)
tflite_size = os.path.getsize('ocr_model.tflite') / (1024 * 1024)
print(f"H5: {h5_size:.2f} MB")
print(f"TFLite: {tflite_size:.2f} MB")
print(f"Compression: {(1 - tflite_size/h5_size)*100:.1f}%")
```

### Performance du modèle
```python
import tensorflow as tf
import time
import numpy as np

# Charger modèle
interpreter = tf.lite.Interpreter(model_path='ocr_model.tflite')
interpreter.allocate_tensors()

# Benchmark
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

test_data = np.random.rand(1, 28, 28, 1).astype(np.float32)

# Warm-up
for _ in range(10):
    interpreter.set_tensor(input_details[0]['index'], test_data)
    interpreter.invoke()

# Mesurer temps
times = []
for _ in range(100):
    start = time.time()
    interpreter.set_tensor(input_details[0]['index'], test_data)
    interpreter.invoke()
    end = time.time()
    times.append((end - start) * 1000)  # ms

print(f"Avg inference time: {np.mean(times):.2f} ms")
print(f"Min: {np.min(times):.2f} ms")
print(f"Max: {np.max(times):.2f} ms")
```

### Android Profiler
```bash
# CPU profiling
adb shell am start -n com.akilisoft.myapplication/.MainActivity --enable-profiling

# Memory dump
adb shell am dumpheap com.akilisoft.myapplication /data/local/tmp/heap.dump
adb pull /data/local/tmp/heap.dump
```

---

## 🛠️ Utilitaires

### Vérification de l'environnement
```bash
# Version Python
python --version

# Version TensorFlow
python -c "import tensorflow as tf; print(tf.__version__)"

# Version Java
java -version

# Android SDK
echo $ANDROID_HOME  # Linux/Mac
echo %ANDROID_HOME%  # Windows

# Gradle
gradlew --version
```

### Nettoyage
```bash
# Python - Supprimer cache
find . -type d -name "__pycache__" -exec rm -rf {} +
find . -type f -name "*.pyc" -delete

# Android - Clean
gradlew clean
rm -rf build/ .gradle/

# Git - Clean untracked
git clean -fd
```

### Backup
```bash
# Créer une archive
tar -czf ocr_project_backup.tar.gz \
    *.py *.ipynb requirements.txt \
    app/src/ \
    README.md

# Windows (PowerShell)
Compress-Archive -Path . -DestinationPath ocr_project_backup.zip

# Restaurer
tar -xzf ocr_project_backup.tar.gz
```

---

## 📦 Distribution

### Générer APK signée
```bash
# Créer un keystore
keytool -genkey -v -keystore my-release-key.jks \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -alias my-alias

# Build release
gradlew assembleRelease

# Signer manuellement
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
    -keystore my-release-key.jks \
    app/build/outputs/apk/release/app-release-unsigned.apk \
    my-alias

# Aligner
zipalign -v 4 app-release-unsigned.apk app-release.apk
```

### Upload sur Play Store
```bash
# Générer App Bundle
gradlew bundleRelease

# Fichier généré
# app/build/outputs/bundle/release/app-release.aab
```

---

## 🧪 Tests avancés

### Test du modèle avec vraies images
```python
from PIL import Image
import numpy as np
import tensorflow as tf

# Charger une image
img = Image.open('test_digit.png').convert('L')
img = img.resize((28, 28))
img_array = np.array(img, dtype=np.float32) / 255.0
img_array = img_array.reshape(1, 28, 28, 1)

# Prédire
interpreter = tf.lite.Interpreter(model_path='ocr_model.tflite')
interpreter.allocate_tensors()
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

interpreter.set_tensor(input_details[0]['index'], img_array)
interpreter.invoke()
output = interpreter.get_tensor(output_details[0]['index'])

# Résultat
predicted_class = np.argmax(output[0])
confidence = np.max(output[0]) * 100
print(f"Predicted: {predicted_class} (confidence: {confidence:.2f}%)")
```

### Matrice de confusion
```python
from sklearn.metrics import confusion_matrix, classification_report
import seaborn as sns
import matplotlib.pyplot as plt

# Prédictions sur test set
predictions = model.predict(x_test)
y_pred = np.argmax(predictions, axis=1)
y_true = np.argmax(y_test, axis=1)

# Matrice de confusion
cm = confusion_matrix(y_true, y_pred)

plt.figure(figsize=(10, 8))
sns.heatmap(cm, annot=True, fmt='d', cmap='Blues')
plt.xlabel('Predicted')
plt.ylabel('True')
plt.title('Confusion Matrix')
plt.savefig('confusion_matrix.png')
plt.show()

# Rapport
print(classification_report(y_true, y_pred))
```

---

## 📚 Documentation

### Générer JavaDoc
```bash
# Android Javadoc
gradlew javadoc

# Fichiers générés dans build/docs/javadoc/
```

### Générer rapport de couverture
```bash
# Jacoco coverage
gradlew jacocoTestReport

# Rapport dans build/reports/jacoco/
```

---

**Gardez ce fichier comme référence rapide !** 📖
