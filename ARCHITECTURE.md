# 🏗️ Architecture du Projet OCR Android

## Vue d'ensemble

```
┌─────────────────────────────────────────────────────────┐
│                    UTILISATEUR                          │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              INTERFACE ANDROID                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │LoginActivity │→ │MainActivity  │→ │ScanActivity  │  │
│  │              │  │              │  │              │  │
│  │ Email + MDP  │  │ Accueil      │  │ Scan & OCR   │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              COUCHE MÉTIER                              │
│  ┌──────────────────────────────────────────────────┐   │
│  │         TextRecognizer.java                      │   │
│  │                                                  │   │
│  │  - Segmentation de caractères                   │   │
│  │  - Prétraitement d'images                       │   │
│  │  - Inférence TensorFlow Lite                    │   │
│  │  - Post-traitement                              │   │
│  └──────────────────────────────────────────────────┘   │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│            MODÈLE TENSORFLOW LITE                       │
│  ┌──────────────────────────────────────────────────┐   │
│  │  ocr_model.tflite + labels.txt                   │   │
│  │                                                  │   │
│  │  Input:  28x28 grayscale images                 │   │
│  │  Output: Probabilités par caractère             │   │
│  └──────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
```

---

## 📱 Architecture Android (Frontend)

### 1. LoginActivity
**Responsabilité**: Authentification utilisateur

```
┌─────────────────────────────────┐
│      LoginActivity              │
├─────────────────────────────────┤
│ - EditText: Email               │
│ - EditText: Password            │
│ - Button: Login                 │
│ - Button: Register              │
├─────────────────────────────────┤
│ + login()                       │
│ + register()                    │
│ + navigateToMain()              │
└─────────────────────────────────┘
         │
         ▼
    SharedPreferences
    (email, password, isLoggedIn)
```

### 2. MainActivity
**Responsabilité**: Page d'accueil et navigation

```
┌─────────────────────────────────┐
│      MainActivity               │
├─────────────────────────────────┤
│ - TextView: Welcome             │
│ - TextView: LastText            │
│ - Button: Scan                  │
│ - Button: Logout                │
├─────────────────────────────────┤
│ + openScanScreen()              │
│ + logout()                      │
│ + loadLastText()                │
└─────────────────────────────────┘
```

### 3. ScanActivity
**Responsabilité**: Capture et traitement d'images

```
┌─────────────────────────────────┐
│      ScanActivity               │
├─────────────────────────────────┤
│ - ImageView: Preview            │
│ - EditText: ExtractedText       │
│ - Button: Gallery               │
│ - Button: Camera                │
│ - Button: Extract               │
│ - Button: Save                  │
├─────────────────────────────────┤
│ + openGallery()                 │
│ + openCamera()                  │
│ + extractText()                 │
│ + saveText()                    │
└────────┬────────────────────────┘
         │
         ▼
    TextRecognizer
```

---

## 🔧 Architecture Backend (Traitement)

### TextRecognizer.java

```java
┌─────────────────────────────────────────────────┐
│           TextRecognizer                        │
├─────────────────────────────────────────────────┤
│ - interpreter: TFLite Interpreter               │
│ - labels: List<String>                          │
├─────────────────────────────────────────────────┤
│ + recognizeText(Bitmap): String                 │
│   ├─> segmentCharacters(Bitmap)                 │
│   │   └─> Projection verticale                  │
│   ├─> recognizeCharacter(Bitmap)                │
│   │   ├─> toGrayscale(Bitmap)                   │
│   │   ├─> binarize(Bitmap)                      │
│   │   ├─> resize(28x28)                         │
│   │   ├─> convertToByteBuffer()                 │
│   │   └─> interpreter.run()                     │
│   └─> concatenate results                       │
└─────────────────────────────────────────────────┘
```

### Pipeline de traitement

```
Image brute (RGB)
    │
    ▼
┌──────────────────┐
│ toGrayscale()    │  Conversion en niveaux de gris
└────────┬─────────┘
         ▼
┌──────────────────┐
│ binarize()       │  Seuillage (noir/blanc)
└────────┬─────────┘
         ▼
┌──────────────────┐
│ segmentChars()   │  Découpage en caractères
└────────┬─────────┘
         ▼
Pour chaque caractère:
┌──────────────────┐
│ resize(28x28)    │  Redimensionnement
└────────┬─────────┘
         ▼
┌──────────────────┐
│ normalize(0-1)   │  Normalisation
└────────┬─────────┘
         ▼
┌──────────────────┐
│ TFLite Model     │  Inférence
└────────┬─────────┘
         ▼
┌──────────────────┐
│ argmax()         │  Classe prédite
└────────┬─────────┘
         ▼
    Caractère reconnu
```

---

## 🧠 Architecture du Modèle ML

### Structure du CNN

```
Input: [batch, 28, 28, 1]
    │
    ▼
┌────────────────────────┐
│ Conv2D(32, 3x3)        │  Détection de contours basiques
│ + ReLU                 │
│ + MaxPooling(2x2)      │  [batch, 13, 13, 32]
│ + BatchNorm            │
└───────────┬────────────┘
            ▼
┌────────────────────────┐
│ Conv2D(64, 3x3)        │  Détection de patterns
│ + ReLU                 │
│ + MaxPooling(2x2)      │  [batch, 5, 5, 64]
│ + BatchNorm            │
└───────────┬────────────┘
            ▼
┌────────────────────────┐
│ Conv2D(128, 3x3)       │  Détection de formes complexes
│ + ReLU                 │  [batch, 3, 3, 128]
│ + BatchNorm            │
└───────────┬────────────┘
            ▼
┌────────────────────────┐
│ Flatten                │  [batch, 1152]
└───────────┬────────────┘
            ▼
┌────────────────────────┐
│ Dropout(0.5)           │  Régularisation
│ Dense(256) + ReLU      │  [batch, 256]
│ Dropout(0.3)           │
│ Dense(num_classes)     │  [batch, num_classes]
│ Softmax                │
└───────────┬────────────┘
            ▼
Output: Probabilités par classe
```

### Métriques du modèle

| Métrique | Valeur |
|----------|--------|
| Paramètres totaux | ~1.5M |
| Paramètres entraînables | ~1.5M |
| Taille du modèle | 2-5 MB |
| Temps d'inférence | < 100ms |
| Mémoire requise | ~50 MB |

---

## 💾 Architecture des Données

### Flux de données

```
┌─────────────────────────────────────────────────────┐
│                 ENTRAÎNEMENT                        │
├─────────────────────────────────────────────────────┤
│                                                     │
│  Dataset (MNIST/Kaggle)                            │
│         │                                           │
│         ▼                                           │
│  Preprocessing                                      │
│    - Normalisation (0-1)                           │
│    - Augmentation                                   │
│    - Reshape (28x28x1)                             │
│         │                                           │
│         ▼                                           │
│  Modèle CNN (Keras)                                │
│         │                                           │
│         ▼                                           │
│  Entraînement (epochs)                             │
│         │                                           │
│         ▼                                           │
│  Évaluation                                        │
│         │                                           │
│         ▼                                           │
│  Sauvegarde                                        │
│    - ocr_model.h5                                  │
│    - ocr_model.tflite (converti)                   │
│    - labels.txt                                    │
│                                                     │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│                 INFÉRENCE (Android)                 │
├─────────────────────────────────────────────────────┤
│                                                     │
│  Image utilisateur (Camera/Gallery)                │
│         │                                           │
│         ▼                                           │
│  Preprocessing                                      │
│    - Grayscale                                      │
│    - Binarisation                                   │
│    - Segmentation                                   │
│    - Resize (28x28)                                │
│    - Normalisation                                  │
│         │                                           │
│         ▼                                           │
│  TFLite Interpreter                                │
│    - Chargement du modèle                          │
│    - Allocation des tenseurs                       │
│    - Inférence                                     │
│         │                                           │
│         ▼                                           │
│  Post-processing                                    │
│    - Argmax (classe prédite)                       │
│    - Mapping vers caractère                        │
│    - Concaténation                                 │
│         │                                           │
│         ▼                                           │
│  Texte extrait                                     │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Stockage local

```
SharedPreferences
├── email: String
├── password: String (⚠️ non sécurisé)
├── isLoggedIn: boolean
└── lastExtractedText: String

Assets (APK)
├── ocr_model.tflite (2-5 MB)
└── labels.txt (< 1 KB)
```

---

## 🔄 Diagramme de séquence

### Flux d'authentification
```
User → LoginActivity → SharedPreferences → MainActivity
 │          │                │                  │
 │   input  │                │                  │
 │─────────>│                │                  │
 │          │   validate     │                  │
 │          │───────────────>│                  │
 │          │                │   navigate       │
 │          │                │─────────────────>│
 │          │                │                  │
 │          │         display welcome           │
 │<──────────────────────────────────────────────│
```

### Flux de reconnaissance
```
User → ScanActivity → TextRecognizer → TFLite → Result
 │          │               │            │         │
 │  capture │               │            │         │
 │─────────>│               │            │         │
 │          │   segment     │            │         │
 │          │──────────────>│            │         │
 │          │               │  infer     │         │
 │          │               │───────────>│         │
 │          │               │            │ output  │
 │          │               │<───────────┤         │
 │          │               │   format   │         │
 │          │               │───────────────────>  │
 │          │<──────────────────────────────────   │
 │  display │               │            │         │
 │<─────────│               │            │         │
```

---

## 🎯 Points d'amélioration

### Performance
- [ ] Optimisation quantization du modèle
- [ ] Parallélisation du traitement
- [ ] Cache des résultats

### Fonctionnalités
- [ ] Support multilingue
- [ ] Reconnaissance de mots entiers (pas seulement caractères)
- [ ] Correction orthographique
- [ ] Export PDF/TXT
- [ ] Historique des scans

### Sécurité
- [ ] Hachage des mots de passe (BCrypt)
- [ ] Chiffrement SharedPreferences
- [ ] Authentification backend (Firebase)
- [ ] HTTPS pour API calls

### UX/UI
- [ ] Animations
- [ ] Dark mode
- [ ] Feedback visuel (loading, progress)
- [ ] Tutoriel première utilisation

---

**Architecture évolutive et maintenable** 🚀
