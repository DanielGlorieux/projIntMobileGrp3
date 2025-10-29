# 📥 Guide de téléchargement manuel EMNIST Balanced

## 🎯 Objectif
Télécharger et configurer manuellement le dataset EMNIST Balanced (47 classes) pour éviter l'erreur `BadZipFile`.

---

## 📋 Étape 1 : Téléchargement

### Option A : Site officiel NIST (Recommandé)

1. **Aller sur le site officiel:**
   - URL: https://www.nist.gov/itl/products-and-services/emnist-dataset
   - Ou directement: http://www.itl.nist.gov/iaui/vip/cs_links/EMNIST/gzip.zip

2. **Télécharger `gzip.zip`** (~561 MB)

### Option B : GitHub Mirror

1. **URL alternative:**
   - https://biometrics.nist.gov/cs_links/EMNIST/gzip.zip

### Option C : Google Drive (backup)

Si les liens ci-dessus ne fonctionnent pas, le fichier est aussi disponible sur des mirrors communautaires.

---

## 📂 Étape 2 : Extraction des fichiers

Une fois `gzip.zip` téléchargé :

### Windows

```powershell
# Extraire le zip
Expand-Archive -Path "gzip.zip" -DestinationPath "emnist_data"

# Créer le dossier cache
New-Item -ItemType Directory -Force -Path "$env:USERPROFILE\.cache\emnist"

# Copier les fichiers Balanced
Copy-Item "emnist_data\emnist-balanced-*.gz" -Destination "$env:USERPROFILE\.cache\emnist\"
Copy-Item "emnist_data\emnist-balanced-mapping.txt" -Destination "$env:USERPROFILE\.cache\emnist\"
```

### Linux/Mac

```bash
# Extraire le zip
unzip gzip.zip -d emnist_data

# Créer le dossier cache
mkdir -p ~/.cache/emnist

# Copier les fichiers Balanced
cp emnist_data/emnist-balanced-*.gz ~/.cache/emnist/
cp emnist_data/emnist-balanced-mapping.txt ~/.cache/emnist/
```

---

## 📁 Fichiers nécessaires pour EMNIST Balanced

Vous avez besoin de ces 5 fichiers :

```
~/.cache/emnist/
├── emnist-balanced-train-images-idx3-ubyte.gz  (~60 MB)
├── emnist-balanced-train-labels-idx1-ubyte.gz  (~110 KB)
├── emnist-balanced-test-images-idx3-ubyte.gz   (~10 MB)
├── emnist-balanced-test-labels-idx1-ubyte.gz   (~19 KB)
└── emnist-balanced-mapping.txt                 (~2 KB)
```

---

## 🐍 Étape 3 : Charger dans Python

### Option 1 : Avec le package emnist (après installation manuelle)

```python
from emnist import extract_training_samples, extract_test_samples
import string

# Charger les données (depuis le cache local)
x_train, y_train = extract_training_samples('balanced')
x_test, y_test = extract_test_samples('balanced')

# Créer les labels (47 classes)
characters = list(string.digits) + list(string.ascii_uppercase) + \
             ['a', 'b', 'd', 'e', 'f', 'g', 'h', 'n', 'q', 'r', 't']

print(f"✓ EMNIST Balanced chargé!")
print(f"Train: {x_train.shape[0]:,} images")
print(f"Test: {x_test.shape[0]:,} images")
print(f"Classes: {len(characters)}")
```

### Option 2 : Chargement direct avec numpy (sans package emnist)

```python
import gzip
import numpy as np
import struct

def load_emnist_manual(path):
    """Charge EMNIST depuis les fichiers .gz manuellement"""
    
    # Chemins des fichiers
    train_images_path = f"{path}/emnist-balanced-train-images-idx3-ubyte.gz"
    train_labels_path = f"{path}/emnist-balanced-train-labels-idx1-ubyte.gz"
    test_images_path = f"{path}/emnist-balanced-test-images-idx3-ubyte.gz"
    test_labels_path = f"{path}/emnist-balanced-test-labels-idx1-ubyte.gz"
    
    # Fonction pour lire les images
    def read_images(filename):
        with gzip.open(filename, 'rb') as f:
            magic, num, rows, cols = struct.unpack('>IIII', f.read(16))
            images = np.frombuffer(f.read(), dtype=np.uint8)
            images = images.reshape(num, rows, cols)
        return images
    
    # Fonction pour lire les labels
    def read_labels(filename):
        with gzip.open(filename, 'rb') as f:
            magic, num = struct.unpack('>II', f.read(8))
            labels = np.frombuffer(f.read(), dtype=np.uint8)
        return labels
    
    # Charger
    x_train = read_images(train_images_path)
    y_train = read_labels(train_labels_path)
    x_test = read_images(test_images_path)
    y_test = read_labels(test_labels_path)
    
    return (x_train, y_train), (x_test, y_test)

# Utilisation
import os
path = os.path.expanduser('~/.cache/emnist')
(x_train, y_train), (x_test, y_test) = load_emnist_manual(path)

print(f"✓ EMNIST Balanced chargé manuellement!")
print(f"Train: {x_train.shape}")
print(f"Test: {x_test.shape}")
```

---

## 🔍 Vérification

### Vérifier que les fichiers sont bien placés

**Windows:**
```powershell
dir $env:USERPROFILE\.cache\emnist
```

**Linux/Mac:**
```bash
ls -lh ~/.cache/emnist/
```

Vous devriez voir :
```
emnist-balanced-train-images-idx3-ubyte.gz   60M
emnist-balanced-train-labels-idx1-ubyte.gz   110K
emnist-balanced-test-images-idx3-ubyte.gz    10M
emnist-balanced-test-labels-idx1-ubyte.gz    19K
emnist-balanced-mapping.txt                  2K
```

---

## 📊 Informations sur EMNIST Balanced

### Statistiques

- **Total d'images:** 131,600
- **Images d'entraînement:** 112,800 (2,400 par classe)
- **Images de test:** 18,800 (400 par classe)
- **Taille des images:** 28x28 pixels (grayscale)
- **Nombre de classes:** 47 (équilibré)

### Classes (47 total)

```
Chiffres (10):     0 1 2 3 4 5 6 7 8 9
Majuscules (26):   A B C D E F G H I J K L M N O P Q R S T U V W X Y Z
Minuscules (11):   a b d e f g h n q r t
```

### Mapping des labels

Le fichier `emnist-balanced-mapping.txt` contient la correspondance entre les valeurs numériques (0-46) et les caractères.

---

## 🐛 Résolution de problèmes

### Erreur: "File not found"

Vérifiez le chemin du cache :
```python
import os
cache_path = os.path.expanduser('~/.cache/emnist')
print(f"Cache path: {cache_path}")
print(f"Exists: {os.path.exists(cache_path)}")
```

### Erreur: "Invalid file format"

Assurez-vous de ne pas avoir décompressé les fichiers .gz. Ils doivent rester compressés !

### Package emnist ne trouve pas les fichiers

Réinstallez le package :
```bash
pip uninstall emnist -y
pip install emnist --no-cache-dir
```

---

## 📝 Script complet pour Jupyter/Colab

Utilisez ce script dans votre notebook :

```python
# 1. Télécharger manuellement gzip.zip depuis:
#    https://www.nist.gov/itl/products-and-services/emnist-dataset

# 2. Extraire et placer dans le cache
import os
import shutil
from pathlib import Path

# Créer le dossier cache
cache_dir = Path.home() / '.cache' / 'emnist'
cache_dir.mkdir(parents=True, exist_ok=True)

print(f"Cache directory: {cache_dir}")
print(f"Exists: {cache_dir.exists()}")

# 3. Copier vos fichiers .gz ici
# Vous pouvez les uploader dans Colab avec:
# from google.colab import files
# uploaded = files.upload()  # Sélectionnez les 5 fichiers

# 4. Charger avec emnist
from emnist import extract_training_samples, extract_test_samples
import string

x_train, y_train = extract_training_samples('balanced')
x_test, y_test = extract_test_samples('balanced')

characters = (list(string.digits) + 
              list(string.ascii_uppercase) + 
              ['a', 'b', 'd', 'e', 'f', 'g', 'h', 'n', 'q', 'r', 't'])

print(f"\n✓ EMNIST Balanced chargé!")
print(f"Train: {x_train.shape[0]:,} images")
print(f"Test: {x_test.shape[0]:,} images")
print(f"Classes: {len(characters)}")
```

---

## 🎯 Alternative rapide : Utiliser MNIST

Si le téléchargement manuel est trop complexe, utilisez MNIST (chiffres uniquement) :

```python
from tensorflow import keras
import string

# Charger MNIST (toujours disponible)
(x_train, y_train), (x_test, y_test) = keras.datasets.mnist.load_data()

# Labels pour chiffres seulement
characters = list(string.digits)  # 0-9
num_classes = 10

print("✓ MNIST chargé (10 classes)")
print(f"Train: {x_train.shape[0]:,} images")
print(f"Test: {x_test.shape[0]:,} images")
```

---

## 📚 Liens utiles

- **Site officiel EMNIST:** https://www.nist.gov/itl/products-and-services/emnist-dataset
- **Paper original:** https://arxiv.org/abs/1702.05373
- **Package Python emnist:** https://pypi.org/project/emnist/
- **MNIST original:** http://yann.lecun.com/exdb/mnist/

---

## ✅ Checklist

- [ ] Téléchargé gzip.zip (~561 MB)
- [ ] Extrait les fichiers
- [ ] Créé le dossier ~/.cache/emnist
- [ ] Copié les 5 fichiers balanced
- [ ] Vérifié que les fichiers sont présents
- [ ] Testé le chargement dans Python
- [ ] Obtenu 131,600 images (112,800 train + 18,800 test)
- [ ] Vérifié 47 classes

---

**Vous êtes maintenant prêt à utiliser EMNIST Balanced !** 🎉
