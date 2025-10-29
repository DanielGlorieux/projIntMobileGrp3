# 🔤 Guide EMNIST - Reconnaissance de Lettres et Chiffres

## Qu'est-ce que EMNIST ?

**EMNIST** (Extended MNIST) est une extension du célèbre dataset MNIST qui inclut non seulement des chiffres mais aussi des lettres.

### Variantes d'EMNIST

| Variante | Classes | Description |
|----------|---------|-------------|
| **Balanced** | 47 | Chiffres + lettres (équilibré) ✅ **Recommandé** |
| ByClass | 62 | Toutes les classes |
| ByMerge | 47 | Classes fusionnées |
| Digits | 10 | Chiffres uniquement (comme MNIST) |
| Letters | 26 | Lettres majuscules uniquement |
| MNIST | 10 | Dataset MNIST original |

---

## 📊 EMNIST Balanced (47 classes)

C'est la variante utilisée dans ce projet.

### Composition

**47 classes équilibrées:**

```
Chiffres (10) : 0, 1, 2, 3, 4, 5, 6, 7, 8, 9

Majuscules (26) : A, B, C, D, E, F, G, H, I, J, K, L, M, 
                   N, O, P, Q, R, S, T, U, V, W, X, Y, Z

Minuscules (11) : a, b, d, e, f, g, h, n, q, r, t
```

**Note:** Seules certaines minuscules sont incluses (celles qui diffèrent visuellement des majuscules).

### Statistiques

- **Images d'entraînement:** ~112,800
- **Images de test:** ~18,800
- **Taille des images:** 28x28 pixels (grayscale)
- **Total d'images:** ~131,600

---

## 🚀 Utilisation dans votre projet

### Option 1: Notebook Jupyter

```python
# Installer le package emnist
!pip install emnist

# Charger le dataset
from emnist import extract_training_samples, extract_test_samples

x_train, y_train = extract_training_samples('balanced')
x_test, y_test = extract_test_samples('balanced')

# Définir les labels (47 classes)
import string
characters = list(string.digits) + \
             list(string.ascii_uppercase) + \
             ['a', 'b', 'd', 'e', 'f', 'g', 'h', 'n', 'q', 'r', 't']
```

### Option 2: Script Python

Le script `train_ocr_model.py` est déjà configuré pour utiliser EMNIST automatiquement.

```bash
# Installer les dépendances
pip install -r requirements.txt

# Lancer l'entraînement (utilise EMNIST par défaut)
python train_ocr_model.py
```

---

## 🎯 Avantages de EMNIST Balanced

### ✅ Avantages

1. **Plus de caractères:** 47 classes vs 10 (MNIST)
2. **Équilibré:** Même nombre d'exemples par classe
3. **Reconnaît du texte réel:** Pas seulement des chiffres
4. **Prêt à l'emploi:** Intégré facilement via package `emnist`
5. **Bien documenté:** Large communauté

### ⚠️ Considérations

1. **Entraînement plus long:** Plus de classes = plus de temps
2. **Modèle plus grand:** ~3-5 MB vs ~2 MB pour MNIST
3. **Minuscules limitées:** Seulement 11 minuscules
4. **Pas de ponctuation:** Uniquement lettres et chiffres

---

## 📈 Performance attendue

| Métrique | MNIST (10 classes) | EMNIST Balanced (47 classes) |
|----------|-------------------|------------------------------|
| Accuracy | 98-99% | 85-90% |
| Temps d'entraînement | 5-10 min | 15-25 min |
| Taille du modèle | ~2 MB | ~4 MB |
| Complexité | ⭐ Facile | ⭐⭐ Moyen |

---

## 🔄 Alternatives

### Pour plus de caractères

Si vous avez besoin de plus de caractères (toutes les minuscules, ponctuation) :

#### 1. EMNIST ByClass (62 classes)

```python
x_train, y_train = extract_training_samples('byclass')
x_test, y_test = extract_test_samples('byclass')

# 62 classes : 0-9, A-Z, a-z
characters = list(string.digits) + \
             list(string.ascii_uppercase) + \
             list(string.ascii_lowercase)
```

#### 2. Dataset Kaggle A-Z

```bash
# Télécharger
kaggle datasets download -d sachinpatel21/az-handwritten-alphabets-in-csv-format

# Code dans le notebook (section 4b)
```

#### 3. EMNIST Letters (26 classes - lettres uniquement)

```python
x_train, y_train = extract_training_samples('letters')
x_test, y_test = extract_test_samples('letters')

characters = list(string.ascii_uppercase)  # A-Z
```

---

## 💡 Conseils d'optimisation

### Pour améliorer la précision

1. **Augmentation de données**
```python
from tensorflow.keras.preprocessing.image import ImageDataGenerator

datagen = ImageDataGenerator(
    rotation_range=10,
    width_shift_range=0.1,
    height_shift_range=0.1,
    zoom_range=0.1
)
```

2. **Plus d'epochs**
```python
NUM_EPOCHS = 30  # Au lieu de 20
```

3. **Modèle plus profond**
```python
# Ajouter une couche Conv2D supplémentaire
layers.Conv2D(256, (3, 3), activation='relu'),
```

4. **Batch size optimal**
```python
BATCH_SIZE = 64  # Ou 256 selon votre GPU
```

---

## 🐛 Résolution de problèmes

### Erreur: "No module named 'emnist'"

```bash
pip install emnist
```

### Téléchargement lent

Le premier téléchargement d'EMNIST peut prendre quelques minutes. Les données sont mises en cache pour les utilisations suivantes.

### Mémoire insuffisante

Si vous manquez de RAM, réduisez le nombre d'images:

```python
# Utiliser seulement un subset
x_train = x_train[:50000]
y_train = y_train[:50000]
```

Ou utilisez un générateur:

```python
def data_generator(x, y, batch_size):
    while True:
        for i in range(0, len(x), batch_size):
            yield x[i:i+batch_size], y[i:i+batch_size]
```

---

## 📚 Ressources

### Documentation officielle
- [EMNIST Paper](https://arxiv.org/abs/1702.05373)
- [NIST Database](https://www.nist.gov/itl/products-and-services/emnist-dataset)
- [Package Python emnist](https://pypi.org/project/emnist/)

### Datasets alternatifs
- [Kaggle A-Z Handwritten](https://www.kaggle.com/datasets/sachinpatel21/az-handwritten-alphabets-in-csv-format)
- [IAM Handwriting Database](https://fki.tic.heia-fr.ch/databases/iam-handwriting-database)
- [MNIST Original](http://yann.lecun.com/exdb/mnist/)

---

## ✅ Checklist EMNIST

- [ ] Package `emnist` installé (`pip install emnist`)
- [ ] Dataset téléchargé (automatique au premier run)
- [ ] 47 labels correctement définis
- [ ] Modèle entraîné avec succès
- [ ] Accuracy > 85% sur le test set
- [ ] Fichiers .tflite et labels.txt générés
- [ ] Testé avec des images réelles

---

## 🎯 Exemple complet

```python
# Installation
!pip install emnist tensorflow

# Imports
from emnist import extract_training_samples, extract_test_samples
import string

# Chargement
x_train, y_train = extract_training_samples('balanced')
x_test, y_test = extract_test_samples('balanced')

# Labels (47 classes)
characters = (list(string.digits) + 
              list(string.ascii_uppercase) + 
              ['a', 'b', 'd', 'e', 'f', 'g', 'h', 'n', 'q', 'r', 't'])

print(f"Dataset: {x_train.shape[0]:,} images")
print(f"Classes: {len(characters)} ({' '.join(characters[:10])}...)")
print(f"Prêt pour l'entraînement!")
```

---

**Vous êtes maintenant prêt à reconnaître des lettres ET des chiffres !** 🔤🔢
