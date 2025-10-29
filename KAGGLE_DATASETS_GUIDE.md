# 📊 Guide d'utilisation de datasets Kaggle pour OCR

## Configuration de l'API Kaggle

### 1. Créer un compte Kaggle
- Aller sur https://www.kaggle.com/
- Créer un compte gratuit

### 2. Obtenir la clé API
1. Aller sur **Account Settings** (https://www.kaggle.com/settings)
2. Scroll vers **API**
3. Cliquer sur **Create New API Token**
4. Un fichier `kaggle.json` sera téléchargé

### 3. Configurer la clé API

**Windows:**
```bash
# Créer le dossier
mkdir %USERPROFILE%\.kaggle

# Copier le fichier
copy kaggle.json %USERPROFILE%\.kaggle\
```

**Linux/Mac:**
```bash
# Créer le dossier
mkdir -p ~/.kaggle

# Copier le fichier
cp kaggle.json ~/.kaggle/

# Définir les permissions
chmod 600 ~/.kaggle/kaggle.json
```

---

## Datasets recommandés pour OCR

### 1. A-Z Handwritten Alphabets (Lettres manuscrites)

**Description**: 372,450 images de lettres A-Z manuscrites

**Téléchargement:**
```bash
kaggle datasets download -d sachinpatel21/az-handwritten-alphabets-in-csv-format
unzip az-handwritten-alphabets-in-csv-format.zip
```

**Utilisation dans le code:**

Modifier le notebook ou le script Python, section de chargement des données:

```python
import pandas as pd
from sklearn.model_selection import train_test_split

# Charger le dataset CSV
df = pd.read_csv('A_Z Handwritten Data.csv')

# Séparer features et labels
y = df['0'].values  # Labels (0-25 pour A-Z)
x = df.drop('0', axis=1).values

# Reshape (28x28)
x = x.reshape(-1, 28, 28)

# Split train/test
x_train, x_test, y_train, y_test = train_test_split(
    x, y, test_size=0.2, random_state=42
)

# Labels A-Z
import string
characters = list(string.ascii_uppercase)  # ['A', 'B', ..., 'Z']
num_classes = 26
```

---

### 2. EMNIST (Lettres + Chiffres)

**Description**: Extension de MNIST avec lettres et chiffres

**Installation:**
```bash
pip install emnist
```

**Utilisation:**
```python
from emnist import extract_training_samples, extract_test_samples

# Charger EMNIST Balanced (47 classes)
x_train, y_train = extract_training_samples('balanced')
x_test, y_test = extract_test_samples('balanced')

# Labels
characters = list('0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabdefghnqrt')
num_classes = 47
```

---

### 3. Chars74K (Caractères de scènes réelles)

**Description**: Caractères extraits d'images naturelles

**Téléchargement:**
```bash
kaggle datasets download -d supreethrao/chars74kgoodandnoise
unzip chars74kgoodandnoise.zip
```

---

### 4. IAM Handwriting Database (Documents complets)

**Description**: Base de données de textes manuscrits complets

**Accès**: Nécessite inscription sur http://www.fki.inf.unibe.ch/databases/iam-handwriting-database

**Avantages**: 
- Documents réels
- Meilleure généralisation
- Support de mots complets

---

## Adapter le code pour différents datasets

### Pour un dataset CSV (comme A-Z):

```python
def load_kaggle_csv_dataset(csv_path):
    """Charge un dataset Kaggle au format CSV"""
    import pandas as pd
    from sklearn.model_selection import train_test_split
    
    df = pd.read_csv(csv_path)
    
    # Séparer labels et features
    y = df.iloc[:, 0].values  # Première colonne = labels
    x = df.iloc[:, 1:].values  # Reste = pixels
    
    # Reshape (28x28)
    x = x.reshape(-1, 28, 28)
    
    # Split
    x_train, x_test, y_train, y_test = train_test_split(
        x, y, test_size=0.2, random_state=42
    )
    
    return (x_train, y_train), (x_test, y_test)

# Utilisation
(x_train, y_train), (x_test, y_test) = load_kaggle_csv_dataset('dataset.csv')
```

### Pour un dataset d'images:

```python
def load_image_dataset(image_folder):
    """Charge un dataset organisé en dossiers par classe"""
    from tensorflow.keras.preprocessing.image import ImageDataGenerator
    
    datagen = ImageDataGenerator(
        rescale=1./255,
        validation_split=0.2
    )
    
    train_generator = datagen.flow_from_directory(
        image_folder,
        target_size=(28, 28),
        color_mode='grayscale',
        batch_size=128,
        class_mode='categorical',
        subset='training'
    )
    
    val_generator = datagen.flow_from_directory(
        image_folder,
        target_size=(28, 28),
        color_mode='grayscale',
        batch_size=128,
        class_mode='categorical',
        subset='validation'
    )
    
    return train_generator, val_generator

# Utilisation
train_gen, val_gen = load_image_dataset('images/')
```

---

## Comparaison des datasets

| Dataset | Classes | Taille | Difficulté | Recommandé pour |
|---------|---------|--------|------------|-----------------|
| MNIST | 10 (0-9) | 60k | ⭐ Facile | Débutants, chiffres |
| A-Z Kaggle | 26 (A-Z) | 372k | ⭐⭐ Moyen | Lettres majuscules |
| EMNIST | 47 | 814k | ⭐⭐⭐ Moyen | Lettres + chiffres |
| Chars74K | 62 | 74k | ⭐⭐⭐⭐ Difficile | Images réelles |
| IAM | Mots | 115k | ⭐⭐⭐⭐⭐ Très difficile | Documents complets |

---

## Conseils pour de meilleurs résultats

### 1. Augmentation de données
```python
from tensorflow.keras.preprocessing.image import ImageDataGenerator

datagen = ImageDataGenerator(
    rotation_range=15,
    width_shift_range=0.1,
    height_shift_range=0.1,
    zoom_range=0.1,
    shear_range=0.1
)

model.fit(datagen.flow(x_train, y_train, batch_size=128), ...)
```

### 2. Transfer Learning
Utiliser un modèle pré-entraîné comme base:
```python
from tensorflow.keras.applications import MobileNetV2

base_model = MobileNetV2(
    input_shape=(28, 28, 3),
    include_top=False,
    weights='imagenet'
)
base_model.trainable = False  # Geler les poids

model = keras.Sequential([
    base_model,
    layers.GlobalAveragePooling2D(),
    layers.Dense(num_classes, activation='softmax')
])
```

### 3. Entraînement progressif
```python
# Étape 1: Entraîner avec dataset facile (MNIST)
# Étape 2: Fine-tuning avec dataset plus complexe (A-Z)
```

---

## Résolution de problèmes

### Erreur: "403 Forbidden"
- Vérifier que `kaggle.json` est au bon endroit
- Accepter les règles du dataset sur Kaggle.com

### Dataset trop volumineux
```python
# Utiliser un subset
x_train = x_train[:10000]  # Prendre seulement 10k images
y_train = y_train[:10000]
```

### Mémoire insuffisante
```python
# Utiliser des générateurs
train_datagen = ImageDataGenerator(rescale=1./255)
train_generator = train_datagen.flow_from_directory(...)
model.fit(train_generator, ...)
```

---

## Ressources

- [Kaggle Datasets](https://www.kaggle.com/datasets)
- [Kaggle API Documentation](https://github.com/Kaggle/kaggle-api)
- [TensorFlow Data Augmentation](https://www.tensorflow.org/tutorials/images/data_augmentation)

---

**Prêt à entraîner avec de meilleures données!** 🚀
